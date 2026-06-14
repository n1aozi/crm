/**
 * @author hellowolrd  2026-06-12 11:30:00
 * @description: 联系人服务实现类
 */
package com.ccsu.crm.customer.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ccsu.crm.customer.entity.CustomerContact;
import com.ccsu.crm.customer.mapper.CustomerContactMapper;
import com.ccsu.crm.customer.service.CustomerContactService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerContactServiceImpl extends ServiceImpl<CustomerContactMapper, CustomerContact> implements CustomerContactService {

    @Override
    public List<CustomerContact> listByCustomerId(Long customerId) {
        LambdaQueryWrapper<CustomerContact> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CustomerContact::getCustomerId, customerId)
                .orderByDesc(CustomerContact::getIsPrimary);
        return list(wrapper);
    }

    @Override
    public boolean setPrimary(Long id) {
        CustomerContact contact = getById(id);
        if (contact == null) {
            return false;
        }
        // 将同客户的其他联系人设为非主联系人
        CustomerContact update = new CustomerContact();
        update.setIsPrimary(0);
        LambdaQueryWrapper<CustomerContact> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CustomerContact::getCustomerId, contact.getCustomerId());
        update(update, wrapper);

        // 设置当前联系人为主联系人
        contact.setIsPrimary(1);
        return updateById(contact);
    }
}
