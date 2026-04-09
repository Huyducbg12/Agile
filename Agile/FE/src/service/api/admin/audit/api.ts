import request from '@/service/request'
import { API_ADMIN_AUDIT_LOG } from '@/constants/url'
import type { DefaultResponse } from '@/typings/api/api.common'

export interface AuditLogItem {
  id: string
  actorUsername: string
  actorRole: string
  actionName: string
  httpMethod: string
  endpoint: string
  statusCode: number
  note?: string
  ipAddress?: string
  actionAt: string
}

interface PageablePayload<T> {
  data: T[]
  totalPages: number
  currentPage: number
  totalElements: number
}

export async function getAuditLogs(params: Record<string, any>) {
  const res = await request.get<DefaultResponse<PageablePayload<AuditLogItem>>>(API_ADMIN_AUDIT_LOG, { params })
  return res.data.data
}
