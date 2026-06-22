/**
 * @author hellowolrd  2026-06-22 15:30:00
 * @description: 月度销售额统计VO
 */
package com.ccsu.crm.customer.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "月度销售额统计")
public class MonthlySalesVO {

    @Schema(description = "月份，格式 YYYY-MM", example = "2026-01")
    private String month;

    @Schema(description = "该月总销售额", example = "150000.00")
    private BigDecimal totalAmount;

    @Schema(description = "环比增长率(%)，首月为null", example = "12.50")
    private BigDecimal growthRate;
}
