import { API_ADMIN_KICH_CO } from '@/constants/url'
import request from '@/service/request'
import type { AxiosResponse } from 'axios'
import type { DefaultResponse } from '@/typings/api/api.common'

export interface KichCoParams {
  page?: number
  size?: number
  tenKichCo?: string
  ngayTaoTu?: string
  ngayTaoDen?: string
  trangThai?: number | null
}

export interface KichCoResponse {
  orderNumber: number
  id: string
  maKichCo: string
  tenKichCo: string
  ngayTao: number
  nguoiTao: string
  trangThai: number
}

export interface AddKichCoRequest {
  tenKichCo: string
}

type PageableData<T> = {
  data: T[]
  totalPages: number
  currentPage: number
  totalElements: number
}

export async function getAllKichCo(params: KichCoParams) {
  try {
    const res = (await request({
      url: API_ADMIN_KICH_CO,
      method: 'GET',
      params,
    })) as AxiosResponse<DefaultResponse<PageableData<KichCoResponse>>>

    return {
      items: res.data.data.data || [],
      totalItems: res.data.data.totalElements || 0,
      totalPages: res.data.data.totalPages || 0,
      currentPage: params.page || 1,
    }
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải danh sách kích cỡ')
  }
}

export async function getDetailKichCo(id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_KICH_CO}/${id}`,
      method: 'GET',
    })) as AxiosResponse<DefaultResponse<KichCoResponse>>

    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải thông tin kích cỡ')
  }
}

export async function addKichCo(data: AddKichCoRequest) {
  try {
    const res = (await request({
      url: API_ADMIN_KICH_CO,
      method: 'POST',
      data,
    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tạo kích cỡ')
  }
}

export async function updateKichCo(id: string, data: AddKichCoRequest) {
  try {
    const res = (await request({
      url: `${API_ADMIN_KICH_CO}/${id}`,
      method: 'PUT',
      data,
    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể cập nhật kích cỡ')
  }
}

export async function changeStatusKichCo(id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_KICH_CO}/${id}/trang-thai`,
      method: 'PATCH',
    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể đổi trạng thái kích cỡ')
  }
}

export async function exportKichCo(params: KichCoParams) {
  try {
    return await request({
      url: `${API_ADMIN_KICH_CO}/export-excel`,
      method: 'POST',
      params,
      responseType: 'blob',
    })
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể xuất Excel kích cỡ')
  }
}
