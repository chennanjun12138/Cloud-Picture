package com.cnj.cnjpicturebackend.service.impl;

import com.cnj.cnjpicturebackend.exception.BusinessException;
import com.cnj.cnjpicturebackend.exception.ErrorCode;
import com.cnj.cnjpicturebackend.exception.ThrowUtils;
import com.cnj.cnjpicturebackend.manager.auth.SpaceUserAuthManager;
import com.cnj.cnjpicturebackend.manager.auth.model.SpaceUserPermissionConstant;
import com.cnj.cnjpicturebackend.model.entity.Picture;
import com.cnj.cnjpicturebackend.model.entity.Space;
import com.cnj.cnjpicturebackend.model.entity.User;
import com.cnj.cnjpicturebackend.model.enums.PictureReviewStatusEnum;
import com.cnj.cnjpicturebackend.model.enums.SpaceRoleEnum;
import com.cnj.cnjpicturebackend.service.PictureAccessService;
import com.cnj.cnjpicturebackend.service.PictureService;
import com.cnj.cnjpicturebackend.service.SpaceService;
import com.cnj.cnjpicturebackend.service.UserService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 统一公共、私有和团队图片的查看与下载权限。
 */
@Service
public class PictureAccessServiceImpl implements PictureAccessService {

    @Resource
    private PictureService pictureService;

    @Resource
    private SpaceService spaceService;

    @Resource
    private UserService userService;

    @Resource
    private SpaceUserAuthManager spaceUserAuthManager;

    @Override
    public Picture checkPictureAccess(Long pictureId, User loginUser) {
        ThrowUtils.throwIf(pictureId == null || pictureId <= 0, ErrorCode.PARAMS_ERROR);
        Picture picture = pictureService.getById(pictureId);
        ThrowUtils.throwIf(picture == null, ErrorCode.NOT_FOUND_ERROR, "图片不存在或已删除");
        List<String> permissions = getPermissionList(picture, loginUser);
        if (picture.getSpaceId() != null && loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }
        ThrowUtils.throwIf(!permissions.contains(SpaceUserPermissionConstant.PICTURE_VIEW),
                ErrorCode.NO_AUTH_ERROR, "没有图片访问权限");
        return picture;
    }

    @Override
    public List<String> getPermissionList(Picture picture, User loginUser) {
        if (picture.getSpaceId() == null) {
            return getPublicPicturePermissions(picture, loginUser);
        }
        if (loginUser == null) {
            return new ArrayList<>();
        }
        Space space = spaceService.getById(picture.getSpaceId());
        ThrowUtils.throwIf(space == null, ErrorCode.NOT_FOUND_ERROR, "空间不存在");
        if (userService.isAdmin(loginUser)) {
            return spaceUserAuthManager.getPermissionsByRole(SpaceRoleEnum.ADMIN.getValue());
        }
        return spaceUserAuthManager.getPermissionList(space, loginUser);
    }

    private List<String> getPublicPicturePermissions(Picture picture, User loginUser) {
        boolean isOwner = loginUser != null && picture.getUserId() != null
                && picture.getUserId().equals(loginUser.getId());
        boolean isAdmin = userService.isAdmin(loginUser);
        if (isOwner || isAdmin) {
            return spaceUserAuthManager.getPermissionsByRole(SpaceRoleEnum.ADMIN.getValue());
        }
        boolean approved = Integer.valueOf(PictureReviewStatusEnum.PASS.getValue())
                .equals(picture.getReviewStatus());
        if (approved && loginUser != null) {
            return spaceUserAuthManager.getPermissionList(null, loginUser);
        }
        if (approved) {
            List<String> permissions = new ArrayList<>();
            permissions.add(SpaceUserPermissionConstant.PICTURE_VIEW);
            return permissions;
        }
        return new ArrayList<>();
    }
}
