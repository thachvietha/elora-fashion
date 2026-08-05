<script setup lang="ts">
import { h, onMounted, ref, reactive, watch, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useBoolean } from '@/hooks'
import dayjs from 'dayjs'

import {
  addKhachHang,
  fetchTinhThanhPho,
  fetchPhuongXaQuanHuyen,
  addDiaChiKhachHang,
  DiaChiResponse,
  updateDiaChiKhachHang,
  changeStatusDiaChiKhachHang,
  updateKhachHang,
  getDetailCustomers,
  LichSuKhachHangResponse,
  getAllLichSuCustomers,
  uploadImage,
} from '@/service/api/admin/khachhang'
import { AddThree, Avatar, EditTwo, Close } from '@icon-park/vue-next'
import { Star, StarOutline, ArrowBackOutline } from '@vicons/ionicons5'
import type { DataTableColumns, FormInst, FormRules } from 'naive-ui'
import {
  NRadio,
  NSwitch,
  NButton,
  NInput,
  NSelect,
  NTag,
  NTooltip,
  NIcon,
  NPagination,
} from 'naive-ui'
import TableModalDiaChi from '@/views/admin/khachhang/components/modal/TableModalDiaChi.vue'
import { useRoute } from 'vue-router'

const router = useRouter()
const formRef = ref<FormInst | null>(null)
const route = useRoute()
const customerId = computed(() => route.params.id as string | undefined)
const isUploading = ref(false)
const isDetail = computed(() => route.name === 'detailKhachHang')
const isEdit = computed(() => route.name === 'updateKhachHang')
const activeTab = ref('address')

const showModal = ref(false)
const pendingOpen = ref(false)
const editData = ref<CustomerAddress | null>(null)

const historyPage = ref(1)
const historyPageSize = ref(5)
const historyTotalItems = ref(0)
const historyList = ref<LichSuKhachHangResponse[]>([])

interface Customer {
  id: string
  hoVaTen?: string
  soDienThoai?: string
  ngaySinh?: number | null
  gioiTinh?: string | null
  email?: string
  anhKhachHang?: string
}
interface CustomerAddress {
  id: string
  diaChiChiTiet?: string
  diaChiMacDinh?: boolean
  maTinhThanh?: string | null
  tinhThanh?: string
  maPhuongXa?: string | null
  phuongXa?: string
  khachHangId?: string
  trangThai?: number
  orderNumber?: number
}

const defaultCustomer: Customer = {
  id: '',
  hoVaTen: '',
  soDienThoai: '',
  ngaySinh: null,
  gioiTinh: null,
  email: '',
  anhKhachHang: '',
}

const defaultCustomerAddress: CustomerAddress = {
  id: '',
  diaChiChiTiet: '',
  diaChiMacDinh: false,
  maTinhThanh: null,
  tinhThanh: '',
  maPhuongXa: null,
  phuongXa: '',
  khachHangId: '',
}

const initialModel = {
  keyWord: '',
  trangThai: null,
}

const historyLoading = ref(false)
const model = reactive({ ...initialModel })
const formModel = ref<Customer>({ ...defaultCustomer })
const showAddressForm = ref(false)

const selectedFile = ref<File | null>(null)

const addressForms = ref<CustomerAddress[]>([])
const phuongOptionsMap = ref<Record<number, any[]>>({})

const isLoading = ref(false)
const { setTrue: startLoading, setFalse: endLoading } = useBoolean(false)
const tinhThanhPhoOptions = ref<any[]>([])
const totalItems = ref(0)
const currentPage = ref(1)
const pageSize = ref(5)
const gioiTinhToOptions = [
  { label: 'Nam', value: 'NAM' },
  { label: 'Nữ', value: 'NU' },
]
const addressList = ref<CustomerAddress[]>([])
const isEditAddress = ref(false)
const editingAddress = ref<DiaChiResponse | null>(null)
const regexPhone = /^(0[3|5|7|8|9])[0-9]{8}$/
const regexEmail = /^[a-zA-Z0-9._%+-]+@gmail\.com$/
const removeAvatarFlag = ref(false)
const showConfirmModal = ref(false)

onMounted(() => {
  loadTinhThanhPho()
})

async function loadTinhThanhPho() {
  const res = await fetchTinhThanhPho()
  tinhThanhPhoOptions.value = res.map((p) => ({
    label: p.name,
    value: String(p.code),
  }))
}

async function loadPhuongForIndex(index: number, maTinhThanh: string) {
  addressForms.value[index].maPhuongXa = null
  phuongOptionsMap.value[index] = []
  if (!maTinhThanh) return
  const res = await fetchPhuongXaQuanHuyen(maTinhThanh)
  phuongOptionsMap.value[index] = res.map((p) => ({
    label: p.name,
    value: String(p.code),
  }))
}

function handleSubmit() {
  // Chặn sớm ở đây (trước khi mở modal xác nhận) để user không phải xác nhận xong
  // mới bị báo thiếu địa chỉ.
  if (!isEdit.value && addressList.value.length === 0) {
    window.$message.warning('Vui lòng thêm ít nhất 1 địa chỉ cho khách hàng')
    return
  }
  showConfirmModal.value = true
}

// Validate tuổi từ 13 đến 85
const validateAge = (timestamp: number | null) => {
  if (!timestamp) return true
  const birthDate = new Date(timestamp)
  const today = new Date()
  let age = today.getFullYear() - birthDate.getFullYear()
  const monthDiff = today.getMonth() - birthDate.getMonth()
  if (monthDiff < 0 || (monthDiff === 0 && today.getDate() < birthDate.getDate())) {
    age--
  }
  return age >= 13 && age <= 85
}

