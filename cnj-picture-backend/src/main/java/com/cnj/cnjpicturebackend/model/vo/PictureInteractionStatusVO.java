package com.cnj.cnjpicturebackend.model.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 当前用户与图片的互动状态
 */
@Data
public class PictureInteractionStatusVO implements Serializable {

    private Long pictureId;

    private Boolean hasLiked = false;

    private Boolean hasFavorited = false;

    private Long likeCount = 0L;

    private Long favoriteCount = 0L;

    private static final long serialVersionUID = 1L;
}
