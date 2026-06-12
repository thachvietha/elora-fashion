import { API_ADMIN_THUONG_HIEU } from '@/constants/url'
import request from '@/service/request'
import type { AxiosResponse } from 'axios'
import type { DefaultResponse } from '@/typings/api/api.common'

export interface ThuongHieuParams {
  page?: number
  size?: number
  tenThuongHieu?: string
  ngayTaoTu?: string
  ngayTaoDen?: string
  trangThai?: number | null
}

export interface ThuongHieuResponse {
  orderNumber: number
  id: string
  maThuongHieu: string
  tenThuongHieu: string
  ngayTao: number
  nguoiTao: string
  trangThai: number
}

export interface AddThuongHieuRequest {
  tenThuongHieu: string
}

type PageableData<T> = {
  data: T[]
  totalPages: number
  currentPage: number
  totalElements: number
}

export async function getAllThuongHieu(params: ThuongHieuParams) {
  try {
    const res = (await request({
      url: API_ADMIN_THUONG_HIEU,
      method: 'GET',
      params,
    })) as AxiosResponse<DefaultResponse<PageableData<ThuongHieuResponse>>>

    return {
      items: res.data.data.data || [],
      totalItems: res.data.data.totalElements || 0,
      totalPages: res.data.data.totalPages || 0,
      currentPage: params.page || 1,
    }
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải danh sách thương hiệu')
  }
}

export async function getDetailThuongHieu(id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_THUONG_HIEU}/${id}`,
      method: 'GET',
    })) as AxiosResponse<DefaultResponse<ThuongHieuResponse>>

    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải thông tin thương hiệu')
  }
}

export async function addThuongHieu(data: AddThuongHieuRequest) {
  try {
    const res = (await request({
      url: API_ADMIN_THUONG_HIEU,
      method: 'POST',
      data,
    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tạo thương hiệu')
  }
}

export async function updateThuongHieu(id: string, data: AddThuongHieuRequest) {
  try {
    const res = (await request({
      url: `${API_ADMIN_THUONG_HIEU}/${id}`,
      method: 'PUT',
      data,
    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể cập nhật thương hiệu')
  }
}

export async function changeStatusThuongHieu(id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_THUONG_HIEU}/${id}/trang-thai`,
      method: 'PATCH',
    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể đổi trạng thái thương hiệu')
  }
}

export async function exportThuongHieu(params: ThuongHieuParams) {
  try {
    return await request({
      url: `${API_ADMIN_THUONG_HIEU}/export-excel`,
      method: 'POST',
      params,
      responseType: 'blob',
    })
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể xuất Excel thương hiệu')
  }
}
