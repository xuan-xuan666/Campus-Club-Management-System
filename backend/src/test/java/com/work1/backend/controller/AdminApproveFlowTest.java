package com.work1.backend.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.work1.backend.support.ApiTestSupport;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 阶段 5 集成测试：管理员审批。
 * <p>
 * 种子数据（club_apply）：
 * id=1 李四 -> 篮球社 APPROVED
 * id=2 张三 -> 篮球社 PENDING （admin01 赵敏 管理）
 * id=3 张三 -> 摄影社 PENDING （admin02 孙强 管理）
 * id=4 王五 -> 志愿者协会 PENDING （admin03 周洁 管理）
 */
class AdminApproveFlowTest extends ApiTestSupport {

    @Test
    void pendingListOnlyShowsMyClub() throws Exception {
        JsonNode response = getJson("/api/admin/applications", login("admin01"));
        assertEquals(1, totalOf(response), "admin01 只应看到篮球社的待审批申请");
        JsonNode item = listOf(response).get(0);
        assertEquals(2, item.path("id").asLong());
        assertEquals("张三", item.path("studentName").asText());
        assertEquals("篮球社", item.path("clubName").asText());
        assertEquals("待审批", item.path("statusText").asText());
    }

    @Test
    void approveTurnsApplicantIntoMember() throws Exception {
        String admin = login("admin01");

        JsonNode ok = postJson("/api/admin/applications/2/approve", admin, Map.of("remark", "欢迎加入"));
        assertEquals(200, ok.path("code").asInt());

        // 1. 学生视角：状态变成已加入（篮球社原有 3 人：赵敏、李四、孙悦）
        JsonNode detail = getJson("/api/clubs/1", login("stu001")).path("data");
        assertEquals("MEMBER", detail.path("myStatus").asText());
        assertEquals(4, detail.path("memberCount").asInt());

        // 2. 管理员视角：待审批清零
        JsonNode myClub = getJson("/api/admin/myclub", admin).path("data");
        assertEquals(0, myClub.path("pendingCount").asInt());
        assertEquals(4, myClub.path("memberCount").asInt());

        // 3. 成员表里真的多了张三
        JsonNode members = getJson("/api/admin/members", admin);
        assertEquals(4, totalOf(members));
        assertTrue(listOf(members).toString().contains("张三"));
    }

    @Test
    void approveTwiceOnlyCreatesOneMember() throws Exception {
        String admin = login("admin01");

        assertEquals(200, postJson("/api/admin/applications/2/approve", admin, null).path("code").asInt());

        JsonNode second = postJson("/api/admin/applications/2/approve", admin, null);
        assertEquals(4001, second.path("code").asInt());
        assertEquals("该申请已被处理，请刷新列表", second.path("message").asText());

        // 成员只有一条，不会因为重复点击插出两条
        JsonNode members = listOf(getJson("/api/admin/members", admin));
        long zhangSanCount = 0;
        for (JsonNode m : members) {
            if ("张三".equals(m.path("realName").asText())) {
                zhangSanCount++;
            }
        }
        assertEquals(1, zhangSanCount);
    }

    @Test
    void cannotApproveOtherClubsApply() throws Exception {
        // id=3 是摄影社（admin02）的申请，admin01 无权处理
        JsonNode resp = postJson("/api/admin/applications/3/approve", login("admin01"), null);
        assertEquals(403, resp.path("code").asInt());
        assertEquals("无权处理其他社团的申请", resp.path("message").asText());
    }

    @Test
    void rejectDoesNotCreateMember() throws Exception {
        String admin = login("admin02");
        JsonNode resp = postJson("/api/admin/applications/3/reject", admin, Map.of("remark", "人数已满"));
        assertEquals(200, resp.path("code").asInt());

        // 申请变 REJECTED，学生看到状态和审批意见
        JsonNode apps = listOf(getJson("/api/my/applications", login("stu001")));
        JsonNode rejected = null;
        for (JsonNode a : apps) {
            if (a.path("id").asLong() == 3) {
                rejected = a;
            }
        }
        assertEquals("REJECTED", rejected.path("status").asText());
        assertEquals("已拒绝", rejected.path("statusText").asText());
        assertEquals("人数已满", rejected.path("handleRemark").asText());
        assertEquals(false, rejected.path("canCancel").asBoolean());

        // 摄影社成员数没变（孙强 + 陈晨 + 刘洋 = 3），拒绝不会写成员表
        assertEquals(3, getJson("/api/admin/myclub", admin).path("data").path("memberCount").asInt());

        // 被拒后可以重新申请
        assertEquals(200, postJson("/api/clubs/2/apply", login("stu001"), Map.of("reason", "再试一次")).path("code").asInt());
        assertEquals("PENDING",
                getJson("/api/clubs/2", login("stu001")).path("data").path("myStatus").asText());
    }

    @Test
    void adminClubStatsAndMembers() throws Exception {
        JsonNode club = getJson("/api/admin/myclub", login("admin01")).path("data");
        assertEquals("篮球社", club.path("name").asText());
        assertEquals(3, club.path("memberCount").asInt());
        assertEquals(1, club.path("pendingCount").asInt());

        JsonNode membersResp = getJson("/api/admin/members", login("admin01"));
        assertEquals(3, totalOf(membersResp));
        JsonNode members = listOf(membersResp);
        assertEquals("ADMIN", members.get(0).path("role").asText(), "管理员排在第一位");
        assertEquals("赵敏", members.get(0).path("realName").asText());
    }

    @Test
    void studentCannotAccessAdminApi() throws Exception {
        JsonNode resp = getJson("/api/admin/applications", login("stu001"));
        assertEquals(403, resp.path("code").asInt());
    }

    @Test
    void invalidStatusParam() throws Exception {
        JsonNode resp = getJson("/api/admin/applications?status=FOO", login("admin01"));
        assertEquals(400, resp.path("code").asInt());
    }

    @Test
    void approveNonExistentApply() throws Exception {
        JsonNode resp = postJson("/api/admin/applications/999/approve", login("admin01"), null);
        assertEquals(404, resp.path("code").asInt());
        assertEquals("申请不存在", resp.path("message").asText());
    }
}
