<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()

const handleMenuSelect = (index: string) => {
  router.push(index)
}
</script>

<template>
  <div class="app-container">
    <el-container>
      <el-header class="app-header">
        <div class="logo">CRM系统</div>
        <el-menu
          :default-active="$route.path"
          mode="horizontal"
          @select="handleMenuSelect"
          class="app-menu"
        >
          <el-menu-item index="/home">首页</el-menu-item>
          <el-menu-item index="/users">用户管理</el-menu-item>
        </el-menu>
      </el-header>
      <el-main class="app-main">
        <router-view />
      </el-main>
    </el-container>
  </div>
</template>

<style scoped>
.app-container {
  height: 100vh;
}

.app-header {
  display: flex;
  align-items: center;
  background-color: #545c64;
  color: #fff;
  padding: 0 20px;
}

.logo {
  font-size: 20px;
  font-weight: bold;
  margin-right: 50px;
}

.app-menu {
  background-color: transparent;
  border: none;
}

.app-menu .el-menu-item {
  color: #fff;
}

.app-menu .el-menu-item:hover {
  background-color: rgba(255, 255, 255, 0.1);
}

.app-menu .el-menu-item.is-active {
  background-color: rgba(255, 255, 255, 0.2);
}

.app-main {
  background-color: #f5f7fa;
  padding: 20px;
}
</style>
