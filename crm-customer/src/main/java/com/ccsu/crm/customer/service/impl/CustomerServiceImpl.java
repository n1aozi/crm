/**
 * @author hellowolrd  2026-06-12 11:30:00
 * @description: 客户服务实现类
 */
package com.ccsu.crm.customer.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ccsu.crm.common.dto.SysUserDTO;
import com.ccsu.crm.common.feign.SystemUserClient;
import com.ccsu.crm.common.mq.dto.AnalyticsEventDto;
import com.ccsu.crm.common.result.Result;
import com.ccsu.crm.customer.entity.Customer;
import com.ccsu.crm.customer.entity.CustomerContact;
import com.ccsu.crm.customer.entity.CustomerTag;
import com.ccsu.crm.customer.event.AnalyticsEvent;
import com.ccsu.crm.customer.mapper.CustomerContactMapper;
import com.ccsu.crm.customer.mapper.CustomerMapper;
import com.ccsu.crm.customer.mapper.CustomerTagMapper;
import com.ccsu.crm.customer.service.CustomerService;
import com.ccsu.crm.customer.vo.CustomerDetailVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl extends ServiceImpl<CustomerMapper, Customer> implements CustomerService {

    private final CustomerContactMapper customerContactMapper;

    private final CustomerTagMapper customerTagMapper;

    private final SystemUserClient systemUserClient;

    private final ApplicationEventPublisher applicationEventPublisher;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean save(Customer entity) {
        boolean result = super.save(entity);
        publishAnalyticsEvent("save", entity.getId());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateById(Customer entity) {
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
    public IPage<Customer> selectCustomerByPage(long current, long size, Customer customer) {
        LambdaQueryWrapper<Customer> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(customer.getCustomerName()), Customer::getCustomerName, customer.getCustomerName())
                .eq(StringUtils.isNotBlank(customer.getIndustry()), Customer::getIndustry, customer.getIndustry())
                .eq(StringUtils.isNotBlank(customer.getSource()), Customer::getSource, customer.getSource())
                .eq(customer.getLevel() != null, Customer::getLevel, customer.getLevel())
                .eq(StringUtils.isNotBlank(customer.getRegion()), Customer::getRegion, customer.getRegion())
                .eq(customer.getStatus() != null, Customer::getStatus, customer.getStatus())
                .eq(customer.getOwnerId() != null, Customer::getOwnerId, customer.getOwnerId())
                .orderByDesc(Customer::getCreateTime);
        return page(new Page<>(current, size), wrapper);
    }

    @Override
    public CustomerDetailVO getCustomerDetail(Long id) {
        Customer customer = getById(id);
        if (customer == null) {
            return null;
        }
        CustomerDetailVO vo = new CustomerDetailVO();
        BeanUtils.copyProperties(customer, vo);

        // 查询负责人信息
        if (customer.getOwnerId() != null) {
            try {
                Result<SysUserDTO> result = systemUserClient.getUserById(customer.getOwnerId());
                if (result != null && result.getCode() != null && result.getCode() == 200) {
                    vo.setOwner(result.getData());
                }
            } catch (Exception e) {
                // Feign调用失败不影响主流程
            }
        }

        // 查询联系人
        LambdaQueryWrapper<CustomerContact> contactWrapper = new LambdaQueryWrapper<>();
        contactWrapper.eq(CustomerContact::getCustomerId, id).orderByDesc(CustomerContact::getIsPrimary);
        vo.setContacts(customerContactMapper.selectList(contactWrapper));

        // 查询标签
        LambdaQueryWrapper<CustomerTag> tagWrapper = new LambdaQueryWrapper<>();
        tagWrapper.eq(CustomerTag::getCustomerId, id);
        List<CustomerTag> tags = customerTagMapper.selectList(tagWrapper);
        vo.setTags(tags.stream().map(CustomerTag::getTagName).collect(Collectors.toList()));

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean assignOwner(Long customerId, Long ownerId) {
        Customer customer = new Customer();
        customer.setId(customerId);
        customer.setOwnerId(ownerId);
        customer.setStatus(1);
        customer.setIntoPoolTime(null);
        boolean result = updateById(customer);
        publishAnalyticsEvent("assign_owner", customerId);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean transferCustomer(Long customerId, Long newOwnerId) {
        Customer customer = new Customer();
        customer.setId(customerId);
        customer.setOwnerId(newOwnerId);
        boolean result = updateById(customer);
        publishAnalyticsEvent("transfer", customerId);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean toPool(Long customerId) {
        Customer customer = new Customer();
        customer.setId(customerId);
        customer.setOwnerId(null);
        customer.setStatus(2);
        customer.setIntoPoolTime(LocalDateTime.now());
        boolean result = updateById(customer);
        publishAnalyticsEvent("to_pool", customerId);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean claimCustomer(Long customerId, Long ownerId) {
        Customer customer = new Customer();
        customer.setId(customerId);
        customer.setOwnerId(ownerId);
        customer.setStatus(1);
        customer.setIntoPoolTime(null);
        boolean result = updateById(customer);
        publishAnalyticsEvent("claim", customerId);
        return result;
    }

    @Override
    public IPage<Customer> selectPoolCustomers(long current, long size, Customer customer) {
        LambdaQueryWrapper<Customer> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Customer::getStatus, 2)
                .like(StringUtils.isNotBlank(customer.getCustomerName()), Customer::getCustomerName, customer.getCustomerName())
                .eq(StringUtils.isNotBlank(customer.getIndustry()), Customer::getIndustry, customer.getIndustry())
                .orderByDesc(Customer::getIntoPoolTime);
        return page(new Page<>(current, size), wrapper);
    }

    /**
     * 发布统计分析事件，事务提交后由 AnalyticsEventPublisher 监听并发送到 RabbitMQ
     *
     * @param action   操作动作
     * @param entityId 实体ID
     */
    private void publishAnalyticsEvent(String action, Long entityId) {
        AnalyticsEventDto dto = AnalyticsEventDto.builder()
                .entityType("customer")
                .entityId(entityId)
                .action(action)
                .build();
        applicationEventPublisher.publishEvent(new AnalyticsEvent(this, dto));
    }
}
