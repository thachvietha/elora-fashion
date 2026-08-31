import { API_CUSTOMER_SAN_PHAM } from '@/constants/url'
import type { AxiosResponse } from 'axios'
import type {
  PaginationParams,
  DefaultResponse,
} from '@/typings/api/api.common'
import request from '@/service/request'

function buildProductSearchParams(params: SearchSanPhamFilterRequest) {
  const searchParams = new URLSearchParams()
  Object.entries(params).forEach(([key, value]) => {
    if (value === undefined || value === null || value === '') return
    if (Array.isArray(value)) {
      value.forEach(item => searchParams.append(key, String(item)))
      return
    }
    searchParams.append(key, String(value))
  })
  return searchParams
}
export interface SearchSanPhamFilterRequest extends PaginationParams {
  tenOrMa?: string
  thuongHieuIds?: string[]
  kichCoIds?: string[]
  mauSacIds?: string[]
  chatLieuIds?: string[]
  coAoIds?: string[]
  tayAoIds?: string[]
  kieuDangIds?: string[]
  minGia?: number
  maxGia?: number
  dotGiamGiaId?: string
}

export interface HienThiSanPhamOnlineResponse {
  id: string
  orderNumber: number
  maSanPham: string
  tenSanPham: string
  duongDanAnh: string
  soLuong: number
  trangThai: string | number
  giaTriGiamGia: number
  minGiaBan: number
  maxGiaBan: number
  minGiaBanSauGiam: number
  maxGiaBanSauGiam: number
  tongDaBan?: number
}

export interface AttributeOption {
  id: string
  ma: string
  ten: string
  extra?: string
}

export interface CustomerFilterOptionsResponse {
  thuongHieu: AttributeOption[]
  kichCo: AttributeOption[]
  mauSac: AttributeOption[]
  chatLieu: AttributeOption[]
  coAo: AttributeOption[]
  tayAo: AttributeOption[]
  kieuDang: AttributeOption[]
}

export interface SanPhamChiTietDto {
  id: string
  maSanPhamChiTiet: string
  soLuong: number
  giaBan: number
  giaBanSauGiam: number
  mauSacId: string
  tenMauSac: string
  maMauHex: string
  kichCoId: string
  tenKichCo: string
  listHinhAnh?: string[]
}

export interface CustomerSanPhamDetailResponse {
  id: string
  maSanPham: string
  tenSanPham: string
  moTa: string
  trangThai: number // 0 = ACTIVE, 1 = INACTIVE
  tenThuongHieu: string
  tenXuatXu: string
  tenChatLieu: string
  tenCoAo: string
  tenTayAo: string
  bienTheList: SanPhamChiTietDto[]
  listHinhAnh: string[]
}

export async function getDanhSachSanPham(params: SearchSanPhamFilterRequest) {
  try {
    const res = (await request({
      url: `${API_CUSTOMER_SAN_PHAM}`,
      method: 'GET',
      params: buildProductSearchParams(params),
    })) as AxiosResponse<
      DefaultResponse<{
        data: HienThiSanPhamOnlineResponse[]
        totalPages: number
        currentPage: number
        totalElements: number
      }>
    >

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

export async function getBoLoc() {
  try {
    const res = (await request({
      url: `${API_CUSTOMER_SAN_PHAM}/bo-loc`,
      method: 'GET',
    })) as AxiosResponse<DefaultResponse<CustomerFilterOptionsResponse>>

    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải bộ lọc sản phẩm')
  }
}

export async function getChiTietSanPham(id: string) {
  try {
    const res = (await request({
      url: `${API_CUSTOMER_SAN_PHAM}/${id}`,
      method: 'GET',
    })) as AxiosResponse<DefaultResponse<CustomerSanPhamDetailResponse>>

    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải chi tiết sản phẩm')
  }
}
