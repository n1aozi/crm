/**
 * @author hellowolrd  2026-06-12 11:30:00
 * @description: 跟进记录服务接口
 */
package com.ccsu.crm.customer.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ccsu.crm.customer.entity.FollowRecord;

import java.util.List;

public interface FollowRecordService extends IService<FollowRecord> {

    /**
     * 查询客户的跟进记录（按时间倒序）
     */
    List<FollowRecord> listByCustomerId(Long customerId);

    /**
     * 查询待跟进记录
     */
    List<FollowRecord> listPending(Long followerId);
}
