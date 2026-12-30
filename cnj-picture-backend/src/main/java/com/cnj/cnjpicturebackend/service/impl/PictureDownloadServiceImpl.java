package com.cnj.cnjpicturebackend.service.impl;

import com.cnj.cnjpicturebackend.manager.CosManager;
import com.cnj.cnjpicturebackend.model.entity.Picture;
import com.cnj.cnjpicturebackend.model.entity.User;
import com.cnj.cnjpicturebackend.service.PictureAccessService;
import com.cnj.cnjpicturebackend.service.PictureDownloadService;
import com.cnj.cnjpicturebackend.service.PictureStatsService;
import com.qcloud.cos.model.COSObject;
import com.qcloud.cos.model.ObjectMetadata;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;

/**
 * 鉴权后从 COS 流式下载图片，并在服务端发送完成后统计。
 */
@Service
public class PictureDownloadServiceImpl implements PictureDownloadService {

    @Resource
    private PictureAccessService pictureAccessService;

    @Resource
    private PictureStatsService pictureStatsService;

    @Resource
    private CosManager cosManager;

    @Override
    public void downloadPicture(Long pictureId, HttpServletRequest request,
                                HttpServletResponse response, User loginUser) throws IOException {
        Picture picture = pictureAccessService.checkPictureAccess(pictureId, loginUser);
        COSObject cosObject = cosManager.getObjectByUrl(picture.getUrl());
        ObjectMetadata metadata = cosObject.getObjectMetadata();
        if (metadata != null) {
            if (metadata.getContentType() != null) {
                response.setContentType(metadata.getContentType());
            }
            if (metadata.getContentLength() >= 0) {
                response.setContentLengthLong(metadata.getContentLength());
            }
        } else {
            response.setContentType("application/octet-stream");
        }
        String format = picture.getPicFormat() == null ? "jpg" : picture.getPicFormat();
        String fileName = (picture.getName() == null ? "picture-" + pictureId : picture.getName())
                + "." + format;
        String encodedFileName = URLEncoder.encode(fileName, "UTF-8").replace("+", "%20");
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + encodedFileName);

        try (InputStream inputStream = cosObject.getObjectContent()) {
            byte[] buffer = new byte[8192];
            int length;
            while ((length = inputStream.read(buffer)) != -1) {
                response.getOutputStream().write(buffer, 0, length);
            }
            response.flushBuffer();
        }
        // 口径：COS 内容已由服务端完整写入响应；不代表客户端已持久化到磁盘。
        boolean counted = pictureStatsService.recordDownload(pictureId, request, loginUser);
        response.setHeader("X-Download-Counted", String.valueOf(counted));
    }
}
