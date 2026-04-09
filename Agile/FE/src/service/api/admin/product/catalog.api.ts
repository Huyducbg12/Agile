import request from '@/service/request'
import {
  API_ADMIN_ANH_SAN_PHAM,
  API_ADMIN_CHAT_LIEU,
  API_ADMIN_CONG_KET_NOI,
  API_ADMIN_CPU,
  API_ADMIN_GPU,
  API_ADMIN_HE_DIEU_HANH,
  API_ADMIN_IMEI,
  API_ADMIN_MAN_HINH,
  API_ADMIN_MAU_SAC,
  API_ADMIN_MEDIA,
  API_ADMIN_O_CUNG,
  API_ADMIN_PIN,
  API_ADMIN_PRODUCTS,
  API_ADMIN_PRODUCT_DETAIL,
  API_ADMIN_RAM,
  API_ADMIN_THUONG_HIEU,
} from '@/constants/url'
import type { DefaultResponse } from '@/typings/api/api.common'

interface PageablePayload<T> {
  data: T[]
  totalPages: number
  currentPage: number
  totalElements: number
}

export interface EntityLookupOption<T = Record<string, any>> {
  label: string
  value: string
  raw: T
}

export interface ProductFilterParams {
  page?: number
  size?: number
  ma?: string
  tenSanPham?: string
  thuongHieuId?: string | null
  status?: number | null
}

export interface ProductResponse {
  id: string
  ma: string
  tenSanPham: string
  manHinhId?: string
  tenManHinh?: string
  thuongHieuId?: string
  tenThuongHieu?: string
  pinId?: string
  tenPin?: string
  congKetNoiId?: string
  tenCongKetNoi?: string
  heDieuHanhId?: string
  tenHeDieuHanh?: string
  variantCount?: number
  totalQuantity?: number
  status?: number | string
  createdDate?: string
}

export interface ProductPayload {
  id?: string
  ma: string
  tenSanPham: string
  manHinhId: string
  thuongHieuId: string
  pinId: string
  congKetNoiId: string
  heDieuHanhId: string
}

export interface VariantFilterParams {
  page?: number
  size?: number
  ma?: string
  sanPhamId?: string | null
  status?: number | null
}

export interface VariantResponse {
  id: string
  ma: string
  sanPhamId: string
  maSanPham?: string
  tenSanPham?: string
  imeiId?: string
  imei?: string
  mauSacId?: string
  tenMauSac?: string
  ramId?: string
  tenRam?: string
  oCungId?: string
  tenOCung?: string
  chatLieuId?: string
  maChatLieu?: string
  gpuId?: string
  tenGpu?: string
  cpuId?: string
  tenCpu?: string
  anhSanPhamId?: string
  maAnhSanPham?: string
  thuTuAnhSanPham?: number
  duongDanAnh?: string
  giaBan?: number
  soLuong?: number
  status?: number | string
  createdDate?: string
}

export interface VariantPayload {
  id?: string
  ma: string
  sanPhamId: string
  imeiId: string
  anhSanPhamId: string
  mauSacId: string
  ramId: string
  oCungId: string
  chatLieuId: string
  gpuId: string
  cpuId: string
  giaBan: number
  soLuong: number
  ghiChu?: string
}

export interface RawProduct {
  id: string
  ma: string
  tenSanPham: string
  status?: number | string
}

export interface RawVariant {
  id: string
  ma: string
  giaBan: number
  soLuong: number
  ghiChu?: string
  status?: number | string
  sanPham?: RawProduct
  imei?: {
    id: string
    ma?: string
    imei?: string
  }
  anhSanPham?: {
    id: string
    maAnhSanPham?: string
    thuTu?: number
    duongDanAnh?: string
  }
  mauSac?: {
    id: string
    tenMauSac?: string
  }
  ram?: {
    id: string
    tenRam?: string
  }
  oCung?: {
    id: string
    tenOCung?: string
  }
  chatLieu?: {
    id: string
    maChatLieu?: string
    chatLieuVoTren?: string
    chatLieuVoDuoi?: string
  }
  gpu?: {
    id: string
    tenGpu?: string
  }
  cpu?: {
    id: string
    tenCpu?: string
  }
}

export interface MediaUploadResponse {
  originalFilename: string
  storedFilename: string
  module: string
  relativePath: string
  url: string
  contentType?: string
  size?: number
}

