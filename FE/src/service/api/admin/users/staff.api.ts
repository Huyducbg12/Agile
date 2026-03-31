import request from '@/service/request'
import { API_ADMIN_STAFF } from '@/constants/url'
import type { DefaultResponse } from '@/typings/api/api.common'

export interface ParamGetStaff {
  page?: number
  size?: number
  key?: string
  name?: string
  role?: string
  status?: number | null
  orderBy?: string
  sortBy?: string
}

export interface StaffResponse {
  id: string
  code?: string
  fullName: string
  role: string
  gender?: string
  email: string
  phone: string
  status: 'ACTIVE' | 'INACTIVE'
  hometown?: string
  avatarUrl?: string
  birthday?: string
  citizenIdentifyCard?: string
  provinceCity?: string
  ward?: string
  detailAddress?: string
}

export interface CreateStaffRequest {
  fullName: string
  role: string
  citizenIdentifyCard: string
  birthday?: string
  hometown?: string
  gender?: string
  email: string
  phone: string
  avatarUrl?: string
  provinceCity?: string
  ward?: string
  detailAddress?: string
}

export interface ResetStaffPasswordResponse {
  staffId: string
  username: string
  temporaryPassword: string
}

interface PageablePayload<T> {
  data: T[]
  totalPages: number
  currentPage: number
  totalElements: number
}

export async function getAllStaff(params: ParamGetStaff) {
  const res = await request.get<DefaultResponse<PageablePayload<StaffResponse>>>(API_ADMIN_STAFF, { params })

  return {
    items: res.data.data.data || [],
    totalItems: res.data.data.totalElements || 0,
    totalPages: res.data.data.totalPages || 0,
    currentPage: res.data.data.currentPage || 1,
  }
}

export async function createStaff(data: CreateStaffRequest) {
  const res = await request.post<DefaultResponse<StaffResponse>>(`${API_ADMIN_STAFF}/add`, data)
  return res.data.data
}

export async function updateStaff(id: string, data: CreateStaffRequest) {
  const res = await request.put<DefaultResponse<StaffResponse>>(`${API_ADMIN_STAFF}/${id}`, data)
  return res.data.data
}

export async function updateStaffStatus(id: string) {
  const res = await request.patch<DefaultResponse<void>>(`${API_ADMIN_STAFF}/${id}/status`)
  return res.data.data
}

export async function getStaffById(id: string) {
  const res = await request.get<DefaultResponse<StaffResponse>>(`${API_ADMIN_STAFF}/${id}`)
  return res.data.data
}

export async function resetStaffPassword(id: string) {
  const res = await request.post<DefaultResponse<ResetStaffPasswordResponse>>(`${API_ADMIN_STAFF}/${id}/reset-password`)
  return res.data.data
}
