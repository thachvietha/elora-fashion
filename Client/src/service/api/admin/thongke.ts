import request from '@/service/request'
import type { AxiosResponse } from 'axios'


export interface TongQuanDTO {
  tongDon: number;
  tongDoanhThu: number;       // CHỈ tính đơn DA_HOAN_THANH
  doanhThuDuKien: number;     // đơn đang xử lý (chưa hoàn thành, chưa hủy)
  tongDoanhSo: number;        // tổng giá trị trước giảm giá (mọi đơn chưa hủy)
  homNayDoanhThu: number;
  homNayDon: number;
  tuanNayDoanhThu: number;
  tuanNayDon: number;
  thangNayDoanhThu: number;
  thangNayDon: number;
  namNayDoanhThu: number;
  namNayDon: number;
}

export interface DoanhThuDTO {
  labels: string[];
  values: number[];
}

export interface TrangThaiDonDTO {
  trangThai: string;
  count: number;
  pct: number;
}

export interface TopSanPhamDTO {
  ten: string;
  sku: string;
  soLuong: number;
  doanhThu: number;
}

export interface KichCoDTO {
  size: string;
  soLuong: number;
  pct: number;
}

export interface PhuongThucThanhToanDTO {
  tienMat: number;
  chuyenKhoan: number;
}

interface ResponseObject<T> {
  data: T;
  status: string | number;
  message?: string;
}

export const TRANG_THAI_MAP: Record<string, { label: string; color: string }> = {

  CHO_XAC_NHAN:   { label: 'Chờ xác nhận',   color: '#3b82f6' },   // xanh dương
  DA_XAC_NHAN:    { label: 'Đã xác nhận',    color: '#8b5cf6' },   // tím
  CHO_GIAO_HANG:  { label: 'Chờ giao hàng',  color: '#f97316' },   // cam đậm
  DANG_GIAO_HANG: { label: 'Đang giao hàng', color: '#0ea5e9' },   // xanh da trời
  DA_GIAO_HANG:   { label: 'Đã giao hàng',   color: '#046847' },   // xanh lục
  DA_HOAN_THANH:  { label: 'Hoàn thành',     color: '#2ac061' },   // xanh lá tươi
  DA_HUY:         { label: 'Đã hủy',         color: '#ef4444' },   // đỏ
  CHO_NHAP_HANG:  { label: 'Chờ nhập hàng',  color: '#eab308' },   // vàng
  GAP_SU_CO:      { label: 'Gặp sự cố',      color: '#f43f5e' },   // đỏ hồng
};

// ==================== Helper: timestamp → yyyy-MM-dd ====================
export function toISODate(timestamp: number): string {
  const d = new Date(timestamp);
  const yyyy = d.getFullYear();
  const mm = String(d.getMonth() + 1).padStart(2, '0');
  const dd = String(d.getDate()).padStart(2, '0');
  return `${yyyy}-${mm}-${dd}`;
}

// ==================== Service ====================
const API_PREFIX = '/api/admin/thong-ke';

export const thongKeService = {
  async getTongQuan(tuNgay: string, denNgay: string): Promise<TongQuanDTO> {
    const res = await request.get<ResponseObject<TongQuanDTO>>(`${API_PREFIX}/tong-quan`, {
      params: { tuNgay, denNgay },
    });
    return res.data.data;
  },

  async getDoanhThuTheoNgay(tuNgay: string, denNgay: string): Promise<DoanhThuDTO> {
    const res = await request.get<ResponseObject<DoanhThuDTO>>(`${API_PREFIX}/doanh-thu`, {
      params: { tuNgay, denNgay },
    });
    return res.data.data;
  },

  async getTrangThaiDon(tuNgay: string, denNgay: string): Promise<TrangThaiDonDTO[]> {
    const res = await request.get<ResponseObject<TrangThaiDonDTO[]>>(`${API_PREFIX}/trang-thai-don`, {
      params: { tuNgay, denNgay },
    });
    return res.data.data;
  },
  async getTopSanPham(tuNgay: string, denNgay: string): Promise<TopSanPhamDTO[]> {
    const res = await request.get<ResponseObject<TopSanPhamDTO[]>>(`${API_PREFIX}/top-san-pham`, {
      params: { tuNgay, denNgay },
    });
    return res.data.data;
  },

  async getKichCo(tuNgay: string, denNgay: string): Promise<KichCoDTO[]> {
    const res = await request.get<ResponseObject<KichCoDTO[]>>(`${API_PREFIX}/kich-co`, {
      params: { tuNgay, denNgay },
    });
    return res.data.data;
  },

  async getPhuongThucThanhToan(tuNgay: string, denNgay: string): Promise<PhuongThucThanhToanDTO> {
    const res = await request.get<ResponseObject<PhuongThucThanhToanDTO>>(`${API_PREFIX}/phuong-thuc-thanh-toan`, {
      params: { tuNgay, denNgay },
    });
    return res.data.data;
  },

// ==================== Xuất Excel báo cáo thống kê (Backend - Apache POI) ====================
  // Gọi API backend, nhận về file .xlsx dạng binary (blob), đã style sẵn (màu nâu,
  // border, freeze pane) đồng bộ với các file xuất Excel khác trong hệ thống
  // (Danh sách hóa đơn, Lịch làm việc). KHÔNG build file ở phía client nữa.
  async xuatExcelThongKe(tuNgay: string, denNgay: string): Promise<Blob> {
    const res = await request.get(`${API_PREFIX}/xuat-excel`, {
      params: { tuNgay, denNgay },
      responseType: 'blob',
    });
    return res.data as Blob;
  },
};
