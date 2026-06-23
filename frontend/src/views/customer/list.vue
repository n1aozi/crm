<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span>客户列表</span>
          <el-button type="primary" @click="handleAdd">新增客户</el-button>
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
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="请选择状态" style="width: 120px">
              <el-option label="全部" :value="-1" />
              <el-option label="有效" :value="1" />
              <el-option label="无效" :value="0" />
              <el-option label="公海" :value="2" />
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
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="statusType(scope.row.status)">{{ statusText(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="ownerName" label="归属人" />
        <el-table-column prop="score" label="评分" width="80" />
        <el-table-column prop="createTime" label="创建时间" />
        <el-table-column label="操作" width="300">
          <template #default="scope">
            <el-button size="small" @click="handleView(scope.row)">查看</el-button>
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" @click="handleFollow(scope.row)">跟进</el-button>
            <el-button size="small" @click="handleAssign(scope.row)">分配</el-button>
            <el-button size="small" @click="handleTransfer(scope.row)">转让</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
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

    <CustomerForm
      :visible="formVisible"
      :edit-data="editData"
      @close="formVisible = false"
      @success="handleFormSuccess"
    />

    <el-dialog title="分配负责人" v-model="assignVisible" width="400px">
      <el-form :model="assignForm" label-width="100px">
        <el-form-item label="负责人ID">
          <el-input v-model.number="assignForm.ownerId" placeholder="请输入负责人ID" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="assignVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAssignSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog title="转让客户" v-model="transferVisible" width="400px">
      <el-form :model="transferForm" label-width="100px">
        <el-form-item label="新负责人ID">
          <el-input v-model.number="transferForm.newOwnerId" placeholder="请输入新负责人ID" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="transferVisible = false">取消</el-button>
        <el-button type="primary" @click="handleTransferSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import CustomerForm from '@/components/CustomerForm.vue'
import type { Customer } from '@/api/customer'
import { getCustomerPage, deleteCustomer, assignOwner, transferCustomer } from '@/api/customer'

const router = useRouter()

const loading = ref(false)
const formVisible = ref(false)
const editData = ref<Customer | null>(null)
const assignVisible = ref(false)
const transferVisible = ref(false)

const tableData = ref<Customer[]>([])

const searchForm = reactive({
  customerName: '',
  industry: '',
  level: 0,
  status: -1
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const assignForm = reactive({
  ownerId: 0,
  customerId: 0
})

const transferForm = reactive({
  newOwnerId: 0,
  customerId: 0
})

const levelType = (level: number) => {
  const types: Record<number, string> = { 1: 'info', 2: 'info', 3: 'warning', 4: 'danger', 5: 'danger' }
  return types[level] || 'info'
}

const levelText = (level: number) => {
  const texts: Record<number, string> = { 1: 'L1', 2: 'L2', 3: 'L3', 4: 'L4', 5: 'L5' }
  return texts[level] || '未知'
}

const statusType = (status: number) => {
  const types: Record<number, string> = { 0: 'danger', 1: 'success', 2: 'warning' }
  return types[status] || 'info'
}

const statusText = (status: number) => {
  const texts: Record<number, string> = { 0: '无效', 1: '有效', 2: '公海' }
  return texts[status] || '未知'
}

const loadData = async () => {
  loading.value = true
  try {
    const params: any = {
      current: pagination.current,
      size: pagination.size
    }
    if (searchForm.customerName) params.customerName = searchForm.customerName
    if (searchForm.industry) params.industry = searchForm.industry
    if (searchForm.level > 0) params.level = searchForm.level
    if (searchForm.status >= 0) params.status = searchForm.status

    const res = await getCustomerPage(params)
    if (res.code === 200) {
      tableData.value = res.data.records || []
      pagination.total = res.data.total || 0
    }
  } catch (error) {
    console.error('加载客户列表失败', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.current = 1
  loadData()
}

const handleReset = () => {
  searchForm.customerName = ''
  searchForm.industry = ''
  searchForm.level = 0
  searchForm.status = -1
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

const handleAdd = () => {
  editData.value = null
  formVisible.value = true
}

const handleEdit = (row: Customer) => {
  editData.value = row
  formVisible.value = true
}

const handleView = (row: Customer) => {
  router.push(`/customers/detail/${row.id}`)
}

const handleFollow = (row: Customer) => {
  router.push(`/follows?customerId=${row.id}`)
}

const handleAssign = (row: Customer) => {
  assignForm.customerId = row.id || 0
  assignForm.ownerId = row.ownerId || 0
  assignVisible.value = true
}

const handleTransfer = (row: Customer) => {
  transferForm.customerId = row.id || 0
  transferForm.newOwnerId = 0
  transferVisible.value = true
}

const handleDelete = async (row: Customer) => {
  try {
    await ElMessageBox.confirm('确定要删除该客户吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await deleteCustomer(row.id!)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadData()
    }
  } catch (e) {
    // 用户取消
  }
}

const handleAssignSubmit = async () => {
  try {
    const res = await assignOwner(assignForm.customerId, assignForm.ownerId)
    if (res.code === 200) {
      ElMessage.success('分配成功')
      assignVisible.value = false
      loadData()
    }
  } catch (error) {
    console.error('分配失败', error)
  }
}

const handleTransferSubmit = async () => {
  try {
    const res = await transferCustomer(transferForm.customerId, transferForm.newOwnerId)
    if (res.code === 200) {
      ElMessage.success('转让成功')
      transferVisible.value = false
      loadData()
    }
  } catch (error) {
    console.error('转让失败', error)
  }
}

const handleFormSuccess = () => {
  ElMessage.success('保存成功')
  loadData()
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