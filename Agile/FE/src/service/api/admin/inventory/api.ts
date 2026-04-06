import request from '@/service/request'
import { API_ADMIN_INVENTORY } from '@/constants/url'
import type { DefaultResponse } from '@/typings/api/api.common'

export interface InventoryItem {
  id: string
  productCode: string
  productName: string
  productDetailCode: string
  image?: string
  colorName?: string
  ramName?: string
  storageName?: string
  cpuName?: string
  gpuName?: string
  price: number
  quantity: number
  status: number
  lastModifiedDate?: number
}

export interface InventoryHistoryItem {
  id: string
  historyCode: string
  productDetailId: string
  productDetailCode: string
  productName: string
  changeType: string
  beforeQuantity: number
  changeQuantity: number
  afterQuantity: number
  reason: string
  referenceCode?: string
  note?: string
  actorName?: string
  actionTime: string
}

interface PageablePayload<T> {
  data: T[]
  totalPages: number
  currentPage: number
  totalElements: number
}

export interface InventoryQuery {
  page?: number
  size?: number
  keyword?: string
  productId?: string
  status?: number | null
  lowStockOnly?: number | null
  lowStockThreshold?: number
}

export interface InventoryTransactionPayload {
  productDetailId: string
  expectedCurrentQuantity: number
  quantity: number
  reason: string
  referenceCode?: string
  note?: string
}

export async function getInventoryPage(params: InventoryQuery) {
  const res = await request.get<DefaultResponse<PageablePayload<InventoryItem>>>(API_ADMIN_INVENTORY, { params })
  return res.data.data
}

export async function getInventoryHistory(params: Record<string, any>) {
  const res = await request.get<DefaultResponse<PageablePayload<InventoryHistoryItem>>>(`${API_ADMIN_INVENTORY}/history`, { params })
  return res.data.data
}

export async function importStock(payload: InventoryTransactionPayload) {
  const res = await request.post<DefaultResponse<any>>(`${API_ADMIN_INVENTORY}/import`, payload)
  return res.data
}

export async function exportStock(payload: InventoryTransactionPayload) {
  const res = await request.post<DefaultResponse<any>>(`${API_ADMIN_INVENTORY}/export`, payload)
  return res.data
}

export async function adjustStock(payload: InventoryTransactionPayload) {
  const res = await request.post<DefaultResponse<any>>(`${API_ADMIN_INVENTORY}/adjust`, payload)
  return res.data
}
