<template>
  <div class="page-container">
    <el-card title="客户详情" class="page-card" v-if="customer">
      <div class="info-section">
        <el-descriptions :column="3" border>
          <el-descriptions-item label="客户名称">{{ customer.customerName }}</el-descriptions-item>
          <el-descriptions-item label="所属行业">{{ customer.industry || '-' }}</el-descriptions-item>
          <el-descriptions-item label="客户来源">{{ customer.source || '-' }}</el-descriptions-item>
          <el-descriptions-item label="客户等级">
            <el-tag :type="levelType(customer.level)">{{ levelText(customer.level) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="地区">{{ customer.region || '-' }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="statusType(customer.status)">{{ statusText(customer.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="负责人">{{ customer.ownerName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="客户评分">{{ customer.score || 0 }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ customer.createTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="备注" :span="3">{{ customer.remark || '-' }}</el-descriptions-item>
        </el-descriptions>
        <div class="action-buttons">
          <el-button type="primary" @click="handleEdit">编辑</el-button>
          <el-button @click="handleAssign">分配负责人</el-button>
          <el-button @click="handleTransfer">转让</el-button>
          <el-button type="warning" @click="handleToPool">放入公海池</el-button>
        </div>
      </div>

      <el-card title="联系人列表" class="sub-card">
        <div class="card-header">
          <span>联系人</span>
          <el-button size="small" type="primary" @click="handleAddContact">新增联系人</el-button>
        </div>
        <el-table :data="contacts" border style="width: 100%">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="contactName" label="联系人姓名" />
          <el-table-column prop="phone" label="电话" />
          <el-table-column prop="email" label="邮箱" />
          <el-table-column prop="position" label="职位" />
          <el-table-column prop="isPrimary" label="主联系人" width="100">
            <template #default="scope">
              <el-tag v-if="scope.row.isPrimary === 1" type="success">是</el-tag>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200">
            <template #default="scope">
              <el-button size="small" @click="handleEditContact(scope.row)">编辑</el-button>
              <el-button size="small" @click="handleSetPrimary(scope.row)">设为主要</el-button>
              <el-button size="small" type="danger" @click="handleDeleteContact(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>

      <el-card title="跟进记录" class="sub-card">
        <div class="card-header">
          <span>跟进记录</span>
          <el-button size="small" type="primary" @click="handleAddFollow">新增跟进记录</el-button>
        </div>
        <el-timeline>
          <el-timeline-item
            v-for="record in followRecords"
            :key="record.id"
            :timestamp="record.followTime || record.createTime"
            placement="top"
          >
            <el-card>
              <div class="follow-content">
                <div class="follow-header">
                  <span class="follow-way">{{ followWayText(record.followWay) }}</span>
                  <span class="follower">{{ record.followerName }}</span>
                </div>
                <p class="content">{{ record.content }}</p>
                <div v-if="record.nextPlan" class="next-plan">
                  <span class="label">下次计划：</span>
                  <span>{{ record.nextPlan }}</span>
                </div>
                <div v-if="record.nextFollowTime" class="next-time">
                  <span class="label">下次跟进：</span>
                  <span>{{ record.nextFollowTime }}</span>
                </div>
              </div>
            </el-card>
          </el-timeline-item>
        </el-timeline>
      </el-card>
    </el-card>

    <CustomerForm
      :visible="formVisible"
      :edit-data="editData"
      @close="formVisible = false"
      @success="handleFormSuccess"
    />

    <el-dialog title="新增联系人" v-model="contactVisible" width="450px">
      <el-form ref="contactFormRef" :model="contactForm" label-width="100px">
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

    <el-dialog title="新增跟进记录" v-model="followVisible" width="500px">
      <el-form ref="followFormRef" :model="followForm" label-width="100px">
        <el-form-item label="跟进方式">
          <el-select v-model="followForm.followWay" placeholder="请选择跟进方式">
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
          <el-date-picker v-model="followForm.nextFollowTime" type="datetime" placeholder="选择时间" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="followVisible = false">取消</el-button>
        <el-button type="primary" @click="handleFollowSubmit">确定</el-button>
      </template>
    </el-dialog>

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
import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import CustomerForm from '@/components/CustomerForm.vue'
import type { Customer, Contact, FollowRecord } from '@/api/customer'
import { getCustomerDetail, assignOwner, transferCustomer, toPool } from '@/api/customer'
import { getContactsByCustomerId, createContact, updateContact, deleteContact, setPrimaryContact } from '@/api/contact'
import { getFollowRecordsByCustomerId, createFollowRecord } from '@/api/followRecord'

const route = useRoute()

const customer = ref<Customer | null>(null)
const contacts = ref<Contact[]>([])
const followRecords = ref<FollowRecord[]>([])

const formVisible = ref(false)
const editData = ref<Customer | null>(null)
const contactVisible = ref(false)
const followVisible = ref(false)
const assignVisible = ref(false)
const transferVisible = ref(false)

const contactFormRef = ref()
const followFormRef = ref()

const contactForm = reactive<Contact>({
  contactName: '',
  phone: '',
  email: '',
  position: '',
  isPrimary: 0
})

const followForm = reactive<FollowRecord>({
  followWay: '',
  content: '',
  nextPlan: '',
  nextFollowTime: ''
})

const assignForm = reactive({
  ownerId: 0
})

const transferForm = reactive({
  newOwnerId: 0
})

const levelType = (level?: number) => {
  const types: Record<number, string> = { 1: 'info', 2: 'info', 3: 'warning', 4: 'danger', 5: 'danger' }
  return types[level || 0] || 'info'
}

const levelText = (level?: number) => {
  const texts: Record<number, string> = { 1: 'L1 - 潜在客户', 2: 'L2 - 普通客户', 3: 'L3 - 重点客户', 4: 'L4 - 核心客户', 5: 'L5 - 战略客户' }
  return texts[level || 0] || '未知'
}

const statusType = (status?: number) => {
  const types: Record<number, string> = { 0: 'danger', 1: 'success', 2: 'warning' }
  return types[status || 0] || 'info'
}

const statusText = (status?: number) => {
  const texts: Record<number, string> = { 0: '无效', 1: '有效', 2: '公海' }
  return texts[status || 0] || '未知'
}

const followWayText = (way?: string) => {
  return way || '其他'
}

const loadCustomer = async () => {
  const id = parseInt(route.params.id as string)
  if (!id) return

  try {
    const res = await getCustomerDetail(id)
    if (res.code === 200) {
      customer.value = res.data
    }
  } catch (error) {
    console.error('加载客户详情失败', error)
  }
}

const loadContacts = async () => {
  const id = parseInt(route.params.id as string)
  if (!id) return

  try {
    const res = await getContactsByCustomerId(id)
    if (res.code === 200) {
      contacts.value = res.data || []
    }
  } catch (error) {
    console.error('加载联系人失败', error)
  }
}

const loadFollowRecords = async () => {
  const id = parseInt(route.params.id as string)
  if (!id) return

  try {
    const res = await getFollowRecordsByCustomerId(id)
    if (res.code === 200) {
      followRecords.value = res.data || []
    }
  } catch (error) {
    console.error('加载跟进记录失败', error)
  }
}

const handleEdit = () => {
  editData.value = customer.value
  formVisible.value = true
}

const handleAssign = () => {
  assignForm.ownerId = customer.value?.ownerId || 0
  assignVisible.value = true
}

const handleTransfer = () => {
  transferForm.newOwnerId = 0
  transferVisible.value = true
}

const handleToPool = async () => {
  const id = parseInt(route.params.id as string)
  if (!id) return

  try {
    await ElMessageBox.confirm('确定要将该客户放入公海池吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await toPool(id)
    if (res.code === 200) {
      ElMessage.success('放入公海池成功')
      customer.value = null
    }
  } catch (e) {
    // 用户取消
  }
}

const handleAddContact = () => {
  contactForm.contactName = ''
  contactForm.phone = ''
  contactForm.email = ''
  contactForm.position = ''
  contactForm.isPrimary = 0
  contactVisible.value = true
}

const handleEditContact = (row: Contact) => {
  contactForm.contactName = row.contactName
  contactForm.phone = row.phone || ''
  contactForm.email = row.email || ''
  contactForm.position = row.position || ''
  contactForm.isPrimary = row.isPrimary || 0
  contactForm.id = row.id
  contactVisible.value = true
}

const handleSetPrimary = async (row: Contact) => {
  try {
    const res = await setPrimaryContact(row.id!)
    if (res.code === 200) {
      ElMessage.success('设置成功')
      loadContacts()
    }
  } catch (error) {
    console.error('设置主联系人失败', error)
  }
}

const handleDeleteContact = async (row: Contact) => {
  try {
    await ElMessageBox.confirm('确定要删除该联系人吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await deleteContact(row.id!)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadContacts()
    }
  } catch (e) {
    // 用户取消
  }
}

const handleContactSubmit = async () => {
  const id = parseInt(route.params.id as string)
  if (!id) return

  try {
    const data = { ...contactForm, customerId: id }
    if (contactForm.id) {
      await updateContact(contactForm.id, data)
    } else {
      await createContact(data)
    }
    ElMessage.success('保存成功')
    contactVisible.value = false
    loadContacts()
  } catch (error) {
    console.error('保存联系人失败', error)
  }
}

const handleAddFollow = () => {
  followForm.followWay = ''
  followForm.content = ''
  followForm.nextPlan = ''
  followForm.nextFollowTime = ''
  followVisible.value = true
}

const handleFollowSubmit = async () => {
  const id = parseInt(route.params.id as string)
  if (!id) return

  try {
    await createFollowRecord({ ...followForm, customerId: id })
    ElMessage.success('保存成功')
    followVisible.value = false
    loadFollowRecords()
  } catch (error) {
    console.error('保存跟进记录失败', error)
  }
}

const handleAssignSubmit = async () => {
  const id = parseInt(route.params.id as string)
  if (!id) return

  try {
    const res = await assignOwner(id, assignForm.ownerId)
    if (res.code === 200) {
      ElMessage.success('分配成功')
      assignVisible.value = false
      loadCustomer()
    }
  } catch (error) {
    console.error('分配失败', error)
  }
}

const handleTransferSubmit = async () => {
  const id = parseInt(route.params.id as string)
  if (!id) return

  try {
    const res = await transferCustomer(id, transferForm.newOwnerId)
    if (res.code === 200) {
      ElMessage.success('转让成功')
      transferVisible.value = false
      loadCustomer()
    }
  } catch (error) {
    console.error('转让失败', error)
  }
}

const handleFormSuccess = () => {
  ElMessage.success('保存成功')
  loadCustomer()
}

onMounted(() => {
  loadCustomer()
  loadContacts()
  loadFollowRecords()
})
</script>

<style scoped>
.page-container {
  padding: 20px;
}

.page-card {
  margin-bottom: 20px;
}

.sub-card {
  margin-top: 20px;
}

.info-section {
  margin-bottom: 20px;
}

.action-buttons {
  margin-top: 20px;
  display: flex;
  gap: 10px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.follow-content {
  padding: 10px;
}

.follow-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
}

.follow-way {
  background-color: #e8f4fd;
  color: #20a0ff;
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 12px;
}

.follower {
  color: #666;
  font-size: 12px;
}

.content {
  margin-bottom: 10px;
  color: #333;
}

.next-plan, .next-time {
  font-size: 13px;
  color: #666;
  margin-bottom: 5px;
}

.label {
  color: #999;
}
</style>