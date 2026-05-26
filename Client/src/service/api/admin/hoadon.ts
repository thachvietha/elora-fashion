import { API_ADMIN_HOA_DON } from '@/constants/url'
import type { AxiosResponse } from 'axios'
import type {
  ResponseList,
  PaginationParams,
  DefaultResponse,
  DataCombobox,
} from '@/typings/api/api.common'
import request from '@/service/request'

export interface ParamsGetHoaDon extends PaginationParams {
  maHoaDon?: string
  ngayBatDau?: string
  ngayKetThuc?: string
  loaiHoaDon?: string
  trangThaiHoaDon?: string

}

export interface ParamsGetHoaDonExcel {
  maHoaDon?: string
  ngayBatDau?: string
  ngayKetThuc?: string
  loaiHoaDon?: string
  trangThaiHoaDon?: string

}
export interface HoaDonResponse {
  id: string;
  orderNumber: number;
  maHoaDon: string;
  hoVaTen: string;
  hoVaTenKhachHang: string;
  soDienThoaiKhachHang: string;
  loaiHoaDon: string;
  tongTienSauGiam: number;
  trangThaiHoaDon: string;
  ngayTao: number;
}
export async function getAllHoaDon(params: ParamsGetHoaDon) {
  try {
    const res = (await request({
      url: API_ADMIN_HOA_DON,
      method: 'GET',
      params,
    })) as AxiosResponse<
      DefaultResponse<{
        data: HoaDonResponse[]
        totalPages: number
        currentPage: number
        totalElements: number
      }>
    >

    return {
      items: res.data.data.data || [],
      totalItems: res.data.data.totalElements || 0,
      totalPages: res.data.data.totalPages || 0,
      currentPage: params.page || 1,
    }
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải danh sách hóa đơn')
  }
}

export async function exportHoaDon(params: ParamsGetHoaDonExcel) {
  try {
    const res = await request({
      url: `${API_ADMIN_HOA_DON}/export-excel`,
      method: 'POST',
      params,
      responseType: 'blob',
    })

    return res
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể export hóa đơn')
  }
}

export async function getHoaDonDetail(id: string) {
  try {
    const res = await request({
      url: `${API_ADMIN_HOA_DON}/${id}`,
      method: 'GET',
    })
    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải chi tiết hóa đơn')
  }
}