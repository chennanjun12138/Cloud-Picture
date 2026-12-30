package com.cnj.cnjpicturebackend.service;

import com.cnj.cnjpicturebackend.model.entity.Picture;
import com.cnj.cnjpicturebackend.model.entity.User;

import java.util.List;

/**
 * 图片详情和下载共用的访问权限服务。
 */
public interface PictureAccessService {

    Picture checkPictureAccess(Long pictureId, User loginUser);

    List<String> getPermissionList(Picture picture, User loginUser);
}
