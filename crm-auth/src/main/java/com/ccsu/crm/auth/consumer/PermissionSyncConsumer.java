/**
 * @author hellowolrd  2026/06/25 16:20
 * @description: 权限同步消费者，监听权限变更队列并清除Redis权限缓存
 */
package com.ccsu.crm.auth.consumer;

import com.ccsu.crm.auth.service.PermissionCacheService;
import com.ccsu.crm.common.mq.MessageDto;
import com.ccsu.crm.common.mq.MqConstants;
import com.ccsu.crm.common.mq.dto.PermissionChangeEventDto;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PermissionSyncConsumer {

    private final PermissionCacheService permissionCacheService;

    @RabbitListener(queues = MqConstants.PERMISSION_SYNC_QUEUE)
    public void handlePermissionSync(@Payload MessageDto<PermissionChangeEventDto> messageDto,
                                     Channel channel,
                                     @Header(AmqpHeaders.DELIVERY_TAG) long tag) {
        String messageId = messageDto.getMessageId();
        try {
            PermissionChangeEventDto eventDto = messageDto.getData();
            if (eventDto == null) {
                log.warn("权限变更消息数据为空，messageId={}", messageId);
                channel.basicAck(tag, false);
                return;
            }

            log.info("收到权限变更消息，messageId={}, changeType={}, userId={}, roleId={}",
                    messageId, eventDto.getChangeType(), eventDto.getUserId(), eventDto.getRoleId());

            // 根据变更类型分发处理
            String changeType = eventDto.getChangeType();
            if ("role_permission".equals(changeType)) {
                // 角色权限变更：清除所有拥有该角色的用户权限缓存
                if (eventDto.getRoleId() != null) {
                    permissionCacheService.evictByRoleId(eventDto.getRoleId());
                }
            } else if ("user_role".equals(changeType)) {
                // 用户角色变更：清除该用户权限缓存
                if (eventDto.getUserId() != null) {
                    permissionCacheService.evictUserPermissions(eventDto.getUserId());
                }
            } else {
                log.warn("未知的权限变更类型，changeType={}, messageId={}", changeType, messageId);
            }

            channel.basicAck(tag, false);
            log.info("权限变更消息处理完成，messageId={}", messageId);
        } catch (Exception e) {
            log.error("处理权限变更消息失败，messageId={}，转死信队列", messageId, e);
            try {
                // 不重试，转死信队列
                channel.basicNack(tag, false, false);
            } catch (Exception ex) {
                log.error("NACK失败，messageId={}", messageId, ex);
            }
        }
    }
}
