package com.cnj.cnjpicturebackend;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnj.cnjpicturebackend.common.PageRequest;
import com.cnj.cnjpicturebackend.exception.BusinessException;
import com.cnj.cnjpicturebackend.exception.ErrorCode;
import com.cnj.cnjpicturebackend.model.entity.Picture;
import com.cnj.cnjpicturebackend.model.entity.User;
import com.cnj.cnjpicturebackend.model.vo.PictureInteractionStatusVO;
import com.cnj.cnjpicturebackend.service.PictureInteractionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = PictureInteractionTestConfig.class)
class PictureInteractionIntegrationTest {

    private static final long USER_ID = 1001L;
    private static final long PICTURE_ID = 2001L;

    @Resource
    private PictureInteractionService pictureInteractionService;

    @Resource
    private JdbcTemplate jdbcTemplate;

    private User loginUser;

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("DELETE FROM picture_like");
        jdbcTemplate.update("DELETE FROM picture_favorite");
        jdbcTemplate.update("DELETE FROM picture");
        loginUser = new User();
        loginUser.setId(USER_ID);
    }

    @Test
    void likeAndFavoriteShouldBeIdempotentAndReturnTargetState() {
        insertPicture(PICTURE_ID, 1, null, 0);

        PictureInteractionStatusVO anonymousStatus =
                pictureInteractionService.getInteractionStatus(PICTURE_ID, null);
        assertFalse(anonymousStatus.getHasLiked());
        assertFalse(anonymousStatus.getHasFavorited());

        assertTrue(pictureInteractionService.likePicture(PICTURE_ID, true, loginUser));
        assertTrue(pictureInteractionService.likePicture(PICTURE_ID, true, loginUser));
        assertTrue(pictureInteractionService.favoritePicture(PICTURE_ID, true, loginUser));
        assertTrue(pictureInteractionService.favoritePicture(PICTURE_ID, true, loginUser));

        PictureInteractionStatusVO activeStatus =
                pictureInteractionService.getInteractionStatus(PICTURE_ID, loginUser);
        assertTrue(activeStatus.getHasLiked());
        assertTrue(activeStatus.getHasFavorited());
        assertEquals(1L, activeStatus.getLikeCount());
        assertEquals(1L, activeStatus.getFavoriteCount());

        assertFalse(pictureInteractionService.likePicture(PICTURE_ID, false, loginUser));
        assertFalse(pictureInteractionService.likePicture(PICTURE_ID, false, loginUser));
        assertFalse(pictureInteractionService.favoritePicture(PICTURE_ID, false, loginUser));
        assertFalse(pictureInteractionService.favoritePicture(PICTURE_ID, false, loginUser));

        PictureInteractionStatusVO cancelledStatus =
                pictureInteractionService.getInteractionStatus(PICTURE_ID, loginUser);
        assertFalse(cancelledStatus.getHasLiked());
        assertFalse(cancelledStatus.getHasFavorited());
        assertEquals(0L, cancelledStatus.getLikeCount());
        assertEquals(0L, cancelledStatus.getFavoriteCount());
        assertEquals(0, count("picture_like"));
        assertEquals(0, count("picture_favorite"));
    }

    @Test
    void concurrentLikeBySameUserShouldCreateOneRelationAndOneCount() throws Exception {
        insertPicture(PICTURE_ID, 1, null, 0);
        int threadCount = 12;
        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<Boolean>> futures = new ArrayList<>();
        try {
            for (int i = 0; i < threadCount; i++) {
                futures.add(executorService.submit(() -> {
                    startLatch.await();
                    return pictureInteractionService.likePicture(PICTURE_ID, true, loginUser);
                }));
            }
            startLatch.countDown();
            for (Future<Boolean> future : futures) {
                assertTrue(future.get(15, TimeUnit.SECONDS));
            }
        } finally {
            executorService.shutdownNow();
        }

        assertEquals(1, count("picture_like"));
        assertEquals(1L, queryPictureCount("likeCount", PICTURE_ID));
    }

    @Test
    void concurrentFavoriteBySameUserShouldCreateOneRelationAndOneCount() throws Exception {
        insertPicture(PICTURE_ID, 1, null, 0);
        int threadCount = 12;
        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<Boolean>> futures = new ArrayList<>();
        try {
            for (int i = 0; i < threadCount; i++) {
                futures.add(executorService.submit(() -> {
                    startLatch.await();
                    return pictureInteractionService.favoritePicture(PICTURE_ID, true, loginUser);
                }));
            }
            startLatch.countDown();
            for (Future<Boolean> future : futures) {
                assertTrue(future.get(15, TimeUnit.SECONDS));
            }
        } finally {
            executorService.shutdownNow();
        }

        assertEquals(1, count("picture_favorite"));
        assertEquals(1L, queryPictureCount("favoriteCount", PICTURE_ID));
    }

    @Test
    void shouldRejectAnonymousPrivateReviewingAndDeletedPictures() {
        insertPicture(PICTURE_ID, 1, null, 0);
        insertPicture(PICTURE_ID + 1, 1, 3001L, 0);
        insertPicture(PICTURE_ID + 2, 0, null, 0);
        insertPicture(PICTURE_ID + 3, 1, null, 1);

        BusinessException notLogin = assertThrows(BusinessException.class,
                () -> pictureInteractionService.likePicture(PICTURE_ID, true, null));
        assertEquals(ErrorCode.NOT_LOGIN_ERROR.getCode(), notLogin.getCode());
        assertThrows(BusinessException.class,
                () -> pictureInteractionService.favoritePicture(PICTURE_ID + 1, true, loginUser));
        assertThrows(BusinessException.class,
                () -> pictureInteractionService.likePicture(PICTURE_ID + 2, true, loginUser));
        assertThrows(BusinessException.class,
                () -> pictureInteractionService.favoritePicture(PICTURE_ID + 3, true, loginUser));
        assertThrows(BusinessException.class,
                () -> pictureInteractionService.listLikedPicturePage(new PageRequest(), null));

        assertEquals(0, count("picture_like"));
        assertEquals(0, count("picture_favorite"));
    }

    @Test
    void personalListsShouldHidePicturesAfterPermissionChangesButKeepRelations() {
        insertPicture(PICTURE_ID, 1, null, 0);
        pictureInteractionService.likePicture(PICTURE_ID, true, loginUser);
        pictureInteractionService.favoritePicture(PICTURE_ID, true, loginUser);
        assertEquals(1, likedPage().getTotal());
        assertEquals(1, favoritedPage().getTotal());

        jdbcTemplate.update("UPDATE picture SET isDelete = 1 WHERE id = ?", PICTURE_ID);
        assertEquals(0, likedPage().getTotal());
        assertEquals(0, favoritedPage().getTotal());

        jdbcTemplate.update("UPDATE picture SET isDelete = 0 WHERE id = ?", PICTURE_ID);
        assertEquals(1, likedPage().getTotal());
        assertEquals(1, favoritedPage().getTotal());

        jdbcTemplate.update("UPDATE picture SET reviewStatus = 0 WHERE id = ?", PICTURE_ID);
        assertEquals(0, likedPage().getTotal());
        assertEquals(0, favoritedPage().getTotal());

        jdbcTemplate.update("UPDATE picture SET reviewStatus = 1, spaceId = 3001 WHERE id = ?", PICTURE_ID);
        assertEquals(0, likedPage().getTotal());
        assertEquals(0, favoritedPage().getTotal());

        jdbcTemplate.update("UPDATE picture SET spaceId = NULL WHERE id = ?", PICTURE_ID);
        assertEquals(1, likedPage().getTotal());
        assertEquals(1, favoritedPage().getTotal());
        assertEquals(1, count("picture_like"));
        assertEquals(1, count("picture_favorite"));

        PageRequest oversizedPage = new PageRequest();
        oversizedPage.setPageSize(21);
        assertThrows(BusinessException.class,
                () -> pictureInteractionService.listLikedPicturePage(oversizedPage, loginUser));
    }

    private Page<Picture> likedPage() {
        return pictureInteractionService.listLikedPicturePage(new PageRequest(), loginUser);
    }

    private Page<Picture> favoritedPage() {
        return pictureInteractionService.listFavoritedPicturePage(new PageRequest(), loginUser);
    }

    private void insertPicture(long pictureId, int reviewStatus, Long spaceId, int isDelete) {
        jdbcTemplate.update("INSERT INTO picture " +
                        "(id, url, name, userId, reviewStatus, spaceId, isDelete, likeCount, favoriteCount) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, 0, 0)",
                pictureId, "https://example.com/test.jpg", "test", USER_ID,
                reviewStatus, spaceId, isDelete);
    }

    private int count(String tableName) {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM " + tableName, Integer.class);
    }

    private long queryPictureCount(String columnName, long pictureId) {
        return jdbcTemplate.queryForObject("SELECT " + columnName + " FROM picture WHERE id = ?",
                Long.class, pictureId);
    }
}
