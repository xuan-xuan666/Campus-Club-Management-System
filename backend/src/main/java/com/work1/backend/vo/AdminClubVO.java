package com.work1.backend.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理员看自己的社团（多一个待审批数量，首页卡片直接用）。
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AdminClubVO {

    private Long id;
    private String name;
    private String category;
    private String description;
    private String adminName;

    private Integer memberCount;

    /** 待审批数量 */
    private Integer pendingCount;

    private LocalDateTime createdAt;
}
