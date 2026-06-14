/**
 * @author hellowolrd  2026-06-12 11:30:00
 * @description: 客户画像服务接口
 */
package com.ccsu.crm.customer.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ccsu.crm.customer.entity.CustomerProfile;

public interface CustomerProfileService extends IService<CustomerProfile> {

    /**
     * 根据客户ID查询画像
     */
    CustomerProfile getByCustomerId(Long customerId);

    /**
     * 新增或更新画像
     */
    boolean saveOrUpdateByCustomerId(CustomerProfile profile);
}
