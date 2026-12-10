package com.work1.backend.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class NotificationVO {

    private Long id;
    private String type;

    /** 类型中文，前端直接展示 */
    private String typeText;

    private String title;
    private String content;
    private Long refId;

    /** 0 未读 1 已读 */
    private Integer isRead;

    private LocalDateTime createdAt;

    public void fillDisplayFields() {
        this.typeText = switch (type == null ? "" : type) {
            case "APPLY_APPROVED" -> "审批通过";
            case "APPLY_REJECTED" -> "审批拒绝";
            case "NEW_APPLY" -> "新申请";
            case "CLUB_NOTICE" -> "社团公告";
            default -> "系统通知";
        };
    }
}
