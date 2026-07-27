import { API_ADMIN_KIEU_DANG } from '@/constants/url'
import request from '@/service/request'
import type { AxiosResponse } from 'axios'
import type { DefaultResponse } from '@/typings/api/api.common'

export interface KieuDangParams {
  page?: number
  size?: number
  tenKieuDang?: string
  ngayTaoTu?: string
  ngayTaoDen?: string
  trangThai?: number | null
}

export interface KieuDangResponse {
  orderNumber: number
  id: string
  maKieuDang: string
  tenKieuDang: string
  ngayTao: number
  trangThai: number
}

export interface AddKieuDangRequest {
  tenKieuDang: string
}

type PageableData<T> = {
  data: T[]
  totalPages: number
  currentPage: number
  totalElements: number
}

export async function getAllKieuDang(params: KieuDangParams) {
  try {
    const res = (await request({
      url: API_ADMIN_KIEU_DANG,
      method: 'GET',
      params,
    })) as AxiosResponse<DefaultResponse<PageableData<KieuDangResponse>>>

    return {
      items: res.data.data.data || [],
      totalItems: res.data.data.totalElements || 0,
      totalPages: res.data.data.totalPages || 0,
      currentPage: params.page || 1,
    }
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải danh sách kiểu dáng')
  }
}

export async function getDetailKieuDang(id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_KIEU_DANG}/${id}`,
      method: 'GET',
    })) as AxiosResponse<DefaultResponse<KieuDangResponse>>

    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải thông tin kiểu dáng')
  }
}

export async function addKieuDang(data: AddKieuDangRequest) {
  try {
    const res = (await request({
      url: API_ADMIN_KIEU_DANG,
      method: 'POST',
      data,
    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tạo kiểu dáng')
  }
}

export async function updateKieuDang(id: string, data: AddKieuDangRequest) {
  try {
    const res = (await request({
      url: `${API_ADMIN_KIEU_DANG}/${id}`,
      method: 'PUT',
      data,
    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể cập nhật kiểu dáng')
  }
}

export async function changeStatusKieuDang(id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_KIEU_DANG}/${id}/trang-thai`,
      method: 'PATCH',
    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể đổi trạng thái kiểu dáng')
  }
}
