import request from '@/service/request'
import { API_CUSTOMER_GIO_HANG, API_CUSTOMER_SAN_PHAM } from '@/constants/url'
import type { AxiosResponse } from 'axios'
import type { DefaultResponse } from '@/typings/api/api.common'

export interface GioHangValidateItem {
  variantId: string
  quantity: number
}

export interface GioHangItemValidated {
  variantId: string
  valid: boolean
  message: string
  soLuongConLai: number
  giaBan: number
  giaBanSauGiam: number
}

export interface GioHangValidateResponse {
  valid: boolean
  message: string
  items: GioHangItemValidated[]
}

export interface VariantStockResponse {
  variantId: string
  soLuong: number
  giaBan: number
  giaBanSauGiam: number
}

export async function validateCart(items: GioHangValidateItem[]): Promise<GioHangValidateResponse> {
  try {
    const res = (await request({
      url: `${API_CUSTOMER_GIO_HANG}/validate`,
      method: 'POST',
      data: { items },
    })) as AxiosResponse<DefaultResponse<GioHangValidateResponse>>
    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể kiểm tra giỏ hàng')
  }
}

export async function getVariantStock(variantId: string): Promise<VariantStockResponse> {
  try {
    const res = (await request({
      url: `${API_CUSTOMER_GIO_HANG}/stock/${variantId}`,
      method: 'GET',
    })) as AxiosResponse<DefaultResponse<VariantStockResponse>>
    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể lấy thông tin tồn kho')
  }
}

export async function getBanChay(limit = 8) {
  try {
    const res = (await request({
      url: `${API_CUSTOMER_SAN_PHAM}/ban-chay`,
      method: 'GET',
      params: { limit },
    })) as AxiosResponse<DefaultResponse<any[]>>
    return res.data.data || []
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải sản phẩm bán chạy')
  }
}

export async function getDotGiamGiaActive() {
  try {
    const res = (await request({
      url: `${API_CUSTOMER_SAN_PHAM}/dot-giam-gia`,
      method: 'GET',
    })) as AxiosResponse<DefaultResponse<any[]>>
    return res.data.data || []
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải đợt giảm giá')
  }
}
