<script setup lang="ts">
import { ref, onMounted, reactive, watch, computed } from 'vue'
import {
  NForm,
  NFormItem,
  NInput,
  NDatePicker,
  NButton,
  useMessage,
  NSpin,
  NGrid,
  NGi,
  NAvatar,
  NSelect,
  NIcon
} from 'naive-ui'
import { PersonCircleOutline } from '@vicons/ionicons5'
import { useCustomerAuthStore } from '@/store/customerAuth'
import { updateProfileCustomer } from '@/api/customerAuth.api'
import { fetchPhuongXaQuanHuyen, fetchTinhThanhPho } from '@/service/api/admin/nhanvien'
import dayjs from 'dayjs'

const message = useMessage()
const authStore = useCustomerAuthStore()

const isLoading = ref(true)
const isSaving = ref(false)

const formRef = ref<any>(null)
const model = reactive({
  hoVaTen: '',
  soDienThoai: '',
  ngaySinh: null as number | null,
  tinhId: null as string | null,
  phuongId: null as string | null,
  diaChiChiTiet: ''
})

const tinhThanhPhoOptions = ref<any[]>([])
const phuongOptions = ref<any[]>([])

const rules = {
  hoVaTen: { required: true, message: 'Vui lòng nhập họ tên', trigger: ['input', 'blur'] },
  soDienThoai: [
    { required: true, message: 'Vui lòng nhập số điện thoại', trigger: ['input', 'blur'] },
    { pattern: /^(0[35789])\d{8}$/, message: 'Số điện thoại không hợp lệ', trigger: ['input', 'blur'] }
  ],
  tinhId: { required: true, message: 'Vui lòng chọn tỉnh/thành phố', trigger: 'change' },
  phuongId: { required: true, message: 'Vui lòng chọn phường/xã', trigger: 'change' },
  diaChiChiTiet: { required: true, message: 'Vui lòng nhập địa chỉ chi tiết', trigger: ['input', 'blur'] }
}

let skipTinhWatch = false

onMounted(async () => {
  try {
    await loadTinhThanhPho()
    const userInfo = await authStore.getCustomerInfo()
    if (userInfo) {
      model.hoVaTen = userInfo.hoVaTen || ''
      model.soDienThoai = userInfo.soDienThoai || ''
      
      if (userInfo.ngaySinh) {
        model.ngaySinh = dayjs(userInfo.ngaySinh).valueOf()
      }

      if (userInfo.diaChi) {
        try {
          const parsed = JSON.parse(userInfo.diaChi)
          skipTinhWatch = true
          model.tinhId = parsed.province?.code || null
          skipTinhWatch = false

          if (parsed.province?.code) {
            const res = await fetchPhuongXaQuanHuyen(parsed.province.code)
            phuongOptions.value = res.map((p: any) => ({ label: p.name, value: String(p.code) }))
          }
          model.phuongId = parsed.ward?.code || null
          model.diaChiChiTiet = parsed.detail || ''
        } catch {
          // If not JSON, just put it in detail
          model.diaChiChiTiet = userInfo.diaChi
        }
      }
    }
  } catch (error) {
    message.error('Không thể lấy thông tin tài khoản')
  } finally {
    isLoading.value = false
  }
})

async function loadTinhThanhPho() {
  const res = await fetchTinhThanhPho()
  tinhThanhPhoOptions.value = res.map((p: any) => ({ label: p.name, value: String(p.code) }))
}

watch(
  () => model.tinhId,
  async (newTinhId) => {
    if (skipTinhWatch) return
    model.phuongId = null
    phuongOptions.value = []
    if (!newTinhId) return
    const res = await fetchPhuongXaQuanHuyen(newTinhId)
    phuongOptions.value = res.map((p: any) => ({ label: p.name, value: String(p.code) }))
  }
)

