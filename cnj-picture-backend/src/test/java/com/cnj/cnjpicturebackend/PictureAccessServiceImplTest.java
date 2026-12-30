package com.cnj.cnjpicturebackend;

import com.cnj.cnjpicturebackend.exception.BusinessException;
import com.cnj.cnjpicturebackend.exception.ErrorCode;
import com.cnj.cnjpicturebackend.manager.auth.SpaceUserAuthManager;
import com.cnj.cnjpicturebackend.manager.auth.model.SpaceUserPermissionConstant;
import com.cnj.cnjpicturebackend.model.entity.Picture;
import com.cnj.cnjpicturebackend.model.entity.Space;
import com.cnj.cnjpicturebackend.model.entity.User;
import com.cnj.cnjpicturebackend.service.PictureService;
import com.cnj.cnjpicturebackend.service.SpaceService;
import com.cnj.cnjpicturebackend.service.UserService;
import com.cnj.cnjpicturebackend.service.impl.PictureAccessServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PictureAccessServiceImplTest {

    @InjectMocks
    private PictureAccessServiceImpl accessService;

    @Mock
    private PictureService pictureService;
    @Mock
    private SpaceService spaceService;
    @Mock
    private UserService userService;
    @Mock
    private SpaceUserAuthManager spaceUserAuthManager;

    private Picture publicPicture;
    private User user;

    @BeforeEach
    void setUp() {
        publicPicture = new Picture();
        publicPicture.setId(1L);
        publicPicture.setUserId(2001L);
        publicPicture.setReviewStatus(1);
        user = new User();
        user.setId(3001L);
        when(pictureService.getById(1L)).thenReturn(publicPicture);
    }

    @Test
    void anonymousUserCanAccessApprovedPublicPicture() {
        assertSame(publicPicture, accessService.checkPictureAccess(1L, null));
    }

    @Test
    void anonymousUserCannotAccessReviewingPublicPicture() {
        publicPicture.setReviewStatus(0);
        BusinessException exception = assertThrows(BusinessException.class,
                () -> accessService.checkPictureAccess(1L, null));
        assertEquals(ErrorCode.NO_AUTH_ERROR.getCode(), exception.getCode());
    }

    @Test
    void privatePictureRequiresLoginAndSpacePermission() {
        publicPicture.setSpaceId(10L);
        BusinessException exception = assertThrows(BusinessException.class,
                () -> accessService.checkPictureAccess(1L, null));
        assertEquals(ErrorCode.NOT_LOGIN_ERROR.getCode(), exception.getCode());

        Space space = new Space();
        space.setId(10L);
        when(spaceService.getById(10L)).thenReturn(space);
        when(spaceUserAuthManager.getPermissionList(space, user)).thenReturn(
                Collections.singletonList(SpaceUserPermissionConstant.PICTURE_VIEW));
        assertSame(publicPicture, accessService.checkPictureAccess(1L, user));
    }

    @Test
    void teamViewerCanAccessButNonMemberCannot() {
        publicPicture.setSpaceId(20L);
        Space teamSpace = new Space();
        teamSpace.setId(20L);
        when(spaceService.getById(20L)).thenReturn(teamSpace);
        when(spaceUserAuthManager.getPermissionList(teamSpace, user))
                .thenReturn(Collections.emptyList());
        assertThrows(BusinessException.class, () -> accessService.checkPictureAccess(1L, user));

        when(spaceUserAuthManager.getPermissionList(teamSpace, user)).thenReturn(
                Collections.singletonList(SpaceUserPermissionConstant.PICTURE_VIEW));
        assertSame(publicPicture, accessService.checkPictureAccess(1L, user));
    }
}
