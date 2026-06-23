<template>
  <div class="page-container">
    <el-card title="菜单管理" class="page-card">
      <el-tree
        :data="treeData"
        :props="defaultProps"
        node-key="id"
        default-expand-all
        class="menu-tree"
      >
        <template #default="{ node, data }">
          <span class="tree-node">
            <span>{{ node.label }}</span>
            <span class="node-actions">
              <el-button size="mini" @click="handleAdd(data)">添加</el-button>
              <el-button size="mini" @click="handleEdit(data)">编辑</el-button>
              <el-button size="mini" type="danger" @click="handleDelete(data)">删除</el-button>
            </span>
          </span>
        </template>
      </el-tree>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const defaultProps = {
  children: 'children',
  label: 'menuName'
}

const treeData = ref([
  {
    id: 1,
    menuName: '系统管理',
    menuCode: 'system',
    children: [
      { id: 4, menuName: '用户管理', menuCode: 'user' },
      { id: 5, menuName: '角色管理', menuCode: 'role' },
      { id: 6, menuName: '菜单管理', menuCode: 'menu' }
    ]
  },
  {
    id: 2,
    menuName: '客户管理',
    menuCode: 'customer',
    children: [
      { id: 7, menuName: '客户列表', menuCode: 'customerList' },
      { id: 8, menuName: '联系人管理', menuCode: 'contact' },
      { id: 9, menuName: '跟进记录', menuCode: 'followRecord' },
      { id: 10, menuName: '公海池', menuCode: 'publicPool' }
    ]
  },
  {
    id: 3,
    menuName: '数据统计',
    menuCode: 'statistics',
    children: [
      { id: 11, menuName: '客户分析', menuCode: 'customerAnalysis' },
      { id: 12, menuName: '销售分析', menuCode: 'salesAnalysis' }
    ]
  }
])

const handleAdd = (data: any) => {
  console.log('添加菜单:', data)
}

const handleEdit = (data: any) => {
  console.log('编辑菜单:', data)
}

const handleDelete = (data: any) => {
  console.log('删除菜单:', data)
}
</script>

<style scoped>
.page-container {
  padding: 20px;
}

.page-card {
  margin-bottom: 20px;
}

.menu-tree {
  max-height: 400px;
  overflow-y: auto;
}

.tree-node {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
}

.node-actions {
  opacity: 0;
  transition: opacity 0.2s;
}

.el-tree-node:hover .node-actions {
  opacity: 1;
}
</style>