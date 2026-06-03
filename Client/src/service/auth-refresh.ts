import { VITE_BASE_URL_SERVER } from '@/constants/url'
import { local } from '@/utils'
import axios from 'axios'

let refreshPromise: Promise<string | null> | null = null

function getAuthPayload(responseData: any) {
  return responseData?.data || responseData
}

function getRefreshUrl() {
  const isCustomer = window.location.pathname.startsWith('/customer')
  return isCustomer
    ? `${VITE_BASE_URL_SERVER}/api/customer/auth/refresh`
    : `${VITE_BASE_URL_SERVER}/api/v1/auth/refresh`
}

export async function refreshAccessToken() {
  const refreshToken = local.get('refreshToken')

  if (!refreshToken) {
    return null
  }

  if (!refreshPromise) {
    refreshPromise = axios
      .post(getRefreshUrl(), { refreshToken })
      .then((res) => {
        const payload = getAuthPayload(res.data)
        const newAccessToken = payload?.token || payload?.accessToken
        const newRefreshToken = payload?.refreshToken

        if (!newAccessToken) {
          return null
        }

        local.setAccessToken(newAccessToken)
        if (newRefreshToken) {
          local.setRefreshToken(newRefreshToken)
        }

        return newAccessToken
      })
      .catch((err) => {
        // Refresh token hết hạn hoặc server lỗi → propagate để caller xử lý redirect
        throw err
      })
      .finally(() => {
        refreshPromise = null
      })
  }

  return refreshPromise
}
