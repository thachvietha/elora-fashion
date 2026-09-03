import { API_ADMIN_HOA_DON } from '@/constants/url'
import type { AxiosResponse } from 'axios'
import type {
  ResponseList,
  PaginationParams,
  DefaultResponse,
  DataCombobox,
} from '@/typings/api/api.common'
import request from '@/service/request'

export interface ParamsGetHoaDon extends PaginationParams {
  maHoaDon?: string
  ngayBatDau?: number
  ngayKetThuc?: number
  loaiHoaDon?: string
  trangThaiHoaDon?: string
  daHoanPhi?: string
}

export interface ParamsGetHoaDonExcel {
  maHoaDon?: string
  ngayBatDau?: number
  ngayKetThuc?: number
  loaiHoaDon?: string
  trangThaiHoaDon?: string
   daHoanPhi?:string
}
export interface HoaDonResponse {
  id: string;
  orderNumber: number;
  maHoaDon: string;
  hoVaTen: string;
  hoVaTenKhachHang: string;
  soDienThoaiKhachHang: string;
  loaiHoaDon: string;
  tongTienSauGiam: number;
  trangThaiHoaDon: string;
  ngayTao: number;
}
export async function getAllHoaDon(params: ParamsGetHoaDon) {
  try {
    const res = (await request({
      url: API_ADMIN_HOA_DON,
      method: 'GET',
      params,
    })) as AxiosResponse<
      DefaultResponse<{
        data: HoaDonResponse[]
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
    throw new Error(error.response?.data?.message || 'Không thể tải danh sách hóa đơn')
  }
}

export async function exportHoaDon(params: ParamsGetHoaDonExcel) {
  try {
    const res = await request({
      url: `${API_ADMIN_HOA_DON}/export-excel`,
      method: 'POST',
      params,
      responseType: 'blob',
    })

    return res
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể export hóa đơn')
  }
}

export interface LichSuTrangThaiHoaDonResponse {
  hanhDong: string;
  ghiChu: string;
  thoiGianHanhDong: string | Date;
  tenNguoiThucHien: string;
  loaiNguoiThucHien: string;
}

export interface HoaDonDetailResponse {
  maHoaDon: string;
  maPhieuGiamGia: string ;
  loaiGiamGia: 'TIEM' | 'PHAN_TRAM' ;
    giaTriGiamm: number;
  hoVaTenKhachHang: string;
  soDienThoaiKhachHang: string;
  diaChiKhachHang: string;
  emailKhachHang: string;
  loaiHoaDon: 'TAI_QUAY' | 'GIAO_HANG' | 'TRUC_TUYEN' | string;

  phiVanChuyen: number;
  ghiChu: string;
  tongTienTruocGiam: number;
  tongTienGiamGia: number;
  tongTienSauGiam: number;
  trangThaiHoaDon:
    | 'TAO_MOI'
    | 'CHO_NHAP_HANG'
    | 'CHO_XAC_NHAN'
    | 'DA_XAC_NHAN'
    | 'CHO_GIAO_HANG'
    | 'DANG_GIAO_HANG'
    | 'DA_GIAO_HANG'
    | 'DA_HOAN_THANH'
    | 'DA_HUY'
    | 'GAP_SU_CO'

    | string;
    daHoanPhi:   "CHUA_HOAN_PHI"|"DA_HOAN_PHI"
       daDoiDiaChi:   "CHUA_DOI"|"DA_DOI"
  ngayTao: number;
  nguoiTao: string;
  thoiGianHanhDong: LichSuTrangThaiHoaDonResponse[];
}

export async function getHoaDonById(id: string): Promise<HoaDonDetailResponse> {
  try {
    const res = await request({
      url: `${API_ADMIN_HOA_DON}/${id}`,
      method: 'GET',
    });
    return res.data.data as HoaDonDetailResponse;
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải chi tiết hóa đơn');
  }
}



export interface LichSuThanhToanHoaDonResponse {
  maGiaoDich: string;
  soTien: number;
  thoiGianThanhToan: string | Date;
  ghiChu: string;
  tenPhuongThuc: string;
  anhDaiDien: string;
  hinhThucThucTe: 'TIEN_MAT' | 'CHUYEN_KHOAN' ;
  trangThaiThanhToan: string;
}

export async function getLichSuThanhToanHoaDonById(id: string): Promise<LichSuThanhToanHoaDonResponse[]> {
  try {
    const res = await request({
      url: `${API_ADMIN_HOA_DON}/${id}/lich-su-thanh-toan`,
      method: 'GET',
    });
    return res.data.data as LichSuThanhToanHoaDonResponse[];
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải lịch sử thanh toán hóa đơn');
  }
}
export interface SanPhamChiTietHoaDonRequest extends PaginationParams {
  tenOrMa?: string;
  mauSacId?: string;
  kichCoId?: string;
  donGiaFrom?: number;
  donGiaTo?: number;

}

export interface SanPhamHoaDonChiTietResponse {
  orderNumber: number;
  maSanPham: string;
  tenSanPham: string;
  tenMauSac: string;
  tenKichCo: string;
  soLuong: number;
  donGia: number;
  thanhTien: number;
  maxDonGia: number;
}
export async function getSanPhamHoaDon(params: SanPhamChiTietHoaDonRequest, id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_HOA_DON}/${id}/san-pham`,
      method: 'GET',
      params,
    })) as AxiosResponse<
      DefaultResponse<{
        data: SanPhamHoaDonChiTietResponse[]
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
      maxDonGia: res.data.data.data?.[0]?.maxDonGia || 10000000,
    }
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải danh sách sản phẩm trong hóa đơn')
  }
}

export interface SearchLichSuHoaDonRequest extends PaginationParams {
  maOrTen?: string;
  hanhDong?: string;

}
export interface LichSuThacTacToanHoaDonResponse {
  orderNumber: number;
  id:string;
  nguoiTao: string;
  hanhDong: string;
  ghiChu: string;
thoiGianHanhDong: string | Date;
}


export async function getLichSuHoaDon(params: SearchLichSuHoaDonRequest, id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_HOA_DON}/${id}/lich-su-hoa-don`,
      method: 'GET',
      params,
    })) as AxiosResponse<
      DefaultResponse<{
        data: LichSuThacTacToanHoaDonResponse[]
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
    throw new Error(error.response?.data?.message || 'Không thể tải danh sách lịch sử trong hóa đơn')
  }
}


