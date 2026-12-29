package com.cnj.cnjpicturebackend.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnj.cnjpicturebackend.common.BaseResponse;
import com.cnj.cnjpicturebackend.common.PageRequest;
import com.cnj.cnjpicturebackend.common.ResultUtils;
import com.cnj.cnjpicturebackend.exception.BusinessException;
import com.cnj.cnjpicturebackend.exception.ErrorCode;
import com.cnj.cnjpicturebackend.exception.ThrowUtils;
import com.cnj.cnjpicturebackend.model.dto.picture.PictureFavoriteRequest;
import com.cnj.cnjpicturebackend.model.dto.picture.PictureLikeRequest;
import com.cnj.cnjpicturebackend.model.entity.Picture;
import com.cnj.cnjpicturebackend.model.entity.User;
import com.cnj.cnjpicturebackend.model.vo.PictureInteractionStatusVO;
import com.cnj.cnjpicturebackend.model.vo.PictureVO;
import com.cnj.cnjpicturebackend.service.PictureInteractionService;
import com.cnj.cnjpicturebackend.service.PictureService;
import com.cnj.cnjpicturebackend.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 图片点赞、收藏接口
 */
@RestController
@RequestMapping("/picture")
public class PictureInteractionController {

    @Resource
    private PictureInteractionService pictureInteractionService;

    @Resource
    private PictureService pictureService;

    @Resource
    private UserService userService;

    @PostMapping("/like")
    public BaseResponse<Boolean> likePicture(@RequestBody PictureLikeRequest likeRequest,
                                             HttpServletRequest request) {
        ThrowUtils.throwIf(likeRequest == null, ErrorCode.PARAMS_ERROR);
        User loginUser = userService.getLoginUser(request);
        boolean result = pictureInteractionService.likePicture(
                likeRequest.getPictureId(), likeRequest.getLiked(), loginUser);
        return ResultUtils.success(result);
    }

    @PostMapping("/favorite")
    public BaseResponse<Boolean> favoritePicture(@RequestBody PictureFavoriteRequest favoriteRequest,
                                                 HttpServletRequest request) {
        ThrowUtils.throwIf(favoriteRequest == null, ErrorCode.PARAMS_ERROR);
        User loginUser = userService.getLoginUser(request);
        boolean result = pictureInteractionService.favoritePicture(
                favoriteRequest.getPictureId(), favoriteRequest.getFavorite(), loginUser);
        return ResultUtils.success(result);
    }

    @GetMapping("/interaction/status")
    public BaseResponse<PictureInteractionStatusVO> getInteractionStatus(
            @RequestParam Long pictureId, HttpServletRequest request) {
        User loginUser = getLoginUserOrNull(request);
        return ResultUtils.success(pictureInteractionService.getInteractionStatus(pictureId, loginUser));
    }

    @PostMapping("/like/list/page/vo")
    public BaseResponse<Page<PictureVO>> listLikedPictureVOByPage(
            @RequestBody PageRequest pageRequest, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        Page<Picture> picturePage = pictureInteractionService.listLikedPicturePage(pageRequest, loginUser);
        return ResultUtils.success(pictureService.getPictureVOPage(picturePage, request));
    }

    @PostMapping("/favorite/list/page/vo")
    public BaseResponse<Page<PictureVO>> listFavoritedPictureVOByPage(
            @RequestBody PageRequest pageRequest, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        Page<Picture> picturePage = pictureInteractionService.listFavoritedPicturePage(pageRequest, loginUser);
        return ResultUtils.success(pictureService.getPictureVOPage(picturePage, request));
    }

    private User getLoginUserOrNull(HttpServletRequest request) {
        try {
            return userService.getLoginUser(request);
        } catch (BusinessException e) {
            if (e.getCode() == ErrorCode.NOT_LOGIN_ERROR.getCode()) {
                return null;
            }
            throw e;
        }
    }
}
