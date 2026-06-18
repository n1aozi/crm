<template>
  <div class="sales-report-container">
    <el-card class="report-card">
      <template #header>
        <div class="card-header">
          <span>销售报表</span>
        </div>
      </template>

      <!-- 筛选区域 -->
      <div class="filter-area">
        <el-form :inline="true" class="filter-form">
          <el-form-item label="起始日期">
            <el-date-picker
              v-model="queryForm.startDate"
              type="date"
              placeholder="选择起始日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              :disabled-date="disabledStartDate"
            />
          </el-form-item>
          <el-form-item label="结束日期">
            <el-date-picker
              v-model="queryForm.endDate"
              type="date"
              placeholder="选择结束日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              :disabled-date="disabledEndDate"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleQuery">查询</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 统计卡片 -->
      <div class="summary-cards" v-loading="loading">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-card shadow="hover" class="summary-card">
              <div class="summary-label">区间总销售额</div>
              <div class="summary-value">¥ {{ formatAmount(summary.totalAmount) }}</div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover" class="summary-card">
              <div class="summary-label">月均销售额</div>
              <div class="summary-value">¥ {{ formatAmount(summary.avgAmount) }}</div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover" class="summary-card">
              <div class="summary-label">最高月销售额</div>
              <div class="summary-value">¥ {{ formatAmount(summary.maxAmount) }}</div>
              <div class="summary-sub">{{ summary.maxMonth }}</div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover" class="summary-card">
              <div class="summary-label">最低月销售额</div>
              <div class="summary-value">¥ {{ formatAmount(summary.minAmount) }}</div>
              <div class="summary-sub">{{ summary.minMonth }}</div>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <!-- 图表区域 -->
      <div class="chart-area" v-loading="loading">
        <div ref="chartRef" class="chart"></div>
        <el-empty v-if="!loading && monthlyData.length === 0" description="暂无数据" />
      </div>

      <!-- 明细表格 -->
      <div class="table-area">
        <el-table :data="monthlyData" border style="width: 100%" v-loading="loading">
          <el-table-column prop="month" label="月份" width="150" />
          <el-table-column label="销售额">
            <template #default="scope">
              ¥ {{ formatAmount(scope.row.totalAmount) }}
            </template>
          </el-table-column>
          <el-table-column label="环比增长率" width="180">
            <template #default="scope">
              <span v-if="scope.row.growthRate === null">-</span>
              <span v-else :class="scope.row.growthRate >= 0 ? 'growth-up' : 'growth-down'">
                {{ scope.row.growthRate >= 0 ? '+' : '' }}{{ scope.row.growthRate }}%
                <el-icon v-if="scope.row.growthRate >= 0"><Top /></el-icon>
                <el-icon v-else><Bottom /></el-icon>
              </span>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onBeforeUnmount, nextTick, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Top, Bottom } from '@element-plus/icons-vue'
import * as echarts from 'echarts/core'
import { BarChart, LineChart } from 'echarts/charts'
import {
  GridComponent,
  TooltipComponent,
  LegendComponent,
  DataZoomComponent,
  TitleComponent
} from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import type { MonthlySalesItem, SalesSummary } from '@/types/statistics'
import { getMonthlySales } from '@/api/statistics'

// 注册 ECharts 必要模块
echarts.use([
  BarChart,
  LineChart,
  GridComponent,
  TooltipComponent,
  LegendComponent,
  DataZoomComponent,
  TitleComponent,
  CanvasRenderer
])

// 查询表单
const queryForm = reactive({
  startDate: '',
  endDate: ''
})

// 加载状态
const loading = ref(false)

// 月度数据
const monthlyData = ref<MonthlySalesItem[]>([])

// 统计汇总
const summary = reactive<SalesSummary>({
  totalAmount: 0,
  avgAmount: 0,
  maxAmount: 0,
  maxMonth: '',
  minAmount: 0,
  minMonth: ''
})

// 图表相关
const chartRef = ref<HTMLDivElement>()
let chartInstance: echarts.ECharts | null = null

/**
 * 禁用起始日期：不能晚于结束日期
 */
const disabledStartDate = (date: Date) => {
  if (!queryForm.endDate) return false
  const end = new Date(queryForm.endDate)
  return date > end
}

/**
 * 禁用结束日期：不能早于起始日期
 */
const disabledEndDate = (date: Date) => {
  if (!queryForm.startDate) return false
  const start = new Date(queryForm.startDate)
  return date < start
}

/**
 * 格式化金额（千分位）
 */
