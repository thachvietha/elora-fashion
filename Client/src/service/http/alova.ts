import { local } from '@/utils'
import { createAlova } from 'alova'
import { createServerTokenAuthentication } from 'alova/client'
import adapterFetch from 'alova/fetch'
import VueHook from 'alova/vue'
import type { VueHookType } from 'alova/vue'
import { DEFAULT_ALOVA_OPTIONS, DEFAULT_BACKEND_OPTIONS } from './config'
import {
  handleBusinessError,
  handleRefreshToken,
  handleResponseError,
  handleServiceResult,
} from './handle'
import { useAuthStore } from '@/store'

const { onAuthRequired, onResponseRefreshToken } = createServerTokenAuthentication<VueHookType>({
  // Server token expiration check
  refreshTokenOnSuccess: {
    // Khi server trả về 401, token hết hạn
    isExpired: async (response, method) => {
      const isExpired = method.meta && method.meta.isExpired
      if (response.status === 401) {
        return !isExpired
      }
      try {
        const res = await response.clone().json()
        return res.code === 401 && !isExpired
      } catch (error) {
        return false
      }
    },

    // Khi token hết hạn, gọi refresh token
    handler: async (_response, method) => {
      // Ngăn chặn infinite loop
      if (!method.meta) method.meta = { isExpired: true }
      else method.meta.isExpired = true

      await handleRefreshToken()
    },
  },

  // Thêm token vào request header
  assignToken: (method) => {
    const token = local.get('accessToken')
    if (token) {
      method.config.headers.Authorization = `Bearer ${token}`
    }

    // Thêm role header nếu cần
    const authStore = useAuthStore()
    if (authStore.userRole) {
      method.config.headers['X-User-Role'] = authStore.userRole
    }
  },
})

// docs path of alova.js https://alova.js.org/
export function createAlovaInstance(
  alovaConfig: Service.AlovaConfig,
  backendConfig?: Service.BackendConfig
) {
  const _backendConfig = { ...DEFAULT_BACKEND_OPTIONS, ...backendConfig }
  const _alovaConfig = { ...DEFAULT_ALOVA_OPTIONS, ...alovaConfig }

  return createAlova({
    statesHook: VueHook,
    requestAdapter: adapterFetch(),
    cacheFor: null,
    baseURL: _alovaConfig.baseURL,
    timeout: _alovaConfig.timeout,

    beforeRequest: onAuthRequired((method) => {
      // Form data handling
      if (method.meta?.isFormPost) {
        method.config.headers['Content-Type'] = 'application/x-www-form-urlencoded'
        method.data = new URLSearchParams(method.data as URLSearchParams).toString()
      }

      alovaConfig.beforeRequest?.(method)
    }),

    responded: onResponseRefreshToken({
      // Success interceptor
      onSuccess: async (response, method) => {
        const { status } = response

        if (status === 200) {
          // Return blob data
          if (method.meta?.isBlob) return response.blob()

          // Return JSON data
          const apiData = await response.json()

          // ==========================================
          // 🚀 FIX LỖI API LOGIN CHO SPRING BOOT
          // Bọc dữ liệu lại đúng chuẩn để template hiểu
          // ==========================================
          if (apiData.token || apiData.accessToken) {
            const mockStandardResponse = {
              [_backendConfig.codeKey]: _backendConfig.successCode,
              data: apiData,
              message: 'Login Success',
            }
            return handleServiceResult(mockStandardResponse)
          }
          // ==========================================

          // Request success (Các API bình thường có trả về code)
          if (
            apiData[_backendConfig.codeKey] === _backendConfig.successCode ||
            apiData.success === true ||
            apiData.isSuccess === true
          ) {
            return handleServiceResult(apiData)
          }

          // Business error
          const errorResult = handleBusinessError(apiData, _backendConfig)
          return handleServiceResult(errorResult, false)
        }

        // HTTP error
        if (method.url.includes('/auth-gateway/')) {
          let apiError: any = null
          try {
            apiError = await response.clone().json()
          }
          catch {
            // Giữ thông báo mặc định nếu response không phải JSON.
          }
          return handleServiceResult({
            errorType: 'Response Error',
            code: response.status,
            message: apiError?.message || 'Yêu cầu xác thực không thành công',
            data: apiError?.data ?? null,
          }, false)
        }

        const errorResult = handleResponseError(response)
        return handleServiceResult(errorResult, false)
      },

      onError: (error, method) => {
        window.$message?.warning('Không thể kết nối đến máy chủ. Vui lòng thử lại.')
        if (import.meta.env.DEV) {
          console.error('Request failed', {
            method: method.type,
            status: (error as any)?.status,
          })
        }
      },

      onComplete: async (_method) => {
        // Request completion handling
      },
    }),
  })
}
