import request from '@/service/request'
import { API_ADMIN_CUSTOMERS, API_ADMIN_MEDIA } from '@/constants/url'
import type { DefaultResponse } from '@/typings/api/api.common'

export interface Customer {
  id?: string
  customerCode?: string
  customerName: string
  customerPhone: string
  customerEmail?: string
  customerAvatar?: string
  customerIdAccount?: string
  customerDescription?: string
  customerStatus?: number
  customerGender: string
  customerBirthday: string
  customerCreatedDate?: string
}

export interface CustomerFilterParams {
  page?: number
  size?: number
  keyword?: string
  customerGender?: string | null
  customerStatus?: number | null
  orderBy?: string
  sortBy?: string
}

export interface CustomerResetPasswordResponse {
  customerId: string
  username: string
  temporaryPassword: string
}

interface PageablePayload<T> {
  data: T[]
  totalPages: number
  currentPage: number
  totalElements: number
}

export async function getCustomers(params: CustomerFilterParams = {}) {
  return request.get<DefaultResponse<PageablePayload<Customer>>>(API_ADMIN_CUSTOMERS, { params })
}

export async function getCustomerById(id: string) {
  return request.get<DefaultResponse<Customer>>(`${API_ADMIN_CUSTOMERS}/${id}`)
}

export async function createCustomer(customer: Customer) {
  return request.post<DefaultResponse<Customer>>(API_ADMIN_CUSTOMERS, customer)
}

export async function updateCustomer(id: string, customer: Customer) {
  return request.put<DefaultResponse<Customer>>(`${API_ADMIN_CUSTOMERS}/${id}`, customer)
}

export async function deleteCustomer(id: string) {
  return request.delete<DefaultResponse<void>>(`${API_ADMIN_CUSTOMERS}/${id}`)
}

export async function resetCustomerPassword(id: string) {
  const response = await request.post<DefaultResponse<CustomerResetPasswordResponse>>(`${API_ADMIN_CUSTOMERS}/${id}/reset-password`)
  return response.data.data
}

export async function uploadAvatar(file: File): Promise<{ url: string }> {
  const formData = new FormData()
  formData.append('file', file)

  const response = await request.post<DefaultResponse<{ url: string }>>(
    `${API_ADMIN_MEDIA}/upload`,
    formData,
    {
      headers: { 'Content-Type': 'multipart/form-data' },
    },
  )

  return { url: response.data.data.url }
}