const handleUpdate = (e: Event) => {
  e.preventDefault()
  formRef.value?.validate(async (errors: any) => {
    if (!errors) {
      isSaving.value = true
      try {
        const payload = {
          hoVaTen: model.hoVaTen,
          soDienThoai: model.soDienThoai,
          diaChi: JSON.stringify({
            detail: model.diaChiChiTiet,
            province: {
              code: model.tinhId,
              name: tinhThanhPhoOptions.value.find((t) => t.value === model.tinhId)?.label || '',
            },
            ward: {
              code: model.phuongId,
              name: phuongOptions.value.find((p) => p.value === model.phuongId)?.label || '',
            },
          }),
          ngaySinh: model.ngaySinh ? dayjs(model.ngaySinh).format('YYYY-MM-DD') : ''
        }
        const res: any = await updateProfileCustomer(payload)
        
        if (res?.success || res?.data?.success || res?.status === 200) {
          message.success('Cập nhật thông tin thành công')
          await authStore.getCustomerInfo()
        } else {
          message.error(res?.message || res?.data?.message || 'Cập nhật thất bại')
        }
      } catch (error: any) {
        message.error(error?.response?.data?.message || 'Có lỗi xảy ra khi cập nhật')
      } finally {
        isSaving.value = false
      }
    }
  })
}

const disableFutureDate = (ts: number) => {
  return ts > Date.now()
}

// Compute avatar initial
const avatarInitial = computed(() => {
  return model.hoVaTen ? model.hoVaTen.charAt(0).toUpperCase() : 'K'
})
const hasAvatar = computed(() => !!authStore.userInfo?.anhKhachHang)
</script>

<template>
  <div class="profile-container">
    <div class="header-section">
      <h2 class="page-title">Hồ sơ của tôi</h2>
      <p class="page-subtitle">Quản lý thông tin hồ sơ để bảo mật tài khoản</p>
    </div>

    <div v-if="isLoading" class="loading-wrapper">
      <NSpin size="large" />
    </div>
    
    <div v-else class="content-wrapper">
      <NGrid :x-gap="40" :y-gap="20" cols="1 768:24" responsive="screen">
        <!-- Cột trái: Thông tin hiển thị tóm tắt -->
        <NGi span="1 768:8" class="left-column">
          <div class="avatar-card">
            <div class="avatar-wrapper">
              <NAvatar 
                v-if="hasAvatar" 
                :src="authStore.userInfo?.anhKhachHang" 
                round 
                :size="130" 
                class="user-avatar"
              />
              <NAvatar 
                v-else 
                round 
                :size="130" 
                class="default-avatar"
              >
                {{ avatarInitial }}
              </NAvatar>
            </div>
            <h3 class="user-name">{{ model.hoVaTen || 'Thành viên Elora' }}</h3>
            <p class="user-email">{{ authStore.userInfo?.email || 'Chưa cập nhật email' }}</p>
            
            <div class="account-status">
              <span class="status-badge">Tài khoản đang hoạt động</span>
            </div>
          </div>
        </NGi>

        <!-- Cột phải: Form cập nhật -->
        <NGi span="1 768:16" class="right-column">
          <div class="form-card">
            <NForm
              ref="formRef"
              :model="model"
              :rules="rules"
              label-placement="top"
              require-mark-placement="right-hanging"
              size="large"
            >
              <NGrid :x-gap="20" :y-gap="0" cols="1 768:2">
                <NGi span="1 768:2">
                  <NFormItem path="hoVaTen" label="Họ và tên">
                    <NInput v-model:value="model.hoVaTen" placeholder="Nhập họ và tên" class="premium-input" />
                  </NFormItem>
                </NGi>
                
                <NGi span="1">
                  <NFormItem path="soDienThoai" label="Số điện thoại">
                    <NInput v-model:value="model.soDienThoai" placeholder="Nhập số điện thoại" class="premium-input" />
                  </NFormItem>
                </NGi>

                <NGi span="1">
                  <NFormItem path="ngaySinh" label="Ngày sinh">
                    <NDatePicker
                      v-model:value="model.ngaySinh"
                      type="date"
                      placeholder="Chọn ngày sinh"
                      clearable
                      class="premium-input"
                      style="width: 100%"
                      :is-date-disabled="disableFutureDate"
                    />
                  </NFormItem>
                </NGi>

                <NGi span="1">
                  <NFormItem path="tinhId" label="Tỉnh / Thành phố">
                    <NSelect 
                      v-model:value="model.tinhId" 
                      :options="tinhThanhPhoOptions" 
                      filterable 
                      placeholder="Chọn tỉnh/thành phố" 
                      clearable 
                      class="premium-input"
                    />
                  </NFormItem>
                </NGi>

                <NGi span="1">
                  <NFormItem path="phuongId" label="Quận / Huyện / Phường / Xã">
                    <NSelect 
                      v-model:value="model.phuongId" 
                      :options="phuongOptions" 
                      filterable 
                      placeholder="Chọn phường/xã" 
                      clearable 
                      :disabled="!model.tinhId" 
                      class="premium-input"
                    />
                  </NFormItem>
                </NGi>

                <NGi span="1 768:2">
                  <NFormItem path="diaChiChiTiet" label="Địa chỉ chi tiết">
                    <NInput 
                      v-model:value="model.diaChiChiTiet" 
                      type="textarea" 
                      :rows="3" 
                      placeholder="Nhập số nhà, tên đường, thôn, xóm..." 
                      class="premium-input" 
                    />
                  </NFormItem>
                </NGi>
              </NGrid>

              <div class="submit-wrapper">
                <NButton
                  type="primary"
                  size="large"
                  class="submit-btn"
                  :loading="isSaving"
                  @click="handleUpdate"
                >
                  LƯU THAY ĐỔI
                </NButton>
              </div>
            </NForm>
          </div>
        </NGi>
      </NGrid>
    </div>
  </div>
