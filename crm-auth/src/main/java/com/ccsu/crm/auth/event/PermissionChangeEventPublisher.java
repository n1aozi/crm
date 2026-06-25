/**
 * @author hellowolrd  2026/06/25 17:30
 * @description: 权限变更事件发布者，监听事务提交后的 PermissionChangeEvent，发送消息到 RabbitMQ
 */
package com.ccsu.crm.auth.event;

import com.ccsu.crm.common.mq.MessageDto;
import com.ccsu.crm.common.mq.MqConstants;
import com.ccsu.crm.common.mq.dto.PermissionChangeEventDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.UUID;

/**
 * 权限变更事件发布者
 * 在事务提交后（AFTER_COMMIT）监听 PermissionChangeEvent，封装为 MessageDto 发送到 RabbitMQ
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PermissionChangeEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    /**
     * 权限变更事件来源
     */
    private static final String SOURCE = "crm-auth";

    /**
     * 监听事务提交后的 PermissionChangeEvent，发送权限变更消息到 RabbitMQ
     *
     * @param event 权限变更事件
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handlePermissionChangeEvent(PermissionChangeEvent event) {
        PermissionChangeEventDto eventDto = event.getDto();
        MessageDto<PermissionChangeEventDto> messageDto = MessageDto.<PermissionChangeEventDto>builder()
                .messageId(UUID.randomUUID().toString())
                .eventType("permission")
                .timestamp(System.currentTimeMillis())
                .source(SOURCE)
                .data(eventDto)
                .build();
        rabbitTemplate.convertAndSend(MqConstants.BUSINESS_EXCHANGE, "permission.changed", messageDto);
        log.info("发送权限变更消息到 RabbitMQ, messageId={}, changeType={}, userId={}, roleId={}",
                messageDto.getMessageId(), eventDto.getChangeType(), eventDto.getUserId(), eventDto.getRoleId());
    }
}
