/**
 * @author hellowolrd  2026-06-24 10:30:00
 * @description: 客户统计服务实现类
 */
package com.ccsu.crm.customer.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ccsu.crm.customer.entity.Customer;
import com.ccsu.crm.customer.mapper.CustomerMapper;
import com.ccsu.crm.customer.service.CustomerStatisticsService;
import com.ccsu.crm.customer.vo.CustomerStatisticsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CustomerStatisticsServiceImpl implements CustomerStatisticsService {

    private final CustomerMapper customerMapper;

    @Override
    public CustomerStatisticsVO getCustomerOverview() {
        CustomerStatisticsVO vo = new CustomerStatisticsVO();

        // 1. 总客户数
        Long totalCustomers = customerMapper.selectCount(null);
        vo.setTotalCustomers(totalCustomers);

        // 2. 活跃客户数（近30天有跟进记录的去重客户数）
        Long activeCustomers = customerMapper.selectActiveCustomerCount();
        vo.setActiveCustomers(activeCustomers != null ? activeCustomers : 0L);

        // 3. 本月新增客户数
        YearMonth currentMonth = YearMonth.now();
        LocalDateTime monthStart = currentMonth.atDay(1).atStartOfDay();
        LocalDateTime nextMonthStart = currentMonth.plusMonths(1).atDay(1).atStartOfDay();
        QueryWrapper<Customer> newThisMonthWrapper = new QueryWrapper<>();
        newThisMonthWrapper.ge("create_time", monthStart).lt("create_time", nextMonthStart);
        Long newThisMonth = customerMapper.selectCount(newThisMonthWrapper);
        vo.setNewThisMonth(newThisMonth);

        // 4. 转化率 = 有效客户数(status=1) / 总客户数 × 100
        QueryWrapper<Customer> activeStatusWrapper = new QueryWrapper<>();
        activeStatusWrapper.eq("status", 1);
        Long activeStatusCount = customerMapper.selectCount(activeStatusWrapper);
        vo.setConversionRate(calcConversionRate(activeStatusCount, totalCustomers));

        // 5. 行业分布
        vo.setIndustryDistribution(customerMapper.selectIndustryDistribution());

        // 6. 等级分布
        vo.setLevelDistribution(customerMapper.selectLevelDistribution());

        // 7. 近12个月增长趋势
        vo.setTrend(buildTrend());

        return vo;
    }

    /**
     * 计算转化率：有效客户数 / 总客户数 × 100，保留两位小数
     */
    private BigDecimal calcConversionRate(Long activeStatusCount, Long totalCustomers) {
        if (totalCustomers == null || totalCustomers == 0) {
            return BigDecimal.ZERO;
        }
        long count = activeStatusCount != null ? activeStatusCount : 0L;
        return new BigDecimal(count)
                .divide(new BigDecimal(totalCustomers), 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"))
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 构建近12个月客户增长趋势
     */
    private CustomerStatisticsVO.CustomerTrendVO buildTrend() {
        YearMonth now = YearMonth.now();
        YearMonth startMonth = now.minusMonths(11);

        // 生成近12个月月份列表
        List<String> months = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            months.add(startMonth.plusMonths(i).toString());
        }

        // 查询日期范围：起始月1日 ~ 当前月下月1日
        String startDate = startMonth.atDay(1).toString();
        String endDate = now.plusMonths(1).atDay(1).toString();

        // 查询新增客户趋势
        List<Map<String, Object>> newTrendData = customerMapper.selectMonthlyNewTrend(startDate, endDate);
        Map<String, Long> newTrendMap = toMonthCountMap(newTrendData);

        // 查询活跃客户趋势
        List<Map<String, Object>> activeTrendData = customerMapper.selectMonthlyActiveTrend(startDate, endDate);
        Map<String, Long> activeTrendMap = toMonthCountMap(activeTrendData);

        // 按月份列表顺序填充数据，缺失月份填0
        List<Long> newCustomers = new ArrayList<>();
        List<Long> activeCustomers = new ArrayList<>();
        for (String month : months) {
            newCustomers.add(newTrendMap.getOrDefault(month, 0L));
            activeCustomers.add(activeTrendMap.getOrDefault(month, 0L));
        }

        CustomerStatisticsVO.CustomerTrendVO trend = new CustomerStatisticsVO.CustomerTrendVO();
        trend.setMonths(months);
        trend.setNewCustomers(newCustomers);
        trend.setActiveCustomers(activeCustomers);
        return trend;
    }

    /**
     * 将查询结果 List<Map> 转为 month->count 的映射
     */
    private Map<String, Long> toMonthCountMap(List<Map<String, Object>> data) {
        Map<String, Long> map = new HashMap<>();
        if (data == null) {
            return map;
        }
        for (Map<String, Object> row : data) {
            String month = String.valueOf(row.get("month"));
            Object countObj = row.get("count");
            Long count = countObj != null ? ((Number) countObj).longValue() : 0L;
            map.put(month, count);
        }
        return map;
    }
}
