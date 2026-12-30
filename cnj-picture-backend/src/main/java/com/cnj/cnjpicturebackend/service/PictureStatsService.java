package com.cnj.cnjpicturebackend.service;

import com.cnj.cnjpicturebackend.model.entity.User;
import com.cnj.cnjpicturebackend.model.enums.PictureStatTypeEnum;

import javax.servlet.http.HttpServletRequest;

/**
 * 图片浏览、下载统计服务。
 */
public interface PictureStatsService {

    /**
     * 记录一次有效浏览，返回值表示是否通过去重并计数。
     */
    boolean recordView(Long pictureId, HttpServletRequest request, User loginUser);

    /**
     * 记录一次已完成服务端发送的下载。
     */
    boolean recordDownload(Long pictureId, HttpServletRequest request, User loginUser);

    /**
     * 同步一种统计类型的待处理增量，供定时任务和测试调用。
     */
    void syncByType(PictureStatTypeEnum statType);

    /**
     * 同步全部统计增量。
     */
    void syncPendingStatistics();
}
