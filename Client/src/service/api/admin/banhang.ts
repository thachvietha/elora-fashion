import { API_ADMIN_BAN_HANG} from '@/constants/url'
import type { AxiosResponse } from 'axios'
import type {
  ResponseList,
  PaginationParams,
  DefaultResponse,
  DataCombobox,
} from '@/typings/api/api.common'
import request from '@/service/request'


export interface DanhSachHoaDonChoResponse {
  id: string;
  maHoaDon: string;
 
  soluongSanPham: number;
   trangThaiHoaDon: 
    | 'TAO_MOI' 
    | 'CHO_XAC_NHAN' 
    | 'DA_XAC_NHAN' 
    | 'DANG_GIAO_HANG' 
    | 'DA_GIAO_HANG' 
    | 'DA_HOAN_THANH' 
    | 'DA_HUY' 

    | string; 
 
}
export async function getAllHoaDonCho() {
  try {
    const res = (await request({
      url: API_ADMIN_BAN_HANG,
      method: 'GET',
     
    })) as AxiosResponse<
      DefaultResponse<
       DanhSachHoaDonChoResponse[]
      
      >
    >

    return  res.data.data|| []
     
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải danh sách hóa đơn chờ')
  }
}


export async function taoHoaDonCho() {
  try {
    const res = (await request({
      url: API_ADMIN_BAN_HANG,
      method: 'POST',

    })) as AxiosResponse<
      DefaultResponse<
      any
      
      >
    >

    return  res.data.data || []
     
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải tạo hóa đơn')
  }
}


export async function xoaHoaDonCho(id:string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_BAN_HANG}/${id}`,
      method: 'PATCH',

    })) as AxiosResponse<
      DefaultResponse<
      any
      
      >
    >

    return  res.data.data || []
     
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể xóa hóa đơn')
  }
}




export interface ParamsGetKhachHangBanHang extends PaginationParams {
  tenOrSdt?: string
}


export interface KhachHangBanHangResponse {
  id: string;
  orderNumber: number;

  hoVaTen: string;
  soDienThoai: string;
  email: string;

  diaChiId: string;
  diaChiChiTiet: string;

  maTinhThanh: string;
  tinhThanh: string;

  maPhuongXa: string;
  phuongXa: string;

  diaChiMacDinh: boolean;
}
export async function getAllKhachHangBanHang(params:  ParamsGetKhachHangBanHang) {
  try {
    const res = (await request({
      url: `${API_ADMIN_BAN_HANG}/khach-hang`,
      method: 'GET',
      params,
    })) as AxiosResponse<
      DefaultResponse<{
        data: KhachHangBanHangResponse[]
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
    throw new Error(error.response?.data?.message || 'Không thể tải danh sách khách hàng bán hàng')
  }
}


export interface AddKhachHangBanHangRequest {
  id: string
  hoVaTen: string
  soDienThoai: string
  email: string
  ngaySinh: string
  gioiTinh: string
  diaChiRequests: Object
}
export async function addKhachHangBanHang(data: AddKhachHangBanHangRequest) {
  try {
    const res = await request({
      url: `${API_ADMIN_BAN_HANG}/khach-hang`,
      method: 'POST',
      data, // gửi JSON
    })

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể thêm khách hàng')
  }
}



export interface ThemSanPhamGioHangRequest extends PaginationParams {
  tenOrMa?: string;
  mauSacId?: string;
  kichCoId?: string;
  donGiaForm?: number;
  donGiaTo?: number;

}

export interface SanPhamChonGioHangResponse {
  orderNumber: number; 
  maSanPhamChiTiet: string;
  tenSanPham: string;
  duongDanAnh: string;
  tenMauSac: string;
  tenKichCo: string;
  soLuong: number;
  giaBan: number;
  maxGiaBan: number;
}
export async function getSanPhamChonGioHang(params: ThemSanPhamGioHangRequest) {
  try {
    const res = (await request({
      url: `${API_ADMIN_BAN_HANG}/san-pham`,
      method: 'GET',
      params,
    })) as AxiosResponse<
      DefaultResponse<{
        data: SanPhamChonGioHangResponse[]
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
    throw new Error(error.response?.data?.message || 'Không thể tải danh sách sản phẩm ')
  }
}
