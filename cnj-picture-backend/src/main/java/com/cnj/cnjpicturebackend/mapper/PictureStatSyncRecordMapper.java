package com.cnj.cnjpicturebackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cnj.cnjpicturebackend.model.entity.PictureStatSyncRecord;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;

/**
 * 图片统计同步记录 Mapper。
 */
public interface PictureStatSyncRecordMapper extends BaseMapper<PictureStatSyncRecord> {

    @Insert("INSERT IGNORE INTO picture_stat_sync_record "
            + "(batchId, statType, pictureId, delta, createTime) "
            + "VALUES (#{batchId}, #{statType}, #{pictureId}, #{delta}, NOW())")
    int insertIgnore(@Param("batchId") String batchId,
                     @Param("statType") String statType,
                     @Param("pictureId") Long pictureId,
                     @Param("delta") Long delta);
}
