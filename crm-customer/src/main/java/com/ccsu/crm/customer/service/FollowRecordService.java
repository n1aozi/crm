/**
 * @author hellowolrd  2026-06-12 11:30:00
 * @description: 跟进记录服务接口
 */
package com.ccsu.crm.customer.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ccsu.crm.customer.entity.FollowRecord;
import com.ccsu.crm.customer.vo.FollowRecordVO;

import java.util.List;

public interface FollowRecordService extends IService<FollowRecord> {

    /**
     * 查询客户的跟进记录（按时间倒序，包含关联信息）
     */
    List<FollowRecordVO> listByCustomerIdWithDetails(Long customerId);

    /**
     * 根据客户名称查询跟进记录（按时间倒序，包含关联信息）
     */
    List<FollowRecordVO> listByCustomerNameWithDetails(String customerName);

    /**
     * 查询待跟进记录（包含关联信息）
     */
    List<FollowRecordVO> listPendingWithDetails(Long followerId);
}