export interface ImeiPayload {
  id?: string
  ma: string
  imei: string
  sanPhamChiTietId?: string
}

export interface ProductImagePayload {
  id?: string
  maAnhSanPham: string
  thuTu: number
  duongDanAnh: string
}

export interface VariantImeiResponse {
  id: string
  ma: string
  imei: string
  status?: number | string
  createdDate?: string
}

export type LookupQuickCreateType =
  | 'brand'
  | 'screen'
  | 'battery'
  | 'connector'
  | 'operatingSystem'
  | 'color'
  | 'ram'
  | 'storage'
  | 'material'
  | 'cpu'
  | 'gpu'

function mapPage<T>(response: DefaultResponse<PageablePayload<T>>) {
  return {
    items: response.data.data || [],
    totalPages: response.data.totalPages || 0,
    currentPage: (response.data.currentPage || 0) + 1,
    totalItems: response.data.totalElements || 0,
  }
}

function mapArray<T>(payload: unknown): T[] {
  return Array.isArray(payload) ? payload as T[] : []
}

function createLookupLabel(item: Record<string, any>, fields: string[]) {
  for (const field of fields) {
    const value = item[field]
    if (typeof value === 'string' && value.trim()) {
      return value.trim()
    }
  }
  return item.id || '---'
}

async function fetchLookupOptions<T extends Record<string, any>>(
  apiUrl: string,
  labelResolver: (item: T) => string,
): Promise<EntityLookupOption<T>[]> {
  const response = await request.get<DefaultResponse<T[]>>(apiUrl)
  return mapArray<T>(response.data.data).map(item => ({
    label: labelResolver(item),
    value: String(item.id),
    raw: item,
  }))
}

export function isEntityActive(status?: number | string | null) {
  return status === 1 || status === 'ACTIVE'
}

export function buildGeneratedCode(prefix: string) {
  return `${prefix}_${Date.now()}_${Math.random().toString(36).slice(2, 8).toUpperCase()}`
}

export async function getProducts(params: ProductFilterParams) {
  const response = await request.get<DefaultResponse<PageablePayload<ProductResponse>>>(`${API_ADMIN_PRODUCTS}/all`, {
    params: {
      page: params.page ?? 1,
      size: params.size ?? 10,
      ma: params.ma || undefined,
      tenSanPham: params.tenSanPham || undefined,
      thuongHieuId: params.thuongHieuId || undefined,
      status: params.status ?? undefined,
    },
  })

  return mapPage(response.data)
}

export async function getProductsRaw() {
  const response = await request.get<DefaultResponse<RawProduct[]>>(API_ADMIN_PRODUCTS)
  return mapArray<RawProduct>(response.data.data)
}

export async function getProductById(id: string) {
  const response = await request.post<DefaultResponse<ProductResponse>>(`${API_ADMIN_PRODUCTS}/detail/${id}`)
  return response.data.data
}

export async function saveProduct(payload: ProductPayload) {
  const response = await request.post<DefaultResponse<ProductResponse>>(`${API_ADMIN_PRODUCTS}/add-update`, payload)
  return response.data.data
}

export async function deleteProduct(id: string) {
  const response = await request.post<DefaultResponse<string>>(`${API_ADMIN_PRODUCTS}/delete/${id}`)
  return response.data
}

export async function changeProductStatus(id: string) {
  const response = await request.post<DefaultResponse<ProductResponse>>(`${API_ADMIN_PRODUCTS}/change-status/${id}`)
  return response.data.data
}

export async function getVariants(params: VariantFilterParams) {
  const response = await request.get<DefaultResponse<PageablePayload<VariantResponse>>>(`${API_ADMIN_PRODUCT_DETAIL}/all`, {
    params: {
      page: params.page ?? 1,
      size: params.size ?? 10,
      ma: params.ma || undefined,
      sanPhamId: params.sanPhamId || undefined,
      status: params.status ?? undefined,
    },
  })

  return mapPage(response.data)
}

export async function getVariantsRaw() {
  const response = await request.get<DefaultResponse<RawVariant[]>>(API_ADMIN_PRODUCT_DETAIL)
  return mapArray<RawVariant>(response.data.data)
}

export async function saveVariant(payload: VariantPayload) {
  const response = await request.post<DefaultResponse<VariantResponse>>(`${API_ADMIN_PRODUCT_DETAIL}/add-update`, payload)
  return response.data.data
}

