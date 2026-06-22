/**
 * @author hellowolrd  2026-06-22 15:30:00
 * @description: 销售订单服务接口
 */
package com.ccsu.crm.customer.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ccsu.crm.customer.entity.SalesOrder;
import com.ccsu.crm.customer.vo.MonthlySalesVO;

import java.util.List;

public interface SalesOrderService extends IService<SalesOrder> {

    /**
     * 获取月度销售额统计
     * @param startDate 起始日期
     * @param endDate 结束日期
     * @return 月度销售额列表（含环比增长率）
     */
    List<MonthlySalesVO> getMonthlySales(String startDate, String endDate);
}
