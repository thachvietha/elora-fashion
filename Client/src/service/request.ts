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

// ============ REQUEST INTERCEPTOR ============
request.interceptors.request.use(
  async (config) => {
    if (!config.url?.includes('/auth/refresh')) {
      let token = local.get('accessToken')
      if (!token && local.get('refreshToken')) {
        token = await refreshAccessToken()
      }

      if (token) {
        config.headers.Authorization = `Bearer ${token}`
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

function redirectToLogin() {
  local.remove('accessToken')
  local.remove('refreshToken')
  local.remove('userInfo')
  const isCustomer = window.location.pathname.startsWith('/customer')
  window.location.href = isCustomer ? '/customer/login' : '/login'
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
      // Nếu request gốc chính là refresh token → logout luôn
      if (originalRequest.url?.includes('/refresh')) {
        redirectToLogin()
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

      const refreshToken = local.get('refreshToken')

      if (!refreshToken) {
        isRefreshing = false
        redirectToLogin()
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
          redirectToLogin()
          return Promise.reject(error)
        }
      }
      catch (refreshError) {
        processQueue(refreshError, null)
        redirectToLogin()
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
