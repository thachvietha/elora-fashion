import { API_ADMIN_CHAT_LIEU } from '@/constants/url'
import request from '@/service/request'
import type { AxiosResponse } from 'axios'
import type { DefaultResponse } from '@/typings/api/api.common'

export interface ChatLieuParams {
  page?: number
  size?: number
  tenChatLieu?: string
  ngayTaoTu?: string
  ngayTaoDen?: string
  trangThai?: number | null
}

export interface ChatLieuResponse {
  orderNumber: number
  id: string
  maChatLieu: string
  tenChatLieu: string
  ngayTao: number
  nguoiTao: string
  trangThai: number
}

export interface AddChatLieuRequest {
  tenChatLieu: string
}

type PageableData<T> = {
  data: T[]
  totalPages: number
  currentPage: number
  totalElements: number
}

export async function getAllChatLieu(params: ChatLieuParams) {
  try {
    const res = (await request({
      url: API_ADMIN_CHAT_LIEU,
      method: 'GET',
      params,
    })) as AxiosResponse<DefaultResponse<PageableData<ChatLieuResponse>>>

    return {
      items: res.data.data.data || [],
      totalItems: res.data.data.totalElements || 0,
      totalPages: res.data.data.totalPages || 0,
      currentPage: params.page || 1,
    }
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải danh sách chất liệu')
  }
}

export async function getDetailChatLieu(id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_CHAT_LIEU}/${id}`,
      method: 'GET',
    })) as AxiosResponse<DefaultResponse<ChatLieuResponse>>

    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải thông tin chất liệu')
  }
}

export async function addChatLieu(data: AddChatLieuRequest) {
  try {
    const res = (await request({
      url: API_ADMIN_CHAT_LIEU,
      method: 'POST',
      data,
    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tạo chất liệu')
  }
}

export async function updateChatLieu(id: string, data: AddChatLieuRequest) {
  try {
    const res = (await request({
      url: `${API_ADMIN_CHAT_LIEU}/${id}`,
      method: 'PUT',
      data,
    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể cập nhật chất liệu')
  }
}

export async function changeStatusChatLieu(id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_CHAT_LIEU}/${id}/trang-thai`,
      method: 'PATCH',
    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể đổi trạng thái chất liệu')
  }
}

export async function exportChatLieu(params: ChatLieuParams) {
  try {
    return await request({
      url: `${API_ADMIN_CHAT_LIEU}/export-excel`,
      method: 'POST',
      params,
      responseType: 'blob',
    })
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể xuất Excel chất liệu')
  }
}
