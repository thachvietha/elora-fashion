<script setup lang="ts">
import type { FormInst } from 'naive-ui'
import { fetchForgotPassword, fetchResetPassword } from '@/service/api/login'

const emit = defineEmits(['update:modelValue'])
function toLogin() {
  emit('update:modelValue', 'login')
}
const rules = computed(() => {
  return {
    email: {
      required: true,
      trigger: 'blur',
      message: 'Vui lòng nhập email',
    },
  }
})
const formValue = ref({
  email: '',
  otp: '',
  newPassword: '',
  confirmPassword: '',
})
const formRef = ref<FormInst | null>(null)
const step = ref<'email' | 'reset'>('email')
const loading = ref(false)

async function sendOtp() {
  formRef.value?.validate(async (errors) => {
    if (errors)
      return
    loading.value = true
    try {
      const response: any = await fetchForgotPassword(formValue.value.email.trim())
      if (response?.success === false || response?.isSuccess === false) {
        window.$message?.error(response?.message || 'Không thể gửi mã OTP')
        return
      }
      step.value = 'reset'
      window.$message?.success(response?.message || 'Đã gửi mã OTP về email')
    }
    catch (error: any) {
      window.$message?.error(error?.message || 'Không thể gửi mã OTP')
    }
    finally {
      loading.value = false
    }
  })
}

async function resetPassword() {
  if (!/^\d{6}$/.test(formValue.value.otp)) {
    window.$message?.warning('Mã OTP phải gồm 6 chữ số')
    return
  }
  if (formValue.value.newPassword.length < 8) {
    window.$message?.warning('Mật khẩu mới phải có ít nhất 8 ký tự')
    return
  }
  if (formValue.value.newPassword !== formValue.value.confirmPassword) {
    window.$message?.warning('Mật khẩu xác nhận không khớp')
    return
  }
  loading.value = true
  try {
    const response: any = await fetchResetPassword(formValue.value)
    if (response?.success === false || response?.isSuccess === false) {
      window.$message?.error(response?.message || 'Không thể đặt lại mật khẩu')
      return
    }
    window.$message?.success(response?.message || 'Đặt lại mật khẩu thành công')
    toLogin()
  }
  catch (error: any) {
    window.$message?.error(error?.message || 'Không thể đặt lại mật khẩu')
  }
  finally {
    loading.value = false
  }
}
</script>

<template>
  <div>
    <n-h2 depth="3" class="text-center">
      {{ $t('login.resetPasswordTitle') }}
    </n-h2>
    <n-form ref="formRef" :rules="rules" :model="formValue" :show-label="false" size="large">
      <n-form-item path="email">
        <n-input
          v-model:value="formValue.email"
          clearable
          placeholder="Nhập email tài khoản"
          :disabled="step === 'reset'"
        />
      </n-form-item>
      <template v-if="step === 'reset'">
        <n-form-item>
          <n-input v-model:value="formValue.otp" maxlength="6" clearable placeholder="Mã OTP gồm 6 chữ số" />
        </n-form-item>
        <n-form-item>
          <n-input v-model:value="formValue.newPassword" type="password" show-password-on="click" placeholder="Mật khẩu mới" />
        </n-form-item>
        <n-form-item>
          <n-input v-model:value="formValue.confirmPassword" type="password" show-password-on="click" placeholder="Xác nhận mật khẩu mới" />
        </n-form-item>
      </template>
      <n-form-item>
        <n-space vertical :size="20" class="w-full">
          <n-button block type="primary" :loading="loading" @click="step === 'email' ? sendOtp() : resetPassword()">
            {{ step === 'email' ? 'Gửi mã OTP' : 'Đặt lại mật khẩu' }}
          </n-button>
          <n-button v-if="step === 'reset'" text type="primary" block :disabled="loading" @click="sendOtp">
            Gửi lại mã OTP
          </n-button>
          <n-flex justify="center">
            <n-text>{{ $t('login.haveAccountText') }}</n-text>
            <n-button text type="primary" @click="toLogin">
              {{ $t('login.signIn') }}
            </n-button>
          </n-flex>
        </n-space>
      </n-form-item>
    </n-form>
  </div>
</template>

<style scoped></style>
