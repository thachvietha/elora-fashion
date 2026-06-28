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
    throw new Error(error.response?.data?.message || 'Không thể tải lịch làm việc')
  }
}

export async function saveLichLam(data: SaveLichLamRequest): Promise<any> {
  try {
    const res = await request({ url: API_ADMIN_LICH_LAM, method: 'POST', data })
    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể cập nhật phân ca')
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
    throw new Error(error.response?.data?.message || 'Không thể sao chép lịch làm việc')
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

export async function downloadTemplateLichLam(): Promise<void> {
  try {
    const res = await request({
      url: `${API_ADMIN_LICH_LAM}/template`,
      method: 'GET',
      responseType: 'blob',
    })
    const url = window.URL.createObjectURL(new Blob([res.data]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', 'template_lich_lam_viec.xlsx')
    document.body.appendChild(link)
    link.click()
    link.remove()
    window.URL.revokeObjectURL(url)
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải template')
  }
}

export async function importLichLam(file: File): Promise<any> {
  try {
    const formData = new FormData()
    formData.append('file', file)
    const res = await request({
      url: `${API_ADMIN_LICH_LAM}/import`,
      method: 'POST',
      data: formData,
      headers: { 'Content-Type': 'multipart/form-data' },
    })
    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể import lịch làm việc')
  }
}