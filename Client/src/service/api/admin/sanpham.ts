import { API_ADMIN_SAN_PHAM } from '@/constants/url'
import request from '@/service/request'
import type { AxiosResponse } from 'axios'
import type { DefaultResponse } from '@/typings/api/api.common'

export interface SanPhamParams {
  page?: number
  size?: number
  keyword?: string
  chatLieuId?: string
  thuongHieuId?: string
  xuatXuId?: string
  trangThai?: number | null
}

export interface SanPhamResponse {
  orderNumber: number
  id: string
  maSanPham: string
  tenSanPham: string
  thuongHieuId: string
  tenThuongHieu: string
  chatLieuId: string
  tenChatLieu: string
  xuatXuId: string
  tenXuatXu: string
  soLuongTon: number
  minGiaBan?: number
  maxGiaBan?: number
  giaTriGiamGia?: number
  tenDotGiamGia?: string
  trangThai: number
}

type PageableData<T> = {
  data: T[]
  totalPages: number
  currentPage: number
  totalElements: number
}

export async function getAllSanPham(params: SanPhamParams) {
  try {
    const res = (await request({
      url: API_ADMIN_SAN_PHAM,
      method: 'GET',
      params,
    })) as AxiosResponse<DefaultResponse<PageableData<SanPhamResponse>>>

    return {
      items: res.data.data.data || [],
      totalItems: res.data.data.totalElements || 0,
      totalPages: res.data.data.totalPages || 0,
      currentPage: params.page || 1,
    }
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải danh sách sản phẩm')
  }
}

export async function changeStatusSanPham(id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_SAN_PHAM}/${id}/trang-thai`,
      method: 'PATCH',
    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể đổi trạng thái sản phẩm')
  }
}

export async function exportSanPham(params: SanPhamParams) {
  try {
    return await request({
      url: `${API_ADMIN_SAN_PHAM}/export-excel`,
      method: 'POST',
      params,
      responseType: 'blob',
    })
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể xuất Excel sản phẩm')
  }
}


export interface AddSanPhamRequest {
  tenSanPham: string
  moTa?: string
  thuongHieuId?: string
  xuatXuId?: string
  chatLieuId?: string
  coAoId?: string
  tayAoId?: string
  khoaId?: string
  hoaTietId?: string
  chiTietList: ChiTietSanPhamRequest[]
}

export interface ChiTietSanPhamRequest {
  mauSacId: string
  kichCoId: string
  soLuong: number
  giaBan: number
  danhSachAnh?: string[]
}

export async function addSanPham(data: AddSanPhamRequest) {
  try {
    const res = (await request({
      url: API_ADMIN_SAN_PHAM,
      method: 'POST',
      data,
    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tạo sản phẩm')
  }
}

export async function updateSanPhamVaBienThe(id: string, data: AddSanPhamRequest) {
  try {
    const res = (await request({
      url: `${API_ADMIN_SAN_PHAM}/${id}`,
      method: 'PUT',
      data,
    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể cập nhật sản phẩm và biến thể')
  }
}

export interface SanPhamDetailResponse {
  id: string
  maSanPham: string
  tenSanPham: string
  moTa: string
  thuongHieuId: string
  tenThuongHieu: string
  xuatXuId: string
  tenXuatXu: string
  chatLieuId: string
  tenChatLieu: string
  coAoId: string
  tenCoAo: string
  tayAoId: string
  tenTayAo: string
  khoaId: string
  tenKhoa: string
  hoaTietId: string
  tenHoaTiet: string
  trangThai: number
}

export async function getSanPhamDetail(id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_SAN_PHAM}/${id}`,
      method: 'GET',
    })) as AxiosResponse<DefaultResponse<SanPhamDetailResponse>>

    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải chi tiết sản phẩm')
  }
}

