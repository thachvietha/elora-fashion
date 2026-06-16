<script setup lang="ts">
import { ref, reactive, onMounted, computed, watch, nextTick } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  useMessage,
  useDialog,
  type FormInst,
  type FormRules,
  type DataTableColumns,
} from 'naive-ui'
import { updatePhieuGiamGia, getDetailPhieuGiamGia, searchPhieuGiamGia } from '@/service/api/admin/phieugiamgia'
import dayjs from 'dayjs'

const toLocalDateTimeString = (timestamp: number | null): string | null => {
  if (!timestamp) return null
  const d = new Date(timestamp)
  const yyyy = d.getFullYear()
  const MM = String(d.getMonth() + 1).padStart(2, '0')
  const dd = String(d.getDate()).padStart(2, '0')
  const HH = String(d.getHours()).padStart(2, '0')
  const mm = String(d.getMinutes()).padStart(2, '0')
  const ss = String(d.getSeconds()).padStart(2, '0')
  return `${yyyy}-${MM}-${dd} ${HH}:${mm}:${ss}`
}

const router = useRouter()
const route = useRoute()
const message = useMessage()
const dialog = useDialog()
const formRef = ref<FormInst | null>(null)

const isHetHan = ref(false)
const isHetLuot = ref(false)
const isLoadingDetail = ref(true)
const isSubmitting = ref(false)

const originalDoiTuong = ref<'TAT_CA' | 'CA_NHAN' | ''>('')
const originalThoiGianBatDau = ref<number | null>(null)

/* ================= TRẠNG THÁI ================= */
const isDangChay = computed(() => {
  if (!formValue.thoiGianBatDau || !formValue.thoiGianKetThuc) return false
  const now = Date.now()
  return formValue.thoiGianBatDau <= now && now <= formValue.thoiGianKetThuc
})

const isThuocTinhGiamLocked = computed(() => isDangChay.value)
const isLoaiPhieuLocked = computed(() => isDangChay.value || originalDoiTuong.value === 'CA_NHAN')

// Phiếu HET_HAN nhưng admin muốn gia hạn bằng cách đổi ngày kết thúc sang tương lai
const canReactivate = computed(() =>
  isHetHan.value &&
  formValue.thoiGianKetThuc !== null &&
  formValue.thoiGianKetThuc > Date.now()
)

// Phiếu HET_LUOT nhưng admin muốn thêm lượt bằng cách tăng soLuong
const canAddLuot = computed(() =>
  isHetLuot.value &&
  formValue.soLuong !== null &&
  formValue.soLuong > 0
)

/* ================= FORM MODEL ================= */
const formValue = reactive({
  maPhieuGiamGia: '',
  tenPhieuGiamGia: '',
  loaiGiamGia: '' as 'PHAN_TRAM' | 'TIEM' | '',
  doiTuongApDung: '' as 'TAT_CA' | 'CA_NHAN' | '',
  giaTriGiam: null as number | null,
  giamToiDa: null as number | null,
  giaTriGiamToiThieu: null as number | null,
  soLuong: null as number | null,
  thoiGianBatDau: null as number | null,
  thoiGianKetThuc: null as number | null,
  moTa: '',
})

