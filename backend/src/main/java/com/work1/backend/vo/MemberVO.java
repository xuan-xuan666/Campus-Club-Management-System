package com.work1.backend.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 社团成员。
 */
@Data
public class MemberVO {

    private Long userId;
    private String username;
    private String realName;

    /** ADMIN / MEMBER */
    private String role;

    private LocalDateTime joinTime;
}
