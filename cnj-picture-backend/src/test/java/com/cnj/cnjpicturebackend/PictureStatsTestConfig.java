package com.cnj.cnjpicturebackend;

import com.cnj.cnjpicturebackend.config.MybatisPlusConfig;
import com.cnj.cnjpicturebackend.config.PictureStatsProperties;
import com.cnj.cnjpicturebackend.service.PictureStatBatchWriter;
import com.cnj.cnjpicturebackend.service.impl.PictureStatsServiceImpl;
import org.apache.shardingsphere.spring.boot.ShardingSphereAutoConfiguration;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 仅加载 H2、独立 Redis 和统计服务。
 */
@SpringBootConfiguration
@EnableAutoConfiguration(exclude = ShardingSphereAutoConfiguration.class)
@EnableTransactionManagement
@Import({MybatisPlusConfig.class, PictureStatsProperties.class,
        PictureStatBatchWriter.class, PictureStatsServiceImpl.class})
public class PictureStatsTestConfig {
}
