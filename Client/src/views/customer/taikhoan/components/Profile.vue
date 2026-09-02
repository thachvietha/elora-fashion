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
import type { CustomerAddressProfileResponse } from '@/api/customerAuth.api'
import {
  createCustomerAddress,
  deleteCustomerAddress,
  setCustomerDefaultAddress,
  updateCustomerAddress,
} from '@/service/api/customer/diachi'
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
const editingAddressId = ref<string | null>(null)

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

      const defaultAddress = userInfo.diaChiList?.find(address => address.diaChiMacDinh)
      if (defaultAddress) {
        editingAddressId.value = defaultAddress.id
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
          await saveAddress()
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

async function saveAddress() {
  const addressData = {
    maTinhThanh: model.tinhId || '',
    tinhThanh: tinhThanhPhoOptions.value.find(t => t.value === model.tinhId)?.label || '',
    maPhuongXa: model.phuongId || '',
    phuongXa: phuongOptions.value.find(p => p.value === model.phuongId)?.label || '',
    diaChiChiTiet: model.diaChiChiTiet,
  }

  if (editingAddressId.value) {
    await updateCustomerAddress(editingAddressId.value, addressData)
  } else {
    const savedAddress = await createCustomerAddress(addressData)
    editingAddressId.value = savedAddress.id
  }
}

async function selectAddress(address: CustomerAddressProfileResponse) {
  editingAddressId.value = address.id
  skipTinhWatch = true
  model.tinhId = String(address.maTinhThanh)
  skipTinhWatch = false
  model.diaChiChiTiet = address.diaChiChiTiet

  const wards = await fetchPhuongXaQuanHuyen(address.maTinhThanh)
  phuongOptions.value = wards.map((ward: any) => ({ label: ward.name, value: String(ward.code) }))
  model.phuongId = String(address.maPhuongXa)
}

function addAddress() {
  editingAddressId.value = null
  model.tinhId = null
  model.phuongId = null
  model.diaChiChiTiet = ''
  phuongOptions.value = []
}

async function setDefaultAddress(address: CustomerAddressProfileResponse) {
  try {
    await setCustomerDefaultAddress(address.id)
    await authStore.getCustomerInfo()
    await selectAddress(address)
    message.success('Đã đặt địa chỉ mặc định')
  } catch (error: any) {
    message.error(error.message || 'Không thể đặt địa chỉ mặc định')
  }
}

async function removeAddress(address: CustomerAddressProfileResponse) {
  if (!window.confirm(`Xóa địa chỉ “${formatAddress(address)}”?`)) return

  try {
    await deleteCustomerAddress(address.id)
    await authStore.getCustomerInfo()
    const firstAddress = customerAddresses.value[0]
    if (firstAddress) {
      await selectAddress(firstAddress)
    } else {
      addAddress()
    }
    message.success('Đã xóa địa chỉ')
  } catch (error: any) {
    message.error(error.message || 'Không thể xóa địa chỉ')
  }
}

const disableFutureDate = (ts: number) => {
  return ts > Date.now()
}

// Compute avatar initial
const avatarInitial = computed(() => {
  return model.hoVaTen ? model.hoVaTen.charAt(0).toUpperCase() : 'K'
})
const hasAvatar = computed(() => !!authStore.userInfo?.anhKhachHang)

const customerAddresses = computed(() => authStore.userInfo?.diaChiList || [])

const formatAddress = (address: CustomerAddressProfileResponse) =>
  [address.diaChiChiTiet, address.phuongXa, address.tinhThanh].filter(Boolean).join(', ')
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

                <NGi span="1 768:2">
                  <div class="address-manager">
                    <div class="address-manager-header">
                      <span>Địa chỉ giao hàng</span>
                      <NButton size="small" type="primary" secondary @click="addAddress">
                        Thêm địa chỉ
                      </NButton>
                    </div>
                    <div v-if="customerAddresses.length" class="address-list">
                      <div
                        v-for="(address, index) in customerAddresses"
                        :key="address.id"
                        class="address-item"
                        :class="{ selected: editingAddressId === address.id }"
                      >
                        <button type="button" class="address-content" @click="selectAddress(address)">
                          <span class="address-title">Địa chỉ {{ index + 1 }}</span>
                          <span>{{ formatAddress(address) }}</span>
                        </button>
                        <div class="address-actions">
                          <span v-if="address.diaChiMacDinh" class="default-address">Mặc định</span>
                          <NButton
                            v-else
                            size="tiny"
                            tertiary
                            type="warning"
                            @click="setDefaultAddress(address)"
                          >
                            Đặt mặc định
                          </NButton>
                          <NButton size="tiny" tertiary type="error" @click="removeAddress(address)">
                            Xóa
                          </NButton>
                        </div>
                      </div>
                    </div>
                    <p v-else class="no-addresses">Chưa có địa chỉ. Hãy thêm địa chỉ giao hàng đầu tiên.</p>
                  </div>
                </NGi>

                <NGi span="1">
                  <NFormItem path="tinhId" :label="editingAddressId ? 'Tỉnh / Thành phố' : 'Tỉnh / Thành phố (địa chỉ mới)'">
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

.address-manager {
  margin: 4px 0 18px;
  padding: 16px;
  border: 1px solid #eee;
  border-radius: 10px;
  background: #fcfcfc;
}

.address-manager-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: #444;
  font-size: 15px;
  font-weight: 600;
}

.address-list {
  display: grid;
  gap: 10px;
  margin-top: 12px;
}

.address-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 12px;
  border: 1px solid #e8e8e8;
  border-radius: 8px;
  background: #fff;
}

.address-item.selected {
  border-color: #a88148;
  box-shadow: 0 0 0 2px rgba(168, 129, 72, 0.1);
}

.address-content {
  display: flex;
  flex: 1;
  flex-direction: column;
  gap: 3px;
  padding: 0;
  border: 0;
  background: transparent;
  color: #666;
  font: inherit;
  text-align: left;
  cursor: pointer;
}

.address-title {
  color: #444;
  font-size: 13px;
  font-weight: 700;
}

.address-actions {
  display: flex;
  flex: 0 0 auto;
  align-items: center;
  gap: 6px;
}

.default-address {
  padding: 2px 7px;
  border-radius: 10px;
  background: #fff5df;
  color: #a88148;
  font-size: 11px;
  font-weight: 600;
}

.no-addresses {
  margin: 12px 0 0;
  color: #777;
  font-size: 13px;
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
