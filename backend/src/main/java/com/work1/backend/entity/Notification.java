package com.work1.backend.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 站内通知。
 * <p>
 * 一条通知对应一个接收人。发公告这类"一对多"的场景，会给每个成员各生成一条
 * （批量插入，见 NotificationWriter#write）。
 */
@Data
public class Notification {

    private Long id;

    /** 接收人 user.id */
    private Long userId;

    /** APPLY_APPROVED / APPLY_REJECTED / NEW_APPLY / CLUB_NOTICE */
    private String type;

    private String title;

    private String content;

    /** 关联业务 id：申请 id 或公告 id */
    private Long refId;

    /** 0 未读 1 已读 */
    private Integer isRead;

    private LocalDateTime createdAt;
}
