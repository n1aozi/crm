/**
 * @author hellowolrd  2026/06/25 09:04
 * @description: 公海池回收消费者，监听 POOL_RECYCLE_QUEUE 分批处理回收任务
 */
package com.ccsu.crm.customer.consumer;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ccsu.crm.common.mq.MessageDto;
import com.ccsu.crm.common.mq.MqConstants;
import com.ccsu.crm.common.mq.dto.PoolRecycleTaskDto;
import com.ccsu.crm.customer.entity.Customer;
import com.ccsu.crm.customer.entity.FollowRecord;
import com.ccsu.crm.customer.mapper.CustomerMapper;
import com.ccsu.crm.customer.mapper.FollowRecordMapper;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 公海池回收消费者
 * 监听 POOL_RECYCLE_QUEUE，接收 PoolRecycleTaskDto 分批处理客户回收
 * 手动 ACK，处理失败时 basicNack 转死信队列（不重试）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PoolRecycleConsumer {

    private final CustomerMapper customerMapper;

    private final FollowRecordMapper followRecordMapper;

    /**
     * 处理公海回收任务消息
     * 对每批客户ID，查询最新跟进记录，判断是否需回收，符合条件则更新为公海客户
     *
     * @param messageDto 消息体
     * @param channel    RabbitMQ 通道
     * @param tag        消息投递标签
     */
    @RabbitListener(queues = MqConstants.POOL_RECYCLE_QUEUE)
    public void handlePoolRecycleTask(MessageDto<PoolRecycleTaskDto> messageDto,
                                      Channel channel,
                                      @Header(AmqpHeaders.DELIVERY_TAG) long tag) throws IOException {
        try {
            PoolRecycleTaskDto data = messageDto.getData();
            log.info("收到公海回收任务消息, messageId={}, ruleId={}, batchNo={}/{}, customerCount={}",
                    messageDto.getMessageId(),
                    data != null ? data.getRuleId() : null,
                    data != null ? data.getBatchNo() : null,
                    data != null ? data.getTotalBatch() : null,
                    data != null && data.getCustomerIds() != null ? data.getCustomerIds().size() : 0);

            if (data == null || data.getCustomerIds() == null || data.getCustomerIds().isEmpty()) {
                log.warn("公海回收任务消息数据为空, messageId={}", messageDto.getMessageId());
                channel.basicAck(tag, false);
                return;
            }

            List<Long> customerIds = data.getCustomerIds();
            LocalDateTime deadline = data.getDeadline();
            int recycledCount = 0;

            for (Long customerId : customerIds) {
                try {
                    // 查询客户信息
                    Customer customer = customerMapper.selectById(customerId);
                    if (customer == null || customer.getStatus() == null
                            || customer.getStatus() != 1 || customer.getOwnerId() == null) {
                        // 客户不存在或不在有效状态或无负责人，跳过
                        continue;
                    }

                    // 查询该客户最近的跟进记录（保留原有逻辑）
                    LambdaQueryWrapper<FollowRecord> followWrapper = new LambdaQueryWrapper<>();
                    followWrapper.eq(FollowRecord::getCustomerId, customerId)
                            .orderByDesc(FollowRecord::getFollowTime)
                            .last("limit 1");
                    FollowRecord lastFollow = followRecordMapper.selectOne(followWrapper);

                    // 判断是否需要回收：无跟进记录且创建时间超期 / 最后跟进时间超期
                    boolean needRecycle = false;
                    if (lastFollow == null) {
                        // 没有跟进记录，按创建时间判断
                        if (customer.getCreateTime() != null && customer.getCreateTime().isBefore(deadline)) {
                            needRecycle = true;
                        }
                    } else if (lastFollow.getFollowTime() != null && lastFollow.getFollowTime().isBefore(deadline)) {
                        needRecycle = true;
                    }

                    if (needRecycle) {
                        // 符合条件则更新 owner_id=null, status=2, into_pool_time=now
                        Customer update = new Customer();
                        update.setId(customerId);
                        update.setOwnerId(null);
                        update.setStatus(2);
                        update.setIntoPoolTime(LocalDateTime.now());
                        customerMapper.updateById(update);
                        recycledCount++;
                    }
                } catch (Exception e) {
                    log.error("处理客户[{}]回收失败, 跳过该客户", customerId, e);
                }
            }

            log.info("公海回收任务处理完成, messageId={}, ruleId={}, batchNo={}/{}, 总客户数={}, 回收数={}",
                    messageDto.getMessageId(), data.getRuleId(), data.getBatchNo(), data.getTotalBatch(),
                    customerIds.size(), recycledCount);

            // 处理成功，手动 ACK
            channel.basicAck(tag, false);
        } catch (Exception e) {
            log.error("处理公海回收任务消息失败, messageId={}, 转死信队列",
                    messageDto != null ? messageDto.getMessageId() : null, e);
            // 处理失败，basicNack 不重试，转死信队列
            channel.basicNack(tag, false, false);
        }
    }
}
