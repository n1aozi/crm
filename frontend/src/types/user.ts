export interface SysUser {
  id?: number
  username: string
  realName: string
  phone: string
  email: string
  avatar: string
  status: number
  createTime?: string
  updateTime?: string
}

export interface SysUserWithPassword extends SysUser {
  password: string
  deleted?: number
}
