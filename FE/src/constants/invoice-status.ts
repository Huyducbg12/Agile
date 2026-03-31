export type InvoiceStatusCode =
  | 'ALL'
  | 'PENDING_CONFIRM'
  | 'CONFIRMED'
  | 'WAITING_SHIPPING'
  | 'DELIVERING'
  | 'COMPLETED'
  | 'CANCELLED'
  | 'DRAFT'
  | 'PENDING'
  | 'WAITING'
  | 'PAID'

export const INVOICE_STATUS_LABELS: Record<InvoiceStatusCode, string> = {
  ALL: 'Tất cả',
  PENDING_CONFIRM: 'Chờ xác nhận',
  CONFIRMED: 'Đã xác nhận',
  WAITING_SHIPPING: 'Chờ giao',
  DELIVERING: 'Đang giao',
  COMPLETED: 'Hoàn thành',
  CANCELLED: 'Đã hủy',
  DRAFT: 'Hóa đơn chờ',
  PENDING: 'Hóa đơn chờ',
  WAITING: 'Hóa đơn chờ',
  PAID: 'Hoàn thành',
}

export const INVOICE_STATUS_TYPES: Record<InvoiceStatusCode, 'default' | 'primary' | 'info' | 'success' | 'warning' | 'error'> = {
  ALL: 'default',
  PENDING_CONFIRM: 'warning',
  CONFIRMED: 'info',
  WAITING_SHIPPING: 'default',
  DELIVERING: 'primary',
  COMPLETED: 'success',
  CANCELLED: 'error',
  DRAFT: 'warning',
  PENDING: 'warning',
  WAITING: 'warning',
  PAID: 'success',
}

export function normalizeInvoiceStatusCode(value?: string | null): InvoiceStatusCode {
  const normalized = String(value || '').trim().toUpperCase()
  if (!normalized) {
    return 'DRAFT'
  }

  if (normalized in INVOICE_STATUS_LABELS) {
    return normalized as InvoiceStatusCode
  }

  switch (normalized) {
    case 'CHO_XAC_NHAN':
      return 'PENDING_CONFIRM'
    case 'DA_XAC_NHAN':
      return 'CONFIRMED'
    case 'CHO_GIAO':
      return 'WAITING_SHIPPING'
    case 'DANG_GIAO':
      return 'DELIVERING'
    case 'HOAN_THANH':
      return 'COMPLETED'
    case 'DA_HUY':
      return 'CANCELLED'
    case 'CANCEL':
      return 'CANCELLED'
    case 'NHAP':
    case 'DRAFT_INVOICE':
      return 'DRAFT'
    default:
      return 'DRAFT'
  }
}

export function getInvoiceStatusLabel(value?: string | null) {
  const code = normalizeInvoiceStatusCode(value)
  return INVOICE_STATUS_LABELS[code]
}

export function getInvoiceStatusType(value?: string | null) {
  const code = normalizeInvoiceStatusCode(value)
  return INVOICE_STATUS_TYPES[code]
}
