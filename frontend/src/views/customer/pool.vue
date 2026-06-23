<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span>公海池</span>
          <el-tag type="warning">共 {{ pagination.total }} 个客户</el-tag>
        </div>
      </template>

      <div class="search-form">
        <el-form :model="searchForm" inline>
          <el-form-item label="客户名称">
            <el-input v-model="searchForm.customerName" placeholder="请输入客户名称" style="width: 180px" />
          </el-form-item>
          <el-form-item label="所属行业">
            <el-select v-model="searchForm.industry" placeholder="请选择行业" style="width: 150px">
              <el-option label="全部" value="" />
              <el-option label="互联网" value="互联网" />
              <el-option label="通信" value="通信" />
              <el-option label="消费电子" value="消费电子" />
              <el-option label="金融" value="金融" />
              <el-option label="教育" value="教育" />
              <el-option label="医疗" value="医疗" />
              <el-option label="制造业" value="制造业" />
              <el-option label="其他" value="其他" />
            </el-select>
          </el-form-item>
          <el-form-item label="客户等级">
            <el-select v-model="searchForm.level" placeholder="请选择等级" style="width: 120px">
              <el-option label="全部" :value="0" />
              <el-option label="L1" :value="1" />
              <el-option label="L2" :value="2" />
              <el-option label="L3" :value="3" />
              <el-option label="L4" :value="4" />
              <el-option label="L5" :value="5" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table :data="tableData" border style="width: 100%" :loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="customerName" label="客户名称" />
        <el-table-column prop="industry" label="所属行业" />
        <el-table-column prop="level" label="客户等级" width="100">
          <template #default="scope">
            <el-tag :type="levelType(scope.row.level)">{{ levelText(scope.row.level) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="source" label="来源" />
        <el-table-column prop="region" label="地区" />
        <el-table-column prop="score" label="评分" width="80" />
        <el-table-column prop="daysInPool" label="入池天数" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.daysInPool > 30 ? 'warning' : 'info'">{{ scope.row.daysInPool }}天</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="intoPoolTime" label="入池时间" />
        <el-table-column label="操作" width="120">
          <template #default="scope">
            <el-button size="small" type="primary" @click="handleClaim(scope.row)">领取</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import type { Customer } from '@/api/customer'
import { getPoolCustomers, claimCustomer } from '@/api/customer'

const userStore = useUserStore()

const loading = ref(false)

const tableData = ref<(Customer & { daysInPool: number })[]>([])

const searchForm = reactive({
  customerName: '',
  industry: '',
  level: 0
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const levelType = (level?: number) => {
  const types: Record<number, string> = { 1: 'info', 2: 'info', 3: 'warning', 4: 'danger', 5: 'danger' }
  return types[level || 0] || 'info'
}

const levelText = (level?: number) => {
  const texts: Record<number, string> = { 1: 'L1', 2: 'L2', 3: 'L3', 4: 'L4', 5: 'L5' }
  return texts[level || 0] || '未知'
}

const loadData = async () => {
  loading.value = true
  try {
    const params: any = {
      current: pagination.current,
      size: pagination.size,
      status: 2
    }
    if (searchForm.customerName) params.customerName = searchForm.customerName
    if (searchForm.industry) params.industry = searchForm.industry
    if (searchForm.level > 0) params.level = searchForm.level

    const res = await getPoolCustomers(params)
    if (res.code === 200) {
      const records = res.data.records || []
      tableData.value = records.map((item: Customer) => ({
        ...item,
        daysInPool: calculateDaysInPool(item.intoPoolTime)
      }))
      pagination.total = res.data.total || 0
    }
  } catch (error) {
    console.error('加载公海池客户失败', error)
  } finally {
    loading.value = false
  }
}

const calculateDaysInPool = (intoPoolTime?: string) => {
  if (!intoPoolTime) return 0
  const poolDate = new Date(intoPoolTime)
  const now = new Date()
  const diffTime = Math.abs(now.getTime() - poolDate.getTime())
  return Math.floor(diffTime / (1000 * 60 * 60 * 24))
}

const handleSearch = () => {
  pagination.current = 1
  loadData()
}

const handleReset = () => {
  searchForm.customerName = ''
  searchForm.industry = ''
  searchForm.level = 0
  pagination.current = 1
  loadData()
}

const handleSizeChange = () => {
  pagination.current = 1
  loadData()
}

const handleCurrentChange = () => {
  loadData()
}

const handleClaim = async (row: Customer & { daysInPool: number }) => {
  const userId = userStore.userInfo?.id
  if (!userId) {
    ElMessage.warning('请先登录')
    return
  }

  try {
    await ElMessageBox.confirm(`确定要领取客户「${row.customerName}」吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    const res = await claimCustomer(row.id!, userId)
    if (res.code === 200) {
      ElMessage.success('领取成功')
      loadData()
    }
  } catch (e) {
    // 用户取消
  }
}

loadData()
</script>

<style scoped>
.page-container {
  padding: 20px;
}

.page-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
  padding: 10px;
  background-color: #fafafa;
  border-radius: 4px;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>