export async function getSanPhamByTen(tenSanPham: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_SAN_PHAM}/theo-ten`,
      method: 'GET',
      params: { tenSanPham },
    })) as AxiosResponse<DefaultResponse<{
      exists: boolean
      id?: string
      tenSanPham?: string
    }>>

    const result = res.data.data
    if (!result.exists || !result.id || !result.tenSanPham)
      return null

    return {
      id: result.id,
      tenSanPham: result.tenSanPham,
    }
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tìm sản phẩm theo tên')
  }
}

export interface SanPhamTuongTuResponse {
  id: string
  maSanPham?: string
  tenSanPham: string
  soBienTheDaTonTai: number
  soBienTheMoi: number
}

export async function getSanPhamCungThuocTinh(data: AddSanPhamRequest) {
  try {
    const res = (await request({
      url: `${API_ADMIN_SAN_PHAM}/kiem-tra-thuoc-tinh`,
      method: 'POST',
      data,
    })) as AxiosResponse<DefaultResponse<{
      exists: boolean
      id?: string
      maSanPham?: string
      tenSanPham?: string
      soBienTheDaTonTai?: number
      soBienTheMoi?: number
    }>>

    const result = res.data.data
    if (!result.exists || !result.id || !result.tenSanPham)
      return null

    return {
      id: result.id,
      maSanPham: result.maSanPham,
      tenSanPham: result.tenSanPham,
      soBienTheDaTonTai: result.soBienTheDaTonTai || 0,
      soBienTheMoi: result.soBienTheMoi || 0,
    } as SanPhamTuongTuResponse
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể kiểm tra sản phẩm cùng thuộc tính')
  }
}

export interface SanPhamChiTietParams {
  page?: number
  size?: number
  keyword?: string
  mauSacId?: string
  kichCoId?: string
  trangThai?: number | null
  giaMin?: number
  giaMax?: number
}

export interface SanPhamChiTietResponse {
  orderNumber: number
  id: string
  maSanPhamChiTiet: string
  sanPhamId: string
  maSanPham: string
  tenSanPham: string
  mauSacId: string
  tenMauSac: string
  kichCoId: string
  tenKichCo: string
  soLuong: number
  giaBan: number
  anhSanPham: string
  trangThai: number
  // Thông tin đợt giảm giá
  giaTriGiamGia?: number
  giaSauGiam?: number
  tenDotGiamGia?: string
}

export async function getAllSanPhamChiTiet(id: string, params: SanPhamChiTietParams) {
  try {
    const res = (await request({
      url: `${API_ADMIN_SAN_PHAM}/${id}/chi-tiet`,
      method: 'GET',
      params,
    })) as AxiosResponse<DefaultResponse<PageableData<SanPhamChiTietResponse>>>

    return {
      items: res.data.data.data || [],
      totalItems: res.data.data.totalElements || 0,
      totalPages: res.data.data.totalPages || 0,
      currentPage: params.page || 1,
    }
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải danh sách chi tiết sản phẩm')
  }
}

export interface AddSanPhamChiTietRequest {
  mauSacId: string
  kichCoId: string
  soLuong: number
  giaBan: number
  danhSachAnh?: string[]
  anhSanPham?: string
}

export async function addSanPhamChiTiet(sanPhamId: string, data: AddSanPhamChiTietRequest) {
  try {
    const res = (await request({
      url: `${API_ADMIN_SAN_PHAM}/${sanPhamId}/chi-tiet`,
      method: 'POST',
      data,
    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể thêm biến thể')
  }
}

export interface SanPhamChiTietDetailResponse {
  id: string
  maSanPhamChiTiet: string
  sanPhamId: string
  maSanPham: string
  tenSanPham: string
  thuongHieuId: string
  tenThuongHieu: string
  chatLieuId: string
  tenChatLieu: string
  coAoId: string
  tenCoAo: string
  tayAoId: string
  tenTayAo: string
  xuatXuId: string
  tenXuatXu: string
  khoaId: string
  tenKhoa: string
  kieuDangId: string
  tenKieuDang: string
  hoaTietId: string
  tenHoaTiet: string
  mauSacId: string
  tenMauSac: string
  kichCoId: string
  tenKichCo: string
  giaBan: number
  soLuong: number
  moTa: string
  anhSanPham: string
  danhSachAnh: string[]
  qrCode: string
  trangThai: number
}

export async function getSanPhamChiTietDetail(id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_SAN_PHAM}/chi-tiet/${id}`,
      method: 'GET',
    })) as AxiosResponse<DefaultResponse<SanPhamChiTietDetailResponse>>

    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải chi tiết biến thể')
  }
}

