<template>
  <div class="home">
    <el-card class="welcome-card">
      <template #header>
        <div class="card-header">
          <span>欢迎使用CRM系统</span>
        </div>
      </template>
      <div class="content">
        <p>这是一个基于Vue3 + TypeScript + ElementPlus的CRM前端项目</p>
        <el-button type="primary" @click="goToUsers">查看用户管理</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()

const goToUsers = () => {
  router.push('/users')
}
</script>

<style scoped>
.home {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 80vh;
}

.welcome-card {
  width: 600px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.content {
  text-align: center;
}

.content p {
  margin-bottom: 20px;
  font-size: 16px;
  color: #666;
}
</style>