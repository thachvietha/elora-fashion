import request from '@/service/request'

export interface GiaoCaResponse {
  id: string | null
  thoiGianNhanCa: string | null
  thoiGianKetThucCa: string | null
  tienDauCa: number | null
  tienMatHeThong: number | null
  ghiChu: string | null
  trangThaiGiaoCa: 'CHUA_NHAN' | 'DANG_LAM' | 'DA_KET_CA' | 'KHONG_NHAN_CA'
  nhanVienId: string | null
  hoVaTenNhanVien: string | null
  maNhanVien: string | null
  lichLamViecId: string | null
  tienMatBanGiaoCaTruoc: number
  tienChuyenKhoanBanGiaoCaTruoc: number
  doanhThuTamTinh: number | null
  tongTienMat: number | null
  tongTienChuyenKhoan: number | null
  tongTienHoan: number | null
  tongTienHoanMat?: number | null
  tongTienHoanChuyenKhoan?: number | null
  // Thời gian ca theo lịch phân công (trả về khi CHUA_NHAN, có lịch hôm nay)
  thoiGianBatDauCaLichPhan: string | null
  thoiGianKetThucCaLichPhan: string | null
  tenCaLam: string | null

  daXemKetCa?: boolean
  ketCaBatBuoc?: boolean
}

export interface NhanCaRequest {
  tienMat: number
  tienChuyenKhoan: number
  tongTien: number
}

export interface KetCaRequest {
  tienMatThucTe: number
  tienChuyenKhoanThucTe: number
  ghiChu: string
}

export interface LichSuHoatDongParams {
  page: number
  size: number
  keyword?: string | null
  tuNgay?: number
  denNgay?: number
  trangThai?: string | null
}

export function getCurrentGiaoCa() {
  return request({
    url: '/api/v1/admin/giao-ca/current',
    method: 'get',
  })
}

export function nhanCa(data: NhanCaRequest) {
  return request({
    url: '/api/v1/admin/giao-ca/nhan-ca',
    method: 'post',
    data,
  })
}

export function ketCa(data: KetCaRequest) {
  return request({
    url: '/api/v1/admin/giao-ca/ket-ca',
    method: 'post',
    data,
  })
}

export function forceClose(giaoCaId: string, lyDo: string) {
  return request({
    url: '/api/v1/admin/giao-ca/force-close',
    method: 'post',
    data: { giaoCaId, lyDo },
  })
}

export function getLichSuHoatDong(params: LichSuHoatDongParams) {
  return request({
    url: '/api/v1/admin/giao-ca/lich-su',
    method: 'get',
    params,
  })
}

export function getChuaXemKetCa() {
  return request({
    url: '/api/v1/admin/giao-ca/chua-xem-ket-ca',
    method: 'get',
  })
}

export function xacNhanDaXemKetCa(id: string) {
  return request({
    url: `/api/v1/admin/giao-ca/${id}/da-xem`,
    method: 'put',
  })
}
