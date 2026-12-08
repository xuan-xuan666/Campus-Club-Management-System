package com.work1.backend.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 审批意见（同意/拒绝都可选填）。
 */
@Data
public class HandleDTO {

    @Size(max = 200, message = "审批意见不能超过 200 字")
    private String remark;
}
