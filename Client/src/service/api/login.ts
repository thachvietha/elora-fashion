import { request } from '../http'
import { DOMAIN_FRONTEND, URL_LOGIN, URL_REFRESH_TOKEN, URL_USER_INFO } from '@/constants/url'

// ================= TYPES =================
export interface LoginData {
  email: string
  password: string
}

export interface LoginResponse {
  token?: string
  accessToken?: string
  refreshToken?: string
  email?: string
  role?: string
}

// ================= LOGIN =================
export function fetchLogin(data: LoginData) {
  return request.Post<LoginResponse>(URL_LOGIN, data, {
    meta: {
      authRole: null,
    },
  })
}

// ================= GOOGLE LOGIN =================
export function loginWithGoogleAdmin() {
  document.cookie = 'screen_for_role=ADMIN; path=/; max-age=120; samesite=lax'
  localStorage.setItem('admin_redirect_after_login', window.location.pathname + window.location.search)
  const redirectUri = encodeURIComponent(`${DOMAIN_FRONTEND}/redirect`)
  const url =
    `${import.meta.env.VITE_BASE_URL_SERVER}/oauth2/authorize/google` +
    `?redirect_uri=${redirectUri}&screen=ADMIN`
  window.location.href = url
}

// ================= OAUTH CALLBACK =================
export function handleOAuthCallback() {
  const urlParams = new URLSearchParams(window.location.search)

  // ✅ Case 1: BE trả token trực tiếp
  const token = urlParams.get('token') || urlParams.get('accessToken')
  if (token) {
    return {
      accessToken: token,
      refreshToken: urlParams.get('refreshToken') || '',
      success: true,
    }
  }

  // ✅ Case 2: state base64
  const state = urlParams.get('state')

  if (state) {
    try {
      const decoded = JSON.parse(window.atob(decodeURIComponent(state)))
      return {
        accessToken: decoded?.accessToken || '',
        refreshToken: decoded?.refreshToken || '',
        success: !!decoded?.accessToken,
      }
    } catch (error) {
      console.error('OAuth callback parse lỗi:', error)
    }
  }
  return { success: false }
}

// ================= USER INFO =================
export function fetchUserInfo() {
  return request.Get<any>(URL_USER_INFO)
}

// ================= REFRESH TOKEN =================
export function fetchUpdateToken(data: { refreshToken: string }) {
  return request.Post<
    Service.ResponseResult<{
      token?: string
      accessToken?: string
      refreshToken: string
    }>
  >(URL_REFRESH_TOKEN, data, {
    meta: {
      authRole: 'refreshToken',
      isExpired: true,
    },
  })
}

// ================= LOGOUT =================
export function fetchLogout() {
  return request.Post<Service.ResponseResult<void>>('/auth/logout')
}

export function fetchForgotPassword(email: string) {
  return request.Post<Service.ResponseResult<void>>(`${window.location.origin}/auth-gateway/admin/forgot-password`, {
    email,
  }, {
    meta: {
      authRole: null,
    },
  })
}

export function fetchResetPassword(data: {
  email: string
  otp: string
  newPassword: string
  confirmPassword: string
}) {
  return request.Post<Service.ResponseResult<void>>(`${window.location.origin}/auth-gateway/admin/reset-password`, data, {
    meta: {
      authRole: null,
    },
  })
}

// ================= USER ROUTES =================
export function fetchUserRoutes(params: { id: number }) {
  return request.Get<Service.ResponseResult<AppRoute.RowRoute[]>>('/auth/user-routes', { params })
}

// ================= CHANGE PASSWORD =================
export interface ChangePasswordRequest {
  oldPassword?: string
  newPassword?: string
  confirmPassword?: string
}

export function fetchChangePassword(data: ChangePasswordRequest) {
  return request.Put('/auth/change-password', data)
}

// ================= PROFILE =================
export function fetchUserProfile() {
  return request.Get<any>('/auth/profile')
}

export function fetchUpdateProfile(data: any) {
  return request.Put('/auth/profile', data)
}