/* ================= RULES ================= */
const rules: FormRules = {
  tenPhieuGiamGia: [
    {
      required: true,
      trigger: ['blur', 'input'],
      validator: (_: any, value: string) => {
        if (!value || value.trim() === '') return new Error('Vui lòng nhập tên phiếu giảm giá')
        if (value.trim().length < 3) return new Error('Tên phiếu tối thiểu 3 ký tự')
        if (value.trim().length > 100) return new Error('Tên phiếu không được vượt quá 100 ký tự')
        return true
      },
    },
  ],

  loaiGiamGia: [
    {
      required: true,
      trigger: 'change',
      validator: (_: any, value: string) => {
        if (!value || !['PHAN_TRAM', 'TIEM'].includes(value))
          return new Error('Vui lòng chọn hình thức giảm')
        return true
      },
    },
  ],

  giaTriGiam: [
    {
      required: true,
      trigger: ['blur', 'change'],
      validator: (_: any, value: any) => {
        if (isThuocTinhGiamLocked.value) return true
        if (value === null || value === undefined || value === '')
          return new Error('Vui lòng nhập giá trị giảm')
        if (typeof value !== 'number' || isNaN(value)) return new Error('Giá trị giảm phải là số')
        if (value <= 0) return new Error('Giá trị giảm phải lớn hơn 0')
        if (formValue.loaiGiamGia === 'PHAN_TRAM' && (value < 1 || value > 100))
          return new Error('Giảm theo % phải từ 1 đến 100')
        return true
      },
    },
  ],

  giamToiDa: [
    {
      trigger: ['blur', 'change'],
      validator: (_: any, value: any) => {
        if (isThuocTinhGiamLocked.value) return true
        if (formValue.loaiGiamGia !== 'PHAN_TRAM') return true
        if (value === null || value === undefined || value === '')
          return new Error('Vui lòng nhập giảm tối đa khi giảm theo %')
        if (typeof value !== 'number' || isNaN(value)) return new Error('Giảm tối đa phải là số')
        if (value <= 0) return new Error('Giảm tối đa phải lớn hơn 0')
        if (
          formValue.giaTriGiamToiThieu !== null &&
          formValue.giaTriGiamToiThieu > 0 &&
          value > formValue.giaTriGiamToiThieu
        )
          return new Error('Giảm tối đa không được lớn hơn hóa đơn tối thiểu')
        return true
      },
    },
  ],

  giaTriGiamToiThieu: [
    {
      required: true,
      trigger: ['blur', 'change'],
      validator: (_: any, value: any) => {
        if (isThuocTinhGiamLocked.value) return true
        if (value === null || value === undefined || value === '')
          return new Error('Vui lòng nhập hóa đơn tối thiểu')
        if (typeof value !== 'number' || isNaN(value))
          return new Error('Hóa đơn tối thiểu phải là số')
        if (value <= 0) return new Error('Hóa đơn tối thiểu phải lớn hơn 0')
        if (
          formValue.loaiGiamGia === 'TIEM' &&
          formValue.giaTriGiam !== null &&
          formValue.giaTriGiam > value
        )
          return new Error('Giá trị giảm không được lớn hơn hóa đơn tối thiểu')
        if (
          formValue.loaiGiamGia === 'PHAN_TRAM' &&
          formValue.giamToiDa !== null &&
          formValue.giamToiDa > value
        )
          return new Error('Giảm tối đa không được lớn hơn hóa đơn tối thiểu')
        return true
      },
    },
  ],

  soLuong: [
    {
      trigger: ['blur', 'change'],
      validator: (_: any, value: any) => {
        if (formValue.doiTuongApDung === 'CA_NHAN') return true
        if (value === null || value === undefined) return true
        if (typeof value !== 'number' || isNaN(value)) return new Error('Số lượng phải là số')
        if (value < 0) return new Error('Số lượng không được nhỏ hơn 0')
        return true
      },
    },
  ],

  doiTuongApDung: [
    {
      required: true,
      trigger: 'change',
      validator: (_: any, value: string) => {
        if (!value || !['TAT_CA', 'CA_NHAN'].includes(value))
          return new Error('Vui lòng chọn loại phiếu')
        return true
      },
    },
  ],

  thoiGianBatDau: [
    {
      required: true,
      trigger: 'change',
      validator: (_: any, value: any) => {
        if (!value) return new Error('Vui lòng chọn ngày bắt đầu')
        if (isDangChay.value) return true
        if (value !== originalThoiGianBatDau.value) {
          const oneMinuteAgo = Date.now() - 60 * 1000
          if (value < oneMinuteAgo)
            return new Error('Ngày bắt đầu mới không được nhỏ hơn thời điểm hiện tại')
        }
        return true
      },
    },
  ],

  thoiGianKetThuc: [
    {
      required: true,
      trigger: 'change',
      validator: (_: any, value: any) => {
        if (!value) return new Error('Vui lòng chọn ngày kết thúc')
        if (formValue.thoiGianBatDau && value <= formValue.thoiGianBatDau)
          return new Error('Ngày kết thúc phải lớn hơn ngày bắt đầu')
        if (isDangChay.value && value <= Date.now())
          return new Error('Phiếu đang chạy, ngày kết thúc phải lớn hơn thời điểm hiện tại')
        if (isHetHan.value && value <= Date.now())
          return new Error('Ngày kết thúc mới phải lớn hơn thời điểm hiện tại để gia hạn phiếu')
        return true
      },
    },
  ],

  moTa: [
    {
      trigger: ['blur', 'input'],
      validator: (_: any, value: string) => {
        if (value && value.length > 255) return new Error('Mô tả không được vượt quá 255 ký tự')
        return true
      },
    },
  ],
}

