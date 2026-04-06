import request from '@/service/request'
import { API_ADMIN_DISCOUNTS_VOUCHER } from '@/constants/url'
import type { DefaultResponse } from '@/typings/api/api.common'
import { toLocalDateTimePayload, toTimestampValue } from '@/utils'

export type VoucherType = 'PERCENTAGE' | 'FIXED_AMOUNT'
export type VoucherTargetType = 'INDIVIDUAL' | 'ALL_CUSTOMERS'
export type VoucherEntityStatus = 'ACTIVE' | 'INACTIVE'

interface PageablePayload<T> {
  data?: T[]
  totalPages?: number
  currentPage?: number
  totalElements?: number
}

interface VoucherResponseRaw {
  id?: string
  code?: string
  name?: string
  typeVoucher?: VoucherType
  targetType?: VoucherTargetType
  discountValue?: number | string | null
  maxValue?: number | string | null
  assignedCustomerCount?: number | null
  usedCustomerCount?: number | null
  startDate?: string | number | null
  endDate?: string | number | null
  note?: string | null
  status?: VoucherEntityStatus | null
  createdDate?: number | null
}

interface VoucherCustomerRaw {
  id?: string
  customerId?: string
  customerCode?: string
  customerName?: string
  customerPhone?: string
  customerEmail?: string
  customerStatus?: number | string | null
}

export interface ADVoucherQuery {
  page?: number
  size?: number
  q?: string
  typeVoucher?: VoucherType | null
  targetType?: VoucherTargetType | null
  period?: string | null
  startDate?: string | number | null
  endDate?: string | number | null
}

export interface ADVoucherResponse {
  id?: string
  code: string
  name: string
  typeVoucher: VoucherType
  targetType: VoucherTargetType
  discountValue: number | null
  maxValue: number | null
  assignedCustomerCount: number
  usedCustomerCount: number
  startDate: number | null
  endDate: number | null
  note: string | null
  status: VoucherEntityStatus
  createdDate: number | null
}

export interface ADVoucherUpsertPayload {
  name: string
  startDate: string | number | null
  endDate: string | number | null
  typeVoucher: VoucherType
  discountValue: number
  maxValue?: number | null
  targetType: VoucherTargetType
  note?: string | null
  customerIds?: string[]
}

export interface VoucherCustomerOption {
  id: string
  customerCode: string
  customerName: string
  customerPhone: string
  customerEmail: string
  customerStatus?: number | string | null
}

function toNumberValue(value: number | string | null | undefined) {
  if (value === null || value === undefined || value === '')
    return null

  const parsed = Number(value)
  return Number.isNaN(parsed) ? null : parsed
}

function mapVoucher(raw: VoucherResponseRaw): ADVoucherResponse {
  return {
    id: raw.id,
    code: raw.code || '',
    name: raw.name || '',
    typeVoucher: raw.typeVoucher || 'PERCENTAGE',
    targetType: raw.targetType || 'ALL_CUSTOMERS',
    discountValue: toNumberValue(raw.discountValue),
    maxValue: toNumberValue(raw.maxValue),
    assignedCustomerCount: Number(raw.assignedCustomerCount || 0),
    usedCustomerCount: Number(raw.usedCustomerCount || 0),
    startDate: toTimestampValue(raw.startDate),
    endDate: toTimestampValue(raw.endDate),
    note: raw.note || null,
    status: raw.status || 'ACTIVE',
    createdDate: raw.createdDate || null,
  }
}

function normalizeVoucherPayload(payload: ADVoucherUpsertPayload) {
  return {
    name: payload.name,
    startDate: toLocalDateTimePayload(payload.startDate),
    endDate: toLocalDateTimePayload(payload.endDate),
    typeVoucher: payload.typeVoucher,
    discountValue: payload.discountValue,
    maxValue: payload.typeVoucher === 'PERCENTAGE' ? payload.maxValue ?? null : null,
    targetType: payload.targetType,
    note: payload.note || null,
    customerIds: payload.targetType === 'INDIVIDUAL' ? payload.customerIds || [] : [],
  }
}

