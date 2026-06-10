package com.ccsu.crm.common.mq;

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

    // ==================== Queue ====================

    @Bean
    public Queue aiTaskQueue() {
        return QueueBuilder.durable(MqConstants.AI_TASK_QUEUE)
                .build();
    }

    @Bean
    public Queue analyticsSyncQueue() {
        return QueueBuilder.durable(MqConstants.ANALYTICS_SYNC_QUEUE)
                .build();
    }

    @Bean
    public Queue notificationQueue() {
        return QueueBuilder.durable(MqConstants.NOTIFICATION_QUEUE)
                .build();
    }

    @Bean
    public Queue aiResultQueue() {
        return QueueBuilder.durable(MqConstants.AI_RESULT_QUEUE)
                .build();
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

    // ==================== MessageConverter ====================

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }
}
