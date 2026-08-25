import { API_ADMIN_KHACH_HANG, API_CLOUD_UPLOAD } from '@/constants/url'
import type { AxiosResponse } from 'axios'
import type {
  ResponseList,
  PaginationParams,
  DefaultResponse,
  DataCombobox,
} from '@/typings/api/api.common'
import request from '@/service/request'

export interface ParamsGetCustomers extends PaginationParams {
  hoVaTenSdtEmail?: string
  status?: number
  ngaySinh?: string
  gioiTinh?: string
}
export interface ParamsGetCustomersExportExcel {
  hoVaTenSdtEmail?: string
  status?: number
  ngaySinh?: string
  gioiTinh?: string
}
export interface KhachHangResponse extends ResponseList {
  orderNumber: number
  id: string
  maKhachHang: string
  hoVaTen: string
  ngaySinh: string
  gioiTinh: string
  soDienThoai: string
  email: string
  anhKhachHang: string
  trangThai: number
  diaChiId: string
  diaChiChiTiet: string
  diaChiMacDinh: boolean
  maTinhThanh: string
  tinhThanh: string
  maPhuongXa: string
  phuongXa: string
}
export interface ParamsGetLichSuCustomers extends PaginationParams {
  loaiHoaDon?: string
  tongCong?: number
  ngayXuatFrom?: string
  ngayXuatTo?: string
  trangThaiHoaDon?: string
}

export interface LichSuKhachHangResponse extends ResponseList {
  orderNumber: number
  id: string
  loaiHoaDon: string
  maHoaDon: string
  trangThaiHoaDon: string
  ngayXuatHoaDon: string
  tongCong: number
  tongTienTruocGiam: number
  soTienGiamGia: number
}
export interface DetailKhachHangResponse extends ResponseList {
  id: string
  hoVaTen: string
  ngaySinh: string
  gioiTinh: string
  soDienThoai: string
  email: string
  anhKhachHang: string
  trangThai: number
  diaChiList: DiaChiResponse[]
}
export interface AddAndUpdateKhachHangRequest {
  id: string
  hoVaTen: string
  soDienThoai: string
  email: string
  ngaySinh: string
  gioiTinh: string
  anhKhachHang: string
  diaChiIds: string[]
  removeAvatar: boolean
}

export async function getAllCustomers(params: ParamsGetCustomers) {
  try {
    const res = (await request({
      url: API_ADMIN_KHACH_HANG,
      method: 'GET',
      params,
    })) as AxiosResponse<
      DefaultResponse<{
        data: KhachHangResponse[]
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
    throw new Error(error.response?.data?.message || 'Không thể tải danh sách khách hàng')
  }
}

export async function getAllLichSuCustomers(params: ParamsGetLichSuCustomers, id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_KHACH_HANG}/${id}/lich-su`,
      method: 'GET',
      params,
    })) as AxiosResponse<
      DefaultResponse<{
        data: LichSuKhachHangResponse[]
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
    throw new Error(error.response?.data?.message || 'Không thể tải danh sách khách hàng')
  }
}

export async function getDetailCustomers(id: string, params?: ParamsGetCustomers) {
  try {
    const res = (await request({
      url: `${API_ADMIN_KHACH_HANG}/${id}`,
      method: 'GET',
      params,
    })) as AxiosResponse<DefaultResponse<DetailKhachHangResponse>>

    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải thông tin khách hàng')
  }
}

export async function changeStatusKhachHang(id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_KHACH_HANG}/change-status-khach-hang/${id}`,
      method: 'PUT',
    })) as AxiosResponse<DefaultResponse<any>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể thay đổi trạng thái khách hàng')
  }
}

export async function addKhachHang(data: AddAndUpdateKhachHangRequest) {
  try {
    const res = await request({
      url: `${API_ADMIN_KHACH_HANG}/add-khach-hang`,
      method: 'POST',
      data,
    })

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể thêm khách hàng')
  }
}

