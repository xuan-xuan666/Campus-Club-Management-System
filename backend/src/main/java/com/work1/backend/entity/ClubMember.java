package com.work1.backend.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 社团成员。审批通过后才会有记录，唯一索引 uk_club_user 兜底防重复入社。
 */
@Data
public class ClubMember {

    private Long id;

    private Long clubId;

    private Long userId;

    /** ADMIN / MEMBER */
    private String role;

    private LocalDateTime joinTime;
}
