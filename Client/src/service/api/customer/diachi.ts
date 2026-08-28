import request from '@/service/request'
import type { AxiosResponse } from 'axios'
import type { DefaultResponse } from '@/typings/api/api.common'

export interface CustomerDiaChiResponse {
  id: string
  maTinhThanh: string
  tinhThanh: string
  maPhuongXa: string
  phuongXa: string
  diaChiChiTiet: string
  diaChiMacDinh: boolean
}

export interface CustomerDiaChiRequest {
  maTinhThanh: string
  tinhThanh: string
  maPhuongXa: string
  phuongXa: string
  diaChiChiTiet: string
  diaChiMacDinh?: boolean
}

export async function getCustomerAddresses(): Promise<CustomerDiaChiResponse[]> {
  try {
    const res = (await request({
      url: '/api/v1/customer/dia-chi',
      method: 'GET',
    })) as AxiosResponse<DefaultResponse<CustomerDiaChiResponse[]>>
    return res.data.data || []
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải danh sách địa chỉ')
  }
}

export async function createCustomerAddress(data: CustomerDiaChiRequest): Promise<CustomerDiaChiResponse> {
  try {
    const res = (await request({
      url: '/api/v1/customer/dia-chi',
      method: 'POST',
      data,
    })) as AxiosResponse<DefaultResponse<CustomerDiaChiResponse>>
    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể lưu địa chỉ')
  }
}

export async function updateCustomerAddress(
  id: string,
  data: CustomerDiaChiRequest
): Promise<CustomerDiaChiResponse> {
  try {
    const res = (await request({
      url: `/api/v1/customer/dia-chi/${id}`,
      method: 'PUT',
      data,
    })) as AxiosResponse<DefaultResponse<CustomerDiaChiResponse>>
    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể cập nhật địa chỉ')
  }
}

export async function setCustomerDefaultAddress(id: string): Promise<void> {
  try {
    await request({
      url: `/api/v1/customer/dia-chi/set-mac-dinh/${id}`,
      method: 'PUT',
    })
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể đặt làm địa chỉ mặc định')
  }
}

export async function deleteCustomerAddress(id: string): Promise<void> {
  try {
    await request({
      url: `/api/v1/customer/dia-chi/${id}`,
      method: 'DELETE',
    })
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể xóa địa chỉ')
  }
}