export interface UpdateSanPhamChiTietRequest {
  thuongHieuId?: string
  chatLieuId?: string
  coAoId?: string
  tayAoId?: string
  xuatXuId?: string
  khoaId?: string
  kieuDangId?: string
  hoaTietId?: string
  mauSacId?: string
  kichCoId?: string
  giaBan?: number
  soLuong?: number
  moTa?: string
  danhSachAnh?: string[]
  anhSanPham?: string
}

export async function updateSanPhamChiTiet(id: string, data: UpdateSanPhamChiTietRequest) {
  try {
    const res = (await request({
      url: `${API_ADMIN_SAN_PHAM}/chi-tiet/${id}`,
      method: 'PUT',
      data,
    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể cập nhật biến thể')
  }
}

export async function deleteSanPhamChiTiet(id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_SAN_PHAM}/chi-tiet/${id}`,
      method: 'DELETE',
    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể xóa biến thể')
  }
}

/** Bật/tắt trạng thái kinh doanh của một biến thể (đảo chiều được, khác với xoá một chiều). */
export async function changeStatusSanPhamChiTiet(id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_SAN_PHAM}/chi-tiet/${id}/trang-thai`,
      method: 'PATCH',
    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể đổi trạng thái biến thể')
  }
}

export async function getToanBoSanPhamChiTiet(params: SanPhamChiTietParams) {
  try {
    const res = (await request({
      url: `${API_ADMIN_SAN_PHAM}/toan-bo-chi-tiet`,
      method: 'GET',
      params,
    })) as AxiosResponse<DefaultResponse<PageableData<SanPhamChiTietResponse>>>

    return {
      items: res.data.data.data || [],
      totalItems: res.data.data.totalElements || 0,
      totalPages: res.data.data.totalPages || 0,
      currentPage: params.page || 1,
    }
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải danh sách biến thể')
  }
}

export interface StatusCountResponse {
  soLuongKinhDoanh: number
  soLuongNgungKinhDoanh: number
}

export async function hienThiSoLuongTrangThaiSanPham(params: Omit<SanPhamParams, 'page' | 'size' | 'trangThai'>) {
  try {
    const res = (await request({
      url: `${API_ADMIN_SAN_PHAM}/so-luong-trang-thai`,
      method: 'GET',
      params,
    })) as AxiosResponse<DefaultResponse<StatusCountResponse>>

    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải số lượng trạng thái')
  }
}

export async function hienThiSoLuongTrangThaiBienThe(sanPhamId: string, params?: Omit<SanPhamChiTietParams, 'page' | 'size' | 'trangThai'>) {
  try {
    const res = (await request({
      url: `${API_ADMIN_SAN_PHAM}/${sanPhamId}/chi-tiet/so-luong-trang-thai`,
      method: 'GET',
      params,
    })) as AxiosResponse<DefaultResponse<StatusCountResponse>>

    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải số lượng trạng thái biến thể')
  }
}

export async function getMaxGiaBanBySanPhamId(sanPhamId: string): Promise<number> {
  try {
    const res = (await request({
      url: `${API_ADMIN_SAN_PHAM}/${sanPhamId}/chi-tiet/gia-max`,
      method: 'GET',
    })) as AxiosResponse<DefaultResponse<number>>
    return res.data.data || 0
  } catch {
    return 0
  }
}

export async function getMaxGiaBan(): Promise<number> {
  try {
    const res = (await request({
      url: `${API_ADMIN_SAN_PHAM}/toan-bo-chi-tiet/gia-max`,
      method: 'GET',
    })) as AxiosResponse<DefaultResponse<number>>
    return res.data.data || 0
  } catch {
    return 0
  }
}

export async function hienThiSoLuongTrangThaiToanBoBienThe(params?: Omit<SanPhamChiTietParams, 'page' | 'size' | 'trangThai'>) {
  try {
    const res = (await request({
      url: `${API_ADMIN_SAN_PHAM}/toan-bo-chi-tiet/so-luong-trang-thai`,
      method: 'GET',
      params,
    })) as AxiosResponse<DefaultResponse<StatusCountResponse>>

    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải số lượng trạng thái toàn bộ biến thể')
  }
}
