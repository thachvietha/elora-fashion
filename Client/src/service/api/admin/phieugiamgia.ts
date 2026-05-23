import axios from 'axios'

const request = axios.create({
  baseURL: import.meta.env.VITE_BASE_URL_SERVER,
  timeout: 10000,
})

request.interceptors.request.use(
  (config) => {
    const raw = localStorage.getItem('accessToken')
    if (raw) {
      try {
        const parsed = JSON.parse(raw)
        const token = parsed.value ?? raw // ✅ lấy .value nếu là object
        config.headers.Authorization = `Bearer ${token}`
      } catch {
        config.headers.Authorization = `Bearer ${raw}`
      }
    }
    return config
  },
  (error) => Promise.reject(error)
)

// SEARCH
export const searchPhieuGiamGia = (data: any) => {
  return request.post('/api/v1/admin/phieu-giam-gia/search', data)
}

// DETAIL
export const getDetailPhieuGiamGia = (id: string) => {
  return request.get(`/api/v1/admin/phieu-giam-gia/${id}`)
}

// CREATE
export const createPhieuGiamGia = (data: any) => {
  return request.post('/api/v1/admin/phieu-giam-gia', data)
}

// UPDATE
export const updatePhieuGiamGia = (id: string, data: any) => {
  return request.put(`/api/v1/admin/phieu-giam-gia/${id}`, data)
}

// DELETE
export const deletePhieuGiamGia = (id: string) => {
  return request.delete(`/api/v1/admin/phieu-giam-gia/${id}`)
}

// CHANGE STATUS
export const changeStatusPhieuGiamGia = (id: string, status: 'ACTIVE' | 'INACTIVE') => {
  return request.put(`/api/v1/admin/phieu-giam-gia/change-status/${id}`, null, {
    params: { status },
  })
}
//sửa
