import request from '@/service/request'
import type { AxiosResponse } from 'axios'
import type { DefaultResponse, PaginationParams } from '@/typings/api/api.common'

const API_BASE = '/api/v1/customer/danh-gia'
const API_PUBLIC = '/api/v1/public/danh-gia'

// ========== TYPES ==========

export interface GuiDanhGiaRequest {
  sanPhamId: string
  hoaDonId: string
  soSao: number // 1-5
  noiDung: string
  anhUrls?: string[] // URLs đã upload Cloudinary
}

export interface SuaDanhGiaRequest {
  soSao: number
  noiDung: string
  anhUrls?: string[]
}

export interface DanhGiaResponse {
  id: string
  tenKhachHang: string // masked: "Nguy***ng"
  soSao: number
  noiDung: string
  anhUrls: string[]
  phanHoiAdmin: string | null
  ngayPhanHoi: number | null
  ngayTao: number
  laOfMine: boolean // true nếu là chủ review
}

export interface ThongKeDanhGiaResponse {
  diemTrungBinh: number // e.g. 4.3
  soLuongDanhGia: number // e.g. 28
  phanBo: Record<number, number> // { 5: 18, 4: 6, 3: 3, 2: 1, 1: 0 }
}

export interface KiemTraDanhGiaResponse {
  daMua: boolean
  daDanhGia: boolean
  danhGiaId?: string
  hoaDonId?: string
  ngayHoanThanh?: number
}

export interface GetDanhSachParams extends PaginationParams {
  soSao?: number // Filter theo số sao (1-5)
}

// ========== CUSTOMER APIs (JWT required) ==========

/**
 * POST /api/v1/customer/danh-gia
 * Gửi đánh giá mới
 */
export async function guiDanhGia(data: GuiDanhGiaRequest) {
  try {
    const res = (await request({
      url: API_BASE,
      method: 'POST',
      data,
    })) as AxiosResponse<DefaultResponse<DanhGiaResponse>>

    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể gửi đánh giá')
  }
}

/**
 * PUT /api/v1/customer/danh-gia/{id}
 * Sửa đánh giá (AI chạy lại)
 */
export async function suaDanhGia(id: string, data: SuaDanhGiaRequest) {
  try {
    const res = (await request({
      url: `${API_BASE}/${id}`,
      method: 'PUT',
      data,
    })) as AxiosResponse<DefaultResponse<DanhGiaResponse>>

    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể cập nhật đánh giá')
  }
}

/**
 * DELETE /api/v1/customer/danh-gia/{id}
 * Xoá đánh giá của mình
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
 * GET /api/v1/customer/danh-gia/kiem-tra/{sanPhamId}?hoaDonId=...
 * Kiểm tra: { daMua, daDanhGia, danhGiaId?, hoaDonId? }
 *
 * Quyền viết đánh giá gắn với một đơn hàng cụ thể (mỗi lần mua đánh giá một lần), nên không
 * truyền hoaDonId thì server chỉ trả về quyền xem.
 */
export async function kiemTraDanhGia(sanPhamId: string, hoaDonId?: string) {
  try {
    const res = (await request({
      url: `${API_BASE}/kiem-tra/${sanPhamId}`,
      method: 'GET',
      params: hoaDonId ? { hoaDonId } : undefined,
    })) as AxiosResponse<DefaultResponse<KiemTraDanhGiaResponse>>

    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể kiểm tra đánh giá')
  }
}

// ========== PUBLIC APIs (no auth) ==========

/**
 * GET /api/v1/public/danh-gia/{sanPhamId}
 * Danh sách đánh giá (phân trang, filter sao)
 */
export async function getDanhSachDanhGia(sanPhamId: string, params: GetDanhSachParams) {
  try {
    const res = (await request({
      url: `${API_PUBLIC}/${sanPhamId}`,
      method: 'GET',
      params,
    })) as AxiosResponse<
      DefaultResponse<{
        content: DanhGiaResponse[]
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
 * GET /api/v1/public/danh-gia/{sanPhamId}/thong-ke
 * Điểm TB + phân bố sao
 */
export async function getThongKeDanhGia(sanPhamId: string) {
  try {
    const res = (await request({
      url: `${API_PUBLIC}/${sanPhamId}/thong-ke`,
      method: 'GET',
    })) as AxiosResponse<DefaultResponse<ThongKeDanhGiaResponse>>

    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải thống kê đánh giá')
  }
}
