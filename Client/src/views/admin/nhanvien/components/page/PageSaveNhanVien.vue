<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useBoolean } from '@/hooks'
import dayjs from 'dayjs'
import { normalize, normalizeTinh } from '@/utils/addressconvert'
import {
  addNhanVien,
  changeStatusNhanVien,
  fetchPhuongXaQuanHuyen,
  fetchSearch,
  fetchTinhThanhPho,
  fetchVaiTro,
  getDetailNhanVien,
  fetchSearchTinh,
  fetchSearchDiaChiCu,
  fetchSearchPhuongXa,
  updateNhanVien,
  uploadImage,
} from '@/service/api/admin/nhanvien'
import type { SearchDiaChiCuReponse } from '@/service/api/admin/nhanvien'
import {
  AddThree,
  Avatar,
  CheckOne,
  CloseOne,
  EditTwo,
  History,
  HistoryQuery,
  Local,
  LocalPin,
  LocalTwo,
  User,
  UserBusiness,
} from '@icon-park/vue-next'
import {
  Add,
  CameraOutline,
  LocateOutline,
  QrCodeOutline,
  Star,
  StarOutline,
} from '@vicons/ionicons5'
import type { DataTableColumns, FormInst } from 'naive-ui'
import {
  NButton,
  NIcon,
  NInput,
  NInputNumber,
  NPopconfirm,
  NRadio,
  NSelect,
  NSpace,
  NSwitch,
  NTag,
  NTooltip,
} from 'naive-ui'
import { Table } from '@vicons/carbon'
import CccdScanner from '@/components/custom/CccdScanner.vue'
import CccdOCR from '@/components/custom/CccdOCR.vue'

const router = useRouter()
const route = useRoute()
const customerId = computed(() => route.params.id as string | undefined)
const showScanner = ref(false)
const showOCRModal = ref(false)
const isDetail = computed(() => route.name === 'detailKhachHang')
const isEdit = computed(() => !!customerId.value && !isDetail.value)
const isAdd = computed(() => !customerId.value)
const activeTab = ref('address')
const isUploading = ref(false)
const showModal = ref(false)
const pendingOpen = ref(false)
const showConfirmModal = ref(false)

const day = ref<number | null>(null)
const month = ref<number | null>(null)
const year = ref<number | null>(null)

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
  tinhId?: null
  phuongId?: null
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

const initialModel = {
  keyWord: '',
  trangThai: null,
}

const model = reactive({ ...initialModel })
const formModel = ref<Customer>({ ...defaultCustomer })
const formRef = ref<FormInst | null>(null)

const selectedFile = ref<File | null>(null)
const isLoading = ref(false)
const { bool: loading, setTrue: startLoading, setFalse: endLoading } = useBoolean(false)
const tinhThanhPhoOptions = ref<any[]>([])
const phuongOptions = ref<any[]>([])
const totalItems = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const gioiTinhToOptions = [
  { label: 'Nam', value: 'NAM' },
  { label: 'Nữ', value: 'NU' },
]

const isEditAddress = ref(false)

const regexPhone = /^(0[3|5789])\d{8}$/
const regexEmail = /^[^\s@]+@[^\s@][^\s.@]*\.[^\s@]+$/
const removeAvatarFlag = ref(false)
const vaiTroOptions = ref<DataCombobox[]>([])

onMounted(async () => {
  loadTinhThanhPho()
  loadVaiTro()
  if (isEdit.value && customerId.value) {
    await loadDetail(customerId.value)
  }
  console.log('Customer ID from route:', customerId.value)
})

async function loadTinhThanhPho() {
  const res = await fetchTinhThanhPho()

  tinhThanhPhoOptions.value = res.map((p: any) => ({
    label: p.name, // API v2 trả về đầy đủ rồi
    value: String(p.code), // ✅
  }))
}
async function loadVaiTro() {
  const res = await fetchVaiTro()
  console.log(res)
  formModel.value.vaiTroId = res[0].value
  vaiTroOptions.value = res
}
async function loadDetail(id: string) {
  try {
    const data = await getDetailNhanVien(id)
    console.log('dattaaa', data)
    formModel.value = {
      ...defaultCustomer,
      ...data,
    }

    // 🔥 Parse ngày sinh ra select
    if (data.ngaySinh) {
      const d = dayjs(data.ngaySinh)
    }

    // 🔥 Nếu backend trả về diaChi dạng JSON string
    if (data.diaChi) {
      const parsed = JSON.parse(data.diaChi)

      // 1️⃣ Set tỉnh
      formModel.value.tinhId = parsed.province?.code

      // 2️⃣ Load phường theo tỉnh
      if (parsed.province?.code) {
        const res = await fetchPhuongXaQuanHuyen(parsed.province.code)

        phuongOptions.value = res.map((p) => ({
          label: p.name,
          value: String(p.code),
        }))
      }

      // 3️⃣ Sau khi có options → set phường
      formModel.value.phuongId = parsed.ward?.code

      formModel.value.diaChiChiTiet = parsed.detail
    }
  } catch (err: any) {
    window.$message.error(err.message)
  }
}

