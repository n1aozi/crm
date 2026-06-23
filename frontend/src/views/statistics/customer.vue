<template>
  <div class="page-container">
    <el-card title="客户分析" class="page-card">
      <div class="stats-grid">
        <el-card class="stat-card">
          <div class="stat-icon customer-icon">
            <User />
          </div>
          <div class="stat-info">
            <div class="stat-value">1,234</div>
            <div class="stat-label">总客户数</div>
          </div>
        </el-card>
        <el-card class="stat-card">
          <div class="stat-icon active-icon">
            <TrendingUp />
          </div>
          <div class="stat-info">
            <div class="stat-value">892</div>
            <div class="stat-label">活跃客户</div>
          </div>
        </el-card>
        <el-card class="stat-card">
          <div class="stat-icon new-icon">
            <Plus />
          </div>
          <div class="stat-info">
            <div class="stat-value">156</div>
            <div class="stat-label">本月新增</div>
          </div>
        </el-card>
        <el-card class="stat-card">
          <div class="stat-icon conversion-icon">
            <Target />
          </div>
          <div class="stat-info">
            <div class="stat-value">23.5%</div>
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
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { User, TrendingUp, Plus, Target } from '@element-plus/icons-vue'
import * as echarts from 'echarts'

const industryChartRef = ref<HTMLElement>()
const levelChartRef = ref<HTMLElement>()
const trendChartRef = ref<HTMLElement>()

let industryChart: echarts.ECharts | null = null
let levelChart: echarts.ECharts | null = null
let trendChart: echarts.ECharts | null = null

const initCharts = () => {
  if (industryChartRef.value) {
    industryChart = echarts.init(industryChartRef.value)
    industryChart.setOption({
      tooltip: { trigger: 'item' },
      legend: { orient: 'vertical', left: 'left' },
      series: [{
        name: '行业分布',
        type: 'pie',
        radius: '50%',
        data: [
          { value: 335, name: '互联网' },
          { value: 278, name: '金融' },
          { value: 251, name: '制造业' },
          { value: 145, name: '零售' },
          { value: 225, name: '其他' }
        ],
        emphasis: {
          itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0, 0, 0, 0.5)' }
        }
      }]
    })
  }

  if (levelChartRef.value) {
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
        data: [
          { value: 234, name: 'A类客户', itemStyle: { color: '#ef4444' } },
          { value: 567, name: 'B类客户', itemStyle: { color: '#f59e0b' } },
          { value: 433, name: 'C类客户', itemStyle: { color: '#3b82f6' } }
        ]
      }]
    })
  }

  if (trendChartRef.value) {
    trendChart = echarts.init(trendChartRef.value)
    trendChart.setOption({
      tooltip: { trigger: 'axis' },
      legend: { data: ['新增客户', '活跃客户'] },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月']
      },
      yAxis: { type: 'value' },
      series: [
        { name: '新增客户', type: 'line', data: [80, 92, 78, 110, 135, 156, 142, 168, 189, 175, 198, 156], smooth: true },
        { name: '活跃客户', type: 'line', data: [450, 480, 520, 560, 620, 680, 720, 760, 800, 830, 870, 892], smooth: true }
      ]
    })
  }
}

const handleResize = () => {
  industryChart?.resize()
  levelChart?.resize()
  trendChart?.resize()
}

onMounted(() => {
  initCharts()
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