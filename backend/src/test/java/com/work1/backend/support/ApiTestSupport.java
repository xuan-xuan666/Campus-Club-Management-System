package com.work1.backend.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

/**
 * 集成测试基类：
 * - 启动完整上下文（需要本地 MySQL 已导入 data.sql）
 * - @Transactional + @Rollback：每个用例结束自动回滚，不污染演示数据
 * - 统一 UTF-8 解码（MockHttpServletResponse 默认按 ISO-8859-1 取字符串，中文会乱码）
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Rollback
public abstract class ApiTestSupport {

    protected static final String DEFAULT_PASSWORD = "123456";

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    /** 登录并返回 token */
    protected String login(String username) throws Exception {
        return login(username, DEFAULT_PASSWORD);
    }

    protected String login(String username, String password) throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("username", username, "password", password));
        String resp = perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body));
        return objectMapper.readTree(resp).path("data").path("token").asText();
    }

    protected JsonNode getJson(String path, String token) throws Exception {
        return objectMapper.readTree(perform(get(path).header("Authorization", "Bearer " + token)));
    }

    protected JsonNode postJson(String path, String token, Object body) throws Exception {
        MockHttpServletRequestBuilder req = post(path).header("Authorization", "Bearer " + token);
        if (body != null) {
            req = req.contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(body));
        }
        return objectMapper.readTree(perform(req));
    }

    protected JsonNode putJson(String path, String token, Object body) throws Exception {
        MockHttpServletRequestBuilder req = put(path).header("Authorization", "Bearer " + token);
        if (body != null) {
            req = req.contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(body));
        }
        return objectMapper.readTree(perform(req));
    }

    protected JsonNode deleteJson(String path, String token) throws Exception {
        return objectMapper.readTree(perform(delete(path).header("Authorization", "Bearer " + token)));
    }

    protected String perform(MockHttpServletRequestBuilder req) throws Exception {
        return mockMvc.perform(req).andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
    }

    /**
     * 从响应里取出列表数据。
     * 分页接口返回 {list,total,page,size,pages}，非分页接口直接是数组，这里统一处理。
     */
    protected JsonNode listOf(JsonNode response) {
        JsonNode data = response.path("data");
        return data.has("list") ? data.path("list") : data;
    }

    /** 分页接口的总条数 */
    protected long totalOf(JsonNode response) {
        return response.path("data").path("total").asLong();
    }
}
