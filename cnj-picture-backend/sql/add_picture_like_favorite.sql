-- 图片点赞、收藏功能独立迁移脚本（需人工执行，不由应用自动执行）

ALTER TABLE picture
    ADD COLUMN likeCount BIGINT DEFAULT 0 NOT NULL COMMENT '点赞数',
    ADD COLUMN favoriteCount BIGINT DEFAULT 0 NOT NULL COMMENT '收藏数';

CREATE TABLE picture_like
(
    id         BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'id',
    userId     BIGINT   NOT NULL COMMENT '用户 id',
    pictureId  BIGINT   NOT NULL COMMENT '图片 id',
    createTime DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
    UNIQUE KEY uk_picture_like_user_picture (userId, pictureId),
    INDEX idx_picture_like_pictureId (pictureId),
    INDEX idx_picture_like_user_createTime (userId, createTime)
) COMMENT '图片点赞关系' COLLATE = utf8mb4_unicode_ci;

CREATE TABLE picture_favorite
(
    id         BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'id',
    userId     BIGINT   NOT NULL COMMENT '用户 id',
    pictureId  BIGINT   NOT NULL COMMENT '图片 id',
    createTime DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
    UNIQUE KEY uk_picture_favorite_user_picture (userId, pictureId),
    INDEX idx_picture_favorite_pictureId (pictureId),
    INDEX idx_picture_favorite_user_createTime (userId, createTime)
) COMMENT '图片收藏关系' COLLATE = utf8mb4_unicode_ci;
