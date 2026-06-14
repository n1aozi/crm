/**
 * @author hellowolrd  2026-06-12 11:30:00
 * @description: 客户标签服务实现类
 */
package com.ccsu.crm.customer.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ccsu.crm.customer.entity.CustomerTag;
import com.ccsu.crm.customer.mapper.CustomerTagMapper;
import com.ccsu.crm.customer.service.CustomerTagService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerTagServiceImpl extends ServiceImpl<CustomerTagMapper, CustomerTag> implements CustomerTagService {

    @Override
    public List<CustomerTag> listByCustomerId(Long customerId) {
        LambdaQueryWrapper<CustomerTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CustomerTag::getCustomerId, customerId);
        return list(wrapper);
    }

    @Override
    public boolean batchAddTags(Long customerId, List<String> tagNames) {
        if (tagNames == null || tagNames.isEmpty()) {
            return true;
        }
        for (String tagName : tagNames) {
            // 检查是否已存在
            LambdaQueryWrapper<CustomerTag> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(CustomerTag::getCustomerId, customerId)
                    .eq(CustomerTag::getTagName, tagName);
            if (count(wrapper) == 0) {
                CustomerTag tag = new CustomerTag();
                tag.setCustomerId(customerId);
                tag.setTagName(tagName);
                save(tag);
            }
        }
        return true;
    }

    @Override
    public boolean batchRemoveTags(Long customerId, List<String> tagNames) {
        if (tagNames == null || tagNames.isEmpty()) {
            return true;
        }
        LambdaQueryWrapper<CustomerTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CustomerTag::getCustomerId, customerId)
                .in(CustomerTag::getTagName, tagNames);
        return remove(wrapper);
    }
}
