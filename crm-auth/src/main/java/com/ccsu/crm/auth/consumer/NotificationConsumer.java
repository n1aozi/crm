/**
 * @author hellowolrd  2026/06/25 08:54
 * @description: 通知消费者，监听NOTIFICATION_QUEUE并根据类型分发处理
 */
package com.ccsu.crm.auth.consumer;

import com.ccsu.crm.auth.entity.SysNotification;
import com.ccsu.crm.auth.service.SysNotificationService;
import com.ccsu.crm.common.mq.MessageDto;
import com.ccsu.crm.common.mq.MqConstants;
import com.ccsu.crm.common.mq.dto.NotificationDto;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationConsumer {

    private final SysNotificationService sysNotificationService;
    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * 幂等去重 Redis Key 前缀
     */
    private static final String NOTIFICATION_PROCESSED_KEY_PREFIX = "notification:processed:";

    @RabbitListener(queues = MqConstants.NOTIFICATION_QUEUE)
    public void handleNotification(@Payload MessageDto<NotificationDto> messageDto,
                                   Channel channel,
                                   @Header(AmqpHeaders.DELIVERY_TAG) long tag) {
        String messageId = messageDto.getMessageId();
        try {
            // 幂等校验：基于messageId去重
            Boolean isNew = redisTemplate.opsForValue().setIfAbsent(
                    NOTIFICATION_PROCESSED_KEY_PREFIX + messageId, "1", 24, TimeUnit.HOURS);

            if (Boolean.FALSE.equals(isNew)) {
                log.warn("通知消息重复消费，messageId={}，直接ACK跳过", messageId);
                channel.basicAck(tag, false);
                return;
            }

            NotificationDto notificationDto = messageDto.getData();
            if (notificationDto == null) {
                log.warn("通知消息数据为空，messageId={}", messageId);
                channel.basicAck(tag, false);
                return;
            }

            log.info("收到通知消息，messageId={}, type={}", messageId, notificationDto.getType());

            // 根据通知类型分发
            dispatchNotification(notificationDto);

            channel.basicAck(tag, false);
            log.info("通知消息处理成功，messageId={}", messageId);
        } catch (Exception e) {
            log.error("处理通知消息失败，messageId={}，转死信队列", messageId, e);
            try {
                // 不重试，转死信队列
                channel.basicNack(tag, false, false);
            } catch (Exception ex) {
                log.error("NACK失败，messageId={}", messageId, ex);
            }
        }
    }

    /**
     * 根据通知类型分发处理
     *
     * @param notificationDto 通知数据
     */
    private void dispatchNotification(NotificationDto notificationDto) {
        String type = notificationDto.getType();
        if (type == null) {
            log.warn("通知类型为空，跳过处理");
            return;
        }
        switch (type) {
            case "inbox":
                handleInboxNotification(notificationDto);
                break;
            case "email":
                log.warn("邮件通知暂未实现，userId={}", notificationDto.getUserId());
                break;
            case "sms":
                log.warn("短信通知暂未实现，userId={}", notificationDto.getUserId());
                break;
            default:
                log.warn("未知通知类型：{}，userId={}", type, notificationDto.getUserId());
        }
    }

    /**
     * 处理站内信通知：存入sys_notification表
     *
     * @param notificationDto 通知数据
     */
    private void handleInboxNotification(NotificationDto notificationDto) {
        SysNotification sysNotification = new SysNotification();
        sysNotification.setUserId(notificationDto.getUserId());
        sysNotification.setType(notificationDto.getType());
        sysNotification.setTitle(generateTitle(notificationDto.getTemplate()));
        sysNotification.setContent(notificationDto.getContent());
        sysNotification.setTemplate(notificationDto.getTemplate());
        sysNotification.setIsRead(0);

        sysNotificationService.save(sysNotification);
        log.info("站内信保存成功，userId={}, template={}", notificationDto.getUserId(), notificationDto.getTemplate());
    }

    /**
     * 根据模板生成通知标题
     *
     * @param template 通知模板
     * @return 通知标题
     */
    private String generateTitle(String template) {
        if (template == null) {
            return "系统通知";
        }
        switch (template) {
            case "welcome_register":
                return "欢迎注册";
            default:
                return "系统通知";
        }
    }
}
