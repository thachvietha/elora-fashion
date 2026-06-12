import { API_ADMIN_CO_AO } from '@/constants/url'
import request from '@/service/request'
import type { AxiosResponse } from 'axios'
import type { DefaultResponse } from '@/typings/api/api.common'

export interface CoAoParams {
  page?: number
  size?: number
  tenCoAo?: string
  ngayTaoTu?: string
  ngayTaoDen?: string
  trangThai?: number | null
}

export interface CoAoResponse {
  orderNumber: number
  id: string
  maCoAo: string
  tenCoAo: string
  ngayTao: number
  nguoiTao: string
  trangThai: number
}

export interface AddCoAoRequest {
  tenCoAo: string
}

type PageableData<T> = {
  data: T[]
  totalPages: number
  currentPage: number
  totalElements: number
}

export async function getAllCoAo(params: CoAoParams) {
  try {
    const res = (await request({
      url: API_ADMIN_CO_AO,
      method: 'GET',
      params,
    })) as AxiosResponse<DefaultResponse<PageableData<CoAoResponse>>>

    return {
      items: res.data.data.data || [],
      totalItems: res.data.data.totalElements || 0,
      totalPages: res.data.data.totalPages || 0,
      currentPage: params.page || 1,
    }
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải danh sách cổ áo')
  }
}

export async function getDetailCoAo(id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_CO_AO}/${id}`,
      method: 'GET',
    })) as AxiosResponse<DefaultResponse<CoAoResponse>>

    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải thông tin cổ áo')
  }
}

export async function addCoAo(data: AddCoAoRequest) {
  try {
    const res = (await request({
      url: API_ADMIN_CO_AO,
      method: 'POST',
      data,
    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tạo cổ áo')
  }
}

export async function updateCoAo(id: string, data: AddCoAoRequest) {
  try {
    const res = (await request({
      url: `${API_ADMIN_CO_AO}/${id}`,
      method: 'PUT',
      data,
    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể cập nhật cổ áo')
  }
}

export async function changeStatusCoAo(id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_CO_AO}/${id}/trang-thai`,
      method: 'PATCH',
    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể đổi trạng thái cổ áo')
  }
}
