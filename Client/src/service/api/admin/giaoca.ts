import request from '@/service/request'

export interface GiaoCaResponse {
  id: string
  thoiGianNhanCa: string
  thoiGianKetThucCa: string
  tienDauCa: number
  tienMatHeThong: number

  ghiChu: string
  trangThaiGiaoCa: string
  nhanVienId: string
  hoVaTenNhanVien: string
  maNhanVien: string
  lichLamViecId: string
  tienMatBanGiaoCaTruoc: number
  doanhThuTamTinh: number
  tongTienMat: number
  tongTienChuyenKhoan: number
  tongTienHoan: number
  // Thời gian ca theo lịch phân công (trả về khi CHUA_NHAN, có lịch hôm nay)
  thoiGianBatDauCaLichPhan: string | null
  thoiGianKetThucCaLichPhan: string | null
  tenCaLam: string | null

  daXemKetCa?: boolean
}

export function getCurrentGiaoCa() {
  return request({
    url: '/api/v1/admin/giao-ca/current',
    method: 'get'
  })
}

export function nhanCa(data: { tienMat: number; tienChuyenKhoan: number; tongTien: number }) {
  return request({
    url: '/api/v1/admin/giao-ca/nhan-ca',
    method: 'post',
    data
  })
}

export function ketCa(data: { tienMatThucTe: number; ghiChu: string }) {
  return request({
    url: '/api/v1/admin/giao-ca/ket-ca',
    method: 'post',
    data
  })
}

export function forceClose(id: string) {
  return request({
    url: `/api/v1/admin/giao-ca/force-close/${id}`,
    method: 'post'
  })
}

export function getLichSuHoatDong(params: any) {
  return request({
    url: '/api/v1/admin/giao-ca/lich-su',
    method: 'get',
    params
  })
}

export function getChuaXemKetCa() {
  return request({
    url: '/api/v1/admin/giao-ca/chua-xem-ket-ca',
    method: 'get'
  })
}

export function xacNhanDaXemKetCa(id: string) {
  return request({
    url: `/api/v1/admin/giao-ca/${id}/da-xem`,
    method: 'put'
  })
}
