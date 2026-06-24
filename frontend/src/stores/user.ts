import { defineStore } from 'pinia'
import type { MenuItem } from '@/api/menu'

export interface UserInfo {
  id: number
  username: string
  realName: string
  avatar: string
  roles: string[]
  permissions: string[]
}

export const useUserStore = defineStore('user', {
  state: () => ({
    userInfo: null as UserInfo | null,
    menus: [] as MenuItem[],
    verified: false as boolean, // 是否已经过后端验证
  }),

  getters: {
    isLoggedIn: (state) => !!state.userInfo && state.verified,
    userName: (state) => state.userInfo?.username || '',
    permissions: (state) => state.userInfo?.permissions || [],
    hasPermission: (state) => {
      return (permission: string): boolean => {
        const perms = state.userInfo?.permissions || []
        return perms.includes(permission)
      }
    }
  },

  actions: {
    setUserInfo(userInfo: UserInfo) {
      this.userInfo = userInfo
      this.verified = true
      localStorage.setItem('user_info', JSON.stringify(userInfo))
    },

    setMenus(menus: MenuItem[]) {
      // 过滤掉"菜单管理"菜单项（menuCode='menu'）
      const filteredMenus = menus.map(menu => {
        if (menu.children && menu.children.length > 0) {
          menu.children = menu.children.filter(child => child.menuCode !== 'menu')
        }
        return menu
      }).filter(menu => {
        // 如果是"菜单管理"本身，也过滤掉
        return menu.menuCode !== 'menu'
      })
      this.menus = filteredMenus
      localStorage.setItem('user_menus', JSON.stringify(filteredMenus))
    },

    /** 仅从localStorage恢复缓存数据（不标记为已验证），用于刷新时先恢复UI再异步验证 */
    initFromCache() {
      const userInfoStr = localStorage.getItem('user_info')
      if (userInfoStr) {
        try {
          this.userInfo = JSON.parse(userInfoStr)
        } catch (e) {
          console.error('解析用户信息失败', e)
        }
      }
      const menusStr = localStorage.getItem('user_menus')
      if (menusStr) {
        try {
          let menus: MenuItem[] = JSON.parse(menusStr)
          // 过滤掉"菜单管理"菜单项（menuCode='menu'）
          menus = menus.map(menu => {
            if (menu.children && menu.children.length > 0) {
              menu.children = menu.children.filter(child => child.menuCode !== 'menu')
            }
            return menu
          }).filter(menu => menu.menuCode !== 'menu')
          this.menus = menus
        } catch (e) {
          console.error('解析菜单信息失败', e)
        }
      }
      // 注意：不设置 verified=true，仍需后端验证
    },

    logout() {
      this.userInfo = null
      this.menus = []
      this.verified = false
      localStorage.removeItem('user_info')
      localStorage.removeItem('user_menus')
    }
  }
})
