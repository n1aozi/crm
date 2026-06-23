import request from './request'
import type { FollowRecord } from './customer'

export const getFollowRecordsByCustomerId = (customerId: number) => {
  return request.get(`/follow-records/customer/${customerId}`)
}

export const getPendingFollowRecords = (followerId: number) => {
  return request.get('/follow-records/pending', { params: { followerId } })
}

export const createFollowRecord = (data: FollowRecord) => {
  return request.post('/follow-records', data)
}

export const updateFollowRecord = (id: number, data: FollowRecord) => {
  return request.put(`/follow-records/${id}`, data)
}

export const deleteFollowRecord = (id: number) => {
  return request.delete(`/follow-records/${id}`)
}