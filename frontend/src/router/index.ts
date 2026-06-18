import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getCurrentUser } from '@/api/auth'

const routes = [
  {
    path: '/',
    redirect: '/home'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { public: true }
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('@/views/Home.vue')
  },
  {
    path: '/users',
    name: 'Users',
    component: () => import('@/views/Users.vue')
  },
  {
    path: '/statistics/sales',
    name: 'SalesReport',
    component: () => import('@/views/statistics/SalesReport.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach(async (to, _from, next) => {
  const userStore = useUserStore()

  // 初始化存储（从localStorage读取用户信息）
  if (!userStore.userInfo && localStorage.getItem('user_info')) {
    userStore.initFromStorage()
  }

  // 公开页面直接放行
  if (to.meta.public) {
    next()
    return
  }

  // 未登录跳转到登录页
  if (!userStore.isLoggedIn) {
    next('/login')
    return
  }

  // 已登录但没有用户信息，尝试获取
  if (userStore.isLoggedIn && !userStore.userInfo) {
    try {
      const res = await getCurrentUser()
      if (res.code === 200 && res.data) {
        userStore.setUserInfo({
          id: res.data.id,
          username: res.data.username,
          realName: res.data.realName,
          avatar: res.data.avatar,
          roles: [],
          permissions: []
        })
      }
    } catch (error) {
      console.error('获取用户信息失败', error)
      // 获取用户信息失败，可能token已过期，跳转到登录页
      userStore.logout()
      next('/login')
      return
    }
  }

  next()
})

export default router