export async function getAllMauSacCombobox() {
  try {
    const res = (await request({
      url: `${API_ADMIN_HOA_DON}/mau-sac-combobox`,
      method: 'GET',

    })) as AxiosResponse<
      DefaultResponse<
      DataCombobox[]
      >
    >
    return res.data.data || [];
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải danh sách combobox màu sắc')
  }
}

export async function getAllKichCoCombobox() {
  try {
    const res = (await request({
      url: `${API_ADMIN_HOA_DON}/kich-co-combobox`,
      method: 'GET',

    })) as AxiosResponse<
      DefaultResponse<
      DataCombobox[]
      >
    >
    return res.data.data || [];
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải danh sách combobox kích cỡ')
  }
}

export async function inHoaDonAPI(id: string) {
  try {
    const res = await request({
      url: `${API_ADMIN_HOA_DON}/${id}/in-hoa-don`,
      method: 'GET',
      responseType: 'blob',
    })
    return res
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể in hóa đơn')
  }
}

export async function muaLaiAPI(id: string) {
  try {
    const res = await request({
      url: `${API_ADMIN_HOA_DON}/${id}/mua-lai`,
      method: 'POST',
    })
    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể mua lại hóa đơn')
  }
}

export interface ChuyentrangThaiHoaDonRequest {
  ghiChu: string;

}
export async function chuyenTTChoXacNhanSangDaXacNhan(id: string, data?: ChuyentrangThaiHoaDonRequest) {
  try {
    const res = (await request({
      url: `${API_ADMIN_HOA_DON}/${id}/da-xac-nhan`,
      method: 'PATCH',
      data,
    })) as AxiosResponse<DefaultResponse<any>>
    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể chuyển trạng thái sang đã xác nhận')
  }
}

export async function chuyenTTChoXacNhanSangChoNhapHang(id: string, data?: ChuyentrangThaiHoaDonRequest) {
  try {
    const res = (await request({
      url: `${API_ADMIN_HOA_DON}/${id}/cho-nhap-hang`,
      method: 'PATCH',
      data,
    })) as AxiosResponse<DefaultResponse<any>>
    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể chuyển trạng thái sang chờ nhập hàng')
  }
}

export async function chuyenTTDaXacNhanSangChoGiaoHang(id: string, data?: ChuyentrangThaiHoaDonRequest) {
  try {
    const res = (await request({
      url: `${API_ADMIN_HOA_DON}/${id}/cho-giao-hang`,
      method: 'PATCH',
       data,
    })) as AxiosResponse<DefaultResponse<any>>
    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể chuyển trạng thái sang chờ giao hàng')
  }
}

