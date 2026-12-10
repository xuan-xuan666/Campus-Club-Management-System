package com.work1.backend.mq;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 通知消息体（走 RabbitMQ 的 payload）。
 * <p>
 * 用 userIds 列表而不是一条消息一个用户，是为了让"发公告通知全体成员"
 * 只产生一条消息，消费者再批量写库，避免消息条数随人数膨胀。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationMessage implements Serializable {

    private String type;

    /** 接收人列表：单个场景只有一个，发公告时是全体成员 */
    private List<Long> userIds;

    private String title;

    private String content;

    private Long refId;

    public int receiverCount() {
        return userIds == null ? 0 : userIds.size();
    }
}
