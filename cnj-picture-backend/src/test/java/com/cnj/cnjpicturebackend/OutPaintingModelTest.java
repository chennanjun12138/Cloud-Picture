package com.cnj.cnjpicturebackend;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.cnj.cnjpicturebackend.api.aliyunai.model.CreateOutPaintingTaskRequest;
import com.cnj.cnjpicturebackend.api.aliyunai.model.GetOutPaintingTaskResponse;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class OutPaintingModelTest {

    @Test
    void shouldSerializeQwenOutPaintingRequest() {
        CreateOutPaintingTaskRequest.Content image = new CreateOutPaintingTaskRequest.Content();
        image.setImage("https://example.com/original.png");
        CreateOutPaintingTaskRequest.Content text = new CreateOutPaintingTaskRequest.Content();
        text.setText("保持原图内容，向左右扩展为16:9");

        CreateOutPaintingTaskRequest.Message message = new CreateOutPaintingTaskRequest.Message();
        message.setRole("user");
        message.setContent(Arrays.asList(image, text));
        CreateOutPaintingTaskRequest.Input input = new CreateOutPaintingTaskRequest.Input();
        input.setMessages(Collections.singletonList(message));

        CreateOutPaintingTaskRequest.Parameters parameters = new CreateOutPaintingTaskRequest.Parameters();
        parameters.setSize("2048*1152");
        parameters.setN(1);
        parameters.setPromptExtend(true);
        parameters.setWatermark(false);

        CreateOutPaintingTaskRequest request = new CreateOutPaintingTaskRequest();
        request.setInput(input);
        request.setParameters(parameters);

        String json = JSONUtil.toJsonStr(request);
        JSONObject root = JSONUtil.parseObj(json);
        assertEquals("qwen-image-3.0", root.getStr("model"));

        JSONArray content = root.getJSONObject("input")
                .getJSONArray("messages")
                .getJSONObject(0)
                .getJSONArray("content");
        assertEquals("https://example.com/original.png", content.getJSONObject(0).getStr("image"));
        assertEquals("保持原图内容，向左右扩展为16:9", content.getJSONObject(1).getStr("text"));

        JSONObject parametersJson = root.getJSONObject("parameters");
        assertEquals("2048*1152", parametersJson.getStr("size"));
        assertEquals(1, parametersJson.getInt("n"));
        assertTrue(parametersJson.getBool("prompt_extend"));
        assertFalse(parametersJson.getBool("watermark"));
        assertFalse(json.contains("image_url"));
        assertFalse(json.contains("x_scale"));
    }

    @Test
    void shouldReadImageUrlFromQwenTaskResponse() {
        String body = "{\"output\":{\"task_id\":\"task-1\",\"task_status\":\"SUCCEEDED\","
                + "\"choices\":[{\"finish_reason\":\"stop\",\"message\":{\"role\":\"assistant\","
                + "\"content\":[{\"image\":\"https://example.com/result.png\",\"type\":\"image\"}]}}]},"
                + "\"request_id\":\"request-1\"}";

        GetOutPaintingTaskResponse response = JSONUtil.toBean(body, GetOutPaintingTaskResponse.class);

        assertEquals("request-1", response.getRequestId());
        assertEquals("task-1", response.getOutput().getTaskId());
        assertEquals("SUCCEEDED", response.getOutput().getTaskStatus());
        assertEquals("https://example.com/result.png", response.getOutput().getOutputImageUrl());
    }

    @Test
    void shouldHandlePendingAndEmptyTaskResponse() {
        GetOutPaintingTaskResponse pending = JSONUtil.toBean(
                "{\"output\":{\"task_status\":\"RUNNING\"}}", GetOutPaintingTaskResponse.class);
        assertNull(pending.getOutput().getOutputImageUrl());

        GetOutPaintingTaskResponse empty = JSONUtil.toBean(
                "{\"output\":{\"task_status\":\"SUCCEEDED\",\"choices\":[]}}",
                GetOutPaintingTaskResponse.class);
        assertNull(empty.getOutput().getOutputImageUrl());
    }
}