function resolvePagePayload<T>(payload: PageablePayload<T> | null | undefined) {
  const items = Array.isArray(payload?.data) ? payload.data : []

  return {
    items,
    totalItems: Number(payload?.totalElements || 0),
    totalPages: Number(payload?.totalPages || 0),
    currentPage: Number(payload?.currentPage || 0) + 1,
  }
}

function mapVoucherCustomer(raw: VoucherCustomerRaw): VoucherCustomerOption | null {
  const id = raw.id || raw.customerId
  if (!id)
    return null

  return {
    id,
    customerCode: raw.customerCode || '',
    customerName: raw.customerName || 'Khach hang',
    customerPhone: raw.customerPhone || '',
    customerEmail: raw.customerEmail || '',
    customerStatus: raw.customerStatus ?? null,
  }
}

export async function getVouchers(params: ADVoucherQuery = {}) {
  const query = {
    page: params.page || 1,
    size: params.size || 10,
    q: params.q || undefined,
    typeVoucher: params.typeVoucher || undefined,
    targetType: params.targetType || undefined,
    period: params.period || undefined,
    startDate: toLocalDateTimePayload(params.startDate),
    endDate: toLocalDateTimePayload(params.endDate),
  }

  const res = await request.get<DefaultResponse<PageablePayload<VoucherResponseRaw>>>(API_ADMIN_DISCOUNTS_VOUCHER, {
    params: query,
  })

  const page = resolvePagePayload(res.data.data)

  return {
    ...page,
    items: page.items.map(mapVoucher),
  }
}

export async function getVoucherById(id: string) {
  const res = await request.get<DefaultResponse<VoucherResponseRaw>>(`${API_ADMIN_DISCOUNTS_VOUCHER}/${id}`)
  return mapVoucher(res.data.data)
}

export async function createVoucher(data: ADVoucherUpsertPayload) {
  const res = await request.post<DefaultResponse<any>>(API_ADMIN_DISCOUNTS_VOUCHER, normalizeVoucherPayload(data))
  return res.data
}

export async function updateVoucher(id: string, data: ADVoucherUpsertPayload) {
  const res = await request.put<DefaultResponse<any>>(`${API_ADMIN_DISCOUNTS_VOUCHER}/${id}`, normalizeVoucherPayload(data))
  return res.data
}

export async function deleteVoucher(id: string) {
  const res = await request.delete<DefaultResponse<any>>(`${API_ADMIN_DISCOUNTS_VOUCHER}/${id}`)
  return res.data
}

export async function changeStatusVoucher(id: string) {
  const res = await request.patch<DefaultResponse<any>>(`${API_ADMIN_DISCOUNTS_VOUCHER}/${id}/status`)
  return res.data
}

export async function updateVoucherToStart(id: string) {
  const res = await request.patch<DefaultResponse<any>>(`${API_ADMIN_DISCOUNTS_VOUCHER}/${id}/start`)
  return res.data
}

export async function updateVoucherToEnd(id: string) {
  const res = await request.patch<DefaultResponse<any>>(`${API_ADMIN_DISCOUNTS_VOUCHER}/${id}/end`)
  return res.data
}

export async function getVoucherCustomers(voucherId: string, onlyUsed = false) {
  const res = await request.get<DefaultResponse<PageablePayload<VoucherCustomerRaw>>>(
    `${API_ADMIN_DISCOUNTS_VOUCHER}/${voucherId}/customers`,
    {
      params: {
        onlyUsed,
        page: 1,
        size: 200,
      },
    },
  )

  const page = resolvePagePayload(res.data.data)
  return page.items.map(mapVoucherCustomer).filter(Boolean) as VoucherCustomerOption[]
}
