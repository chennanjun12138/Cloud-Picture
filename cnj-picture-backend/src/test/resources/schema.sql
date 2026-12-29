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
    favoriteCount BIGINT DEFAULT 0 NOT NULL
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
