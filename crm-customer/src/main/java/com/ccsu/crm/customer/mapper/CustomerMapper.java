/**
 * @author hellowolrd  2026-06-12 11:30:00
 * @description: 客户信息Mapper
 */
package com.ccsu.crm.customer.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ccsu.crm.customer.entity.Customer;
import com.ccsu.crm.customer.vo.CustomerStatisticsVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface CustomerMapper extends BaseMapper<Customer> {

    /**
     * 客户行业分布统计
     * @return 行业分布列表
     */
    List<CustomerStatisticsVO.DistributionItem> selectIndustryDistribution();

    /**
     * 客户等级分布统计
     * @return 等级分布列表
     */
    List<CustomerStatisticsVO.DistributionItem> selectLevelDistribution();

    /**
     * 统计近30天有跟进记录的活跃客户数（去重）
     * @return 活跃客户数
     */
    Long selectActiveCustomerCount();

    /**
     * 按月统计新增客户数（近12个月）
     * @param startDate 起始月份 YYYY-MM-01
     * @param endDate 结束月份下个月 YYYY-MM-01
     * @return 每月新增客户数，key: month(YYYY-MM), value: count
     */
    List<Map<String, Object>> selectMonthlyNewTrend(@Param("startDate") String startDate, @Param("endDate") String endDate);

    /**
     * 按月统计活跃客户数（当月有跟进记录的去重客户数，近12个月）
     * @param startDate 起始月份 YYYY-MM-01
     * @param endDate 结束月份下个月 YYYY-MM-01
     * @return 每月活跃客户数，key: month(YYYY-MM), value: count
     */
    List<Map<String, Object>> selectMonthlyActiveTrend(@Param("startDate") String startDate, @Param("endDate") String endDate);
}
