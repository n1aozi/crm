<template>
  <div class="users-container">
    <el-card class="users-card">
      <template #header>
        <div class="card-header">
          <span>用户管理</span>
          <el-button type="primary" @click="handleAdd">新增用户</el-button>
        </div>
      </template>

      <!-- 搜索区域 -->
      <div class="search-area">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="用户名">
            <el-input v-model="searchForm.username" placeholder="请输入用户名" clearable />
          </el-form-item>
          <el-form-item label="手机号">
            <el-input v-model="searchForm.phone" placeholder="请输入手机号" clearable />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 用户表格 -->
      <el-table :data="userList" border style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="avatar" label="头像" width="80">
          <template #default="scope">
            <el-avatar v-if="scope.row.avatar" :src="scope.row.avatar" :size="36" />
            <el-avatar v-else :size="36">{{ scope.row.realName?.charAt(0) || '?' }}</el-avatar>
          </template>
        </el-table-column>
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="realName" label="真实姓名" width="120" />
        <el-table-column prop="phone" label="手机号" width="120" />
        <el-table-column prop="email" label="邮箱" width="180" />
        <el-table-column label="角色" width="150">
          <template #default="scope">
            <div v-if="scope.row.roles && scope.row.roles.length > 0">
              <el-tag v-for="role in scope.row.roles" :key="role" size="small" style="margin-right: 4px">
                {{ role }}
              </el-tag>
            </div>
            <span v-else style="color: #999">未分配</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="primary" @click="handleAssignRoles(scope.row)">分配角色</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-area">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      @close="handleDialogClose"
    >
      <el-form
        ref="userFormRef"
        :model="userForm"
        :rules="userRules"
        label-width="100px"
        @submit.prevent
      >
        <el-form-item label="头像" prop="avatar">
          <el-upload
            class="avatar-uploader"
            :auto-upload="false"
            :show-file-list="false"
            :on-change="handleAvatarChange"
            accept="image/*"
          >
            <el-avatar v-if="avatarPreview" :src="avatarPreview" :size="80" />
            <el-avatar v-else-if="userForm.avatar" :src="userForm.avatar" :size="80" />
            <el-icon v-else class="avatar-uploader-icon" :size="32"><Plus /></el-icon>
          </el-upload>
          <el-button v-if="avatarFile || avatarPreview" link type="danger" native-type="button" @click="removeAvatar" style="margin-left: 10px;">移除</el-button>
        </el-form-item>
        <el-form-item label="用户名" prop="username">
          <el-input v-model="userForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="dialogTitle === '新增用户'">
          <el-input v-model="userForm.password" type="password" placeholder="请输入密码" />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="userForm.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="userForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="userForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-switch
            v-model="userForm.status"
            :active-value="1"
            :inactive-value="0"
            active-text="启用"
            inactive-text="禁用"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button native-type="button" @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" native-type="button" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 分配角色对话框 -->
    <el-dialog v-model="roleDialogVisible" title="分配角色" width="500px">
      <el-checkbox-group v-model="selectedRoleIds">
        <div v-for="role in allRoles" :key="role.id" style="margin-bottom: 12px">
          <el-checkbox :value="role.id">
            {{ role.roleName }}（{{ role.roleCode }}）
          </el-checkbox>
        </div>
      </el-checkbox-group>
      <template #footer>
        <el-button @click="roleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRoles">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules, UploadFile } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getUsersByPage, insertUser, updateUser, deleteUser } from '@/api/user'
import { getAllRoles, getUserRoles, assignRolesToUser, type Role } from '@/api/role'

interface SysUser {
  id?: number
  username: string
  password: string
  realName: string
  phone: string
  email: string
  avatar: string
  status: number
  createTime?: string
  updateTime?: string
  deleted?: number
  roles?: string[]
}

// 搜索表单
const searchForm = reactive({
  username: '',
  phone: ''
})

// 分页参数
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 用户列表
const userList = ref<SysUser[]>([])

// 对话框相关
const dialogVisible = ref(false)
const dialogTitle = ref('新增用户')
const userFormRef = ref<FormInstance>()
const userForm = reactive<SysUser>({
  username: '',
  password: '',
  realName: '',
  phone: '',
  email: '',
  avatar: '',
  status: 1
})

// 头像相关
const avatarFile = ref<File | undefined>(undefined)
const avatarPreview = ref('')

// 角色分配相关
const roleDialogVisible = ref(false)
const currentUserId = ref<number>(0)
const allRoles = ref<Role[]>([])
const selectedRoleIds = ref<number[]>([])

const handleAvatarChange = (uploadFile: UploadFile) => {
  if (uploadFile.raw) {
    avatarFile.value = uploadFile.raw
    avatarPreview.value = URL.createObjectURL(uploadFile.raw)
  }
}

const removeAvatar = () => {
  avatarFile.value = undefined
  avatarPreview.value = ''
  userForm.avatar = ''
}

// 表单验证规则
const userRules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

// 加载所有角色
const loadRoles = async () => {
  try {
    const res = await getAllRoles()
    if (res.code === 200) {
      allRoles.value = res.data
    }
  } catch (error) {
    ElMessage.error('加载角色列表失败')
  }
}

