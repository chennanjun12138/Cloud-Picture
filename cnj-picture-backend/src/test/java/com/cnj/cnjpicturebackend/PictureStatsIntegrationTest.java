package com.cnj.cnjpicturebackend;

import com.cnj.cnjpicturebackend.model.entity.User;
import com.cnj.cnjpicturebackend.model.enums.PictureStatTypeEnum;
import com.cnj.cnjpicturebackend.service.PictureStatBatchWriter;
import com.cnj.cnjpicturebackend.service.PictureStatsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletRequest;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 独立 Redis（6389）与 H2 的统计集成测试。
 */
class PictureStatsIntegrationTest extends PictureStatsTestSupport {

    @Resource
    private PictureStatsService statsService;

    @Resource
    private PictureStatBatchWriter batchWriter;

    @Test
    void shouldDeduplicateViewAndDownloadBySession() {
        MockHttpServletRequest firstRequest = new MockHttpServletRequest();
        MockHttpServletRequest secondRequest = new MockHttpServletRequest();

        assertTrue(statsService.recordView(PICTURE_ID, firstRequest, null));
        assertFalse(statsService.recordView(PICTURE_ID, firstRequest, null));
        assertTrue(statsService.recordView(PICTURE_ID, secondRequest, null));
        assertTrue(statsService.recordDownload(PICTURE_ID, firstRequest, null));
        assertFalse(statsService.recordDownload(PICTURE_ID, firstRequest, null));

        assertEquals("2", redisTemplate.opsForHash().get(VIEW.getDeltaKey(), String.valueOf(PICTURE_ID)));
        assertEquals("1", redisTemplate.opsForHash().get(DOWNLOAD.getDeltaKey(), String.valueOf(PICTURE_ID)));
        assertEquals(2D, redisTemplate.opsForZSet().score(VIEW.getRankKey(), String.valueOf(PICTURE_ID)));
    }

    @Test
    void concurrentSameSessionViewShouldOnlyCountOnce() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Boolean>> futures = new ArrayList<>();
        try {
            for (int i = 0; i < threadCount; i++) {
                futures.add(executor.submit(() -> {
                    start.await();
                    return statsService.recordView(PICTURE_ID, request, null);
                }));
            }
            start.countDown();
            int counted = 0;
            for (Future<Boolean> future : futures) {
                if (future.get(10, TimeUnit.SECONDS)) {
                    counted++;
                }
            }
            assertEquals(1, counted);
        } finally {
            executor.shutdownNow();
        }
        assertEquals("1", redisTemplate.opsForHash().get(VIEW.getDeltaKey(), String.valueOf(PICTURE_ID)));
    }

    @Test
    void shouldSyncToMysqlAndRemainIdempotentAcrossRepeatedRuns() {
        statsService.recordView(PICTURE_ID, new MockHttpServletRequest(), null);
        statsService.recordView(PICTURE_ID, new MockHttpServletRequest(), null);
        statsService.recordDownload(PICTURE_ID, new MockHttpServletRequest(), null);

        statsService.syncByType(VIEW);
        statsService.syncByType(DOWNLOAD);
        assertPictureStats(2L, 1L);
        statsService.syncByType(VIEW);
        statsService.syncByType(DOWNLOAD);
        assertPictureStats(2L, 1L);
        assertFalse(redisTemplate.hasKey(VIEW.getProcessingKey()));
        assertFalse(redisTemplate.hasKey(DOWNLOAD.getProcessingKey()));
    }

    @Test
    void committedBatchShouldNotApplyTwiceAfterRestartRecovery() {
        batchWriter.applyBatch("restart-batch", VIEW,
                Collections.singletonMap(PICTURE_ID, 3L));
        batchWriter.applyBatch("restart-batch", VIEW,
                Collections.singletonMap(PICTURE_ID, 3L));
        assertPictureStats(3L, 0L);
    }
}