/* ================= KHÁCH HÀNG ================= */
interface KhachHang {
  id: string
  maKhachHang: string
  hoVaTen: string
  email: string
  soDienThoai: string
  ngaySinh: string | null
  ngayMuaGanNhat: string | null
  soDon: number
  soTienDaTieu: number
}

const searchKhachHang = ref('')
const selectedKhachHang = ref<string[]>([])
const khachHangList = ref<KhachHang[]>([])
const khachHangLoading = ref(false)
const khachHangPage = ref(1)
const khachHangTotal = ref(0)
const khachHangPageSize = ref(10)
const filterType = ref<'thang' | 'nam'>('thang')
const filterMonth = ref<number | null>(null)
const filterYear = ref<number | null>(null)

const thangOptions = Array.from({ length: 12 }, (_, i) => ({
  label: `Tháng ${i + 1}`,
  value: i + 1,
}))
const currentYear = new Date().getFullYear()
const namOptions = Array.from({ length: 6 }, (_, i) => ({
  label: `${currentYear - i}`,
  value: currentYear - i,
}))

const khachHangFiltered = computed(() => {
  if (!filterMonth.value && !filterYear.value) return khachHangList.value
  return khachHangList.value.filter((kh) => {
    if (!kh.ngayMuaGanNhat) return false
    const d = dayjs(kh.ngayMuaGanNhat)
    if (filterType.value === 'thang' && filterMonth.value && filterYear.value)
      return d.month() + 1 === filterMonth.value && d.year() === filterYear.value
    if (filterType.value === 'nam' && filterYear.value) return d.year() === filterYear.value
    return true
  })
})

let searchTimeout: ReturnType<typeof setTimeout> | null = null

const khachHangColumns: DataTableColumns<KhachHang> = [
  { type: 'selection', width: 48 },
  { title: 'Mã KH', key: 'maKhachHang', width: 100, align: 'center' },
  { title: 'Tên KH', key: 'hoVaTen', width: 150, align: 'center' },
  { title: 'SĐT', key: 'soDienThoai', width: 130, align: 'center' },
  { title: 'Email', key: 'email', width: 200, align: 'center', ellipsis: { tooltip: true } },
  {
    title: 'Ngày sinh',
    key: 'ngaySinh',
    width: 120,
    align: 'center',
    render: (row) => (row.ngaySinh ? dayjs(row.ngaySinh).format('DD/MM/YYYY') : '-'),
  },
  {
    title: 'Ngày đặt gần nhất',
    key: 'ngayMuaGanNhat',
    width: 170,
    align: 'center',
    render: (row) => (row.ngayMuaGanNhat ? dayjs(row.ngayMuaGanNhat).format('DD/MM/YYYY') : '-'),
  },
  {
    title: 'Số lần đặt',
    key: 'soDon',
    width: 100,
    align: 'center',
    render: (row) => row.soDon ?? 0,
  },
  {
    title: 'Tổng tiền đã đặt',
    key: 'soTienDaTieu',
    width: 160,
    align: 'center',
    render: (row) =>
      row.soTienDaTieu ? Number(row.soTienDaTieu).toLocaleString('vi-VN') + ' đ' : '0 đ',
  },
]

const getAuthHeader = () => {
  const tokenRaw = localStorage.getItem('accessToken')
  const token = tokenRaw ? JSON.parse(tokenRaw).value : null
  return { Authorization: `Bearer ${token}` }
}