export async function deleteVariant(id: string) {
  const response = await request.post<DefaultResponse<string>>(`${API_ADMIN_PRODUCT_DETAIL}/delete/${id}`)
  return response.data
}

export async function changeVariantStatus(id: string) {
  const response = await request.post<DefaultResponse<VariantResponse>>(`${API_ADMIN_PRODUCT_DETAIL}/change-status/${id}`)
  return response.data.data
}

export async function uploadProductImage(file: File) {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('module', 'products')

  const response = await request.post<DefaultResponse<MediaUploadResponse>>(
    `${API_ADMIN_MEDIA}/upload`,
    formData,
    {
      headers: { 'Content-Type': 'multipart/form-data' },
    },
  )

  return response.data.data
}

export async function saveImeiRecord(payload: ImeiPayload) {
  const response = await request.post<DefaultResponse<{ id: string }>>(`${API_ADMIN_IMEI}/add-update`, {
    id: payload.id,
    ma: payload.ma,
    imei: payload.imei,
    sanPhamChiTiet: payload.sanPhamChiTietId
      ? {
          id: payload.sanPhamChiTietId,
        }
      : null,
  })
  return response.data.data
}

export async function saveProductImageRecord(payload: ProductImagePayload) {
  const response = await request.post<DefaultResponse<{ id: string }>>(`${API_ADMIN_ANH_SAN_PHAM}/add-update`, payload)
  return response.data.data
}

export async function getBrandOptions() {
  return fetchLookupOptions(API_ADMIN_THUONG_HIEU, item => createLookupLabel(item, ['tenThuongHieu', 'maThuongHieu']))
}

export async function getScreenOptions() {
  return fetchLookupOptions(API_ADMIN_MAN_HINH, item => createLookupLabel(item, ['tenManHinh', 'maManHinh']))
}

export async function getBatteryOptions() {
  return fetchLookupOptions(API_ADMIN_PIN, item => createLookupLabel(item, ['tenPin', 'maPin']))
}

export async function getConnectorOptions() {
  return fetchLookupOptions(API_ADMIN_CONG_KET_NOI, item => createLookupLabel(item, ['tenCongKetNoi', 'maCongKetNoi']))
}

export async function getOperatingSystemOptions() {
  return fetchLookupOptions(API_ADMIN_HE_DIEU_HANH, item => createLookupLabel(item, ['heDieuHanh', 'maHeDieuHanh']))
}

export async function getColorOptions() {
  return fetchLookupOptions(API_ADMIN_MAU_SAC, item => createLookupLabel(item, ['tenMauSac', 'maMauSac']))
}

export async function getRamOptions() {
  return fetchLookupOptions(API_ADMIN_RAM, item => createLookupLabel(item, ['tenRam', 'maRam']))
}

export async function getStorageOptions() {
  return fetchLookupOptions(API_ADMIN_O_CUNG, item => createLookupLabel(item, ['tenOCung', 'maOCung']))
}

export async function getMaterialOptions() {
  return fetchLookupOptions(API_ADMIN_CHAT_LIEU, (item) => {
    const parts = [item.maChatLieu, item.chatLieuVoTren, item.chatLieuVoDuoi].filter(Boolean)
    return parts.join(' - ') || 'Chất liệu'
  })
}

export async function getCpuOptions() {
  return fetchLookupOptions(API_ADMIN_CPU, item => createLookupLabel(item, ['tenCpu', 'maCpu']))
}

export async function getGpuOptions() {
  return fetchLookupOptions(API_ADMIN_GPU, item => createLookupLabel(item, ['tenGpu', 'maGpu']))
}

export async function getVariantImeis(variantId: string) {
  const response = await request.get<DefaultResponse<VariantImeiResponse[]>>(`${API_ADMIN_PRODUCT_DETAIL}/${variantId}/imeis`)
  return mapArray<VariantImeiResponse>(response.data.data)
}

