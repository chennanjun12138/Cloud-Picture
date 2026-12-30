package com.cnj.cnjpicturebackend.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 统计增量同步记录，用于保证同一批次不会重复落库。
 */
@Data
@TableName("picture_stat_sync_record")
public class PictureStatSyncRecord implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String batchId;

    private String statType;

    private Long pictureId;

    private Long delta;

    private Date createTime;

    private static final long serialVersionUID = 1L;
}
