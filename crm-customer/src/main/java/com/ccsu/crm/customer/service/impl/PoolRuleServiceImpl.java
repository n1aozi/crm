/**
 * @author hellowolrd  2026-06-12 11:30:00
 * @description: 公海池回收规则服务实现类
 */
package com.ccsu.crm.customer.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ccsu.crm.common.mq.MessageDto;
import com.ccsu.crm.common.mq.MqConstants;
import com.ccsu.crm.common.mq.dto.PoolRecycleTaskDto;
import com.ccsu.crm.customer.entity.Customer;
import com.ccsu.crm.customer.entity.FollowRecord;
import com.ccsu.crm.customer.entity.PoolRule;
import com.ccsu.crm.customer.mapper.CustomerMapper;
import com.ccsu.crm.customer.mapper.FollowRecordMapper;
import com.ccsu.crm.customer.mapper.PoolRuleMapper;
import com.ccsu.crm.customer.service.PoolRuleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PoolRuleServiceImpl extends ServiceImpl<PoolRuleMapper, PoolRule> implements PoolRuleService {

    /**
     * 每批处理的客户数量
     */
    private static final int BATCH_SIZE = 100;

    private final CustomerMapper customerMapper;

    private final FollowRecordMapper followRecordMapper;

    private final RabbitTemplate rabbitTemplate;

    /**
     * 执行公海回收（异步分批发送消息）
     * 查询符合回收条件的客户，分批（每批100个）构建 PoolRecycleTaskDto 发送到 RabbitMQ
     * 消息发送失败不影响业务逻辑
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean executeRecycle() {
        // 查询所有启用的规则
        LambdaQueryWrapper<PoolRule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PoolRule::getEnabled, 1);
        List<PoolRule> rules = list(wrapper);

        for (PoolRule rule : rules) {
            // 查询符合条件的客户（保留原有查询逻辑）
            LambdaQueryWrapper<Customer> customerWrapper = new LambdaQueryWrapper<>();
            customerWrapper.eq(Customer::getStatus, 1)
                    .isNotNull(Customer::getOwnerId);
            if (rule.getLevel() != null) {
                customerWrapper.eq(Customer::getLevel, rule.getLevel());
            }
            List<Customer> customers = customerMapper.selectList(customerWrapper);

            if (customers.isEmpty()) {
                log.info("规则[{}]未查询到符合条件的客户, 跳过", rule.getId());
                continue;
            }

            // 计算回收截止时间（从规则配置的未跟进天数计算）
            LocalDateTime deadline = LocalDateTime.now().minusDays(rule.getNoFollowDays());

            // 提取客户ID列表
            List<Long> customerIds = customers.stream()
                    .map(Customer::getId)
                    .collect(Collectors.toList());

            // 分批处理（每批 100 个）
            int totalBatch = (customerIds.size() + BATCH_SIZE - 1) / BATCH_SIZE;

            for (int i = 0; i < totalBatch; i++) {
                int from = i * BATCH_SIZE;
                int to = Math.min(from + BATCH_SIZE, customerIds.size());
                List<Long> batchIds = customerIds.subList(from, to);

                // 构建任务 DTO
                PoolRecycleTaskDto taskDto = PoolRecycleTaskDto.builder()
                        .ruleId(rule.getId())
                        .customerIds(batchIds)
                        .batchNo(i + 1)
                        .totalBatch(totalBatch)
                        .deadline(deadline)
                        .noFollowDays(rule.getNoFollowDays())
                        .build();

                // 包装为通用消息 DTO
                MessageDto<PoolRecycleTaskDto> messageDto = MessageDto.<PoolRecycleTaskDto>builder()
                        .messageId(UUID.randomUUID().toString())
                        .eventType("pool.recycle")
                        .timestamp(System.currentTimeMillis())
                        .source("crm-customer")
                        .data(taskDto)
                        .build();

                // 消息发送失败不应影响业务逻辑，try-catch 包裹
                try {
                    rabbitTemplate.convertAndSend(MqConstants.BUSINESS_EXCHANGE, "pool.recycle.task", messageDto);
                    log.info("发送公海回收任务消息成功, ruleId={}, batchNo={}/{}, customerCount={}",
                            rule.getId(), i + 1, totalBatch, batchIds.size());
                } catch (Exception e) {
                    log.error("发送公海回收任务消息失败, ruleId={}, batchNo={}/{}, 消息发送失败不影响业务逻辑",
                            rule.getId(), i + 1, totalBatch, e);
                }
            }
        }
        return true;
    }

    /**
     * 同步执行公海回收（保留原有同步逻辑，作为可选的即时回收方法）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean executeRecycleSync() {
        LambdaQueryWrapper<PoolRule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PoolRule::getEnabled, 1);
        List<PoolRule> rules = list(wrapper);

        for (PoolRule rule : rules) {
            // 查询符合条件的客户
            LambdaQueryWrapper<Customer> customerWrapper = new LambdaQueryWrapper<>();
            customerWrapper.eq(Customer::getStatus, 1)
                    .isNotNull(Customer::getOwnerId);
            if (rule.getLevel() != null) {
                customerWrapper.eq(Customer::getLevel, rule.getLevel());
            }
            List<Customer> customers = customerMapper.selectList(customerWrapper);

            LocalDateTime deadline = LocalDateTime.now().minusDays(rule.getNoFollowDays());

            for (Customer customer : customers) {
                // 查询该客户最近的跟进记录
                LambdaQueryWrapper<FollowRecord> followWrapper = new LambdaQueryWrapper<>();
                followWrapper.eq(FollowRecord::getCustomerId, customer.getId())
                        .orderByDesc(FollowRecord::getFollowTime)
                        .last("limit 1");
                FollowRecord lastFollow = followRecordMapper.selectOne(followWrapper);

                // 判断是否需要回收：无跟进记录 或 最后跟进时间超过期限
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
                    Customer update = new Customer();
                    update.setId(customer.getId());
                    update.setOwnerId(null);
                    update.setStatus(2);
                    update.setIntoPoolTime(LocalDateTime.now());
                    customerMapper.updateById(update);
                }
            }
        }
        return true;
    }
}
