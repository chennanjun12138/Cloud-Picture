package com.cnj.cnjpicturebackend;

import com.cnj.cnjpicturebackend.exception.BusinessException;
import com.cnj.cnjpicturebackend.exception.ErrorCode;
import com.cnj.cnjpicturebackend.mapper.PictureMapper;
import com.cnj.cnjpicturebackend.model.entity.Picture;
import com.cnj.cnjpicturebackend.model.entity.User;
import com.cnj.cnjpicturebackend.service.PictureInteractionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.annotation.Resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@SpringBootTest(classes = PictureInteractionTestConfig.class)
class PictureInteractionRollbackIntegrationTest {

    private static final long USER_ID = 1001L;
    private static final long PICTURE_ID = 2001L;

    @Resource
    private PictureInteractionService pictureInteractionService;

    @Resource
    private JdbcTemplate jdbcTemplate;

    @MockBean
    private PictureMapper pictureMapper;

    private User loginUser;

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("DELETE FROM picture_like");
        jdbcTemplate.update("DELETE FROM picture_favorite");
        jdbcTemplate.update("DELETE FROM picture");
        jdbcTemplate.update("INSERT INTO picture " +
                        "(id, url, name, userId, reviewStatus, isDelete, likeCount, favoriteCount) " +
                        "VALUES (?, ?, ?, ?, 1, 0, 1, 0)",
                PICTURE_ID, "https://example.com/test.jpg", "test", USER_ID);
        loginUser = new User();
        loginUser.setId(USER_ID);

        Picture picture = new Picture();
        picture.setId(PICTURE_ID);
        picture.setReviewStatus(1);
        picture.setLikeCount(1L);
        when(pictureMapper.selectById(PICTURE_ID)).thenReturn(picture);
    }

    @Test
    void insertRelationShouldRollbackWhenCountUpdateFails() {
        when(pictureMapper.incrementLikeCount(PICTURE_ID)).thenReturn(0);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> pictureInteractionService.likePicture(PICTURE_ID, true, loginUser));

        assertEquals(ErrorCode.OPERATION_ERROR.getCode(), exception.getCode());
        assertEquals(0, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM picture_like", Integer.class));
    }

    @Test
    void insertFavoriteRelationShouldRollbackWhenCountUpdateFails() {
        when(pictureMapper.incrementFavoriteCount(PICTURE_ID)).thenReturn(0);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> pictureInteractionService.favoritePicture(PICTURE_ID, true, loginUser));

        assertEquals(ErrorCode.OPERATION_ERROR.getCode(), exception.getCode());
        assertEquals(0, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM picture_favorite", Integer.class));
    }

    @Test
    void deleteRelationShouldRollbackWhenCountUpdateFails() {
        jdbcTemplate.update("INSERT INTO picture_like (userId, pictureId) VALUES (?, ?)",
                USER_ID, PICTURE_ID);
        when(pictureMapper.decrementLikeCount(PICTURE_ID)).thenReturn(0);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> pictureInteractionService.likePicture(PICTURE_ID, false, loginUser));

        assertEquals(ErrorCode.OPERATION_ERROR.getCode(), exception.getCode());
        assertEquals(1, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM picture_like", Integer.class));
    }
}