const fetchKhachHang = async () => {
  khachHangLoading.value = true
  try {
    const params = new URLSearchParams()
    const kw = searchKhachHang.value.trim()
    if (kw) params.append('keyword', kw)
    params.append('page', String(khachHangPage.value - 1))
    params.append('size', String(khachHangPageSize.value))
    const baseURL = import.meta.env.VITE_BASE_URL_SERVER
    const res = await fetch(
      `${baseURL}/api/v1/admin/phieu-giam-gia/danh-sach-khach-hang?${params}`,
      {
        headers: getAuthHeader(),
      }
    ).then((r) => r.json())
    khachHangList.value = res.content ?? res.data?.content ?? []
    khachHangTotal.value = res.totalElements ?? res.data?.totalElements ?? 0
  } catch {
    message.error('Không thể tải danh sách khách hàng')
  } finally {
    khachHangLoading.value = false
  }
}

const handleChonTatCa = () => {
  const allIds = khachHangFiltered.value.map((kh) => String(kh.id))
  selectedKhachHang.value = Array.from(new Set([...selectedKhachHang.value, ...allIds]))
}

watch(filterType, () => {
  filterMonth.value = null
  filterYear.value = null
})

watch(
  () => formValue.doiTuongApDung,
  (val) => {
    if (isLoadingDetail.value) return
    if (val === 'CA_NHAN') {
      fetchKhachHang()
      formValue.soLuong = selectedKhachHang.value.length || null
    } else {
      selectedKhachHang.value = []
      formValue.soLuong = null
    }
  }
)

watch(
  selectedKhachHang,
  (val) => {
    if (formValue.doiTuongApDung === 'CA_NHAN') formValue.soLuong = val.length || null
  },
  { deep: true }
)

watch(searchKhachHang, () => {
  if (searchTimeout) clearTimeout(searchTimeout)
  searchTimeout = setTimeout(() => {
    khachHangPage.value = 1
    fetchKhachHang()
  }, 400)
})

// Re-validate giamToiDa khi giaTriGiamToiThieu thay đổi
watch(
  () => formValue.giaTriGiamToiThieu,
  () => {
    if (formValue.loaiGiamGia === 'PHAN_TRAM' && formValue.giamToiDa !== null)
      formRef.value?.validate(
        () => {},
        (rule) => rule.key === 'giamToiDa'
      )
  }
)

// Re-validate giaTriGiamToiThieu khi giamToiDa thay đổi
watch(
  () => formValue.giamToiDa,
  () => {
    if (formValue.loaiGiamGia === 'PHAN_TRAM' && formValue.giaTriGiamToiThieu !== null)
      formRef.value?.validate(
        () => {},
        (rule) => rule.key === 'giaTriGiamToiThieu'
      )
  }
)

/* ================= LOAD DETAIL ================= */
onMounted(async () => {
  const id = route.params.id as string
  const loading = message.loading('Đang tải dữ liệu...', { duration: 0 })
  try {
    const res = await getDetailPhieuGiamGia(id)
    const data = res.data

    formValue.maPhieuGiamGia = data.maPhieuGiamGia ?? ''
    formValue.tenPhieuGiamGia = data.tenPhieuGiamGia ?? ''
    formValue.loaiGiamGia = data.loaiGiamGia
    formValue.doiTuongApDung = data.doiTuongApDung
    // ✅ Fix: tránh Number(null) = 0 làm hiển thị 0 thay vì trống
    formValue.giaTriGiam = data.giaTriGiam ? Number(data.giaTriGiam) : null
    formValue.giamToiDa = data.giamToiDa ? Number(data.giamToiDa) : null
    formValue.giaTriGiamToiThieu = data.giaTriGiamToiThieu ? Number(data.giaTriGiamToiThieu) : null
    formValue.moTa = data.moTa ?? ''
    formValue.thoiGianBatDau = data.thoiGianBatDau ? new Date(data.thoiGianBatDau).getTime() : null
    formValue.thoiGianKetThuc = data.thoiGianKetThuc
      ? new Date(data.thoiGianKetThuc).getTime()
      : null

    originalDoiTuong.value = data.doiTuongApDung
    originalThoiGianBatDau.value = formValue.thoiGianBatDau

    isHetHan.value = data.trangThaiPhieuGiamGia === 'HET_HAN'
    isHetLuot.value = data.trangThaiPhieuGiamGia === 'HET_LUOT'

    await nextTick()
    formValue.soLuong = (data.soLuong !== null && data.soLuong !== undefined) ? Number(data.soLuong) : null

    if (data.doiTuongApDung === 'CA_NHAN') {
      await fetchKhachHang()
      selectedKhachHang.value = (data.danhSachKhachHangId ?? []).map((id: any) => String(id))
    }

    isLoadingDetail.value = false
  } catch {
    message.error('Không thể tải dữ liệu')
  } finally {
    loading.destroy()
  }
})

