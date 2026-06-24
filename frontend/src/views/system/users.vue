<template>
  <div class="page-container">
    <el-card title="用户管理" class="page-card">
      <el-button type="primary" @click="handleAdd" style="margin-bottom: 16px">新增用户</el-button>
      <el-table :data="tableData" border style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="realName" label="真实姓名" />
        <el-table-column prop="phone" label="手机号" />
        <el-table-column prop="email" label="邮箱" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'warning'">
              {{ scope.row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" />
        <el-table-column label="操作" width="250">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="primary" @click="handleAssignRoles(scope.row)">分配角色</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 编辑用户对话框 -->
    <el-dialog v-model="editDialogVisible" title="编辑用户" width="500px">
      <el-form :model="editForm" label-width="100px">
        <el-form-item label="用户名">
          <el-input v-model="editForm.username" />
        </el-form-item>
        <el-form-item label="真实姓名">
          <el-input v-model="editForm.realName" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="editForm.phone" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="editForm.email" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="editForm.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEdit">确定</el-button>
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
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getAllUsers,
  updateUser,
  deleteUser,
  insertUser
} from '@/api/user'
import {
  getAllRoles,
  getUserRoles,
  assignRolesToUser,
  type Role
} from '@/api/role'
import type { SysUserWithPassword as SysUser } from '@/types/user'

const tableData = ref<SysUser[]>([])
const editDialogVisible = ref(false)
const roleDialogVisible = ref(false)
const editForm = ref<SysUser>({
  id: 0,
  username: '',
  password: '',
  realName: '',
  phone: '',
  email: '',
  avatar: '',
  status: 1
})
const currentUserId = ref<number>(0)
const allRoles = ref<Role[]>([])
const selectedRoleIds = ref<number[]>([])

// 加载用户列表
const loadUsers = async () => {
  try {
    const res = await getAllUsers()
    if (res.code === 200) {
      tableData.value = res.data
    }
  } catch (error) {
    ElMessage.error('加载用户列表失败')
  }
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

// 新增用户
const handleAdd = () => {
  editForm.value = {
    id: 0,
    username: '',
    password: '',
    realName: '',
    phone: '',
    email: '',
    avatar: '',
    status: 1
  }
  editDialogVisible.value = true
}

// 编辑用户
const handleEdit = (row: SysUser) => {
  editForm.value = {
    id: row.id,
    username: row.username,
    password: '',
    realName: row.realName,
    phone: row.phone,
    email: row.email,
    avatar: row.avatar,
    status: row.status
  }
  editDialogVisible.value = true
}

// 提交编辑
const submitEdit = async () => {
  try {
    if (editForm.value.id === 0) {
      // 新增
      const res = await insertUser(editForm.value)
      if (res.code === 200) {
        ElMessage.success('创建成功')
        editDialogVisible.value = false
        loadUsers()
      }
    } else {
      // 编辑
      const res = await updateUser(editForm.value.id, editForm.value)
      if (res.code === 200) {
        ElMessage.success('更新成功')
        editDialogVisible.value = false
        loadUsers()
      }
    }
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

// 分配角色
const handleAssignRoles = async (row: SysUser) => {
  currentUserId.value = row.id
  roleDialogVisible.value = true

  // 加载所有角色
  await loadRoles()

  // 加载当前用户的角色
  try {
    const res = await getUserRoles(row.id)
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
    }
  } catch (error) {
    ElMessage.error('角色分配失败')
  }
}

// 删除用户
const handleDelete = async (row: SysUser) => {
  try {
    await ElMessageBox.confirm('确定要删除该用户吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await deleteUser(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadUsers()
    }
  } catch (error) {
    // 用户取消删除
  }
}

onMounted(() => {
  loadUsers()
})
</script>

<style scoped>
.page-container {
  padding: 20px;
}

.page-card {
  margin-bottom: 20px;
}
</style>