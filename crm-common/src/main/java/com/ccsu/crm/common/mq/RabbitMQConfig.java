package com.ccsu.crm.common.mq;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author hellowolrd  2026/06/10 10:30
 * @description: RabbitMQ配置类
 */
@Slf4j
@Configuration
public class RabbitMQConfig {

    // ==================== Exchange ====================

    @Bean
    public TopicExchange businessExchange() {
        return ExchangeBuilder.topicExchange(MqConstants.BUSINESS_EXCHANGE)
                .durable(true)
                .build();
    }

    @Bean
    public DirectExchange aiResultExchange() {
        return ExchangeBuilder.directExchange(MqConstants.AI_RESULT_EXCHANGE)
                .durable(true)
                .build();
    }

    @Bean
    public TopicExchange dlxExchange() {
        return ExchangeBuilder.topicExchange(MqConstants.DLX_EXCHANGE)
                .durable(true)
                .build();
    }

    // ==================== Queue ====================

    @Bean
    public Queue aiTaskQueue() {
        return QueueBuilder.durable(MqConstants.AI_TASK_QUEUE)
                .build();
    }

    @Bean
    public Queue analyticsSyncQueue() {
        return QueueBuilder.durable(MqConstants.ANALYTICS_SYNC_QUEUE)
                .withArgument("x-dead-letter-exchange", MqConstants.DLX_EXCHANGE)
                .build();
    }

    @Bean
    public Queue notificationQueue() {
        return QueueBuilder.durable(MqConstants.NOTIFICATION_QUEUE)
                .withArgument("x-dead-letter-exchange", MqConstants.DLX_EXCHANGE)
                .build();
    }

    @Bean
    public Queue aiResultQueue() {
        return QueueBuilder.durable(MqConstants.AI_RESULT_QUEUE)
                .build();
    }

    @Bean
    public Queue auditLogQueue() {
        return QueueBuilder.durable(MqConstants.AUDIT_LOG_QUEUE)
                .withArgument("x-dead-letter-exchange", MqConstants.DLX_EXCHANGE)
                .build();
    }

    @Bean
    public Queue permissionSyncQueue() {
        return QueueBuilder.durable(MqConstants.PERMISSION_SYNC_QUEUE)
                .withArgument("x-dead-letter-exchange", MqConstants.DLX_EXCHANGE)
                .build();
    }

    @Bean
    public Queue userSyncQueue() {
        return QueueBuilder.durable(MqConstants.USER_SYNC_QUEUE)
                .withArgument("x-dead-letter-exchange", MqConstants.DLX_EXCHANGE)
                .build();
    }

    @Bean
    public Queue poolRecycleQueue() {
        return QueueBuilder.durable(MqConstants.POOL_RECYCLE_QUEUE)
                .withArgument("x-dead-letter-exchange", MqConstants.DLX_EXCHANGE)
                .build();
    }

    @Bean
    public Queue avatarUploadQueue() {
        return QueueBuilder.durable(MqConstants.AVATAR_UPLOAD_QUEUE)
                .withArgument("x-dead-letter-exchange", MqConstants.DLX_EXCHANGE)
                .build();
    }

    // ==================== Dead Letter Queue ====================

    @Bean
    public Queue analyticsSyncDlq() {
        return QueueBuilder.durable(MqConstants.ANALYTICS_SYNC_DLQ).build();
    }

    @Bean
    public Queue notificationDlq() {
        return QueueBuilder.durable(MqConstants.NOTIFICATION_DLQ).build();
    }

    @Bean
    public Queue auditLogDlq() {
        return QueueBuilder.durable(MqConstants.AUDIT_LOG_DLQ).build();
    }

    @Bean
    public Queue permissionSyncDlq() {
        return QueueBuilder.durable(MqConstants.PERMISSION_SYNC_DLQ).build();
    }

    @Bean
    public Queue userSyncDlq() {
        return QueueBuilder.durable(MqConstants.USER_SYNC_DLQ).build();
    }

    @Bean
    public Queue poolRecycleDlq() {
        return QueueBuilder.durable(MqConstants.POOL_RECYCLE_DLQ).build();
    }

    @Bean
    public Queue avatarUploadDlq() {
        return QueueBuilder.durable(MqConstants.AVATAR_UPLOAD_DLQ).build();
    }

    // ==================== Binding ====================

    @Bean
    public Binding aiTaskBinding(Queue aiTaskQueue, TopicExchange businessExchange) {
        return BindingBuilder.bind(aiTaskQueue)
                .to(businessExchange)
                .with(MqConstants.AI_TASK_ROUTING_KEY);
    }

    @Bean
    public Binding analyticsSyncBinding(Queue analyticsSyncQueue, TopicExchange businessExchange) {
        return BindingBuilder.bind(analyticsSyncQueue)
                .to(businessExchange)
                .with(MqConstants.ANALYTICS_ROUTING_KEY);
    }

