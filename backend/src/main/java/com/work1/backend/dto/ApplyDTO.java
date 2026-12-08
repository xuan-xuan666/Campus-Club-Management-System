package com.work1.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 提交加入申请入参。
 */
@Data
public class ApplyDTO {

    @NotBlank(message = "请填写申请理由")
    @Size(max = 200, message = "申请理由不能超过 200 字")
    private String reason;
}
