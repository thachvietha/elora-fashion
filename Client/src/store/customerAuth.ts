import { defineStore } from 'pinia'
import { router } from '@/router'
import {
  loginCustomer,
  registerCustomer,
  getProfileCustomer,
  type LoginKhachHangRequest,
  type RegisterKhachHangRequest,
  type KhachHangProfileResponse,
} from '@/api/customerAuth.api'

// Simple local storage utility for customer
const customerLocal = {
  get(key: string) {
    const value = localStorage.getItem(`customer_${key}`)
    if (!value) return null
    try {
      return JSON.parse(value)
    } catch {
      return value
    }
  },
  set(key: string, value: any) {
    localStorage.setItem(`customer_${key}`, typeof value === 'object' ? JSON.stringify(value) : value)
  },
  remove(key: string) {
    localStorage.removeItem(`customer_${key}`)
  },
  setAccessToken(token: string) {
    this.set('accessToken', token)
  },
  setRefreshToken(token: string) {
    this.set('refreshToken', token)
  },
}

interface CustomerAuthStatus {
  userInfo: KhachHangProfileResponse | null
  token: string
  isLoading: boolean
}

export const useCustomerAuthStore = defineStore('customer-auth-store', {
  state: (): CustomerAuthStatus => ({
    userInfo: customerLocal.get('userInfo'),
    token: customerLocal.get('accessToken') || '',
    isLoading: false,
  }),

  getters: {
    isLogin: state => Boolean(state.token),
  },

  actions: {
    async getCustomerInfo() {
      if (!this.token) return null
      
      try {
        const res: any = await getProfileCustomer()
        
        const responseData = res?.data || res
        const finalData = responseData?.data || responseData
          
        if (finalData && typeof finalData === 'object' && 'hoVaTen' in finalData) {
          this.userInfo = finalData
          customerLocal.set('userInfo', this.userInfo)
          return this.userInfo
        }
      } catch (error) {
        console.error('Lỗi khi lấy thông tin customer từ profile:', error)
      }
      return null
    },

    async login(data: LoginKhachHangRequest) {
      this.isLoading = true

      try {
        const res: any = await loginCustomer(data)

        const responseData = res?.data || res
        const finalData = responseData?.data || responseData

        const token = finalData?.token || finalData?.accessToken || res?.accessToken

        if (!token) {
          return { success: false, message: res?.message || 'Đăng nhập thất bại' }
        }

        this.token = token

        const refreshToken = finalData?.refreshToken || res?.refreshToken
        if (refreshToken) {
          customerLocal.setRefreshToken(refreshToken)
        }

        customerLocal.setAccessToken(this.token)

        try {
          await this.getCustomerInfo()
        } catch (syncError) {
          console.warn('Không đồng bộ được customer info ngay sau login.', syncError)
        }

        return { success: true }
      } catch (error: any) {
        console.error('Lỗi gọi API Customer Login:', error)
        return { success: false, error: error?.response?.data?.message || 'Có lỗi xảy ra khi đăng nhập' }
      } finally {
        this.isLoading = false
      }
    },

    async loginGoogle(data: any) {
      this.isLoading = true

      try {
        const { loginGoogle: apiLoginGoogle } = await import('@/api/customerAuth.api')
        const res: any = await apiLoginGoogle(data)

        const responseData = res?.data || res
        const finalData = responseData?.data || responseData

        const token = finalData?.token || finalData?.accessToken || res?.accessToken

        if (!token) {
          return { success: false, message: res?.message || 'Đăng nhập Google thất bại' }
        }

        this.token = token

        const refreshToken = finalData?.refreshToken || res?.refreshToken
        if (refreshToken) {
          customerLocal.setRefreshToken(refreshToken)
        }

        customerLocal.setAccessToken(this.token)

        try {
          await this.getCustomerInfo()
        } catch (syncError) {
          console.warn('Không đồng bộ được customer info ngay sau login google.', syncError)
        }

        return { success: true }
      } catch (error: any) {
        console.error('Lỗi gọi API Customer Login Google:', error)
        return { success: false, error: error?.response?.data?.message || 'Có lỗi xảy ra khi đăng nhập bằng Google' }
      } finally {
        this.isLoading = false
      }
    },

    async register(data: RegisterKhachHangRequest) {
      this.isLoading = true
      try {
        const res: any = await registerCustomer(data)
        if (res?.success === true || res?.data?.success === true || res?.status === 200 || res?.data?.status === 'OK') {
           return { success: true, message: 'Đã gửi OTP. Vui lòng nhập mã xác thực.' }
        }
        return { success: false, message: res?.message || res?.data?.message || 'Đăng ký thất bại' }
      } catch (error: any) {
        console.error('Lỗi gọi API Customer Register:', error)
        return { success: false, error: error?.response?.data?.message || 'Có lỗi xảy ra khi đăng ký' }
      } finally {
        this.isLoading = false
      }
    },

    async verifyOtp(data: { email: string; otp: string }) {
      this.isLoading = true
      try {
        const { verifyRegisterOtp } = await import('@/api/customerAuth.api')
        const res: any = await verifyRegisterOtp(data)
        
        const responseData = res?.data || res
        const finalData = responseData?.data || responseData

        const token = finalData?.token || finalData?.accessToken || res?.accessToken

        if (!token) {
          return { success: false, message: res?.message || 'Xác thực OTP thất bại' }
        }

        this.token = token

        const refreshToken = finalData?.refreshToken || res?.refreshToken
        if (refreshToken) {
          customerLocal.setRefreshToken(refreshToken)
        }

        customerLocal.setAccessToken(this.token)

        try {
          await this.getCustomerInfo()
        } catch (syncError) {
          console.warn('Không đồng bộ được customer info ngay sau verify otp.', syncError)
        }

        return { success: true }
      } catch (error: any) {
        console.error('Lỗi gọi API Customer Verify OTP:', error)
        return { success: false, error: error?.response?.data?.message || 'Mã OTP không hợp lệ hoặc đã hết hạn' }
      } finally {
        this.isLoading = false
      }
    },

    logout() {
      customerLocal.remove('accessToken')
      customerLocal.remove('userInfo')
      customerLocal.remove('refreshToken')
      this.$reset()
      
      // Optionally redirect to home
      if (router.currentRoute.value.path.includes('/profile') || router.currentRoute.value.path.includes('/orders')) {
          router.replace('/customer/home')
      }
    },
    
    async handleOAuthCallback() {
      this.isLoading = true
      try {
        const urlParams = new URLSearchParams(window.location.search)

        // Case 1: Backend returns token directly
        const tokenFromQuery = urlParams.get('token') || urlParams.get('accessToken')
        if (tokenFromQuery) {
          this.token = tokenFromQuery
          customerLocal.setAccessToken(tokenFromQuery)
          
          const refreshToken = urlParams.get('refreshToken')
          if (refreshToken) customerLocal.setRefreshToken(refreshToken)

          await this.getCustomerInfo()
          return { success: true }
        }

        // Case 2: state base64
        const state = urlParams.get('state')
        if (state) {
          try {
            const decoded = JSON.parse(window.atob(decodeURIComponent(state)))
            if (decoded?.accessToken) {
              this.token = decoded.accessToken
              customerLocal.setAccessToken(decoded.accessToken)
              if (decoded.refreshToken) customerLocal.setRefreshToken(decoded.refreshToken)
              
              await this.getCustomerInfo()
              return { success: true }
            }
          } catch (error) {
            console.error('OAuth callback parse lỗi:', error)
          }
        }
        
        return { success: false, error: 'Không tìm thấy token' }
      } catch (err: any) {
         return { success: false, error: err.message }
      } finally {
        this.isLoading = false
      }
    }
  },
})