export async function updateKhachHang(data: AddAndUpdateKhachHangRequest, id: string) {
  try {
    const res = await request({
      url: `${API_ADMIN_KHACH_HANG}/update-khach-hang/${id}`,
      method: 'PUT',
      data,
    })

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể cập nhật khách hàng')
  }
}

export interface TinhReponse {
  code: number
  name: string
  division_type: string
  codename: string
  phone_code: number
}

export interface QuanHuyenPhuongXaReponse {
  code: number
  name: string
  division_type: string
  codename: string
  province_code: number
}

const PROVINCE_API = 'https://provinces.open-api.vn/api/v2'

let localProvincesData: TinhReponse[] | null = null;

async function fetchLocalProvinces() {
  if (!localProvincesData) {
    const res = await fetch('/data/provinces_fallback.json');
    if (!res.ok) throw new Error('Không tìm thấy file địa chỉ dự phòng');
    localProvincesData = await res.json();
  }
  return localProvincesData;
}

export async function fetchTinhThanhPho(): Promise<TinhReponse[]> {
  try {
    const res = await fetch(`${PROVINCE_API}/`)
    if (!res.ok) throw new Error('HTTP ' + res.status)
    return await res.json()
  } catch (error: any) {
    console.warn('API Tỉnh thành lỗi, dùng dữ liệu dự phòng (sáp nhập mới):', error.message)
    try {
      const data = await fetchLocalProvinces();
      return (data as any).map((p: any) => ({
        code: p.code,
        name: p.name,
        division_type: p.division_type,
        codename: p.codename,
        phone_code: p.phone_code
      }));
    } catch (fallbackErr) {
      throw new Error('Không thể tải danh sách tỉnh thành: ' + error.message)
    }
  }
}

export async function fetchPhuongXaQuanHuyen(
  provinceCode: number | string
): Promise<QuanHuyenPhuongXaReponse[]> {
  try {
    const res = await fetch(`${PROVINCE_API}/p/${provinceCode}?depth=2`)
    if (!res.ok) throw new Error('HTTP ' + res.status)
    const data: TinhReponse & { wards: QuanHuyenPhuongXaReponse[] } = await res.json()
    return data.wards || []
  } catch (error: any) {
    console.warn('API Phường/Xã lỗi, dùng dữ liệu dự phòng:', error.message)
    try {
      const data = await fetchLocalProvinces();
      const province = (data as any).find((p: any) => p.code == provinceCode);
      return province?.wards || [];
    } catch (fallbackErr) {
      throw new Error('Không thể tải danh sách phường xã: ' + error.message)
    }
  }
}

export async function fetchSearchDiaChiCu(legacyName: string): Promise<QuanHuyenPhuongXaReponse[]> {
  try {
    const res = await fetch(
      `${PROVINCE_API}/w/from-legacy/?legacy_name=${encodeURIComponent(legacyName)}`
    )
    if (!res.ok) throw new Error('HTTP ' + res.status)
    const data = await res.json()
    return Array.isArray(data) ? data : [data]
  } catch (error: any) {
    throw new Error('Không thể tìm địa chỉ cũ: ' + error.message)
  }
}

export async function fetchSearchTinh(q: string): Promise<TinhReponse[]> {
  try {
    const res = await fetch(`${PROVINCE_API}/p/search/?q=${encodeURIComponent(q)}`)
    if (!res.ok) throw new Error('HTTP ' + res.status)
    return await res.json()
  } catch (error: any) {
    throw new Error('Không thể tìm tỉnh thành: ' + error.message)
  }
}

export async function fetchSearchPhuongXa(q: string): Promise<QuanHuyenPhuongXaReponse[]> {
  try {
    const res = await fetch(`${PROVINCE_API}/w/search/?q=${encodeURIComponent(q)}`)
    if (!res.ok) throw new Error('HTTP ' + res.status)
    return await res.json()
  } catch (error: any) {
    throw new Error('Không thể tìm phường xã: ' + error.message)
  }
}

export interface DiaChiResponse extends ResponseList {
  orderNumber: number
  id: string
  diaChiChiTiet: string
  diaChiMacDinh: boolean
  maTinhThanh: string
  tinhThanh: string
  maPhuongXa: string
  phuongXa: string
  trangThai: number
}

