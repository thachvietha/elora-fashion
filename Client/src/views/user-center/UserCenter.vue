<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { fetchUserProfile, fetchUpdateProfile } from '@/service/api/login'
import { uploadImage, fetchTinhThanhPho, fetchPhuongXaQuanHuyen } from '@/service/api/admin/nhanvien'
import { Avatar } from '@icon-park/vue-next'
import { useAuthStore } from '@/store'
import type { FormInst, FormRules } from 'naive-ui'
import dayjs from 'dayjs'

const formRef = ref<FormInst | null>(null)
const isLoading = ref(false)
const isUploading = ref(false)
const authStore = useAuthStore()

const formData = ref({
  maNhanVien: '',
  hoVaTen: '',
  email: '',
  soDienThoai: '',
  anhNhanVien: '',
  gioiTinh: 'NAM',
  ngaySinh: null as number | null,
  vaiTro: '',
})

// Address fields
const tinhId = ref('')
const phuongId = ref('')
const diaChiChiTiet = ref('')

const tinhThanhPhoOptions = ref<any[]>([])
const phuongOptions = ref<any[]>([])

const rules: FormRules = {
  hoVaTen: [{ required: true, message: 'Vui lòng nhập họ và tên', trigger: 'blur' }],
  soDienThoai: [
    { required: true, message: 'Vui lòng nhập số điện thoại', trigger: ['input', 'blur'] },
    {
      pattern: /^0[35789]\d{8}$/,
      message: 'Số điện thoại không hợp lệ',
      trigger: ['input', 'blur'],
    },
  ],
}

const genderOptions = [
  { label: 'Nam', value: 'NAM' },
  { label: 'Nữ', value: 'NU' },
  { label: 'Khác', value: 'KHAC' },
]

async function loadTinhThanhPho() {
  const res = await fetchTinhThanhPho()
  tinhThanhPhoOptions.value = res.map((p: any) => ({ label: p.name, value: String(p.code), original: p }))
}

async function handleTinhChange(val: string) {
  phuongId.value = ''
  phuongOptions.value = []
  if (!val) return
  const res = await fetchPhuongXaQuanHuyen(val)
  phuongOptions.value = res.map((p: any) => ({ label: p.name, value: String(p.code), original: p }))
}

async function loadProfile() {
  try {
    const res = await fetchUserProfile()
    const data = res.data || res
    formData.value.maNhanVien = data.maNhanVien || ''
    formData.value.hoVaTen = data.hoVaTen || ''
    formData.value.email = data.email || ''
    formData.value.soDienThoai = data.soDienThoai || ''
    formData.value.anhNhanVien = data.anhNhanVien || ''
    formData.value.gioiTinh = data.gioiTinh || 'NAM'
    formData.value.vaiTro = data.vaiTro || ''
    
    if (data.ngaySinh) {
      formData.value.ngaySinh = dayjs(data.ngaySinh).valueOf()
    }

    if (data.diaChi) {
      try {
        const parsed = JSON.parse(data.diaChi)
        diaChiChiTiet.value = parsed.detail || ''
        if (parsed.province?.code) {
          tinhId.value = String(parsed.province.code)
          const pRes = await fetchPhuongXaQuanHuyen(parsed.province.code)
          phuongOptions.value = pRes.map((p: any) => ({ label: p.name, value: String(p.code), original: p }))
        }
        if (parsed.ward?.code) {
          phuongId.value = String(parsed.ward.code)
        }
      } catch (e) {
        diaChiChiTiet.value = data.diaChi
      }
    }
    
    // Đồng bộ ảnh đại diện vào store để Header cập nhật
    const authStore = useAuthStore()
    if (authStore.userInfo) {
      authStore.userInfo.anhNhanVien = data.anhNhanVien || ''
      authStore.userInfo.picture = data.anhNhanVien || ''
      authStore.userInfo.name = data.hoVaTen || authStore.userInfo.name
      localStorage.setItem('userInfo', JSON.stringify(authStore.userInfo))
    }
    
  } catch (error) {
    console.error('Error loading profile:', error)
  }
}

onMounted(() => {
  loadTinhThanhPho()
  loadProfile()
})

async function handleUpdate() {
  try {
    await formRef.value?.validate()
    isLoading.value = true

    const provinceOpt = tinhThanhPhoOptions.value.find(o => o.value === tinhId.value)
    const wardOpt = phuongOptions.value.find(o => o.value === phuongId.value)
    
    let diaChiJsonStr = diaChiChiTiet.value
    if (provinceOpt && wardOpt) {
      diaChiJsonStr = JSON.stringify({
        detail: diaChiChiTiet.value,
        province: { code: provinceOpt.original.code, name: provinceOpt.original.name },
        ward: { code: wardOpt.original.code, name: wardOpt.original.name }
      })
    }

    const payload = {
      ...formData.value,
      diaChi: diaChiJsonStr,
      ngaySinh: formData.value.ngaySinh ? dayjs(formData.value.ngaySinh).format('YYYY-MM-DD') : null,
    }
    await fetchUpdateProfile(payload)
    window.$message?.success('Cập nhật hồ sơ thành công')
    
    if (authStore.userInfo) {
      authStore.userInfo.name = formData.value.hoVaTen
      authStore.userInfo.hoVaTen = formData.value.hoVaTen
      authStore.userInfo.picture = formData.value.anhNhanVien
      authStore.userInfo.avatar = formData.value.anhNhanVien
      authStore.userInfo.anhNhanVien = formData.value.anhNhanVien
    }
    
  } catch (error) {
    console.error(error)
  } finally {
    isLoading.value = false
  }
}

