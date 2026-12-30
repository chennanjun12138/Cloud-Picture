package com.cnj.cnjpicturebackend;

import com.cnj.cnjpicturebackend.service.PictureStatBatchWriter;
import com.cnj.cnjpicturebackend.service.PictureStatsService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.mock.web.MockHttpServletRequest;

import javax.annotation.Resource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doCallRealMethod;
import static org.mockito.Mockito.doThrow;

/**
 * 验证同步失败保留批次、后续增量独立累积以及成功重试。
 */
class PictureStatsSyncRetryTest extends PictureStatsTestSupport {

    @Resource
    private PictureStatsService statsService;

    @SpyBean
    private PictureStatBatchWriter batchWriter;

    @Test
    void shouldRetryFailedBatchWithoutLosingNewIncrements() {
        doThrow(new RuntimeException("simulated database failure"))
                .doCallRealMethod()
                .when(batchWriter).applyBatch(anyString(), eq(VIEW), anyMap());

        statsService.recordView(PICTURE_ID, new MockHttpServletRequest(), null);
        assertThrows(RuntimeException.class, () -> statsService.syncByType(VIEW));
        assertPictureStats(0L, 0L);
        assertTrue(redisTemplate.hasKey(VIEW.getProcessingKey()));

        // 失败批次处理期间产生的新增量进入 delta，不混入旧批次。
        statsService.recordView(PICTURE_ID, new MockHttpServletRequest(), null);
        assertEquals("1", redisTemplate.opsForHash().get(VIEW.getDeltaKey(), String.valueOf(PICTURE_ID)));

        statsService.syncByType(VIEW);
        assertPictureStats(1L, 0L);
        assertFalse(redisTemplate.hasKey(VIEW.getProcessingKey()));

        statsService.syncByType(VIEW);
        assertPictureStats(2L, 0L);
        statsService.syncByType(VIEW);
        assertPictureStats(2L, 0L);
    }
}
