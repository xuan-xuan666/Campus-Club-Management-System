package com.work1.backend.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.work1.backend.support.ApiTestSupport;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 阶段 3（二期）：社团公告。
 * 种子数据：篮球社 2 条、摄影社 2 条、志愿者协会 1 条、编程协会 1 条。
 */
class PostTest extends ApiTestSupport {

    @Test
    void postsAreVisibleToEveryone() throws Exception {
        // 学生
        JsonNode asStudent = getJson("/api/clubs/1/posts", login("stu001"));
        assertEquals(2, totalOf(asStudent), "篮球社有 2 条公告");
        JsonNode first = listOf(asStudent).get(0);
        assertEquals("本周训练时间调整", first.path("title").asText());
        assertEquals("赵敏", first.path("authorName").asText());
        assertEquals("篮球社", first.path("clubName").asText());

        // 社团管理员（别的社团的）也能看
        assertEquals(2, totalOf(getJson("/api/clubs/1/posts", login("admin02"))));

        // 超管也能看
        assertEquals(2, totalOf(getJson("/api/clubs/1/posts", login("super"))));
    }

    @Test
    void adminSeesOwnClubPosts() throws Exception {
        JsonNode resp = getJson("/api/admin/posts", login("admin01"));
        assertEquals(2, totalOf(resp));
        assertTrue(listOf(resp).toString().contains("篮球社"));
    }

    @Test
    void createPost() throws Exception {
        String admin = login("admin01");

        JsonNode created = postJson("/api/admin/posts", admin,
                Map.of("title", "期末总结会", "content", "本周日晚上 8 点线上开会，总结这学期训练情况。"));
        assertEquals(200, created.path("code").asInt(), created.toString());

        JsonNode after = getJson("/api/clubs/1/posts", login("stu001"));
        assertEquals(3, totalOf(after), "发布后应该变成 3 条");
        assertEquals("期末总结会", listOf(after).get(0).path("title").asText(), "最新的排在最前面");
    }

    @Test
    void deletePost() throws Exception {
        String admin = login("admin01");
        long postId = postJson("/api/admin/posts", admin,
                Map.of("title", "临时公告", "content", "这条待会会被删掉。"))
                .path("data").asLong();
        assertEquals(3, totalOf(getJson("/api/clubs/1/posts", admin)));

        JsonNode del = deleteJson("/api/admin/posts/" + postId, admin);
        assertEquals(200, del.path("code").asInt());
        assertEquals(2, totalOf(getJson("/api/clubs/1/posts", admin)));

        // 再删一次：已经不存在
        assertEquals(404, deleteJson("/api/admin/posts/" + postId, admin).path("code").asInt());
    }

    @Test
    void cannotDeleteOtherClubsPost() throws Exception {
        // 摄影社(id=2) 的第一条公告
        long otherPostId = listOf(getJson("/api/clubs/2/posts", login("admin01"))).get(0).path("id").asLong();

        JsonNode resp = deleteJson("/api/admin/posts/" + otherPostId, login("admin01"));
        assertEquals(403, resp.path("code").asInt());
        assertEquals("无权删除其他社团的公告", resp.path("message").asText());
    }

    @Test
    void studentCannotPublish() throws Exception {
        JsonNode resp = postJson("/api/admin/posts", login("stu001"),
                Map.of("title", "学生能发吗", "content", "应该不行"));
        assertEquals(403, resp.path("code").asInt());
    }

    @Test
    void titleIsRequired() throws Exception {
        JsonNode resp = postJson("/api/admin/posts", login("admin01"),
                Map.of("title", "", "content", "内容"));
        assertEquals(400, resp.path("code").asInt());
        assertEquals("公告标题不能为空", resp.path("message").asText());
    }

    @Test
    void unknownClubReturns404() throws Exception {
        assertEquals(404, getJson("/api/clubs/999/posts", login("stu001")).path("code").asInt());
    }
}
