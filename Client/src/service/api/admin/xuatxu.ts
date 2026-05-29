import { API_ADMIN_XUAT_XU } from '@/constants/url'
import request from '@/service/request'
import type { AxiosResponse } from 'axios'
import type { DefaultResponse } from '@/typings/api/api.common'

export interface XuatXuParams {
  page?: number
  size?: number
  tenXuatXu?: string
  ngayTaoTu?: string
  ngayTaoDen?: string
  trangThai?: number | null
}

export interface XuatXuResponse {
  orderNumber: number
  id: string
  maXuatXu: string
  tenXuatXu: string
  ngayTao: number
  nguoiTao: string
  trangThai: number
}

export interface AddXuatXuRequest {
  tenXuatXu: string
}

type PageableData<T> = {
  data: T[]
  totalPages: number
  currentPage: number
  totalElements: number
}

export async function getAllXuatXu(params: XuatXuParams) {
  try {
    const res = (await request({
      url: API_ADMIN_XUAT_XU,
      method: 'GET',
      params,
    })) as AxiosResponse<DefaultResponse<PageableData<XuatXuResponse>>>

    return {
      items: res.data.data.data || [],
      totalItems: res.data.data.totalElements || 0,
      totalPages: res.data.data.totalPages || 0,
      currentPage: params.page || 1,
    }
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải danh sách xuất xứ')
  }
}

export async function getDetailXuatXu(id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_XUAT_XU}/${id}`,
      method: 'GET',
    })) as AxiosResponse<DefaultResponse<XuatXuResponse>>

    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải chi tiết xuất xứ')
  }
}

export async function addXuatXu(data: AddXuatXuRequest) {
  try {
    const res = (await request({
      url: API_ADMIN_XUAT_XU,
      method: 'POST',
      data,
    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tạo xuất xứ')
  }
}

export async function updateXuatXu(id: string, data: AddXuatXuRequest) {
  try {
    const res = (await request({
      url: `${API_ADMIN_XUAT_XU}/${id}`,
      method: 'PUT',
      data,
    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể cập nhật xuất xứ')
  }
}

export async function changeStatusXuatXu(id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_XUAT_XU}/${id}/trang-thai`,
      method: 'PATCH',
    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể đổi trạng thái xuất xứ')
  }
}

export async function exportXuatXu(params: XuatXuParams) {
  try {
    return await request({
      url: `${API_ADMIN_XUAT_XU}/export-excel`,
      method: 'POST',
      params,
      responseType: 'blob',
    })
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể xuất Excel xuất xứ')
  }
}
