import request from '@/api/request'

interface SysUser {
  id?: number
  username: string
  password: string
  realName: string
  phone: string
  email: string
  avatar: string
  status: number
  createTime?: string
  updateTime?: string
  deleted?: number
}

interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
}

// 根据ID查询用户
export const getUserById = (id: number): Promise<ApiResponse<SysUser>> => {
  return request.get(`/sysUsers/get/${id}`)
}

// 查询所有用户
export const getAllUsers = (): Promise<ApiResponse<SysUser[]>> => {
  return request.get('/sysUsers')
}

// 分页查询用户
export const getUsersByPage = (params: {
  current: number
  size: number
  username?: string
  phone?: string
}): Promise<ApiResponse<{ records: SysUser[]; total: number }>> => {
  return request.get('/sysUsers/page', { params })
}

// 新增用户
export const insertUser = (user: SysUser): Promise<ApiResponse<boolean>> => {
  return request.post('/sysUsers/insert', user)
}

// 更新用户
export const updateUser = (id: number, user: SysUser): Promise<ApiResponse<boolean>> => {
  return request.put(`/sysUsers/update/${id}`, user)
}

// 删除用户
export const deleteUser = (id: number): Promise<ApiResponse<boolean>> => {
  return request.delete(`/sysUsers/delete/${id}`)
}