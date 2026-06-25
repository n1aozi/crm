/**
 * @author hellowolrd  2026/06/25 17:30
 * @description: 头像上传事件发布者，监听事务提交后的 AvatarUploadEvent，发送消息到 RabbitMQ
 */
package com.ccsu.crm.system.event;

import com.ccsu.crm.common.mq.MessageDto;
import com.ccsu.crm.common.mq.MqConstants;
import com.ccsu.crm.common.mq.dto.AvatarUploadTaskDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.UUID;

/**
 * 头像上传事件发布者
 * 在事务提交后（AFTER_COMMIT）监听 AvatarUploadEvent，封装为 MessageDto 发送到 RabbitMQ
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AvatarUploadEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    /**
     * 头像上传事件来源
     */
    private static final String SOURCE = "crm-system";

    /**
     * 监听事务提交后的 AvatarUploadEvent，发送头像上传任务消息到 RabbitMQ
     *
     * @param event 头像上传事件
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleAvatarUploadEvent(AvatarUploadEvent event) {
        AvatarUploadTaskDto taskDto = event.getDto();
        MessageDto<AvatarUploadTaskDto> messageDto = MessageDto.<AvatarUploadTaskDto>builder()
                .messageId(UUID.randomUUID().toString())
                .eventType("avatar")
                .timestamp(System.currentTimeMillis())
                .source(SOURCE)
                .data(taskDto)
                .build();
        rabbitTemplate.convertAndSend(MqConstants.BUSINESS_EXCHANGE, "avatar.upload", messageDto);
        log.info("发送头像上传任务消息到 RabbitMQ, userId={}, tempFilePath={}",
                taskDto.getUserId(), taskDto.getTempFilePath());
    }
}