    @Bean
    public Binding notificationBinding(Queue notificationQueue, TopicExchange businessExchange) {
        return BindingBuilder.bind(notificationQueue)
                .to(businessExchange)
                .with(MqConstants.NOTIFICATION_ROUTING_KEY);
    }

    @Bean
    public Binding aiResultBinding(Queue aiResultQueue, DirectExchange aiResultExchange) {
        return BindingBuilder.bind(aiResultQueue)
                .to(aiResultExchange)
                .with(MqConstants.AI_RESULT_ROUTING_KEY);
    }

    @Bean
    public Binding auditLogBinding(Queue auditLogQueue, TopicExchange businessExchange) {
        return BindingBuilder.bind(auditLogQueue)
                .to(businessExchange)
                .with(MqConstants.AUDIT_ROUTING_KEY);
    }

    @Bean
    public Binding permissionSyncBinding(Queue permissionSyncQueue, TopicExchange businessExchange) {
        return BindingBuilder.bind(permissionSyncQueue)
                .to(businessExchange)
                .with(MqConstants.PERMISSION_ROUTING_KEY);
    }

    @Bean
    public Binding userSyncBinding(Queue userSyncQueue, TopicExchange businessExchange) {
        return BindingBuilder.bind(userSyncQueue)
                .to(businessExchange)
                .with(MqConstants.USER_ROUTING_KEY);
    }

    @Bean
    public Binding poolRecycleBinding(Queue poolRecycleQueue, TopicExchange businessExchange) {
        return BindingBuilder.bind(poolRecycleQueue)
                .to(businessExchange)
                .with(MqConstants.POOL_RECYCLE_ROUTING_KEY);
    }

    @Bean
    public Binding avatarUploadBinding(Queue avatarUploadQueue, TopicExchange businessExchange) {
        return BindingBuilder.bind(avatarUploadQueue)
                .to(businessExchange)
                .with(MqConstants.AVATAR_ROUTING_KEY);
    }

    // ==================== Dead Letter Queue Binding ====================

    @Bean
    public Binding analyticsSyncDlqBinding(Queue analyticsSyncDlq, TopicExchange dlxExchange) {
        return BindingBuilder.bind(analyticsSyncDlq)
                .to(dlxExchange)
                .with("dlq.analytics.sync");
    }

    @Bean
    public Binding notificationDlqBinding(Queue notificationDlq, TopicExchange dlxExchange) {
        return BindingBuilder.bind(notificationDlq)
                .to(dlxExchange)
                .with("dlq.notification");
    }

    @Bean
    public Binding auditLogDlqBinding(Queue auditLogDlq, TopicExchange dlxExchange) {
        return BindingBuilder.bind(auditLogDlq)
                .to(dlxExchange)
                .with("dlq.audit.log");
    }

    @Bean
    public Binding permissionSyncDlqBinding(Queue permissionSyncDlq, TopicExchange dlxExchange) {
        return BindingBuilder.bind(permissionSyncDlq)
                .to(dlxExchange)
                .with("dlq.permission.sync");
    }

    @Bean
    public Binding userSyncDlqBinding(Queue userSyncDlq, TopicExchange dlxExchange) {
        return BindingBuilder.bind(userSyncDlq)
                .to(dlxExchange)
                .with("dlq.user.sync");
    }

    @Bean
    public Binding poolRecycleDlqBinding(Queue poolRecycleDlq, TopicExchange dlxExchange) {
        return BindingBuilder.bind(poolRecycleDlq)
                .to(dlxExchange)
                .with("dlq.pool.recycle");
    }

    @Bean
    public Binding avatarUploadDlqBinding(Queue avatarUploadDlq, TopicExchange dlxExchange) {
        return BindingBuilder.bind(avatarUploadDlq)
                .to(dlxExchange)
                .with("dlq.avatar.upload");
    }

    // ==================== MessageConverter ====================

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());

        // ConfirmCallback：消息到达交换机的确认回调
        rabbitTemplate.setConfirmCallback((correlationData, ack, cause) -> {
            if (ack) {
                log.info("消息成功到达交换机, correlationData={}", correlationData);
            } else {
                log.error("消息未到达交换机, correlationData={}, cause={}", correlationData, cause);
            }
        });

        // ReturnsCallback：消息从交换机路由到队列失败的回调
        rabbitTemplate.setReturnsCallback(returned -> {
            log.error("消息路由失败, replyCode={}, replyText={}, exchange={}, routingKey={}, message={}",
                    returned.getReplyCode(),
                    returned.getReplyText(),
                    returned.getExchange(),
                    returned.getRoutingKey(),
                    new String(returned.getMessage().getBody()));
        });

        return rabbitTemplate;
    }
}
