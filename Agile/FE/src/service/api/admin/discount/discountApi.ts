import request from '@/service/request'
import { API_ADMIN_DISCOUNT, API_ADMIN_DISCOUNT_DETAIL } from '@/constants/url'
import type { DefaultResponse, PaginationParams } from '@/typings/api/api.common'
import { toLocalDateTimePayload, toTimestampValue } from '@/utils'

interface PageableObject<T> {
  data?: T[]
  totalPages?: number
  currentPage?: number
  totalElements?: number
}

interface SpringPage<T> {
  content?: T[]
  totalElements?: number
  totalPages?: number
  number?: number
}

interface DiscountResponseRaw {
  id?: string
  discountName?: string
  discountCode?: string
  createdDate?: number | null
  startTime?: string | number | null
  endTime?: string | number | null
  percentage?: number | string | null
  description?: string | null
  status?: 'ACTIVE' | 'INACTIVE' | null
  productCount?: number | null
  scope?: string | null
}

interface ProductResponseRaw {
  id?: string
  productCode?: string
  productName?: string
  brandName?: string
  status?: string | null
}

interface ProductDetailResponseRaw {
  id?: string
  productId?: string
  productDetailCode?: string
  productName?: string
  colorName?: string | null
  ramName?: string | null
  storageName?: string | null
  currentPrice?: number | string | null
  quantity?: number | null
  status?: string | null
}

interface AppliedProductResponseRaw {
  id?: string
  discountId?: string
  discountCode?: string
  productDetailId?: string
  productDetailCode?: string
  productName?: string
  originalPrice?: number | string | null
  salePrice?: number | string | null
  description?: string | null
  status?: string | null
}

export interface ParamsGetDiscount extends PaginationParams {
  q?: string
  discountName?: string
  discountCode?: string
  discountStatus?: number | null
}

export interface DiscountResponse {
  id: string
  discountName: string
  discountCode: string
  createdDate: number
  startTime: number
  endTime: number
  percentage: number
  description: string
  status: 'ACTIVE' | 'INACTIVE'
  productCount?: number
  scope?: string
}

export interface CreateDiscountRequest {
  discountName: string
  discountCode: string
  percentage: number
  startDate: number | string
  endDate: number | string
  description?: string
}

export interface UpdateDiscountRequest extends CreateDiscountRequest {}

export interface ProductResponse {
  id: string
  productCode: string
  productName: string
  productBrand: string
  quantity: number
  status?: string
}

export interface ProductDetailResponse {
  id: string
  productId?: string
  productCode?: string
  image: string
  productDetailCode: string
  productName: string
  colorName?: string
  ramName?: string
  hardDriveName?: string
  materialName?: string
  gpuName?: string
  cpuName?: string
  price: number
  quantity: number
  description?: string
}

export interface AppliedProductResponse {
  id: string
  discountId?: string
  discountCode?: string
  productDetailId?: string
  productCode: string
  image: string
  productDetailCode: string
  productName: string
  discountName?: string
  percentageDiscount?: number
  startTime?: number
  endTime?: number
  description?: string
  price: number
  salePrice?: number
  colorName?: string
  ramName?: string
  hardDriveName?: string
  gpuName?: string
  cpuName?: string
}

export interface ApplyDiscountRequest {
  productDetailId: string
  discountId: string
  originalPrice?: number
  salePrice?: number
  description?: string
}

function toNumberValue(value: number | string | null | undefined) {
  if (value === null || value === undefined || value === '')
    return 0

  const parsed = Number(value)
  return Number.isNaN(parsed) ? 0 : parsed
}

function mapDiscount(raw: DiscountResponseRaw): DiscountResponse {
  return {
    id: raw.id || '',
    discountName: raw.discountName || '',
    discountCode: raw.discountCode || '',
    createdDate: Number(raw.createdDate || 0),
    startTime: toTimestampValue(raw.startTime) || 0,
    endTime: toTimestampValue(raw.endTime) || 0,
    percentage: toNumberValue(raw.percentage),
    description: raw.description || '',
    status: raw.status || 'ACTIVE',
    productCount: Number(raw.productCount || 0),
    scope: raw.scope || '',
  }
}

