package com.work1.backend.mq;

import com.work1.backend.config.RabbitConfig;
import com.work1.backend.service.NotificationWriter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 通知消费者：MQ 模式下的落库入口。
 * <p>
 * 只有 {@code app.notify.mq-enabled=true} 时才会注册这个监听器，
 * 否则连容器都不会创建，没装 RabbitMQ 的机器上不会刷一堆连接失败日志。
 * <p>
 * 扩展点：目前是"至少一次"投递 + 无幂等，重复消费会插重复通知。
 * 生产环境应加唯一键（如 type + ref_id + user_id）做幂等，或引入死信队列处理失败消息。
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.notify.mq-enabled", havingValue = "true")
public class NotificationConsumer {

    private final NotificationWriter notificationWriter;

    @RabbitListener(queues = RabbitConfig.QUEUE)
    public void onMessage(NotificationMessage message) {
        log.info("收到 MQ 通知消息: type={}, receivers={}", message.getType(), message.receiverCount());
        notificationWriter.write(message);
    }
}
