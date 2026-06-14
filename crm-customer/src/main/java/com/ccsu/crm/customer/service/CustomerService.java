/**
 * @author hellowolrd  2026-06-12 11:30:00
 * @description: 客户服务接口
 */
package com.ccsu.crm.customer.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ccsu.crm.customer.entity.Customer;
import com.ccsu.crm.customer.vo.CustomerDetailVO;

public interface CustomerService extends IService<Customer> {

    /**
     * 分页查询客户列表
     */
    IPage<Customer> selectCustomerByPage(long current, long size, Customer customer);

    /**
     * 查询客户详情
     */
    CustomerDetailVO getCustomerDetail(Long id);

    /**
     * 分配负责人
     */
    boolean assignOwner(Long customerId, Long ownerId);

    /**
     * 转让客户
     */
    boolean transferCustomer(Long customerId, Long newOwnerId);

    /**
     * 放入公海池
     */
    boolean toPool(Long customerId);

    /**
     * 领取公海客户
     */
    boolean claimCustomer(Long customerId, Long ownerId);

    /**
     * 分页查询公海池客户
     */
    IPage<Customer> selectPoolCustomers(long current, long size, Customer customer);
}
