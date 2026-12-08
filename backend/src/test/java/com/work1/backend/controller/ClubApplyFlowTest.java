package com.work1.backend.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.work1.backend.support.ApiTestSupport;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 阶段 4 集成测试：社团浏览 + 申请流程。
 */
class ClubApplyFlowTest extends ApiTestSupport {

    private long pendingApplyId(String token, long clubId) throws Exception {
        for (JsonNode node : listOf(getJson("/api/my/applications", token))) {
            if (node.path("clubId").asLong() == clubId && "PENDING".equals(node.path("status").asText())) {
                return node.path("id").asLong();
            }
        }
        throw new AssertionError("没有找到 clubId=" + clubId + " 的待审批申请");
    }

    @Test
    void listClubsShowsMyStatus() throws Exception {
        JsonNode response = getJson("/api/clubs", login("stu001"));
        assertEquals(7, totalOf(response), "广场里共有 7 个社团");

        JsonNode data = listOf(response);
        Map<String, JsonNode> byName = new HashMap<>();
        data.forEach(node -> byName.put(node.path("name").asText(), node));

        // 张三：篮球社/摄影社 审核中，话剧社 被拒（可重新申请），吉他社 未申请
        assertEquals("PENDING", byName.get("篮球社").path("myStatus").asText());
        assertEquals("PENDING", byName.get("摄影社").path("myStatus").asText());
        assertEquals("REJECTED", byName.get("话剧社").path("myStatus").asText());
        assertEquals("NONE", byName.get("吉他社").path("myStatus").asText());

        // 篮球社成员：赵敏(管理员) + 李四 + 孙悦 = 3
        assertEquals(3, byName.get("篮球社").path("memberCount").asInt());
        assertEquals("赵敏", byName.get("篮球社").path("adminName").asText());
    }

    @Test
    void searchClubsByKeyword() throws Exception {
        JsonNode data = listOf(getJson("/api/clubs?keyword=摄影", login("stu001")));
        assertEquals(1, data.size());
        assertEquals("摄影社", data.get(0).path("name").asText());

        // 文艺类有三个（摄影社、话剧社、吉他社），按分类也能搜到
        assertEquals(3, listOf(getJson("/api/clubs?keyword=文艺", login("stu001"))).size());
        assertEquals(7, listOf(getJson("/api/clubs?keyword=", login("stu001"))).size());
    }

    @Test
    void clubDetail() throws Exception {
        JsonNode data = getJson("/api/clubs/1", login("stu001")).path("data");
        assertEquals("篮球社", data.path("name").asText());
        assertEquals("体育", data.path("category").asText());
        assertEquals("PENDING", data.path("myStatus").asText());
    }

    @Test
    void clubDetailNotFound() throws Exception {
        JsonNode resp = getJson("/api/clubs/999", login("stu001"));
        assertEquals(404, resp.path("code").asInt());
    }

    @Test
    void applyNewClubThenDuplicate() throws Exception {
        String token = login("stu001");

        JsonNode ok = postJson("/api/clubs/3/apply", token, Map.of("reason", "想参加支教"));
        assertEquals(200, ok.path("code").asInt());
        long applyId = ok.path("data").asLong();

        // 申请后状态立刻变成 PENDING
        assertEquals("PENDING", getJson("/api/clubs/3", token).path("data").path("myStatus").asText());

        // 重复提交被拦
        JsonNode again = postJson("/api/clubs/3/apply", token, Map.of("reason", "再来一次"));
        assertEquals(4001, again.path("code").asInt());
        assertEquals("你的申请正在审核中，请勿重复提交", again.path("message").asText());

        // 撤回后可以重新申请（走 UPDATE 而不是新插一行）
        JsonNode cancel = postJson("/api/my/applications/" + applyId + "/cancel", token, null);
        assertEquals(200, cancel.path("code").asInt());
        assertEquals(4001, postJson("/api/my/applications/" + applyId + "/cancel", token, null).path("code").asInt());

        JsonNode reapply = postJson("/api/clubs/3/apply", token, Map.of("reason", "撤回后重新申请"));
        assertEquals(200, reapply.path("code").asInt());
        assertEquals(applyId, reapply.path("data").asLong(), "重新申请应复用同一条记录");
    }

    @Test
    void applyWhenAlreadyPending() throws Exception {
        JsonNode resp = postJson("/api/clubs/1/apply", login("stu001"), Map.of("reason", "我想加入"));
        assertEquals(4001, resp.path("code").asInt());
        assertEquals("你的申请正在审核中，请勿重复提交", resp.path("message").asText());
    }

    @Test
    void applyWhenAlreadyMember() throws Exception {
        // 李四已经是篮球社成员
        JsonNode resp = postJson("/api/clubs/1/apply", login("stu002"), Map.of("reason", "再进一次"));
        assertEquals(4001, resp.path("code").asInt());
        assertEquals("你已经是该社团成员", resp.path("message").asText());
    }

    @Test
    void adminCannotApply() throws Exception {
        JsonNode resp = postJson("/api/clubs/2/apply", login("admin01"), Map.of("reason", "管理员申请"));
        assertEquals(403, resp.path("code").asInt());
        assertEquals("社团管理员不能申请加入社团", resp.path("message").asText());
    }

    @Test
    void applyWithoutReason() throws Exception {
        JsonNode resp = postJson("/api/clubs/3/apply", login("stu001"), Map.of("reason", ""));
        assertEquals(400, resp.path("code").asInt());
        assertEquals("请填写申请理由", resp.path("message").asText());
    }

    @Test
    void myApplicationsAndMyClubs() throws Exception {
        String stu001 = login("stu001");
        JsonNode apps = listOf(getJson("/api/my/applications", stu001));
        assertEquals(3, apps.size());
        // 按申请时间倒序：摄影社(11-29) → 篮球社(11-28) → 话剧社(11-20)
        assertEquals("摄影社", apps.get(0).path("clubName").asText());
        assertEquals("待审批", apps.get(0).path("statusText").asText());
        assertTrue(apps.get(0).path("canCancel").asBoolean());
        // 被拒的那条不能撤回
        assertEquals("已拒绝", apps.get(2).path("statusText").asText());
        assertFalse(apps.get(2).path("canCancel").asBoolean());
        assertTrue(getJson("/api/my/clubs", stu001).path("data").isEmpty());

        JsonNode myClubs = getJson("/api/my/clubs", login("stu002")).path("data");
        assertEquals(1, myClubs.size());
        assertEquals("篮球社", myClubs.get(0).path("name").asText());
        assertEquals("MEMBER", myClubs.get(0).path("myRole").asText());
        assertEquals(3, myClubs.get(0).path("memberCount").asInt());
    }

    @Test
    void cancelOthersApplyIsRejected() throws Exception {
        // 张三的申请 id，用李四的 token 去撤
        long applyId = pendingApplyId(login("stu001"), 1);
        JsonNode resp = postJson("/api/my/applications/" + applyId + "/cancel", login("stu002"), null);
        assertEquals(4001, resp.path("code").asInt());
    }
}
