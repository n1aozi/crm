import { defineStore } from 'pinia'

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
    // 移除 token 和 refreshToken 状态，Cookie会自动管理
  }),

  getters: {
    isLoggedIn: (state) => !!state.userInfo,
    userName: (state) => state.userInfo?.username || ''
  },

  actions: {
    setUserInfo(userInfo: UserInfo) {
      this.userInfo = userInfo
      // 只存储用户信息，不存储token
      localStorage.setItem('user_info', JSON.stringify(userInfo))
    },

    initFromStorage() {
      const userInfoStr = localStorage.getItem('user_info')
      if (userInfoStr) {
        try {
          this.userInfo = JSON.parse(userInfoStr)
        } catch (e) {
          console.error('解析用户信息失败', e)
        }
      }
    },

    logout() {
      this.userInfo = null
      // 只清除用户信息，Cookie由后端管理
      localStorage.removeItem('user_info')
    }
  }
})