async function submitForm() {
  showConfirmModal.value = false
  try {
    await formRef.value?.validate()
  } catch {
    return
  }

  // Kiểm tra tuổi trước khi submit
  if (formModel.value.ngaySinh && !validateAge(formModel.value.ngaySinh)) {
    window.$message.error('Khách hàng phải từ đủ 13 tuổi đến 85 tuổi')
    return
  }

  // Bắt buộc phải có ít nhất 1 địa chỉ khi THÊM MỚI khách hàng.
  // Giữ lại check này ở đây (ngoài handleSubmit) làm lớp phòng thủ thứ 2,
  // phòng trường hợp addressList thay đổi giữa lúc mở modal xác nhận và lúc bấm "Đồng ý".
  if (!isEdit.value && addressList.value.length === 0) {
    window.$message.warning('Vui lòng thêm ít nhất 1 địa chỉ cho khách hàng')
    return
  }

  try {
    isLoading.value = true
    const payload = {
      hoVaTen: formModel.value.hoVaTen || '',
      gioiTinh: formModel.value.gioiTinh || '',
      ngaySinh: dayjs(formModel.value.ngaySinh).format('YYYY-MM-DD'),
      soDienThoai: formModel.value.soDienThoai || '',
      email: formModel.value.email || '',
      anhKhachHang: formModel.value.anhKhachHang || '',
      removeAvatar: removeAvatarFlag.value,
      diaChiIds: addressList.value.map((a) => a.id).filter(Boolean),
    }

    if (isEdit.value && customerId.value) {
      await updateKhachHang(payload, customerId.value)
      window.$message.success('Cập nhật khách hàng thành công')
    } else {
      await addKhachHang(payload)
      window.$message.success('Thêm khách hàng thành công')
    }
    router.back()
  } catch (err: any) {
    window.$message.error(err.message || 'Lỗi xử lý khách hàng')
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
    formModel.value.anhKhachHang = URL.createObjectURL(file)
    const url = await uploadImage(file)
    formModel.value.anhKhachHang = url
    selectedFile.value = null
    removeAvatarFlag.value = false
  } catch (error) {
    window.$message.error('Upload ảnh thất bại')
  } finally {
    isUploading.value = false
  }
}

function removeAvatar() {
  formModel.value.anhKhachHang = ''
  selectedFile.value = null
  removeAvatarFlag.value = true
}

function openAddressForm() {
  addressForms.value = [{ ...defaultCustomerAddress, diaChiMacDinh: true }]
  phuongOptionsMap.value = {}
  showAddressForm.value = true
}

function addMoreAddressForm() {
  addressForms.value.push({ ...defaultCustomerAddress, diaChiMacDinh: false })
}

function removeAddressForm(index: number) {
  const wasDefault = addressForms.value[index].diaChiMacDinh
  addressForms.value.splice(index, 1)
  if (wasDefault && addressForms.value.length > 0) {
    addressForms.value[0].diaChiMacDinh = true
  }
  const newMap: Record<number, any[]> = {}
  Object.keys(phuongOptionsMap.value).forEach((k) => {
    const ki = Number(k)
    if (ki < index) newMap[ki] = phuongOptionsMap.value[ki]
    else if (ki > index) newMap[ki - 1] = phuongOptionsMap.value[ki]
  })
  phuongOptionsMap.value = newMap
  if (addressForms.value.length === 0) {
    showAddressForm.value = false
  }
}

function closeAddressForm() {
  showAddressForm.value = false
  addressForms.value = []
  phuongOptionsMap.value = {}
}

// FIX: trước đây nếu địa chỉ đang bấm là mặc định DUY NHẤT (không có địa chỉ nào khác
// đang mặc định), hàm sẽ toggle (bật/tắt) được luôn -> cho phép tắt mặc định của chính nó,
// dẫn tới 0 địa chỉ mặc định. Giờ chỉ cho BẬT trong trường hợp đó, không cho TẮT.
function handleSetMacDinh(index: number) {
  const hasOtherDefault = addressForms.value.some((f, i) => i !== index && f.diaChiMacDinh)

  if (!hasOtherDefault) {
    if (addressForms.value[index].diaChiMacDinh) {
      // Đây là địa chỉ mặc định duy nhất -> không cho tắt
      window.$message.warning('Phải có ít nhất 1 địa chỉ mặc định')
      return
    }
    addressForms.value[index].diaChiMacDinh = true
    return
  }

  if (addressForms.value[index].diaChiMacDinh) {
    addressForms.value[index].diaChiMacDinh = false
    return
  }

  addressForms.value.forEach((f) => (f.diaChiMacDinh = false))
  addressForms.value[index].diaChiMacDinh = true
}

function removeVietnamese(str: string) {
  return str.normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase()
}

function filterVN(pattern: string, option: any) {
  return removeVietnamese(option.label).includes(removeVietnamese(pattern))
}

async function fetchDiaChiCustomers(page = 1) {
  if (!customerId.value) return
  startLoading()
  try {
    const params: any = { page, size: pageSize.value }
    if (model.keyWord) params.keyWord = model.keyWord
    if (model.trangThai) params.trangThai = model.trangThai

    const data = await getDetailCustomers(customerId.value, params)

    addressList.value = data.diaChiList?.content || []
    totalItems.value = data.diaChiList?.totalElements || 0
    currentPage.value = page
    pageSize.value = data.diaChiList?.size || 5
  } catch (error) {
    window.$message.error('Không thể tải danh sách địa chỉ')
    addressList.value = []
  } finally {
    endLoading()
  }
}

