import { API_ADMIN_KHOA } from '@/constants/url'
import request from '@/service/request'
import type { AxiosResponse } from 'axios'
import type { DefaultResponse } from '@/typings/api/api.common'

export interface KhoaParams {
  page?: number
  size?: number
  tenKhoa?: string
  ngayTaoTu?: string
  ngayTaoDen?: string
  trangThai?: number | null
}

export interface KhoaResponse {
  orderNumber: number
  id: string
  maKhoa: string
  tenKhoa: string
  ngayTao: number
  nguoiTao: string
  trangThai: number
}

export interface AddKhoaRequest {
  tenKhoa: string
}

type PageableData<T> = {
  data: T[]
  totalPages: number
  currentPage: number
  totalElements: number
}

export async function getAllKhoa(params: KhoaParams) {
  try {
    const res = (await request({
      url: API_ADMIN_KHOA,
      method: 'GET',
      params,
    })) as AxiosResponse<DefaultResponse<PageableData<KhoaResponse>>>

    return {
      items: res.data.data.data || [],
      totalItems: res.data.data.totalElements || 0,
      totalPages: res.data.data.totalPages || 0,
      currentPage: params.page || 1,
    }
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải danh sách khoá')
  }
}

export async function getDetailKhoa(id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_KHOA}/${id}`,
      method: 'GET',
    })) as AxiosResponse<DefaultResponse<KhoaResponse>>

    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải thông tin khoá')
  }
}

export async function addKhoa(data: AddKhoaRequest) {
  try {
    const res = (await request({
      url: API_ADMIN_KHOA,
      method: 'POST',
      data,
    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tạo khoá')
  }
}

export async function updateKhoa(id: string, data: AddKhoaRequest) {
  try {
    const res = (await request({
      url: `${API_ADMIN_KHOA}/${id}`,
      method: 'PUT',
      data,
    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể cập nhật khoá')
  }
}

export async function changeStatusKhoa(id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_KHOA}/${id}/trang-thai`,
      method: 'PATCH',
    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể đổi trạng thái khoá')
  }
}

export async function exportKhoa(params: KhoaParams) {
  try {
    return await request({
      url: `${API_ADMIN_KHOA}/export-excel`,
      method: 'POST',
      params,
      responseType: 'blob',
    })
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể xuất Excel khoá')
  }
}
