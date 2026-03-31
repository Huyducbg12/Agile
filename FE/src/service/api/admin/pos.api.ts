import request from '@/service/request'
import { PREFIX_API_BAN_HANG_ADMIN } from '@/constants/url'
import type { DefaultResponse } from '@/typings/api/api.common'

export interface PosInvoiceSummary {
  id: string
  maHoaDon: string
  loaiDon: string
  maNhanVien?: string | null
  tenNhanVien?: string | null
  maKhachHang?: string | null
  tenKhachHang?: string | null
  tongTien?: number | null
  tongTienSauGiam?: number | null
  phiVanChuyen?: number | null
  orderStatus: string
  createdDate?: number | null
}

export interface PosCartItem {
  id: string
  maHoaDonChiTiet?: string | null
  sanPhamChiTietId: string
  maSanPhamChiTiet?: string | null
  tenSanPham: string
  tenThuongHieu?: string | null
  tenMauSac?: string | null
  tenRam?: string | null
  tenOCung?: string | null
  tenCpu?: string | null
  duongDanAnh?: string | null
  soLuong: number
  soLuongTon?: number | null
  gia: number
  tongTien: number
}

export interface PosInvoiceDetail {
  id: string
  maHoaDon: string
  loaiDon: string
  orderStatus: string
  nhanVienId?: string | null
  maNhanVien?: string | null
  tenNhanVien?: string | null
  khachHangId?: string | null
  maKhachHang?: string | null
  tenKhachHang?: string | null
  phieuGiamGiaId?: string | null
  maPhieuGiamGia?: string | null
  tenPhieuGiamGia?: string | null
  hinhThucVanChuyenId?: string | null
  tenHinhThucVanChuyen?: string | null
  tongTienHang: number
  phiVanChuyen: number
  giaTriGiamVoucher: number
  tongTienThanhToan: number
  tenNguoiNhan?: string | null
  diaChiNguoiNhan?: string | null
  soDienThoaiNguoiNhan?: string | null
  ghiChu?: string | null
  createdDate?: number | null
  ngayThanhToan?: string | null
  soLuongSanPham: number
  items: PosCartItem[]
}

export interface PosProduct {
  id: string
  ma: string
  maSanPham?: string | null
  tenSanPham: string
  tenThuongHieu?: string | null
  tenMauSac?: string | null
  tenRam?: string | null
  tenOCung?: string | null
  tenCpu?: string | null
  duongDanAnh?: string | null
  giaBan: number
  giaHienTai: number
  soLuong: number
}

export interface PosVoucher {
  id: string
  maPhieuGiamGia: string
  tenPhieu: string
  loaiPhieu?: string | null
  giaTriGiam?: number | null
  giamToiDa?: number | null
  giaTriDuKienGiam?: number | null
  ngayBatDau?: string | null
  ngayKetThuc?: string | null
  caNhan?: boolean | null
}

export interface PosPage<T> {
  data: T[]
  totalPages: number
  currentPage: number
  totalElements: number
}

export interface PosProductQuery {
  page?: number
  size?: number
  keyword?: string
  onlyAvailable?: boolean
}

export interface PosCreateInvoiceRequest {
  nhanVienId?: string
  loaiDon?: string
  ghiChu?: string
}

export interface PosAddItemRequest {
  sanPhamChiTietId: string
  soLuong: number
}

export interface PosUpdateItemRequest {
  soLuong: number
}

export interface PosAssignCustomerRequest {
  khachHangId: string
}

export interface PosApplyVoucherRequest {
  phieuGiamGiaId: string
}

export interface PosCheckoutRequest {
  khachHangId?: string
  phieuGiamGiaId?: string
  hinhThucVanChuyenId?: string
  loaiDon?: string
  phiVanChuyen?: number
  tenNguoiNhan?: string
  diaChiNguoiNhan?: string
  soDienThoaiNguoiNhan?: string
  ghiChu?: string
}

