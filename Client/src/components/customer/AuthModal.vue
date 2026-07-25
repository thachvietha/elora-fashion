<script setup lang="ts">
import { ref, reactive, nextTick, watch } from 'vue'
import {
  NModal,
  NTabs,
  NTabPane,
  NForm,
  NFormItem,
  NInput,
  NButton,
  useMessage,
  NIcon,
  NDivider
} from 'naive-ui'
import { LogoGoogle } from '@vicons/ionicons5'
import { useCustomerAuthStore } from '@/store/customerAuth'
import { forgotPassword, resetPassword } from '@/api/customerAuth.api'

const props = defineProps<{
  show: boolean
  initialTab?: 'login' | 'register'
  hideTab?: boolean
}>()

const emit = defineEmits<{
  (e: 'update:show', value: boolean): void
  (e: 'success'): void
}>()

const message = useMessage()
const authStore = useCustomerAuthStore()

const activeTab = ref('login')
const isProcessingGoogle = ref(false)
const isResettingPassword = ref(false)
const resetStep = ref<'email' | 'reset'>('email')
const resetLoading = ref(false)
const resetModel = reactive({
  email: '',
  otp: '',
  newPassword: '',
  confirmPassword: '',
})

const openForgotPassword = () => {
  resetModel.email = loginModel.taiKhoan.includes('@') ? loginModel.taiKhoan : ''
  resetModel.otp = ''
  resetModel.newPassword = ''
  resetModel.confirmPassword = ''
  resetStep.value = 'email'
  isResettingPassword.value = true
}

const sendResetOtp = async () => {
  if (!resetModel.email || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(resetModel.email)) {
    message.warning('Vui lòng nhập email hợp lệ')
    return
  }
  resetLoading.value = true
  try {
    const response: any = await forgotPassword(resetModel.email.trim())
    const body = response?.data || response
    if (body?.isSuccess === false || body?.success === false) {
      message.error(body?.message || 'Không thể gửi mã OTP')
      return
    }
    resetStep.value = 'reset'
    message.success(body?.message || 'Đã gửi mã OTP về email')
  } catch (error: any) {
    message.error(error?.response?.data?.message || 'Không thể gửi mã OTP')
  } finally {
    resetLoading.value = false
  }
}

const submitResetPassword = async () => {
  if (!/^\d{6}$/.test(resetModel.otp)) {
    message.warning('Mã OTP phải gồm 6 chữ số')
    return
  }
  if (resetModel.newPassword.length < 8) {
    message.warning('Mật khẩu mới phải có ít nhất 8 ký tự')
    return
  }
  if (resetModel.newPassword !== resetModel.confirmPassword) {
    message.warning('Mật khẩu xác nhận không khớp')
    return
  }
  resetLoading.value = true
  try {
    const response: any = await resetPassword({ ...resetModel })
    const body = response?.data || response
    if (body?.isSuccess === false || body?.success === false) {
      message.error(body?.message || 'Không thể đặt lại mật khẩu')
      return
    }
    message.success(body?.message || 'Đặt lại mật khẩu thành công')
    loginModel.taiKhoan = resetModel.email
    loginModel.password = ''
    isResettingPassword.value = false
  } catch (error: any) {
    message.error(error?.response?.data?.message || 'Không thể đặt lại mật khẩu')
  } finally {
    resetLoading.value = false
  }
}



const isVerifyingOtp = ref(false)
const otpModel = reactive({ otp: '' })
const countdown = ref(0)
let timer: any = null
const startCountdown = () => {
  countdown.value = 60
  if (timer) clearInterval(timer)
  timer = setInterval(() => {
    if (countdown.value > 0) {
      countdown.value--
    } else {
      clearInterval(timer)
    }
  }, 1000)
}

const handleVerifyOtp = async () => {
  if (!otpModel.otp) {
    message.warning('Vui lòng nhập mã OTP')
    return
  }
  const res = await authStore.verifyOtp({ email: registerModel.email, otp: otpModel.otp })
  if (res.success) {
    message.success('Đăng ký và xác thực thành công!')
    isVerifyingOtp.value = false
    otpModel.otp = ''
    activeTab.value = 'login'
    loginModel.taiKhoan = registerModel.taiKhoan
    loginModel.password = ''
  } else {
    message.error(res.error || 'Mã OTP không hợp lệ')
  }
}

