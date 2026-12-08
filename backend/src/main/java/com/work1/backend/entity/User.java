package com.work1.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户（学生 / 社团管理员同表，role 区分）。
 */
@Data
public class User {

    private Long id;

    /** 登录名，用学号 */
    private String username;

    /** BCrypt 密文，任何情况下都不能返回给前端 */
    @JsonIgnore
    private String password;

    private String realName;

    /** STUDENT / CLUB_ADMIN */
    private String role;

    private String phone;

    private LocalDateTime createdAt;
}
