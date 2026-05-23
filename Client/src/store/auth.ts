import { defineStore } from 'pinia'
import { router } from '@/router'
import { fetchLogin, fetchUserInfo, handleOAuthCallback } from '@/service'
import { local } from '@/utils'
import { useRouteStore } from './router'
import { useTabStore } from './tab'

interface UserInfo {
  id?: number | string
  email: string
  name?: string
  role: string
  picture?: string
}

interface AuthStatus {
  userInfo: UserInfo | null
  token: string
  isLoading: boolean
}

export const useAuthStore = defineStore('auth-store', {
  state: (): AuthStatus => ({
    userInfo: local.get('userInfo'),
    token: local.get('accessToken') || '',
    isLoading: false,
  }),

  getters: {
    isLogin: state => Boolean(state.token),
    userRole: state => state.userInfo?.role || '',
  },

  actions: {
    /* ==========================================
       1. Lấy thông tin user
    ========================================== */
    async getUserInfo() {
      try {
        const res: any = await fetchUserInfo()

        // Bóc tách phòng trường hợp Axios bọc response trong res.data
        const responseData = res?.data || res

        // SỬA Ở ĐÂY: Dùng `success` thay vì `isSuccess` theo đúng JSON trả về
        if (responseData?.success && responseData?.data) {
          this.userInfo = responseData.data as UserInfo
          local.set('userInfo', this.userInfo)
          return this.userInfo
        }
      }
      catch (error) {
        console.error('Lỗi khi lấy thông tin user:', error)
        this.logout()
      }

      return null
    },

    /* ==========================================
       2. Login bằng tài khoản / mật khẩu
    ========================================== */
    async login(account: string, pass: string) {
      this.isLoading = true

      try {
        const res: any = await fetchLogin({
          email: account,
          password: pass,
        })

        const responseData = res?.data || res
        const finalData = responseData?.data || responseData

        const token = finalData?.token || finalData?.accessToken || res?.accessToken

        if (!token) {
          return { success: false }
        }

        this.token = token

        // Lưu refreshToken nếu có
        const refreshToken = finalData?.refreshToken || res?.refreshToken
        if (refreshToken) {
          local.setRefreshToken(refreshToken)
        }

        this.userInfo = {
          id: finalData?.id || '',
          email: finalData?.email || account,
          role: finalData?.role || '',
          name: finalData?.email ? finalData.email.split('@')[0] : 'User',
        }

        local.setAccessToken(this.token)
        local.set('userInfo', this.userInfo)

        // Init route theo role
        const routeStore = useRouteStore()
        await routeStore.initAuthRoute()

        return { success: true }
      }
      catch (error) {
        console.error('Lỗi gọi API Login:', error)
        return { success: false, error }
      }
      finally {
        this.isLoading = false
      }
    },

    /* ==========================================
       3. Google OAuth Callback
    ========================================== */
    async handleOAuthCallback() {
      this.isLoading = true

      try {
        // Gọi hàm parse OAuth callback từ service
        const result: any = await handleOAuthCallback()

        if (!result || !result.success || !result.accessToken) {
          return { success: false }
        }

        // Lưu token vào Store & LocalStorage
        this.token = result.accessToken
        local.setAccessToken(this.token)

        // Nếu có refreshToken, lưu thêm
        if (result.refreshToken) {
          local.setRefreshToken(result.refreshToken)
        }

        // Token đã có, giờ lấy thông tin User
        const userInfo = await this.getUserInfo()

        if (!userInfo) {
          return { success: false, message: 'Không lấy được thông tin user' }
        }

        // Init route theo role
        const routeStore = useRouteStore()
        await routeStore.initAuthRoute()

        // Xóa query trên URL
        window.history.replaceState({}, document.title, window.location.pathname)

        return { success: true }
      }
      catch (error) {
        console.error('Lỗi xử lý Google Callback:', error)
        return { success: false, error }
      }
      finally {
        this.isLoading = false
      }
    },

    /* ==========================================
       4. Redirect sang Google
    ========================================== */
    loginWithGoogle() {
      import('@/service/api/login').then(({ loginWithGoogleAdmin }) => {
        loginWithGoogleAdmin()
      })
    },

    /* ==========================================
       5. Logout
    ========================================== */
    async logout() {
      this.clearAuthStorage()

      const routeStore = useRouteStore()
      routeStore.resetRouteStore()

      const tabStore = useTabStore()
      tabStore.clearAllTabs()

      this.$reset()

      router.replace({ name: 'login' })
    },

    clearAuthStorage() {
      local.remove('accessToken')
      local.remove('userInfo')
      local.remove('refreshToken')

      const domain = window.location.hostname

      document.cookie
        = `screen_for_role=; expires=Thu, 01 Jan 1970 00:00:00 UTC; ` + `path=/; domain=${domain}`
    },
  },
})
