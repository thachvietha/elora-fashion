import axios from 'axios'

export interface SummaryCardDTO {
  tieuDe: string
  doanhThu: string
  tongSanPham: number
  tongDonHang: number
  donHoanThanh: number
  donHuy: number
  donDangXuLy: number
}

export interface RevenueChartDTO {
  nhan: string[]
  duLieu: number[]
}

export interface OrderStatusDTO {
  trangThai: Record<string, number>
}

export interface TopProductDTO {
  tenSanPham: string
  daBan: number
  tongDoanhThu: string
}

export interface SizeDistributionDTO {
  kichCo: string[]
  soLuong: number[]
}

const API_BASE = '/api/admin/thong-ke'

export const thongKeApi = {
  getSummary: async (): Promise<SummaryCardDTO[]> => {
    const res = await axios.get(`${API_BASE}/summary`)
    return res.data.data
  },

  getRevenueChart: async (
    tuNgay?: string,
    denNgay?: string,
    ky: string = 'month'
  ): Promise<RevenueChartDTO> => {
    const params: any = { ky }
    if (tuNgay) params.tuNgay = tuNgay
    if (denNgay) params.denNgay = denNgay
    const res = await axios.get(`${API_BASE}/revenue-chart`, { params })
    return res.data.data
  },

  getOrderStatus: async (
    tuNgay?: string,
    denNgay?: string,
    ky: string = 'month'
  ): Promise<OrderStatusDTO> => {
    const params: any = { ky }
    if (tuNgay) params.tuNgay = tuNgay
    if (denNgay) params.denNgay = denNgay
    const res = await axios.get(`${API_BASE}/order-status`, { params })
    return res.data.data
  },

  getTopProducts: async (
    tuNgay?: string,
    denNgay?: string,
    ky: string = 'month',
    limit: number = 5
  ): Promise<TopProductDTO[]> => {
    const params: any = { ky, limit }
    if (tuNgay) params.tuNgay = tuNgay
    if (denNgay) params.denNgay = denNgay
    const res = await axios.get(`${API_BASE}/top-products`, { params })
    return res.data.data
  },

  getSizeDistribution: async (
    tuNgay?: string,
    denNgay?: string,
    ky: string = 'month'
  ): Promise<SizeDistributionDTO> => {
    const params: any = { ky }
    if (tuNgay) params.tuNgay = tuNgay
    if (denNgay) params.denNgay = denNgay
    const res = await axios.get(`${API_BASE}/size-distribution`, { params })
    return res.data.data
  }
}