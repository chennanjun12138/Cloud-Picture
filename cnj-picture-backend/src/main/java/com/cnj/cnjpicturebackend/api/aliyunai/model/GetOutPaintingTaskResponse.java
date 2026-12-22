package com.cnj.cnjpicturebackend.api.aliyunai.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 查询扩图任务响应类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GetOutPaintingTaskResponse {

    /**
     * 请求唯一标识
     */
    private String requestId;

    /**
     * 输出信息
     */
    private Output output;

    /**
     * 表示任务的输出信息
     */
    @Data
    public static class Output {

        /**
         * 任务 ID
         */
        private String taskId;

        /**
         * 任务状态
         * <ul>
         *     <li>PENDING：排队中</li>
         *     <li>RUNNING：处理中</li>
         *     <li>SUSPENDED：挂起</li>
         *     <li>SUCCEEDED：执行成功</li>
         *     <li>FAILED：执行失败</li>
         *     <li>UNKNOWN：任务不存在或状态未知</li>
         * </ul>
         */
        private String taskStatus;

        /**
         * 提交时间
         * 格式：YYYY-MM-DD HH:mm:ss.SSS
         */
        private String submitTime;

        /**
         * 调度时间
         * 格式：YYYY-MM-DD HH:mm:ss.SSS
         */
        private String scheduledTime;

        /**
         * 结束时间
         * 格式：YYYY-MM-DD HH:mm:ss.SSS
         */
        private String endTime;

        /**
         * 输出图像的 URL
         */
        private String outputImageUrl;

        /**
         * qwen-image-3.0 的生成结果
         */
        private List<Choice> choices;

        /**
         * 同时兼容旧模型和新模型的图片地址
         */
        public String getOutputImageUrl() {
            if (outputImageUrl != null && !outputImageUrl.isEmpty()) {
                return outputImageUrl;
            }
            if (choices == null || choices.isEmpty()) {
                return null;
            }
            for (Choice choice : choices) {
                if (choice == null || choice.getMessage() == null) {
                    continue;
                }
                List<Content> contentList = choice.getMessage().getContent();
                if (contentList == null || contentList.isEmpty()) {
                    continue;
                }
                for (Content content : contentList) {
                    if (content != null && content.getImage() != null && !content.getImage().isEmpty()) {
                        return content.getImage();
                    }
                }
            }
            return null;
        }

        /**
         * 接口错误码
         * <p>接口成功请求不会返回该参数</p>
         */
        private String code;

        /**
         * 接口错误信息
         * <p>接口成功请求不会返回该参数</p>
         */
        private String message;

        /**
         * 任务指标信息
         */
        private TaskMetrics taskMetrics;
    }

    /**
     * 生成结果选项
     */
    @Data
    public static class Choice {
        private String finishReason;
        private Message message;
    }

    /**
     * 模型返回消息
     */
    @Data
    public static class Message {
        private String role;
        private List<Content> content;
    }

    /**
     * 消息内容
     */
    @Data
    public static class Content {
        /**
         * 生成的图片 URL
         */
        private String image;
        private String type;
    }

    /**
     * 表示任务的统计信息
     */
    @Data
    public static class TaskMetrics {

        /**
         * 总任务数
         */
        private Integer total;

        /**
         * 成功任务数
         */
        private Integer succeeded;

        /**
         * 失败任务数
         */
        private Integer failed;
    }
}