/* ================= SUBMIT ================= */
const doUpdate = async () => {
  const payload = {
    maPhieuGiamGia: formValue.maPhieuGiamGia,
    tenPhieuGiamGia: formValue.tenPhieuGiamGia.trim(),
    loaiGiamGia: formValue.loaiGiamGia,
    doiTuongApDung: formValue.doiTuongApDung,
    giaTriGiam: formValue.giaTriGiam,
    giamToiDa: formValue.loaiGiamGia === 'PHAN_TRAM' ? formValue.giamToiDa : null,
    giaTriGiamToiThieu: formValue.giaTriGiamToiThieu,
    soLuong: formValue.soLuong,
    moTa: formValue.moTa,
    danhSachKhachHangId: formValue.doiTuongApDung === 'CA_NHAN' ? selectedKhachHang.value : [],
    thoiGianBatDau: toLocalDateTimeString(formValue.thoiGianBatDau),
    thoiGianKetThuc: toLocalDateTimeString(formValue.thoiGianKetThuc),
  }
  isSubmitting.value = true
  try {
    await updatePhieuGiamGia(route.params.id as string, payload)
    message.success('Cập nhật thành công')
    router.back()
  } catch (error: any) {
    const msg = error?.response?.data?.message || 'Cập nhật thất bại'
    message.error(msg)
  } finally {
    isSubmitting.value = false
  }
}

const handleSubmit = () => {
  formRef.value?.validate(async (errors) => {
    if (errors) return
    if (formValue.doiTuongApDung === 'CA_NHAN' && selectedKhachHang.value.length === 0) {
      message.error('Vui lòng chọn ít nhất 1 khách hàng cho phiếu cá nhân')
      return
    }
    // Kiểm tra trùng tên (loại trừ phiếu hiện tại)
    const currentId = route.params.id as string
    try {
      const res = await searchPhieuGiamGia({ keyword: formValue.tenPhieuGiamGia.trim(), page: 1, size: 50 })
      const isResponseObject = res.data && res.data.data && typeof res.data.data.data !== 'undefined'
      const items = isResponseObject ? res.data.data.data : (res.data.content ?? res.data)
      const tenLower = formValue.tenPhieuGiamGia.trim().toLowerCase()
      const isDuplicate = (items as any[]).some((item: any) => {
        const tenExisting = (item.tenPhieuGiamGia || '').trim().toLowerCase()
        return tenExisting === tenLower && item.id !== currentId
      })
      if (isDuplicate) {
        message.error('Tên phiếu giảm giá đã tồn tại, vui lòng chọn tên khác')
        return
      }
    }
    catch {
      // Bỏ qua lỗi kiểm tra trùng tên
    }
    dialog.warning({
      title: 'Xác nhận cập nhật',
      content: 'Bạn có chắc muốn cập nhật phiếu giảm giá này không?',
      positiveText: 'Xác nhận',
      negativeText: 'Hủy',
      positiveButtonProps: { color: '#b08d57' },
      style: '--n-icon-color: #b08d57;',
      onPositiveClick: doUpdate,
    })
  })
}

const handleCancel = () => {
  dialog.warning({
    title: 'Xác nhận hủy',
    content: 'Bạn có chắc muốn quay lại? Các thay đổi chưa lưu sẽ bị mất.',
    positiveText: 'Quay lại',
    negativeText: 'Tiếp tục chỉnh sửa',
    positiveButtonProps: { color: '#b08d57' },
    onPositiveClick: () => router.back(),
  })
}
</script>