</template>

<style scoped>
.profile-container {
  width: 100%;
}

.header-section {
  margin-bottom: 32px;
  border-bottom: 1px solid #f0f0f0;
  padding-bottom: 16px;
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
  margin: 0;
}

.loading-wrapper {
  display: flex;
  justify-content: center;
  padding: 40px 0;
}

.content-wrapper {
  width: 100%;
}

/* Left Column - Avatar Card */
.avatar-card {
  background: white;
  border-radius: 16px;
  padding: 32px 24px;
  display: flex;
  flex-direction: column;
  align-items: center;
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.04);
  border: 1px solid #f5f5f5;
  text-align: center;
}

.avatar-wrapper {
  margin-bottom: 20px;
  padding: 8px;
  border-radius: 50%;
  border: 2px dashed #e8d0a9;
}

.user-avatar {
  border: 4px solid white;
  box-shadow: 0 4px 12px rgba(0,0,0,0.08);
}

.default-avatar {
  background: linear-gradient(135deg, #f5ecd9 0%, #e8d0a9 100%);
  color: #A88148;
  font-size: 48px;
  font-weight: 700;
  border: 4px solid white;
  box-shadow: 0 4px 12px rgba(0,0,0,0.08);
}

.user-name {
  font-size: 20px;
  font-weight: 700;
  color: #333;
  margin: 0 0 4px 0;
}

.user-email {
  font-size: 14px;
  color: #888;
  margin: 0 0 24px 0;
}

.account-status {
  margin-top: 8px;
}

.status-badge {
  display: inline-block;
  padding: 6px 16px;
  background: #eef7f2;
  color: #279f58;
  font-size: 13px;
  font-weight: 600;
  border-radius: 20px;
}

/* Right Column - Form */
.form-card {
  background: white;
  border-radius: 16px;
  padding: 32px;
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.04);
  border: 1px solid #f5f5f5;
}

/* Premium Inputs */
.premium-input {
  border-radius: 8px;
}

:deep(.n-input) {
  border-radius: 8px;
  background-color: #fcfcfc;
}

:deep(.n-input:hover) {
  border-color: #d1b48b;
  background-color: #fff;
}

:deep(.n-input.n-input--focus) {
  border-color: #A88148;
  background-color: #fff;
  box-shadow: 0 0 0 2px rgba(168, 129, 72, 0.1);
}

:deep(.n-base-selection) {
  border-radius: 8px;
  background-color: #fcfcfc;
}

:deep(.n-base-selection:hover) {
  border-color: #d1b48b;
}

:deep(.n-base-selection--active) {
  border-color: #A88148;
  box-shadow: 0 0 0 2px rgba(168, 129, 72, 0.1);
}

/* Form Item Label */
:deep(.n-form-item-label) {
  font-weight: 600;
  color: #444;
  font-size: 14px;
}

.submit-wrapper {
  margin-top: 24px;
  display: flex;
  justify-content: flex-end;
  border-top: 1px solid #f0f0f0;
  padding-top: 24px;
}

.submit-btn {
  background: linear-gradient(135deg, #b0894e 0%, #8e6a34 100%);
  border: none;
  font-weight: 600;
  font-size: 15px;
  letter-spacing: 0.5px;
  border-radius: 8px;
  height: 48px;
  padding: 0 40px;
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
  .avatar-card {
    margin-bottom: 20px;
    padding: 24px;
  }
  
  .form-card {
    padding: 24px;
  }
  
  .submit-wrapper {
    justify-content: stretch;
  }
  
  .submit-btn {
    width: 100%;
  }
}
</style>
