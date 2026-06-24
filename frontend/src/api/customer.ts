import request from './request'

export interface Customer {
  id?: number
  customerName: string
  industry?: string
  source?: string
  level?: number
  region?: string
  status?: number
  score?: number
  ownerId?: number
  ownerName?: string
  intoPoolTime?: string
  remark?: string
  createTime?: string
  updateTime?: string
  deleted?: number
}

export interface CustomerDetailVO extends Customer {
  contacts?: Contact[]
  followRecords?: FollowRecord[]
  tags?: string[]
}

export interface Contact {
  id?: number
  customerId?: number
  customerName?: string
  contactName: string
  phone?: string
  email?: string
  position?: string
  isPrimary?: number
  createTime?: string
}

export interface FollowRecord {
  id?: number
  customerId?: number
  customerName?: string
  contactName?: string
  followWay?: string
  content?: string
  nextPlan?: string
  followTime?: string
  nextFollowTime?: string
  followerId?: number
  followerName?: string
  createTime?: string
}

export interface CustomerQuery {
  customerName?: string
  industry?: string
  source?: string
  level?: number
  region?: string
  status?: number
  ownerId?: number
}

interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
}

export const getCustomerPage = (params: { current: number; size: number } & CustomerQuery): Promise<ApiResponse<{ records: Customer[]; total: number }>> => {
  return request.get('/customers/page', { params })
}

export const getCustomerDetail = (id: number): Promise<ApiResponse<CustomerDetailVO>> => {
  return request.get(`/customers/${id}`)
}

export const createCustomer = (data: Customer): Promise<ApiResponse<boolean>> => {
  return request.post('/customers', data)
}

export const updateCustomer = (id: number, data: Customer): Promise<ApiResponse<boolean>> => {
  return request.put(`/customers/${id}`, data)
}

export const deleteCustomer = (id: number): Promise<ApiResponse<boolean>> => {
  return request.delete(`/customers/${id}`)
}

export const assignOwner = (id: number, ownerId: number): Promise<ApiResponse<boolean>> => {
  return request.post(`/customers/${id}/assign`, {}, { params: { ownerId } })
}

export const transferCustomer = (id: number, newOwnerId: number): Promise<ApiResponse<boolean>> => {
  return request.post(`/customers/${id}/transfer`, {}, { params: { newOwnerId } })
}

export const toPool = (id: number): Promise<ApiResponse<boolean>> => {
  return request.post(`/customers/${id}/to-pool`)
}

export const claimCustomer = (customerId: number, ownerId: number): Promise<ApiResponse<boolean>> => {
  return request.post('/customers/claim', {}, { params: { customerId, ownerId } })
}

export const getPoolCustomers = (params: { current: number; size: number } & CustomerQuery): Promise<ApiResponse<{ records: Customer[]; total: number }>> => {
  return request.get('/customers/pool/page', { params })
}

// 获取所有客户列表（用于下拉选择）
export const getAllCustomers = (): Promise<ApiResponse<Customer[]>> => {
  return request.get('/customers/list')
}