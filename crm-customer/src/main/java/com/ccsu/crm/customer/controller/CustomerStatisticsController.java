/**
 * @author hellowolrd  2026-06-24 10:30:00
 * @description: 客户统计控制器
 */
package com.ccsu.crm.customer.controller;

import com.ccsu.crm.common.result.Result;
import com.ccsu.crm.customer.service.CustomerStatisticsService;
import com.ccsu.crm.customer.vo.CustomerStatisticsVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/statistics/customer")
@Tag(name = "客户统计", description = "客户分析数据统计接口")
@RequiredArgsConstructor
public class CustomerStatisticsController {

    private final CustomerStatisticsService customerStatisticsService;

    @GetMapping("/overview")
    @Operation(summary = "客户分析概览", description = "返回客户卡片指标、行业分布、等级分布及近12个月增长趋势")
    public Result<CustomerStatisticsVO> getCustomerOverview() {
        return Result.success(customerStatisticsService.getCustomerOverview());
    }
}
