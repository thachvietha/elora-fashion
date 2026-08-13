// Entity namespace cho các type của phiếu giảm giá
declare namespace Entity {
  // User types (từ code mẫu)
  interface User {
    id?: number
    userName: string
    age: number
    gender: 0 | 1
    email: string
    role: string[]
    status: 0 | 1
    address?: string
    phone?: string
    createTime?: string
  }

  // PhieuGiamGia types
  interface PhieuGiamGia {
    id?: number
    maPhieuGiamGia?: string
    tenPhieuGiamGia: string
    loaiGiamGia: EntityLoaiGiamGia
    doiTuongApDung: EntityDoiTuongApDung
    giaTriGiam: number
    giamToiDa: number
    giaTriGiamToiThieu: number
    soLuong: number | null
    soLuongSuDung?: number
    thoiGianBatDau: number | null
    thoiGianKetThuc: number | null
    ghiChu?: string
    trangThaiPhieuGiamGia: EntityTrangThaiPhieuGiamGia
  }
}

type EntityLoaiGiamGia = 'PHAN_TRAM' | 'TIEN'
type EntityDoiTuongApDung = 'TAT_CA' | 'CA_NHAN'
type EntityTrangThaiPhieuGiamGia =
  | 'CHUA_KICH_HOAT' // Phiếu đã tạo nhưng chưa cho phép sử dụng
  | 'DANG_AP_DUNG' // Phiếu đang có hiệu lực
  | 'HET_HAN' // Phiếu đã quá thời gian sử dụng
  | 'HET_LUOT' // Phiếu đã dùng hết số lần cho phép

// Constants cho label hiển thị
export const LoaiGiamGiaLabel: Record<EntityLoaiGiamGia, string> = {
  PHAN_TRAM: 'Giảm theo %',
  TIEN: 'Giảm tiền',
}

export const DoiTuongApDungLabel: Record<EntityDoiTuongApDung, string> = {
  TAT_CA: 'Công khai',
  CA_NHAN: 'Riêng tư',
}

export const TrangThaiPhieuGiamGiaLabel: Record<EntityTrangThaiPhieuGiamGia, string> = {
  CHUA_KICH_HOAT: 'Chưa kích hoạt',
  DANG_AP_DUNG: 'Đang áp dụng',
  HET_HAN: 'Hết hạn',
  HET_LUOT: 'Hết lượt',
}

// Helper functions
export const formatLoaiGiamGia = (loai: EntityLoaiGiamGia): string => {
  return LoaiGiamGiaLabel[loai] || loai
}

export const formatDoiTuongApDung = (doiTuong: EntityDoiTuongApDung): string => {
  return DoiTuongApDungLabel[doiTuong] || doiTuong
}

export const formatTrangThai = (trangThai: EntityTrangThaiPhieuGiamGia): string => {
  return TrangThaiPhieuGiamGiaLabel[trangThai] || trangThai
}
