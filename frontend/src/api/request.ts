import axios from 'axios'
import type { AxiosInstance, InternalAxiosRequestConfig, AxiosResponse } from 'axios'
import { useUserStore } from '@/stores/user'
import { refreshToken } from './auth'
import router from '@/router'

interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
}

const request: AxiosInstance = axios.create({
  baseURL: '/api',
  timeout: 10000,
  withCredentials: true // 自动携带Cookie
})

// 是否正在刷新token
let isRefreshing = false
// 等待token刷新的请求队列
let refreshSubscribers: Array<() => void> = []

// 订阅token刷新
function subscribeTokenRefresh(callback: () => void) {
  refreshSubscribers.push(callback)
}

// 通知所有订阅者token已刷新
function onTokenRefreshed() {
  refreshSubscribers.forEach((callback) => callback())
  refreshSubscribers = []
}

// 请求拦截器
request.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    // Cookie会自动携带，无需手动添加Authorization头
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  (response: AxiosResponse<ApiResponse>) => {
    return response.data as any
  },
  async (error) => {
    const originalRequest = error.config as InternalAxiosRequestConfig & { _retry?: boolean }

    if (error.response?.status === 401 && !originalRequest._retry) {
      const userStore = useUserStore()

      if (isRefreshing) {
        // 等待token刷新完成后重试
        return new Promise((resolve) => {
          subscribeTokenRefresh(() => {
            resolve(request(originalRequest))
          })
        })
      }

      originalRequest._retry = true
      isRefreshing = true

      try {
        // 调用刷新token接口（Cookie会自动携带refresh_token）
        const res = await refreshToken()
        if (res.code === 200) {
          // 更新用户信息
          userStore.setUserInfo({
            id: res.data.userId,
            username: res.data.username,
            realName: res.data.realName,
            avatar: '',
            roles: res.data.roles,
            permissions: res.data.permissions
          })
          onTokenRefreshed()
          return request(originalRequest)
        }
      } catch (refreshError) {
        userStore.logout()
        router.push('/login')
        return Promise.reject(refreshError)
      } finally {
        isRefreshing = false
      }
    }

    return Promise.reject(error)
  }
)

export default request
