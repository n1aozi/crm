/**
 * @author hellowolrd  2026/06/25 08:45
 * @description: 统计分析事件发布者，监听事务提交后的 AnalyticsEvent，发送消息到 RabbitMQ
 */
package com.ccsu.crm.customer.event;

import com.ccsu.crm.common.mq.MessageDto;
import com.ccsu.crm.common.mq.MqConstants;
import com.ccsu.crm.common.mq.dto.AnalyticsEventDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.UUID;

/**
 * 统计分析事件发布者
 * 在事务提交后（AFTER_COMMIT）监听 AnalyticsEvent，封装为 MessageDto 发送到 RabbitMQ
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AnalyticsEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    /**
     * 监听事务提交后的 AnalyticsEvent，发送统计事件消息到 RabbitMQ
     *
     * @param event 统计分析事件
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleAnalyticsEvent(AnalyticsEvent event) {
        AnalyticsEventDto dto = event.getDto();
        MessageDto<AnalyticsEventDto> messageDto = MessageDto.<AnalyticsEventDto>builder()
                .messageId(UUID.randomUUID().toString())
                .eventType(dto.getEntityType() + "." + dto.getAction())
                .timestamp(System.currentTimeMillis())
                .source("crm-customer")
                .data(dto)
                .build();
        rabbitTemplate.convertAndSend(MqConstants.BUSINESS_EXCHANGE, "analytics.customer", messageDto);
        log.info("发送统计事件消息到 RabbitMQ, messageId={}, entityType={}, action={}, entityId={}",
                messageDto.getMessageId(), dto.getEntityType(), dto.getAction(), dto.getEntityId());
    }
}
