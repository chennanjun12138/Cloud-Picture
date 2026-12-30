package com.cnj.cnjpicturebackend;

import com.cnj.cnjpicturebackend.config.CosClientConfig;
import com.cnj.cnjpicturebackend.exception.BusinessException;
import com.cnj.cnjpicturebackend.manager.CosManager;
import com.qcloud.cos.COSClient;
import com.qcloud.cos.model.COSObject;
import com.qcloud.cos.model.GetObjectRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CosManagerTest {

    @InjectMocks
    private CosManager cosManager;

    @Mock
    private COSClient cosClient;

    @Mock
    private CosClientConfig cosClientConfig;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(cosManager, "cosClient", cosClient);
        ReflectionTestUtils.setField(cosManager, "cosClientConfig", cosClientConfig);
        when(cosClientConfig.getHost()).thenReturn("https://example.com");
    }

    @Test
    void shouldPreserveLeadingSlashContainedInObjectKey() {
        when(cosClientConfig.getBucket()).thenReturn("test-bucket");
        when(cosClient.getObject(any(GetObjectRequest.class))).thenReturn(new COSObject());
        cosManager.getObjectByUrl("https://example.com//space/1/test.webp");
        ArgumentCaptor<GetObjectRequest> captor = ArgumentCaptor.forClass(GetObjectRequest.class);
        org.mockito.Mockito.verify(cosClient).getObject(captor.capture());
        assertEquals("/space/1/test.webp", captor.getValue().getKey());
        assertEquals("test-bucket", captor.getValue().getBucketName());
    }

    @Test
    void shouldRejectUrlFromAnotherHost() {
        assertThrows(BusinessException.class,
                () -> cosManager.getObjectByUrl("https://other.example.com/public/1/test.webp"));
    }
}