watch(
  () => formModel.value.tinhId,
  async (newTinhId) => {
    formModel.value.phuongId = null
    phuongOptions.value = []
    if (!newTinhId) return

    const res = await fetchPhuongXaQuanHuyen(newTinhId)
    phuongOptions.value = res.map((p: any) => ({
      label: p.name, // ✅
      value: String(p.code), // ✅
    }))
  }
)
// async function handleSubmit() {
//   try {
//     await formRef.value?.validate()
//   } catch (err) {
//     return // 🔥 nếu validate fail thì dừng
//   }

//   try {
//     isLoading.value = true
//     const formData = new FormData()

//     formData.append("hoVaTen", formModel.value.hoVaTen || "")
//      formData.append("cccd", formModel.value.cccd || "")
//     formData.append("gioiTinh", formModel.value.gioiTinh || "")
//     formData.append(
//       "ngaySinh",
//       dayjs(formModel.value.ngaySinh).format("YYYY-MM-DD")
//     )
//     formData.append("soDienThoai", formModel.value.soDienThoai || "")
//     formData.append("email", formModel.value.email || "")
//     formData.append("removeAvatar", String(removeAvatarFlag.value))
//     formData.append("vaiTroId", formModel.value.vaiTroId || "")
//     if (selectedFile.value) {
//       formData.append("anhNhanVien", selectedFile.value)
//     }
//     formData.append(
//       "diaChi",
//       JSON.stringify({
//         detail: formModel.value.diaChiChiTiet,
//         province: {
//           code: formModel.value.tinhId,
//           name: tinhThanhPhoOptions.value
//             .find(t => t.value === formModel.value.tinhId)?.label || ''
//         },
//         ward: {
//           code: formModel.value.phuongId,
//           name: phuongOptions.value
//             .find(p => p.value === formModel.value.phuongId)?.label || ''
//         }
//       })
//     )

// formData.forEach((value, key) => {
//   console.log(key, value);
// });
//     if (isEdit.value && customerId.value) {
//       await updateNhanVien(formData, customerId.value)
//       window.$message.success('Cập nhật nhân viên thành công')
//     } else {
//       await addNhanVien(formData)
//       window.$message.success('Thêm nhân viên thành công')
//     }

//     router.back()

//   } catch (err: any) {
//     window.$message.error(err.message || 'Lỗi xử lý nhân viên')
//   } finally {
//     isLoading.value = false
//   }
// }
function handleSubmit() {
  showConfirmModal.value = true
}
async function submitForm() {
  try {
    await formRef.value?.validate()
  } catch {
    return
  }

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
      anhNhanVien: formModel.value.anhNhanVien || '', // 🔥 chỉ gửi URL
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
    console.log('opayyyy', payload)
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
  selectedFile.value = file
  removeAvatarFlag.value = false // 🔥 reset
  try {
    // Preview trước
    formModel.value.anhNhanVien = URL.createObjectURL(file)

    // Upload thật lên Cloudinary
    const url = await uploadImage(file)
    console.log('url', url)
    // Gán URL thật
    formModel.value.anhNhanVien = url

    selectedFile.value = null // 🔥 không cần gửi file nữa
    removeAvatarFlag.value = false
  } catch (error) {
    window.$message.error('Upload ảnh thất bại')
  } finally {
    isUploading.value = false
  }
}

function removeAvatar() {
  formModel.value.anhNhanVien = ''
  selectedFile.value = null
  removeAvatarFlag.value = true
}

function removeVietnamese(str: string) {
  return str
    .normalize('NFD')
    .replace(/[\u0300-\u036F]/g, '')
    .toLowerCase()
}

function filterVN(pattern: string, option: any) {
  return removeVietnamese(option.label).includes(removeVietnamese(pattern))
}

