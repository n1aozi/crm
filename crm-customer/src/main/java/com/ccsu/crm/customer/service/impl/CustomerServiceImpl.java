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
import com.ccsu.crm.common.result.Result;
import com.ccsu.crm.customer.entity.Customer;
import com.ccsu.crm.customer.entity.CustomerContact;
import com.ccsu.crm.customer.entity.CustomerTag;
import com.ccsu.crm.customer.feign.SystemUserFeignClient;
import com.ccsu.crm.customer.feign.dto.SysUserDTO;
import com.ccsu.crm.customer.mapper.CustomerContactMapper;
import com.ccsu.crm.customer.mapper.CustomerMapper;
import com.ccsu.crm.customer.mapper.CustomerTagMapper;
import com.ccsu.crm.customer.service.CustomerService;
import com.ccsu.crm.customer.vo.CustomerDetailVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CustomerServiceImpl extends ServiceImpl<CustomerMapper, Customer> implements CustomerService {

    @Autowired
    private CustomerContactMapper customerContactMapper;

    @Autowired
    private CustomerTagMapper customerTagMapper;

    @Autowired
    private SystemUserFeignClient systemUserFeignClient;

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
                Result<SysUserDTO> result = systemUserFeignClient.getUserById(customer.getOwnerId());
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
    public boolean assignOwner(Long customerId, Long ownerId) {
        Customer customer = new Customer();
        customer.setId(customerId);
        customer.setOwnerId(ownerId);
        customer.setStatus(1);
        customer.setIntoPoolTime(null);
        return updateById(customer);
    }

    @Override
    public boolean transferCustomer(Long customerId, Long newOwnerId) {
        Customer customer = new Customer();
        customer.setId(customerId);
        customer.setOwnerId(newOwnerId);
        return updateById(customer);
    }

    @Override
    public boolean toPool(Long customerId) {
        Customer customer = new Customer();
        customer.setId(customerId);
        customer.setOwnerId(null);
        customer.setStatus(2);
        customer.setIntoPoolTime(LocalDateTime.now());
        return updateById(customer);
    }

    @Override
    public boolean claimCustomer(Long customerId, Long ownerId) {
        Customer customer = new Customer();
        customer.setId(customerId);
        customer.setOwnerId(ownerId);
        customer.setStatus(1);
        customer.setIntoPoolTime(null);
        return updateById(customer);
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
}
