package com.work1.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 超管创建社团：社团信息 + 管理员账号，一次建好。
 */
@Data
public class ClubCreateDTO {

    @NotBlank(message = "社团名称不能为空")
    @Size(max = 100, message = "社团名称不能超过 100 字")
    private String name;

    @Size(max = 30, message = "分类不能超过 30 字")
    private String category;

    @Size(max = 500, message = "简介不能超过 500 字")
    private String description;

    @NotBlank(message = "管理员账号不能为空")
    @Size(max = 50, message = "管理员账号不能超过 50 字")
    private String adminUsername;

    @NotBlank(message = "管理员姓名不能为空")
    @Size(max = 50, message = "管理员姓名不能超过 50 字")
    private String adminRealName;

    @NotBlank(message = "管理员初始密码不能为空")
    @Size(min = 6, max = 32, message = "初始密码长度需为 6~32 位")
    private String adminPassword;
}
