package com.cnj.cnjpicturebackend;

import com.cnj.cnjpicturebackend.manager.CosManager;
import com.cnj.cnjpicturebackend.model.entity.Picture;
import com.cnj.cnjpicturebackend.model.entity.User;
import com.cnj.cnjpicturebackend.service.PictureAccessService;
import com.cnj.cnjpicturebackend.service.PictureStatsService;
import com.cnj.cnjpicturebackend.service.impl.PictureDownloadServiceImpl;
import com.qcloud.cos.model.COSObject;
import com.qcloud.cos.model.ObjectMetadata;
import com.qcloud.cos.model.COSObjectInputStream;
import org.apache.http.client.methods.HttpGet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PictureDownloadServiceImplTest {

    @InjectMocks
    private PictureDownloadServiceImpl downloadService;

    @Mock
    private PictureAccessService accessService;
    @Mock
    private PictureStatsService statsService;
    @Mock
    private CosManager cosManager;

    private Picture picture;
    private MockHttpServletRequest request;
    private MockHttpServletResponse response;
    private User user;

    @BeforeEach
    void setUp() {
        picture = new Picture();
        picture.setId(1L);
        picture.setName("测试图片");
        picture.setPicFormat("webp");
        picture.setUrl("https://example.com/public/1/test.webp");
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
        user = new User();
        user.setId(2001L);
        when(accessService.checkPictureAccess(1L, user)).thenReturn(picture);
    }

    @Test
    void shouldStreamCosContentAndCountOnlyAfterCompletion() throws Exception {
        byte[] content = new byte[]{1, 2, 3, 4, 5};
        COSObject cosObject = new COSObject();
        cosObject.setObjectContent(new COSObjectInputStream(
                new ByteArrayInputStream(content), new HttpGet("http://localhost")));
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentType("image/webp");
        metadata.setContentLength(content.length);
        cosObject.setObjectMetadata(metadata);
        when(cosManager.getObjectByUrl(picture.getUrl())).thenReturn(cosObject);
        when(statsService.recordDownload(1L, request, user)).thenReturn(true);

        downloadService.downloadPicture(1L, request, response, user);

        assertArrayEquals(content, response.getContentAsByteArray());
        assertEquals("image/webp", response.getContentType());
        assertEquals(content.length, response.getContentLength());
        assertEquals("true", response.getHeader("X-Download-Counted"));
        verify(statsService).recordDownload(1L, request, user);
    }

    @Test
    void shouldNotCountWhenStreamingFails() {
        COSObject cosObject = new COSObject();
        cosObject.setObjectContent(new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("simulated interrupted download");
            }
        });
        when(cosManager.getObjectByUrl(picture.getUrl())).thenReturn(cosObject);

        assertThrows(IOException.class,
                () -> downloadService.downloadPicture(1L, request, response, user));
        verify(statsService, never()).recordDownload(anyLong(), any(), any());
    }
}
