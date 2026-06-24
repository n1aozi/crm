import request from '@/api/request'

export interface MenuItem {
  id: number
  parentId: number
  menuName: string
  menuCode: string
  path: string
  component?: string
  icon?: string
  menuType: number
  sortOrder: number
  children?: MenuItem[]
}

interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
}

export const getUserMenus = (): Promise<ApiResponse<MenuItem[]>> => {
  return request.get('/v1/auth/menus')
}
