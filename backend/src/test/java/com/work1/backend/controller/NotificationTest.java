package com.work1.backend.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.work1.backend.support.ApiTestSupport;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 阶段 5（二期）：站内通知。
 * <p>
 * 种子通知：张三(1) 2 条未读；赵敏(4)、孙强(5) 各 1 条未读；李四(2) 1 条已读。
 */
class NotificationTest extends ApiTestSupport {

    @Test
    void listAndUnreadCount() throws Exception {
        String stu = login("stu001");

        JsonNode unread = getJson("/api/notifications/unread-count", stu);
        assertEquals(200, unread.path("code").asInt());
        assertEquals(2, unread.path("data").asInt());

        JsonNode list = getJson("/api/notifications", stu);
        assertEquals(2, totalOf(list), "张三共 2 条通知");

        JsonNode onlyUnread = getJson("/api/notifications?unreadOnly=true", stu);
        assertEquals(2, totalOf(onlyUnread));

        JsonNode li = getJson("/api/notifications", login("stu002"));
        assertEquals(1, totalOf(li));
        assertEquals(1, listOf(li).get(0).path("isRead").asInt(), "李四那条是已读");
        assertEquals("审批通过", listOf(li).get(0).path("typeText").asText());
    }

    @Test
    void markOneRead() throws Exception {
        String stu = login("stu001");
        long id = listOf(getJson("/api/notifications", stu)).get(0).path("id").asLong();

        assertEquals(200, postJson("/api/notifications/" + id + "/read", stu, null).path("code").asInt());
        assertEquals(1, getJson("/api/notifications/unread-count", stu).path("data").asInt());

        // 重复标记是幂等的：不会报错，未读数也不变
        assertEquals(200, postJson("/api/notifications/" + id + "/read", stu, null).path("code").asInt());
        assertEquals(1, getJson("/api/notifications/unread-count", stu).path("data").asInt());
    }

    @Test
    void cannotMarkOthersNotification() throws Exception {
        long stuNotificationId = listOf(getJson("/api/notifications", login("stu001"))).get(0).path("id").asLong();
        JsonNode resp = postJson("/api/notifications/" + stuNotificationId + "/read", login("stu002"), null);
        assertEquals(404, resp.path("code").asInt());
    }

    @Test
    void markAllRead() throws Exception {
        String stu = login("stu001");
        assertEquals(200, postJson("/api/notifications/read-all", stu, null).path("code").asInt());
        assertEquals(0, getJson("/api/notifications/unread-count", stu).path("data").asInt());
    }

    @Test
    void approveSendsNotificationToApplicant() throws Exception {
        String stu = login("stu001");
        int before = getJson("/api/notifications/unread-count", stu).path("data").asInt();

        // admin01 同意张三加入篮球社（申请 id=2）
        assertEquals(200, postJson("/api/admin/applications/2/approve",
                login("admin01"), Map.of("remark", "欢迎加入")).path("code").asInt());

        assertEquals(before + 1, getJson("/api/notifications/unread-count", stu).path("data").asInt());
        JsonNode latest = listOf(getJson("/api/notifications", stu)).get(0);
        assertEquals("APPLY_APPROVED", latest.path("type").asText());
        assertTrue(latest.path("title").asText().contains("篮球社"));
        assertEquals("审批通过", latest.path("typeText").asText());
    }

    @Test
    void rejectSendsNotificationToApplicant() throws Exception {
        String stu = login("stu001");
        int before = getJson("/api/notifications/unread-count", stu).path("data").asInt();

        // admin02 拒绝张三的摄影社申请（id=3）
        assertEquals(200, postJson("/api/admin/applications/3/reject",
                login("admin02"), Map.of("remark", "人数已满")).path("code").asInt());

        assertEquals(before + 1, getJson("/api/notifications/unread-count", stu).path("data").asInt());
        JsonNode latest = listOf(getJson("/api/notifications", stu)).get(0);
        assertEquals("APPLY_REJECTED", latest.path("type").asText());
        assertTrue(latest.path("content").asText().contains("人数已满"));
    }

    @Test
    void applyNotifiesClubAdmin() throws Exception {
        String admin3 = login("admin03"); // 周洁，志愿者协会
        int before = getJson("/api/notifications/unread-count", admin3).path("data").asInt();

        // 张三申请志愿者协会（此前没有对该社团的申请）
        assertEquals(200, postJson("/api/clubs/3/apply", login("stu001"),
                Map.of("reason", "想做志愿活动")).path("code").asInt());

        assertEquals(before + 1, getJson("/api/notifications/unread-count", admin3).path("data").asInt());
        JsonNode latest = listOf(getJson("/api/notifications", admin3)).get(0);
        assertEquals("NEW_APPLY", latest.path("type").asText());
        assertTrue(latest.path("content").asText().contains("张三"));
    }

    @Test
    void publishPostNotifiesAllMembers() throws Exception {
        // 篮球社成员：赵敏(admin01)、李四、孙悦
        String li = login("stu002");
        String sun = login("stu009");
        int liBefore = getJson("/api/notifications/unread-count", li).path("data").asInt();
        int sunBefore = getJson("/api/notifications/unread-count", sun).path("data").asInt();

        assertEquals(200, postJson("/api/admin/posts", login("admin01"),
                Map.of("title", "场地变更", "content", "本周训练改到体育馆三楼")).path("code").asInt());

        // 两个成员各收到一条，说明"批量插入"确实按成员数展开
        assertEquals(liBefore + 1, getJson("/api/notifications/unread-count", li).path("data").asInt());
        assertEquals(sunBefore + 1, getJson("/api/notifications/unread-count", sun).path("data").asInt());

        JsonNode latest = listOf(getJson("/api/notifications", li)).get(0);
        assertEquals("CLUB_NOTICE", latest.path("type").asText());
        assertTrue(latest.path("title").asText().contains("场地变更"));
    }

    @Test
    void notificationIsPerUser() throws Exception {
        // 李四看不到张三的通知
        JsonNode stuList = listOf(getJson("/api/notifications", login("stu001")));
        JsonNode liList = listOf(getJson("/api/notifications", login("stu002")));
        long stuId = stuList.get(0).path("id").asLong();

        for (JsonNode n : liList) {
            assertTrue(n.path("id").asLong() != stuId, "通知不能串号");
        }
    }
}
