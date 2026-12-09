package com.work1.backend.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 超管视角的社团（含停用的社团）。
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SuperClubVO {

    private Long id;
    private String name;
    private String category;
    private String description;

    /** 1 正常 0 停用 */
    private Integer status;

    private Long adminId;
    private String adminName;

    private Integer memberCount;
    private Integer pendingCount;

    private LocalDateTime createdAt;
}