const handleResendOtp = async () => {
  if (countdown.value > 0) return
  
  const res = await authStore.register({
    hoVaTen: registerModel.hoVaTen,
    taiKhoan: registerModel.taiKhoan,
    email: registerModel.email,
    soDienThoai: registerModel.soDienThoai,
    password: registerModel.password
  })
  if (res.success) {
    message.success('Đã gửi lại mã OTP')
    startCountdown()
  } else {
    message.error(res.error || res.message || 'Lỗi gửi lại mã')
  }
}

// --- Login Form ---
const loginFormRef = ref<any>(null)
const loginModel = reactive({
  taiKhoan: '',
  password: '',
})
const loginRules = {
  taiKhoan: { required: true, message: 'Vui lòng nhập tài khoản', trigger: ['input', 'blur'] },
  password: { required: true, message: 'Vui lòng nhập mật khẩu', trigger: ['input', 'blur'] },
}

// --- Register Form ---
const registerFormRef = ref<any>(null)
const registerModel = reactive({
  hoVaTen: '',
  taiKhoan: '',
  email: '',
  soDienThoai: '',
  password: '',
  confirmPassword: '',
})
const registerRules = {
  hoVaTen: { required: true, message: 'Vui lòng nhập họ tên', trigger: ['input', 'blur'] },
  email: [
    { required: true, message: 'Vui lòng nhập email', trigger: ['input', 'blur'] },
    { type: 'email', message: 'Email không hợp lệ', trigger: ['input', 'blur'] }
  ],
  soDienThoai: { required: true, message: 'Vui lòng nhập số điện thoại', trigger: ['input', 'blur'] },
  password: { required: true, message: 'Vui lòng nhập mật khẩu', trigger: ['input', 'blur'] },
  confirmPassword: [
    { required: true, message: 'Vui lòng xác nhận mật khẩu', trigger: ['input', 'blur'] },
    {
      validator: (rule: any, value: string) => value === registerModel.password,
      message: 'Mật khẩu xác nhận không khớp',
      trigger: ['input', 'blur'],
    }
  ],
}

const handleClose = () => {
  emit('update:show', false)
}

// Khi modal mở: set đúng tab | Khi modal đóng: clear toàn bộ form data
watch(() => props.show, (val) => {
  if (val) {
    activeTab.value = props.initialTab || 'login'
  } else {
    loginModel.taiKhoan = ''
    loginModel.password = ''
    registerModel.hoVaTen = ''
    registerModel.taiKhoan = ''
    registerModel.email = ''
    registerModel.soDienThoai = ''
    registerModel.password = ''
    registerModel.confirmPassword = ''
    otpModel.otp = ''
    isVerifyingOtp.value = false
    isResettingPassword.value = false
    resetModel.email = ''
    resetModel.otp = ''
    resetModel.newPassword = ''
    resetModel.confirmPassword = ''
  }
})

const isSubmitting = ref(false)
const handleLogin = (e: Event) => {
  e.preventDefault()
  if (isSubmitting.value) return
  isSubmitting.value = true
  loginFormRef.value?.validate(async (errors: any) => {
    if (!errors) {
      const res = await authStore.login({
        taiKhoan: loginModel.taiKhoan,
        password: loginModel.password
      })
      if (res.success) {
        message.success('Đăng nhập thành công')
        emit('success')
        handleClose()
      } else {
        message.error(res.error || res.message || 'Đăng nhập thất bại')
      }
    }
    isSubmitting.value = false
  })
}

const handleRegister = (e: Event) => {
  e.preventDefault()
  registerFormRef.value?.validate(async (errors: any) => {
    if (!errors) {
      // Auto-generate taiKhoan from email prefix
      const emailPrefix = registerModel.email.split('@')[0]
      const randomSuffix = Math.floor(Math.random() * 10000).toString().padStart(4, '0')
      registerModel.taiKhoan = `${emailPrefix}${randomSuffix}`

      const res = await authStore.register({
        hoVaTen: registerModel.hoVaTen,
        taiKhoan: registerModel.taiKhoan,
        email: registerModel.email,
        soDienThoai: registerModel.soDienThoai,
        password: registerModel.password
      })
      if (res.success) {
        message.success(res.message || 'Đã gửi OTP. Vui lòng kiểm tra email.')
        isVerifyingOtp.value = true
        startCountdown()
      } else {
        message.error(res.error || res.message || 'Đăng ký thất bại')
      }
    }
  })
}

