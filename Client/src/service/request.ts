import { VITE_BASE_URL_SERVER } from '@/constants/url'
import { refreshAccessToken } from '@/service/auth-refresh'
import { local } from '@/utils'
import axios from 'axios'
import type { AxiosError, InternalAxiosRequestConfig } from 'axios'

interface RetriableAxiosRequestConfig extends InternalAxiosRequestConfig {
  _retry?: boolean
}

const request = axios.create({
  baseURL: VITE_BASE_URL_SERVER,
})

function isCustomerRequest(url?: string) {
  return Boolean(
    url?.includes('/auth-gateway/customer')
    || url?.includes('/api/customer')
    || url?.includes('/api/v1/customer'),
  )
}

// ============ REQUEST INTERCEPTOR ============
request.interceptors.request.use(
  async (config) => {
    const isCustomerApi = isCustomerRequest(config.url)
    if (!config.url?.includes('/refresh')) {
      let token = isCustomerApi ? localStorage.getItem('customer_accessToken') : local.get('accessToken')

      if (!token && !isCustomerApi && local.get('refreshToken')) {
        token = await refreshAccessToken()
      }

      if (token) {
        config.headers.Authorization = `Bearer ${token}`
      }
    }

    // Chặn thao tác Thêm/Sửa/Xóa nếu đang ở chế độ Chỉ Xem (Chưa nhận ca / Đã hết ca)
    const method = (config.method || '').toLowerCase()
    if (!isCustomerApi && ['post', 'put', 'delete', 'patch'].includes(method)) {
      // Bỏ qua các API auth, upload và giao-ca
      if (!config.url?.includes('/auth/') && !config.url?.includes('/giao-ca/')) {
        if (document.body.classList.contains('is-read-only')) {
          // Thông báo lỗi (nếu có window.$message từ Naive UI)
          if ((window as any).$message) {
            (window as any).$message.error('Bạn chưa nhận ca hoặc đã hết ca, không thể thao tác!')
          }
          return Promise.reject(new Error('READ_ONLY_MODE_ACTIVE'))
        }
      }
    }

    return config
  },
  (error) => {
    return Promise.reject(error)
  },
)

// ============ RESPONSE INTERCEPTOR - AUTO REFRESH TOKEN ============
let isRefreshing = false
let failedQueue: Array<{
  resolve: (value?: unknown) => void
  reject: (reason?: any) => void
}> = []

function processQueue(error: any, token: string | null = null) {
  failedQueue.forEach((prom) => {
    if (error)
      prom.reject(error)
    else prom.resolve(token)
  })
  failedQueue = []
}

function redirectToLogin(isCustomerApi = false) {
  const isCustomer = isCustomerApi || window.location.pathname.startsWith('/customer')
  if (isCustomer) {
    localStorage.removeItem('customer_accessToken')
    localStorage.removeItem('customer_refreshToken')
    // /customer/login không tồn tại — ở lại trang hiện tại; header sẽ tự hiện trạng thái chưa đăng nhập
    // Nếu đang ở trang cần auth (orders, account), redirect về home
    const protectedPaths = ['/customer/donhang', '/customer/taikhoan', '/customer/checkout']
    const needsRedirect = protectedPaths.some(p => window.location.pathname.startsWith(p))
    if (needsRedirect) {
      window.location.href = '/customer/home'
    }
  }
  else {
    local.remove('accessToken')
    local.remove('refreshToken')
    local.remove('userInfo')
    window.location.href = '/login'
  }
}

request.interceptors.response.use(
  response => response,
  async (error: AxiosError<any>) => {
    const originalRequest = error.config as RetriableAxiosRequestConfig | undefined

    if (!originalRequest) {
      return Promise.reject(error)
    }

    // Chỉ xử lý lỗi 401 (Unauthorized) và chưa từng retry
    if (error.response?.status === 401 && !originalRequest._retry) {
      const isCustomerApi = isCustomerRequest(originalRequest.url)

      // Nếu request gốc chính là refresh token → logout luôn
      if (originalRequest.url?.includes('/refresh')) {
        redirectToLogin(isCustomerApi)
        return Promise.reject(error)
      }

      // Nếu đang refresh → đẩy vào hàng đợi
      if (isRefreshing) {
        return new Promise((resolve, reject) => {
          failedQueue.push({ resolve, reject })
        })
          .then((token) => {
            originalRequest.headers.Authorization = `Bearer ${token}`
            return request(originalRequest)
          })
          .catch((err) => {
            return Promise.reject(err)
          })
      }

      originalRequest._retry = true
      isRefreshing = true
      const refreshToken = isCustomerApi ? localStorage.getItem('customer_refreshToken') : local.get('refreshToken')

      if (!refreshToken) {
        isRefreshing = false
        redirectToLogin(isCustomerApi)
        return Promise.reject(error)
      }

      try {
        const newAccessToken = await refreshAccessToken()

        if (newAccessToken) {
          // Retry tất cả request đang chờ
          processQueue(null, newAccessToken)

          // Retry request gốc
          originalRequest.headers.Authorization = `Bearer ${newAccessToken}`
          return request(originalRequest)
        }
        else {
          processQueue(new Error('Refresh token thất bại'), null)
          redirectToLogin(isCustomerApi)
          return Promise.reject(error)
        }
      }
      catch (refreshError) {
        processQueue(refreshError, null)
        redirectToLogin(isCustomerApi)
        return Promise.reject(refreshError)
      }
      finally {
        isRefreshing = false
      }
    }

    return Promise.reject(error)
  },
)

export default request
