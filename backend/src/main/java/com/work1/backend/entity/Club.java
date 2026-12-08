package com.work1.backend.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 社团。
 */
@Data
public class Club {

    private Long id;

    private String name;

    /** 体育 / 文艺 / 学术 / 公益 */
    private String category;

    private String description;

    /** 该社团的管理员 user.id */
    private Long adminId;

    /** 1 正常 0 停用 */
    private Integer status;

    private LocalDateTime createdAt;
}