export async function saveLookupEntity(type: LookupQuickCreateType, value: string) {
  const normalizedValue = value.trim()
  if (!normalizedValue) {
    throw new Error('Giá trị thuộc tính không được để trống.')
  }

  const currentYear = new Date().getFullYear()
  const payloadMap: Record<LookupQuickCreateType, { url: string, label: string, payload: Record<string, any> }> = {
    brand: {
      url: API_ADMIN_THUONG_HIEU,
      label: normalizedValue,
      payload: {
        maThuongHieu: buildGeneratedCode('TH'),
        tenThuongHieu: normalizedValue,
      },
    },
    screen: {
      url: API_ADMIN_MAN_HINH,
      label: normalizedValue,
      payload: {
        maManHinh: buildGeneratedCode('MH'),
        tenManHinh: normalizedValue,
        kichThuocManHinh: 'Đang cập nhật',
        congNgheManHinh: 'Đang cập nhật',
        chatLieuManHinh: 'Đang cập nhật',
        doPhanGiai: 'Đang cập nhật',
        tanSoQuet: 'Đang cập nhật',
      },
    },
    battery: {
      url: API_ADMIN_PIN,
      label: normalizedValue,
      payload: {
        maPin: buildGeneratedCode('PIN'),
        hangPin: 'Đang cập nhật',
        tenPin: normalizedValue,
        congNgheSac: 'Đang cập nhật',
        dungLuongPin: 'Đang cập nhật',
        ghiChu: 'Thêm nhanh từ FE admin',
      },
    },
    connector: {
      url: API_ADMIN_CONG_KET_NOI,
      label: normalizedValue,
      payload: {
        maCongKetNoi: buildGeneratedCode('CKN'),
        tenCongKetNoi: normalizedValue,
        moTa: 'Thêm nhanh từ FE admin',
      },
    },
    operatingSystem: {
      url: API_ADMIN_HE_DIEU_HANH,
      label: normalizedValue,
      payload: {
        maHeDieuHanh: buildGeneratedCode('HDH'),
        heDieuHanh: normalizedValue,
        phienBan: 'Đang cập nhật',
      },
    },
    color: {
      url: API_ADMIN_MAU_SAC,
      label: normalizedValue,
      payload: {
        maMauSac: buildGeneratedCode('MS'),
        tenMauSac: normalizedValue,
      },
    },
    ram: {
      url: API_ADMIN_RAM,
      label: normalizedValue,
      payload: {
        maRam: buildGeneratedCode('RAM'),
        tenRam: normalizedValue,
        thuongHieu: 'Đang cập nhật',
        loaiRam: 'Đang cập nhật',
        dungLuong: 'Đang cập nhật',
        tocDoBus: 'Đang cập nhật',
        soKhe: 1,
        moTa: 'Thêm nhanh từ FE admin',
      },
    },
    storage: {
      url: API_ADMIN_O_CUNG,
      label: normalizedValue,
      payload: {
        maOCung: buildGeneratedCode('OC'),
        tenOCung: normalizedValue,
        thuongHieu: 'Đang cập nhật',
        loaiOCung: 'Đang cập nhật',
        kieuKetNoi: 'Đang cập nhật',
        dungLuong: 'Đang cập nhật',
        tocDoDoc: 'Đang cập nhật',
        tocDoGhi: 'Đang cập nhật',
        boNhoDem: 'Đang cập nhật',
        kichThuoc: 'Đang cập nhật',
        moTa: 'Thêm nhanh từ FE admin',
      },
    },
    material: {
      url: API_ADMIN_CHAT_LIEU,
      label: normalizedValue,
      payload: {
        maChatLieu: buildGeneratedCode('CL'),
        chatLieuVoTren: normalizedValue,
        chatLieuVoDuoi: normalizedValue,
        chatLieuBanPhim: normalizedValue,
      },
    },
    cpu: {
      url: API_ADMIN_CPU,
      label: normalizedValue,
      payload: {
        maCpu: buildGeneratedCode('CPU'),
        dongCpu: normalizedValue,
        hangCpu: 'Đang cập nhật',
        tenCpu: normalizedValue,
        theHe: 'Đang cập nhật',
        namRaMat: currentYear,
        ghiChu: 'Thêm nhanh từ FE admin',
      },
    },
    gpu: {
      url: API_ADMIN_GPU,
      label: normalizedValue,
      payload: {
        maGpu: buildGeneratedCode('GPU'),
        dongGpu: normalizedValue,
        hangGpu: 'Đang cập nhật',
        tenGpu: normalizedValue,
        theHe: 'Đang cập nhật',
        namRaMat: currentYear,
        mauGpu: 'Đang cập nhật',
        ghiChu: 'Thêm nhanh từ FE admin',
      },
    },
  }

  const target = payloadMap[type]
  const response = await request.post<DefaultResponse<{ id: string }>>(`${target.url}/add-update`, target.payload)
  return {
    value: String(response.data.data.id),
    label: target.label,
  }
}
