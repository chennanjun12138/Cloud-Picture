package com.cnj.cnjpicturebackend.model.dto.picture;

import lombok.Data;

import java.io.Serializable;

/**
 * 图片点赞请求
 */
@Data
public class PictureLikeRequest implements Serializable {

    private Long pictureId;

    /**
     * 目标状态：true 点赞，false 取消点赞
     */
    private Boolean liked;

    private static final long serialVersionUID = 1L;
}