async function saveAddress() {
  const invalidChars = /[#@!$%^&*(){}\[\]<>?|\\=+"'`~;]/

  for (let i = 0; i < addressForms.value.length; i++) {
    const form = addressForms.value[i]
    const label = `Địa chỉ ${i + 1}`

    if (!form.maTinhThanh) {
      window.$message.warning(`${label}: Vui lòng chọn tỉnh/thành`)
      return
    }
    if (!form.maPhuongXa) {
      window.$message.warning(`${label}: Vui lòng chọn phường/xã`)
      return
    }
    if (!form.diaChiChiTiet?.trim()) {
      window.$message.warning(`${label}: Vui lòng nhập địa chỉ chi tiết`)
      return
    }
    const trimmed = form.diaChiChiTiet.trim()
    if (trimmed.length <= 2) {
      window.$message.warning(`${label}: Địa chỉ phải có hơn 2 ký tự`)
      return
    }
    if (trimmed.length >= 70) {
      window.$message.warning(`${label}: Địa chỉ không được vượt quá 70 ký tự`)
      return
    }
    if (invalidChars.test(trimmed)) {
      window.$message.warning(`${label}: Địa chỉ không được chứa ký tự đặc biệt`)
      return
    }
  }

  // Bảo vệ thêm: trong toàn bộ các form đang thêm, phải có đúng 1 địa chỉ mặc định.
  const soMacDinh = addressForms.value.filter((f) => f.diaChiMacDinh).length
  if (soMacDinh === 0) {
    window.$message.warning('Vui lòng chọn 1 địa chỉ mặc định')
    return
  }

  try {
    const newAddresses: CustomerAddress[] = []

    for (let i = 0; i < addressForms.value.length; i++) {
      const form = addressForms.value[i]
      const tinhLabel = tinhThanhPhoOptions.value.find((t) => t.value === form.maTinhThanh)?.label || ''
      const phuongLabel = (phuongOptionsMap.value[i] || []).find((p: any) => p.value === form.maPhuongXa)?.label || ''
      const payload = {
        maTinhThanh: form.maTinhThanh,
        tinhThanh: tinhLabel,
        maPhuongXa: form.maPhuongXa,
        phuongXa: phuongLabel,
        diaChiChiTiet: form.diaChiChiTiet?.trim(),
        diaChiMacDinh: form.diaChiMacDinh,
        khachHangId: customerId.value || '',
      }
      const res = await addDiaChiKhachHang(payload as any)

      const savedId: string = (res as any)?.data || ''

      newAddresses.push({
        id: savedId,
        diaChiChiTiet: form.diaChiChiTiet?.trim(),
        diaChiMacDinh: form.diaChiMacDinh,
        maTinhThanh: form.maTinhThanh,
        tinhThanh: tinhLabel,
        maPhuongXa: form.maPhuongXa,
        phuongXa: phuongLabel,
        trangThai: 0,
        orderNumber: addressList.value.length + i + 1,
      })
    }

    window.$message.success(`Thêm ${addressForms.value.length} địa chỉ thành công`)
    closeAddressForm()

    if (customerId.value) {
      await fetchDiaChiCustomers(currentPage.value)
    } else {
      addressList.value = [...addressList.value, ...newAddresses]
      totalItems.value = addressList.value.length
    }
  } catch (err: any) {
    const msg = err?.response?.data?.message || err?.message || 'Lỗi khi thêm địa chỉ'
    window.$message.error(msg)
  }
}

function changePage(page: number) {
  fetchDiaChiCustomers(page)
}

const deleteAddress = (row: DiaChiResponse) => {
  window.$dialog.warning({
    title: 'Xác nhận thay đổi trạng thái',
    content: 'Bạn chắc chắn muốn thay đổi trạng thái địa chỉ này?',
    positiveText: 'Xác nhận',
    negativeText: 'Hủy',
    positiveButtonProps: { style: 'background-color:#A88148;color:#fff;border:none;' },
    negativeButtonProps: { style: 'border:1.5px solid #A88148;color:#A88148;background:#fff;' },
    onPositiveClick: async () => {
      await changeStatusDiaChiKhachHang(row.id)
      window.$message.success('Địa chỉ đã được cập nhật trạng thái')
      if (isEdit.value && customerId.value) {
        const params: any = { page: currentPage.value, size: pageSize.value }
        if (model.keyWord) params.keyWord = model.keyWord
        if (model.trangThai) params.trangThai = model.trangThai
        const data = await getDetailCustomers(customerId.value, params)
        addressList.value = data.diaChiList.content || []
      } else {
        await fetchDiaChiCustomers(currentPage.value)
      }
    },
  })
}

const rules: FormRules = {
  hoVaTen: [
    { required: true, message: 'Vui lòng nhập họ tên', trigger: ['blur', 'input'] },
    {
      validator: (_: unknown, value: string) => {
        if (!value) return true
        const trimmed = value.trim()
        if (!trimmed) return new Error('Họ tên không được để trống')
        if (trimmed.length <= 2) return new Error('Họ tên phải có hơn 2 ký tự')
        if (trimmed.length >= 50) return new Error('Họ tên không được đạt 50 ký tự trở lên')
        if (/[^a-zA-ZÀ-ỹ\s]/.test(trimmed)) return new Error('Họ tên không được chứa số hoặc ký tự đặc biệt')
        return true
      },
      trigger: ['blur', 'input'],
    },
  ],
  soDienThoai: [
    { required: true, message: 'Vui lòng nhập số điện thoại', trigger: ['blur', 'input'] },
    {
      validator: (_: unknown, value: string) => {
        if (!value) return true
        const trimmed = value.trim()
        if (/[^0-9]/.test(trimmed)) return new Error('Số điện thoại phải là số')
        if (trimmed.length !== 10) return new Error('Số điện thoại phải đúng 10 chữ số')
        if (!regexPhone.test(trimmed)) return new Error('Số điện thoại không hợp lệ (phải bắt đầu bằng 03, 05, 07, 08, 09)')
        return true
      },
      trigger: ['blur', 'input'],
    },
  ],
  email: [
    { required: true, message: 'Vui lòng nhập email', trigger: ['blur', 'input'] },
    {
      validator: (_: unknown, value: string) => {
        if (!value) return true
        const trimmed = value.trim()
        if (trimmed.length > 100) return new Error('Email không được vượt quá 100 ký tự')
        if (/\s/.test(trimmed)) return new Error('Email không được chứa khoảng trắng')
        if (!regexEmail.test(trimmed)) return new Error('Email không hợp lệ, phải là địa chỉ @gmail.com')
        return true
      },
      trigger: ['blur', 'input'],
    },
  ],
  gioiTinh: [{ required: true, message: 'Vui lòng chọn giới tính', trigger: 'change' }],
  ngaySinh: [
    { required: true, type: 'number', message: 'Vui lòng chọn ngày sinh', trigger: ['blur', 'change'] },
    {
      validator: (_: unknown, value: number) => {
        if (!value) return true
        const now = new Date()
        const today = new Date(now.getFullYear(), now.getMonth(), now.getDate()).getTime()
        const birthDate = new Date(value)
        const birthDay = new Date(birthDate.getFullYear(), birthDate.getMonth(), birthDate.getDate()).getTime()
        if (birthDay > today) return new Error('Ngày sinh không được là ngày trong tương lai')
        if (birthDay === today) return new Error('Ngày sinh không được là ngày hôm nay')
        if (!validateAge(value)) return new Error('Khách hàng phải từ đủ 13 tuổi đến 85 tuổi')
        return true
      },
      trigger: ['blur', 'change'],
    },
  ],
}

const addressColumns: DataTableColumns<DiaChiResponse> = [
  {
    title: 'STT',
    key: 'orderNumber',
    align: 'center',
    width: 60,
    render: (row) => row.orderNumber,
  },
  {
    title: 'Địa chỉ',
    key: 'fullAddress',
    align: 'center',
    render: (row) => `${row.diaChiChiTiet}, ${row.phuongXa}, ${row.tinhThanh}`,
  },
  {
    title: 'Mặc định',
    key: 'diaChiMacDinh',
    align: 'center',
    width: 100,
    render(row: DiaChiResponse) {
      return h(
        NIcon,
        { size: 22, color: row.diaChiMacDinh ? '#f5b301' : '#ccc' },
        { default: () => h(row.diaChiMacDinh ? Star : StarOutline) }
      )
    },
  },
  {
    title: 'Trạng thái',
    align: 'center',
    key: 'status',
    width: 130,
    render: (row) => {
      const statusMap: Record<string, { label: string; type: 'success' | 'error' }> = {
        '0': { label: 'Hoạt động', type: 'success' },
        '1': { label: 'Ngưng hoạt động', type: 'error' },
      }
      const status = statusMap[row.trangThai] || { label: '-', type: 'info' }
      return h(NTag, { type: status.type, size: 'medium', round: true }, { default: () => status.label })
    },
  },
  {
    title: 'Hành động',
    key: 'actions',
    align: 'center',
    width: 120,
    render(row: DiaChiResponse) {
      return h('div', { style: 'display:flex;align-items:center;justify-content:center;gap:12px;' }, [
        h(NTooltip, { trigger: 'hover', themeOverrides: { color: '#A88148', textColor: '#fff' } }, {
          default: () => 'Sửa địa chỉ',
          trigger: () =>
            h(NButton, {
              size: 'small',
              style: 'background:#f5ecd9;padding:6px 10px;border:none;',
              onClick: () => openEdit(row),
            }, () => h(EditTwo, { theme: 'outline', size: 18, fill: '#A88148' })),
        }),
        h(NTooltip, { trigger: 'hover', themeOverrides: { color: '#A88148', textColor: '#fff' } }, {
          default: () => 'Thay đổi trạng thái',
          trigger: () =>
            h(NSwitch, {
              size: 'small',
              value: row.trangThai === 0,
              onUpdateValue: () => deleteAddress(row),
              themeOverrides: {
                railColorActive: '#A88148',
              },
            }),
        }),
      ])
    },
  },
]

const addressColumnsDetail: DataTableColumns<DiaChiResponse> = [
  {
    title: 'STT',
    key: 'orderNumber',
    align: 'center',
    width: 60,
    render: (row) => row.orderNumber,
  },
  {
    title: 'Địa chỉ',
    key: 'fullAddress',
    align: 'center',
    render: (row) => `${row.diaChiChiTiet}, ${row.phuongXa}, ${row.tinhThanh}`,
  },
  {
    title: 'Mặc định',
    key: 'diaChiMacDinh',
    align: 'center',
    width: 100,
    render(row: DiaChiResponse) {
      return h(
        NIcon,
        { size: 22, color: row.diaChiMacDinh ? '#f5b301' : '#ccc' },
        { default: () => h(row.diaChiMacDinh ? Star : StarOutline) }
      )
    },
  },
  {
    title: 'Trạng thái',
    align: 'center',
    key: 'status',
    width: 130,
    render: (row) => {
      const statusMap: Record<string, { label: string; type: 'success' | 'error' }> = {
        '0': { label: 'Hoạt động', type: 'success' },
        '1': { label: 'Ngưng hoạt động', type: 'error' },
      }
      const status = statusMap[row.trangThai] || { label: '-', type: 'info' }
      return h(NTag, { type: status.type, size: 'medium', round: true }, { default: () => status.label })
    },
  },
]

function formatVND(value: number) {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value || 0)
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

const isAddressColumns = computed(() => (isDetail.value ? addressColumnsDetail : addressColumns))

const lichSuColumns: DataTableColumns<LichSuKhachHangResponse> = [
  {
    title: 'STT',
    key: 'orderNumber',
    align: 'center',
    width: 60,
    render: (row) => row.orderNumber,
  },
  {
    title: 'Mã hóa đơn',
    key: 'maHoaDon',
    align: 'center',
    width: 120,
  },
  {
    title: 'Loại hóa đơn',
    key: 'loaiHoaDon',
    align: 'center',
    width: 120,
    render: (row) => {
      const typeMap: Record<string, { label: string; type: 'success' | 'warning' | 'info' }> = {
        TAI_QUAY: { label: 'Tại quầy', type: 'success' },
        TRUC_TUYEN: { label: 'Trực tuyến', type: 'info' },
        GIAO_HANG: { label: 'Giao hàng', type: 'warning' },
      }
      const type = typeMap[row.loaiHoaDon] || { label: '-', type: 'info' }
      return h(NTag, { type: type.type, size: 'medium', round: true }, { default: () => type.label })
    },
  },
  {
    title: 'Thành tiền',
    key: 'thanhTien',
    align: 'center',
    width: 150,
    render: (row) => h('span', { style: 'font-weight:600;color:#A88148;' }, formatVND(row.thanhTien)),
  },
  {
    title: 'Trạng thái hóa đơn',
    align: 'center',
    key: 'trangThaiHoaDon',
    width: 140,
    render: (row) => {
      const statusMap: Record<string, { label: string; type: 'success' | 'error' | 'warning' | 'info' | 'default' }> = {
        TAO_MOI: { label: 'Tạo mới', type: 'default' },
        CHO_XAC_NHAN: { label: 'Chờ xác nhận', type: 'warning' },
        DA_XAC_NHAN: { label: 'Đã xác nhận', type: 'info' },
        CHO_GIAO_HANG: { label: 'Chờ giao hàng', type: 'warning' },
        DANG_GIAO_HANG: { label: 'Đang giao hàng', type: 'info' },
        DA_GIAO_HANG: { label: 'Đã giao hàng', type: 'success' },
        DA_HOAN_THANH: { label: 'Đã hoàn thành', type: 'success' },
        DA_HUY: { label: 'Đã hủy', type: 'error' },
      }
      const status = statusMap[row.trangThaiHoaDon] || { label: row.trangThaiHoaDon || '-', type: 'default' }
      return h(NTag, {
        type: status.type,
        round: true,
        bordered: false,
        size: 'medium',
        style: 500,
      }, { default: () => status.label })
    },
  },
  {
    title: 'Ngày xuất hóa đơn',
    key: 'ngayXuatHoaDon',
    align: 'center',
    width: 180,
    render: (row) => formatDateTime(row.ngayXuatHoaDon),
  },
]

onMounted(() => {
  fetchDiaChiCustomers()
})

function openEdit(row: DiaChiResponse) {
  isEditAddress.value = true
  editingAddress.value = row
  editData.value = {
    id: row.id,
    diaChiChiTiet: row.diaChiChiTiet,
    diaChiMacDinh: row.diaChiMacDinh,
    maTinhThanh: String(row.maTinhThanh),
    tinhThanh: row.tinhThanh,
    maPhuongXa: String(row.maPhuongXa),
    phuongXa: row.phuongXa,
  }
  pendingOpen.value = true
}

function handleChildReady() {
  if (pendingOpen.value) {
    showModal.value = true
    pendingOpen.value = false
  }
}

function openAddressForm2() {
  isEditAddress.value = false
  editingAddress.value = null
  editData.value = { ...defaultCustomerAddress }
  pendingOpen.value = true
}

async function saveAddress2(data: CustomerAddress) {
  const payload = { ...data, khachHangId: customerId.value }
  const currentId = editingAddress.value?.id
  try {
    if (currentId) {
      await updateDiaChiKhachHang(payload, currentId)
      window.$message.success('Cập nhật địa chỉ thành công')
    } else {
      const res = await addDiaChiKhachHang(payload as any)
      const savedId: string = (res as any)?.data || ''
      window.$message.success('Thêm địa chỉ thành công')
      showModal.value = false
      if (isEdit.value && customerId.value) {
        const params: any = { page: currentPage.value, size: pageSize.value }
        if (model.keyWord) params.keyWord = model.keyWord
        if (model.trangThai) params.trangThai = model.trangThai
        const data = await getDetailCustomers(customerId.value, params)
        addressList.value = data.diaChiList.content || []
      } else if (customerId.value) {
        await fetchDiaChiCustomers(currentPage.value)
      } else {
        // Khách hàng MỚI (chưa có id): địa chỉ giữ trong bộ nhớ, append vào
        // addressList để hiện ngay trên giao diện (fetchDiaChiCustomers sẽ
        // return sớm vì chưa có customerId).
        addressList.value.push({
          id: savedId,
          diaChiChiTiet: data.diaChiChiTiet,
          diaChiMacDinh: data.diaChiMacDinh,
          maTinhThanh: data.maTinhThanh,
          tinhThanh: data.tinhThanh,
          maPhuongXa: data.maPhuongXa,
          phuongXa: data.phuongXa,
          trangThai: 0,
          orderNumber: addressList.value.length + 1,
        })
        totalItems.value = addressList.value.length
      }
      return
    }
    showModal.value = false
    if (isEdit.value && customerId.value) {
      const params: any = { page: currentPage.value, size: pageSize.value }
      if (model.keyWord) params.keyWord = model.keyWord
      if (model.trangThai) params.trangThai = model.trangThai
      const data = await getDetailCustomers(customerId.value, params)
      addressList.value = data.diaChiList.content || []
    } else if (customerId.value) {
      await fetchDiaChiCustomers(currentPage.value)
    } else {
      // Cập nhật địa chỉ của khách hàng MỚI trong bộ nhớ
      const idx = addressList.value.findIndex((a) => a.id === currentId)
      if (idx >= 0) {
        addressList.value[idx] = {
          ...addressList.value[idx],
          ...data,
          diaChiChiTiet: data.diaChiChiTiet,
          maTinhThanh: data.maTinhThanh,
          tinhThanh: data.tinhThanh,
          maPhuongXa: data.maPhuongXa,
          phuongXa: data.phuongXa,
          diaChiMacDinh: data.diaChiMacDinh,
        }
      }
      totalItems.value = addressList.value.length
    }
  } catch (err: any) {
    const msg = err?.response?.data?.message || err?.message || 'Có lỗi xảy ra khi lưu địa chỉ'
    window.$message.error(msg)
  }
}

const disableFutureDate = (ts: number) => ts > Date.now()

watch(
  () => route.params.id,
  async (newId) => {
    if (newId) {
      try {
        const params: any = { page: currentPage.value, size: pageSize.value }
        if (model.keyWord) params.keyWord = model.keyWord
        if (model.trangThai) params.trangThai = model.trangThai
        const data = await getDetailCustomers(newId as string, params)
        formModel.value = { ...formModel.value, ...data }
        addressList.value = data.diaChiList?.content || []
        totalItems.value = data.diaChiList?.totalElements || 0
        currentPage.value = (data.diaChiList?.number || 0) + 1
        pageSize.value = data.diaChiList?.size || 10
        if (data.ngaySinh) {
          formModel.value.ngaySinh = dayjs(data.ngaySinh).valueOf()
        }
        if (isDetail.value) {
          fetchHistory(1)
        }
      } catch (err) {
        window.$message.error('Không thể tải thông tin khách hàng')
      }
    } else {
      formModel.value = { ...defaultCustomer }
      addressList.value = []
      totalItems.value = 0
      currentPage.value = 1
    }
  },
  { immediate: true }
)

async function fetchHistory(page = 1) {
  if (!customerId.value) return
  historyLoading.value = true
  try {
    const params = { page: page - 1, size: historyPageSize.value }
    const res = await getAllLichSuCustomers(params, customerId.value)
    historyList.value = res.items
    historyTotalItems.value = res.totalItems
    historyPage.value = page
  } catch (error: any) {
    window.$message.error(error?.response?.data?.message || 'Không thể tải lịch sử giao dịch')
  } finally {
    historyLoading.value = false
  }
}

watch(activeTab, (tab) => {
  if (tab === 'history') fetchHistory(1)
})
</script>

<template>
  <div>
    <!-- Modal confirm -->
    <n-modal v-model:show="showConfirmModal" preset="dialog" :title="isEdit ? 'Xác nhận cập nhật' : 'Xác nhận thêm mới'">
      <template #default>
        Bạn có chắc muốn {{ isEdit ? 'cập nhật' : 'thêm mới' }} khách hàng này không?
      </template>
      <template #action>
        <NButton style="border:1.5px solid #A88148;color:#A88148;background:#fff;" @click="showConfirmModal = false">
          Hủy
        </NButton>
        <NButton style="background-color:#A88148;color:#fff;border:none;" :loading="isLoading" @click="submitForm">
          Đồng ý
        </NButton>
      </template>
    </n-modal>

    <TableModalDiaChi
      v-model:show="showModal"
      :modelValue="editData"
      :isEdit="isEditAddress"
      @ready="handleChildReady"
      @save="saveAddress2"
    />

    <div class="page-wrapper">
      <!-- Header -->
      <div class="page-header flex items-center gap-3">
        <div
          class="w-8 h-8 rounded-full bg-gray-200 flex items-center justify-center text-gray-700 cursor-pointer hover:bg-gray-300 transition-colors"
          @click="router.back()"
        >
          <n-icon size="18">
            <ArrowBackOutline />
          </n-icon>
        </div>
        <span class="title m-0">
          {{ isDetail ? 'Chi tiết khách hàng' : isEdit ? 'Cập nhật khách hàng' : 'Thêm khách hàng' }}
        </span>
      </div>

      <!-- Thông tin chung -->
      <n-card title="Thông tin chung" class="card">
        <n-form ref="formRef" :model="formModel" :rules="rules" label-placement="top">
          <n-grid :cols="24" :x-gap="24">
            <n-gi :span="6" class="avatar-box">
              <div class="avatar-wrapper">
                <div class="avatar-image-wrapper">
                  <div class="avatar-circle">
                    <n-spin :show="isUploading">
                      <img v-if="formModel.anhKhachHang" :src="formModel.anhKhachHang" class="avatar-img" :style="{ opacity: isUploading ? 0.5 : 1 }" />
                      <span v-else><n-icon size="30"><Avatar theme="multi-color" /></n-icon></span>
                    </n-spin>
                  </div>
                  <div v-if="formModel.anhKhachHang && !isDetail && !isUploading" class="avatar-remove" @click="removeAvatar">✕</div>
                </div>
                <NButton
                  v-if="!isDetail"
                  size="small"
                  :disabled="isUploading"
                  style="margin-top:12px;background-color:#A88148;color:#fff;border:none;"
                  @click="chooseAvatar"
                >
                  Chọn ảnh
                </NButton>
                <input ref="fileInputRef" type="file" accept="image/*" hidden @change="handleAvatarChange" />
                <div class="hint">Max 5MB</div>
              </div>
            </n-gi>

            <n-gi :span="18">
              <n-grid :cols="2" :x-gap="16" :y-gap="12">
                <n-gi>
                  <n-form-item label="Họ và tên" path="hoVaTen">
                    <n-input v-model:value="formModel.hoVaTen" placeholder="Nhập họ tên đầy đủ" :readonly="isDetail" />
                  </n-form-item>
                </n-gi>
                <n-gi>
                  <n-form-item label="Số điện thoại" path="soDienThoai">
                    <n-input v-model:value="formModel.soDienThoai" placeholder="Nhập số điện thoại" :readonly="isDetail" />
                  </n-form-item>
                </n-gi>
                <n-gi>
                  <n-form-item label="Email" path="email">
                    <n-input v-model:value="formModel.email" placeholder="Nhập địa chỉ email" :readonly="isDetail" />
                  </n-form-item>
                </n-gi>
                <n-gi>
                  <n-form-item label="Ngày sinh" path="ngaySinh">
                    <n-date-picker
                      v-model:value="formModel.ngaySinh"
                      style="width:100%"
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
                <n-gi :span="2">
                  <n-form-item label="Giới tính" path="gioiTinh">
                    <n-radio-group v-model:value="formModel.gioiTinh" :style="isDetail ? 'pointer-events:none' : ''">
                      <n-radio v-for="item in gioiTinhToOptions" :key="item.value" :value="item.value" :theme-overrides="{ radioColorActive: '#A88148', dotColorActive: '#A88148' }">
                        {{ item.label }}
                      </n-radio>
                    </n-radio-group>
                  </n-form-item>
                </n-gi>
              </n-grid>
            </n-gi>
          </n-grid>
        </n-form>
      </n-card>

      <!-- Card địa chỉ / lịch sử -->
      <n-card class="card">

        <n-tabs v-if="isDetail" v-model:value="activeTab" type="line" animated>
          <!-- Tab Địa chỉ -->
          <n-tab-pane name="address">
            <template #tab>
              <div class="tab-label">Địa chỉ</div>
            </template>
            <div class="address-box">
              <div v-if="addressList.length === 0" class="add-address-center">
                <NButton dashed style="border:1px dashed #A88148;color:#A88148;" @click="openAddressForm2">
                  Thêm địa chỉ mới
                </NButton>
              </div>
              <div class="block-title">Danh sách địa chỉ</div>
              <n-data-table
                v-if="addressList.length && !showAddressForm"
                :columns="isAddressColumns"
                :data="addressList"
                bordered
                striped
                size="small"
              />
              <div v-if="addressList.length && !showAddressForm" class="pagination-row" style="margin-top:12px;">
                <span style="font-size:13px;color:#6b7280;">Tổng {{ totalItems }} địa chỉ</span>
                <NPagination
                  :page="currentPage"
                  :page-count="Math.ceil(totalItems / pageSize)"
                  :page-size="pageSize"
                  :page-slot="7"
                  :show-size-picker="false"
                  @update:page="changePage"
                />
                <NSelect
                  v-model:value="pageSize"
                  :options="[
                    { label: '5 / trang', value: 5 },
                    { label: '10 / trang', value: 10 },
                    { label: '20 / trang', value: 20 },
                    { label: '30 / trang', value: 30 },
                    { label: '50 / trang', value: 50 },
                  ]"
                  size="small"
                  style="width:110px;"
                  @update:value="(size: number) => { pageSize = size; fetchDiaChiCustomers(1) }"
                />
              </div>
            </div>
          </n-tab-pane>

          <!-- Tab Lịch sử giao dịch -->
          <n-tab-pane name="history">
            <template #tab>
              <div class="tab-label">Lịch sử giao dịch</div>
            </template>
            <div class="address-box">
              <div class="block-title">Danh sách lịch sử giao dịch</div>
              <n-data-table
                :columns="lichSuColumns"
                :data="historyList"
                :loading="historyLoading"
                bordered
                striped
                size="small"
              />
              <div v-if="historyTotalItems > 0" class="pagination-row" style="margin-top:12px;">
                <span style="font-size:13px;color:#6b7280;">Tổng {{ historyTotalItems }} giao dịch</span>
                <NPagination
                  :page="historyPage"
                  :page-count="Math.ceil(historyTotalItems / historyPageSize)"
                  :page-size="historyPageSize"
                  :page-slot="7"
                  :show-size-picker="false"
                  @update:page="fetchHistory"
                />
                <NSelect
                  v-model:value="historyPageSize"
                  :options="[
                    { label: '5 / trang', value: 5 },
                    { label: '10 / trang', value: 10 },
                    { label: '20 / trang', value: 20 },
                    { label: '30 / trang', value: 30 },
                    { label: '50 / trang', value: 50 },
                  ]"
                  size="small"
                  style="width:110px;"
                  @update:value="(size: number) => { historyPageSize = size; fetchHistory(1) }"
                />
              </div>
              <div v-else-if="!historyLoading" style="font-size:13px;color:#6b7280;margin-top:12px;">
                Tổng 0 giao dịch
              </div>
            </div>
          </n-tab-pane>
        </n-tabs>

        <!-- ADD / UPDATE MODE -->
        <div v-else class="address-box">
          <!-- Chưa có địa chỉ và chưa mở form -->
          <div v-if="!addressList.length && !showAddressForm" class="add-address-center">
            <NButton dashed style="border:1px dashed #A88148;color:#A88148;" @click="openAddressForm">
              Thêm địa chỉ...
            </NButton>
          </div>

          <!-- Có địa chỉ, chưa mở form thêm mới -->
          <div
            v-if="addressList.length && !showAddressForm"
            style="display:flex;justify-content:space-between;align-items:center;margin-bottom:12px;"
          >
            <div style="display:flex;align-items:center;gap:8px;font-weight:600;font-size:15px;">
              Danh sách địa chỉ
            </div>
            <NTooltip trigger="hover" :theme-overrides="{ color:'#A88148', textColor:'#fff' }">
              <template #trigger>
                <NButton
                  size="small"
                  style="background-color:#A88148;border:none;color:#fff;"
                  @click="openAddressForm2"
                >
                  <template #icon><n-icon><AddThree /></n-icon></template>
                </NButton>
              </template>
              <span>Thêm địa chỉ mới</span>
            </NTooltip>
          </div>

          <!-- Form thêm nhiều địa chỉ -->
          <div v-if="showAddressForm">
            <div style="display:flex;justify-content:flex-end;margin-bottom:16px;margin-top:8px;">
              <NButton
                size="small"
                style="background-color:#A88148;border:none;color:#fff;"
                @click="addMoreAddressForm"
              >
                <template #icon><n-icon><AddThree /></n-icon></template>
                Thêm nhiều địa chỉ
              </NButton>
            </div>

            <div
              v-for="(form, index) in addressForms"
              :key="index"
              style="border:1px dashed #d9d9d9;border-radius:8px;padding:16px;margin-bottom:12px;"
            >
              <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:12px;">
                <span style="font-weight:600;color:#555;">Địa chỉ {{ index + 1 }}</span>
                <NButton
                  v-if="addressForms.length > 1"
                  size="tiny"
                  style="border:1px solid #A88148;color:#A88148;background:#fff;"
                  @click="removeAddressForm(index)"
                >
                  <Close theme="outline" size="10" />
                </NButton>
              </div>

              <n-grid :cols="2" :x-gap="16" :y-gap="12">
                <n-gi>
                  <n-form-item label="Tỉnh / Thành phố">
                    <n-select
                      v-model:value="form.maTinhThanh"
                      :options="tinhThanhPhoOptions"
                      filterable
                      :filter="filterVN"
                      placeholder="Chọn tỉnh / thành phố"
                      @update:value="(val: string) => loadPhuongForIndex(index, val)"
                    />
                  </n-form-item>
                </n-gi>

                <n-gi>
                  <n-form-item label="Phường / Xã">
                    <n-select
                      v-model:value="form.maPhuongXa"
                      :options="phuongOptionsMap[index] || []"
                      filterable
                      :filter="filterVN"
                      placeholder="Chọn phường / xã"
                      :disabled="!form.maTinhThanh"
                    />
                  </n-form-item>
                </n-gi>

                <n-gi :span="2">
                  <n-form-item label="Địa chỉ chi tiết">
                    <n-input v-model:value="form.diaChiChiTiet" placeholder="Nhập số nhà, ngõ..." />
                  </n-form-item>
                </n-gi>

                <n-gi :span="2">
                  <div style="display:flex;align-items:center;gap:10px;">
                    <n-radio
                      :checked="form.diaChiMacDinh"
                      @update:checked="() => handleSetMacDinh(index)"
                      :theme-overrides="{ radioColorActive: '#A88148', dotColorActive: '#A88148' }"
                    />
                    <span style="font-size:13px;color:#374151;">Đặt làm địa chỉ mặc định</span>
                    <n-tag
                      v-if="form.diaChiMacDinh"
                      size="small"
                      style="background:#fff8ed;color:#A88148;border:1px solid #A88148;"
                    >
                      Mặc định
                    </n-tag>
                  </div>
                </n-gi>
              </n-grid>
            </div>

            <div style="display:flex;justify-content:flex-end;gap:8px;margin-top:16px;">
              <NButton style="border:1px solid #A88148;color:#A88148;background:#fff;" @click="closeAddressForm">
                Hủy
              </NButton>
              <NButton style="background-color:#A88148;color:#fff;border:none;" @click="saveAddress">
                Lưu {{ addressForms.length > 1 ? `${addressForms.length} địa chỉ` : 'địa chỉ' }}
              </NButton>
            </div>
          </div>

          <!-- Bảng địa chỉ đã lưu -->
          <n-data-table
            v-if="addressList.length && !showAddressForm"
            :columns="isAddressColumns"
            :data="addressList"
            bordered
            striped
            size="small"
          />
          <div v-if="addressList.length && !showAddressForm" class="pagination-row" style="margin-top:12px;">
            <span style="font-size:13px;color:#6b7280;">Tổng {{ totalItems }} địa chỉ</span>
            <NPagination
              :page="currentPage"
              :page-count="Math.ceil(totalItems / pageSize)"
              :page-size="pageSize"
              :page-slot="7"
              :show-size-picker="false"
              @update:page="changePage"
            />
            <NSelect
              v-model:value="pageSize"
              :options="[
                { label: '5 / trang', value: 5 },
                { label: '10 / trang', value: 10 },
                { label: '20 / trang', value: 20 },
                { label: '30 / trang', value: 30 },
              ]"
              size="small"
              style="width:110px;"
              @update:value="(size: number) => { pageSize = size; fetchDiaChiCustomers(1) }"
            />
          </div>
        </div>
      </n-card>

      <!-- Footer -->
      <div class="page-footer">
        <NButton style="border:1px solid #A88148;color:#A88148;background:#fff;" @click="$router.back()">
          Quay lại
        </NButton>
        <NButton
          v-if="!isDetail"
          class="shift-guard-mutate"
          :loading="isLoading"
          :disabled="isUploading"
          style="background-color:#A88148;color:#fff;border:none;font-weight:600;"
          @click="handleSubmit"
        >
          {{ isEdit ? 'Cập nhật' : 'Thêm mới' }}
        </NButton>
      </div>
    </div>
  </div>
