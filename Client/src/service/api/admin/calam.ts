import { API_ADMIN_CA_LAM } from '@/constants/url'
import type { AxiosResponse } from 'axios'
import type {
    ResponseList,
    PaginationParams,
    DefaultResponse,
    DataCombobox,
} from '@/typings/api/api.common'
import request from '@/service/request'



export interface CaLamResponse {
    orderNumber: number
    id: string
    maCaLam: string
    tenCaLam: string
    thoiGianBatDau: string
    thoiGianKetThuc: string
    maMau: string
    trangThai: number
}
export interface SearchCaLamRequest extends PaginationParams {
    maOrTen: string
    trangThai: number | null
}
export async function getAllCaLam(params: SearchCaLamRequest) {
    try {
        const res = (await request({
            url: API_ADMIN_CA_LAM,
            method: 'GET',
            params,
        })) as AxiosResponse<
            DefaultResponse<{
                data: CaLamResponse[]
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
        throw new Error(error.response?.data?.message || 'Không thể tải danh sách ca làm')
    }
}

export interface AddAndUpdateCaLamRequest {
    tenCaLam: string
    maMau: string
    thoiGianBatDau: number|string
    thoiGianKetThuc: number|string
}

export async function addCaLam(data: AddAndUpdateCaLamRequest) {
    try {
        const res = await request({
            url: `${API_ADMIN_CA_LAM}`,
            method: 'POST',
            data, 
        })

        return res.data
    } catch (error: any) {
        throw new Error(error.response?.data?.message || 'Không thể thêm ca làm')
    }
}
export async function updateCaLam(id: string, data: AddAndUpdateCaLamRequest) {
    try {
        const res = await request({
            url: `${API_ADMIN_CA_LAM}/${id}`,
            method: 'PUT',
            data,
        })

        return res.data
    } catch (error: any) {
        throw new Error(error.response?.data?.message || 'Không thể cập nhật ca làm')
    }
}
export async function changeStatusCaLam(id: string) {
    try {
        const res = await request({
            url: `${API_ADMIN_CA_LAM}/${id}`,
            method: 'PATCH',
        })

        return res.data
    } catch (error: any) {
        throw new Error(error.response?.data?.message || 'Không thể thay đổi trạng thái')
    }
}

export async function quickCreateDemoCaLam(data?: { nhanVienIds?: string[] }) {
    try {
        const res = await request({
            url: `${API_ADMIN_CA_LAM}/quick-create-demo`,
            method: 'POST',
            data,
        })
        return res.data
    } catch (error: any) {
        throw new Error(error.response?.data?.message || 'Không thể tạo ca làm demo')
    }
}
