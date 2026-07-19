import request from '@/service/request'
import type { AxiosResponse } from 'axios'
import type { DefaultResponse } from '@/typings/api/api.common'
import type { ChiTietDonHangResponse } from '@/service/api/customer/donhang'

export interface DonHangTraCuuItem {
  id: string
  maHoaDon: string
  hoVaTen: string
  soDienThoai: string
  tongTienSauGiam: number
  phiVanChuyen: number
  trangThaiHoaDon: string
  ngayTao: number
  soLuongSanPham: number
}

export async function traCuuDonHang(searchTerm: string, page: number = 1, size: number = 10) {
  const res = (await request({
    url: '/api/v1/public/hoa-don/tra-cuu',
    method: 'GET',
    params: { searchTerm, page, size },
  })) as AxiosResponse<DefaultResponse<{
    data: DonHangTraCuuItem[]
    totalPages: number
    currentPage: number
    totalElements: number
  }>>
  return {
    items: res.data.data.data || [],
    totalItems: res.data.data.totalElements || 0,
    totalPages: res.data.data.totalPages || 0,
  }
}

export async function getPublicOrderDetail(id: string): Promise<ChiTietDonHangResponse> {
  const res = (await request({
    url: `/api/v1/public/hoa-don/${id}`,
    method: 'GET',
  })) as AxiosResponse<DefaultResponse<ChiTietDonHangResponse>>
  return res.data.data
}

export async function huyDonHangPublic(id: string, ghiChu: string) {
  const res = (await request({
    url: `/api/v1/public/hoa-don/${id}/huy`,
    method: 'PUT',
    data: { ghiChu },
    headers: { 'Content-Type': 'application/json' },
  })) as AxiosResponse<DefaultResponse<any>>
  return res.data.data
}
