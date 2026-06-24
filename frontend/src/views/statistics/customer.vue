<template>
  <div class="page-container">
    <el-card title="客户分析" class="page-card" v-loading="loading">
      <div class="stats-grid">
        <el-card class="stat-card">
          <div class="stat-icon customer-icon">
            <User />
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ formatNumber(overview.totalCustomers) }}</div>
            <div class="stat-label">总客户数</div>
          </div>
        </el-card>
        <el-card class="stat-card">
          <div class="stat-icon active-icon">
            <TrendCharts />
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ formatNumber(overview.activeCustomers) }}</div>
            <div class="stat-label">活跃客户</div>
          </div>
        </el-card>
        <el-card class="stat-card">
          <div class="stat-icon new-icon">
            <Plus />
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ formatNumber(overview.newThisMonth) }}</div>
            <div class="stat-label">本月新增</div>
          </div>
        </el-card>
        <el-card class="stat-card">
          <div class="stat-icon conversion-icon">
            <Aim />
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ overview.conversionRate.toFixed(2) }}%</div>
            <div class="stat-label">转化率</div>
          </div>
        </el-card>
      </div>

      <el-row :gutter="20" style="margin-top: 20px;">
        <el-col :span="12">
          <el-card title="客户行业分布">
            <div ref="industryChartRef" style="height: 300px;" />
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card title="客户等级分布">
            <div ref="levelChartRef" style="height: 300px;" />
          </el-card>
        </el-col>
      </el-row>

      <el-card title="客户增长趋势" style="margin-top: 20px;">
        <div ref="trendChartRef" style="height: 350px;" />
      </el-card>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onBeforeUnmount } from 'vue'
import { User, TrendCharts, Plus, Aim } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { getCustomerOverview } from '@/api/statistics'
import type { CustomerOverview } from '@/types/statistics'

const industryChartRef = ref<HTMLElement>()
const levelChartRef = ref<HTMLElement>()
const trendChartRef = ref<HTMLElement>()

let industryChart: echarts.ECharts | null = null
let levelChart: echarts.ECharts | null = null
let trendChart: echarts.ECharts | null = null

const loading = ref(false)

const overview = reactive<CustomerOverview>({
  totalCustomers: 0,
  activeCustomers: 0,
  newThisMonth: 0,
  conversionRate: 0,
  industryDistribution: [],
  levelDistribution: [],
  trend: {
    months: [],
    newCustomers: [],
    activeCustomers: []
  }
})

const formatNumber = (value: number) => {
  return value.toLocaleString()
}

const initIndustryChart = () => {
  if (!industryChartRef.value) return
  industryChart = echarts.init(industryChartRef.value)
  industryChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { orient: 'vertical', left: 'left' },
    series: [{
      name: '行业分布',
      type: 'pie',
      radius: '50%',
      data: overview.industryDistribution.map(item => ({ value: item.value, name: item.name })),
      emphasis: {
        itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0, 0, 0, 0.5)' }
      }
    }]
  })
}

const initLevelChart = () => {
  if (!levelChartRef.value) return
  levelChart = echarts.init(levelChartRef.value)
  levelChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { orient: 'vertical', left: 'left' },
    series: [{
      name: '客户等级',
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
      label: { show: false, position: 'center' },
      emphasis: {
        label: { show: true, fontSize: 18, fontWeight: 'bold' }
      },
      labelLine: { show: false },
      data: overview.levelDistribution.map(item => ({ value: item.value, name: item.name }))
    }]
  })
}

const initTrendChart = () => {
  if (!trendChartRef.value) return
  trendChart = echarts.init(trendChartRef.value)
  trendChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['新增客户', '活跃客户'] },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: overview.trend.months
    },
    yAxis: { type: 'value' },
    series: [
      { name: '新增客户', type: 'line', data: overview.trend.newCustomers, smooth: true },
      { name: '活跃客户', type: 'line', data: overview.trend.activeCustomers, smooth: true }
    ]
  })
}

const loadOverview = async () => {
  loading.value = true
  try {
    const res = await getCustomerOverview()
    if (res.code === 200) {
      Object.assign(overview, res.data)
      initIndustryChart()
      initLevelChart()
      initTrendChart()
    } else {
      ElMessage.error(res.message || '获取客户统计数据失败')
    }
  } catch (error) {
    ElMessage.error('获取客户统计数据失败')
  } finally {
    loading.value = false
  }
}

const handleResize = () => {
  industryChart?.resize()
  levelChart?.resize()
  trendChart?.resize()
}

onMounted(() => {
  loadOverview()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  industryChart?.dispose()
  levelChart?.dispose()
  trendChart?.dispose()
})
</script>

<style scoped>
.page-container {
  padding: 20px;
}

.page-card {
  margin-bottom: 20px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.customer-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.active-icon {
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
  color: #fff;
}

.new-icon {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: #fff;
}

.conversion-icon {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  color: #fff;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
}

.stat-label {
  font-size: 14px;
  color: #999;
  margin-top: 4px;
}
</style>
