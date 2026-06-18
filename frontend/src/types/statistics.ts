/**
 * 销售报表相关类型定义
 */

// 单月销售额项
export interface MonthlySalesItem {
  // 月份，格式 "YYYY-MM"
  month: string
  // 该月总销售额
  totalAmount: number
  // 环比增长率（%），首月为 null
  growthRate: number | null
}

// 销售额查询参数
export interface SalesQuery {
  // 起始日期 "YYYY-MM-DD"
  startDate: string
  // 结束日期 "YYYY-MM-DD"
  endDate: string
}

// 销售额统计汇总
export interface SalesSummary {
  // 区间总销售额
  totalAmount: number
  // 月均销售额
  avgAmount: number
  // 最高月销售额
  maxAmount: number
  // 最高月
  maxMonth: string
  // 最低月销售额
  minAmount: number
  // 最低月
  minMonth: string
}
