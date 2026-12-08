package com.work1.backend.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理员看到的待审批申请（带申请人信息）。
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AdminApplyVO {

    private Long id;
    private Long clubId;
    private String clubName;

    /** 申请人 */
    private Long studentId;
    private String studentName;
    private String studentUsername;

    private String reason;

    private String status;
    private String statusText;

    private LocalDateTime applyTime;
    private LocalDateTime handleTime;
    private String handleRemark;

    public void fillDisplayFields() {
        this.statusText = switch (status == null ? "" : status) {
            case "PENDING" -> "待审批";
            case "APPROVED" -> "已通过";
            case "REJECTED" -> "已拒绝";
            case "CANCELLED" -> "已撤回";
            default -> "未知";
        };
    }
}
