import request from './request'
import type { Contact } from './customer'

interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
}

export const getContactsByCustomerId = (customerId: number): Promise<ApiResponse<Contact[]>> => {
  return request.get(`/contacts/customer/${customerId}`)
}

export const createContact = (data: Contact): Promise<ApiResponse<boolean>> => {
  return request.post('/contacts', data)
}

export const updateContact = (id: number, data: Contact): Promise<ApiResponse<boolean>> => {
  return request.put(`/contacts/${id}`, data)
}

export const deleteContact = (id: number): Promise<ApiResponse<boolean>> => {
  return request.delete(`/contacts/${id}`)
}

export const setPrimaryContact = (id: number): Promise<ApiResponse<boolean>> => {
  return request.post(`/contacts/${id}/set-primary`)
}