export interface AddAndUpdateDiaChiKhachHangRequest {
  id: string
  diaChiChiTiet: string
  maTinhThanh: string
  tinhThanh: string
  maPhuongXa: string
  phuongXa: string
  diaChiMacDinh: boolean
  khachHangId: string
}

export interface ParamsGetDiaChiCustomers extends PaginationParams {
  keyWord?: string
  trangThai?: number
}

export async function getAllDiaChiCustomers(params: ParamsGetDiaChiCustomers) {
  try {
    const res = (await request({
      url: `${API_ADMIN_KHACH_HANG}/dia-chi-khach-hang`,
      method: 'GET',
      params,
    })) as AxiosResponse<
      DefaultResponse<{
        data: DiaChiResponse[]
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
    throw new Error(error.response?.data?.message || 'Không thể tải danh sách địa chỉ khách hàng')
  }
}

// FIX: Trả về { data: string } chứa id của địa chỉ vừa tạo
export async function addDiaChiKhachHang(data: AddAndUpdateDiaChiKhachHangRequest): Promise<{ data: string }> {
  try {
    const res = (await request({
      url: `${API_ADMIN_KHACH_HANG}/add-dia-chi-khach-hang`,
      method: 'POST',
      data,
    })) as AxiosResponse<DefaultResponse<string>>

    return res.data
  } catch (error: any) {
    console.log(error)
    throw new Error(error.response?.data?.message || 'Không thể thêm khách hàng')
  }
}

export async function updateDiaChiKhachHang(data: AddAndUpdateDiaChiKhachHangRequest, id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_KHACH_HANG}/update-dia-chi-khach-hang/${id}`,
      method: 'PUT',
      data,
    })) as AxiosResponse<DefaultResponse<any>>

    return res.data
  } catch (error: any) {
    console.log(error)
    throw new Error(error.response?.data?.message || 'Không thể cập nhật địa chỉ khách hàng')
  }
}

export async function changeStatusDiaChiKhachHang(id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_KHACH_HANG}/change-status-dia-chi-khach-hang/${id}`,
      method: 'PUT',
    })) as AxiosResponse<DefaultResponse<any>>

    return res.data
  } catch (error: any) {
    console.log(error)
    throw new Error(
      error.response?.data?.message || 'Không thể thay đổi trạng thái địa chỉ khách hàng'
    )
  }
}

export async function setDiaChiMacDinh(id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_KHACH_HANG}/set-dia-chi-mac-dinh/${id}`,
      method: 'PUT',
    })) as AxiosResponse<DefaultResponse<any>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể đặt địa chỉ mặc định')
  }
}

export async function exportKhachHang(params: ParamsGetCustomersExportExcel) {
  try {
    const res = await request({
      url: `${API_ADMIN_KHACH_HANG}/export-excel`,
      method: 'POST',
      params,
      responseType: 'blob',
    })

    return res
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể export khách hàng')
  }
}

export async function downloadTemplateKhachHang() {
  try {
    const res = await request({
      url: `${API_ADMIN_KHACH_HANG}/download-template`,
      method: 'GET',
      responseType: 'blob',
    })

    const blob = new Blob([res.data])
    const url = window.URL.createObjectURL(blob)

    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', 'template_khach_hang.xlsx')

    document.body.appendChild(link)
    link.click()
    link.remove()
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải template khách hàng')
  }
}

export async function importKhachHang(file: File) {
  try {
    const formData = new FormData()
    formData.append('file', file)

    const res = await request({
      url: `${API_ADMIN_KHACH_HANG}/import`,
      method: 'POST',
      data: formData,
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    })

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data || 'Import khách hàng thất bại')
  }
}

export async function uploadImage(file: File) {
  try {
    const formData = new FormData()
    formData.append('file', file)

    const res = await request({
      url: API_CLOUD_UPLOAD,
      method: 'POST',
      data: formData,
    })

    return res.data.url
  } catch (error: any) {
    throw new Error(error.response?.data?.message || error.response?.data || 'Không thể upload ảnh')
  }
}