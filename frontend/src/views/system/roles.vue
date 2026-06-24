<template>
  <div class="page-container">
    <el-card title="角色管理" class="page-card">
      <el-button type="primary" @click="handleAdd" style="margin-bottom: 16px">新增角色</el-button>
      <el-table :data="tableData" border style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="roleName" label="角色名称" />
        <el-table-column prop="roleCode" label="角色编码" />
        <el-table-column prop="description" label="角色描述" />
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
            <el-button size="small" type="primary" @click="handlePermissions(scope.row)">权限配置</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 编辑角色对话框 -->
    <el-dialog v-model="editDialogVisible" title="编辑角色" width="500px">
      <el-form :model="editForm" label-width="100px">
        <el-form-item label="角色编码">
          <el-input v-model="editForm.roleCode" />
        </el-form-item>
        <el-form-item label="角色名称">
          <el-input v-model="editForm.roleName" />
        </el-form-item>
        <el-form-item label="角色描述">
          <el-input v-model="editForm.description" type="textarea" />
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

    <!-- 权限配置对话框 -->
    <el-dialog v-model="permissionDialogVisible" title="权限配置" width="600px">
      <el-tree
        ref="treeRef"
        :data="menuTree"
        :props="{ label: 'menuName', children: 'children' }"
        show-checkbox
        node-key="id"
        default-expand-all
      />
      <template #footer>
        <el-button @click="permissionDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitPermissions">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { ElTree } from 'element-plus'
import {
  getAllRoles,
  createRole,
  updateRole,
  deleteRole,
  configurePermissions,
  getRoleMenus,
  getAllMenus,
  type Role,
  type RoleDTO
} from '@/api/role'
import type { MenuItem } from '@/api/menu'

const tableData = ref<Role[]>([])
const editDialogVisible = ref(false)
const permissionDialogVisible = ref(false)
const editForm = ref<RoleDTO>({
  roleCode: '',
  roleName: '',
  description: '',
  status: 1
})
const currentRoleId = ref<number>(0)
const menuTree = ref<MenuItem[]>([])
const treeRef = ref<InstanceType<typeof ElTree>>()

// 加载角色列表
const loadRoles = async () => {
  try {
    const res = await getAllRoles()
    if (res.code === 200) {
      tableData.value = res.data
    }
  } catch (error) {
    ElMessage.error('加载角色列表失败')
  }
}

// 加载所有菜单
const loadMenus = async () => {
  try {
    const res = await getAllMenus()
    if (res.code === 200) {
      // 构建菜单树
      const menus = res.data
      const menuMap = new Map<number, MenuItem>()
      const rootMenus: MenuItem[] = []

      // 先建立映射
      menus.forEach(menu => {
        menuMap.set(menu.id, { ...menu, children: [] })
      })

      // 构建树结构
      menus.forEach(menu => {
        const node = menuMap.get(menu.id)!
        if (menu.parentId === 0) {
          rootMenus.push(node)
        } else {
          const parent = menuMap.get(menu.parentId)
          if (parent) {
            parent.children!.push(node)
          }
        }
      })

      menuTree.value = rootMenus
    }
  } catch (error) {
    ElMessage.error('加载菜单列表失败')
  }
}

// 新增角色
const handleAdd = () => {
  editForm.value = {
    roleCode: '',
    roleName: '',
    description: '',
    status: 1
  }
  currentRoleId.value = 0
  editDialogVisible.value = true
}

// 编辑角色
const handleEdit = (row: Role) => {
  editForm.value = {
    id: row.id,
    roleCode: row.roleCode,
    roleName: row.roleName,
    description: row.description,
    status: row.status
  }
  currentRoleId.value = row.id
  editDialogVisible.value = true
}

// 提交编辑
const submitEdit = async () => {
  try {
    if (currentRoleId.value === 0) {
      // 新增
      const res = await createRole(editForm.value)
      if (res.code === 200) {
        ElMessage.success('创建成功')
        editDialogVisible.value = false
        loadRoles()
      }
    } else {
      // 编辑
      const res = await updateRole(currentRoleId.value, editForm.value)
      if (res.code === 200) {
        ElMessage.success('更新成功')
        editDialogVisible.value = false
        loadRoles()
      }
    }
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

// 权限配置
const handlePermissions = async (row: Role) => {
  currentRoleId.value = row.id
  permissionDialogVisible.value = true

  // 加载菜单树
  await loadMenus()

  // 加载当前角色的菜单权限
  try {
    const res = await getRoleMenus(row.id)
    if (res.code === 200) {
      // 设置已选中的节点
      treeRef.value?.setCheckedKeys(res.data)
    }
  } catch (error) {
    ElMessage.error('加载角色权限失败')
  }
}

// 提交权限配置
const submitPermissions = async () => {
  try {
    const checkedKeys = treeRef.value?.getCheckedKeys(false) as number[]
    const res = await configurePermissions({
      roleId: currentRoleId.value,
      menuIds: checkedKeys
    })
    if (res.code === 200) {
      ElMessage.success('权限配置成功')
      permissionDialogVisible.value = false
    }
  } catch (error) {
    ElMessage.error('权限配置失败')
  }
}

// 删除角色
const handleDelete = async (row: Role) => {
  try {
    await ElMessageBox.confirm('确定要删除该角色吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await deleteRole(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadRoles()
    }
  } catch (error) {
    // 用户取消删除
  }
}

onMounted(() => {
  loadRoles()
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