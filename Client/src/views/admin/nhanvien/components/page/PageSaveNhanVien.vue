<script setup lang="ts">
import { computed, nextTick, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import dayjs from 'dayjs'
import { normalize } from '@/utils/addressconvert'
import {
  addNhanVien,
  fetchPhuongXaQuanHuyen,
  fetchSearch,
  fetchTinhThanhPho,
  fetchVaiTro,
  getDetailNhanVien,
  updateNhanVien,
  uploadImage,
} from '@/service/api/admin/nhanvien'
import { Avatar, UserBusiness } from '@icon-park/vue-next'
import { CameraOutline, QrCodeOutline, ArrowBackOutline } from '@vicons/ionicons5'
import type { FormInst } from 'naive-ui'
import { NButton, NIcon, NInput, NRadio, NSelect } from 'naive-ui'
import CccdScanner from '@/components/custom/CccdScanner.vue'

const router = useRouter()
const route = useRoute()
const customerId = computed(() => route.params.id as string | undefined)

const showScanner = ref(false)
const isUploading = ref(false)
const showConfirmModal = ref(false)
const isLoading = ref(false)

const isDetail = computed(() => route.name === 'detailKhachHang')
const isEdit = computed(() => !!customerId.value && !isDetail.value)

interface Customer {
  id: string
  hoVaTen?: string
  soDienThoai?: string
  ngaySinh?: number | null
  gioiTinh?: string | null
  email?: string
  anhNhanVien?: string
  cccd?: string
  diaChi: string
  vaiTroId: string
  removeAvatar?: boolean
  diaChiChiTiet: string
  tinhId?: any
  phuongId?: any
}

const defaultCustomer: Customer = {
  id: '',
  hoVaTen: '',
  soDienThoai: '',
  ngaySinh: null,
  gioiTinh: null,
  email: '',
  anhNhanVien: '',
  cccd: '',
  diaChi: '',
  vaiTroId: '',
  removeAvatar: false,
  diaChiChiTiet: '',
  tinhId: null,
  phuongId: null,
}

const formModel = ref<Customer>({ ...defaultCustomer })
const formRef = ref<FormInst | null>(null)

const tinhThanhPhoOptions = ref<any[]>([])
const phuongOptions = ref<any[]>([])
const removeAvatarFlag = ref(false)
const vaiTroOptions = ref<any[]>([])

const gioiTinhToOptions = [
  { label: 'Nam', value: 'NAM' },
  { label: 'Nữ', value: 'NU' },
]

const ngaySinhError = ref('')

function validateNgaySinhManual(value: number | null | undefined): string {
  if (!value) return 'Vui lòng chọn ngày sinh'
  const now = new Date()
  const today = new Date(now.getFullYear(), now.getMonth(), now.getDate()).getTime()
  const dob = new Date(value)
  const dobDay = new Date(dob.getFullYear(), dob.getMonth(), dob.getDate()).getTime()

  if (dobDay > today) return 'Ngày sinh không được là ngày trong tương lai'
  if (dobDay === today) return 'Ngày sinh không được là ngày hôm nay'

  const age =
    now.getFullYear() -
    dob.getFullYear() -
    (now.getMonth() < dob.getMonth() ||
    (now.getMonth() === dob.getMonth() && now.getDate() < dob.getDate())
      ? 1
      : 0)
  if (age < 18) return 'Nhân viên phải đủ 18 tuổi'
  if (age > 65) return 'Nhân viên không được quá 65 tuổi'
  return ''
}

onMounted(async () => {
  loadTinhThanhPho()
  loadVaiTro()
  if (isEdit.value && customerId.value) await loadDetail(customerId.value)
})

async function loadTinhThanhPho() {
  const res = await fetchTinhThanhPho()
  tinhThanhPhoOptions.value = res.map((p: any) => ({ label: p.name, value: String(p.code) }))
}

async function loadVaiTro() {
  const res = await fetchVaiTro()
  if (res.length > 0) formModel.value.vaiTroId = res[0].value
  vaiTroOptions.value = res
}

let skipTinhWatch = false

async function loadDetail(id: string) {
  try {
    const data = await getDetailNhanVien(id)

    formModel.value.id = data.id ?? ''
    formModel.value.hoVaTen = data.hoVaTen ?? ''
    formModel.value.soDienThoai = data.soDienThoai ?? ''
    formModel.value.email = data.email ?? ''
    formModel.value.cccd = data.cccd ?? ''
    formModel.value.gioiTinh = data.gioiTinh ?? null
    formModel.value.anhNhanVien = data.anhNhanVien ?? ''
    formModel.value.vaiTroId = data.vaiTroId ?? ''
    formModel.value.ngaySinh = data.ngaySinh ? dayjs(data.ngaySinh).valueOf() : null
    ngaySinhError.value = ''

    if (data.diaChi) {
      const parsed = JSON.parse(data.diaChi)
      skipTinhWatch = true
      formModel.value.tinhId = parsed.province?.code
      skipTinhWatch = false

      if (parsed.province?.code) {
        const res = await fetchPhuongXaQuanHuyen(parsed.province.code)
        phuongOptions.value = res.map((p: any) => ({ label: p.name, value: String(p.code) }))
      }
      formModel.value.phuongId = parsed.ward?.code
      formModel.value.diaChiChiTiet = parsed.detail
    }

    await nextTick()
    formRef.value?.restoreValidation()
  } catch (err: any) {
    window.$message.error(err.message)
  }
}

watch(
  () => formModel.value.tinhId,
  async (newTinhId) => {
    if (skipTinhWatch) return
    formModel.value.phuongId = null
    phuongOptions.value = []
    if (!newTinhId) return
    const res = await fetchPhuongXaQuanHuyen(newTinhId)
    phuongOptions.value = res.map((p: any) => ({ label: p.name, value: String(p.code) }))
  },
)

async function handleSubmit() {
  ngaySinhError.value = validateNgaySinhManual(formModel.value.ngaySinh)

  let formValid = true
  try {
    await formRef.value?.validate()
  } catch {
    formValid = false
  }

  if (!ngaySinhError.value && formValid) {
    showConfirmModal.value = true
  }
}

async function submitForm() {
  showConfirmModal.value = false

  try {
    isLoading.value = true
    const payload = {
      hoVaTen: formModel.value.hoVaTen || '',
      cccd: formModel.value.cccd || '',
      gioiTinh: formModel.value.gioiTinh || '',
      ngaySinh: formModel.value.ngaySinh
        ? dayjs(formModel.value.ngaySinh).format('YYYY-MM-DD')
        : null,
      soDienThoai: formModel.value.soDienThoai || '',
      email: formModel.value.email || '',
      anhNhanVien: formModel.value.anhNhanVien || '',
      removeAvatar: removeAvatarFlag.value,
      vaiTroId: formModel.value.vaiTroId || null,
      diaChi: JSON.stringify({
        detail: formModel.value.diaChiChiTiet,
        province: {
          code: formModel.value.tinhId,
          name:
            tinhThanhPhoOptions.value.find((t) => t.value === formModel.value.tinhId)?.label || '',
        },
        ward: {
          code: formModel.value.phuongId,
          name: phuongOptions.value.find((p) => p.value === formModel.value.phuongId)?.label || '',
        },
      }),
    }

    if (isEdit.value && customerId.value) {
      await updateNhanVien(payload, customerId.value)
      window.$message.success('Cập nhật nhân viên thành công')
    } else {
      await addNhanVien(payload)
      window.$message.success('Thêm nhân viên thành công')
    }
    router.back()
  } catch (err: any) {
    window.$message.error(err.message || 'Lỗi xử lý nhân viên')
  } finally {
    isLoading.value = false
  }
}

const fileInputRef = ref<HTMLInputElement | null>(null)

function chooseAvatar() {
  fileInputRef.value?.click()
}

async function handleAvatarChange(e: Event) {
  const file = (e.target as HTMLInputElement).files?.[0]
  if (!file) return
  if (file.size > 5 * 1024 * 1024) {
    window.$message.warning('Ảnh tối đa 5MB')
    return
  }
  isUploading.value = true
  try {
    formModel.value.anhNhanVien = URL.createObjectURL(file)
    const url = await uploadImage(file)
    formModel.value.anhNhanVien = url
    removeAvatarFlag.value = false
  } catch {
    window.$message.error('Upload ảnh thất bại')
  } finally {
    isUploading.value = false
  }
}

function removeAvatar() {
  formModel.value.anhNhanVien = ''
  removeAvatarFlag.value = true
}

function disableFutureDate(ts: number) {
  return ts > Date.now()
}

function handleQuetCCCD() {
  showScanner.value = true
}

async function doiDiaChiCuSangMoi(params: string) {
  const parts = params.split(',').map((p) => p.trim())
  const tinh = parts[parts.length - 1]

  // Thử tìm tỉnh từ phần cuối
  const tinhMatch = tinhThanhPhoOptions.value.find(
    (t) =>
      normalize(t.label).includes(normalize(tinh)) ||
      normalize(tinh).includes(normalize(t.label)),
  )

  if (tinhMatch && parts.length <= 3) {
    // Địa chỉ mới: chỉ có "chi tiết, xã, tỉnh" (3 phần)
    const xaPhuong = parts[parts.length - 2]
    const diaChiChiTiet = parts.slice(0, parts.length - 2).join(', ')

    skipTinhWatch = true
    formModel.value.tinhId = tinhMatch.value
    skipTinhWatch = false
    const res = await fetchPhuongXaQuanHuyen(tinhMatch.value)
    phuongOptions.value = res.map((p: any) => ({ label: p.name, value: String(p.code) }))
    const phuongMatch = res.find(
      (p: any) =>
        normalize(p.name).includes(normalize(xaPhuong)) ||
        normalize(xaPhuong).includes(normalize(p.name)),
    )
    if (phuongMatch) {
      formModel.value.phuongId = String(phuongMatch.code)
      formModel.value.diaChiChiTiet = diaChiChiTiet
    }
  } else {
    // Địa chỉ cũ: 4+ phần, có huyện ở giữa → dùng fetchSearch với tên xã (parts[1])
    const xaSearch = parts.length >= 4 ? parts[1] : parts[parts.length - 2]
    const diaChiChiTiet = parts[0]

    const legacyData = await fetchSearch(xaSearch)
    if (!legacyData.length) return
    const match = legacyData[0]
    skipTinhWatch = true
    formModel.value.tinhId = String(match.ward.province_code)
    skipTinhWatch = false
    const res = await fetchPhuongXaQuanHuyen(match.ward.province_code)
    phuongOptions.value = res.map((p: any) => ({ label: p.name, value: String(p.code) }))
    formModel.value.phuongId = String(match.ward.code)
    formModel.value.diaChiChiTiet = diaChiChiTiet
  }
}

async function onOCRResult(data: any) {
  if (!data || Object.keys(data).length === 0) {
    window.$message.error('Đọc dữ liệu ảnh không thành công')
    return
  }

  if (data.ngaySinh) {
    const clean = data.ngaySinh.replace(/\D/g, '')
    if (clean.length === 8) {
      formModel.value.ngaySinh = dayjs(
        `${clean.slice(4, 8)}-${clean.slice(2, 4)}-${clean.slice(0, 2)}`,
      ).valueOf()
      ngaySinhError.value = validateNgaySinhManual(formModel.value.ngaySinh)
    }
  } else {
    formModel.value.ngaySinh = null
  }

  formModel.value.hoVaTen = data.hoTen || ''
  formModel.value.cccd = data.soGiayTo || ''
  formModel.value.gioiTinh =
    data.gioiTinh === 'Nam' ? 'NAM' : data.gioiTinh === 'Nữ' ? 'NU' : null

  // FIX 3: reset địa chỉ cũ trước khi điền địa chỉ mới từ OCR
  skipTinhWatch = true
  formModel.value.tinhId = null
  formModel.value.phuongId = null
  formModel.value.diaChiChiTiet = ''
  phuongOptions.value = []
  skipTinhWatch = false

  if (data.diaChi) await doiDiaChiCuSangMoi(data.diaChi)

  showOCRModal.value = false
  formRef.value?.restoreValidation()
}

async function onScanResult(data: any) {
  const str = data.ngaySinh
  if (str?.length === 8) {
    formModel.value.ngaySinh = dayjs(
      `${str.slice(4, 8)}-${str.slice(2, 4)}-${str.slice(0, 2)}`,
    ).valueOf()
    ngaySinhError.value = validateNgaySinhManual(formModel.value.ngaySinh)
  }

  formModel.value.hoVaTen = data.hoTen || ''
  formModel.value.cccd = data.soGiayTo || ''
  formModel.value.gioiTinh =
    data.gioiTinh === 'Nam' ? 'NAM' : data.gioiTinh === 'Nữ' ? 'NU' : null

  // FIX 3: reset địa chỉ cũ trước khi điền địa chỉ mới từ scanner
  skipTinhWatch = true
  formModel.value.tinhId = null
  formModel.value.phuongId = null
  formModel.value.diaChiChiTiet = ''
  phuongOptions.value = []
  skipTinhWatch = false

  if (data.diaChi) {
    await doiDiaChiCuSangMoi(data.diaChi)
  }

  showScanner.value = false
  await formRef.value?.validate().catch(() => {})
}

const rules = {
  hoVaTen: [
    { required: true, message: 'Vui lòng nhập họ và tên', trigger: ['blur', 'input'] },
    {
      validator: (_: unknown, v: string) => {
        if (!v) return true
        const t = v.trim()
        if (!t) return new Error('Họ tên không được để trống')
        if (t.length <= 2) return new Error('Họ tên phải có hơn 2 ký tự')
        if (t.length >= 50) return new Error('Họ tên không được đạt 50 ký tự trở lên')
        if (/[^a-zA-ZÀ-ỹ\s]/.test(t)) return new Error('Họ tên không được chứa số hoặc ký tự đặc biệt')
        return true
      },
      trigger: ['blur', 'input'],
    },
  ],
  soDienThoai: [
    { required: true, message: 'Vui lòng nhập số điện thoại', trigger: ['blur', 'input'] },
    {
      validator: (_: unknown, v: string) => {
        if (!v) return true
        const t = v.trim()
        if (/[^0-9]/.test(t)) return new Error('Số điện thoại phải là số')
        if (t.length !== 10) return new Error('Số điện thoại phải đúng 10 chữ số')
        if (!/^(0[35789])\d{8}$/.test(t)) return new Error('Số điện thoại không hợp lệ')
        return true
      },
      trigger: ['blur', 'input'],
    },
  ],
  email: [
    { required: true, message: 'Vui lòng nhập email', trigger: ['blur', 'input'] },
    {
      validator: (_: unknown, v: string) => {
        if (!v) return true
        const t = v.trim()
        if (/\s/.test(t)) return new Error('Email không được chứa khoảng trắng')
        if (t.length > 100) return new Error('Email không được vượt quá 100 ký tự')
        if (!/^[a-zA-Z0-9._%+-]+@gmail\.com$/.test(t))
          return new Error('Email không hợp lệ, phải là địa chỉ @gmail.com')
        return true
      },
      trigger: ['blur', 'input'],
    },
  ],
  ngaySinh: [
    {
      validator: (_: unknown, v: number | null) => {
        if (!v) return true
        const now = new Date()
        const today = new Date(now.getFullYear(), now.getMonth(), now.getDate()).getTime()
        const dob = new Date(v)
        const dobDay = new Date(dob.getFullYear(), dob.getMonth(), dob.getDate()).getTime()
        if (dobDay > today) return new Error('Ngày sinh không được là ngày trong tương lai')
        if (dobDay === today) return new Error('Ngày sinh không được là ngày hôm nay')
        const age =
          now.getFullYear() -
          dob.getFullYear() -
          (now.getMonth() < dob.getMonth() ||
          (now.getMonth() === dob.getMonth() && now.getDate() < dob.getDate())
            ? 1
            : 0)
        if (age < 18) return new Error('Nhân viên phải đủ 18 tuổi')
        if (age > 65) return new Error('Nhân viên không được quá 65 tuổi')
        return true
      },
      trigger: ['blur', 'change'],
    },
  ],
  gioiTinh: { required: true, message: 'Vui lòng chọn giới tính', trigger: 'change' },
  vaiTroId: { required: true, message: 'Vui lòng chọn vai trò', trigger: 'change' },
  tinhId: { required: true, message: 'Vui lòng chọn tỉnh/thành phố', trigger: 'change' },
  phuongId: { required: true, message: 'Vui lòng chọn phường/xã', trigger: 'change' },
  diaChiChiTiet: [
    { required: true, message: 'Vui lòng nhập địa chỉ chi tiết', trigger: ['blur', 'input'] },
    {
      validator: (_: unknown, v: string) => {
        if (!v) return true
        const t = v.trim()
        if (t.length <= 2) return new Error('Địa chỉ phải có hơn 2 ký tự')
        if (t.length >= 70) return new Error('Địa chỉ không được vượt quá 70 ký tự')
        if (/[#@!$%^&*(){}\[\]<>?|\\=+"'`~;]/.test(t))
          return new Error('Địa chỉ không được chứa ký tự đặc biệt')
        return true
      },
      trigger: ['blur', 'input'],
    },
  ],
}
</script>

<template>
  <div>
    <n-modal
      v-model:show="showConfirmModal"
      preset="dialog"
      :title="isEdit ? 'Xác nhận cập nhật' : 'Xác nhận thêm mới'"
    >
      <template #default>
        Bạn có chắc muốn <b>{{ isEdit ? 'cập nhật' : 'thêm mới' }}</b> nhân viên này không?
      </template>
      <template #action>
        <NButton
          style="border:1.5px solid #A98248; color:#A98248; background:#fff;"
          @click="showConfirmModal = false"
        >
          Hủy
        </NButton>
        <NButton
          style="background-color:#A98248; color:#fff; border:none;"
          :loading="isLoading"
          @click="submitForm"
        >
          Đồng ý
        </NButton>
      </template>
    </n-modal>

    <CccdScanner v-model="showScanner" @scan-result="onScanResult" />

    <div class="page-wrapper">
      <div class="page-header flex items-center gap-3">
        <div
          class="w-8 h-8 rounded-full bg-gray-200 flex items-center justify-center text-gray-700 cursor-pointer hover:bg-gray-300 transition-colors"
          @click="router.back()"
        >
          <n-icon size="18">
            <ArrowBackOutline />
          </n-icon>
        </div>
        <span class="title m-0">{{ isEdit ? 'Cập nhật nhân viên' : 'Thêm nhân viên' }}</span>
      </div>

      <n-card title="Thông tin chung" class="card">
        <n-form ref="formRef" :model="formModel" :rules="rules" label-placement="top">
          <n-grid :cols="24" :x-gap="24" :y-gap="12">
            <n-gi :span="6" class="avatar-box">
              <div class="avatar-wrapper">
                <div class="avatar-image-wrapper">
                  <div class="avatar-circle">
                    <n-spin :show="isUploading">
                      <img v-if="formModel.anhNhanVien" :src="formModel.anhNhanVien" class="avatar-img" />
                      <span v-else><NIcon size="30"><Avatar theme="multi-color" /></NIcon></span>
                    </n-spin>
                  </div>
                  <div v-if="formModel.anhNhanVien && !isDetail" class="avatar-remove" @click="removeAvatar">✕</div>
                </div>
                <NButton
                  v-if="!isDetail"
                  size="small"
                  :disabled="isUploading"
                  style="margin-top:12px; background-color:#A98248; color:#fff; border:none;"
                  @click="chooseAvatar"
                >
                  Chọn ảnh
                </NButton>
                <input ref="fileInputRef" type="file" accept="image/*" hidden @change="handleAvatarChange" />
                <div class="hint">Max 5MB</div>
              </div>
            </n-gi>

            <n-gi :span="18">
              <n-grid :cols="24" :x-gap="16" :y-gap="12">
                <NInput v-model:value="formModel.cccd" type="hidden" />

                <n-gi :span="12">
                  <n-form-item label="Họ và tên" path="hoVaTen">
                    <div style="display:flex;gap:8px;width:100%">
                      <NInput v-model:value="formModel.hoVaTen" placeholder="Nhập họ tên đầy đủ" style="flex:1" />
                      <NButton style="background-color:#A98248; color:#fff; border:none;" @click="handleQuetCCCD">
                        <template #icon><NIcon><QrCodeOutline /></NIcon></template>
                      </NButton>
                    </div>
                  </n-form-item>
                </n-gi>

                <n-gi :span="12">
                  <n-form-item
                    label="Ngày sinh"
                    path="ngaySinh"
                    :validation-status="ngaySinhError ? 'error' : undefined"
                    :feedback="ngaySinhError"
                  >
                    <n-date-picker
                      v-model:value="formModel.ngaySinh"
                      style="width:100%"
                      type="date"
                      format="dd-MM-yyyy"
                      placeholder="dd-MM-yyyy"
                      :default-calendar-start-time="new Date(2000, 0, 1).getTime()"
                      :is-date-disabled="disableFutureDate"
                      @update:value="val => {
                        formModel.ngaySinh = val
                        ngaySinhError = validateNgaySinhManual(val)
                      }"
                    />
                  </n-form-item>
                </n-gi>

                <n-gi :span="12">
                  <n-form-item label="Số điện thoại" path="soDienThoai">
                    <NInput v-model:value="formModel.soDienThoai" placeholder="Nhập số điện thoại" />
                  </n-form-item>
                </n-gi>

                <n-gi :span="12">
                  <n-form-item label="Giới tính" path="gioiTinh">
                    <n-radio-group v-model:value="formModel.gioiTinh">
                      <NRadio v-for="item in gioiTinhToOptions" :key="item.value" :value="item.value" :theme-overrides="{ radioColorActive: '#A88148', dotColorActive: '#A88148' }">
                        {{ item.label }}
                      </NRadio>
                    </n-radio-group>
                  </n-form-item>
                </n-gi>

                <n-gi :span="12">
                  <n-form-item label="Email" path="email">
                    <NInput v-model:value="formModel.email" placeholder="Nhập địa chỉ email" />
                  </n-form-item>
                </n-gi>

                <n-gi :span="12">
                  <n-form-item label="Vai trò" path="vaiTroId">
                    <NSelect v-model:value="formModel.vaiTroId" :options="vaiTroOptions" placeholder="Chọn vai trò" clearable />
                  </n-form-item>
                </n-gi>

                <n-gi :span="24">
                  <n-grid :cols="24" :x-gap="12">
                    <n-gi :span="8">
                      <n-form-item label="Tỉnh/Thành phố" path="tinhId">
                        <NSelect v-model:value="formModel.tinhId" :options="tinhThanhPhoOptions" filterable placeholder="Chọn tỉnh/thành phố" clearable />
                      </n-form-item>
                    </n-gi>
                    <n-gi :span="8">
                      <n-form-item label="Phường/Xã" path="phuongId">
                        <NSelect v-model:value="formModel.phuongId" :options="phuongOptions" filterable placeholder="Chọn phường/xã" clearable :disabled="!formModel.tinhId" />
                      </n-form-item>
                    </n-gi>
                    <n-gi :span="8">
                      <n-form-item label="Địa chỉ chi tiết" path="diaChiChiTiet">
                        <NInput v-model:value="formModel.diaChiChiTiet" placeholder="Nhập số nhà, tên đường..." />
                      </n-form-item>
                    </n-gi>
                  </n-grid>
                </n-gi>
              </n-grid>
            </n-gi>
          </n-grid>
        </n-form>
      </n-card>

      <div class="page-footer">
        <NButton
          style="border:1px solid #A98248; color:#A98248; background:#fff;"
          @click="$router.back()"
        >
          Quay lại
        </NButton>
        <NButton
          v-if="!isDetail"
          class="shift-guard-mutate"
          :loading="isLoading"
          :disabled="isUploading"
          style="background-color:#A98248; color:#fff; border:none; font-weight:600;"
          @click="handleSubmit"
        >
          {{ isEdit ? 'Cập nhật' : 'Thêm mới' }}
        </NButton>
      </div>
    </div>
  </div>
</template>

<style scoped>
.avatar-wrapper { position:relative; height:100%; display:flex; flex-direction:column; align-items:center; justify-content:center; gap:12px; }
.avatar-circle { width:120px; height:120px; border-radius:50%; overflow:hidden; background:#f5f5f5; display:flex; align-items:center; justify-content:center; font-size:40px; }
.avatar-image-wrapper { position:relative; }
.avatar-remove { position:absolute; top:0; right:0; width:24px; height:24px; border-radius:50%; background:#ff4d4f; font-size:13px; display:flex; align-items:center; justify-content:center; cursor:pointer; z-index:10; box-shadow:0 2px 6px rgba(0,0,0,.2); }
.page-wrapper { padding:24px; background:#f6f7f9; min-height:100vh; }
.page-header { display:flex; align-items:center; gap:12px; font-size:18px; font-weight:600; margin-bottom:16px; }
.card { margin-bottom:16px; }
.avatar-box { text-align:center; display:flex; flex-direction:column; align-items:center; gap:12px; }
.hint { font-size:12px; color:#888; }
.page-footer { position:sticky; bottom:0; background:white; padding:16px; display:flex; justify-content:flex-end; gap:12px; border-top:1px solid #eee; }
</style>