import request from './request'
import type { Contact } from './customer'

export const getContactsByCustomerId = (customerId: number) => {
  return request.get(`/contacts/customer/${customerId}`)
}

export const createContact = (data: Contact) => {
  return request.post('/contacts', data)
}

export const updateContact = (id: number, data: Contact) => {
  return request.put(`/contacts/${id}`, data)
}

export const deleteContact = (id: number) => {
  return request.delete(`/contacts/${id}`)
}

export const setPrimaryContact = (id: number) => {
  return request.post(`/contacts/${id}/set-primary`)
}