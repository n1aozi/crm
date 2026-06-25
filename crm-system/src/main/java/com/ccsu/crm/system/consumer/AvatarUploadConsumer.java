/**
 * @author hellowolrd  2026/06/25 17:00
 * @description: 头像上传消费者，读取临时文件上传 OSS 并回写 avatar 字段
 */
package com.ccsu.crm.system.consumer;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ccsu.crm.common.mq.MessageDto;
import com.ccsu.crm.common.mq.MqConstants;
import com.ccsu.crm.common.mq.dto.AvatarUploadTaskDto;
import com.ccsu.crm.common.utils.OSSUtil;
import com.ccsu.crm.system.entity.SysUser;
import com.ccsu.crm.system.mapper.SysUserMapper;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class AvatarUploadConsumer {

    private final OSSUtil ossUtil;
    private final SysUserMapper sysUserMapper;
    private final RabbitTemplate rabbitTemplate;
    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * 幂等去重 Redis Key 前缀
     */
    private static final String AVATAR_PROCESSED_KEY_PREFIX = "avatar:processed:";

    /**
     * 最大重试次数
     */
    private static final int MAX_RETRY_COUNT = 3;

    @RabbitListener(queues = MqConstants.AVATAR_UPLOAD_QUEUE)
    public void handleAvatarUpload(@Payload MessageDto<AvatarUploadTaskDto> messageDto,
                                   Channel channel,
                                   @Header(AmqpHeaders.DELIVERY_TAG) long tag,
                                   @Header(name = "x-retry-count", required = false) Integer retryCount) {
        String messageId = messageDto.getMessageId();
        int currentRetryCount = retryCount == null ? 0 : retryCount;
        try {
            // 幂等校验：基于messageId去重
            Boolean isNew = redisTemplate.opsForValue().setIfAbsent(
                    AVATAR_PROCESSED_KEY_PREFIX + messageId, "1", 24, TimeUnit.HOURS);

            if (Boolean.FALSE.equals(isNew)) {
                log.warn("头像上传消息重复消费，messageId={}，直接ACK跳过", messageId);
                channel.basicAck(tag, false);
                return;
            }

            AvatarUploadTaskDto taskDto = messageDto.getData();
            if (taskDto == null) {
                log.warn("头像上传消息数据为空，messageId={}", messageId);
                channel.basicAck(tag, false);
                return;
            }

            Long userId = taskDto.getUserId();
            String tempFilePath = taskDto.getTempFilePath();
            String fileName = taskDto.getFileName();
            log.info("收到头像上传消息，messageId={}, userId={}, tempFilePath={}, retryCount={}",
                    messageId, userId, tempFilePath, currentRetryCount);

            // 1. 读取临时文件为 byte[]
            File tempFile = new File(tempFilePath);
            if (!tempFile.exists() || !tempFile.isFile()) {
                log.error("临时文件不存在，messageId={}, tempFilePath={}", messageId, tempFilePath);
                channel.basicNack(tag, false, false);
                return;
            }
            byte[] bytes = Files.readAllBytes(tempFile.toPath());

            // 2. 生成 objectName：avatars/{UUID}.{suffix}（从 fileName 提取 suffix）
            String suffix = "";
            if (fileName != null && fileName.contains(".")) {
                suffix = fileName.substring(fileName.lastIndexOf("."));
            }
            String objectName = "avatars/" + UUID.randomUUID() + suffix;

            // 3. 调用 OSSUtil 上传
            String returnedObjectName = ossUtil.uploadBytesAndReturnName(objectName, bytes);
            log.info("头像上传 OSS 成功，messageId={}, userId={}, objectName={}", messageId, userId, returnedObjectName);

            // 4. 更新 sys_user 表的 avatar 字段
            LambdaUpdateWrapper<SysUser> updateWrapper = new LambdaUpdateWrapper<SysUser>()
                    .eq(SysUser::getId, userId)
                    .set(SysUser::getAvatar, returnedObjectName);
            int rows = sysUserMapper.update(null, updateWrapper);
            log.info("头像字段回写完成，messageId={}, userId={}, 影响行数={}", messageId, userId, rows);

            // 5. 上传成功后删除临时文件
            deleteTempFile(tempFilePath, messageId);

            channel.basicAck(tag, false);
            log.info("头像上传消息处理完成，messageId={}", messageId);
        } catch (Exception e) {
            log.error("处理头像上传消息失败，messageId={}, retryCount={}", messageId, currentRetryCount, e);
            handleRetry(messageDto, channel, tag, messageId, currentRetryCount);
        }
    }

    /**
     * 处理重试逻辑：
     * - retryCount < MAX_RETRY_COUNT：删除幂等键，重新投递消息（x-retry-count +1），ACK 原消息
     * - retryCount >= MAX_RETRY_COUNT：转死信队列
     *
     * @param messageDto       原消息
     * @param channel          RabbitMQ 通道
     * @param tag              消息投递标签
     * @param messageId        消息ID
     * @param currentRetryCount 当前重试次数
     */
    private void handleRetry(MessageDto<AvatarUploadTaskDto> messageDto, Channel channel, long tag,
                             String messageId, int currentRetryCount) {
        try {
            if (currentRetryCount < MAX_RETRY_COUNT) {
                // 删除幂等键，以便重试时可以重新处理
                redisTemplate.delete(AVATAR_PROCESSED_KEY_PREFIX + messageId);
                // 重新投递消息到队列，x-retry-count +1
                int nextRetryCount = currentRetryCount + 1;
                rabbitTemplate.convertAndSend(MqConstants.BUSINESS_EXCHANGE, "avatar.upload", messageDto, message -> {
                    message.getMessageProperties().setHeader("x-retry-count", nextRetryCount);
                    return message;
                });
                log.info("头像上传消息重试投递，messageId={}, nextRetryCount={}", messageId, nextRetryCount);
                channel.basicAck(tag, false);
            } else {
                log.error("头像上传消息重试次数已达上限，messageId={}, retryCount={}，转死信队列", messageId, currentRetryCount);
                channel.basicNack(tag, false, false);
            }
        } catch (Exception ex) {
            log.error("重试投递失败，messageId={}", messageId, ex);
            try {
                channel.basicNack(tag, false, false);
            } catch (Exception ex2) {
                log.error("NACK失败，messageId={}", messageId, ex2);
            }
        }
    }

    /**
     * 删除临时文件，删除失败不影响主流程，仅记录警告日志
     */
    private void deleteTempFile(String tempFilePath, String messageId) {
        try {
            Files.deleteIfExists(Paths.get(tempFilePath));
            log.info("临时文件已删除，messageId={}, tempFilePath={}", messageId, tempFilePath);
        } catch (Exception e) {
            log.warn("删除临时文件失败，不影响主流程，messageId={}, tempFilePath={}", messageId, tempFilePath, e);
        }
    }
}
