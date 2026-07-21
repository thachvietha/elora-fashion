import { API_ADMIN_BAN_HANG } from '@/constants/url'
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

  soLuongSanPham: number;
  trangThaiHoaDon:
  | 'TAO_MOI'
  | 'CHO_XAC_NHAN'
  | 'DA_XAC_NHAN'
  | 'DANG_GIAO_HANG'
  | 'DA_GIAO_HANG'
  | 'DA_HOAN_THANH'
  | 'DA_HUY'

  | string;
  tongTienTruocGiam: number;
  hoVaTenKhachHang?: string;
  soDienThoaiKhachHang?: string;
  diaChiKhachHang?: string;
  emailKhachHang?: string;
  idKhachHang?: string;
  loaiHoaDon?: string;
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

    return res.data.data || []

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

    return res.data.data || []

  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải tạo hóa đơn')
  }
}


export async function xoaHoaDonCho(id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_BAN_HANG}/${id}`,
      method: 'PATCH',

    })) as AxiosResponse<
      DefaultResponse<
        any

      >
    >

    return res.data.data || []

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
export async function getAllKhachHangBanHang(params: ParamsGetKhachHangBanHang) {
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



export interface SearchSanPhamBanHangRequest extends PaginationParams {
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
  id: string;
  giaTriGiamGia: number;
  giaBanTrcGiam: number;
  giaBanSauGiam: number;
}
export async function getSanPhamChonGioHang(params: SearchSanPhamBanHangRequest) {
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


export interface ThemSanPhamGioHangRequest {
  sanPhamChiTietId: string;
  soLuong: number;
  themOrQuet: boolean;
}
export async function themSanPhamGioHang(data: ThemSanPhamGioHangRequest, id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_BAN_HANG}/${id}/add-gio-hang`,
      method: 'POST',
      data

    })) as AxiosResponse<
      DefaultResponse<
        any

      >
    >

    return res.data.data || []

  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể thêm sản phẩm vào giỏ hàng')
  }
}


