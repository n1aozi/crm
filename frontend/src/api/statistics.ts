import request from '@/api/request'
import type { MonthlySalesItem, SalesQuery } from '@/types/statistics'

interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
}

/**
 * 根据起止日期生成包含的所有月份
 * 例如 2026-01-15 至 2026-06-10 => [2026-01, 2026-02, ..., 2026-06]
 */
function getMonthsInRange(startDate: string, endDate: string): string[] {
  const months: string[] = []
  const [startYear, startM] = startDate.split('-').map(Number)
  const [endYear, endM] = endDate.split('-').map(Number)

  let year = startYear
  let month = startM

  while (year < endYear || (year === endYear && month <= endM)) {
    months.push(`${year}-${String(month).padStart(2, '0')}`)
    month++
    if (month > 12) {
      month = 1
      year++
    }
  }

  return months
}

/**
 * 生成指定日期区间的 Mock 月度销售额数据
 * @param startDate 起始日期 "YYYY-MM-DD"
 * @param endDate 结束日期 "YYYY-MM-DD"
 */
function generateMockMonthlySales(startDate: string, endDate: string): MonthlySalesItem[] {
  const months = getMonthsInRange(startDate, endDate)
  const result: MonthlySalesItem[] = []
  let prevAmount: number | null = null

  // 基础销售额，后续月份围绕此基准波动
  const baseAmount = 100000

  months.forEach(month => {
    // 生成一个带波动的销售额（基础值 ± 30%）
    const fluctuation = (Math.random() - 0.5) * 0.6
    const totalAmount = Math.round(baseAmount * (1 + fluctuation))

    // 计算环比增长率
    let growthRate: number | null = null
    if (prevAmount !== null && prevAmount !== 0) {
      growthRate = Number((((totalAmount - prevAmount) / prevAmount) * 100).toFixed(2))
    }

    result.push({
      month,
      totalAmount,
      growthRate
    })

    prevAmount = totalAmount
  })

  return result
}

/**
 * 获取月度销售额数据
 * 后端接口未就绪时回退到 Mock 数据
 * @param query 查询参数（起止日期）
 */
export const getMonthlySales = async (query: SalesQuery): Promise<ApiResponse<MonthlySalesItem[]>> => {
  try {
    const res = await request.get('/statistics/sales/monthly', {
      params: {
        startDate: query.startDate,
        endDate: query.endDate
      }
    }) as unknown as ApiResponse<MonthlySalesItem[]>
    return res
  } catch (error) {
    // 后端接口未实现，回退 Mock 数据
    console.warn('[statistics] 后端接口 /statistics/sales/monthly 不可用，使用 Mock 数据', error)
    return {
      code: 200,
      message: 'Mock data (后端接口未实现)',
      data: generateMockMonthlySales(query.startDate, query.endDate)
    }
  }
}
