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

export const getCustomerPage = (params: { current: number; size: number } & CustomerQuery) => {
  return request.get('/customers/page', { params })
}

export const getCustomerDetail = (id: number) => {
  return request.get(`/customers/${id}`)
}

export const createCustomer = (data: Customer) => {
  return request.post('/customers', data)
}

export const updateCustomer = (id: number, data: Customer) => {
  return request.put(`/customers/${id}`, data)
}

export const deleteCustomer = (id: number) => {
  return request.delete(`/customers/${id}`)
}

export const assignOwner = (id: number, ownerId: number) => {
  return request.post(`/customers/${id}/assign`, {}, { params: { ownerId } })
}

export const transferCustomer = (id: number, newOwnerId: number) => {
  return request.post(`/customers/${id}/transfer`, {}, { params: { newOwnerId } })
}

export const toPool = (id: number) => {
  return request.post(`/customers/${id}/to-pool`)
}

export const claimCustomer = (customerId: number, ownerId: number) => {
  return request.post('/customers/claim', {}, { params: { customerId, ownerId } })
}

export const getPoolCustomers = (params: { current: number; size: number } & CustomerQuery) => {
  return request.get('/customers/pool/page', { params })
}