import { API_ADMIN_LICH_LAM } from '@/constants/url'
import type { AxiosResponse } from 'axios'
import type { DefaultResponse } from '@/typings/api/api.common'
import request from '@/service/request'

export interface NhanVienInfo {
  id: string
  maNhanVien: string
  hoVaTen: string
  anhNhanVien: string
  soDienThoai: string
  email: string
}

export interface LichLamResponse {
  id: string
  ngayLamViec: string
  moTa: string
  caLamId: string
  tenCaLam: string
  thoiGianBatDau: string
  thoiGianKetThuc: string
  maMau: string
  nhanViens: NhanVienInfo[]
}

export interface SaveLichLamRequest {
  ngayLamViec: string
  caLamId: string
  nhanVienIds: string[]
  moTa?: string
}

export async function getLichLam(startDate: string, endDate: string): Promise<LichLamResponse[]> {
  try {
    const res = (await request({
      url: API_ADMIN_LICH_LAM,
      method: 'GET',
      params: { startDate, endDate },
    })) as AxiosResponse<DefaultResponse<LichLamResponse[]>>
    return res.data.data || []
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'KhÃ´ng thá»ƒ táº£i lá»‹ch lÃ m viá»‡c')
  }
}

export async function saveLichLam(data: SaveLichLamRequest): Promise<any> {
  try {
    const res = await request({
      url: API_ADMIN_LICH_LAM,
      method: 'POST',
      data,
    })
    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'KhÃ´ng thá»ƒ cáº­p nháº­t phÃ¢n ca')
  }
}

export async function copyPreviousWeek(currentWeekStartDate: string): Promise<any> {
  try {
    const res = await request({
      url: `${API_ADMIN_LICH_LAM}/sao-chep`,
      method: 'POST',
      data: { currentWeekStartDate },
    })
    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'KhÃ´ng thá»ƒ sao chÃ©p lá»‹ch lÃ m viá»‡c')
  }
}

export async function copyPreviousMonth(currentMonthStartDate: string): Promise<any> {
  try {
    const res = await request({
      url: `${API_ADMIN_LICH_LAM}/sao-chep-thang`,
      method: 'POST',
      data: { currentMonthStartDate },
    })
    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể sao chép lịch làm việc')
  }
}