</template>

<style scoped>
.block-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 600;
  margin-bottom: 12px;
}
.avatar-wrapper { position: relative; display: inline-block; text-align: center; }
.avatar-image-wrapper { position: relative; }
.avatar-circle { width: 120px; height: 120px; border-radius: 50%; overflow: hidden; background: #f5f5f5; display: flex; align-items: center; justify-content: center; font-size: 40px; }
.avatar-img { width: 100%; height: 100%; object-fit: cover; }
.avatar-remove { position: absolute; top: -6px; right: -6px; width: 24px; height: 24px; border-radius: 50%; background: #ff4d4f; color: #fff; font-size: 13px; display: flex; align-items: center; justify-content: center; cursor: pointer; z-index: 10; box-shadow: 0 2px 6px rgba(0,0,0,.2); }
.page-wrapper { padding: 24px; background: #f6f7f9; min-height: 100vh; }
.page-header { display: flex; align-items: center; gap: 12px; font-size: 18px; font-weight: 600; margin-bottom: 16px; }
.card { margin-bottom: 16px; }
.avatar-box { text-align: center; }
.hint { font-size: 12px; color: #888; margin-top: 4px; }
.address-box { border: 1px solid #eee; padding: 16px; border-radius: 8px; background: white; }
.add-address-center { display: flex; justify-content: center; padding: 24px 0; }
.tab-label { display: flex; align-items: center; gap: 6px; }
.pagination-row { display: flex; align-items: center; justify-content: space-between; width: 100%; }
.page-footer { position: sticky; bottom: 0; background: white; padding: 16px; display: flex; justify-content: flex-end; gap: 12px; border-top: 1px solid #eee; }
:deep(.n-data-table-th), :deep(.n-data-table-td) { border-right: 1px solid #e5e7eb; font-size: 14px; }
:deep(.n-data-table th:last-child), :deep(.n-data-table td:last-child) { border-right: none; }
:deep(.n-data-table-th__title) { font-size: 14px; font-weight: 600; }
:deep(.n-tag) { font-size: 13px; }
</style>