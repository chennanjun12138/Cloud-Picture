package com.cnj.cnjpicturebackend.api.aliyunai.model;

import cn.hutool.core.annotation.Alias;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 创建扩图任务请求（qwen-image-3.0）
 */
@Data
public class CreateOutPaintingTaskRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 模型名称
     */
    private String model = "qwen-image-3.0";

    /**
     * 输入信息
     */
    private Input input;

    /**
     * 图像生成参数
     */
    private Parameters parameters;

    @Data
    public static class Input {
        /**
         * 当前仅支持单轮对话
         */
        private List<Message> messages;
    }

    @Data
    public static class Message {
        /**
         * 固定为 user
         */
        private String role;

        /**
         * 图片和扩图提示词
         */
        private List<Content> content;
    }

    @Data
    public static class Content {
        /**
         * 原图 URL 或 Base64
         */
        private String image;

        /**
         * 扩图提示词
         */
        private String text;
    }

    @Data
    public static class Parameters implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 输出分辨率，格式为 宽*高，例如 2048*1152
         */
        private String size;

        /**
         * 输出图片数量
         */
        private Integer n;

        /**
         * 是否开启提示词智能改写
         */
        @Alias("prompt_extend")
        private Boolean promptExtend;

        /**
         * 是否添加水印
         */
        private Boolean watermark;
    }
}
