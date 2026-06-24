import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getCurrentUser } from '@/api/auth'
import { getUserMenus } from '@/api/menu'
import type { MenuItem } from '@/api/menu'

const Layout = () => import('@/views/Home.vue')

const routes: RouteRecordRaw[] = [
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
  },
  {
    path: '/customers/detail/:id',
    name: 'CustomerDetail',
    component: () => import('@/views/customer/detail.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

const modules = import.meta.glob('@/views/**/*.vue')

const menuToRoutes = (menus: MenuItem[]): RouteRecordRaw[] => {
  const result: RouteRecordRaw[] = []
  const processMenu = (menu: MenuItem) => {
    if (menu.menuType === 3) return
    
    // 无组件的目录型菜单不生成路由，直接递归处理其子菜单
    if (!menu.component && menu.children && menu.children.length > 0) {
      menu.children.forEach(child => processMenu(child))
      return
    }
    
    const route: RouteRecordRaw = {
      path: menu.path,
      name: menu.menuCode,
      component: menu.component 
        ? modules[`/src/views/${menu.component}.vue`] || Layout
        : Layout
    }
    result.push(route)
  }
  
  menus.forEach(menu => processMenu(menu))
  return result
}

let hasAddedDynamicRoutes = false

router.beforeEach(async (to, _from, next) => {
  const userStore = useUserStore()

  // 公开页面直接放行
  if (to.meta.public) {
    next()
    return
  }

  // 如果localStorage有缓存数据，先恢复到store（UI可先展示，但verified=false）
  if (!userStore.userInfo && localStorage.getItem('user_info')) {
    userStore.initFromCache()
  }

  // 未登录 → 跳转登录页
  if (!userStore.isLoggedIn) {
    // 有缓存但未验证（说明是刷新页面），需要调后端验证token
    if (userStore.userInfo && !userStore.verified) {
      try {
        const res = await getCurrentUser()
        if (res.code === 200 && res.data) {
          // token有效，标记为已验证
          userStore.setUserInfo({
            id: res.data.id as number,
            username: res.data.username,
            realName: res.data.realName,
            avatar: res.data.avatar,
            roles: [],
            permissions: []
          })
        } else {
          throw new Error('用户信息异常')
        }
      } catch (error) {
        console.error('Token已失效，需要重新登录', error)
        userStore.logout()
        next('/login')
        return
      }
    } else {
      next('/login')
      return
    }
  }

  if (!hasAddedDynamicRoutes && userStore.isLoggedIn) {
    try {
      if (userStore.menus.length === 0) {
        const menuRes = await getUserMenus()
        if (menuRes.code === 200) {
          userStore.setMenus(menuRes.data)
        }
      }
      
      const dynamicRoutes = menuToRoutes(userStore.menus)
      dynamicRoutes.forEach(route => {
        try {
          router.addRoute(route)
        } catch (e) {
          console.log('路由已存在:', route.path)
        }
      })
      hasAddedDynamicRoutes = true
      next({ ...to, replace: true })
      return
    } catch (error) {
      console.error('加载动态路由失败', error)
    }
  }

  next()
})

export default router