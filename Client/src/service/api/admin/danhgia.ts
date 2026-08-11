import request from '@/service/request'
import type { AxiosResponse } from 'axios'
import type { DefaultResponse, PaginationParams } from '@/typings/api/api.common'

const API_BASE = '/api/v1/admin/danh-gia'

// ========== TYPES ==========

export interface AdminSearchDanhGiaRequest extends PaginationParams {
  keyword?: string
  trangThai?: string // "HIEN_THI" | "AN" | "CHO_DUYET"
  aiKetQua?: string // "OK" | "BAD" | "SPAM"
  sanPhamId?: string
  soSao?: number
}

export interface AdminDanhGiaResponse {
  id: string
  sanPhamId: string
  tenSanPham: string
  khachHangId: string
  tenKhachHang: string
  emailKhachHang: string
  soSao: number
  noiDung: string
  anhUrls: string[]
  trangThaiDanhGia: string // "HIEN_THI" | "AN" | "CHO_DUYET"
  aiKetQua: string | null // "OK" | "BAD" | "SPAM" | null
  aiLyDo: string | null
  phanHoiAdmin: string | null
  ngayPhanHoi: number | null
  ngayTao: number
  ngayCapNhat: number
}

export interface AdminSuaTrangThaiRequest {
  trangThai: string
}

export interface AdminPhanHoiRequest {
  phanHoiAdmin: string
}

export interface AdminDanhGiaAiResponse {
  id: string
  phienChatId: string
  khachHangId: string
  tenKhachHang: string
  emailKhachHang: string
  soSao: number
  nhanXet: string | null
  ngayDanhGia: number
  thoiGianBatDau: number | null
  thoiGianKetThuc: number | null
}

export async function getAdminDanhSachDanhGiaAi(params: PaginationParams & { keyword?: string; soSao?: number }) {
  try {
    const res = (await request({
      url: `${API_BASE}/ai`,
      method: 'GET',
      params,
    })) as AxiosResponse<DefaultResponse<{
      content: AdminDanhGiaAiResponse[]
      totalPages: number
      totalElements: number
      number: number
      size: number
    }>>

    return {
      items: res.data.data.content || [],
      totalItems: res.data.data.totalElements || 0,
      totalPages: res.data.data.totalPages || 0,
    }
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải danh sách đánh giá AI')
  }
}

// ========== APIs ==========

/**
 * GET /api/v1/admin/danh-gia
 * Lấy danh sách đánh giá với filter
 */
export async function getAdminDanhSachDanhGia(params: AdminSearchDanhGiaRequest) {
  try {
    const res = (await request({
      url: API_BASE,
      method: 'GET',
      params,
    })) as AxiosResponse<
      DefaultResponse<{
        content: AdminDanhGiaResponse[]
        totalPages: number
        totalElements: number
        number: number
        size: number
      }>
    >

    return {
      items: res.data.data.content || [],
      totalItems: res.data.data.totalElements || 0,
      totalPages: res.data.data.totalPages || 0,
      currentPage: res.data.data.number || 0,
      size: res.data.data.size || 10,
    }
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải danh sách đánh giá')
  }
}

/**
 * GET /api/v1/admin/danh-gia/{id}
 * Lấy chi tiết đánh giá
 */
export async function getAdminDanhGiaDetail(id: string) {
  try {
    const res = (await request({
      url: `${API_BASE}/${id}`,
      method: 'GET',
    })) as AxiosResponse<DefaultResponse<AdminDanhGiaResponse>>

    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải chi tiết đánh giá')
  }
}

/**
 * PATCH /api/v1/admin/danh-gia/{id}/trang-thai
 * Đổi trạng thái
 */
export async function suaTrangThaiDanhGia(id: string, data: AdminSuaTrangThaiRequest) {
  try {
    const res = (await request({
      url: `${API_BASE}/${id}/trang-thai`,
      method: 'PATCH',
      data,
    })) as AxiosResponse<DefaultResponse<AdminDanhGiaResponse>>

    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể cập nhật trạng thái')
  }
}

/**
 * POST /api/v1/admin/danh-gia/{id}/phan-hoi
 * Phản hồi đánh giá
 */
export async function phanHoiDanhGia(id: string, data: AdminPhanHoiRequest) {
  try {
    const res = (await request({
      url: `${API_BASE}/${id}/phan-hoi`,
      method: 'POST',
      data,
    })) as AxiosResponse<DefaultResponse<AdminDanhGiaResponse>>

    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể gửi phản hồi')
  }
}

/**
 * DELETE /api/v1/admin/danh-gia/{id}
 * Xoá đánh giá
 */
export async function xoaDanhGia(id: string) {
  try {
    const res = (await request({
      url: `${API_BASE}/${id}`,
      method: 'DELETE',
    })) as AxiosResponse<DefaultResponse<any>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể xoá đánh giá')
  }
}

/**
 * GET /api/v1/admin/danh-gia/thong-ke/trang-thai
 * Thống kê theo trạng thái (badge)
 */
export async function getThongKeTrangThai() {
  try {
    const res = (await request({
      url: `${API_BASE}/thong-ke/trang-thai`,
      method: 'GET',
    })) as AxiosResponse<
      DefaultResponse<{
        HIEN_THI: number
        AN: number
        CHO_DUYET: number
      }>
    >

    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải thống kê')
  }
}