export interface PosCancelRequest {
  lyDo?: string
}

export async function getPosDraftInvoices() {
  const response = await request.get<DefaultResponse<PosInvoiceSummary[]>>(`${PREFIX_API_BAN_HANG_ADMIN}/invoices`)
  return response.data
}

export async function createPosInvoice(payload: PosCreateInvoiceRequest = {}) {
  const response = await request.post<DefaultResponse<PosInvoiceDetail>>(`${PREFIX_API_BAN_HANG_ADMIN}/invoices`, payload)
  return response.data
}

export async function getPosInvoiceDetail(invoiceId: string) {
  const response = await request.get<DefaultResponse<PosInvoiceDetail>>(`${PREFIX_API_BAN_HANG_ADMIN}/invoices/${invoiceId}`)
  return response.data
}

export async function getPosProducts(params: PosProductQuery = {}) {
  const response = await request.get<DefaultResponse<PosPage<PosProduct>>>(`${PREFIX_API_BAN_HANG_ADMIN}/products`, {
    params,
  })
  return response.data
}

export async function addPosInvoiceItem(invoiceId: string, payload: PosAddItemRequest) {
  const response = await request.post<DefaultResponse<PosInvoiceDetail>>(`${PREFIX_API_BAN_HANG_ADMIN}/invoices/${invoiceId}/items`, payload)
  return response.data
}

export async function updatePosInvoiceItem(itemId: string, payload: PosUpdateItemRequest) {
  const response = await request.patch<DefaultResponse<PosInvoiceDetail>>(`${PREFIX_API_BAN_HANG_ADMIN}/items/${itemId}`, payload)
  return response.data
}

export async function removePosInvoiceItem(itemId: string) {
  const response = await request.delete<DefaultResponse<PosInvoiceDetail>>(`${PREFIX_API_BAN_HANG_ADMIN}/items/${itemId}`)
  return response.data
}

export async function assignPosCustomer(invoiceId: string, payload: PosAssignCustomerRequest) {
  const response = await request.patch<DefaultResponse<PosInvoiceDetail>>(`${PREFIX_API_BAN_HANG_ADMIN}/invoices/${invoiceId}/customer`, payload)
  return response.data
}

export async function clearPosCustomer(invoiceId: string) {
  const response = await request.delete<DefaultResponse<PosInvoiceDetail>>(`${PREFIX_API_BAN_HANG_ADMIN}/invoices/${invoiceId}/customer`)
  return response.data
}

export async function getPosApplicableVouchers(invoiceId: string) {
  const response = await request.get<DefaultResponse<PosVoucher[]>>(`${PREFIX_API_BAN_HANG_ADMIN}/invoices/${invoiceId}/vouchers`)
  return response.data
}

export async function applyPosVoucher(invoiceId: string, payload: PosApplyVoucherRequest) {
  const response = await request.patch<DefaultResponse<PosInvoiceDetail>>(`${PREFIX_API_BAN_HANG_ADMIN}/invoices/${invoiceId}/voucher`, payload)
  return response.data
}

export async function clearPosVoucher(invoiceId: string) {
  const response = await request.delete<DefaultResponse<PosInvoiceDetail>>(`${PREFIX_API_BAN_HANG_ADMIN}/invoices/${invoiceId}/voucher`)
  return response.data
}

export async function checkoutPosInvoice(invoiceId: string, payload: PosCheckoutRequest) {
  const response = await request.post<DefaultResponse<PosInvoiceDetail>>(`${PREFIX_API_BAN_HANG_ADMIN}/invoices/${invoiceId}/checkout`, payload)
  return response.data
}

export async function cancelPosInvoice(invoiceId: string, payload: PosCancelRequest = {}) {
  const response = await request.post<DefaultResponse<PosInvoiceDetail>>(`${PREFIX_API_BAN_HANG_ADMIN}/invoices/${invoiceId}/cancel`, payload)
  return response.data
}