<template>
  <div style="display: flex; flex-direction: column; gap: 24px">
    <n-card title="Cập nhật phiếu giảm giá">
      <n-form
        ref="formRef"
        :model="formValue"
        :rules="rules"
        label-placement="top"
      >
        <n-form-item label="Tên phiếu giảm giá" path="tenPhieuGiamGia">
          <n-input
            v-model:value="formValue.tenPhieuGiamGia"
            placeholder="Nhập tên phiếu giảm giá"
            :disabled="isHetHan || isHetLuot"
          />
        </n-form-item>

        <n-grid :cols="2" :x-gap="24">
          <n-gi>
            <n-form-item label="Hình thức giảm" path="loaiGiamGia">
              <n-tooltip trigger="hover" :disabled="!isThuocTinhGiamLocked">
                <template #trigger>
                  <n-radio-group
                    v-model:value="formValue.loaiGiamGia"
                    :disabled="isThuocTinhGiamLocked || isHetHan || isHetLuot"
                  >
                    <n-space>
                      <n-radio value="PHAN_TRAM">% Phần trăm</n-radio>
                      <n-radio value="TIEM">VNĐ Tiền mặt</n-radio>
                    </n-space>
                  </n-radio-group>
                </template>
                Phiếu đang chạy, không thể thay đổi hình thức giảm
              </n-tooltip>
            </n-form-item>
          </n-gi>
          <n-gi>
            <n-form-item label="Loại phiếu" path="doiTuongApDung">
              <n-radio-group v-model:value="formValue.doiTuongApDung" :disabled="isHetHan || isHetLuot">
                <n-space>
                  <n-tooltip trigger="hover" :disabled="!isLoaiPhieuLocked">
                    <template #trigger>
                      <n-radio value="TAT_CA" :disabled="isLoaiPhieuLocked">Công khai</n-radio>
                    </template>
                    {{
                      isDangChay
                        ? 'Phiếu đang chạy, không thể đổi loại phiếu'
                        : 'Phiếu cá nhân không thể chuyển sang công khai'
                    }}
                  </n-tooltip>
                  <n-tooltip trigger="hover" :disabled="!isDangChay">
                    <template #trigger>
                      <n-radio value="CA_NHAN" :disabled="isDangChay">Cá nhân</n-radio>
                    </template>
                    Phiếu đang chạy, không thể đổi loại phiếu
                  </n-tooltip>
                </n-space>
              </n-radio-group>
            </n-form-item>
          </n-gi>
        </n-grid>

        <n-grid :cols="2" :x-gap="24">
          <n-gi>
            <n-form-item label="Giá trị giảm" path="giaTriGiam">
              <n-tooltip trigger="hover" :disabled="!isThuocTinhGiamLocked" style="width: 100%">
                <template #trigger>
                  <!-- ✅ Bỏ :min="0" -->
                  <n-input-number
                    v-model:value="formValue.giaTriGiam"
                    :disabled="isThuocTinhGiamLocked || isHetHan || isHetLuot"
                    :placeholder="
                      formValue.loaiGiamGia === 'PHAN_TRAM'
                        ? 'Nhập % (1 - 100)'
                        : 'Nhập số tiền (VNĐ)'
                    "
                    :max="formValue.loaiGiamGia === 'PHAN_TRAM' ? 100 : undefined"
                    :format="
                      formValue.loaiGiamGia === 'TIEM'
                        ? (v) => (v !== null ? v.toLocaleString('vi-VN') : '')
                        : undefined
                    "
                    :parse="
                      formValue.loaiGiamGia === 'TIEM'
                        ? (v) => Number(v.replace(/\./g, '').replace(/,/g, '.'))
                        : undefined
                    "
                    style="width: 100%"
                  />
                </template>
                Phiếu đang chạy, không thể thay đổi giá trị giảm
              </n-tooltip>
            </n-form-item>
          </n-gi>
          <n-gi>
            <n-form-item label="Giảm tối đa (VNĐ)" path="giamToiDa">
              <n-input-number
                v-model:value="formValue.giamToiDa"
                placeholder="Chỉ áp dụng khi giảm theo %"
                :disabled="formValue.loaiGiamGia !== 'PHAN_TRAM' || isThuocTinhGiamLocked || isHetHan || isHetLuot"
                :format="(v) => (v !== null ? v.toLocaleString('vi-VN') : '')"
                :parse="(v) => Number(v.replace(/\./g, '').replace(/,/g, '.'))"
                style="width: 100%"
              />
            </n-form-item>
          </n-gi>
        </n-grid>

        <n-grid :cols="2" :x-gap="24">
          <n-gi>
            <n-form-item label="Hóa đơn tối thiểu (VNĐ)" path="giaTriGiamToiThieu">
              <n-tooltip trigger="hover" :disabled="!isThuocTinhGiamLocked" style="width: 100%">
                <template #trigger>
                  <n-input-number
                    v-model:value="formValue.giaTriGiamToiThieu"
                    placeholder="Nhập giá trị tối thiểu của hóa đơn"
                    :disabled="isThuocTinhGiamLocked || isHetHan || isHetLuot"
                    :format="(v) => (v !== null ? v.toLocaleString('vi-VN') : '')"
                    :parse="(v) => Number(v.replace(/\./g, '').replace(/,/g, '.'))"
                    style="width: 100%"
                  />
                </template>
                Phiếu đang chạy, không thể thay đổi hóa đơn tối thiểu
              </n-tooltip>
            </n-form-item>
          </n-gi>
          <n-gi>
            <n-form-item path="soLuong">
              <template #label>
                <n-space align="center" :size="8">
                  <span>Số lượng sử dụng</span>
                  <n-tag
                    v-if="formValue.doiTuongApDung !== 'CA_NHAN'"
                    size="small"
                    :bordered="false"
                    type="info"
                    style="cursor: pointer"
                    @click="formValue.soLuong = null"
                  >
                    {{ formValue.soLuong === null ? '✓ Vô hạn' : 'Đặt vô hạn' }}
                  </n-tag>
                </n-space>
              </template>
              <n-input-number
                v-model:value="formValue.soLuong"
                :placeholder="
                  formValue.doiTuongApDung === 'CA_NHAN'
                    ? 'Tự động theo số KH chọn'
                    : formValue.soLuong === null
                      ? 'Vô hạn'
                      : 'Nhập số lượng'
                "
                :disabled="formValue.doiTuongApDung === 'CA_NHAN' || isHetHan"
                :min="1"
                :clearable="false"
                @update:value="(val: number | null) => { if (val === null && formValue.doiTuongApDung !== 'CA_NHAN') formValue.soLuong = 1 }"
                style="width: 100%"
              />
            </n-form-item>
          </n-gi>
        </n-grid>

        <n-grid :cols="2" :x-gap="24">
          <n-gi>
            <n-form-item label="Ngày bắt đầu" path="thoiGianBatDau">
              <n-tooltip trigger="hover" :disabled="!isDangChay" style="width: 100%">
                <template #trigger>
                  <n-date-picker
                    v-model:value="formValue.thoiGianBatDau"
                    type="datetime"
                    placeholder="Chọn ngày bắt đầu"
                    format="dd/MM/yyyy HH:mm:ss"
                    :actions="null"
                    :disabled="isDangChay || isHetHan || isHetLuot"
                    update-value-on-close
                    style="width: 100%"
                  />
                </template>
                Phiếu đang chạy, không thể thay đổi ngày bắt đầu
              </n-tooltip>
            </n-form-item>
          </n-gi>
          <n-gi>
            <n-form-item label="Ngày kết thúc" path="thoiGianKetThuc">
              <n-tooltip trigger="hover" :disabled="!isHetHan" style="width: 100%">
                <template #trigger>
                  <n-date-picker
                    v-model:value="formValue.thoiGianKetThuc"
                    type="datetime"
                    placeholder="Chọn ngày kết thúc"
                    format="dd/MM/yyyy HH:mm:ss"
                    :actions="null"
                    :disabled="false"
                    :is-date-disabled="(ts: number) => ts < Date.now() - 86400000"
                    update-value-on-close
                    style="width: 100%"
                  />
                </template>
                Chọn ngày kết thúc mới (phải sau hôm nay) để gia hạn phiếu
              </n-tooltip>
            </n-form-item>
          </n-gi>
        </n-grid>

        <n-form-item label="Mô tả phiếu giảm giá" path="moTa">
          <n-input
            v-model:value="formValue.moTa"
            type="textarea"
            placeholder="Nhập ghi chú hoặc điều kiện áp dụng phiếu..."
            :rows="3"
            :maxlength="255"
            show-count
            :disabled="isHetHan || isHetLuot"
          />
        </n-form-item>

        <n-alert v-if="isHetHan && !canReactivate" type="error" style="margin-bottom: 12px">
          Phiếu giảm giá đã hết hạn. Chọn ngày kết thúc mới (phải sau hôm nay) để gia hạn lại phiếu.
        </n-alert>
        <n-alert v-if="isHetHan && canReactivate" type="success" style="margin-bottom: 12px">
          Ngày kết thúc mới hợp lệ. Nhấn <strong>Cập nhật</strong> để gia hạn phiếu.
        </n-alert>
        <n-alert v-if="isHetLuot" type="warning" style="margin-bottom: 12px">
          Phiếu đã hết lượt sử dụng. Tăng <strong>số lượng sử dụng</strong> để thêm lượt cho phiếu.
        </n-alert>
        <n-alert v-else-if="isDangChay" type="warning" style="margin-bottom: 12px">
          Phiếu đang được áp dụng. Không thể thay đổi hình thức giảm, giá trị giảm, hóa đơn tối
          thiểu, loại phiếu và ngày bắt đầu.
        </n-alert>
        <n-alert v-else-if="originalDoiTuong === 'CA_NHAN'" type="info" style="margin-bottom: 12px">
          Phiếu cá nhân không thể chuyển sang công khai. Bạn chỉ có thể thêm hoặc bỏ chọn khách
          hàng.
        </n-alert>
      </n-form>
    </n-card>

    <!-- PANEL CHỌN KHÁCH HÀNG -->
    <n-card
      v-if="formValue.doiTuongApDung === 'CA_NHAN'"
      :bordered="true"
      :content-style="{ padding: 0 }"
    >
      <template #header>
        <n-flex justify="space-between" align="center" style="flex-wrap: wrap; gap: 8px">
          <div>
            <div style="font-weight: 600; font-size: 15px">Danh sách khách hàng nhận phiếu</div>
            <div style="font-size: 13px; color: #888; margin-top: 2px">
              Đã chọn: <strong>{{ selectedKhachHang.length }}</strong> khách hàng
            </div>
          </div>
          <n-flex align="center" :size="8">
            <n-input
              v-model:value="searchKhachHang"
              placeholder="Tìm theo mã / tên / SĐT / email..."
              clearable
              style="width: 220px"
            />
            <n-select
              v-model:value="filterType"
              :options="[
                { label: 'Theo tháng đặt', value: 'thang' },
                { label: 'Theo năm đặt', value: 'nam' },
              ]"
              style="width: 140px"
            />
            <n-select
              v-if="filterType === 'thang'"
              v-model:value="filterMonth"
              :options="thangOptions"
              placeholder="Tháng"
              clearable
              style="width: 110px"
            />
            <n-select
              v-model:value="filterYear"
              :options="namOptions"
              placeholder="Năm"
              clearable
              style="width: 100px"
            />
            <n-button color="#b08d57" ghost @click="handleChonTatCa">Chọn tất cả</n-button>
          </n-flex>
        </n-flex>
      </template>
      <n-data-table
        :columns="khachHangColumns"
        :data="khachHangFiltered"
        :loading="khachHangLoading"
        :row-key="(row: KhachHang) => String(row.id)"
        v-model:checked-row-keys="selectedKhachHang"
        keep-selection
        size="small"
        :bordered="false"
        :max-height="320"
        :scroll-x="1000"
      />
      <n-flex justify="end" style="padding: 12px 16px; border-top: 1px solid #f0f0f0">
        <n-pagination
          v-model:page="khachHangPage"
          :page-size="khachHangPageSize"
          :item-count="khachHangTotal"
          show-size-picker
          :page-sizes="[10, 20, 50]"
          @update:page="fetchKhachHang"
          @update:page-size="
            (size: number) => {
              khachHangPageSize = size
              khachHangPage = 1
              fetchKhachHang()
            }
          "
        />
      </n-flex>
    </n-card>

    <n-space justify="end">
      <n-button @click="handleCancel">Quay lại</n-button>
      <n-button
        v-if="!isHetHan || canReactivate || isHetLuot"
        class="shift-guard-mutate"
        color="#b08d57"
        :disabled="isSubmitting"
        :loading="isSubmitting"
        @click="handleSubmit"
      >{{ isHetHan ? 'Gia hạn phiếu' : isHetLuot ? 'Thêm lượt' : 'Cập nhật' }}</n-button>
    </n-space>
  </div>
</template>
