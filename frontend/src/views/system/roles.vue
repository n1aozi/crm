<template>
  <div class="page-container">
    <el-card title="角色管理" class="page-card">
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
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" @click="handlePermissions(scope.row)">权限配置</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const tableData = ref([
  { id: 1, roleName: '超级管理员', roleCode: 'admin', description: '系统超级管理员', status: 1, createTime: '2024-01-01 10:00:00' },
  { id: 2, roleName: '普通用户', roleCode: 'user', description: '普通系统用户', status: 1, createTime: '2024-01-02 10:00:00' },
  { id: 3, roleName: '销售经理', roleCode: 'sales_manager', description: '销售部门经理', status: 1, createTime: '2024-01-03 10:00:00' },
])

const handleEdit = (row: any) => {
  console.log('编辑角色:', row)
}

const handlePermissions = (row: any) => {
  console.log('配置权限:', row)
}

const handleDelete = (row: any) => {
  console.log('删除角色:', row)
}
</script>

<style scoped>
.page-container {
  padding: 20px;
}

.page-card {
  margin-bottom: 20px;
}
</style>