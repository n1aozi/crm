/**
 * @author hellowolrd  2026-06-12 11:30:00
 * @description: 跟进记录服务实现类
 */
package com.ccsu.crm.customer.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ccsu.crm.common.dto.SysUserDTO;
import com.ccsu.crm.common.feign.SystemUserClient;
import com.ccsu.crm.common.mq.dto.AnalyticsEventDto;
import com.ccsu.crm.common.result.Result;
import com.ccsu.crm.customer.entity.Customer;
import com.ccsu.crm.customer.entity.CustomerContact;
import com.ccsu.crm.customer.entity.FollowRecord;
import com.ccsu.crm.customer.event.AnalyticsEvent;
import com.ccsu.crm.customer.mapper.CustomerContactMapper;
import com.ccsu.crm.customer.mapper.CustomerMapper;
import com.ccsu.crm.customer.mapper.FollowRecordMapper;
import com.ccsu.crm.customer.service.FollowRecordService;
import com.ccsu.crm.customer.vo.FollowRecordVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FollowRecordServiceImpl extends ServiceImpl<FollowRecordMapper, FollowRecord> implements FollowRecordService {

    private final CustomerMapper customerMapper;
    private final CustomerContactMapper customerContactMapper;
    private final SystemUserClient systemUserClient;
    private final ApplicationEventPublisher applicationEventPublisher;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean save(FollowRecord entity) {
        boolean result = super.save(entity);
        publishAnalyticsEvent("save", entity.getId());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateById(FollowRecord entity) {
        boolean result = super.updateById(entity);
        publishAnalyticsEvent("update", entity.getId());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeById(Serializable id) {
        boolean result = super.removeById(id);
        publishAnalyticsEvent("delete", id instanceof Long ? (Long) id : null);
        return result;
    }

    @Override
    public List<FollowRecordVO> listByCustomerIdWithDetails(Long customerId) {
        LambdaQueryWrapper<FollowRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FollowRecord::getCustomerId, customerId)
                .orderByDesc(FollowRecord::getFollowTime);
        List<FollowRecord> records = list(wrapper);
        return enrichRecords(records);
    }

    @Override
    public List<FollowRecordVO> listByCustomerNameWithDetails(String customerName) {
        // 先查询客户ID
        LambdaQueryWrapper<Customer> customerWrapper = new LambdaQueryWrapper<>();
        customerWrapper.like(Customer::getCustomerName, customerName);
        List<Customer> customers = customerMapper.selectList(customerWrapper);
        if (customers.isEmpty()) {
            return Collections.emptyList();
        }
        
        // 获取所有匹配的客户ID
        List<Long> customerIds = customers.stream()
                .map(Customer::getId)
                .collect(Collectors.toList());
        
        // 查询这些客户的跟进记录
        LambdaQueryWrapper<FollowRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(FollowRecord::getCustomerId, customerIds)
                .orderByDesc(FollowRecord::getFollowTime);
        List<FollowRecord> records = list(wrapper);
        return enrichRecords(records);
    }

    @Override
    public List<FollowRecordVO> listPendingWithDetails(Long followerId) {
        LambdaQueryWrapper<FollowRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FollowRecord::getFollowerId, followerId)
                .le(FollowRecord::getNextFollowTime, LocalDateTime.now())
                .orderByAsc(FollowRecord::getNextFollowTime);
        List<FollowRecord> records = list(wrapper);
        return enrichRecords(records);
    }

    /**
     * 批量填充跟进记录的关联信息（客户名称、联系人名称、跟进人名称）
     */
    private List<FollowRecordVO> enrichRecords(List<FollowRecord> records) {
        if (records.isEmpty()) {
            return Collections.emptyList();
        }

        // 收集需要查询的ID
        Set<Long> customerIds = records.stream()
                .map(FollowRecord::getCustomerId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Set<Long> followerIds = records.stream()
                .map(FollowRecord::getFollowerId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // 批量查询客户名称
        Map<Long, String> customerNameMap = new HashMap<>();
        if (!customerIds.isEmpty()) {
            List<Customer> customers = customerMapper.selectBatchIds(customerIds);
            customers.forEach(c -> customerNameMap.put(c.getId(), c.getCustomerName()));
        }

        // 批量查询客户的主联系人名称
        Map<Long, String> contactNameMap = new HashMap<>();
        if (!customerIds.isEmpty()) {
            LambdaQueryWrapper<CustomerContact> contactWrapper = new LambdaQueryWrapper<>();
            contactWrapper.in(CustomerContact::getCustomerId, customerIds)
                    .eq(CustomerContact::getIsPrimary, 1);
            List<CustomerContact> contacts = customerContactMapper.selectList(contactWrapper);
            contacts.forEach(c -> contactNameMap.put(c.getCustomerId(), c.getContactName()));
        }

        // 批量查询跟进人名称
        Map<Long, String> followerNameMap = new HashMap<>();
        for (Long followerId : followerIds) {
            try {
                Result<SysUserDTO> result = systemUserClient.getUserById(followerId);
                if (result != null && result.getCode() != null && result.getCode() == 200 && result.getData() != null) {
                    followerNameMap.put(followerId, result.getData().getRealName());
                }
            } catch (Exception e) {
                // Feign调用失败不影响主流程
            }
        }

        // 组装VO
        return records.stream().map(record -> {
            FollowRecordVO vo = new FollowRecordVO();
            BeanUtils.copyProperties(record, vo);
            vo.setCustomerName(customerNameMap.getOrDefault(record.getCustomerId(), ""));
            vo.setContactName(contactNameMap.getOrDefault(record.getCustomerId(), ""));
            vo.setFollowerName(followerNameMap.getOrDefault(record.getFollowerId(), ""));
            return vo;
        }).collect(Collectors.toList());
    }

    /**
     * 发布统计分析事件，事务提交后由 AnalyticsEventPublisher 监听并发送到 RabbitMQ
     *
     * @param action   操作动作
     * @param entityId 实体ID
     */
    private void publishAnalyticsEvent(String action, Long entityId) {
        AnalyticsEventDto dto = AnalyticsEventDto.builder()
                .entityType("follow_record")
                .entityId(entityId)
                .action(action)
                .build();
        applicationEventPublisher.publishEvent(new AnalyticsEvent(this, dto));
    }
}
