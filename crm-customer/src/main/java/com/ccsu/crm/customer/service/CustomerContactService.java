/**
 * @author hellowolrd  2026-06-12 11:30:00
 * @description: 联系人服务接口
 */
package com.ccsu.crm.customer.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ccsu.crm.customer.entity.CustomerContact;

import java.util.List;

public interface CustomerContactService extends IService<CustomerContact> {

    /**
     * 查询客户的所有联系人
     */
    List<CustomerContact> listByCustomerId(Long customerId);

    /**
     * 设为主联系人
     */
    boolean setPrimary(Long id);
}
