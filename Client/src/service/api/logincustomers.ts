// src/api/customerAuth.api.ts

import type { AxiosResponse } from 'axios'
import request from '@/service/request'
import type { DefaultResponse } from '@/typings/api/api.common'

const PREFIX_API_CUSTOMER_AUTH = `${window.location.origin}/auth-gateway/customer`

export interface RegisterKhachHangRequest {
  hoVaTen: string
  taiKhoan: string
  email: string
  soDienThoai: string
  password: string
}

export interface VerifyRegisterOtpRequest {
  email: string
  otp: string
}

export interface LoginKhachHangRequest {
  taiKhoan: string
  password: string
}

export interface ForgotPasswordRequest {
  email: string
}

export interface ResetPasswordRequest {
  email: string
  otp: string
  newPassword: string
  confirmPassword: string
}

export interface GoogleLoginRequest {
  email: string
  googleId: string
  name: string
  picture?: string
}

export interface KhachHangAuthResponse {
  token: string
  refreshToken?: string
  taiKhoan: string
  hoVaTen: string
}

export const registerCustomer = (
  data: RegisterKhachHangRequest
): Promise<AxiosResponse<DefaultResponse<string>>> => {
  return request({
    url: `${PREFIX_API_CUSTOMER_AUTH}/register`,
    method: 'POST',
    data,
  })
}

export const verifyRegisterOtp = (
  data: VerifyRegisterOtpRequest
): Promise<AxiosResponse<DefaultResponse<KhachHangAuthResponse>>> => {
  return request({
    url: `${PREFIX_API_CUSTOMER_AUTH}/verify-register-otp`,
    method: 'POST',
    data,
  })
}

export const loginCustomer = (
  data: LoginKhachHangRequest
): Promise<AxiosResponse<DefaultResponse<KhachHangAuthResponse>>> => {
  return request({
    url: `${PREFIX_API_CUSTOMER_AUTH}/login`,
    method: 'POST',
    data,
  })
}

export const forgotPassword = (email: string): Promise<AxiosResponse<DefaultResponse<string>>> => {
  return request({
    url: `${PREFIX_API_CUSTOMER_AUTH}/forgot-password`,
    method: 'POST',
    params: { email },
  })
}

export const resetPassword = (
  data: ResetPasswordRequest
): Promise<AxiosResponse<DefaultResponse<string>>> => {
  return request({
    url: `${PREFIX_API_CUSTOMER_AUTH}/reset-password`,
    method: 'POST',
    data,
  })
}

export const loginGoogle = (
  data: GoogleLoginRequest
): Promise<AxiosResponse<DefaultResponse<KhachHangAuthResponse>>> => {
  return request({
    url: `${PREFIX_API_CUSTOMER_AUTH}/login-google`,
    method: 'POST',
    data,
  })
}
