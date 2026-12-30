package com.cnj.cnjpicturebackend.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 图片统计配置。
 */
@Data
@Component
@ConfigurationProperties(prefix = "picture.stats")
public class PictureStatsProperties {

    /**
     * 同一用户（或匿名 Session）浏览同一图片的去重时间。
     */
    private long viewDedupSeconds = 600;

    /**
     * 同一用户（或匿名 Session）下载同一图片的去重时间。
     */
    private long downloadDedupSeconds = 600;

    /**
     * 增量同步到 MySQL 的间隔。
     */
    private long syncDelayMs = 30000;

    /**
     * 应用启动后首次同步的延迟。
     */
    private long syncInitialDelayMs = 10000;
}
