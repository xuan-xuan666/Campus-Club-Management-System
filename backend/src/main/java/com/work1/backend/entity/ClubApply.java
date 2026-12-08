package com.work1.backend.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 加入申请。一个学生对一个社团只有一条记录（唯一索引 uk_club_user），
 * 被拒绝后重新申请是把这条记录改回 PENDING。
 */
@Data
public class ClubApply {

    private Long id;

    private Long clubId;

    private Long userId;

    /** 申请理由 */
    private String reason;

    /** PENDING / APPROVED / REJECTED / CANCELLED */
    private String status;

    private LocalDateTime applyTime;

    private LocalDateTime handleTime;

    /** 审批人 user.id */
    private Long handlerId;

    /** 审批意见 */
    private String handleRemark;
}
