import { API_ADMIN_TAY_AO } from '@/constants/url'
import request from '@/service/request'
import type { AxiosResponse } from 'axios'
import type { DefaultResponse } from '@/typings/api/api.common'

export interface TayAoParams {
  page?: number
  size?: number
  tenTayAo?: string
  ngayTaoTu?: string
  ngayTaoDen?: string
  trangThai?: number | null
}

export interface TayAoResponse {
  orderNumber: number
  id: string
  maTayAo: string
  tenTayAo: string
  ngayTao: number
  nguoiTao: string
  trangThai: number
}

export interface AddTayAoRequest {
  tenTayAo: string
}

type PageableData<T> = {
  data: T[]
  totalPages: number
  currentPage: number
  totalElements: number
}

export async function getAllTayAo(params: TayAoParams) {
  try {
    const res = (await request({
      url: API_ADMIN_TAY_AO,
      method: 'GET',
      params,
    })) as AxiosResponse<DefaultResponse<PageableData<TayAoResponse>>>

    return {
      items: res.data.data.data || [],
      totalItems: res.data.data.totalElements || 0,
      totalPages: res.data.data.totalPages || 0,
      currentPage: params.page || 1,
    }
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải danh sách tay áo')
  }
}

export async function getDetailTayAo(id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_TAY_AO}/${id}`,
      method: 'GET',
    })) as AxiosResponse<DefaultResponse<TayAoResponse>>

    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải thông tin tay áo')
  }
}

export async function addTayAo(data: AddTayAoRequest) {
  try {
    const res = (await request({
      url: API_ADMIN_TAY_AO,
      method: 'POST',
      data,
    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tạo tay áo')
  }
}

export async function updateTayAo(id: string, data: AddTayAoRequest) {
  try {
    const res = (await request({
      url: `${API_ADMIN_TAY_AO}/${id}`,
      method: 'PUT',
      data,
    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể cập nhật tay áo')
  }
}

export async function changeStatusTayAo(id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_TAY_AO}/${id}/trang-thai`,
      method: 'PATCH',
    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể đổi trạng thái tay áo')
  }
}