function formatVND(value: number) {
  return new Intl.NumberFormat('vi-VN', {
    style: 'currency',
    currency: 'VND',
  }).format(value || 0)
}
function formatDateTime(dateStr: string) {
  if (!dateStr) return '-'

  const date = new Date(dateStr)

  const day = String(date.getDate()).padStart(2, '0')
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const year = date.getFullYear()

  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')

  return `${day}/${month}/${year} ${hours}:${minutes}:${seconds}`
}

async function doiDiaChiCuSangMoi(params: string) {
  const parts = params.split(',').map((p) => p.trim())
  const diaChiChiTiet = parts[0]
  const tinh = parts[parts.length - 1]

  console.log('📍 Địa chỉ gốc:', params)
  console.log('Số phần:', parts.length)

  const isDiaChiCu = parts.length >= 4

  if (isDiaChiCu) {
    // ====== ĐỊA CHỈ CŨ ======
    const xaPhuong = parts[1]
    console.log('🕰️ Địa chỉ CŨ | Tìm xã:', xaPhuong)

    const legacyData = await fetchSearch(xaPhuong)
    console.log('📦 from-legacy:', legacyData)

    if (!legacyData.length) {
      console.warn('❌ Không tìm thấy địa chỉ cũ:', xaPhuong)
      return
    }

    const match = legacyData[0]
    formModel.value.tinhId = String(match.ward.province_code)

    const phuongRes = await fetchPhuongXaQuanHuyen(match.ward.province_code)
    phuongOptions.value = phuongRes.map((p) => ({ label: p.name, value: String(p.code) }))

    formModel.value.phuongId = String(match.ward.code)
    formModel.value.diaChiChiTiet = diaChiChiTiet
    console.log('✅ Đã chuyển sang:', match.ward.name, '| tỉnh:', match.ward.province_code)
  } else {
    // ====== ĐỊA CHỈ MỚI ======
    // "Vũ Xá, Đồng Văn, Ninh Bình"
    const xaPhuong = parts[parts.length - 2]
    console.log('🆕 Địa chỉ MỚI | Tìm tỉnh:', tinh, '| xã:', xaPhuong)

    // ✅ Tìm thẳng trong options đã load — không gọi API nữa, tránh CORS
    const tinhMatch = tinhThanhPhoOptions.value.find(
      (t) =>
        normalize(t.label).includes(normalize(tinh)) || normalize(tinh).includes(normalize(t.label))
    )

    if (!tinhMatch) {
      console.warn('❌ Không tìm thấy tỉnh trong options:', tinh)
      return
    }

    console.log('🏙️ Tỉnh match:', tinhMatch)
    formModel.value.tinhId = tinhMatch.value

    const phuongRes = await fetchPhuongXaQuanHuyen(tinhMatch.value)
    phuongOptions.value = phuongRes.map((p) => ({ label: p.name, value: String(p.code) }))

    const phuongMatch = phuongRes.find(
      (p) =>
        normalize(p.name).includes(normalize(xaPhuong)) ||
        normalize(xaPhuong).includes(normalize(p.name))
    )

    if (phuongMatch) {
      formModel.value.phuongId = String(phuongMatch.code)
      formModel.value.diaChiChiTiet = diaChiChiTiet
      console.log('✅ Địa chỉ mới:', phuongMatch.name, '| tỉnh:', tinhMatch.label)
    } else {
      console.warn('❌ Không tìm thấy phường:', xaPhuong)
    }
  }
}

