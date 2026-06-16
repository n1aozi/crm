import request from '@/api/request'

export interface LoginRequest {
  username: string
  password: string
}

export interface RegisterRequest {
  username: string
  password: string
  realName?: string
  phone?: string
  email?: string
}

export interface LoginResponse {
  accessToken: string
  refreshToken: string
  userId: number
  username: string
  realName: string
  roles: string[]
  permissions: string[]
}

export interface SysUser {
  id: number
  username: string
  realName: string
  phone: string
  email: string
  avatar: string
  status: number
  createTime: string
  updateTime: string
}

interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
}

// 用户登录
export const login = (data: LoginRequest): Promise<ApiResponse<LoginResponse>> => {
  return request.post('/v1/auth/login', data)
}

// 用户注册
export const register = (data: RegisterRequest): Promise<ApiResponse<void>> => {
  return request.post('/v1/auth/register', data)
}

// 刷新Token
export const refreshToken = (refreshToken: string): Promise<ApiResponse<LoginResponse>> => {
  return request.post('/v1/auth/refresh', null, { params: { refreshToken } })
}

// 用户登出
export const logoutApi = (): Promise<ApiResponse<void>> => {
  return request.post('/v1/auth/logout')
}

// 获取当前用户信息
export const getCurrentUser = (): Promise<ApiResponse<SysUser>> => {
  return request.get('/v1/auth/me')
}
