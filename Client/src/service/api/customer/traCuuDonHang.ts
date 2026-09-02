import request from '@/service/request'
import type { AxiosResponse } from 'axios'
import type { DefaultResponse } from '@/typings/api/api.common'
import type { ChiTietDonHangResponse, SuaThongTinGiaoHangRequest } from '@/service/api/customer/donhang'
import { headerVe, luuVe } from './traCuuVe'

export interface DonHangTraCuuItem {
  id: string
  maHoaDon: string
  hoVaTen: string
  soDienThoai: string
  tongTienSauGiam: number
  phiVanChuyen: number
  trangThaiHoaDon: string
  ngayTao: number
  soLuongSanPham: number
}

/**
 * Tra cứu đơn của khách vãng lai theo mã đơn, khớp chính xác, trả về đúng một đơn.
 * Vé kèm theo được lưu lại để dùng cho các thao tác sau (xem chi tiết, huỷ, sửa, thanh toán lại).
 */
export async function traCuuDonHang(maHoaDon: string) {
  const res = (await request({
    url: '/api/v1/public/hoa-don/tra-cuu',
    method: 'GET',
    params: { maHoaDon },
  })) as AxiosResponse<DefaultResponse<{ donHang: DonHangTraCuuItem; traCuuToken: string }>>

  const donHang = res.data.data?.donHang ?? null
  if (donHang) luuVe(donHang.id, res.data.data?.traCuuToken)
  return donHang
}

export async function getPublicOrderDetail(id: string): Promise<ChiTietDonHangResponse> {
  const res = (await request({
    url: `/api/v1/public/hoa-don/${id}`,
    method: 'GET',
    headers: headerVe(id),
  })) as AxiosResponse<DefaultResponse<ChiTietDonHangResponse>>
  return res.data.data
}

export async function huyDonHangPublic(id: string, ghiChu: string) {
  const res = (await request({
    url: `/api/v1/public/hoa-don/${id}/huy`,
    method: 'PUT',
    data: { ghiChu },
    headers: { 'Content-Type': 'application/json', ...headerVe(id) },
  })) as AxiosResponse<DefaultResponse<any>>
  return res.data.data
}

export async function taoLaiUrlThanhToanPublic(id: string): Promise<{ paymentUrl: string }> {
  const res = (await request({
    url: `/api/v1/public/hoa-don/${id}/thanh-toan-lai`,
    method: 'PUT',
    headers: headerVe(id),
  })) as AxiosResponse<DefaultResponse<{ paymentUrl: string }>>
  return res.data.data
}

export async function suaThongTinGiaoHangPublic(id: string, req: SuaThongTinGiaoHangRequest) {
  const res = (await request({
    url: `/api/v1/public/hoa-don/${id}/thong-tin-giao-hang`,
    method: 'PUT',
    data: req,
    headers: headerVe(id),
  })) as AxiosResponse<DefaultResponse<any>>
  return res.data.data
}

export async function getPendingCheckoutPublic(id: string): Promise<{ id: string; maHoaDon: string; tongTien: string } | null> {
  try {
    const res = (await request({
      url: `/api/v1/public/hoa-don/${id}/pending`,
      method: 'GET',
      headers: headerVe(id),
    })) as AxiosResponse<DefaultResponse<{ id: string; maHoaDon: string; tongTien: string }>>
    return res.data.data
  } catch {
    return null
  }
}
