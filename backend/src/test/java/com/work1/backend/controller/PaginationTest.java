package com.work1.backend.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.work1.backend.support.ApiTestSupport;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 阶段 6（二期阶段 1）：分页。
 * 种子数据：7 个社团；张三 3 条申请；篮球社 3 名成员。
 */
class PaginationTest extends ApiTestSupport {

    @Test
    void clubsFirstPage() throws Exception {
        JsonNode data = getJson("/api/clubs?page=1&size=3", login("stu001")).path("data");
        assertEquals(3, data.path("list").size());
        assertEquals(7, data.path("total").asLong());
        assertEquals(1, data.path("page").asInt());
        assertEquals(3, data.path("size").asInt());
        assertEquals(3, data.path("pages").asInt());
    }

    @Test
    void clubsLastPage() throws Exception {
        JsonNode data = getJson("/api/clubs?page=3&size=3", login("stu001")).path("data");
        assertEquals(1, data.path("list").size(), "7 条数据按每页 3 条，第 3 页只剩 1 条");
        assertEquals(7, data.path("total").asLong());
    }

    @Test
    void sizeIsClamped() throws Exception {
        // 传 1000 应该被截断到 100，防止一次把整库拉出来
        JsonNode data = getJson("/api/clubs?page=1&size=1000", login("stu001")).path("data");
        assertEquals(100, data.path("size").asInt());
        assertEquals(7, data.path("list").size());
    }

    @Test
    void invalidPageFallsBackToFirst() throws Exception {
        JsonNode data = getJson("/api/clubs?page=0&size=3", login("stu001")).path("data");
        assertEquals(1, data.path("page").asInt());
        assertEquals(3, data.path("list").size());
    }

    @Test
    void myApplicationsPaging() throws Exception {
        String token = login("stu001");

        JsonNode first = getJson("/api/my/applications?page=1&size=2", token).path("data");
        assertEquals(3, first.path("total").asLong());
        assertEquals(2, first.path("list").size());
        assertEquals(2, first.path("pages").asInt());

        JsonNode second = getJson("/api/my/applications?page=2&size=2", token).path("data");
        assertEquals(1, second.path("list").size());
    }

    @Test
    void adminMembersPaging() throws Exception {
        String admin = login("admin01");

        JsonNode first = getJson("/api/admin/members?page=1&size=2", admin).path("data");
        assertEquals(3, first.path("total").asLong());
        assertEquals(2, first.path("list").size());
        // 第一页第一条仍然是管理员
        assertEquals("ADMIN", first.path("list").get(0).path("role").asText());

        JsonNode second = getJson("/api/admin/members?page=2&size=2", admin).path("data");
        assertEquals(1, second.path("list").size());
    }

    @Test
    void adminApplicationsPaging() throws Exception {
        String admin = login("admin03"); // 周洁：志愿者协会有 2 条待审批
        JsonNode data = getJson("/api/admin/applications?status=PENDING&page=1&size=1", admin).path("data");
        assertEquals(2, data.path("total").asLong());
        assertEquals(1, data.path("list").size());
        assertEquals(2, data.path("pages").asInt());
        assertTrue(data.path("list").get(0).path("status").asText().equals("PENDING"));
    }

    @Test
    void keywordComesWithPaging() throws Exception {
        // 分页参数和搜索条件要能同时生效
        JsonNode data = getJson("/api/clubs?keyword=文艺&page=1&size=2", login("stu001")).path("data");
        assertEquals(3, data.path("total").asLong());
        assertEquals(2, data.path("list").size());
        assertEquals(2, data.path("pages").asInt());
    }
}
