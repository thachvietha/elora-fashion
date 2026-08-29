import { defineStore } from 'pinia'
import { router } from '@/router'
import { fetchLogin, handleOAuthCallback } from '@/service'
import { fetchUserProfile } from '@/service/api/login'
import { local } from '@/utils'
import { useRouteStore } from './router'
import { useTabStore } from './tab'

interface UserInfo {
  id?: number | string
  email?: string
  name?: string
  hoVaTen?: string
  role: string
  vaiTro?: string
  picture?: string
  avatar?: string
  anhNhanVien?: string
  anhKhachHang?: string
  maNhanVien?: string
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
    normalizeUserInfo(raw: any, fallbackEmail = ''): UserInfo {
      const email = raw?.email || fallbackEmail || ''
      const fullName = raw?.hoVaTen || raw?.name || raw?.fullName || ''
      const avatar = raw?.anhKhachHang || raw?.anhNhanVien || raw?.picture || raw?.avatar || raw?.image || ''
      const normalizedRole = raw?.role || ''

      return {
        ...raw,
        id: raw?.id ?? raw?.userId ?? '',
        email,
        role: normalizedRole,
        vaiTro: raw?.vaiTro || '',
        hoVaTen: fullName,
        name: fullName || (email ? email.split('@')[0] : 'User'),
        picture: avatar,
        avatar,
        anhNhanVien: raw?.anhNhanVien || avatar,
        anhKhachHang: raw?.anhKhachHang || avatar,
        maNhanVien: raw?.maNhanVien || '',
      }
    },

    /* ==========================================
       1. Lấy thông tin user (từ DB, không phải JWT token)
    ========================================== */
    async getUserInfo() {
      try {
        // Gọi /auth/profile để lấy thông tin mới nhất từ DB (hoVaTen, anhNhanVien...)
        const res: any = await fetchUserProfile()

        const profileData = res?.data && (res?.success === true || res?.isSuccess === true)
          ? res.data
          : res?.data || res

        if (profileData) {
          // role là mã kỹ thuật để phân quyền, vaiTro chỉ để hiển thị
          const role = profileData?.role || this.userInfo?.role || ''
          this.userInfo = this.normalizeUserInfo({ ...profileData, role }, this.userInfo?.email || '')
          local.set('userInfo', this.userInfo)
          return this.userInfo
        }
      }
      catch (error) {
        console.error('Lỗi khi lấy thông tin user từ profile:', error)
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
          return {
            success: false,
            message: res?.message || finalData?.message || 'Tài khoản hoặc mật khẩu không chính xác',
          }
        }

        this.token = token

        // Lưu refreshToken nếu có
        const refreshToken = finalData?.refreshToken || res?.refreshToken
        if (refreshToken) {
          local.setRefreshToken(refreshToken)
        }

        local.setAccessToken(this.token)

        // Lưu tạm từ response login, sau đó đồng bộ lại bằng API user info/profile nếu có.
        this.userInfo = this.normalizeUserInfo(finalData, account)
        local.set('userInfo', this.userInfo)

        try {
          await this.getUserInfo()
        }
        catch (syncError) {
          console.warn('Không đồng bộ được user info ngay sau login, dùng dữ liệu fallback từ login response.', syncError)
        }

        // Init route theo role
        const routeStore = useRouteStore()
        await routeStore.initAuthRoute()

        return { success: true, firstLogin: finalData?.firstLogin }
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
      // Dọn cả các key không có prefix/legacy để token không còn sót lại sau đăng xuất.
      window.localStorage.removeItem('accessToken')
      window.localStorage.removeItem('refreshToken')

      const domain = window.location.hostname

      document.cookie
        = `screen_for_role=; expires=Thu, 01 Jan 1970 00:00:00 UTC; ` + `path=/; domain=${domain}`
    },
  },
})
