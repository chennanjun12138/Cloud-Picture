DROP TABLE IF EXISTS picture_stat_sync_record;
DROP TABLE IF EXISTS user;
DROP TABLE IF EXISTS picture_like;
DROP TABLE IF EXISTS picture_favorite;
DROP TABLE IF EXISTS picture;

CREATE TABLE picture (
    id BIGINT PRIMARY KEY,
    url VARCHAR(512),
    name VARCHAR(128),
    introduction VARCHAR(512),
    category VARCHAR(64),
    tags VARCHAR(512),
    picSize BIGINT,
    picWidth INT,
    picHeight INT,
    picScale DOUBLE,
    picFormat VARCHAR(32),
    userId BIGINT,
    createTime DATETIME,
    editTime DATETIME,
    updateTime DATETIME,
    isDelete TINYINT DEFAULT 0 NOT NULL,
    reviewStatus INT DEFAULT 0,
    reviewMessage VARCHAR(512),
    reviewerId BIGINT,
    reviewTime DATETIME,
    thumbnailUrl VARCHAR(512),
    spaceId BIGINT,
    picColor VARCHAR(16),
    likeCount BIGINT DEFAULT 0 NOT NULL,
    favoriteCount BIGINT DEFAULT 0 NOT NULL,
    viewCount BIGINT DEFAULT 0 NOT NULL,
    downloadCount BIGINT DEFAULT 0 NOT NULL
);

CREATE TABLE picture_like (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    userId BIGINT NOT NULL,
    pictureId BIGINT NOT NULL,
    createTime DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT uk_picture_like_user_picture UNIQUE (userId, pictureId)
);
CREATE INDEX idx_picture_like_pictureId ON picture_like (pictureId);
CREATE INDEX idx_picture_like_user_createTime ON picture_like (userId, createTime);

CREATE TABLE picture_favorite (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    userId BIGINT NOT NULL,
    pictureId BIGINT NOT NULL,
    createTime DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT uk_picture_favorite_user_picture UNIQUE (userId, pictureId)
);
CREATE INDEX idx_picture_favorite_pictureId ON picture_favorite (pictureId);
CREATE INDEX idx_picture_favorite_user_createTime ON picture_favorite (userId, createTime);

CREATE TABLE user (
    id BIGINT PRIMARY KEY,
    userAccount VARCHAR(256),
    userPassword VARCHAR(512),
    userName VARCHAR(256),
    userAvatar VARCHAR(1024),
    userProfile VARCHAR(512),
    userRole VARCHAR(256),
    editTime DATETIME,
    createTime DATETIME,
    updateTime DATETIME,
    isDelete TINYINT DEFAULT 0 NOT NULL,
    vipExpireTime DATETIME,
    vipCode VARCHAR(128),
    vipNumber BIGINT
);

CREATE TABLE picture_stat_sync_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    batchId VARCHAR(64) NOT NULL,
    statType VARCHAR(16) NOT NULL,
    pictureId BIGINT NOT NULL,
    delta BIGINT NOT NULL,
    createTime DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT uk_picture_stat_sync_batch UNIQUE (batchId, statType, pictureId)
);
CREATE INDEX idx_picture_stat_sync_pictureId ON picture_stat_sync_record (pictureId);
CREATE INDEX idx_picture_stat_sync_createTime ON picture_stat_sync_record (createTime);