async function onOCRResult(data: any) {
  if (!data || Object.keys(data).length === 0) {
    window.$message.error(
      'Đọc dữ liệu ảnh không thành công (Ảnh mờ nhòe hoặc loại giấy tờ chưa được hỗ trợ,...)'
    )

    return
  }
  // data sẽ có các trường: cccd, hoTen, ngaySinh, gioiTinh, diaChi, ngayCap
  console.log('OCR:', data)

  const val = data
  // reset trước khi điền dữ liệu QR
  if (val.ngaySinh) {
    // Loại bỏ mọi ký tự không phải số (hỗ trợ mọi format)
    const clean = val.ngaySinh.replace(/\D/g, '')

    if (clean.length === 8) {
      const ngay = Number.parseInt(clean.slice(0, 2))
      const thang = Number.parseInt(clean.slice(2, 4))
      const nam = Number.parseInt(clean.slice(4, 8))

      // set select
      day.value = ngay
      month.value = thang
      year.value = nam

      // set model backend
      formModel.value.ngaySinh = dayjs(`${nam}-${thang}-${ngay}`, 'YYYY-M-D').valueOf()
    }
  } else {
    day.value = null
    month.value = null
    year.value = null
    formModel.value.ngaySinh = null
  }

  formModel.value.hoVaTen = val.hoTen || ''
  formModel.value.cccd = val.soGiayTo || ''
  formModel.value.diaChi = val.diaChi || ''

  formModel.value.gioiTinh =
    val.gioiTinh === 'Nam'
      ? 'NAM'
      : val.gioiTinh === 'Nữ'
        ? 'NU'
        : val.gioiTinh === 'X'
          ? 'KHAC'
          : null

  if (val.diaChi) {
    await doiDiaChiCuSangMoi(val.diaChi)
  }

  showOCRModal.value = false
  // await formRef.value?.validate().catch(() => { })
  formRef.value?.restoreValidation()
}
async function onScanResult(data: any) {
  const val = data

  // ===== FIX NGÀY SINH =====
  const str = val.ngaySinh
  if (str && str.length === 8) {
    const ngay = Number.parseInt(str.slice(0, 2))
    const thang = Number.parseInt(str.slice(2, 4))
    const nam = Number.parseInt(str.slice(4, 8))

    day.value = ngay
    month.value = thang
    year.value = nam

    formModel.value.ngaySinh = dayjs(`${nam}-${thang}-${ngay}`, 'YYYY-M-D').valueOf()
  }

  formModel.value.hoVaTen = val.hoTen || ''
  formModel.value.cccd = val.soGiayTo || ''

  // ===== FIX ĐỊA CHỈ =====
  if (val.diaChi) {
    const parts = val.diaChi.split(',').map((p) => p.trim())
    formModel.value.diaChiChiTiet = parts[0] || ''
    await doiDiaChiCuSangMoi(val.diaChi)
  }

  formModel.value.gioiTinh = val.gioiTinh === 'Nam' ? 'NAM' : val.gioiTinh === 'Nữ' ? 'NU' : null

  showScanner.value = false
  await formRef.value?.validate().catch(() => {})
}

function handleChildReady() {
  if (pendingOpen.value) {
    showModal.value = true
    pendingOpen.value = false
  }
}

function disableFutureDate(ts: number) {
  return ts > Date.now()
}

// 🔥 JS tự xử lý năm nhuận
function getDaysInMonth(month: number, year: number) {
  return new Date(year, month, 0).getDate()
}

const currentYear = new Date().getFullYear()

function handleQuetCCCD() {
  showScanner.value = true
}

function handleOCRCCCD() {
  showOCRModal.value = true
}

