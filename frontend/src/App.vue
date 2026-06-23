<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { logoutApi } from '@/api/auth'
import type { MenuItem } from '@/api/menu'

const router = useRouter()
const userStore = useUserStore()

const handleMenuSelect = (index: string) => {
  router.push(index)
}

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    try {
      await logoutApi()
    } catch (e) {
      // 忽略登出接口错误
    }
    userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/login')
  } catch (e) {
    // 用户取消
  }
}

const goToLogin = () => {
  router.push('/login')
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
          router
        >
          <!-- 首页固定显示 -->
          <el-menu-item index="/home">首页</el-menu-item>
          <!-- 动态菜单 -->
          <template v-for="menu in userStore.menus" :key="menu.id">
            <el-sub-menu v-if="menu.children && menu.children.length > 0" :index="menu.path">
              <template #title>{{ menu.menuName }}</template>
              <el-menu-item
                v-for="child in menu.children"
                :key="child.id"
                :index="child.path"
              >
                {{ child.menuName }}
              </el-menu-item>
            </el-sub-menu>
            <el-menu-item v-else :index="menu.path">{{ menu.menuName }}</el-menu-item>
          </template>
        </el-menu>
        <div class="user-info">
          <template v-if="userStore.isLoggedIn">
            <el-avatar v-if="userStore.userInfo?.avatar" :size="32" :src="userStore.userInfo.avatar" />
            <el-avatar v-else :size="32">{{ userStore.userName?.charAt(0)?.toUpperCase() || 'U' }}</el-avatar>
            <span class="username">{{ userStore.userInfo?.realName || userStore.userName }}</span>
            <el-button link type="danger" @click="handleLogout">退出</el-button>
          </template>
          <template v-else>
            <el-button link type="primary" @click="goToLogin">登录</el-button>
          </template>
        </div>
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
  white-space: nowrap;
}

.app-menu {
  background-color: transparent;
  border: none;
  flex: 1;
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

/* 子菜单标题样式 */
.app-menu :deep(.el-sub-menu__title) {
  color: #fff;
}

.app-menu :deep(.el-sub-menu__title:hover) {
  background-color: rgba(255, 255, 255, 0.1);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-left: auto;
  white-space: nowrap;
}

.username {
  color: #fff;
  font-size: 14px;
}

.app-main {
  background-color: #f5f7fa;
  padding: 20px;
}
</style>
