package com.cnj.cnjpicturebackend.mapper;

import com.cnj.cnjpicturebackend.model.entity.Picture;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
* @author Administrator
* @description 针对表【picture(图片)】的数据库操作Mapper
* @createDate 2025-05-13 17:20:23
* @Entity com.cnj.cnjpicturebackend.model.entity.Picture
*/
public interface PictureMapper extends BaseMapper<Picture> {

    @Update("UPDATE picture SET likeCount = likeCount + 1 " +
            "WHERE id = #{pictureId} AND spaceId IS NULL AND reviewStatus = 1 AND isDelete = 0")
    int incrementLikeCount(@Param("pictureId") Long pictureId);

    @Update("UPDATE picture SET likeCount = GREATEST(likeCount - 1, 0) " +
            "WHERE id = #{pictureId} AND spaceId IS NULL AND reviewStatus = 1 AND isDelete = 0")
    int decrementLikeCount(@Param("pictureId") Long pictureId);

    @Update("UPDATE picture SET favoriteCount = favoriteCount + 1 " +
            "WHERE id = #{pictureId} AND spaceId IS NULL AND reviewStatus = 1 AND isDelete = 0")
    int incrementFavoriteCount(@Param("pictureId") Long pictureId);

    @Update("UPDATE picture SET favoriteCount = GREATEST(favoriteCount - 1, 0) " +
            "WHERE id = #{pictureId} AND spaceId IS NULL AND reviewStatus = 1 AND isDelete = 0")
    int decrementFavoriteCount(@Param("pictureId") Long pictureId);

    @Update("UPDATE picture SET viewCount = viewCount + #{delta} WHERE id = #{pictureId}")
    int incrementViewCount(@Param("pictureId") Long pictureId, @Param("delta") Long delta);

    @Update("UPDATE picture SET downloadCount = downloadCount + #{delta} WHERE id = #{pictureId}")
    int incrementDownloadCount(@Param("pictureId") Long pictureId, @Param("delta") Long delta);
}
