import request from '@/service/request'
import { API_ADMIN_STATISTICS } from '@/constants/url'
import type { DefaultResponse } from '@/typings/api/api.common'

export interface StatisticCard {
  revenue: number
  totalOrders: number
  onlineOrders: number
  counterOrders: number
}

export interface TopProductOverview {
  productId: string
  productCode: string
  productName: string
  quantitySold: number
  revenue: number
  image?: string
}

export interface LowStockProduct {
  productDetailId: string
  productCode: string
  productName: string
  quantity: number
  price: number
  image?: string
}

export interface TopCustomerOverview {
  customerId: string
  customerCode: string
  customerName: string
  totalOrders: number
  totalSpent: number
}

export interface DashboardOverviewResponse {
  today: StatisticCard
  week: StatisticCard
  month: StatisticCard
  year: StatisticCard
  totalCustomers: number
  activeStaff: number
  activeVouchers: number
  activePromotions: number
  topSellingProducts: TopProductOverview[]
  lowStockProducts: LowStockProduct[]
  topCustomers: TopCustomerOverview[]
  warnings: string[]
}

export interface RevenueChartResponse {
  type: string
  labels: string[]
  currentData: number[]
  totalRevenue: number
  totalOrders: number
}

export interface ChartItemResponse {
  name: string
  value: number
}

export async function getOverview() {
  try {
    const res = await request.get<DefaultResponse<DashboardOverviewResponse>>(
      `${API_ADMIN_STATISTICS}/overview`,
    )
    return res.data.data
  }
  catch (error) {
    console.error('Lỗi API tổng quan:', error)
    return null
  }
}

export async function getRevenueChart(type: string = 'week') {
  try {
    const res = await request.get<DefaultResponse<RevenueChartResponse>>(
      `${API_ADMIN_STATISTICS}/chart/revenue`,
      { params: { type } },
    )

    return {
      timeLabels: res.data.data.labels || [],
      currentData: res.data.data.currentData || [],
      totalRevenue: res.data.data.totalRevenue || 0,
      totalOrders: res.data.data.totalOrders || 0,
    }
  }
  catch (error) {
    console.error('Lỗi API biểu đồ doanh thu:', error)
    return { timeLabels: [], currentData: [], totalRevenue: 0, totalOrders: 0 }
  }
}

export async function getOrderStatusChart(type: string = 'week') {
  try {
    const res = await request.get<DefaultResponse<ChartItemResponse[]>>(
      `${API_ADMIN_STATISTICS}/chart/orders`,
      { params: { type } },
    )
    return res.data.data || []
  }
  catch (error) {
    console.error('Lỗi API biểu đồ số đơn:', error)
    return []
  }
}

export const statisticsApi = {
  getOverview,
  getRevenueChart,
  getOrderStatusChart,
}
