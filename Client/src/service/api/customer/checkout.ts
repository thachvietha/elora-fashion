import request from '@/service/request'
import { API_SHIPPING } from '@/constants/url'
import type { AxiosResponse } from 'axios'
import type { DefaultResponse } from '@/typings/api/api.common'

export interface CheckoutItem {
  productDetailId: string
  quantity: number
}

export interface CustomerCheckoutRequest {
  hoVaTen: string
  soDienThoai: string
  email: string
  ghiChu: string
  tinhThanh: string
  tinhThanhCode: string
  quanHuyen: string
  quanHuyenCode: string
  phuongXa: string
  phuongXaCode: string
  diaChiChiTiet: string
  paymentMethod: 'COD' | 'VNPAY'
  phieuGiamGiaId: string | null
  phiVanChuyen: number
  items: CheckoutItem[]
}

export interface CustomerCheckoutResponse {
  orderId: string
  orderCode: string
  paymentUrl: string
  totalAmount: number
  /** Vé tra cứu, chỉ có với đơn của khách vãng lai; khách đã đăng nhập thì null */
  traCuuToken: string | null
}

export interface VoucherResponse {
  id: string
  maPhieuGiamGia: string
  tenPhieuGiamGia: string
  loaiGiamGia: 'TIEM' | 'PHAN_TRAM'
  giaTriGiam: number
  giamToiDa: number
  giaTriGiamToiThieu: number
  soLuong: number
  moTa: string
}

export interface CheckoutPreviewItem {
  productDetailId: string
  tenSanPham: string
  mauSac: string | null
  kichCo: string | null
  soLuong: number
  soLuongTonKho: number
  /** Đơn giá server sẽ thực sự tính (đã áp dụng đợt giảm giá đang diễn ra nếu có) */
  donGia: number
  giaBanGoc: number
  thanhTien: number
  conKinhDoanh: boolean
  duTonKho: boolean
  /** Tên các đợt giảm giá đang áp cho biến thể; rỗng nghĩa là đang bán theo giá gốc */
  dotGiamGiaDangApDung: string[] | null
}

export interface CheckoutPreviewResponse {
  items: CheckoutPreviewItem[]
  tongTienTruocGiam: number
  tienGiamVoucher: number
  tongTienSauGiam: number
  voucherHopLe: boolean
  /** Mã phiếu giảm giá đang chọn, để cảnh báo nói rõ phiếu nào */
  maPhieuGiamGia: string | null
  /** Cách phiếu tính tiền, ví dụ "giảm 10% tổng tiền hàng, tối đa 50.000đ" */
  moTaGiamGia: string | null
  voucherLyDo: string | null
  loiChanDon: string | null
}

/**
 * Tính lại đơn hàng theo dữ liệu mới nhất trên server (giá, đợt giảm giá, tồn kho, phiếu giảm giá)
 * mà không tạo hoá đơn — dùng để đối chiếu ngay trước khi khách bấm đặt hàng.
 */
export async function previewCheckout(data: CustomerCheckoutRequest) {
  try {
    const res = (await request({
      url: '/api/v1/customer/checkout/preview',
      method: 'POST',
      data,
    })) as AxiosResponse<DefaultResponse<CheckoutPreviewResponse>>
    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể kiểm tra lại đơn hàng')
  }
}

export async function submitCheckout(data: CustomerCheckoutRequest) {
  try {
    const res = (await request({
      url: '/api/v1/customer/checkout',
      method: 'POST',
      data,
    })) as AxiosResponse<DefaultResponse<CustomerCheckoutResponse>>
    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Có lỗi xảy ra khi đặt hàng')
  }
}

export async function getCheckoutVouchers() {
  try {
    const res = (await request({
      url: '/api/v1/customer/checkout/vouchers',
      method: 'GET',
    })) as AxiosResponse<DefaultResponse<VoucherResponse[]>>
    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải danh sách mã giảm giá')
  }
}

export async function getShippingFee(params: { province: string; district: string }) {
  try {
    const res = (await request({
      url: `${API_SHIPPING}/fee`,
      method: 'GET',
      params,
    })) as AxiosResponse<DefaultResponse<{ fee?: { fee?: number } }>>
    
    if (res.data && res.data.data && res.data.data.fee) {
      return res.data.data.fee.fee || 0;
    }
    return 0;
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tính phí vận chuyển')
  }
}
