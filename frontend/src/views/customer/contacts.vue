<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span>联系人管理</span>
          <el-button type="primary" @click="handleAdd">新增联系人</el-button>
        </div>
      </template>

      <div class="search-form">
        <el-form :model="searchForm" inline>
          <el-form-item label="客户名称">
            <el-input v-model="searchForm.customerName" placeholder="请输入客户名称" style="width: 180px" />
          </el-form-item>
          <el-form-item label="联系人姓名">
            <el-input v-model="searchForm.contactName" placeholder="请输入联系人姓名" style="width: 150px" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table :data="tableData" border style="width: 100%" :loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="customerName" label="所属客户" />
        <el-table-column prop="contactName" label="联系人姓名" />
        <el-table-column prop="position" label="职位" />
        <el-table-column prop="phone" label="联系电话" />
        <el-table-column prop="email" label="邮箱" />
        <el-table-column prop="isPrimary" label="主联系人" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.isPrimary === 1" type="success">是</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" />
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" @click="handleSetPrimary(scope.row)">设为主要</el-button>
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

    <el-dialog :title="contactDialogTitle" v-model="contactVisible" width="450px">
      <el-form :model="contactForm" label-width="100px">
        <el-form-item label="客户ID" prop="customerId">
          <el-input v-model.number="contactForm.customerId" placeholder="请输入客户ID" />
        </el-form-item>
        <el-form-item label="联系人姓名" prop="contactName">
          <el-input v-model="contactForm.contactName" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="contactForm.phone" placeholder="请输入电话" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="contactForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="职位">
          <el-input v-model="contactForm.position" placeholder="请输入职位" />
        </el-form-item>
        <el-form-item label="是否主联系人">
          <el-radio-group v-model="contactForm.isPrimary">
            <el-radio :value="1">是</el-radio>
            <el-radio :value="0">否</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="contactVisible = false">取消</el-button>
        <el-button type="primary" @click="handleContactSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { Contact } from '@/api/customer'
import { getContactsByCustomerId, createContact, updateContact, deleteContact, setPrimaryContact } from '@/api/contact'

const loading = ref(false)
const contactVisible = ref(false)
const editingId = ref<number | null>(null)

const tableData = ref<Contact[]>([])

const searchForm = reactive({
  customerName: '',
  contactName: ''
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const contactForm = reactive<Contact>({
  customerId: 0,
  contactName: '',
  phone: '',
  email: '',
  position: '',
  isPrimary: 0
})

const contactDialogTitle = computed(() => editingId.value ? '编辑联系人' : '新增联系人')

const loadData = async () => {
  loading.value = true
  try {
    const customerId = searchForm.customerName ? parseInt(searchForm.customerName) : null
    if (customerId) {
      const res = await getContactsByCustomerId(customerId)
      if (res.code === 200) {
        tableData.value = res.data || []
        pagination.total = tableData.value.length
      }
    } else {
      tableData.value = []
      pagination.total = 0
    }
  } catch (error) {
    console.error('加载联系人失败', error)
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
  searchForm.contactName = ''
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
  editingId.value = null
  contactForm.customerId = 0
  contactForm.contactName = ''
  contactForm.phone = ''
  contactForm.email = ''
  contactForm.position = ''
  contactForm.isPrimary = 0
  contactVisible.value = true
}

const handleEdit = (row: Contact) => {
  editingId.value = row.id || null
  contactForm.customerId = row.customerId || 0
  contactForm.contactName = row.contactName
  contactForm.phone = row.phone || ''
  contactForm.email = row.email || ''
  contactForm.position = row.position || ''
  contactForm.isPrimary = row.isPrimary || 0
  contactVisible.value = true
}

const handleSetPrimary = async (row: Contact) => {
  try {
    const res = await setPrimaryContact(row.id!)
    if (res.code === 200) {
      ElMessage.success('设置成功')
      loadData()
    }
  } catch (error) {
    console.error('设置主联系人失败', error)
  }
}

const handleDelete = async (row: Contact) => {
  try {
    await ElMessageBox.confirm('确定要删除该联系人吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await deleteContact(row.id!)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadData()
    }
  } catch (e) {
    // 用户取消
  }
}

const handleContactSubmit = async () => {
  try {
    if (editingId.value) {
      await updateContact(editingId.value, contactForm)
    } else {
      await createContact(contactForm)
    }
    ElMessage.success('保存成功')
    contactVisible.value = false
    loadData()
  } catch (error) {
    console.error('保存联系人失败', error)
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