package com.cnj.cnjpicturebackend.model.dto.picture;

import lombok.Data;

import java.io.Serializable;

/**
 * 图片收藏请求
 */
@Data
public class PictureFavoriteRequest implements Serializable {

    private Long pictureId;

    /**
     * 目标状态：true 收藏，false 取消收藏
     */
    private Boolean favorite;

    private static final long serialVersionUID = 1L;
}
