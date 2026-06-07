<script setup lang="ts">
import { ref } from 'vue'
import type { FormInst, FormRules } from 'naive-ui'
import { fetchChangePassword } from '@/service/api/login'

const props = defineProps<{
  show: boolean
}>()

const emit = defineEmits<{
  (e: 'update:show', value: boolean): void
}>()

const formRef = ref<FormInst | null>(null)
const isLoading = ref(false)

const formData = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: '',
})

const rules: FormRules = {
  oldPassword: [
    { required: true, message: 'Vui lòng nhập mật khẩu hiện tại', trigger: 'blur' },
  ],
  newPassword: [
    { required: true, message: 'Vui lòng nhập mật khẩu mới', trigger: 'blur' },
    { min: 6, message: 'Mật khẩu phải từ 6 ký tự trở lên', trigger: 'blur' },
  ],
  confirmPassword: [
    { required: true, message: 'Vui lòng xác nhận mật khẩu mới', trigger: 'blur' },
    {
      validator: (rule: any, value: string) => value === formData.value.newPassword,
      message: 'Mật khẩu xác nhận không khớp',
      trigger: ['blur', 'input'],
    },
  ],
}

function handleClose() {
  emit('update:show', false)
  formData.value = { oldPassword: '', newPassword: '', confirmPassword: '' }
}

async function handleSubmit() {
  try {
    await formRef.value?.validate()
    isLoading.value = true
    await fetchChangePassword(formData.value)
    window.$message?.success('Đổi mật khẩu thành công')
    handleClose()
  } catch (error: any) {
    if (error?.message) {
      // The API error interceptor might already show the message, but just in case
      console.error(error)
    }
  } finally {
    isLoading.value = false
  }
}
</script>

<template>
  <n-modal
    :show="show"
    @update:show="handleClose"
    preset="card"
    title="Đổi mật khẩu"
    class="max-w-[450px]"
    :mask-closable="false"
  >
    <n-form ref="formRef" :model="formData" :rules="rules" label-placement="top" size="medium">
      <n-form-item label="Mật khẩu hiện tại" path="oldPassword">
        <n-input
          v-model:value="formData.oldPassword"
          type="password"
          show-password-on="click"
          placeholder="Nhập mật khẩu hiện tại"
        />
      </n-form-item>
      
      <n-form-item label="Mật khẩu mới" path="newPassword">
        <n-input
          v-model:value="formData.newPassword"
          type="password"
          show-password-on="click"
          placeholder="Nhập mật khẩu mới"
        />
      </n-form-item>
      
      <n-form-item label="Xác nhận mật khẩu mới" path="confirmPassword">
        <n-input
          v-model:value="formData.confirmPassword"
          type="password"
          show-password-on="click"
          placeholder="Nhập lại mật khẩu mới"
          @keydown.enter="handleSubmit"
        />
      </n-form-item>
    </n-form>
    
    <template #footer>
      <div class="flex justify-end gap-3">
        <n-button @click="handleClose" :disabled="isLoading">Hủy</n-button>
        <n-button 
          type="primary" 
          @click="handleSubmit" 
          :loading="isLoading"
          style="background-color:#A98248; border-color:#A98248;"
        >
          Xác nhận đổi
        </n-button>
      </div>
    </template>
  </n-modal>
</template>
