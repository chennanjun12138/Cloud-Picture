package com.cnj.cnjpicturebackend.service;

import com.cnj.cnjpicturebackend.exception.BusinessException;
import com.cnj.cnjpicturebackend.exception.ErrorCode;
import com.cnj.cnjpicturebackend.mapper.PictureMapper;
import com.cnj.cnjpicturebackend.mapper.PictureStatSyncRecordMapper;
import com.cnj.cnjpicturebackend.model.enums.PictureStatTypeEnum;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 将一批统计增量写入 MySQL，并通过同步记录保证重试幂等。
 */
@Service
public class PictureStatBatchWriter {

    @Resource
    private PictureStatSyncRecordMapper syncRecordMapper;

    @Resource
    private PictureMapper pictureMapper;

    @Transactional(rollbackFor = Exception.class)
    public void applyBatch(String batchId, PictureStatTypeEnum statType, Map<Long, Long> deltas) {
        for (Map.Entry<Long, Long> entry : deltas.entrySet()) {
            Long pictureId = entry.getKey();
            Long delta = entry.getValue();
            if (pictureId == null || delta == null || delta <= 0) {
                continue;
            }
            int inserted = syncRecordMapper.insertIgnore(batchId, statType.getCode(), pictureId, delta);
            if (inserted == 0) {
                // 本批次已经提交过，应用重启或重复调度时不能重复累计。
                continue;
            }
            int updated = statType == PictureStatTypeEnum.VIEW
                    ? pictureMapper.incrementViewCount(pictureId, delta)
                    : pictureMapper.incrementDownloadCount(pictureId, delta);
            if (updated != 1) {
                throw new BusinessException(ErrorCode.OPERATION_ERROR,
                        "统计图片不存在，批次已回滚：" + pictureId);
            }
        }
    }
}
