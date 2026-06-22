import request from '@/api/request'
import type { MonthlySalesItem, SalesQuery } from '@/types/statistics'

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
