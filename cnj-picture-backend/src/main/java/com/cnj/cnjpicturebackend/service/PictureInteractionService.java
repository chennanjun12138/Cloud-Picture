package com.cnj.cnjpicturebackend.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnj.cnjpicturebackend.common.PageRequest;
import com.cnj.cnjpicturebackend.model.entity.Picture;
import com.cnj.cnjpicturebackend.model.entity.User;
import com.cnj.cnjpicturebackend.model.vo.PictureInteractionStatusVO;

import java.util.Collection;
import java.util.Set;

/**
 * 图片点赞、收藏服务
 */
public interface PictureInteractionService {

    boolean likePicture(Long pictureId, Boolean liked, User loginUser);

    boolean favoritePicture(Long pictureId, Boolean favorite, User loginUser);

    PictureInteractionStatusVO getInteractionStatus(Long pictureId, User loginUser);

    Page<Picture> listLikedPicturePage(PageRequest pageRequest, User loginUser);

    Page<Picture> listFavoritedPicturePage(PageRequest pageRequest, User loginUser);

    Set<Long> getLikedPictureIds(Long userId, Collection<Long> pictureIds);

    Set<Long> getFavoritedPictureIds(Long userId, Collection<Long> pictureIds);
}
