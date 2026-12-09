package com.work1.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 发布公告。
 */
@Data
public class PostCreateDTO {

    @NotBlank(message = "公告标题不能为空")
    @Size(max = 100, message = "标题不能超过 100 字")
    private String title;

    @NotBlank(message = "公告内容不能为空")
    @Size(max = 1000, message = "内容不能超过 1000 字")
    private String content;
}
