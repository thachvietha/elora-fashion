<script setup lang="ts">
import { ref, reactive } from 'vue'
import {
  NForm,
  NFormItem,
  NInput,
  NButton,
  useMessage
} from 'naive-ui'
import { changePasswordCustomer } from '@/api/customerAuth.api'

const message = useMessage()
const isSaving = ref(false)

const formRef = ref<any>(null)
const model = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const rules = {
  oldPassword: { required: true, message: 'Vui lòng nhập mật khẩu hiện tại', trigger: ['input', 'blur'] },
  newPassword: [
    { required: true, message: 'Vui lòng nhập mật khẩu mới', trigger: ['input', 'blur'] },
    { min: 6, message: 'Mật khẩu phải có ít nhất 6 ký tự', trigger: ['input', 'blur'] }
  ],
  confirmPassword: [
    { required: true, message: 'Vui lòng xác nhận mật khẩu mới', trigger: ['input', 'blur'] },
    {
      validator: (rule: any, value: string) => value === model.newPassword,
      message: 'Mật khẩu xác nhận không khớp',
      trigger: ['input', 'blur'],
    }
  ]
}

const handleUpdate = (e: Event) => {
  e.preventDefault()
  formRef.value?.validate(async (errors: any) => {
    if (!errors) {
      isSaving.value = true
      try {
        const payload = {
          oldPassword: model.oldPassword,
          newPassword: model.newPassword,
          confirmPassword: model.confirmPassword
        }
        const res: any = await changePasswordCustomer(payload)
        
        if (res?.success || res?.data?.success || res?.status === 200) {
          message.success('Đổi mật khẩu thành công')
          model.oldPassword = ''
          model.newPassword = ''
          model.confirmPassword = ''
        } else {
          message.error(res?.message || res?.data?.message || 'Đổi mật khẩu thất bại')
        }
      } catch (error: any) {
        message.error(error?.response?.data?.message || 'Có lỗi xảy ra khi đổi mật khẩu')
      } finally {
        isSaving.value = false
      }
    }
  })
}
</script>

<template>
  <div class="profile-container">
    <h2 class="page-title">Đổi mật khẩu</h2>
    <p class="page-subtitle">Để bảo mật tài khoản, vui lòng không chia sẻ mật khẩu cho người khác</p>

    <div class="form-wrapper">
      <NForm
        ref="formRef"
        :model="model"
        :rules="rules"
        label-placement="left"
        label-width="150"
        require-mark-placement="right-hanging"
        size="large"
      >
        <NFormItem path="oldPassword" label="Mật khẩu hiện tại">
          <NInput 
            v-model:value="model.oldPassword" 
            type="password" 
            show-password-on="click" 
            placeholder="Nhập mật khẩu hiện tại" 
            class="premium-input" 
          />
        </NFormItem>
        
        <NFormItem path="newPassword" label="Mật khẩu mới">
          <NInput 
            v-model:value="model.newPassword" 
            type="password" 
            show-password-on="click" 
            placeholder="Nhập mật khẩu mới" 
            class="premium-input" 
          />
        </NFormItem>

        <NFormItem path="confirmPassword" label="Xác nhận mật khẩu">
          <NInput 
            v-model:value="model.confirmPassword" 
            type="password" 
            show-password-on="click" 
            placeholder="Nhập lại mật khẩu mới" 
            class="premium-input" 
          />
        </NFormItem>

        <div class="submit-wrapper">
          <NButton
            type="primary"
            size="large"
            class="submit-btn"
            :loading="isSaving"
            @click="handleUpdate"
          >
            XÁC NHẬN
          </NButton>
        </div>
      </NForm>
    </div>
  </div>
</template>

<style scoped>
.profile-container {
  max-width: 800px;
}

.page-title {
  font-size: 24px;
  font-weight: 700;
  color: #333;
  margin: 0 0 8px 0;
}

.page-subtitle {
  font-size: 14px;
  color: #666;
  margin: 0 0 32px 0;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.form-wrapper {
  max-width: 500px;
}

/* Premium Inputs */
.premium-input {
  border-radius: 8px;
}

:deep(.n-input) {
  border-radius: 8px;
}

:deep(.n-input:hover) {
  border-color: #d1b48b;
}

:deep(.n-input.n-input--focus) {
  border-color: #A88148;
  box-shadow: 0 0 0 2px rgba(168, 129, 72, 0.1);
}

.submit-wrapper {
  margin-top: 32px;
  padding-left: 150px;
}

.submit-btn {
  background: linear-gradient(135deg, #b0894e 0%, #8e6a34 100%);
  border: none;
  font-weight: 600;
  font-size: 15px;
  letter-spacing: 0.5px;
  border-radius: 8px;
  height: 44px;
  padding: 0 32px;
  transition: all 0.3s ease;
  color: white;
  box-shadow: 0 4px 14px rgba(168, 129, 72, 0.2);
}

.submit-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(168, 129, 72, 0.3);
  background: linear-gradient(135deg, #c09758 0%, #9a743a 100%);
}

.submit-btn:active {
  transform: translateY(0);
}

@media (max-width: 768px) {
  :deep(.n-form) {
    flex-direction: column;
  }
  
  :deep(.n-form-item-label) {
    width: 100% !important;
    text-align: left !important;
    margin-bottom: 8px;
  }
  
  .submit-wrapper {
    padding-left: 0;
  }
  
  .submit-btn {
    width: 100%;
  }
}
</style>