const rules = {
  hoVaTen: [
    {
      required: true,
      message: 'Vui lòng nhập họ và tên',
      trigger: ['blur', 'input'],
    },
    {
      validator: (_: unknown, value: string) => {
        if (!value) return true
        const trimmed = value.trim()
        if (!trimmed) return new Error('Họ tên không được để trống')
        if (trimmed.length <= 2) return new Error('Họ tên phải có hơn 2 ký tự')
        if (trimmed.length >= 50) return new Error('Họ tên không được đạt 50 ký tự trở lên')
        if (/[^a-zA-ZÀ-ỹ\s]/.test(trimmed))
          return new Error('Họ tên không được chứa số hoặc ký tự đặc biệt')
        return true
      },
      trigger: ['blur', 'input'],
    },
  ],

  soDienThoai: [
    {
      required: true,
      message: 'Vui lòng nhập số điện thoại',
      trigger: ['blur', 'input'],
    },
    {
      validator: (_: unknown, value: string) => {
        if (!value) return true
        const trimmed = value.trim()
        if (/[^0-9]/.test(trimmed)) return new Error('Số điện thoại chỉ được chứa chữ số')
        if (trimmed.length !== 10) return new Error('Số điện thoại phải đúng 10 chữ số')
        if (!/^(0[35789])\d{8}$/.test(trimmed))
          return new Error('Số điện thoại không hợp lệ (phải bắt đầu bằng 03, 05, 07, 08, 09)')
        return true
      },
      trigger: ['blur', 'input'],
    },
  ],

  email: [
    {
      required: true,
      message: 'Vui lòng nhập email',
      trigger: ['blur', 'input'],
    },
    {
      validator: (_: unknown, value: string) => {
        if (!value) return true
        const trimmed = value.trim()
        if (/\s/.test(trimmed)) return new Error('Email không được chứa khoảng trắng')
        if (trimmed.length > 100) return new Error('Email không được vượt quá 100 ký tự')
        if (!/^[a-zA-Z0-9._%+-]+@gmail\.com$/.test(trimmed))
          return new Error('Email không hợp lệ, phải là địa chỉ @gmail.com')
        return true
      },
      trigger: ['blur', 'input'],
    },
  ],

  ngaySinh: [
    {
      required: true,
      type: 'number',
      message: 'Vui lòng chọn ngày sinh',
      trigger: ['blur', 'change', 'input'],
    },
    {
      validator: (_: unknown, value: number) => {
        if (!value) return true
        const now = new Date()
        const today = new Date(now.getFullYear(), now.getMonth(), now.getDate()).getTime()
        const birthDay = new Date(
          new Date(value).getFullYear(),
          new Date(value).getMonth(),
          new Date(value).getDate()
        ).getTime()
        if (birthDay > today) return new Error('Ngày sinh không được là ngày trong tương lai')
        if (birthDay === today) return new Error('Ngày sinh không được là ngày hôm nay')
        const age =
          now.getFullYear() -
          new Date(value).getFullYear() -
          (now.getMonth() < new Date(value).getMonth() ||
          (now.getMonth() === new Date(value).getMonth() &&
            now.getDate() < new Date(value).getDate())
            ? 1
            : 0)
        if (age < 18) return new Error('Nhân viên phải đủ 18 tuổi')
        return true
      },
      trigger: ['blur', 'change', 'input'],
    },
  ],

  gioiTinh: {
    required: true,
    message: 'Vui lòng chọn giới tính',
    trigger: 'change',
  },

  vaiTroId: {
    required: true,
    message: 'Vui lòng chọn vai trò',
    trigger: 'change',
  },

  tinhId: {
    required: true,
    message: 'Vui lòng chọn tỉnh/thành phố',
    trigger: 'change',
  },

  phuongId: {
    required: true,
    message: 'Vui lòng chọn phường/xã',
    trigger: 'change',
  },

  diaChiChiTiet: [
    {
      required: true,
      message: 'Vui lòng nhập địa chỉ chi tiết',
      trigger: ['blur', 'input'],
    },
    {
      validator: (_: unknown, value: string) => {
        if (!value) return true
        const trimmed = value.trim()
        if (trimmed.length <= 2) return new Error('Địa chỉ phải có hơn 2 ký tự')
        if (trimmed.length >= 70) return new Error('Địa chỉ không được vượt quá 70 ký tự')
        if (/[#@!$%^&*(){}\[\]<>?|\\=+"'`~;]/.test(trimmed))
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
      positive-text="Đồng ý"
      negative-text="Hủy"
      @positive-click="submitForm"
    >
      <template #default>
        Bạn có chắc muốn
        <b>{{ isEdit ? 'cập nhật' : 'thêm mới' }}</b>
        nhân viên này không?
      </template>
    </n-modal>
    <CccdOCR v-model="showOCRModal" @result="onOCRResult" @close="showOCRModal = false" />

    <CccdScanner v-model="showScanner" @scan-result="onScanResult" />
    <div class="page-wrapper">
      <!-- Header -->
      <div class="page-header">
        <NIcon>
          <UserBusiness theme="multi-color" size="20" />
        </NIcon>
        <span class="title">
          {{ isEdit ? 'Cập nhật nhân viên' : 'Thêm nhân viên' }}
        </span>
      </div>

      <!-- Card -->
      <n-card title="Thông tin chung" class="card">
        <n-form ref="formRef" :model="formModel" :rules="rules" label-placement="top">
          <n-grid :cols="24" :x-gap="24" :y-gap="12">
            <!-- <n-gi :span="6" class="avatar-box">
            <div class="avatar-wrapper">
              <div class="avatar-image-wrapper">
                <div class="avatar-circle">
                  <img v-if="formModel.anhNhanVien" :src="formModel.anhNhanVien" class="avatar-img" />
                  <span v-else>
                    <n-icon size="30">
                      <Avatar theme="multi-color" />
                    </n-icon>
                  </span>
                </div>

                <div v-if="formModel.anhNhanVien && !isDetail" class="avatar-remove" @click="removeAvatar">
                  ✕
                </div>
              </div>
              <n-button v-if="!isDetail" size="small" @click="chooseAvatar" style="margin-top: 12px">
                Chọn ảnh
              </n-button>

              <input ref="fileInputRef" type="file" accept="image/*" hidden @change="handleAvatarChange" />

              <div class="hint">Max 5MB</div>
            </div>
          </n-gi> -->
            <n-gi :span="6" class="avatar-box">
              <div class="avatar-wrapper">
                <div class="avatar-image-wrapper">
                  <div class="avatar-circle">
                    <!-- 🔥 Overlay loading -->
                    <n-spin :show="isUploading">
                      <img
                        v-if="formModel.anhNhanVien"
                        :src="formModel.anhNhanVien"
                        class="avatar-img"
                        :style="{ opacity: isUploading ? 0.5 : 1 }"
                      />

                      <span v-else>
                        <NIcon size="30">
                          <Avatar theme="multi-color" />
                        </NIcon>
                      </span>
                    </n-spin>
                  </div>

                  <!-- ❌ disable nút xoá khi upload -->
                  <div
                    v-if="formModel.anhNhanVien && !isDetail && !isUploading"
                    class="avatar-remove"
                    @click="removeAvatar"
                  >
                    ✕
                  </div>
                </div>

                <!-- 🔥 Disable nút chọn ảnh khi upload -->
                <NButton
                  v-if="!isDetail"
                  size="small"
                  :disabled="isUploading"
                  style="margin-top: 12px"
                  @click="chooseAvatar"
                >
                  Chọn ảnh
                </NButton>

                <input
                  ref="fileInputRef"
                  type="file"
                  accept="image/*"
                  hidden
                  @change="handleAvatarChange"
                />

                <div class="hint">Max 5MB</div>
              </div>
            </n-gi>
            <!-- Form fields -->
            <n-gi :span="18">
              <n-grid :cols="24" :x-gap="16" :y-gap="12">
                <div style="display: flex; gap: 12px; width: 100%">
                  <NInput v-model:value="formModel.cccd" type="hidden" />
                </div>

                <n-gi :span="12">
                  <n-form-item label="Họ và tên" path="hoVaTen">
                    <div style="display: flex; gap: 8px; width: 100%">
                      <NInput
                        v-model:value="formModel.hoVaTen"
                        placeholder="Nhập họ tên đầy đủ"
                        style="flex: 1"
                      />

                      <NButton type="primary" @click="handleQuetCCCD">
                        <template #icon>
                          <NIcon>
                            <QrCodeOutline />
                          </NIcon>
                        </template>
                      </NButton>

                      <NButton type="primary" @click="handleOCRCCCD">
                        <template #icon>
                          <NIcon>
                            <CameraOutline />
                          </NIcon>
                        </template>
                      </NButton>
                    </div>
                  </n-form-item>
                </n-gi>
                <!-- Ngày sinh -->
                <n-gi :span="12">
                  <n-form-item label="Ngày sinh" path="ngaySinh">
                    <n-date-picker
                      v-model:value="formModel.ngaySinh"
                      style="width: 100%"
                      type="date"
                      format="dd-MM-yyyy"
                      value-format="x"
                      placeholder="dd-MM-yyyy"
                      clearable
                      :default-calendar-start-time="new Date(2000, 0, 1).getTime()"
                      :is-date-disabled="disableFutureDate"
                    />
                  </n-form-item>
                </n-gi>
                <!-- SĐT -->
                <n-gi :span="12">
                  <n-form-item label="Số điện thoại" path="soDienThoai">
                    <NInput
                      v-model:value="formModel.soDienThoai"
                      placeholder="Nhập số điện thoại"
                    />
                  </n-form-item>
                </n-gi>
                <!-- Giới tính -->
                <n-gi :span="12">
                  <n-form-item label="Giới tính" path="gioiTinh">
                    <n-radio-group v-model:value="formModel.gioiTinh">
                      <NRadio
                        v-for="item in gioiTinhToOptions"
                        :key="item.value"
                        :value="item.value"
                      >
                        {{ item.label }}
                      </NRadio>
                    </n-radio-group>
                  </n-form-item>
                </n-gi>
                <!-- Email -->
                <n-gi :span="12">
                  <n-form-item label="Email" path="email">
                    <NInput v-model:value="formModel.email" placeholder="Nhập địa chỉ email" />
                  </n-form-item>
                </n-gi>
                <!-- Vai trò -->
                <n-gi :span="12">
                  <n-form-item label="Vai trò" path="vaiTroId">
                    <NSelect
                      v-model:value="formModel.vaiTroId"
                      :options="vaiTroOptions"
                      placeholder="Chọn vai trò"
                      clearable
                    />
                  </n-form-item>
                </n-gi>

                <!-- Địa chỉ -->
                <n-gi :span="24">
                  <n-grid :cols="24" :x-gap="12">
                    <!-- Tỉnh -->
                    <n-gi :span="8">
                      <n-form-item label="Tỉnh/Thành phố" path="tinhId">
                        <NSelect
                          v-model:value="formModel.tinhId"
                          :options="tinhThanhPhoOptions"
                          filterable
                          placeholder="Chọn hoặc tìm kiếm tỉnh/thành phố"
                          clearable
                        />
                      </n-form-item>
                    </n-gi>

                    <!-- Phường -->
                    <n-gi :span="8">
                      <n-form-item label="Phường/Xã" path="phuongId">
                        <NSelect
                          v-model:value="formModel.phuongId"
                          :options="phuongOptions"
                          placeholder="Chọn hoặc tìm kiếm phường/xã"
                          filterable
                          clearable
                          :disabled="!formModel.tinhId"
                        />
                      </n-form-item>
                    </n-gi>

                    <!-- Chi tiết -->
                    <n-gi :span="8">
                      <n-form-item label="Địa chỉ chi tiết" path="diaChiChiTiet">
                        <NInput
                          v-model:value="formModel.diaChiChiTiet"
                          placeholder="Nhập số nhà, tên đường..."
                        />
                      </n-form-item>
                    </n-gi>
                  </n-grid>
                </n-gi>
              </n-grid>
            </n-gi>
          </n-grid>
        </n-form>
      </n-card>

      <!-- Footer -->
      <div class="page-footer">
        <NButton @click="$router.back()"> Quay lại </NButton>
        <NButton
          v-if="!isDetail"
          type="primary"
          :loading="isLoading"
          :disabled="isUploading"
          @click="handleSubmit"
        >
          {{ isEdit ? 'Cập nhật' : 'Thêm mới' }}
        </NButton>
      </div>
    </div>
  </div>
</template>

<style scoped>
.address-select-wrapper {
  display: flex;
  gap: 8px;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  padding: 4px;
  background-color: #fff;
}

.address-select {
  flex: 1;
  /* luôn chiếm bằng nhau */
  min-width: 355px;
  /* tránh quá hẹp khi chưa có data */
}

.block-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 12px;
}

.avatar-wrapper {
  position: relative;
  height: 100%;
  display: flex;
  flex-direction: column;
  /* 🔥 quan trọng */
  align-items: center;
  justify-content: center;
  gap: 12px;
}

.avatar-circle {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  overflow: hidden;
  background: #f5f5f5;

  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40px;
}

.avatar-image-wrapper {
  position: relative;
}

.avatar-remove {
  position: absolute;
  top: 0;
  right: 0;

  width: 24px;
  height: 24px;
  border-radius: 50%;

  background: #ff4d4f;

  font-size: 13px;

  display: flex;
  align-items: center;
  justify-content: center;

  cursor: pointer;
  z-index: 10;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.2);
}

.page-wrapper {
  padding: 24px;
  background: #f6f7f9;
  min-height: 100vh;
}

.page-header {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 16px;
}

.card {
  margin-bottom: 16px;
}

.avatar-box {
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
}

.hint {
  font-size: 12px;
  color: #888;
}

.address-box {
  border: 1px solid #eee;
  padding: 16px;
  border-radius: 8px;
  background: white;
}

.address-header {
  font-weight: 600;
  margin-bottom: 12px;
}

.address-footer {
  margin-top: 12px;
  display: flex;
  gap: 12px;
  justify-content: flex-end;
  /* dồn về bên phải */
  align-items: center;
}

.add-address-center {
  display: flex;
  justify-content: center;
  padding: 24px 0;
}

.address-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
  margin-bottom: 12px;
}

.page-footer {
  position: sticky;
  bottom: 0;
  background: white;
  padding: 16px;
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  border-top: 1px solid #eee;
}

:deep(.n-data-table th),
:deep(.n-data-table td) {
  border-right: 1px solid #e5e7eb;
}

:deep(.n-data-table th:last-child),
:deep(.n-data-table td:last-child) {
  border-right: none;
}
</style>
