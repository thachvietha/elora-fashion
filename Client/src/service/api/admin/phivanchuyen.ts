import { API_SHIPPING } from '@/constants/url'
import type { AxiosResponse } from 'axios'
import type {
    ResponseList,
    PaginationParams,
    DefaultResponse,
    DataCombobox,
} from '@/typings/api/api.common'
import request from '@/service/request'


export interface ShippingFeeRequest {
  address: string   // Địa chỉ chi tiết: "Vũ Xá"
  district: string      // Phường/Xã: "Phường Đồng Văn"
  province: string  // Tỉnh/TP: "Ninh Bình"
}
export interface Fee {
     name: string
  fee: number
}
export interface ShippingFeeResponse {
 fee:Fee

}
export async function tinhPhiVanChuyen(params: ShippingFeeRequest) {
  try {
    const res = (await request({
      url: `${API_SHIPPING}/fee`,
      method: 'GET',
      params,
    })) as AxiosResponse<DefaultResponse<ShippingFeeResponse>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tính phí vận chuyển')
  }
}