package com.work1.backend.mq;

import com.work1.backend.config.RabbitConfig;
import com.work1.backend.service.NotificationWriter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 通知发送器：优先走 RabbitMQ 异步，MQ 不可用时自动降级为同步写库。
 * <p>
 * 为什么要降级？
 * <ul>
 *   <li>业务不能因为"没装 RabbitMQ"就跑不通，答辩/演示时也常常没有 MQ</li>
 *   <li>MQ 挂了不应该让"审批通过"这种核心操作失败</li>
 * </ul>
 * 扩展点：如果将来要做到"事务提交后才发消息"（避免业务回滚了却已经通知出去），
 * 可以把 {@link #publish} 的调用改成发布 Spring 事件 + {@code @TransactionalEventListener(AFTER_COMMIT)}。
 */
@Slf4j
@Component
public class NotificationProducer {

    private final RabbitTemplate rabbitTemplate;
    private final NotificationWriter notificationWriter;
    private final boolean mqEnabled;

    public NotificationProducer(RabbitTemplate rabbitTemplate,
                                NotificationWriter notificationWriter,
                                @Value("${app.notify.mq-enabled:false}") boolean mqEnabled) {
        this.rabbitTemplate = rabbitTemplate;
        this.notificationWriter = notificationWriter;
        this.mqEnabled = mqEnabled;
        log.info("站内通知模式：{}", mqEnabled ? "RabbitMQ 异步" : "同步写库（app.notify.mq-enabled=false）");
    }

    public void publish(NotificationMessage message) {
        if (mqEnabled) {
            try {
                rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.ROUTING_KEY, message);
                log.debug("通知已投递到 RabbitMQ: type={}, receivers={}",
                        message.getType(), message.receiverCount());
                return;
            } catch (AmqpException e) {
                // MQ 连不上（没启动、端口不对、账号错误）：降级，保证功能可用
                log.warn("RabbitMQ 不可用，降级为同步写库: {}", e.getMessage());
            }
        }
        notificationWriter.write(message);
    }
}
