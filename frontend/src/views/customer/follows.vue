<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span>跟进记录</span>
          <el-button type="primary" @click="handleAdd">新增跟进记录</el-button>
        </div>
      </template>

      <div class="search-form">
        <el-form :model="searchForm" inline>
          <el-form-item label="客户名称">
            <el-select
              v-model="searchForm.customerId"
              placeholder="请选择客户"
              filterable
              clearable
              style="width: 200px"
            >
              <el-option
                v-for="customer in customerList"
                :key="customer.id"
                :label="customer.customerName"
                :value="customer.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="跟进方式">
            <el-select v-model="searchForm.followWay" placeholder="请选择跟进方式" style="width: 120px" clearable>
              <el-option label="全部" value="" />
              <el-option label="电话" value="电话" />
              <el-option label="微信" value="微信" />
              <el-option label="拜访" value="拜访" />
              <el-option label="邮件" value="邮件" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table :data="filteredTableData" border style="width: 100%" :loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="customerName" label="客户名称" />
        <el-table-column prop="contactName" label="联系人" />
        <el-table-column prop="followWay" label="跟进方式" width="100">
          <template #default="scope">
            <el-tag :type="followWayTag(scope.row.followWay)">{{ followWayText(scope.row.followWay) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="跟进内容" />
        <el-table-column prop="nextPlan" label="下次计划" />
        <el-table-column prop="nextFollowTime" label="下次跟进时间" />
        <el-table-column prop="followerName" label="跟进人" />
        <el-table-column prop="createTime" label="创建时间" />
        <el-table-column label="操作" width="180">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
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

    <el-dialog :title="followDialogTitle" v-model="followVisible" width="500px">
      <el-form :model="followForm" label-width="100px">
        <el-form-item label="客户名称" prop="customerId">
          <el-select
            v-model="followForm.customerId"
            placeholder="请选择客户"
            filterable
            style="width: 100%"
          >
            <el-option
              v-for="customer in customerList"
              :key="customer.id"
              :label="customer.customerName"
              :value="customer.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="跟进方式">
          <el-select v-model="followForm.followWay" placeholder="请选择跟进方式" style="width: 100%">
            <el-option label="电话" value="电话" />
            <el-option label="微信" value="微信" />
            <el-option label="拜访" value="拜访" />
            <el-option label="邮件" value="邮件" />
          </el-select>
        </el-form-item>
        <el-form-item label="跟进内容">
          <el-input v-model="followForm.content" type="textarea" :rows="3" placeholder="请输入跟进内容" />
        </el-form-item>
        <el-form-item label="下次计划">
          <el-input v-model="followForm.nextPlan" type="textarea" :rows="2" placeholder="请输入下次跟进计划" />
        </el-form-item>
        <el-form-item label="下次跟进时间">
          <el-date-picker v-model="followForm.nextFollowTime" type="datetime" placeholder="选择时间" style="width: 100%" />
        </el-form-item>
        <el-form-item label="跟进人">
          <el-select
            v-model="followForm.followerId"
            placeholder="请选择跟进人"
            filterable
            style="width: 100%"
          >
            <el-option
              v-for="user in userList"
              :key="user.id"
              :label="user.realName"
              :value="user.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="followVisible = false">取消</el-button>
        <el-button type="primary" @click="handleFollowSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FollowRecord, Customer } from '@/api/customer'
import { getFollowRecordsByCustomerId, createFollowRecord, updateFollowRecord, deleteFollowRecord } from '@/api/followRecord'
import { getAllCustomers } from '@/api/customer'
import type { SysUser } from '@/types/user'
import { getAllUsers } from '@/api/user'

const route = useRoute()

const loading = ref(false)
const followVisible = ref(false)
const editingId = ref<number | null>(null)

const tableData = ref<FollowRecord[]>([])
const customerList = ref<Customer[]>([])
const userList = ref<SysUser[]>([])

const searchForm = reactive({
  customerId: null as number | null,
  followWay: ''
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const followForm = reactive<FollowRecord>({
  customerId: null as number | null,
  followWay: '',
  content: '',
  nextPlan: '',
  nextFollowTime: '',
  followerId: null as number | null
})

const followDialogTitle = computed(() => editingId.value ? '编辑跟进记录' : '新增跟进记录')

// 根据跟进方式过滤数据
const filteredTableData = computed(() => {
  if (!searchForm.followWay) {
    return tableData.value
  }
  return tableData.value.filter(item => item.followWay === searchForm.followWay)
})

const followWayTag = (way?: string) => {
  const types: Record<string, string> = { '电话': 'info', '微信': 'success', '拜访': 'warning', '邮件': 'primary' }
  return types[way || ''] || 'info'
}

const followWayText = (way?: string) => {
  return way || '其他'
}

// 加载客户列表
const loadCustomerList = async () => {
  try {
    const res = await getAllCustomers()
    if (res.code === 200) {
      customerList.value = res.data || []
    }
  } catch (error) {
    console.error('加载客户列表失败', error)
  }
}

// 加载用户列表
const loadUserList = async () => {
  try {
    const res = await getAllUsers()
    if (res.code === 200) {
      userList.value = res.data || []
    }
  } catch (error) {
    console.error('加载用户列表失败', error)
  }
}

const loadData = async () => {
  loading.value = true
  try {
    if (searchForm.customerId) {
      const res = await getFollowRecordsByCustomerId(searchForm.customerId)
      if (res.code === 200) {
        tableData.value = res.data || []
        pagination.total = filteredTableData.value.length
      }
    } else {
      tableData.value = []
      pagination.total = 0
    }
  } catch (error) {
    console.error('加载跟进记录失败', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.current = 1
  loadData()
}

const handleReset = () => {
  searchForm.customerId = null
  searchForm.followWay = ''
  pagination.current = 1
  loadData()
}

const handleSizeChange = () => {
  pagination.current = 1
}

const handleCurrentChange = () => {
}

const handleAdd = () => {
  editingId.value = null
  followForm.customerId = searchForm.customerId || null
  followForm.followWay = ''
  followForm.content = ''
  followForm.nextPlan = ''
  followForm.nextFollowTime = ''
  followForm.followerId = null
  followVisible.value = true
}

const handleEdit = (row: FollowRecord) => {
  editingId.value = row.id || null
  followForm.customerId = row.customerId || null
  followForm.followWay = row.followWay || ''
  followForm.content = row.content || ''
  followForm.nextPlan = row.nextPlan || ''
  followForm.nextFollowTime = row.nextFollowTime || ''
  followForm.followerId = row.followerId || null
  followVisible.value = true
}

const handleDelete = async (row: FollowRecord) => {
  try {
    await ElMessageBox.confirm('确定要删除该跟进记录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await deleteFollowRecord(row.id!)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadData()
    }
  } catch (e) {
    // 用户取消
  }
}

const handleFollowSubmit = async () => {
  try {
    if (editingId.value) {
      await updateFollowRecord(editingId.value, followForm)
    } else {
      await createFollowRecord(followForm)
    }
    ElMessage.success('保存成功')
    followVisible.value = false
    loadData()
  } catch (error) {
    console.error('保存跟进记录失败', error)
  }
}

onMounted(async () => {
  // 加载客户列表和用户列表
  await loadCustomerList()
  await loadUserList()
  
  // 从路由参数获取客户ID
  const customerId = parseInt(route.query.customerId as string)
  if (customerId) {
    searchForm.customerId = customerId
  }
  loadData()
})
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