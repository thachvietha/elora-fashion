<script setup lang="ts">
import { computed, ref } from 'vue'
import type { FormInst } from 'naive-ui'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/store'
import { local } from '@/utils'
import { fetchChangePassword } from '@/service'

const emit = defineEmits(['update:modelValue'])
const router = useRouter()
const authStore = useAuthStore()

const isLoading = ref(false)
const formRef = ref<FormInst | null>(null)

const formValue = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const rules = computed(() => {
  return {
    oldPassword: { required: true, trigger: 'blur', message: 'Vui lòng nhập mật khẩu hiện tại' },
    newPassword: { required: true, trigger: 'blur', message: 'Vui lòng nhập mật khẩu mới' },
    confirmPassword: { 
      required: true, 
      trigger: 'blur', 
      message: 'Vui lòng xác nhận mật khẩu mới',
      validator: (rule: any, value: string) => {
        if (!value) return new Error('Vui lòng xác nhận mật khẩu mới')
        if (value !== formValue.value.newPassword) return new Error('Mật khẩu xác nhận không khớp')
        return true
      }
    },
  }
})

async function handleChangePassword() {
  formRef.value?.validate(async (errors) => {
    if (errors) return

    isLoading.value = true
    try {
      // Gọi API đổi mật khẩu
      const res: any = await fetchChangePassword({
        oldPassword: formValue.value.oldPassword,
        newPassword: formValue.value.newPassword,
        confirmPassword: formValue.value.confirmPassword
      })

      if (res.success || res.code === 200 || res.status === 200 || res.data) {
        window.$message?.success('Đổi mật khẩu thành công!')
        
        // Tiếp tục chuyển hướng sau khi đăng nhập thành công
        const redirect = router.currentRoute.value.query.redirect as string
        const role = authStore.userRole

        if (redirect) {
          router.push(redirect)
        } else {
          if (role.toUpperCase() === 'ADMIN' || role.toUpperCase() === 'STAFF') {
            router.push('/ban-hang')
          } else {
            router.push('/')
          }
        }
      } else {
        window.$message?.error(res.message || 'Có lỗi xảy ra khi đổi mật khẩu')
      }
    } catch (error: any) {
      console.error('Lỗi khi đổi mật khẩu:', error)
      const msg = error?.response?.data?.message || 'Có lỗi xảy ra khi đổi mật khẩu'
      window.$message?.error(msg)
    } finally {
      isLoading.value = false
    }
  })
}

function handleCancel() {
  // Đăng xuất nếu huỷ
  authStore.logout()
  emit('update:modelValue', 'login')
}
</script>

<template>
  <div>
    <n-h2 depth="3" class="text-center">
      Đổi mật khẩu bắt buộc
    </n-h2>
    <n-p class="text-center" style="margin-bottom: 24px;">
      Bạn đang đăng nhập lần đầu tiên. Vui lòng đổi mật khẩu để tiếp tục sử dụng hệ thống.
    </n-p>
    
    <n-form ref="formRef" :rules="rules" :model="formValue" :show-label="false" size="large">
      <n-form-item path="oldPassword">
        <n-input
          v-model:value="formValue.oldPassword"
          type="password"
          placeholder="Mật khẩu hiện tại"
          clearable
          show-password-on="click"
        />
      </n-form-item>
      
      <n-form-item path="newPassword">
        <n-input
          v-model:value="formValue.newPassword"
          type="password"
          placeholder="Mật khẩu mới"
          clearable
          show-password-on="click"
        />
      </n-form-item>
      
      <n-form-item path="confirmPassword">
        <n-input
          v-model:value="formValue.confirmPassword"
          type="password"
          placeholder="Xác nhận mật khẩu mới"
          clearable
          show-password-on="click"
        />
      </n-form-item>

      <n-form-item>
        <n-space vertical :size="20" class="w-full">
          <n-button
            block
            type="primary"
            size="large"
            :loading="isLoading"
            @click="handleChangePassword"
          >
            Đổi mật khẩu và tiếp tục
          </n-button>
          
          <n-button
            block
            size="large"
            @click="handleCancel"
          >
            Đăng xuất
          </n-button>
        </n-space>
      </n-form-item>
    </n-form>
  </div>
</template>

<style scoped></style>
