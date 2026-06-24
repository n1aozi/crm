import request from '@/api/request'
import type { MenuItem } from '@/api/menu'

interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
}

export interface Role {
  id: number
  roleCode: string
  roleName: string
  description: string
  status: number
  createTime: string
  updateTime: string
}

export interface RoleDTO {
  id?: number
  roleCode: string
  roleName: string
  description?: string
  status?: number
}

export interface RolePermissionDTO {
  roleId: number
  menuIds: number[]
}

// 查询所有角色
export const getAllRoles = (): Promise<ApiResponse<Role[]>> => {
  return request.get('/system/roles')
}

// 根据ID查询角色
export const getRoleById = (id: number): Promise<ApiResponse<Role>> => {
  return request.get(`/system/roles/${id}`)
}

// 创建角色
export const createRole = (role: RoleDTO): Promise<ApiResponse<Role>> => {
  return request.post('/system/roles', role)
}

// 更新角色
export const updateRole = (id: number, role: RoleDTO): Promise<ApiResponse<Role>> => {
  return request.put(`/system/roles/${id}`, role)
}

// 删除角色
export const deleteRole = (id: number): Promise<ApiResponse<void>> => {
  return request.delete(`/system/roles/${id}`)
}

// 配置角色权限
export const configurePermissions = (data: RolePermissionDTO): Promise<ApiResponse<void>> => {
  return request.post('/system/roles/permissions', data)
}

// 获取角色的菜单ID列表
export const getRoleMenus = (roleId: number): Promise<ApiResponse<number[]>> => {
  return request.get(`/system/roles/${roleId}/menus`)
}

// 获取所有菜单（用于权限配置）
export const getAllMenus = (): Promise<ApiResponse<MenuItem[]>> => {
  return request.get('/system/roles/menus/all')
}

export interface UserRoleDTO {
  userId: number
  roleIds: number[]
}

// 获取用户的角色ID列表
export const getUserRoles = (userId: number): Promise<ApiResponse<number[]>> => {
  return request.get(`/system/roles/users/${userId}/roles`)
}

// 为用户分配角色
export const assignRolesToUser = (data: UserRoleDTO): Promise<ApiResponse<void>> => {
  return request.post('/system/roles/users/assign', data)
}