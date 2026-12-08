package com.work1.backend.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 学生自己的申请记录。
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApplyVO {

    private Long id;
    private Long clubId;
    private String clubName;
    private String clubCategory;

    private String reason;

    /** PENDING / APPROVED / REJECTED / CANCELLED */
    private String status;

    /** 状态中文，前端直接展示 */
    private String statusText;

    /** 是否可撤回（只有待审批可以） */
    private Boolean canCancel;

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
        this.canCancel = "PENDING".equals(status);
    }
}
