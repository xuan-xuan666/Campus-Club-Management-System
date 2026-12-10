package com.work1.backend.service;

import com.work1.backend.entity.Notification;
import com.work1.backend.mapper.NotificationMapper;
import com.work1.backend.mq.NotificationMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 真正把通知写进数据库的地方。
 * <p>
 * 同步模式和异步模式共用这一个类：
 * <ul>
 *   <li>同步：{@link com.work1.backend.mq.NotificationProducer} 直接调它</li>
 *   <li>异步：{@link com.work1.backend.mq.NotificationConsumer} 收到 MQ 消息后调它</li>
 * </ul>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationWriter {

    private final NotificationMapper notificationMapper;

    @Transactional(rollbackFor = Exception.class)
    public int write(NotificationMessage message) {
        if (message == null || message.getUserIds() == null || message.getUserIds().isEmpty()) {
            return 0;
        }

        List<Notification> rows = new ArrayList<>(message.getUserIds().size());
        for (Long userId : message.getUserIds()) {
            Notification row = new Notification();
            row.setUserId(userId);
            row.setType(message.getType());
            row.setTitle(message.getTitle());
            row.setContent(message.getContent());
            row.setRefId(message.getRefId());
            row.setIsRead(0);
            rows.add(row);
        }

        // 批量插入：一条 SQL 插 N 行，人数变多也只是一次数据库往返
        int inserted = notificationMapper.batchInsert(rows);
        log.info("写入通知: type={}, receivers={}, rows={}",
                message.getType(), message.getUserIds().size(), inserted);
        return inserted;
    }
}
