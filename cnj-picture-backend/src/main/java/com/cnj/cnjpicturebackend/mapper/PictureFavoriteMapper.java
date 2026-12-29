package com.cnj.cnjpicturebackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cnj.cnjpicturebackend.model.entity.Picture;
import com.cnj.cnjpicturebackend.model.entity.PictureFavorite;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Collection;
import java.util.List;

/**
 * 图片收藏关系 Mapper
 */
public interface PictureFavoriteMapper extends BaseMapper<PictureFavorite> {

    @Insert("INSERT IGNORE INTO picture_favorite (userId, pictureId, createTime) " +
            "VALUES (#{userId}, #{pictureId}, NOW())")
    int insertIgnore(@Param("userId") Long userId, @Param("pictureId") Long pictureId);

    @Delete("DELETE FROM picture_favorite WHERE userId = #{userId} AND pictureId = #{pictureId}")
    int deleteByUserIdAndPictureId(@Param("userId") Long userId, @Param("pictureId") Long pictureId);

    @Select({"<script>",
            "SELECT pictureId FROM picture_favorite",
            "WHERE userId = #{userId} AND pictureId IN",
            "<foreach collection='pictureIds' item='pictureId' open='(' separator=',' close=')'>",
            "#{pictureId}",
            "</foreach>",
            "</script>"})
    List<Long> selectPictureIds(@Param("userId") Long userId,
                                @Param("pictureIds") Collection<Long> pictureIds);

    @Select("SELECT p.* FROM picture_favorite pf " +
            "INNER JOIN picture p ON p.id = pf.pictureId " +
            "WHERE pf.userId = #{userId} " +
            "AND p.spaceId IS NULL AND p.reviewStatus = 1 AND p.isDelete = 0 " +
            "ORDER BY pf.createTime DESC, pf.id DESC")
    Page<Picture> selectPublicPicturePage(Page<Picture> page, @Param("userId") Long userId);
}
