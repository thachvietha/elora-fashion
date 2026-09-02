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
  refreshToken: string
  taiKhoan: string
  hoVaTen: string
}

export interface KhachHangProfileResponse {
  id: string
  hoVaTen: string
  email: string
  soDienThoai: string
  ngaySinh: string // Định dạng thường là 'YYYY-MM-DD' từ Spring Boot
  diaChi: string
  diaChiList: CustomerAddressProfileResponse[]
  anhKhachHang?: string
  provider: string // local hoặc google
}

export interface CustomerAddressProfileResponse {
  id: string
  maTinhThanh: string
  tinhThanh: string
  maPhuongXa: string
  phuongXa: string
  diaChiChiTiet: string
  diaChiMacDinh: boolean
}

export interface UpdateProfileRequest {
  hoVaTen: string
  soDienThoai: string
  ngaySinh: string
  diaChi: string
}

export interface ChangePasswordRequest {
  oldPassword: string
  newPassword: string
  confirmPassword: string
}

export interface RefreshTokenRequest {
  refreshToken: string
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

// BỔ SUNG THÊM API CALL MỚI TẠI ĐÂY
export const getProfileCustomer = (): Promise<
  AxiosResponse<DefaultResponse<KhachHangProfileResponse>>
> => {
  return request({
    url: `${PREFIX_API_CUSTOMER_AUTH}/profile`,
    method: 'GET',
  })
}

export const updateProfileCustomer = (
  data: UpdateProfileRequest
): Promise<AxiosResponse<DefaultResponse<string>>> => {
  return request({
    url: `${PREFIX_API_CUSTOMER_AUTH}/profile`,
    method: 'PUT',
    data,
  })
}

export const changePasswordCustomer = (
  data: ChangePasswordRequest
): Promise<AxiosResponse<DefaultResponse<string>>> => {
  return request({
    url: `${PREFIX_API_CUSTOMER_AUTH}/change-password`,
    method: 'PUT',
    data,
  })
}

export const refreshTokenCustomer = (
  data: RefreshTokenRequest
): Promise<AxiosResponse<DefaultResponse<KhachHangAuthResponse>>> => {
  return request({
    url: `${PREFIX_API_CUSTOMER_AUTH}/refresh`,
    method: 'POST',
    data,
  })
}
