package com.cnj.cnjpicturebackend;

import com.cnj.cnjpicturebackend.config.MybatisPlusConfig;
import com.cnj.cnjpicturebackend.service.impl.PictureInteractionServiceImpl;
import org.apache.shardingsphere.spring.boot.ShardingSphereAutoConfiguration;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 仅加载 H2、MyBatis 和图片互动服务，避免连接外部 MySQL、Redis、COS。
 */
@SpringBootConfiguration
@EnableAutoConfiguration(exclude = ShardingSphereAutoConfiguration.class)
@EnableTransactionManagement
@Import({MybatisPlusConfig.class, PictureInteractionServiceImpl.class})
public class PictureInteractionTestConfig {
}
