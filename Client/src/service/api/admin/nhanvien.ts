import { API_ADMIN_NHAN_VIEN, API_CLOUD_UPLOAD } from '@/constants/url'
import type { AxiosResponse } from 'axios'
import type {
  ResponseList,
  PaginationParams,
  DefaultResponse,
  DataCombobox,
} from '@/typings/api/api.common'
import request from '@/service/request'

export interface ParamsGetNhanVien extends PaginationParams {
  hoVaTenSdtEmail?: string
  status?: number
  ngaySinh?: string
  gioiTinh?: string
}
export interface ParamsGetNhanVienExportExcel {
  hoVaTenSdtEmail?: string
  status?: number
  ngaySinh?: string
  gioiTinh?: string
}
export interface NhanVienResponse extends ResponseList {
  orderNumber: number
  id: string
  maNhanVien: string
  hoVaTen: string
  cccd: string
  ngaySinh: string
  gioiTinh: string
  soDienThoai: string
  email: string
  diaChi: string
  anhNhanVien: string
  trangThai: number
  tenVaiTro: string
}

export interface AddAndUpdateNhanVienRequest {
  id: string
  hoVaTen: string
  soDienThoai: string
  email: string
  cccd: string
  ngaySinh: string
  gioiTinh: string
  anhNhanVien: string
  diaChi: string
  vaiTroId: string
  removeAvatar: boolean
}
export interface NhanVien {
  id: string
  hoVaTen: string
  soDienThoai: string
  email: string
  cccd: string
  ngaySinh: string
  gioiTinh: string
  anhNhanVien: string
  diaChi: string
  vaiTroId: string
}
// export interface TinhReponse {
//   province_code: string
//   name: string
// }
// export interface SearchDiaChiCuReponse {
//   ward_name: string
//   ward_code: string
//  province_code:string
//  province_name:string
//  matched_old_unit:string
//  merger_details:string
//  province_merged_with:string[]
// }
// export interface QuanHuyenPhuongXaReponse {
//   ward_name: string
//   ward_code: string
//  province_code:string
//  province_name:string

// }
export async function getAllNhanVien(params: ParamsGetNhanVien) {
  try {
    const res = (await request({
      url: API_ADMIN_NHAN_VIEN,
      method: 'GET',
      params,
    })) as AxiosResponse<
      DefaultResponse<{
        data: NhanVienResponse[]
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
    throw new Error(error.response?.data?.message || 'Không thể tải danh sách nhân viên')
  }
}
export async function getDetailNhanVien(id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_NHAN_VIEN}/${id}`,
      method: 'GET',
    })) as AxiosResponse<DefaultResponse<NhanVien>>

    return res.data.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải thông tin nhân viên')
  }
}

export async function changeStatusNhanVien(id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_NHAN_VIEN}/change-status-nhan-vien/${id}`,
      method: 'PUT',
    })) as AxiosResponse<DefaultResponse<any>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể thay đổi trạng thái nhân viên')
  }
}

export async function addNhanVien(data: AddAndUpdateNhanVienRequest) {
  try {
    const res = await request({
      url: `${API_ADMIN_NHAN_VIEN}/add-nhan-vien`,
      method: 'POST',
      data,
    })

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể thêm nhân viên')
  }
}

export async function updateNhanVien(data: AddAndUpdateNhanVienRequest, id: string) {
  try {
    const res = (await request({
      url: `${API_ADMIN_NHAN_VIEN}/update-nhan-vien/${id}`,
      method: 'PUT',
      data,
    })) as AxiosResponse<DefaultResponse<any>>

    return res.data
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể cập nhật nhân viên')
  }
}
export const fetchVaiTro = async () => {
  const res = (await request({
    url: `${API_ADMIN_NHAN_VIEN}/vai-tro`,
    method: 'GET',
  })) as AxiosResponse<DefaultResponse<DataCombobox>>

  return res.data.data
}

