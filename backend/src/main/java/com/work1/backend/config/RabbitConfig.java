package com.work1.backend.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ 拓扑声明。
 * <p>
 * 直连交换机 + 一个队列：通知这种场景一个消费者就够，不需要扇出/路由键匹配。
 * 队列和交换机都设成持久化（durable=true），RabbitMQ 重启后不会丢声明。
 * <p>
 * 注意：这里只声明拓扑，真正是否启用异步由 {@code app.notify.mq-enabled} 控制。
 */
@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "campus.notification.exchange";
    public static final String QUEUE = "campus.notification.queue";
    public static final String ROUTING_KEY = "campus.notification";

    @Bean
    public DirectExchange notificationExchange() {
        return new DirectExchange(EXCHANGE, true, false);
    }

    @Bean
    public Queue notificationQueue() {
        return new Queue(QUEUE, true);
    }

    @Bean
    public Binding notificationBinding(Queue notificationQueue, DirectExchange notificationExchange) {
        return BindingBuilder.bind(notificationQueue).to(notificationExchange).with(ROUTING_KEY);
    }

    /** 用 JSON 序列化消息体，RabbitMQ 管理台里能直接看懂内容，调试友好 */
    @Bean
    public MessageConverter jacksonMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }
}