const handleGoogleLogin = () => {
  const clientId = import.meta.env.VITE_GOOGLE_CLIENT_ID
  if (!clientId) {
    message.error('Vui lòng cấu hình VITE_GOOGLE_CLIENT_ID trong file .env để sử dụng đăng nhập Google.')
    return
  }

  const doLogin = () => {
    const client = (window as any).google.accounts.oauth2.initTokenClient({
      client_id: clientId,
      scope: 'email profile openid',
      callback: async (tokenResponse: any) => {
        if (tokenResponse.error) {
          message.error('Đăng nhập Google thất bại: ' + tokenResponse.error)
          return
        }
        try {
          // Lấy thông tin user từ access token
          const userInfoRes = await fetch('https://www.googleapis.com/oauth2/v3/userinfo', {
            headers: { Authorization: `Bearer ${tokenResponse.access_token}` }
          })
          const userInfo = await userInfoRes.json()

          const payload = {
            email: userInfo.email,
            googleId: userInfo.sub,
            name: userInfo.name,
            picture: userInfo.picture
          }

          // Đóng modal ngay lập tức trước khi gọi API để tránh flash
          isProcessingGoogle.value = false
          handleClose()
          await nextTick()
          const res = await authStore.loginGoogle(payload)
          if (res.success) {
            message.success('Đăng nhập Google thành công')
            emit('success')
          } else {
            message.error(res.error || res.message || 'Đăng nhập Google thất bại')
          }
        } catch (e) {
          console.error('Lỗi xử lý đăng nhập Google:', e)
          message.error('Có lỗi xảy ra khi xử lý đăng nhập Google')
        }
      }
    })
    // prompt: 'select_account' mở trang Google chọn tài khoản đầy đủ (dạng 2)
    isProcessingGoogle.value = true
    client.requestAccessToken({ prompt: 'select_account' })
  }

  if (!(window as any).google?.accounts?.oauth2) {
    const script = document.createElement('script')
    script.src = 'https://accounts.google.com/gsi/client'
    script.async = true
    script.defer = true
    script.onload = doLogin
    document.head.appendChild(script)
  } else {
    doLogin()
  }
}
</script>

