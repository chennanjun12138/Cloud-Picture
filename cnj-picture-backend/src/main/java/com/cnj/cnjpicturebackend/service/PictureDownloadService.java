package com.cnj.cnjpicturebackend.service;

import com.cnj.cnjpicturebackend.model.entity.User;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 图片下载服务。
 */
public interface PictureDownloadService {

    void downloadPicture(Long pictureId, HttpServletRequest request,
                         HttpServletResponse response, User loginUser) throws IOException;
}
