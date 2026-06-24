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

// 分布统计项（行业分布、等级分布通用）
export interface DistributionItem {
  // 名称（行业名或等级名）
  name: string
  // 数量
  value: number
}

// 客户增长趋势
export interface CustomerTrend {
  // 月份列表，格式 YYYY-MM
  months: string[]
  // 每月新增客户数
  newCustomers: number[]
  // 每月活跃客户数（当月有跟进记录的去重客户数）
  activeCustomers: number[]
}

// 客户分析概览（聚合数据）
export interface CustomerOverview {
  // 总客户数
  totalCustomers: number
  // 活跃客户数（近30天有跟进记录）
  activeCustomers: number
  // 本月新增客户数
  newThisMonth: number
  // 转化率（%），有效客户数 / 总客户数 × 100
  conversionRate: number
  // 客户行业分布
  industryDistribution: DistributionItem[]
  // 客户等级分布
  levelDistribution: DistributionItem[]
  // 近12个月增长趋势
  trend: CustomerTrend
}
