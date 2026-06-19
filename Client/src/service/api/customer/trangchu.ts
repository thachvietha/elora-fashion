import { API_CUSTOMER_TRANG_CHU } from '@/constants/url'
import type { AxiosResponse } from 'axios'
import type {
  ResponseList,
  PaginationParams,
  DefaultResponse,
  DataCombobox,
} from '@/typings/api/api.common'
import request from '@/service/request'

export interface SearchSanPhamBanHangOnlineRequest extends PaginationParams {
  tenOrMa?: string;


}
export interface HienThiSanPhamOnlineResponse {
  id: string; 
  orderNumber: number;
  maSanPham: string; 
  tenSanPham: string;
  duongDanAnh: string;
  soLuong: number; 
  trangThai: string | number; 
  giaTriGiamGia: number; 
  minGiaBan: number;
  maxGiaBan: number;
  minGiaBanSauGiam: number;
  maxGiaBanSauGiam: number;
}
export async function getAllSanPhamTrangChu(params: SearchSanPhamBanHangOnlineRequest) {
  try {
    const res = (await request({
      url: `${API_CUSTOMER_TRANG_CHU}`,
      method: 'GET',
      params,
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
    throw new Error(error.response?.data?.message || 'Không thể tải danh sách  sản phẩm online')
  }
}