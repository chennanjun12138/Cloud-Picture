-- 图片浏览量、下载量统计独立迁移脚本。
-- 历史图片的统计值从 0 开始，不修改或删除既有数据。
-- 请在备份后人工执行，应用不会自动执行本脚本。

ALTER TABLE picture
    ADD COLUMN viewCount BIGINT DEFAULT 0 NOT NULL COMMENT '浏览量',
    ADD COLUMN downloadCount BIGINT DEFAULT 0 NOT NULL COMMENT '下载量';

-- 同步批次去重记录：同一批次、统计类型和图片只能成功落库一次。
CREATE TABLE picture_stat_sync_record
(
    id         BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'id',
    batchId    VARCHAR(64) NOT NULL COMMENT '同步批次 ID',
    statType   VARCHAR(16) NOT NULL COMMENT '统计类型：view/download',
    pictureId  BIGINT      NOT NULL COMMENT '图片 id',
    delta      BIGINT      NOT NULL COMMENT '本批次增量',
    createTime DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
    UNIQUE KEY uk_picture_stat_sync_batch (batchId, statType, pictureId),
    INDEX idx_picture_stat_sync_pictureId (pictureId),
    INDEX idx_picture_stat_sync_createTime (createTime)
) COMMENT '图片统计增量同步记录' COLLATE = utf8mb4_unicode_ci;
