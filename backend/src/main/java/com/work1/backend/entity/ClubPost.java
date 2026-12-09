package com.work1.backend.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 社团公告。所有登录用户可见（广场详情页展示），由该社团管理员发布。
 */
@Data
public class ClubPost {

    private Long id;

    private Long clubId;

    /** 发布者（该社团管理员）user.id */
    private Long authorId;

    private String title;

    private String content;

    private LocalDateTime createdAt;
}