// export async function fetchTinhThanhPho(){
//   try {
//     const res = (await request({
//       url: `https://34tinhthanh.com/api/provinces`,
//       method: 'GET',

//     })) as AxiosResponse<DefaultResponse<TinhReponse>>
// console.log(res.data)
//     return  res.data|| []

//   }
//   catch (error: any) {
//     throw new Error(error.response?.data?.message || 'Không thể tải danh sách tinh thanh pho')
//   }
// }

// export async function fetchPhuongXaQuanHuyen(params:string){
//   try {
//     const res = (await request({
//       url: `https://34tinhthanh.com/api/wards?province_code=${params}`,
//       method: 'GET',

//     })) as AxiosResponse<DefaultResponse<QuanHuyenPhuongXaReponse[]>>
// console.log(res.data)
//     return  res.data|| []

//   }
//   catch (error: any) {
//     throw new Error(error.response?.data?.message || 'Không thể tải danh sách phuong xa')
//   }
// }

// export async function fetchSearch(params: string) {
//   try {
//     const res = (await request({
//       url: `https://34tinhthanh.com/api/search?q=${params}`,
//       method: 'GET',

//     })) as AxiosResponse<DefaultResponse<SearchDiaChiCuReponse[]>>
// console.log(res.data)
//     return  res.data|| []

//   }
//   catch (error: any) {
//     throw new Error(error.response?.data?.message || 'Không thể tim thay')
//   }
// }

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

export async function fetchTinhThanhPho(): Promise<TinhReponse[]> {
  try {
    const res = await fetch(`${PROVINCE_API}/`)
    if (!res.ok) throw new Error('HTTP ' + res.status)
    return await res.json()
  } catch (error: any) {
    throw new Error('Không thể tải danh sách tỉnh thành: ' + error.message)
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
    throw new Error('Không thể tải danh sách phường xã: ' + error.message)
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
export interface SearchDiaChiCuReponse {
  name: string
  ward_code: string
  province_code: string
  province_name: string
  matched_old_unit: string
  merger_details: string
  province_merged_with: string[]
  is_merger_match: boolean
}

export async function fetchSearch(q: string): Promise<SearchDiaChiCuReponse[]> {
  try {
    const res = await fetch(`${PROVINCE_API}/w/from-legacy/?legacy_name=${encodeURIComponent(q)}`)
    if (!res.ok) throw new Error('HTTP ' + res.status)
    const data = await res.json()
    return Array.isArray(data) ? data : [data]
  } catch (error: any) {
    throw new Error('Không thể tìm phường xã: ' + error.message)
  }
}
export async function exportNhanVien(params: ParamsGetNhanVienExportExcel) {
  try {
    const res = await request({
      url: `${API_ADMIN_NHAN_VIEN}/export-excel`,
      method: 'POST',
      params,
      responseType: 'blob',
    })

    return res
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể export nhân viên')
  }
}

export async function downloadTemplateNhanVien() {
  try {
    const res = await request({
      url: `${API_ADMIN_NHAN_VIEN}/download-template`,
      method: 'GET',
      responseType: 'blob', // 🔥 QUAN TRỌNG
    })

    const blob = new Blob([res.data])
    const url = window.URL.createObjectURL(blob)

    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', 'template_nhan_vien.xlsx')

    document.body.appendChild(link)
    link.click()
    link.remove()
  } catch (error: any) {
    throw new Error(error.response?.data?.message || 'Không thể tải template nhân viên')
  }
}
export async function importNhanVien(file: File) {
  try {
    const formData = new FormData()
    formData.append('file', file)

    const res = await request({
      url: `${API_ADMIN_NHAN_VIEN}/import`,
      method: 'POST',
      data: formData,
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    })

    return res.data
  } catch (error: any) {
    console.log(error)
    throw new Error(error.response?.data || 'Import nhân viên thất bại')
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

    // Nếu BE trả { url: "..."}
    return res.data.url
  } catch (error: any) {
    throw new Error(error.response?.data?.message || error.response?.data || 'Không thể upload ảnh')
  }
}
