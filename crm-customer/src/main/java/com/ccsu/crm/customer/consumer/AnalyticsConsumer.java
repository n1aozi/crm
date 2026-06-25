/**
 * @author hellowolrd  2026/06/25 08:45
 * @description: 统计分析消费者，监听 ANALYTICS_SYNC_QUEUE，清除 Redis 统计缓存
 */
package com.ccsu.crm.customer.consumer;

import com.ccsu.crm.common.mq.MessageDto;
import com.ccsu.crm.common.mq.MqConstants;
import com.ccsu.crm.common.mq.dto.AnalyticsEventDto;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 统计分析消费者
 * 监听 ANALYTICS_SYNC_QUEUE，接收到统计事件后清除 Redis 中的客户统计概览缓存
 * 手动 ACK，处理失败时 basicNack 转死信队列（不重试）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AnalyticsConsumer {

    private static final String CUSTOMER_OVERVIEW_CACHE_KEY = "statistics:customer:overview";

    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * 处理统计事件消息，清除客户统计概览缓存
     *
     * @param messageDto 消息体
     * @param channel    RabbitMQ 通道
     * @param tag        消息投递标签
     */
    @RabbitListener(queues = MqConstants.ANALYTICS_SYNC_QUEUE)
    public void handleAnalyticsEvent(MessageDto<AnalyticsEventDto> messageDto,
                                     Channel channel,
                                     @Header(AmqpHeaders.DELIVERY_TAG) long tag) throws IOException {
        try {
            AnalyticsEventDto data = messageDto.getData();
            log.info("收到统计事件消息, messageId={}, eventType={}, entityType={}, action={}, entityId={}",
                    messageDto.getMessageId(), messageDto.getEventType(),
                    data != null ? data.getEntityType() : null,
                    data != null ? data.getAction() : null,
                    data != null ? data.getEntityId() : null);

            // 清除客户统计概览缓存
            Boolean deleted = redisTemplate.delete(CUSTOMER_OVERVIEW_CACHE_KEY);
            log.info("清除客户统计概览缓存, key={}, deleted={}", CUSTOMER_OVERVIEW_CACHE_KEY, deleted);

            // 处理成功，手动 ACK
            channel.basicAck(tag, false);
        } catch (Exception e) {
            log.error("处理统计事件消息失败, messageId={}, 转死信队列",
                    messageDto != null ? messageDto.getMessageId() : null, e);
            // 处理失败，basicNack 不重试，转死信队列
            channel.basicNack(tag, false, false);
        }
    }
}