<template>
  <NModal
    :show="props.show"
    @update:show="!isProcessingGoogle && $emit('update:show', $event)"
    class="auth-modal"
    :bordered="false"
    :style="{ width: '480px', borderRadius: '24px', overflow: 'hidden', padding: '0', background: 'transparent' }"
  >
    <div class="auth-modal-wrapper">
      <div class="auth-banner">
        <h2 class="auth-title">Chào mừng bạn!</h2>
        <p class="auth-subtitle">Cùng Elora Fashion khám phá bộ sưu tập mới</p>
      </div>
      
      <div class="auth-content">
        <div v-if="isResettingPassword" class="auth-form">
          <h2 style="margin: 0 0 8px; text-align: center;">Quên mật khẩu</h2>
          <p style="margin: 0 0 24px; color: #777; text-align: center;">
            {{ resetStep === 'email' ? 'Nhập email để nhận mã OTP' : `Mã OTP đã được gửi đến ${resetModel.email}` }}
          </p>
          <template v-if="resetStep === 'email'">
            <NInput v-model:value="resetModel.email" placeholder="Địa chỉ email" class="premium-input" />
            <NButton type="primary" block size="large" :loading="resetLoading" class="submit-btn" style="margin-top: 20px;" @click="sendResetOtp">
              GỬI MÃ OTP
            </NButton>
          </template>
          <template v-else>
            <NInput v-model:value="resetModel.otp" maxlength="6" placeholder="Mã OTP gồm 6 chữ số" class="premium-input" />
            <NInput v-model:value="resetModel.newPassword" type="password" show-password-on="click" placeholder="Mật khẩu mới" class="premium-input" style="margin-top: 14px;" />
            <NInput v-model:value="resetModel.confirmPassword" type="password" show-password-on="click" placeholder="Xác nhận mật khẩu mới" class="premium-input" style="margin-top: 14px;" />
            <NButton type="primary" block size="large" :loading="resetLoading" class="submit-btn" style="margin-top: 20px;" @click="submitResetPassword">
              ĐẶT LẠI MẬT KHẨU
            </NButton>
            <NButton text type="primary" block style="margin-top: 14px;" :disabled="resetLoading" @click="sendResetOtp">
              Gửi lại mã OTP
            </NButton>
          </template>
          <NButton text block style="margin-top: 18px;" @click="isResettingPassword = false">
            Quay lại đăng nhập
          </NButton>
        </div>
        <NTabs v-else v-model:value="activeTab" type="segment" animated :class="['auth-tabs', { 'hide-tab-header': props.hideTab }]" size="large">
          <!-- ĐĂNG NHẬP -->
          <NTabPane name="login" tab="Đăng nhập">
            <NForm
              ref="loginFormRef"
              :model="loginModel"
              :rules="loginRules"
              size="large"
              @keyup.enter="handleLogin"
              class="auth-form"
              :show-label="false"
            >
              <NFormItem path="taiKhoan">
                <NInput v-model:value="loginModel.taiKhoan" placeholder="Tài khoản hoặc Email" class="premium-input" />
              </NFormItem>
              <NFormItem path="password">
                <NInput
                  v-model:value="loginModel.password"
                  type="password"
                  show-password-on="click"
                  placeholder="Mật khẩu"
                  class="premium-input"
                />
              </NFormItem>
              
              <div class="forgot-password">
                <a href="#" @click.prevent="activeTab = 'register'" class="register-link">Đăng ký mới</a>
                <a href="#" @click.prevent="openForgotPassword">Quên mật khẩu?</a>
              </div>

              <NButton
                type="primary"
                block
                size="large"
                :loading="authStore.isLoading"
                @click="handleLogin"
                class="submit-btn"
              >
                ĐĂNG NHẬP
              </NButton>
              
              <NDivider dashed style="margin: 24px 0; color: #999; font-size: 13px;">Hoặc tiếp tục với</NDivider>
              
              <NButton
                block
                size="large"
                @click="handleGoogleLogin"
                class="google-btn"
              >
                <template #icon>
                  <NIcon :component="LogoGoogle" />
                </template>
                Google
              </NButton>
            </NForm>
          </NTabPane>

          <!-- ĐĂNG KÝ -->
          <NTabPane name="register" tab="Đăng ký">
            <template v-if="!isVerifyingOtp">
            <NForm
              ref="registerFormRef"
              :model="registerModel"
              :rules="registerRules"
              size="large"
              class="auth-form"
              :show-label="false"
            >
              <NFormItem path="hoVaTen">
                <NInput v-model:value="registerModel.hoVaTen" placeholder="Họ và tên" class="premium-input" />
              </NFormItem>
              <NFormItem path="email">
                <NInput v-model:value="registerModel.email" placeholder="Địa chỉ email" class="premium-input" />
              </NFormItem>
              <NFormItem path="soDienThoai">
                <NInput v-model:value="registerModel.soDienThoai" placeholder="Số điện thoại" class="premium-input" />
              </NFormItem>
              <NFormItem path="password">
                <NInput
                  v-model:value="registerModel.password"
                  type="password"
                  show-password-on="click"
                  placeholder="Mật khẩu"
                  class="premium-input"
                />
              </NFormItem>
              <NFormItem path="confirmPassword">
                <NInput
                  v-model:value="registerModel.confirmPassword"
                  type="password"
                  show-password-on="click"
                  placeholder="Nhập lại mật khẩu"
                  class="premium-input"
                />
              </NFormItem>

              <NButton
                type="primary"
                block
                size="large"
                :loading="authStore.isLoading"
                @click="handleRegister"
                class="submit-btn"
                style="margin-top: 12px;"
              >
                ĐĂNG KÝ
              </NButton>

              <div style="text-align: center; margin-top: 16px; font-size: 13px; color: #888;">
                Đã có tài khoản?
                <a href="#" @click.prevent="activeTab = 'login'" style="color: #A88148; font-weight: 600; text-decoration: none; margin-left: 4px;">Đăng nhập</a>
              </div>
            </NForm>
            </template>
            <template v-else>
              <div class="verify-section" style="margin-top: 24px; text-align: center;">
                <p style="margin-bottom: 24px; color: #555; line-height: 1.5;">Vui lòng nhập mã gồm 6 chữ số đã được gửi đến email <br/><b>{{ registerModel.email }}</b></p>
                <NInput v-model:value="otpModel.otp" placeholder="Nhập mã OTP" class="premium-input" style="text-align: center; font-size: 18px; letter-spacing: 4px; margin-bottom: 24px; height: 52px; font-weight: 600;" />
                <NButton type="primary" block size="large" :loading="authStore.isLoading" @click="handleVerifyOtp" class="submit-btn">XÁC NHẬN</NButton>
                
                <div style="margin-top: 24px; font-size: 14px;">
                  <span v-if="countdown > 0" style="color: #888;">Gửi lại mã sau {{ countdown }}s</span>
                  <a v-else href="#" @click.prevent="handleResendOtp" style="color: #A88148; font-weight: 600; text-decoration: none;">Gửi lại mã OTP</a>
                </div>
                
                <div style="margin-top: 16px;">
                  <a href="#" @click.prevent="isVerifyingOtp = false" style="color: #666; font-size: 13px; text-decoration: none;">Quay lại form đăng ký</a>
                </div>
              </div>
            </template>
          </NTabPane>
        </NTabs>
      </div>
    </div>
  </NModal>
