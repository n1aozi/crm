/**
 * @author hellowolrd  2026-06-24 10:30:00
 * @description: 客户统计聚合VO，用于客户分析页面数据展示
 */
package com.ccsu.crm.customer.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "客户统计聚合数据")
public class CustomerStatisticsVO {

    @Schema(description = "总客户数", example = "1234")
    private Long totalCustomers;

    @Schema(description = "活跃客户数（近30天有跟进记录）", example = "892")
    private Long activeCustomers;

    @Schema(description = "本月新增客户数", example = "156")
    private Long newThisMonth;

    @Schema(description = "转化率(%) = 有效客户数 / 总客户数 × 100", example = "23.50")
    private BigDecimal conversionRate;

    @Schema(description = "客户行业分布")
    private List<DistributionItem> industryDistribution;

    @Schema(description = "客户等级分布")
    private List<DistributionItem> levelDistribution;

    @Schema(description = "客户增长趋势（近12个月）")
    private CustomerTrendVO trend;

    @Data
    @Schema(description = "分布统计项")
    public static class DistributionItem {

        @Schema(description = "名称（行业名或等级名）", example = "互联网")
        private String name;

        @Schema(description = "数量", example = "335")
        private Long value;
    }

    @Data
    @Schema(description = "客户增长趋势")
    public static class CustomerTrendVO {

        @Schema(description = "月份列表，格式 YYYY-MM", example = "[\"2025-07\", \"2025-08\"]")
        private List<String> months;

        @Schema(description = "每月新增客户数", example = "[80, 92]")
        private List<Long> newCustomers;

        @Schema(description = "每月活跃客户数（当月有跟进记录的去重客户数）", example = "[450, 480]")
        private List<Long> activeCustomers;
    }
}
