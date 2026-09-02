import request from '@/service/request'
import type { AxiosResponse } from 'axios'
import type { DefaultResponse, PaginationParams } from '@/typings/api/api.common'
import { headerVe } from './traCuuVe'

export type TrangThaiDonHang =
  | 'CHO_XAC_NHAN'
  | 'DA_XAC_NHAN'
  | 'DANG_GIAO_HANG'
  | 'DA_GIAO_HANG'
  | 'DA_HOAN_THANH'
  | 'DA_HUY'

/**
 * Trạng thái mà khách hàng còn được tự huỷ đơn.
 * Khớp đúng rule của backend (CustomerHoaDonServiceImpl.huyDonHang / huyDonHangPublic):
 * từ Đã xác nhận trở đi admin đã trừ kho và chuẩn bị hàng nên khách không tự huỷ được nữa.
 * Mọi màn phía khách phải dùng chung hàm này để danh sách và chi tiết không lệch nhau.
 */
export const TRANG_THAI_CO_THE_HUY = ['CHO_XAC_NHAN', 'CHO_NHAP_HANG']

export function coTheHuyDon(trangThai?: string | null): boolean {
  return !!trangThai && TRANG_THAI_CO_THE_HUY.includes(trangThai)
}

export interface ParamsGetDonHangKhachHang extends PaginationParams {
  maHoaDon?: string
  trangThaiHoaDon?: TrangThaiDonHang | ''
}

export interface DonHangKhachHangResponse {
  id: string
  maHoaDon: string
  hoVaTen: string
  soDienThoai: string
  tongTienSauGiam: number
  phiVanChuyen: number
  trangThaiHoaDon: TrangThaiDonHang | string
  ngayTao: number
  soLuongSanPham: number
}

export interface LichSuHoaDonItem {
  hanhDong: string
  ghiChu?: string
  thoiGian?: number         // epoch millis
  tenNguoiThucHien?: string
  loaiNguoiThucHien?: 'KHACH_HANG' | 'NHAN_VIEN' | 'HE_THONG'
}

export interface ChiTietDonHangSanPham {
  hoaDonChiTietId: string
  sanPhamChiTietId: string
  sanPhamId: string
  tenSanPham: string
  tenMauSac: string
  tenKichCo: string
  soLuong: number
  soLuongTonKho: number
  donGia: number
  thanhTien: number
  anhSanPham?: string
}

export interface ChiTietDonHangResponse {
  id: string
  maHoaDon: string
  hoVaTenKhachHang: string
  soDienThoaiKhachHang: string
  emailKhachHang: string
  diaChiKhachHang: string
  ghiChu: string
  phiVanChuyen: number
  tongTienTruocGiam: number
  tongTienGiamGia: number
  tongTienSauGiam: number
  trangThaiHoaDon: TrangThaiDonHang | string
  ngayTao: number
  maPhieuGiamGia: string | null
  loaiGiamGia: 'PHAN_TRAM' | 'TIEM' | null   // PHAN_TRAM = %, TIEM = tiền cố định
  giaTriGiamGia: number | null                // giá trị giảm (vd: 10 = 10% hoặc 50000đ)
  loaiThanhToan: string | null   // TIEN_MAT | CHUYEN_KHOAN
  trangThaiThanhToan: string | null
  daDoiDiaChi: 'CHUA_DOI' | 'DA_DOI'
  sanPhamList: ChiTietDonHangSanPham[]
  lichSuList: LichSuHoaDonItem[]
}

export interface SuaThongTinGiaoHangRequest {
  hoVaTen?: string
  soDienThoai?: string
  email?: string
  diaChi?: string
  ghiChu?: string
  phiVanChuyen?: number
  tinhThanh?: string
  tinhThanhCode?: string
  quanHuyen?: string
  quanHuyenCode?: string
  phuongXa?: string
  phuongXaCode?: string
  diaChiChiTiet?: string
  phieuGiamGiaId?: string
}

// ─── API functions ────────────────────────────────────────────────────────────

export async function getDonHangKhachHang(params: ParamsGetDonHangKhachHang) {
  const res = (await request({
    url: '/api/v1/customer/hoa-don',
    method: 'GET',
    params,
  })) as AxiosResponse<DefaultResponse<{
    data: DonHangKhachHangResponse[]
    totalPages: number
    currentPage: number
    totalElements: number
  }>>
  return {
    items: res.data.data.data || [],
    totalItems: res.data.data.totalElements || 0,
    totalPages: res.data.data.totalPages || 0,
  }
}

export async function getChiTietDonHang(id: string): Promise<ChiTietDonHangResponse> {
  const res = await request({
    url: `/api/v1/customer/hoa-don/${id}`,
    method: 'GET',
  })
  return res.data.data as ChiTietDonHangResponse
}

export async function getSoLuongTheoTrangThai(): Promise<Record<string, number>> {
  const res = (await request({
    url: '/api/v1/customer/hoa-don/so-luong',
    method: 'GET',
  })) as AxiosResponse<DefaultResponse<Record<string, number>>>
  return res.data.data || {}
}

export async function huyDonHang(id: string, ghiChu: string) {
  const res = (await request({
    url: `/api/v1/customer/hoa-don/${id}/huy`,
    method: 'PUT',
    data: { ghiChu },
    headers: { 'Content-Type': 'application/json' },
  })) as AxiosResponse<DefaultResponse<any>>
  return res.data.data
}

export async function suaThongTinGiaoHang(id: string, req: SuaThongTinGiaoHangRequest) {
  const res = (await request({
    url: `/api/v1/customer/hoa-don/${id}/thong-tin-giao-hang`,
    method: 'PUT',
    data: req,
  })) as AxiosResponse<DefaultResponse<any>>
  return res.data.data
}

export interface CheckoutDataResponse {
  id: string
  maHoaDon: string
  hoVaTen: string
  soDienThoai: string
  email: string
  ghiChu: string
  diaChi: string
  phiVanChuyen: number
  tongTienSauGiam: number
  phieuGiamGiaId: string | null
  maPhieuGiamGia: string | null
  items: ChiTietDonHangSanPham[]
}

export async function getCheckoutData(id: string): Promise<CheckoutDataResponse> {
  const res = await request({
    url: `/api/v1/customer/hoa-don/${id}/checkout-data`,
    method: 'GET',
  })
  return res.data.data as CheckoutDataResponse
}

export async function getCheckoutDataPublic(id: string): Promise<CheckoutDataResponse> {
  const res = await request({
    url: `/api/v1/public/hoa-don/${id}/checkout-data`,
    method: 'GET',
    headers: headerVe(id),
  })
  return res.data.data as CheckoutDataResponse
}

export async function taoLaiUrlThanhToan(id: string, data?: SuaThongTinGiaoHangRequest): Promise<{ paymentUrl: string }> {
  const res = (await request({
    url: `/api/v1/customer/hoa-don/${id}/thanh-toan-lai`,
    method: 'PUT',
    data
  })) as AxiosResponse<DefaultResponse<{ paymentUrl: string }>>
  return res.data.data
}

export async function taoLaiUrlThanhToanPublic(id: string, data?: SuaThongTinGiaoHangRequest): Promise<{ paymentUrl: string }> {
  const res = (await request({
    url: `/api/v1/public/hoa-don/${id}/thanh-toan-lai`,
    method: 'PUT',
    data,
    headers: headerVe(id),
  })) as AxiosResponse<DefaultResponse<{ paymentUrl: string }>>
  return res.data.data
}