export async function chuyenTTChoGiaoHangSangDangGiaoHang(id: string, data?: ChuyentrangThaiHoaDonRequest) {
  try {
    const res = (await request({
      url: `${API_ADMIN_HOA_DON}/${id}/dang-giao-hang`,
      method: 'PATCH',
       data,
    })) as AxiosResponse<DefaultResponse<any>>
    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể chuyển trạng thái sang đang giao hàng')
  }
}

export async function chuyenTTDangGiaoHangSangDaGiaoHang(id: string, data?: ChuyentrangThaiHoaDonRequest) {
  try {
    const res = (await request({
      url: `${API_ADMIN_HOA_DON}/${id}/da-giao-hang`,
      method: 'PATCH',
       data,
    })) as AxiosResponse<DefaultResponse<any>>
    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể chuyển trạng thái sang đã giao hàng')
  }
}

export async function chuyenTTDaGiaoHangSangDaHoanThanh(id: string, data?: ChuyentrangThaiHoaDonRequest) {
  try {
    const res = (await request({
      url: `${API_ADMIN_HOA_DON}/${id}/da-hoan-thanh`,
      method: 'PATCH',
       data,
    })) as AxiosResponse<DefaultResponse<any>>
    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể chuyển trạng thái sang đã hoàn thành')
  }
}

export async function chuyenTTSangGapSuCo(id: string, data?: ChuyentrangThaiHoaDonRequest) {
  try {
    const res = (await request({
      url: `${API_ADMIN_HOA_DON}/${id}/gap-su-co`,
      method: 'PATCH',
      data,
    })) as AxiosResponse<DefaultResponse<any>>
    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể chuyển trạng thái sang sự cố giao hàng')
  }
}

export async function chuyenTTChoXacNhanSangHuy(id: string, data?: ChuyentrangThaiHoaDonRequest) {
  try {
    const res = (await request({
      url: `${API_ADMIN_HOA_DON}/${id}/da-huy`,
      method: 'PATCH',
       data,
    })) as AxiosResponse<DefaultResponse<any>>
    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể hủy hóa đơn')
  }
}
export async function hoanTienHoaDon(id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_HOA_DON}/${id}/hoan-tien`,
      method: 'PATCH',
    })) as AxiosResponse<DefaultResponse<any>>
    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể hoàn tiền hóa đơn')
  }
}



export interface ParamsGetHoaDonSoLuong  {
  maHoaDon?: string
  ngayBatDau?: number
  ngayKetThuc?: number
  loaiHoaDon?: string
  trangThaiHoaDon?: string
}

export interface HienThiSoLuongDonResponse {
    soLuongChoXacNhan: number;
    soLuongChoNhapHang: number;
    soLuongDaXacNhan: number;
    soLuongChoGiaoHang: number;
    soLuongDangGiaoHang: number;
    soLuongGapSuCo: number;
    soLuongDaGiaoHang: number;
    soLuongDaHoanThanh: number;
    soLuongDaHuy: number;
    soLuongDaHoanPhi: number;
}
export async function hienThiSoLuongTrangThai(params: ParamsGetHoaDonSoLuong) {
  try {
    const res = (await request({
      url: `${API_ADMIN_HOA_DON}/so-luong-trang-thai`,
      method: 'GET',
      params,

    })) as AxiosResponse<DefaultResponse<HienThiSoLuongDonResponse>>
    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể lấy số lượng trạng thái')
  }
}


export async function xacNhanCod(id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_HOA_DON}/${id}/xac-nhan-cod`,
      method: 'PATCH',
    })) as AxiosResponse<DefaultResponse<any>>
    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể xác nhận hóa đơn')
  }
}

export interface UpdateThongTinNguoiNhanRequest {
  hoVaTenKhachHang: string;

  soDienThoaiKhachHang: string;

  emailKhachHang: string;

  diaChiId?: string | null;
  diaChiKhachHang?: string | null;
  ghiChu: string;
}
export async function updateThongTinNguoiNhanHoaDon(id: string, data: UpdateThongTinNguoiNhanRequest) {
  try {
    const res = (await request({
      url: `${API_ADMIN_HOA_DON}/${id}/thay-doi-thong-tin`,
      method: 'PATCH',
      data

    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể thay đổi thông tin người nhận')
  }
}