</template>

<style scoped>
.auth-modal-wrapper {
  background: white;
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.15);
}

.auth-banner {
  background: linear-gradient(135deg, #1f1f1f 0%, #3a3a3a 100%);
  padding: 40px 32px 30px;
  text-align: center;
  position: relative;
}

.auth-title {
  font-size: 26px;
  font-weight: 800;
  color: #fff;
  margin: 0 0 8px 0;
  letter-spacing: 0.5px;
}

.auth-subtitle {
  font-size: 14px;
  color: #d1d1d1;
  margin: 0;
}

.auth-content {
  padding: 24px 32px 36px;
  background: #fff;
}

.auth-tabs {
  margin-top: -10px;
}

/* Ẩn tab switcher khi chỉ muốn hiện form đăng nhập */
.hide-tab-header :deep(.n-tabs-nav) {
  display: none;
}
.hide-tab-header :deep(.n-tab-pane) {
  padding-top: 0 !important;
}

.auth-form {
  margin-top: 24px;
}

.forgot-password {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  margin-top: -12px;
}

.forgot-password a {
  color: #888;
  font-size: 13px;
  text-decoration: none;
  transition: all 0.2s;
}

.forgot-password a:hover {
  color: #A88148;
}

.register-link {
  color: #A88148 !important;
  font-weight: 500;
}

/* Premium Inputs */
.premium-input {
  border-radius: 12px;
  background-color: #f9fafb;
}

:deep(.n-input) {
  border-radius: 12px;
  background-color: #f9fafb;
  border: 1px solid #e5e7eb;
}

:deep(.n-input .n-input__input-el) {
  height: 46px;
}

:deep(.n-input:hover) {
  border-color: #d1b48b;
}

:deep(.n-input.n-input--focus) {
  border-color: #A88148;
  background-color: #fff;
  box-shadow: 0 0 0 3px rgba(168, 129, 72, 0.15);
}

/* Form Item adjustments */
:deep(.n-form-item-feedback-wrapper) {
  min-height: 20px;
  padding-top: 2px;
  font-size: 12px;
}

/* Primary Button */
.submit-btn {
  background: linear-gradient(135deg, #b0894e 0%, #8e6a34 100%);
  border: none;
  font-weight: 700;
  font-size: 15px;
  letter-spacing: 1px;
  border-radius: 12px;
  height: 48px;
  transition: all 0.3s ease;
  color: white;
  box-shadow: 0 4px 14px rgba(168, 129, 72, 0.25);
}

.submit-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(168, 129, 72, 0.35);
  background: linear-gradient(135deg, #c09758 0%, #9a743a 100%);
}

.submit-btn:active {
  transform: translateY(0);
}

/* Google Button */
.google-btn {
  border-radius: 12px;
  height: 48px;
  font-weight: 600;
  color: #333;
  border: 1px solid #ddd;
  background: white;
  transition: all 0.3s;
}

.google-btn:hover {
  background: #fafafa;
  border-color: #ccc;
  transform: translateY(-1px);
  box-shadow: 0 4px 10px rgba(0,0,0,0.05);
}

/* Tabs styling */
:deep(.n-tabs-tab) {
  font-weight: 600;
  font-size: 15px;
  border-radius: 10px !important;
}

:deep(.n-tabs-tab--active) {
  color: #333 !important;
  background-color: #fff !important;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05) !important;
}

:deep(.n-tabs-rail) {
  background-color: #f1f3f5 !important;
  border-radius: 12px !important;
  padding: 4px !important;
}
</style>