const formatAmount = (amount: number) => {
  return amount.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

/**
 * 计算统计汇总
 */
const calcSummary = (data: MonthlySalesItem[]) => {
  if (data.length === 0) {
    summary.totalAmount = 0
    summary.avgAmount = 0
    summary.maxAmount = 0
    summary.maxMonth = ''
    summary.minAmount = 0
    summary.minMonth = ''
    return
  }

  const total = data.reduce((sum, item) => sum + item.totalAmount, 0)
  const avg = total / data.length
  const maxItem = data.reduce((max, item) => (item.totalAmount > max.totalAmount ? item : max), data[0])
  const minItem = data.reduce((min, item) => (item.totalAmount < min.totalAmount ? item : min), data[0])

  summary.totalAmount = total
  summary.avgAmount = Math.round(avg)
  summary.maxAmount = maxItem.totalAmount
  summary.maxMonth = maxItem.month
  summary.minAmount = minItem.totalAmount
  summary.minMonth = minItem.month
}

/**
 * 渲染 ECharts 图表
 */
const renderChart = () => {
  if (!chartRef.value) return

  if (!chartInstance) {
    chartInstance = echarts.init(chartRef.value)
  }

  const months = monthlyData.value.map(item => item.month)
  const amounts = monthlyData.value.map(item => item.totalAmount)
  const growthRates = monthlyData.value.map(item => item.growthRate)

  const option: echarts.EChartsCoreOption = {
    title: {
      text: '月度销售额变化趋势',
      left: 'center'
    },
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross'
      },
      formatter: (params: any) => {
        let result = params[0].axisValue + '<br/>'
        params.forEach((p: any) => {
          const value = p.seriesName === '销售额' ? `¥ ${formatAmount(p.value)}` : `${p.value}%`
          result += `${p.marker} ${p.seriesName}: ${value}<br/>`
        })
        return result
      }
    },
    legend: {
      data: ['销售额', '环比增长率'],
      top: 30
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '15%',
      top: 80,
      containLabel: true
    },
    dataZoom: [
      {
        type: 'inside',
        start: 0,
        end: 100
      },
      {
        start: 0,
        end: 100
      }
    ],
    xAxis: {
      type: 'category',
      data: months,
      axisLabel: {
        rotate: 30
      }
    },
    yAxis: [
      {
        type: 'value',
        name: '销售额(元)',
        axisLabel: {
          formatter: (value: number) => {
            if (value >= 10000) {
              return (value / 10000).toFixed(1) + '万'
            }
            return value.toString()
          }
        }
      },
      {
        type: 'value',
        name: '增长率(%)',
        axisLabel: {
          formatter: '{value}%'
        }
      }
    ],
    series: [
      {
        name: '销售额',
        type: 'bar',
        data: amounts,
        itemStyle: {
          color: '#409EFF'
        },
        barWidth: '40%'
      },
      {
        name: '环比增长率',
        type: 'line',
        yAxisIndex: 1,
        data: growthRates,
        smooth: true,
        itemStyle: {
          color: '#67C23A'
        },
        lineStyle: {
          width: 3
        },
        connectNulls: false
      }
    ]
  }

  chartInstance.setOption(option, true)
}

/**
 * 查询数据
 */
const fetchData = async () => {
  if (!queryForm.startDate || !queryForm.endDate) {
    ElMessage.warning('请选择起止日期')
    return
  }

  if (queryForm.startDate > queryForm.endDate) {
    ElMessage.error('起始日期不能晚于结束日期')
    return
  }

  loading.value = true
  try {
    const res = await getMonthlySales({
      startDate: queryForm.startDate,
      endDate: queryForm.endDate
    })
    if (res.code === 200) {
      monthlyData.value = res.data
      calcSummary(res.data)
      await nextTick()
      renderChart()
    } else {
      ElMessage.error(res.message || '获取数据失败')
    }
  } catch (error) {
    ElMessage.error('获取数据失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

/**
 * 查询按钮
 */
const handleQuery = () => {
  fetchData()
}

/**
 * 重置按钮
 */
const handleReset = () => {
  initDefaultRange()
  fetchData()
}

/**
 * 初始化默认日期范围（近 6 个月，按日）
 */
const initDefaultRange = () => {
  const now = new Date()
  const end = new Date(now.getFullYear(), now.getMonth(), now.getDate())
  const start = new Date(now.getFullYear(), now.getMonth() - 5, now.getDate())

  const formatDate = (date: Date) => {
    const y = date.getFullYear()
    const m = String(date.getMonth() + 1).padStart(2, '0')
    const d = String(date.getDate()).padStart(2, '0')
    return `${y}-${m}-${d}`
  }

  queryForm.startDate = formatDate(start)
  queryForm.endDate = formatDate(end)
}

/**
 * 窗口 resize 处理
 */
const handleResize = () => {
  chartInstance?.resize()
}

// 监听数据变化重新渲染图表
watch(monthlyData, () => {
  nextTick(() => renderChart())
})

onMounted(() => {
  initDefaultRange()
  fetchData()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  chartInstance?.dispose()
  chartInstance = null
})
</script>

<style scoped>
.sales-report-container {
  padding: 20px;
}

.report-card {
  width: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 16px;
  font-weight: bold;
}

.filter-area {
  margin-bottom: 20px;
}

.filter-form {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.summary-cards {
  margin-bottom: 20px;
}

.summary-card {
  text-align: center;
  height: 100px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.summary-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.summary-value {
  font-size: 20px;
  font-weight: bold;
  color: #303133;
}

.summary-sub {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.chart-area {
  margin-bottom: 20px;
  min-height: 400px;
  position: relative;
}

.chart {
  width: 100%;
  height: 400px;
}

.table-area {
  margin-top: 20px;
}

.growth-up {
  color: #67C23A;
  display: inline-flex;
  align-items: center;
  gap: 2px;
}

.growth-down {
  color: #F56C6C;
  display: inline-flex;
  align-items: center;
  gap: 2px;
}
</style>
