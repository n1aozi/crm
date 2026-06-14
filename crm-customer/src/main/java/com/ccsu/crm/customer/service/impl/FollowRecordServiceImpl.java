/**
 * @author hellowolrd  2026-06-12 11:30:00
 * @description: 跟进记录服务实现类
 */
package com.ccsu.crm.customer.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ccsu.crm.customer.entity.FollowRecord;
import com.ccsu.crm.customer.mapper.FollowRecordMapper;
import com.ccsu.crm.customer.service.FollowRecordService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FollowRecordServiceImpl extends ServiceImpl<FollowRecordMapper, FollowRecord> implements FollowRecordService {

    @Override
    public List<FollowRecord> listByCustomerId(Long customerId) {
        LambdaQueryWrapper<FollowRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FollowRecord::getCustomerId, customerId)
                .orderByDesc(FollowRecord::getFollowTime);
        return list(wrapper);
    }

    @Override
    public List<FollowRecord> listPending(Long followerId) {
        LambdaQueryWrapper<FollowRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FollowRecord::getFollowerId, followerId)
                .le(FollowRecord::getNextFollowTime, LocalDateTime.now())
                .orderByAsc(FollowRecord::getNextFollowTime);
        return list(wrapper);
    }
}