export interface SearchSanPhamGioHangRequest extends PaginationParams {


}
export interface DanhSachSanPhamGioHangResponse {
  orderNumber: number;
  id: string;
  duongDanAnh: string;
  maSanPhamChiTiet: string;
  tenSanPham: string;
  tenMauSac: string;
  tenKichCo: string;
  donGia: number;
  soLuong: number;
  thanhTien: number;
  soLuongKho: number;
  giaBan: number;
  giaBanTruocGiam: number;
  giaTriGiamGia: number;
  ngayTao: number;
  dggId: string | null;
}
export async function getSanPhamGioHang(id: string, params: SearchSanPhamGioHangRequest) {
  try {
    const res = (await request({
      url: `${API_ADMIN_BAN_HANG}/${id}/gio-hang`,
      method: 'GET',
      params,
    })) as AxiosResponse<
      DefaultResponse<{
        data: DanhSachSanPhamGioHangResponse[]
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
    throw new Error(error.response?.data?.message || 'Không thể tải danh sách sản phẩm gio hàng ')
  }
}


export interface TangGiamSoLuongSanPhamGioHangRequest {
  soLuong: number
  isManualEdit: boolean
  addOrSub: boolean
}
export async function tangGiamSoLuongSanPhamGioHang(data: TangGiamSoLuongSanPhamGioHangRequest, id: string): Promise<{ soLuongKho: number }> {
  try {
    const res = await request({
      url: `${API_ADMIN_BAN_HANG}/${id}/them-so-luong`,
      method: 'PATCH',
      data,
    })
    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể cập nhật số lượng sản phẩm')
  }
}


export async function xoaSanPhamGioHang(ids: string[]) {
  try {
    const res = (await request({
      url: `${API_ADMIN_BAN_HANG}/xoa-san-pham-gio-hang`,
      method: 'POST',
      data: ids,
    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể xóa sản phẩm trong giỏ hàng')
  }
}


export async function defaultKhachHangLai(id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_BAN_HANG}/${id}/mac-dich-khach-hang`,
      method: 'PATCH',

    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể default khách hàng vãng lãi')
  }
}

export interface ChonKhachHangRequest {
  khachHangId: string
  loaiHoaDon: 'TAI_QUAY' | 'GIAO_HANG' | null
}

export interface ChonKhachHangResponse {

  hoVaTenKhachHang: string;

  soDienThoaiKhachHang: string;

  diaChiKhachHang: string;

  emailKhachHang: string;

}

export async function chonKhachHang(id: string, data: ChonKhachHangRequest) {
  try {
    const res = (await request({
      url: `${API_ADMIN_BAN_HANG}/${id}/chon-khach-hang`,
      method: 'PATCH',
      data

    })) as AxiosResponse<DefaultResponse<ChonKhachHangResponse>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể chọn khách hàng')
  }
}

export interface GoiYPggRequest{
  khachHangId: string;
}

export interface PhieuGiamGiaThichHopResponse {
  id: string;
  maPhieuGiamGia: string;
  tenPhieuGiamGia: string;
  loaiGiamGia: 'TIEM' | 'PHAN_TRAM',
  doiTuongApDung: 'TAT_CA' | 'CA_NHAN';
  giaTriGiam: number;
  giamToiDa: number | null;
  giaTriGiamToiThieu: number;
  soLuong: number | null;
  thoiGianKetThuc: string;
  trangThaiPhieuGiamGia: 'CHUA_KICH_HOAT' | 'DANG_AP_DUNG' | 'HET_HAN' | 'HET_LUOT';
  trangThai: number;
  trangThaiPhieuGiamGiaCaNhan?: string;
}


export interface PhieuGiamGiaGoiYResponse extends PhieuGiamGiaThichHopResponse {
  goiYMuaThem: number;
}

export interface PhieuGiamGiaBanHangResponse {
  phieuGiamGiaThichHopResponse: PhieuGiamGiaThichHopResponse | null;
  phieuGiamGiaGoiYResponseList: PhieuGiamGiaGoiYResponse[];
}

export async function getGoiYPgg(id: string,params: GoiYPggRequest) {
  try {
    const res = (await request({
      url: `${API_ADMIN_BAN_HANG}/${id}/goi-y-pgg`,
      method: 'GET',
      params


    })) as AxiosResponse<DefaultResponse<PhieuGiamGiaBanHangResponse>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể gợi ý pgg')
  }
}

export interface PhuongThucThanhToanResponse {
  id: string
  tenPhuongThuc: string
  anhDaiDien: string
}
export async function getAllPTTT() {
  try {
    const res = (await request({
      url: `${API_ADMIN_BAN_HANG}/pttt`,
      method: 'GET'


    })) as AxiosResponse<DefaultResponse<PhuongThucThanhToanResponse[]>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể hiện thị pttt')
  }
}


export interface DiaChiKhachHangBanHangResponse {
  id: string
  diaChiChiTiet: string;

  diaChiMacDinh: boolean;

  maTinhThanh: string;

  tinhThanh: string;

  maPhuongXa: string;

  phuongXa: string


}

export interface KhachHangInfoResponse {
  id: string
  hoVaTenKhachHang: string;
  soDienThoaiKhachHang: string;
  emailKhachHang: string;
  idKhachHang?: string;
  ghiChu: string;
  diaChiKhachHang?: string;
  diaChiList: {
    data: DiaChiKhachHangBanHangResponse[];
    totalPages: number;
    currentPage: number;
    totalElements: number;
  };
}
export interface SearchChinhSuaThongTinRequest extends PaginationParams {
}
export async function getAllTTChinhSuaKhachHang(id: string, params: SearchChinhSuaThongTinRequest) {
  try {
    const res = (await request({
      url: `${API_ADMIN_BAN_HANG}/${id}/thong-tin-chinh-sua`,
      method: 'GET',
      params

    })) as AxiosResponse<DefaultResponse<KhachHangInfoResponse>>

    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể hiện thị thông tin khách hàng')
  }
}


export interface AddDiaChiKhachHangBanHangRequest {
  maTinhThanh: string;
  maPhuongXa: string;
  tinhThanh: string;
  phuongXa: string;
  diaChiChiTiet: string;

}

export async function addDiaChiBanHang(id: string, data: AddDiaChiKhachHangBanHangRequest) {
  try {
    const res = (await request({
      url: `${API_ADMIN_BAN_HANG}/${id}/them-dia-chi-giao-hang`,
      method: 'POST',
      data

    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể thêm địa chỉ giao hàng')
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


export async function updateThongTinNguoiNhan(id: string, data: UpdateThongTinNguoiNhanRequest) {
  try {
    const res = (await request({
      url: `${API_ADMIN_BAN_HANG}/${id}/chinh-sua-nguoi-nhan`,
      method: 'PATCH',
      data

    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể thêm địa chỉ giao hàng')
  }
}


export interface ThanhToanHoaDonRequest {
  phuongThucThanhToanId: string;
  phiVanChuyen: number | null;
  phieuGiamGiaId: string | null;
  soTienGiamGia: number;
  giaTriGiam?: number | null;
  giamToiDa?: number | null;
  giaTriGiamToiThieu?: number | null;
  loaiGiamGia?: string | null;
  doiTuongApDung?: string | null;
  loaiHoaDon: 'TAI_QUAY' | 'GIAO_HANG';
  tienMat: number | null;
  tienCk: number | null;
  caHai: boolean;

    tinhThanh: string;
    phuongXa: string;
    diaChiChiTiet: string;
    tongTienHangFrontend?: number | null;
}


export async function thanhToan(id: string, data: ThanhToanHoaDonRequest) {
  try {
    const res = (await request({
      url: `${API_ADMIN_BAN_HANG}/${id}/thanh-toan`,
      method: 'PATCH',
      data

    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể thanh toán hóa đơn')
  }
}

export async function updateLoaiHoaDon(id: string, loaiHoaDon: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_BAN_HANG}/${id}/loai-hoa-don`,
      method: 'PATCH',
      data: { loaiHoaDon }
    })) as AxiosResponse<DefaultResponse<null>>
    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể cập nhật loại hóa đơn')
  }
}


