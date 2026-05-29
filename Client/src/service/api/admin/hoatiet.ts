import { API_ADMIN_HOA_TIET } from '@/constants/url'
import request from '@/service/request'
import type { AxiosResponse } from 'axios'
import type { DefaultResponse } from '@/typings/api/api.common'

export interface HoaTietParams {
  page?: number
  size?: number
  tenHoaTiet?: string
  ngayTaoTu?: string
  ngayTaoDen?: string
  trangThai?: number | null
}

export interface HoaTietResponse {
  orderNumber: number
  id: string
  maHoaTiet: string
  tenHoaTiet: string
  ngayTao: number
  nguoiTao: string
  trangThai: number
}

export interface AddHoaTietRequest {
  tenHoaTiet: string
}

type PageableData<T> = {
  data: T[]
  totalPages: number
  currentPage: number
  totalElements: number
}

export async function getAllHoaTiet(params: HoaTietParams) {
  try {
    const res = (await request({
      url: API_ADMIN_HOA_TIET,
      method: 'GET',
      params,
    })) as AxiosResponse<DefaultResponse<PageableData<HoaTietResponse>>>

    return {
      items: res.data.data.data || [],
      totalItems: res.data.data.totalElements || 0,
      totalPages: res.data.data.totalPages || 0,
      currentPage: params.page || 1,
    }
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải danh sách hoạ tiết')
  }
}

export async function getDetailHoaTiet(id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_HOA_TIET}/${id}`,
      method: 'GET',
    })) as AxiosResponse<DefaultResponse<HoaTietResponse>>

    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải thông tin hoạ tiết')
  }
}

export async function addHoaTiet(data: AddHoaTietRequest) {
  try {
    const res = (await request({
      url: API_ADMIN_HOA_TIET,
      method: 'POST',
      data,
    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tạo hoạ tiết')
  }
}

export async function updateHoaTiet(id: string, data: AddHoaTietRequest) {
  try {
    const res = (await request({
      url: `${API_ADMIN_HOA_TIET}/${id}`,
      method: 'PUT',
      data,
    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể cập nhật hoạ tiết')
  }
}

export async function changeStatusHoaTiet(id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_HOA_TIET}/${id}/trang-thai`,
      method: 'PATCH',
    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể đổi trạng thái hoạ tiết')
  }
}

export async function exportHoaTiet(params: HoaTietParams) {
  try {
    return await request({
      url: `${API_ADMIN_HOA_TIET}/export-excel`,
      method: 'POST',
      params,
      responseType: 'blob',
    })
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể xuất Excel hoạ tiết')
  }
}
