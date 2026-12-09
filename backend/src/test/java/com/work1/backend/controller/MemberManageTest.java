package com.work1.backend.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.work1.backend.support.ApiTestSupport;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 阶段 4（二期）：成员管理。
 * <p>
 * 种子数据：篮球社(id=1) 成员是 赵敏(4, ADMIN)、李四(2)、孙悦(12)；
 * 张三(1) 不是任何社团成员。
 */
class MemberManageTest extends ApiTestSupport {

    @Test
    void studentLeavesClubThenCanReapply() throws Exception {
        String liu = login("stu002");
        // /api/my/clubs 是非分页接口，直接返回数组
        assertEquals(1, listOf(getJson("/api/my/clubs", liu)).size());

        JsonNode left = postJson("/api/my/clubs/1/leave", liu, null);
        assertEquals(200, left.path("code").asInt(), left.toString());

        // 1. 我的社团清空
        assertEquals(0, listOf(getJson("/api/my/clubs", liu)).size());

        // 2. 广场里回到"未申请"
        assertEquals("NONE", getJson("/api/clubs/1", liu).path("data").path("myStatus").asText());

        // 3. 申请记录变成已撤回（不是删掉，方便追溯）
        boolean found = false;
        for (JsonNode a : listOf(getJson("/api/my/applications", liu))) {
            if (a.path("clubId").asLong() == 1) {
                found = true;
                assertEquals("CANCELLED", a.path("status").asText());
            }
        }
        assertTrue(found, "退出后申请记录应保留并置为 CANCELLED");

        // 4. 可以重新申请
        assertEquals(200, postJson("/api/clubs/1/apply", liu, java.util.Map.of("reason", "想重新加入"))
                .path("code").asInt());
    }

    @Test
    void leaveWhenNotMember() throws Exception {
        JsonNode resp = postJson("/api/my/clubs/1/leave", login("stu001"), null);
        assertEquals(4001, resp.path("code").asInt());
        assertEquals("你还不是该社团成员", resp.path("message").asText());
    }

    @Test
    void clubAdminCannotLeaveViaStudentApi() throws Exception {
        JsonNode resp = postJson("/api/my/clubs/1/leave", login("admin01"), null);
        assertEquals(403, resp.path("code").asInt());
        assertEquals("只有学生可以退出社团", resp.path("message").asText());
    }

    @Test
    void adminRemovesMember() throws Exception {
        String admin = login("admin01");
        assertEquals(3, totalOf(getJson("/api/admin/members", admin)));

        JsonNode resp = deleteJson("/api/admin/members/2", admin);
        assertEquals(200, resp.path("code").asInt(), resp.toString());

        assertEquals(2, totalOf(getJson("/api/admin/members", admin)));

        // 被移除的人：社团广场状态回到未申请，且申请记录变成已撤回
        String liu = login("stu002");
        assertEquals("NONE", getJson("/api/clubs/1", liu).path("data").path("myStatus").asText());
        for (JsonNode a : listOf(getJson("/api/my/applications", liu))) {
            if (a.path("clubId").asLong() == 1) {
                assertEquals("CANCELLED", a.path("status").asText());
            }
        }
    }

    @Test
    void adminCannotRemoveSelf() throws Exception {
        JsonNode resp = deleteJson("/api/admin/members/4", login("admin01"));
        assertEquals(4001, resp.path("code").asInt());
        assertEquals("不能移除自己，如需离开请先转让管理员", resp.path("message").asText());
    }

    @Test
    void cannotRemoveNonMember() throws Exception {
        JsonNode resp = deleteJson("/api/admin/members/1", login("admin01"));
        assertEquals(4001, resp.path("code").asInt());
        assertEquals("该用户不是你社团的成员", resp.path("message").asText());
    }

    @Test
    void transferAdmin() throws Exception {
        String oldAdmin = login("admin01");
        JsonNode resp = postJson("/api/admin/members/2/transfer-admin", oldAdmin, null);
        assertEquals(200, resp.path("code").asInt(), resp.toString());

        // 新管理员（李四）现在能进管理端，并且看到自己管理篮球社
        String newAdmin = login("stu002");
        JsonNode me = getJson("/api/auth/me", newAdmin).path("data");
        assertEquals("CLUB_ADMIN", me.path("role").asText());

        JsonNode myClub = getJson("/api/admin/myclub", newAdmin).path("data");
        assertEquals("篮球社", myClub.path("name").asText());

        // 成员角色互换：李四是 ADMIN，赵敏降为 MEMBER
        JsonNode members = listOf(getJson("/api/admin/members", newAdmin));
        assertEquals("ADMIN", members.get(0).path("role").asText());
        assertEquals("李四", members.get(0).path("realName").asText());
        boolean zhaoIsMember = false;
        for (JsonNode m : members) {
            if ("赵敏".equals(m.path("realName").asText())) {
                zhaoIsMember = true;
                assertEquals("MEMBER", m.path("role").asText());
            }
        }
        assertTrue(zhaoIsMember);

        // 原管理员已经降回学生，重新登录后进不了管理端
        String oldAdminAgain = login("admin01");
        assertEquals("STUDENT", getJson("/api/auth/me", oldAdminAgain).path("data").path("role").asText());
        assertEquals(403, getJson("/api/admin/myclub", oldAdminAgain).path("code").asInt());
    }

    @Test
    void cannotTransferToNonMember() throws Exception {
        JsonNode resp = postJson("/api/admin/members/1/transfer-admin", login("admin01"), null);
        assertEquals(4001, resp.path("code").asInt());
        assertEquals("只能转让给本社团的成员", resp.path("message").asText());
    }

    @Test
    void cannotTransferToSelf() throws Exception {
        JsonNode resp = postJson("/api/admin/members/4/transfer-admin", login("admin01"), null);
        assertEquals(4001, resp.path("code").asInt());
        assertEquals("不能转让给自己", resp.path("message").asText());
    }
}
