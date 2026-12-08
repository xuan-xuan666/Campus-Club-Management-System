package com.work1.backend.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 社团列表 / 详情返回。
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ClubVO {

    private Long id;
    private String name;
    private String category;
    private String description;

    private Long adminId;
    /** 管理员姓名 */
    private String adminName;

    /** 成员数（含管理员） */
    private Integer memberCount;

    /**
     * 当前登录学生与该社团的关系：
     * NONE 未申请 / PENDING 审核中 / MEMBER 已加入 / REJECTED 已被拒绝（可重新申请）。
     */
    private String myStatus;

    /** 「我的社团」列表里才有：ADMIN / MEMBER */
    private String myRole;

    /** 「我的社团」列表里才有 */
    private LocalDateTime joinTime;

    private LocalDateTime createdAt;
}
