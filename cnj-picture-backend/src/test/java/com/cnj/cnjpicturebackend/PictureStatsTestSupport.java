package com.cnj.cnjpicturebackend;

import com.cnj.cnjpicturebackend.model.enums.PictureStatTypeEnum;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.annotation.Resource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 统计测试公共隔离环境。
 */
@SpringBootTest(classes = PictureStatsTestConfig.class)
abstract class PictureStatsTestSupport {

    static final long PICTURE_ID = 1001L;
    static final PictureStatTypeEnum VIEW = PictureStatTypeEnum.VIEW;
    static final PictureStatTypeEnum DOWNLOAD = PictureStatTypeEnum.DOWNLOAD;

    @Resource(name = "stringRedisTemplate")
    StringRedisTemplate redisTemplate;

    @Resource
    JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanEnvironment() {
        redisTemplate.getConnectionFactory().getConnection().flushDb();
        jdbcTemplate.update("DELETE FROM picture_stat_sync_record");
        jdbcTemplate.update("DELETE FROM picture");
        jdbcTemplate.update("INSERT INTO picture "
                + "(id, url, name, userId, reviewStatus, isDelete, likeCount, favoriteCount, viewCount, downloadCount) "
                + "VALUES (?, ?, ?, ?, 1, 0, 0, 0, 0, 0)",
                PICTURE_ID, "https://example.com/test.webp", "test", 2001L);
    }

    void assertPictureStats(long viewCount, long downloadCount) {
        assertEquals(viewCount, jdbcTemplate.queryForObject(
                "SELECT viewCount FROM picture WHERE id = ?", Long.class, PICTURE_ID));
        assertEquals(downloadCount, jdbcTemplate.queryForObject(
                "SELECT downloadCount FROM picture WHERE id = ?", Long.class, PICTURE_ID));
    }
}