function mapProduct(raw: ProductResponseRaw): ProductResponse {
  return {
    id: raw.id || '',
    productCode: raw.productCode || '',
    productName: raw.productName || '',
    productBrand: raw.brandName || '--',
    quantity: 0,
    status: raw.status || 'ACTIVE',
  }
}

function mapProductDetail(raw: ProductDetailResponseRaw): ProductDetailResponse {
  return {
    id: raw.id || '',
    productId: raw.productId || '',
    productCode: raw.productId || '',
    image: '',
    productDetailCode: raw.productDetailCode || '',
    productName: raw.productName || '',
    colorName: raw.colorName || '--',
    ramName: raw.ramName || '--',
    hardDriveName: raw.storageName || '--',
    materialName: '--',
    gpuName: '--',
    cpuName: '--',
    price: toNumberValue(raw.currentPrice),
    quantity: Number(raw.quantity || 0),
    description: '',
  }
}

function mapAppliedProduct(raw: AppliedProductResponseRaw): AppliedProductResponse {
  const originalPrice = toNumberValue(raw.originalPrice)
  const salePrice = toNumberValue(raw.salePrice)

  return {
    id: raw.id || '',
    discountId: raw.discountId || '',
    discountCode: raw.discountCode || '',
    productDetailId: raw.productDetailId || '',
    productCode: raw.productDetailCode || '',
    image: '',
    productDetailCode: raw.productDetailCode || '',
    productName: raw.productName || '',
    discountName: '',
    percentageDiscount: originalPrice > 0 ? Math.round(((originalPrice - salePrice) / originalPrice) * 100) : 0,
    description: raw.description || '',
    price: originalPrice,
    salePrice,
    colorName: '--',
    ramName: '--',
    hardDriveName: '--',
    gpuName: '--',
    cpuName: '--',
  }
}

function normalizeDiscountPayload(data: CreateDiscountRequest | UpdateDiscountRequest) {
  return {
    discountName: data.discountName,
    discountCode: data.discountCode,
    percentage: data.percentage,
    startDate: toLocalDateTimePayload(data.startDate),
    endDate: toLocalDateTimePayload(data.endDate),
    description: data.description || '',
  }
}

function toPageResult<T>(payload: PageableObject<T> | SpringPage<T> | null | undefined, mode: 'pageable-object' | 'spring-page') {
  const items = Array.isArray(payload?.data)
    ? payload.data
    : Array.isArray(payload?.content)
        ? payload.content
        : []

  const totalItems = Number(payload?.totalElements || 0)
  const totalPages = Number(payload?.totalPages || 0)
  const currentPage = mode === 'pageable-object'
    ? Number((payload as PageableObject<T>)?.currentPage || 0) + 1
    : Number((payload as SpringPage<T>)?.number || 0) + 1

  return {
    items,
    totalItems,
    totalPages,
    currentPage,
  }
}

export const applySingleProductToDiscount = async (data: ApplyDiscountRequest) => {
  const res = await request.post<DefaultResponse<any>>(`${API_ADMIN_DISCOUNT_DETAIL}/applyProduct`, {
    discountId: data.discountId,
    productDetailId: data.productDetailId,
    originalPrice: data.originalPrice,
    salePrice: data.salePrice,
    description: data.description,
  })
  return res.data
}

export const applyMultipleProducts = async (
  discountId: string,
  products: { productDetailId: string, originalPrice: number, salePrice: number, description?: string }[],
) => {
  const results = []

  for (const product of products) {
    const result = await applySingleProductToDiscount({
      discountId,
      productDetailId: product.productDetailId,
      originalPrice: product.originalPrice,
      salePrice: product.salePrice,
      description: product.description,
    })
    results.push(result)
  }

  return results
}

