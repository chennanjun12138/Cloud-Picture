package com.cnj.cnjpicturebackend.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 图片收藏关系
 */
@TableName("picture_favorite")
@Data
public class PictureFavorite implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long pictureId;

    private Date createTime;

    private static final long serialVersionUID = 1L;
}
