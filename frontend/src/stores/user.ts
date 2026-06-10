import { defineStore } from 'pinia'

interface UserInfo {
  id: number
  username: string
  realName: string
  avatar: string
}

export const useUserStore = defineStore('user', {
  state: () => ({
    userInfo: null as UserInfo | null,
    token: ''
  }),
  
  getters: {
    isLoggedIn: (state) => !!state.token,
    userName: (state) => state.userInfo?.username || ''
  },
  
  actions: {
    setUserInfo(userInfo: UserInfo) {
      this.userInfo = userInfo
    },
    
    setToken(token: string) {
      this.token = token
    },
    
    logout() {
      this.userInfo = null
      this.token = ''
    }
  }
})