/**
 * @author hellowolrd  2026-06-12 11:30:00
 * @description: 客户画像服务实现类
 */
package com.ccsu.crm.customer.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ccsu.crm.customer.entity.CustomerProfile;
import com.ccsu.crm.customer.mapper.CustomerProfileMapper;
import com.ccsu.crm.customer.service.CustomerProfileService;
import org.springframework.stereotype.Service;

@Service
public class CustomerProfileServiceImpl extends ServiceImpl<CustomerProfileMapper, CustomerProfile> implements CustomerProfileService {

    @Override
    public CustomerProfile getByCustomerId(Long customerId) {
        LambdaQueryWrapper<CustomerProfile> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CustomerProfile::getCustomerId, customerId);
        return getOne(wrapper);
    }

    @Override
    public boolean saveOrUpdateByCustomerId(CustomerProfile profile) {
        LambdaQueryWrapper<CustomerProfile> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CustomerProfile::getCustomerId, profile.getCustomerId());
        CustomerProfile exist = getOne(wrapper);
        if (exist != null) {
            profile.setId(exist.getId());
            return updateById(profile);
        }
        return save(profile);
    }
}
