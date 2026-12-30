package com.cnj.cnjpicturebackend.model.enums;

import lombok.Getter;

/**
 * 图片统计类型及 Redis Key。
 */
@Getter
public enum PictureStatTypeEnum {

    VIEW("view", "cnjpicture:stats:view"),
    DOWNLOAD("download", "cnjpicture:stats:download");

    private final String code;
    private final String keyPrefix;

    PictureStatTypeEnum(String code, String keyPrefix) {
        this.code = code;
        this.keyPrefix = keyPrefix;
    }

    public String getDeltaKey() {
        return keyPrefix + ":delta";
    }

    public String getProcessingKey() {
        return keyPrefix + ":processing";
    }

    public String getProcessingBatchKey() {
        return keyPrefix + ":processing:batch";
    }

    public String getRankKey() {
        return keyPrefix + ":rank";
    }

    public String getDedupKey(Long pictureId, String principal) {
        return keyPrefix + ":dedup:" + pictureId + ":" + principal;
    }
}
