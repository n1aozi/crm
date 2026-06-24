import request from './request'
import type { FollowRecord } from './customer'

interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
}

export const getFollowRecordsByCustomerId = (customerId: number): Promise<ApiResponse<FollowRecord[]>> => {
  return request.get(`/follow-records/customer/${customerId}`)
}

export const getPendingFollowRecords = (followerId: number): Promise<ApiResponse<FollowRecord[]>> => {
  return request.get('/follow-records/pending', { params: { followerId } })
}

export const createFollowRecord = (data: FollowRecord): Promise<ApiResponse<boolean>> => {
  return request.post('/follow-records', data)
}

export const updateFollowRecord = (id: number, data: FollowRecord): Promise<ApiResponse<boolean>> => {
  return request.put(`/follow-records/${id}`, data)
}

export const deleteFollowRecord = (id: number): Promise<ApiResponse<boolean>> => {
  return request.delete(`/follow-records/${id}`)
}