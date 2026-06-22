/**
 * @author hellowolrd  2026-06-22 15:30:00
 * @description: 数据统计控制器
 */
package com.ccsu.crm.customer.controller;

import com.ccsu.crm.common.result.Result;
import com.ccsu.crm.customer.service.SalesOrderService;
import com.ccsu.crm.customer.vo.MonthlySalesVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/statistics")
@Tag(name = "数据统计", description = "销售报表与数据分析接口")
@RequiredArgsConstructor
public class SalesOrderController {

    private final SalesOrderService salesOrderService;

    @GetMapping("/sales/monthly")
    @Operation(summary = "月度销售额统计", description = "按月汇总指定日期范围内的销售额和环比增长率")
    public Result<List<MonthlySalesVO>> getMonthlySales(
            @Parameter(description = "起始日期 YYYY-MM-DD") @RequestParam String startDate,
            @Parameter(description = "结束日期 YYYY-MM-DD") @RequestParam String endDate) {
        return Result.success(salesOrderService.getMonthlySales(startDate, endDate));
    }
}
