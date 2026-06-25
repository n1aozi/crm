/**
 * @author hellowolrd  2026/06/25 15:10
 * @description: 审计日志消费者，监听AUDIT_LOG_QUEUE并写入数据库
 */
package com.ccsu.crm.auth.consumer;

import com.ccsu.crm.auth.entity.SysAuditLog;
import com.ccsu.crm.auth.service.SysAuditLogService;
import com.ccsu.crm.common.mq.MessageDto;
import com.ccsu.crm.common.mq.MqConstants;
import com.ccsu.crm.common.mq.dto.AuditLogDto;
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
public class AuditLogConsumer {

    private final SysAuditLogService sysAuditLogService;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String AUDIT_PROCESSED_KEY_PREFIX = "audit:processed:";

    @RabbitListener(queues = MqConstants.AUDIT_LOG_QUEUE)
    public void handleAuditLog(@Payload MessageDto<AuditLogDto> messageDto,
                               Channel channel,
                               @Header(AmqpHeaders.DELIVERY_TAG) long tag) {
        String messageId = messageDto.getMessageId();
        try {
            // 幂等校验：基于messageId去重
            Boolean isNew = redisTemplate.opsForValue().setIfAbsent(
                    AUDIT_PROCESSED_KEY_PREFIX + messageId, "1", 24, TimeUnit.HOURS);

            if (Boolean.FALSE.equals(isNew)) {
                log.warn("审计日志消息重复消费，messageId={}，直接ACK跳过", messageId);
                channel.basicAck(tag, false);
                return;
            }

            AuditLogDto auditLogDto = messageDto.getData();
            if (auditLogDto == null) {
                log.warn("审计日志消息数据为空，messageId={}", messageId);
                channel.basicAck(tag, false);
                return;
            }

            // 转换DTO为实体并保存
            SysAuditLog sysAuditLog = new SysAuditLog();
            sysAuditLog.setUserId(auditLogDto.getUserId());
            sysAuditLog.setUsername(auditLogDto.getUsername());
            sysAuditLog.setAction(auditLogDto.getAction());
            sysAuditLog.setModule(auditLogDto.getModule());
            sysAuditLog.setMethod(auditLogDto.getMethod());
            sysAuditLog.setParams(auditLogDto.getParams());
            sysAuditLog.setIp(auditLogDto.getIp());
            sysAuditLog.setResult(auditLogDto.getResult());
            sysAuditLog.setCostTime(auditLogDto.getCostTime());
            sysAuditLog.setErrorMsg(auditLogDto.getErrorMsg());
            sysAuditLog.setCreateTime(auditLogDto.getCreateTime());

            sysAuditLogService.save(sysAuditLog);
            log.info("审计日志保存成功，messageId={}, action={}", messageId, auditLogDto.getAction());

            channel.basicAck(tag, false);
        } catch (Exception e) {
            log.error("处理审计日志失败，messageId={}，转死信队列", messageId, e);
            try {
                // 不重试，转死信队列
                channel.basicNack(tag, false, false);
            } catch (Exception ex) {
                log.error("NACK失败，messageId={}", messageId, ex);
            }
        }
    }
}
