import { API_ADMIN_MAU_SAC } from '@/constants/url'
import request from '@/service/request'
import type { AxiosResponse } from 'axios'
import type { DefaultResponse } from '@/typings/api/api.common'

export interface MauSacParams {
  page?: number
  size?: number
  tenMauSac?: string
  ngayTaoTu?: string
  ngayTaoDen?: string
  trangThai?: number | null
}

export interface MauSacResponse {
  orderNumber: number
  id: string
  maMauSac: string
  tenMauSac: string
  maMauHex: string
  ngayTao: number
  nguoiTao: string
  trangThai: number
}

export interface AddMauSacRequest {
  tenMauSac: string
  maMauHex: string
}

type PageableData<T> = {
  data: T[]
  totalPages: number
  currentPage: number
  totalElements: number
}

export async function getAllMauSac(params: MauSacParams) {
  try {
    const res = (await request({
      url: API_ADMIN_MAU_SAC,
      method: 'GET',
      params,
    })) as AxiosResponse<DefaultResponse<PageableData<MauSacResponse>>>

    return {
      items: res.data.data.data || [],
      totalItems: res.data.data.totalElements || 0,
      totalPages: res.data.data.totalPages || 0,
      currentPage: params.page || 1,
    }
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải danh sách màu sắc')
  }
}

export async function getDetailMauSac(id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_MAU_SAC}/${id}`,
      method: 'GET',
    })) as AxiosResponse<DefaultResponse<MauSacResponse>>

    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải thông tin màu sắc')
  }
}

export async function addMauSac(data: AddMauSacRequest) {
  try {
    const res = (await request({
      url: API_ADMIN_MAU_SAC,
      method: 'POST',
      data,
    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tạo màu sắc')
  }
}

export async function updateMauSac(id: string, data: AddMauSacRequest) {
  try {
    const res = (await request({
      url: `${API_ADMIN_MAU_SAC}/${id}`,
      method: 'PUT',
      data,
    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể cập nhật màu sắc')
  }
}

export async function changeStatusMauSac(id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_MAU_SAC}/${id}/trang-thai`,
      method: 'PATCH',
    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể đổi trạng thái màu sắc')
  }
}
