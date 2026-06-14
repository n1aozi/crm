/**
 * @author hellowolrd  2026-06-12 11:30:00
 * @description: 公海池回收规则服务实现类
 */
package com.ccsu.crm.customer.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ccsu.crm.customer.entity.Customer;
import com.ccsu.crm.customer.entity.FollowRecord;
import com.ccsu.crm.customer.entity.PoolRule;
import com.ccsu.crm.customer.mapper.CustomerMapper;
import com.ccsu.crm.customer.mapper.FollowRecordMapper;
import com.ccsu.crm.customer.mapper.PoolRuleMapper;
import com.ccsu.crm.customer.service.PoolRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PoolRuleServiceImpl extends ServiceImpl<PoolRuleMapper, PoolRule> implements PoolRuleService {

    @Autowired
    private CustomerMapper customerMapper;

    @Autowired
    private FollowRecordMapper followRecordMapper;

    @Override
    public boolean executeRecycle() {
        LambdaQueryWrapper<PoolRule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PoolRule::getEnabled, 1);
        List<PoolRule> rules = list(wrapper);

        for (PoolRule rule : rules) {
            // 查询符合条件的客户
            LambdaQueryWrapper<Customer> customerWrapper = new LambdaQueryWrapper<>();
            customerWrapper.eq(Customer::getStatus, 1)
                    .isNotNull(Customer::getOwnerId);
            if (rule.getLevel() != null) {
                customerWrapper.eq(Customer::getLevel, rule.getLevel());
            }
            List<Customer> customers = customerMapper.selectList(customerWrapper);

            LocalDateTime deadline = LocalDateTime.now().minusDays(rule.getNoFollowDays());

            for (Customer customer : customers) {
                // 查询该客户最近的跟进记录
                LambdaQueryWrapper<FollowRecord> followWrapper = new LambdaQueryWrapper<>();
                followWrapper.eq(FollowRecord::getCustomerId, customer.getId())
                        .orderByDesc(FollowRecord::getFollowTime)
                        .last("limit 1");
                FollowRecord lastFollow = followRecordMapper.selectOne(followWrapper);

                // 判断是否需要回收：无跟进记录 或 最后跟进时间超过期限
                boolean needRecycle = false;
                if (lastFollow == null) {
                    // 没有跟进记录，按创建时间判断
                    if (customer.getCreateTime() != null && customer.getCreateTime().isBefore(deadline)) {
                        needRecycle = true;
                    }
                } else if (lastFollow.getFollowTime() != null && lastFollow.getFollowTime().isBefore(deadline)) {
                    needRecycle = true;
                }

                if (needRecycle) {
                    Customer update = new Customer();
                    update.setId(customer.getId());
                    update.setOwnerId(null);
                    update.setStatus(2);
                    update.setIntoPoolTime(LocalDateTime.now());
                    customerMapper.updateById(update);
                }
            }
        }
        return true;
    }
}