export interface CheckPggAndDggRequest {
  dggId: string[] | null;
}
export async function checkPgg(id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_BAN_HANG}/${id}/check-pgg`,
      method: 'GET',
      



    })) as AxiosResponse<DefaultResponse<PhieuGiamGiaThichHopResponse | null>>

    return res.data.data
  } catch (error: any) {
  
    throw new Error(error.response?.data?.message || 'Không thể hiện thị thông tin phiếu giảm giá ')
  }
}



export interface CheckPggAndDggRequest {
  dggId: string[] | null;
}
export interface CheckDotGiamGiaResponse {
    maDotGiamGia: string;
    tenDotGiamGia: string;
    giaTriGiamGia: number;
    ngayKetThuc: string; 
    trangThaiDotGiamGia: string; 
    trangThai: string; 
}
export async function checkDgg(data: CheckPggAndDggRequest) {
  try {
    const res = (await request({
      url: `${API_ADMIN_BAN_HANG}/check-dgg`,
      method: 'POST',
      data



    })) as AxiosResponse<DefaultResponse<CheckDotGiamGiaResponse | null>>

    return res.data.data
  } catch (error: any) {
    if (error.response?.data) {
      throw error.response.data;
    }
    throw new Error(error.response?.data?.message || 'Không thể hiện thị thông tin dgg')
  }
}


export async function checkThongTin(id: string, data: ThanhToanHoaDonRequest) {
  try {
    const res = (await request({
      url: `${API_ADMIN_BAN_HANG}/${id}/check-thong-tin`,
      method: 'POST',
      data

    })) as AxiosResponse<DefaultResponse<null>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể check')
  }
}

export interface BroadcastVNPayRequest {
  amount: number;
  orderCode: string;
  paymentUrl: string;
  action: 'SHOW' | 'CLOSE' | 'SUCCESS';
  
  customerName?: string;
  customerPhone?: string;
  customerAddress?: string;
  customerEmail?: string;
  deliveryType?: string;
  shippingFee?: number;
  discountVoucher?: string;
  discountDescription?: string;
  discountAmount?: number;
  totalBeforeDiscount?: number;
  totalAfterDiscount?: number;
}

export async function broadcastVNPay(idHoaDon: string, data: BroadcastVNPayRequest) {
  try {
    const res = await request({
      url: `${API_ADMIN_BAN_HANG}/${idHoaDon}/broadcast-vnpay`,
      method: 'POST',
      data
    });
    return res.data;
  } catch (error: any) {
    console.error('Lỗi broadcast VNPay:', error);
  }
}