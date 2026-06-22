/**
 * @author hellowolrd  2026-06-22 15:30:00
 * @description: 销售订单Mapper
 */
package com.ccsu.crm.customer.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ccsu.crm.customer.entity.SalesOrder;
import com.ccsu.crm.customer.vo.MonthlySalesVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SalesOrderMapper extends BaseMapper<SalesOrder> {

    /**
     * 按月汇总销售额
     * @param startDate 起始日期
     * @param endDate 结束日期
     * @return 月度销售额列表
     */
    List<MonthlySalesVO> selectMonthlySales(@Param("startDate") String startDate, @Param("endDate") String endDate);
}
