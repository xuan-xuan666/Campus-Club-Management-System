package com.work1.backend.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 公告展示（管理员端和广场详情页共用）。
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PostVO {

    private Long id;
    private Long clubId;
    private String clubName;

    private Long authorId;
    private String authorName;

    private String title;
    private String content;

    private LocalDateTime createdAt;
}
