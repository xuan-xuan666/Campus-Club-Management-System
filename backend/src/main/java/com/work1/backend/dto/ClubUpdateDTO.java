package com.work1.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 超管编辑社团基本信息（管理员账号不在Edit范围内）。
 */
@Data
public class ClubUpdateDTO {

    @NotBlank(message = "社团名称不能为空")
    @Size(max = 100, message = "社团名称不能超过 100 字")
    private String name;

    @Size(max = 30, message = "分类不能超过 30 字")
    private String category;

    @Size(max = 500, message = "简介不能超过 500 字")
    private String description;
}