const fileInput = ref<HTMLInputElement | null>(null)
function chooseAvatar() {
  fileInput.value?.click()
}
async function handleFileChange(e: Event) {
  const target = e.target as HTMLInputElement
  const file = target.files?.[0]
  if (!file) return
  if (file.size > 5 * 1024 * 1024) {
    window.$message?.warning('Ảnh tối đa 5MB')
    return
  }
  isUploading.value = true
  try {
    formData.value.anhNhanVien = URL.createObjectURL(file)
    const url = await uploadImage(file)
    formData.value.anhNhanVien = url
  } catch {
    window.$message?.error('Upload ảnh thất bại')
  } finally {
    isUploading.value = false
    if (fileInput.value) fileInput.value.value = ''
  }
}
function removeAvatar() {
  formData.value.anhNhanVien = ''
}
</script>

<template>
  <div class="p-6 h-full">
    <div class="w-full h-full bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
      <!-- Cover & Header -->
      <div class="h-40 bg-[#A98248]/10 relative"></div>
      
      <div class="px-8 pb-8">
        <div class="flex flex-col md:flex-row gap-12 items-start relative -top-16">
          
          <!-- Avatar Section -->
          <div class="flex flex-col items-center gap-6 md:w-1/3">
            <div class="relative w-40 h-40 rounded-full border-4 border-white shadow-md bg-white flex items-center justify-center overflow-hidden">
              <n-spin :show="isUploading">
                <img v-if="formData.anhNhanVien" :src="formData.anhNhanVien" class="w-full h-full object-cover" />
                <n-icon v-else size="60" class="text-gray-300"><Avatar theme="multi-color" /></n-icon>
              </n-spin>
              
              <div v-if="formData.anhNhanVien" class="absolute top-2 right-2 cursor-pointer bg-red-500 text-white rounded-full w-6 h-6 flex items-center justify-center opacity-80 hover:opacity-100" @click="removeAvatar">✕</div>
            </div>
            
            <n-button
              size="large"
              :disabled="isUploading"
              style="background-color:#A98248; color:#fff; border:none; padding: 0 32px; border-radius: 24px; font-weight: 500;"
              @click="chooseAvatar"
            >
              Đổi ảnh đại diện
            </n-button>
            <input type="file" ref="fileInput" class="hidden" accept="image/*" @change="handleFileChange" />
          </div>

          <!-- Form Section -->
          <div class="flex-1 w-full pt-16 md:pt-4 md:border-l border-gray-100 md:pl-12">
            <h2 class="text-2xl font-bold text-gray-800 mb-8 border-b pb-4">Thông tin cá nhân</h2>
            
            <n-form ref="formRef" :model="formData" :rules="rules" label-placement="top" require-mark-placement="right-hanging">
              <n-grid :cols="2" :x-gap="32" :y-gap="4">
                <n-form-item-gi label="Mã nhân viên" path="maNhanVien">
                  <n-input v-model:value="formData.maNhanVien" disabled placeholder="Trống" />
                </n-form-item-gi>
                
                <n-form-item-gi label="Chức vụ" path="vaiTro">
                  <n-input v-model:value="formData.vaiTro" disabled placeholder="Trống" />
                </n-form-item-gi>
                
                <n-form-item-gi label="Họ và Tên" path="hoVaTen">
                  <n-input v-model:value="formData.hoVaTen" placeholder="Nhập họ và tên" />
                </n-form-item-gi>
                
                <n-form-item-gi label="Email" path="email">
                  <n-input v-model:value="formData.email" disabled placeholder="Nhập email" />
                </n-form-item-gi>

                <n-form-item-gi label="Số điện thoại" path="soDienThoai">
                  <n-input v-model:value="formData.soDienThoai" placeholder="Nhập số điện thoại" />
                </n-form-item-gi>
                
                <n-form-item-gi label="Ngày sinh" path="ngaySinh">
                  <n-date-picker v-model:value="formData.ngaySinh" type="date" clearable placeholder="Chọn ngày sinh" class="w-full" />
                </n-form-item-gi>

                <n-form-item-gi :span="2" label="Giới tính" path="gioiTinh">
                  <n-radio-group v-model:value="formData.gioiTinh" name="radiogroup">
                    <n-space>
                      <n-radio v-for="gender in genderOptions" :key="gender.value" :value="gender.value">
                        {{ gender.label }}
                      </n-radio>
                    </n-space>
                  </n-radio-group>
                </n-form-item-gi>
                
                <n-form-item-gi label="Tỉnh/Thành phố">
                  <n-select v-model:value="tinhId" :options="tinhThanhPhoOptions" filterable placeholder="Chọn Tỉnh/Thành phố" @update:value="handleTinhChange" />
                </n-form-item-gi>
                
                <n-form-item-gi label="Quận/Huyện/Xã">
                  <n-select v-model:value="phuongId" :options="phuongOptions" filterable placeholder="Chọn Quận/Huyện/Xã" :disabled="!tinhId" />
                </n-form-item-gi>

                <n-form-item-gi :span="2" label="Địa chỉ chi tiết">
                  <n-input v-model:value="diaChiChiTiet" type="textarea" :rows="2" placeholder="Số nhà, ngõ, đường..." />
                </n-form-item-gi>
              </n-grid>

            <div class="flex justify-center mt-8 pt-6 border-t border-gray-100">
              <n-button 
                type="primary" 
                size="large" 
                :loading="isLoading" 
                style="background-color:#A98248; border-color:#A98248; padding: 0 48px; border-radius: 24px; font-weight: 600;" 
                @click="handleUpdate"
              >
                Lưu thay đổi
              </n-button>
            </div>
          </n-form>
        </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
</style>