export const getAppliedProducts = async (discountId: string, params: PaginationParams) => {
  const res = await request.get<DefaultResponse<SpringPage<AppliedProductResponseRaw>>>(
    `${API_ADMIN_DISCOUNT_DETAIL}/applied-products`,
    {
      params: {
        discountId,
        page: (params.page || 1) - 1,
        size: params.size || 10,
      },
    },
  )

  const page = toPageResult(res.data.data, 'spring-page')
  return {
    ...page,
    items: page.items.map(mapAppliedProduct),
  }
}

export const getUnappliedProducts = async (discountId: string, params: PaginationParams) => {
  const res = await request.get<DefaultResponse<SpringPage<ProductDetailResponseRaw>>>(
    `${API_ADMIN_DISCOUNT_DETAIL}/not-applied-products`,
    {
      params: {
        discountId,
        page: (params.page || 1) - 1,
        size: params.size || 10,
      },
    },
  )

  const page = toPageResult(res.data.data, 'spring-page')
  return {
    ...page,
    items: page.items.map(mapProductDetail),
  }
}

export const getAllDiscounts = async (params: ParamsGetDiscount) => {
  const res = await request.get<DefaultResponse<PageableObject<DiscountResponseRaw>>>(API_ADMIN_DISCOUNT, {
    params: {
      page: params.page || 1,
      size: params.size || 10,
      discountName: params.q?.trim() || params.discountName || undefined,
      discountStatus: params.discountStatus ?? undefined,
    },
  })

  const page = toPageResult(res.data.data, 'pageable-object')
  return {
    ...page,
    items: page.items.map(mapDiscount),
  }
}

export const getDiscountById = async (id: string) => {
  const response = await getAllDiscounts({ page: 1, size: 500 })
  return response.items.find(item => item.id === id) || null
}

export const getAllProducts = async (params: PaginationParams) => {
  const res = await request.get<DefaultResponse<SpringPage<ProductResponseRaw>>>(API_ADMIN_DISCOUNT_DETAIL, {
    params: {
      page: (params.page || 1) - 1,
      size: params.size || 10,
    },
  })

  const page = toPageResult(res.data.data, 'spring-page')
  return {
    ...page,
    items: page.items.map(mapProduct),
  }
}

export const getProductDetailsByProductId = async (productId: string) => {
  const res = await request.get<DefaultResponse<ProductDetailResponseRaw[]>>(`${API_ADMIN_DISCOUNT_DETAIL}/${productId}`)
  return {
    data: Array.isArray(res.data.data) ? res.data.data.map(mapProductDetail) : [],
  }
}

export const createDiscount = async (data: CreateDiscountRequest) => {
  const res = await request.post<DefaultResponse<any>>(`${API_ADMIN_DISCOUNT}/addDiscount`, normalizeDiscountPayload(data))
  return res.data
}

export const updateDiscount = async (id: string, data: UpdateDiscountRequest) => {
  const res = await request.put<DefaultResponse<any>>(`${API_ADMIN_DISCOUNT}/updateDiscount/${id}`, normalizeDiscountPayload(data))
  return res.data
}

export const deactivateDiscount = async (id: string) => {
  const res = await request.put<DefaultResponse<any>>(`${API_ADMIN_DISCOUNT}/end/${id}`)
  return res.data
}

export async function startDiscount(id: string) {
  const res = await request.put<DefaultResponse<any>>(`${API_ADMIN_DISCOUNT}/start/${id}`)
  return res.data
}

export async function deleteDiscount(id: string) {
  const res = await request.delete<DefaultResponse<any>>(`${API_ADMIN_DISCOUNT}/delete/${id}`)
  return res.data
}

export async function sendEmail(id: string) {
  return { data: id }
}

export async function removeProductsFromDiscount(id: string) {
  const res = await request.put<DefaultResponse<any>>(`${API_ADMIN_DISCOUNT_DETAIL}/updateStatus/${id}`)
  return res.data
}

export async function updateDiscountStatus(id: string, _status: 'ACTIVE' | 'INACTIVE') {
  const res = await request.patch<DefaultResponse<any>>(`${API_ADMIN_DISCOUNT}/${id}/status`)
  return res.data
}
