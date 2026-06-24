import request from '@/api/request'
import type { MonthlySalesItem, SalesQuery, CustomerOverview } from '@/types/statistics'

interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
}

/**
 * 获取月度销售额数据
 * @param query 查询参数（起止日期）
 */
export const getMonthlySales = async (query: SalesQuery): Promise<ApiResponse<MonthlySalesItem[]>> => {
  const res = await request.get('/statistics/sales/monthly', {
    params: {
      startDate: query.startDate,
      endDate: query.endDate
    }
  }) as unknown as ApiResponse<MonthlySalesItem[]>
  return res
}

/**
 * 获取客户分析概览数据（卡片指标 + 行业分布 + 等级分布 + 近12个月趋势）
 */
export const getCustomerOverview = async (): Promise<ApiResponse<CustomerOverview>> => {
  const res = await request.get('/statistics/customer/overview') as unknown as ApiResponse<CustomerOverview>
  return res
}
