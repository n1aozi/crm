/**
 * @author hellowolrd  2026-06-12 11:30:00
 * @description: 联系人服务接口
 */
package com.ccsu.crm.customer.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ccsu.crm.customer.entity.CustomerContact;
import com.ccsu.crm.customer.vo.CustomerContactVO;

import java.util.List;

public interface CustomerContactService extends IService<CustomerContact> {

    /**
     * 查询客户的所有联系人（包含客户名称）
     */
    List<CustomerContactVO> listByCustomerIdWithDetails(Long customerId);

    /**
     * 设为主联系人
     */
    boolean setPrimary(Long id);
}
