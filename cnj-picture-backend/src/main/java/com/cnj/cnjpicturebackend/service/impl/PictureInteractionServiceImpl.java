package com.cnj.cnjpicturebackend.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnj.cnjpicturebackend.common.PageRequest;
import com.cnj.cnjpicturebackend.exception.BusinessException;
import com.cnj.cnjpicturebackend.exception.ErrorCode;
import com.cnj.cnjpicturebackend.exception.ThrowUtils;
import com.cnj.cnjpicturebackend.mapper.PictureFavoriteMapper;
import com.cnj.cnjpicturebackend.mapper.PictureLikeMapper;
import com.cnj.cnjpicturebackend.mapper.PictureMapper;
import com.cnj.cnjpicturebackend.model.entity.Picture;
import com.cnj.cnjpicturebackend.model.entity.User;
import com.cnj.cnjpicturebackend.model.enums.PictureReviewStatusEnum;
import com.cnj.cnjpicturebackend.model.vo.PictureInteractionStatusVO;
import com.cnj.cnjpicturebackend.service.PictureInteractionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * 图片点赞、收藏服务实现
 */
@Service
public class PictureInteractionServiceImpl implements PictureInteractionService {

    @Resource
    private PictureMapper pictureMapper;

    @Resource
    private PictureLikeMapper pictureLikeMapper;

    @Resource
    private PictureFavoriteMapper pictureFavoriteMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean likePicture(Long pictureId, Boolean liked, User loginUser) {
        checkWriteParams(pictureId, liked, loginUser);
        getValidPublicPicture(pictureId);
        int changedRows = liked
                ? pictureLikeMapper.insertIgnore(loginUser.getId(), pictureId)
                : pictureLikeMapper.deleteByUserIdAndPictureId(loginUser.getId(), pictureId);
        if (changedRows > 0) {
            int updatedRows = liked
                    ? pictureMapper.incrementLikeCount(pictureId)
                    : pictureMapper.decrementLikeCount(pictureId);
            ThrowUtils.throwIf(updatedRows != 1, ErrorCode.OPERATION_ERROR,
                    "图片状态已变化，点赞操作失败");
        }
        return liked;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean favoritePicture(Long pictureId, Boolean favorite, User loginUser) {
        checkWriteParams(pictureId, favorite, loginUser);
        getValidPublicPicture(pictureId);
        int changedRows = favorite
                ? pictureFavoriteMapper.insertIgnore(loginUser.getId(), pictureId)
                : pictureFavoriteMapper.deleteByUserIdAndPictureId(loginUser.getId(), pictureId);
        if (changedRows > 0) {
            int updatedRows = favorite
                    ? pictureMapper.incrementFavoriteCount(pictureId)
                    : pictureMapper.decrementFavoriteCount(pictureId);
            ThrowUtils.throwIf(updatedRows != 1, ErrorCode.OPERATION_ERROR,
                    "图片状态已变化，收藏操作失败");
        }
        return favorite;
    }

    @Override
    public PictureInteractionStatusVO getInteractionStatus(Long pictureId, User loginUser) {
        ThrowUtils.throwIf(pictureId == null || pictureId <= 0, ErrorCode.PARAMS_ERROR);
        Picture picture = getValidPublicPicture(pictureId);
        PictureInteractionStatusVO statusVO = new PictureInteractionStatusVO();
        statusVO.setPictureId(pictureId);
        statusVO.setLikeCount(picture.getLikeCount() == null ? 0L : picture.getLikeCount());
        statusVO.setFavoriteCount(picture.getFavoriteCount() == null ? 0L : picture.getFavoriteCount());
        if (loginUser != null && loginUser.getId() != null) {
            Set<Long> pictureIds = Collections.singleton(pictureId);
            statusVO.setHasLiked(getLikedPictureIds(loginUser.getId(), pictureIds).contains(pictureId));
            statusVO.setHasFavorited(getFavoritedPictureIds(loginUser.getId(), pictureIds).contains(pictureId));
        }
        return statusVO;
    }

    @Override
    public Page<Picture> listLikedPicturePage(PageRequest pageRequest, User loginUser) {
        Page<Picture> page = checkPageParams(pageRequest, loginUser);
        return pictureLikeMapper.selectPublicPicturePage(page, loginUser.getId());
    }

    @Override
    public Page<Picture> listFavoritedPicturePage(PageRequest pageRequest, User loginUser) {
        Page<Picture> page = checkPageParams(pageRequest, loginUser);
        return pictureFavoriteMapper.selectPublicPicturePage(page, loginUser.getId());
    }

    @Override
    public Set<Long> getLikedPictureIds(Long userId, Collection<Long> pictureIds) {
        if (userId == null || CollUtil.isEmpty(pictureIds)) {
            return Collections.emptySet();
        }
        return new HashSet<>(pictureLikeMapper.selectPictureIds(userId, pictureIds));
    }

    @Override
    public Set<Long> getFavoritedPictureIds(Long userId, Collection<Long> pictureIds) {
        if (userId == null || CollUtil.isEmpty(pictureIds)) {
            return Collections.emptySet();
        }
        return new HashSet<>(pictureFavoriteMapper.selectPictureIds(userId, pictureIds));
    }

    private void checkWriteParams(Long pictureId, Boolean targetState, User loginUser) {
        ThrowUtils.throwIf(loginUser == null || loginUser.getId() == null, ErrorCode.NOT_LOGIN_ERROR);
        ThrowUtils.throwIf(pictureId == null || pictureId <= 0 || targetState == null,
                ErrorCode.PARAMS_ERROR);
    }

    private Picture getValidPublicPicture(Long pictureId) {
        Picture picture = pictureMapper.selectById(pictureId);
        ThrowUtils.throwIf(picture == null, ErrorCode.NOT_FOUND_ERROR, "图片不存在或已删除");
        boolean isPublic = picture.getSpaceId() == null
                && Integer.valueOf(PictureReviewStatusEnum.PASS.getValue()).equals(picture.getReviewStatus());
        ThrowUtils.throwIf(!isPublic, ErrorCode.NO_AUTH_ERROR, "仅支持公共且已过审的图片");
        return picture;
    }

    private Page<Picture> checkPageParams(PageRequest pageRequest, User loginUser) {
        ThrowUtils.throwIf(loginUser == null || loginUser.getId() == null, ErrorCode.NOT_LOGIN_ERROR);
        ThrowUtils.throwIf(pageRequest == null || pageRequest.getCurrent() <= 0
                || pageRequest.getPageSize() <= 0 || pageRequest.getPageSize() > 20,
                ErrorCode.PARAMS_ERROR);
        return new Page<>(pageRequest.getCurrent(), pageRequest.getPageSize());
    }
}
