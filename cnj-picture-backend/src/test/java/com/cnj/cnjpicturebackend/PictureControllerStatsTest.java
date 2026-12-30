package com.cnj.cnjpicturebackend;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnj.cnjpicturebackend.common.BaseResponse;
import com.cnj.cnjpicturebackend.controller.PictureController;
import com.cnj.cnjpicturebackend.exception.BusinessException;
import com.cnj.cnjpicturebackend.exception.ErrorCode;
import com.cnj.cnjpicturebackend.model.dto.picture.PictureQueryRequest;
import com.cnj.cnjpicturebackend.model.entity.Picture;
import com.cnj.cnjpicturebackend.model.vo.PictureVO;
import com.cnj.cnjpicturebackend.service.PictureAccessService;
import com.cnj.cnjpicturebackend.service.PictureService;
import com.cnj.cnjpicturebackend.service.PictureStatsService;
import com.cnj.cnjpicturebackend.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PictureControllerStatsTest {

    @InjectMocks
    private PictureController pictureController;

    @Mock
    private UserService userService;
    @Mock
    private PictureService pictureService;
    @Mock
    private PictureAccessService pictureAccessService;
    @Mock
    private PictureStatsService pictureStatsService;

    @Test
    void anonymousPublicDetailShouldReturnAndRecordView() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        Picture picture = new Picture();
        picture.setId(1L);
        picture.setReviewStatus(1);
        when(userService.getLoginUser(request)).thenThrow(
                new BusinessException(ErrorCode.NOT_LOGIN_ERROR));
        when(pictureAccessService.checkPictureAccess(1L, null)).thenReturn(picture);
        when(pictureService.getPictureVO(picture, request)).thenReturn(new PictureVO());
        when(pictureAccessService.getPermissionList(picture, null))
                .thenReturn(Collections.singletonList("picture:view"));

        BaseResponse<PictureVO> response = pictureController.getPictureVOById(1L, request);

        assertEquals(0, response.getCode());
        verify(pictureStatsService).recordView(1L, request, null);
    }

    @Test
    void publicPictureListShouldNotRecordView() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        PictureQueryRequest queryRequest = new PictureQueryRequest();
        Page<Picture> picturePage = new Page<>(1, 10);
        when(pictureService.page(any(), any())).thenReturn(picturePage);
        when(pictureService.getPictureVOPage(picturePage, request)).thenReturn(new Page<>());

        pictureController.listPictureVOByPage(queryRequest, request);

        verify(pictureStatsService, never()).recordView(anyLong(), any(), any());
    }
}
