package com.cnj.cnjpicturebackend.service.impl;

import com.cnj.cnjpicturebackend.config.PictureStatsProperties;
import com.cnj.cnjpicturebackend.model.entity.User;
import com.cnj.cnjpicturebackend.model.enums.PictureStatTypeEnum;
import com.cnj.cnjpicturebackend.service.PictureStatBatchWriter;
import com.cnj.cnjpicturebackend.service.PictureStatsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 基于 Redis 原子增量和 MySQL 批次去重的图片统计服务。
 */
@Slf4j
@Service
public class PictureStatsServiceImpl implements PictureStatsService {

    private static final String RECORD_LUA =
            "if redis.call('SET', KEYS[1], '1', 'NX', 'PX', ARGV[1]) then "
                    + "redis.call('HINCRBY', KEYS[2], ARGV[2], 1); "
                    + "redis.call('ZINCRBY', KEYS[3], 1, ARGV[2]); return 1; end; return 0;";

    private static final String CLAIM_LUA =
            "if redis.call('EXISTS', KEYS[2]) == 1 then return 0; end; "
                    + "if redis.call('EXISTS', KEYS[1]) == 0 then return -1; end; "
                    + "redis.call('RENAME', KEYS[1], KEYS[2]); "
                    + "redis.call('SET', KEYS[3], ARGV[1]); return 1;";

    private static final String COMPLETE_LUA =
            "if redis.call('GET', KEYS[2]) == ARGV[1] then "
                    + "redis.call('DEL', KEYS[1], KEYS[2]); return 1; end; return 0;";

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private PictureStatsProperties statsProperties;

    @Resource
    private PictureStatBatchWriter batchWriter;

    @Override
    public boolean recordView(Long pictureId, HttpServletRequest request, User loginUser) {
        return record(PictureStatTypeEnum.VIEW, pictureId, request, loginUser,
                statsProperties.getViewDedupSeconds());
    }

    @Override
    public boolean recordDownload(Long pictureId, HttpServletRequest request, User loginUser) {
        return record(PictureStatTypeEnum.DOWNLOAD, pictureId, request, loginUser,
                statsProperties.getDownloadDedupSeconds());
    }

    private boolean record(PictureStatTypeEnum statType, Long pictureId,
                           HttpServletRequest request, User loginUser, long dedupSeconds) {
        if (pictureId == null || request == null) {
            return false;
        }
        String principal = getPrincipal(request, loginUser);
        String dedupKey = statType.getDedupKey(pictureId, principal);
        long dedupMillis = Math.max(1, dedupSeconds) * 1000;
        try {
            Long result = stringRedisTemplate.execute(new DefaultRedisScript<>(RECORD_LUA, Long.class),
                    Arrays.asList(dedupKey, statType.getDeltaKey(), statType.getRankKey()),
                    String.valueOf(dedupMillis), String.valueOf(pictureId));
            return Long.valueOf(1L).equals(result);
        } catch (RuntimeException e) {
            // 统计降级不能阻断图片详情和文件下载。
            log.warn("Redis 统计写入失败，type={}, pictureId={}", statType.getCode(), pictureId, e);
            return false;
        }
    }

    private String getPrincipal(HttpServletRequest request, User loginUser) {
        if (loginUser != null && loginUser.getId() != null) {
            return "user:" + loginUser.getId();
        }
        // 匿名用户使用 Session ID，避免仅以 IP 去重造成 NAT 下不同访客相互影响。
        return "session:" + request.getSession(true).getId();
    }

    @Override
    public void syncByType(PictureStatTypeEnum statType) {
        String batchId = claimBatch(statType);
        if (batchId == null) {
            return;
        }
        Map<Object, Object> entries = stringRedisTemplate.opsForHash()
                .entries(statType.getProcessingKey());
        Map<Long, Long> deltas = new HashMap<>();
        entries.forEach((pictureId, delta) -> {
            try {
                deltas.put(Long.valueOf(String.valueOf(pictureId)), Long.valueOf(String.valueOf(delta)));
            } catch (NumberFormatException e) {
                log.error("忽略非法统计数据，type={}, pictureId={}, delta={}",
                        statType.getCode(), pictureId, delta);
            }
        });
        batchWriter.applyBatch(batchId, statType, deltas);
        stringRedisTemplate.execute(new DefaultRedisScript<>(COMPLETE_LUA, Long.class),
                Arrays.asList(statType.getProcessingKey(), statType.getProcessingBatchKey()), batchId);
    }

    private String claimBatch(PictureStatTypeEnum statType) {
        String processingBatchKey = statType.getProcessingBatchKey();
        String existingBatch = stringRedisTemplate.opsForValue().get(processingBatchKey);
        if (existingBatch != null) {
            // 上次同步失败或应用重启后，优先恢复旧批次。
            return existingBatch;
        }
        String newBatch = UUID.randomUUID().toString().replace("-", "");
        Long claimed = stringRedisTemplate.execute(new DefaultRedisScript<>(CLAIM_LUA, Long.class),
                Arrays.asList(statType.getDeltaKey(), statType.getProcessingKey(), processingBatchKey), newBatch);
        if (Long.valueOf(1L).equals(claimed)) {
            return newBatch;
        }
        if (Long.valueOf(-1L).equals(claimed)) {
            return null;
        }
        // 其他实例已抢占批次，读取同一批次号；MySQL 去重记录保证并发恢复安全。
        return stringRedisTemplate.opsForValue().get(processingBatchKey);
    }

    @Override
    @Scheduled(fixedDelayString = "${picture.stats.sync-delay-ms:30000}",
            initialDelayString = "${picture.stats.sync-initial-delay-ms:10000}")
    public void syncPendingStatistics() {
        for (PictureStatTypeEnum statType : PictureStatTypeEnum.values()) {
            try {
                syncByType(statType);
            } catch (RuntimeException e) {
                // processing 保留原批次，下个周期继续；新增量进入独立 delta，不会丢失。
                log.error("统计增量同步失败，等待下周期重试，type={}", statType.getCode(), e);
            }
        }
    }

    @EventListener(ApplicationReadyEvent.class)
    public void recoverPendingStatistics() {
        syncPendingStatistics();
    }
}
