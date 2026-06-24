/**
 * @author hellowolrd  2026-06-24 10:30:00
 * @description: 客户统计服务接口
 */
package com.ccsu.crm.customer.service;

import com.ccsu.crm.customer.vo.CustomerStatisticsVO;

public interface CustomerStatisticsService {

    /**
     * 获取客户分析聚合数据（卡片指标 + 行业分布 + 等级分布 + 近12个月趋势）
     * @return 客户统计聚合数据
     */
    CustomerStatisticsVO getCustomerOverview();
}