// 获取用户列表（包含角色信息）
const fetchUserList = async () => {
  try {
    const response = await getUsersByPage({
      current: pagination.current,
      size: pagination.size,
      username: searchForm.username || undefined,
      phone: searchForm.phone || undefined
    })
    if (response.code === 200) {
      userList.value = response.data.records
      pagination.total = response.data.total
      
      // 为每个用户加载角色信息
      for (const user of userList.value) {
        try {
          const roleRes = await getUserRoles(user.id!)
          if (roleRes.code === 200 && roleRes.data.length > 0) {
            // 根据角色ID获取角色名称
            const roleNames = roleRes.data.map(roleId => {
              const role = allRoles.value.find(r => r.id === roleId)
              return role ? role.roleName : ''
            }).filter(name => name)
            user.roles = roleNames
          }
        } catch (e) {
          // 忽略单个用户角色加载失败
        }
      }
    } else {
      ElMessage.error(response.message || '获取用户列表失败')
    }
  } catch (error) {
    ElMessage.error('获取用户列表失败')
    console.error(error)
  }
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  fetchUserList()
}

// 重置
const handleReset = () => {
  searchForm.username = ''
  searchForm.phone = ''
  pagination.current = 1
  fetchUserList()
}

// 新增用户
const handleAdd = () => {
  dialogTitle.value = '新增用户'
  resetUserForm()
  dialogVisible.value = true
}

// 编辑用户
const handleEdit = (row: SysUser) => {
  dialogTitle.value = '编辑用户'
  Object.assign(userForm, row)
  dialogVisible.value = true
}

// 分配角色
const handleAssignRoles = async (row: SysUser) => {
  currentUserId.value = row.id!
  roleDialogVisible.value = true

  // 加载所有角色
  await loadRoles()

  // 加载当前用户的角色
  try {
    const res = await getUserRoles(row.id!)
    if (res.code === 200) {
      selectedRoleIds.value = res.data
    }
  } catch (error) {
    ElMessage.error('加载用户角色失败')
  }
}

// 提交角色分配
const submitRoles = async () => {
  try {
    const res = await assignRolesToUser({
      userId: currentUserId.value,
      roleIds: selectedRoleIds.value
    })
    if (res.code === 200) {
      ElMessage.success('角色分配成功')
      roleDialogVisible.value = false
      // 重新加载用户列表以更新角色显示
      await loadRoles()
      fetchUserList()
    }
  } catch (error) {
    ElMessage.error('角色分配失败')
  }
}

// 删除用户
const handleDelete = (row: SysUser) => {
  ElMessageBox.confirm('确定要删除该用户吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await deleteUser(row.id!)
      if (response.code === 200) {
        ElMessage.success('删除成功')
        fetchUserList()
      } else {
        ElMessage.error(response.message || '删除失败')
      }
    } catch (error) {
      ElMessage.error('删除失败')
      console.error(error)
    }
  }).catch(() => {
    // 取消删除
  })
}

// 提交表单
const handleSubmit = async () => {
  if (!userFormRef.value) return
  
  await userFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        let response
        if (dialogTitle.value === '新增用户') {
          response = await insertUser(userForm, avatarFile.value)
        } else {
          response = await updateUser(userForm.id!, userForm, avatarFile.value)
        }
        
        if (response.code === 200) {
          ElMessage.success(dialogTitle.value === '新增用户' ? '新增成功' : '更新成功')
          dialogVisible.value = false
          fetchUserList()
        } else {
          ElMessage.error(response.message || '操作失败')
        }
      } catch (error) {
        ElMessage.error('操作失败')
        console.error(error)
      }
    }
  })
}

// 重置用户表单
const resetUserForm = () => {
  userForm.id = undefined
  userForm.username = ''
  userForm.password = ''
  userForm.realName = ''
  userForm.phone = ''
  userForm.email = ''
  userForm.avatar = ''
  userForm.status = 1
  avatarFile.value = undefined
  avatarPreview.value = ''
}

// 对话框关闭
const handleDialogClose = () => {
  avatarFile.value = undefined
  avatarPreview.value = ''
  if (userFormRef.value) {
    userFormRef.value.resetFields()
  }
}

// 分页大小改变
const handleSizeChange = (val: number) => {
  pagination.size = val
  pagination.current = 1
  fetchUserList()
}

// 当前页改变
const handleCurrentChange = (val: number) => {
  pagination.current = val
  fetchUserList()
}

// 组件挂载时获取数据
onMounted(async () => {
  await loadRoles()
  fetchUserList()
})
</script>

<style scoped>
.users-container {
  padding: 20px;
}

.users-card {
  width: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-area {
  margin-bottom: 20px;
}

.search-form {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.pagination-area {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.avatar-uploader :deep(.el-upload) {
  border: 1px dashed var(--el-border-color);
  border-radius: 50%;
  cursor: pointer;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 80px;
  height: 80px;
}

.avatar-uploader :deep(.el-upload:hover) {
  border-color: var(--el-color-primary);
}

.avatar-uploader-icon {
  color: var(--el-text-color-placeholder);
}
</style>