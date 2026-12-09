package com.work1.backend.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.work1.backend.support.ApiTestSupport;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 阶段 2（二期）：超级管理员 + 社团创建/编辑/启停。
 * <p>
 * 种子数据：super / 123456；7 个社团全部启用。
 */
class SuperClubTest extends ApiTestSupport {

    private Map<String, Object> createBody(String name, String adminUsername) {
        return Map.of(
                "name", name,
                "category", "文艺",
                "description", "每周一次练习",
                "adminUsername", adminUsername,
                "adminRealName", "钱老师",
                "adminPassword", "123456"
        );
    }

    @Test
    void superCanListAllClubs() throws Exception {
        JsonNode resp = getJson("/api/super/clubs", login("super"));
        assertEquals(200, resp.path("code").asInt());
        assertEquals(7, totalOf(resp), "超管能看到全部社团");
    }

    @Test
    void createClubAlsoCreatesAdminAccount() throws Exception {
        String superToken = login("super");

        JsonNode created = postJson("/api/super/clubs", superToken, createBody("书法社", "admin08"));
        assertEquals(200, created.path("code").asInt(), created.toString());
        long clubId = created.path("data").asLong();

        // 1. 广场里多了这个社团
        assertEquals(8, totalOf(getJson("/api/clubs", login("stu001"))));

        // 2. 新建的管理员账号可以直接登录，角色是社团管理员
        String adminToken = login("admin08");
        JsonNode me = getJson("/api/auth/me", adminToken).path("data");
        assertEquals("CLUB_ADMIN", me.path("role").asText());
        assertEquals("钱老师", me.path("realName").asText());

        // 3. 他的社团就是这个新社团，成员名单里已经有他自己
        JsonNode myClub = getJson("/api/admin/myclub", adminToken).path("data");
        assertEquals(clubId, myClub.path("id").asLong());
        assertEquals("书法社", myClub.path("name").asText());
        assertEquals(1, myClub.path("memberCount").asInt());
    }

    @Test
    void duplicateClubNameIsRejected() throws Exception {
        JsonNode resp = postJson("/api/super/clubs", login("super"), createBody("篮球社", "admin09"));
        assertEquals(4001, resp.path("code").asInt());
        assertTrue(resp.path("message").asText().contains("社团名称已存在"));
    }

    @Test
    void duplicateAdminUsernameIsRejected() throws Exception {
        JsonNode resp = postJson("/api/super/clubs", login("super"), createBody("围棋社", "admin01"));
        assertEquals(4001, resp.path("code").asInt());
        assertTrue(resp.path("message").asText().contains("管理员账号已存在"));
    }

    @Test
    void createClubValidatesInput() throws Exception {
        JsonNode resp = postJson("/api/super/clubs", login("super"), createBody("", "admin10"));
        assertEquals(400, resp.path("code").asInt());
        assertEquals("社团名称不能为空", resp.path("message").asText());
    }

    @Test
    void updateClubInfo() throws Exception {
        long clubId = postJson("/api/super/clubs", login("super"), createBody("书法社", "admin08"))
                .path("data").asLong();

        JsonNode updated = putJson("/api/super/clubs/" + clubId, login("super"),
                Map.of("name", "书法协会", "category", "学术", "description", "改名了"));
        assertEquals(200, updated.path("code").asInt(), updated.toString());

        JsonNode detail = getJson("/api/clubs/" + clubId, login("stu001")).path("data");
        assertEquals("书法协会", detail.path("name").asText());
        assertEquals("学术", detail.path("category").asText());
    }

    @Test
    void renameToExistingNameIsRejected() throws Exception {
        JsonNode resp = putJson("/api/super/clubs/2", login("super"),
                Map.of("name", "篮球社", "category", "文艺", "description", "想改名"));
        assertEquals(4001, resp.path("code").asInt());
        assertTrue(resp.path("message").asText().contains("社团名称已存在"));
    }

    @Test
    void disableClubHidesItFromSquare() throws Exception {
        String superToken = login("super");

        JsonNode off = postJson("/api/super/clubs/7/status", superToken, Map.of("status", 0));
        assertEquals(200, off.path("code").asInt());

        // 广场只剩 6 个，但超管列表仍是 7 个
        assertEquals(6, totalOf(getJson("/api/clubs", login("stu001"))));
        assertEquals(7, totalOf(getJson("/api/super/clubs", superToken)));

        JsonNode on = postJson("/api/super/clubs/7/status", superToken, Map.of("status", 1));
        assertEquals(200, on.path("code").asInt());
        assertEquals(7, totalOf(getJson("/api/clubs", login("stu001"))));
    }

    @Test
    void onlySuperAdminCanAccess() throws Exception {
        assertEquals(403, getJson("/api/super/clubs", login("admin01")).path("code").asInt());
        assertEquals(403, getJson("/api/super/clubs", login("stu001")).path("code").asInt());
    }

    @Test
    void superAdminCannotUseClubAdminApi() throws Exception {
        // 双向隔离：超管不是任何社团的管理员，进 /api/admin/** 也要被拦
        assertEquals(403, getJson("/api/admin/myclub", login("super")).path("code").asInt());
    }

    @Test
    void unknownClubIsRejected() throws Exception {
        assertEquals(404, postJson("/api/super/clubs/999/status", login("super"), Map.of("status", 0))
                .path("code").asInt());
        assertEquals(404, putJson("/api/super/clubs/999", login("super"),
                Map.of("name", "不存在", "category", "文艺")).path("code").asInt());
    }

    @Test
    void invalidStatusIsRejected() throws Exception {
        JsonNode resp = postJson("/api/super/clubs/1/status", login("super"), Map.of("status", 5));
        assertEquals(400, resp.path("code").asInt());
    }
}
