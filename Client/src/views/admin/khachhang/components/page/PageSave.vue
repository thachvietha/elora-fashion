<script setup lang="ts">
import { h, onMounted, ref, reactive, watch, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useBoolean } from '@/hooks'
import dayjs from 'dayjs'

import {
  addKhachHang,
  fetchTinhThanhPho,
  fetchPhuongXaQuanHuyen,
  getAllDiaChiCustomers,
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
import {
  AddThree,
  UserBusiness,
  User,
  Avatar,
  Local,
  LocalPin,
  CheckOne,
  CloseOne,
  EditTwo,
  LocalTwo,
  HistoryQuery,
  History,
  Delete,
  Close,
} from '@icon-park/vue-next'
import { Add, LocateOutline, StarOutline, Star } from '@vicons/ionicons5'
import type { DataTableColumns, FormInst } from 'naive-ui'
import {
  NRadio,
  NSwitch,
  NButton,
  NInput,
  NInputNumber,
  NPopconfirm,
  NSelect,
  NSpace,
  NTag,
  NTooltip,
  NIcon,
} from 'naive-ui'
import { Table } from '@vicons/carbon'
import TableModalDiaChi from '@/views/admin/khachhang/components/modal/TableModalDiaChi.vue'
import { useRoute } from 'vue-router'
const router = useRouter()
const formRef = ref<FormInst | null>(null)
const formDiaChiRef = ref<FormInst | null>(null)
const route = useRoute()
const customerId = computed(() => route.params.id as string | undefined)
const isUploading = ref(false)
const isDetail = computed(() => route.name === 'detailKhachHang')
const isEdit = computed(() => route.name === 'updateKhachHang')
const isAdd = computed(() => !customerId.value)
const activeTab = ref('address')

const showModal = ref(false)
const pendingOpen = ref(false)

const editData = ref<CustomerAddress | null>(null)

const historyPage = ref(1)
const historyPageSize = ref(10)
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
const showAddressForm2 = ref(false)

const defaultAddressId = ref<string | null>(null)
const selectedFile = ref<File | null>(null)

// 🔥 THAY formModelDiaChi đơn lẻ bằng array
const addressForms = ref<CustomerAddress[]>([])
// phuongOptions riêng cho từng form theo index
const phuongOptionsMap = ref<Record<number, any[]>>({})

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
const addressList = ref<CustomerAddress[]>([])
const isEditAddress = ref(false)
const editingAddress = ref<DiaChiResponse | null>(null)
const regexPhone = /^(0[3|5|7|8|9])[0-9]{8}$/
const regexEmail = /^[a-zA-Z0-9._%+-]+@gmail\.com$/
const removeAvatarFlag = ref(false)
const showConfirmModal = ref(false)

onMounted(() => {
  loadTinhThanhPho()
  console.log('Customer ID from route:', customerId.value)
})

async function loadTinhThanhPho() {
  const res = await fetchTinhThanhPho()
  tinhThanhPhoOptions.value = res.map((p) => ({
    label: p.name, // API v2 trả về đầy đủ "Thành phố Hà Nội" rồi, không cần ghép
    value: String(p.code), // p.code thay vì p.province_code
  }))
}

async function loadPhuongForIndex(index: number, maTinhThanh: string) {
  addressForms.value[index].maPhuongXa = null
  phuongOptionsMap.value[index] = []

  if (!maTinhThanh) return

  const res = await fetchPhuongXaQuanHuyen(maTinhThanh)
  phuongOptionsMap.value[index] = res.map((p) => ({
    label: p.name, // p.name thay vì p.ward_name
    value: String(p.code), // p.code thay vì p.ward_code
  }))
}
// Giữ watch cũ cho phuongOptions dùng ở các chỗ khác (edit modal)
watch(
  () => phuongOptions.value,
  () => {}
)

function validateForm() {
  if (!formModel.value.hoVaTen?.trim()) {
    window.$message.warning('Nhập họ tên')
    return false
  }
  if (!regexPhone.test(formModel.value.soDienThoai || '')) {
    window.$message.warning('SĐT không hợp lệ')
    return false
  }
  if (!regexEmail.test(formModel.value.email || '')) {
    window.$message.warning('Email không hợp lệ')
    return false
  }
  return true
}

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
      gioiTinh: formModel.value.gioiTinh || '',
      ngaySinh: dayjs(formModel.value.ngaySinh).format('YYYY-MM-DD'),
      soDienThoai: formModel.value.soDienThoai || '',
      email: formModel.value.email || '',
      anhKhachHang: formModel.value.anhKhachHang || '',
      removeAvatar: removeAvatarFlag.value,
      diaChiIds: addressList.value.map((a) => a.id),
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

const rulesDiaChi: FormRules = {
  maTinhThanh: [{ required: true, message: 'Vui lòng chọn tỉnh/thành', trigger: 'change' }],
  maPhuongXa: [{ required: true, message: 'Vui lòng chọn phường/xã', trigger: 'change' }],
  diaChiChiTiet: [
    { required: true, message: 'Vui lòng nhập địa chỉ chi tiết', trigger: ['blur', 'input'] },
  ],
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
    console.log('url', url)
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

function toggleAddressForm() {
  showAddressForm.value = !showAddressForm.value
}

// 🔥 Mở form: khởi tạo array với 1 form trống
function openAddressForm() {
  addressForms.value = [{ ...defaultCustomerAddress }]
  phuongOptionsMap.value = {}
  showAddressForm.value = true
}

// 🔥 Thêm 1 form địa chỉ mới vào array
function addMoreAddressForm() {
  addressForms.value.push({ ...defaultCustomerAddress })
}

// 🔥 Xóa form địa chỉ theo index
function removeAddressForm(index: number) {
  addressForms.value.splice(index, 1)
  // Rebuild phuongOptionsMap để index khớp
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

// 🔥 Đóng & reset toàn bộ
function closeAddressForm() {
  showAddressForm.value = false
  addressForms.value = []
  phuongOptionsMap.value = {}
}

function removeVietnamese(str: string) {
  return str
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .toLowerCase()
}

function filterVN(pattern: string, option: any) {
  return removeVietnamese(option.label).includes(removeVietnamese(pattern))
}

async function fetchDiaChiCustomers(page = 1) {
  startLoading()
  try {
    const params: any = { page, size: pageSize.value }
    if (model.keyWord) params.keyWord = model.keyWord
    if (model.trangThai) params.trangThai = model.trangThai

    const res = await getAllDiaChiCustomers(params)
    addressList.value = res.items
    totalItems.value = res.totalItems
    currentPage.value = res.currentPage
    defaultAddressId.value = res.items.find((a: DiaChiResponse) => a.diaChiMacDinh)?.id || null
  } catch (error) {
    window.$message.error('Không thể tải danh sách địa chỉ')
    addressList.value = []
  } finally {
    endLoading()
  }
}

// 🔥 saveAddress: lưu tất cả forms trong array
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
      window.$message.warning(`${label}: Địa chỉ không được chứa ký tự đặc biệt (#@!...)`)
      return
    }
  }

  try {
    for (let i = 0; i < addressForms.value.length; i++) {
      const form = addressForms.value[i]
      const payload = {
        maTinhThanh: form.maTinhThanh,
        tinhThanh: tinhThanhPhoOptions.value.find((t) => t.value === form.maTinhThanh)?.label || '',
        maPhuongXa: form.maPhuongXa,
        phuongXa:
          (phuongOptionsMap.value[i] || []).find((p: any) => p.value === form.maPhuongXa)?.label ||
          '',
        diaChiChiTiet: form.diaChiChiTiet?.trim(),
        diaChiMacDinh: form.diaChiMacDinh,
      }
      console.log(`PAYLOAD ${i + 1} 👉`, payload)
      await addDiaChiKhachHang(payload)
    }

    window.$message.success(`Thêm ${addressForms.value.length} địa chỉ thành công`)
    closeAddressForm()
    await fetchDiaChiCustomers(currentPage.value)
  } catch (err: any) {
    console.error('❌ ADD ADDRESS ERROR:', err)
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
    {
      required: true,
      message: 'Vui lòng nhập họ tên',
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
    { required: true, message: 'Vui lòng nhập số điện thoại', trigger: ['blur', 'input'] },
    {
      validator: (_: unknown, value: string) => {
        if (!value) return true
        const trimmed = value.trim()
        if (/[^0-9]/.test(trimmed)) return new Error('Số điện thoại chỉ được chứa chữ số')
        if (trimmed.length !== 10) return new Error('Số điện thoại phải đúng 10 chữ số')
        if (!regexPhone.test(trimmed))
          return new Error('Số điện thoại không hợp lệ (phải bắt đầu bằng 03, 05, 07, 08, 09)')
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
        if (!regexEmail.test(trimmed))
          return new Error('Email không hợp lệ, phải là địa chỉ @gmail.com')
        return true
      },
      trigger: ['blur', 'input'],
    },
  ],

  gioiTinh: [{ required: true, message: 'Vui lòng chọn giới tính', trigger: 'change' }],

  ngaySinh: [
    {
      required: true,
      type: 'number',
      message: 'Vui lòng chọn ngày sinh',
      trigger: ['blur', 'change'],
    },
    {
      validator: (_: unknown, value: number) => {
        if (!value) return true

        const now = new Date()
        const today = new Date(now.getFullYear(), now.getMonth(), now.getDate()).getTime()

        const birthDate = new Date(value)
        const birthDay = new Date(
          birthDate.getFullYear(),
          birthDate.getMonth(),
          birthDate.getDate()
        ).getTime()

        if (birthDay > today) {
          return new Error('Ngày sinh không được là ngày trong tương lai')
        }

        if (birthDay === today) {
          return new Error('Ngày sinh không được là ngày hôm nay')
        }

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
    width: 70,
    render: (row) => row.orderNumber,
  },
  {
    title: 'Địa chỉ',
    key: 'fullAddress',
    align: 'center',
    width: 380,
    render: (row) =>
      h('div', { style: 'display:flex;align-items:center;justify-content:center;gap:8px;' }, [
        h(LocalTwo, { theme: 'filled', size: 18, fill: '#1BB664' }),
        `${row.diaChiChiTiet}, ${row.phuongXa}, ${row.tinhThanh}`,
      ]),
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
    width: 150,
    render: (row) => {
      const statusMap: Record<string, { label: string; type: 'success' | 'error' }> = {
        '0': { label: 'Hoạt động', type: 'success' },
        '1': { label: 'Ngưng hoạt động', type: 'error' },
      }
      const status = statusMap[row.trangThai] || { label: '-', type: 'info' }
      return h(NTag, { type: status.type }, { default: () => status.label })
    },
  },
  {
    title: 'Hành động',
    key: 'actions',
    align: 'center',
    width: 140,
    render(row: DiaChiResponse) {
      return h(
        'div',
        { style: 'display:flex;align-items:center;justify-content:center;gap:16px;' },
        [
          h(
            NTooltip,
            { trigger: 'hover', themeOverrides: { color: '#1BB664', textColor: '#fff' } },
            {
              default: () => 'Sửa địa chỉ',
              trigger: () =>
                h(
                  NButton,
                  {
                    size: 'small',
                    style: 'background:#BFDDCF;padding:6px 10px;border:none;',
                    onClick: () => openEdit(row),
                  },
                  () => h(EditTwo, { theme: 'outline', size: 18, fill: '#1BB664' })
                ),
            }
          ),
          h(
            NTooltip,
            { trigger: 'hover', themeOverrides: { color: '#f59e0b', textColor: '#fff' } },
            {
              default: () => 'Thay đổi trạng thái',
              trigger: () =>
                h(NSwitch, {
                  size: 'small',
                  value: row.trangThai == 0 ? false : true,
                  onUpdateValue: () => deleteAddress(row),
                }),
            }
          ),
        ]
      )
    },
  },
]

const addressColumnsDetail: DataTableColumns<DiaChiResponse> = [
  {
    title: 'STT',
    key: 'orderNumber',
    align: 'center',
    width: 70,
    render: (row) => row.orderNumber,
  },
  {
    title: 'Địa chỉ',
    key: 'fullAddress',
    align: 'center',
    width: 380,
    render: (row) =>
      h('div', { style: 'display:flex;align-items:center;justify-content:center;gap:8px;' }, [
        h(LocalTwo, { theme: 'filled', size: 18, fill: '#1BB664' }),
        `${row.diaChiChiTiet}, ${row.phuongXa}, ${row.tinhThanh}`,
      ]),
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
    width: 150,
    render: (row) => {
      const statusMap: Record<string, { label: string; type: 'success' | 'error' }> = {
        '0': { label: 'Hoạt động', type: 'success' },
        '1': { label: 'Ngưng hoạt động', type: 'error' },
      }
      const status = statusMap[row.trangThai] || { label: '-', type: 'info' }
      return h(NTag, { type: status.type }, { default: () => status.label })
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
    width: 70,
    render: (row) => row.orderNumber,
  },
  { title: 'Mã hóa đơn', key: 'maHoaDon', align: 'center', width: 100 },
  {
    title: 'Loại hóa đơn',
    key: 'loaiHoaDon',
    align: 'center',
    width: 100,
    render: (row) => {
      const typeMap: Record<string, { label: string; type: 'success' | 'warning' | 'info' }> = {
        TAI_QUAY: { label: 'Tại quầy', type: 'success' },
        ONLINE: { label: 'Online', type: 'info' },
      }
      const type = typeMap[row.loaiHoaDon] || { label: '-', type: 'info' }
      return h(NTag, { type: type.type }, { default: () => type.label })
    },
  },
  {
    title: 'Thanh toán',
    key: 'thanhToan',
    align: 'center',
    width: 200,
    render: (row) =>
      h('div', { style: 'width:100%;display:flex;justify-content:center;' }, [
        h(
          'div',
          { style: 'display:flex;flex-direction:column;align-items:flex-start;line-height:1.6;' },
          [
            h('div', { style: 'color:#666;' }, `Trước giảm: ${formatVND(row.tongTienTruocGiam)}`),
            h('div', { style: 'color:#d03050;' }, `Giảm: -${formatVND(row.soTienGiamGia)}`),
            h(
              'div',
              { style: 'font-weight:600;color:#C8A46A;' },
              `Tổng cộng: ${formatVND(row.tongCong)}`
            ),
          ]
        ),
      ]),
  },
  {
    title: 'Trạng thái hóa đơn',
    align: 'center',
    key: 'trangThaiHoaDon',
    width: 100,
    render: (row) => {
      const statusMap: Record<
        string,
        { label: string; type: 'success' | 'error' | 'warning' | 'info' | 'default' }
      > = {
        CHO_XAC_NHAN: { label: 'Chờ xác nhận', type: 'warning' },
        DA_THANH_TOAN: { label: 'Đã thanh toán', type: 'success' },
        DA_HUY: { label: 'Đã hủy', type: 'error' },
        DA_COC: { label: 'Đã cọc', type: 'info' },
      }
      const status = statusMap[row.trangThaiHoaDon] || { label: '-', type: 'default' }
      return h(
        NTag,
        { type: status.type, round: true, bordered: false },
        { default: () => status.label }
      )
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
  console.log(editingAddress.value.id)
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

async function editAddress(row: DiaChiResponse) {
  isEditAddress.value = true
  editingAddress.value = row
  showAddressForm2.value = true
}

async function saveAddress2(data: CustomerAddress) {
  try {
    await formDiaChiRef.value?.validate()
  } catch (err) {
    return
  }
  const payload = { ...data, khachHangId: customerId.value }
  console.log('PAYLOAD SEND 👉', payload)
  const currentId = editingAddress.value?.id

  try {
    if (currentId) {
      await updateDiaChiKhachHang(payload, currentId)
      window.$message.success('Cập nhật địa chỉ thành công')
    } else {
      await addDiaChiKhachHang(payload)
      window.$message.success('Thêm địa chỉ thành công')
    }

    showModal.value = false
    if (isEdit.value && customerId.value) {
      const params: any = { page: currentPage.value, size: pageSize.value }
      if (model.keyWord) params.keyWord = model.keyWord
      if (model.trangThai) params.trangThai = model.trangThai
      const data = await getDetailCustomers(customerId.value, params)
      addressList.value = data.diaChiList.content || []
    } else {
      await fetchDiaChiCustomers(currentPage.value)
    }
  } catch (err: any) {
    const msg = err?.response?.data?.message || err?.message || 'Có lỗi xảy ra khi lưu địa chỉ'
    window.$message.error(msg)
  }
}

const disableFutureDate = (ts: number) => ts > Date.now()

const getDaysInMonth = (month: number, year: number) => new Date(year, month, 0).getDate()

const currentYear = new Date().getFullYear()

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
    historyPage.value = res.currentPage
  } catch (error: any) {
    window.$message.error(error?.response?.data?.message || 'Không thể tải lịch sử giao dịch')
  } finally {
    historyLoading.value = false
  }
}

watch(activeTab, (tab) => {
  if (tab === 'history') fetchHistory(1)
})
function handleSetMacDinh(index: number) {
  const form = addressForms.value[index]

  // Nếu đang tắt -> cho phép tắt bình thường
  if (form.diaChiMacDinh) {
    form.diaChiMacDinh = false
    return
  }

  // Kiểm tra có form nào khác đang là mặc định không
  const currentDefaultIndex = addressForms.value.findIndex((f, i) => i !== index && f.diaChiMacDinh)

  if (currentDefaultIndex === -1) {
    // Chưa có cái nào mặc định -> bật luôn
    form.diaChiMacDinh = true
    return
  }

  // Đã có cái khác mặc định -> confirm
  window.$dialog.warning({
    title: 'Thay đổi địa chỉ mặc định',
    content: `Địa chỉ ${currentDefaultIndex + 1} đang là mặc định. Bạn có muốn đặt địa chỉ ${index + 1} làm mặc định thay thế không?`,
    positiveText: 'Đồng ý',
    negativeText: 'Hủy',
    onPositiveClick: () => {
      // Tắt tất cả rồi bật cái mới
      addressForms.value.forEach((f) => (f.diaChiMacDinh = false))
      addressForms.value[index].diaChiMacDinh = true
    },
    // onNegativeClick: không làm gì, switch tự giữ nguyên false
  })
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
        khách hàng này không?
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
      <div class="page-header">
        <n-icon>
          <UserBusiness theme="multi-color" size="20" />
        </n-icon>
        <span class="title">
          {{
            isDetail ? 'Chi tiết khách hàng' : isEdit ? 'Cập nhật khách hàng' : 'Thêm khách hàng'
          }}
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
                      <img
                        v-if="formModel.anhKhachHang"
                        :src="formModel.anhKhachHang"
                        class="avatar-img"
                        :style="{ opacity: isUploading ? 0.5 : 1 }"
                      />
                      <span v-else>
                        <n-icon size="30">
                          <Avatar theme="multi-color" />
                        </n-icon>
                      </span>
                    </n-spin>
                  </div>
                  <div
                    v-if="formModel.anhKhachHang && !isDetail && !isUploading"
                    class="avatar-remove"
                    @click="removeAvatar"
                  >
                    ✕
                  </div>
                </div>
                <n-button
                  v-if="!isDetail"
                  size="small"
                  @click="chooseAvatar"
                  :disabled="isUploading"
                  style="margin-top: 12px"
                >
                  Chọn ảnh
                </n-button>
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

            <n-gi :span="18">
              <n-grid :cols="2" :x-gap="16" :y-gap="12">
                <n-gi>
                  <n-form-item label="Họ và tên" path="hoVaTen">
                    <n-input
                      v-model:value="formModel.hoVaTen"
                      placeholder="Nhập họ tên đầy đủ"
                      :readonly="isDetail"
                    />
                  </n-form-item>
                </n-gi>
                <n-gi>
                  <n-form-item label="Số điện thoại" path="soDienThoai">
                    <n-input
                      v-model:value="formModel.soDienThoai"
                      placeholder="Nhập số điện thoại"
                      :readonly="isDetail"
                    />
                  </n-form-item>
                </n-gi>
                <n-gi>
                  <n-form-item label="Email" path="email">
                    <n-input
                      v-model:value="formModel.email"
                      placeholder="Nhập địa chỉ email"
                      :readonly="isDetail"
                    />
                  </n-form-item>
                </n-gi>
                <n-gi>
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
                <n-gi :span="2">
                  <n-form-item-grid-item :span="12" label="Giới tính" path="gioiTinh">
                    <n-radio-group
                      v-model:value="formModel.gioiTinh"
                      :style="isDetail ? 'pointer-events:none' : ''"
                    >
                      <n-radio
                        v-for="item in gioiTinhToOptions"
                        :key="item.value"
                        :value="item.value"
                      >
                        {{ item.label }}
                      </n-radio>
                    </n-radio-group>
                  </n-form-item-grid-item>
                </n-gi>
              </n-grid>
            </n-gi>
          </n-grid>
        </n-form>
      </n-card>

      <n-card class="card">
        <!-- DETAIL MODE -->
        <n-tabs v-if="isDetail" v-model:value="activeTab" type="line" animated>
          <n-tab-pane name="address">
            <template #tab>
              <div class="tab-label">
                <n-icon size="16">
                  <LocalTwo theme="multi-color" />
                </n-icon>
                Địa chỉ
              </div>
            </template>
            <div class="address-box">
              <div v-if="addressList.length === 0" class="add-address-center">
                <n-button type="primary" dashed @click="openAddressForm">Thêm địa chỉ mới</n-button>
              </div>
              <div class="block-title">Danh sách địa chỉ</div>
              <n-data-table
                v-if="addressList.length && !showAddressForm"
                :columns="isAddressColumns"
                :data="addressList"
              />
              <n-pagination
                v-if="addressList.length && !showAddressForm"
                v-model:page="currentPage"
                style="margin-top: 10px"
                :page-count="Math.ceil(totalItems / pageSize)"
                :page-size="pageSize"
                show-size-picker
                :page-sizes="[10, 20, 30, 50]"
                @update:page="changePage"
                @update:page-size="
                  (size: number) => {
                    pageSize = size
                    fetchDiaChiCustomers(1)
                  }
                "
              >
                <template #prefix>Tổng {{ totalItems }} địa chỉ</template>
              </n-pagination>
            </div>
          </n-tab-pane>

          <n-tab-pane name="history">
            <template #tab>
              <div class="tab-label">
                <n-icon size="16">
                  <HistoryQuery theme="multi-color" />
                </n-icon>
                Lịch sử giao dịch
              </div>
            </template>
            <div class="address-box">
              <div class="block-title">Danh sách lịch sử giao dịch</div>
              <n-data-table
                :columns="lichSuColumns"
                :data="historyList"
                :loading="historyLoading"
              />
              <n-pagination
                v-model:page="historyPage"
                :page-count="Math.ceil(historyTotalItems / historyPageSize)"
                style="margin-top: 10px"
                :page-size="historyPageSize"
                show-size-picker
                :page-sizes="[10, 20, 30, 50]"
                @update:page="fetchHistory"
                @update:page-size="
                  (size: number) => {
                    historyPageSize = size
                    fetchHistory(1)
                  }
                "
              >
                <template #prefix>Tổng {{ historyTotalItems }} giao dịch</template>
              </n-pagination>
            </div>
          </n-tab-pane>
        </n-tabs>

        <!-- ADD / UPDATE MODE -->
        <div v-else class="address-box">
          <!-- Chưa có địa chỉ nào và chưa mở form -->
          <div v-if="!addressList.length && !showAddressForm" class="add-address-center">
            <n-button type="primary" dashed @click="openAddressForm">Thêm địa chỉ ...</n-button>
          </div>

          <!-- Có địa chỉ và không đang mở form thêm mới -->
          <div
            class="block-title"
            v-if="addressList.length && !showAddressForm"
            style="
              display: flex;
              justify-content: space-between;
              align-items: center;
              margin-bottom: 12px;
            "
          >
            <div style="display: flex; align-items: center; gap: 8px">
              <n-icon size="18">
                <LocalTwo theme="multi-color" />
              </n-icon>
              <span style="font-weight: 600">Danh sách địa chỉ</span>
            </div>
            <n-tooltip :theme-overrides="{ color: '#1BB664', textColor: '#fff' }">
              <template #trigger>
                <n-button type="primary" size="small" @click="openAddressForm2">
                  <template #icon
                    ><n-icon> <AddThree /> </n-icon
                  ></template>
                </n-button>
              </template>
              <span>Thêm địa chỉ mới</span>
            </n-tooltip>
          </div>

          <!-- 🔥 DYNAMIC FORMS -->
          <div v-if="showAddressForm">
            <div
              style="display: flex; justify-content: flex-end; margin-bottom: 16px; margin-top: 8px"
            >
              <n-button type="primary" size="small" @click="addMoreAddressForm">
                <template #icon
                  ><n-icon> <AddThree /> </n-icon
                ></template>
                Thêm nhiều địa chỉ
              </n-button>
            </div>
            <div
              v-for="(form, index) in addressForms"
              :key="index"
              style="
                border: 1px dashed #d9d9d9;
                border-radius: 8px;
                padding: 16px;
                margin-bottom: 12px;
                position: relative;
              "
            >
              <!-- Tiêu đề form + nút xóa -->
              <div
                style="
                  display: flex;
                  justify-content: space-between;
                  align-items: center;
                  margin-bottom: 12px;
                "
              >
                <span style="font-weight: 600; color: #555">
                  <n-icon size="15" style="margin-right: 4px; vertical-align: middle">
                    <LocalTwo theme="multi-color" />
                  </n-icon>
                  Địa chỉ {{ index + 1 }}
                </span>
                <n-button
                  v-if="addressForms.length > 1"
                  size="tiny"
                  type="error"
                  ghost
                  @click="removeAddressForm(index)"
                >
                  <Close theme="multi-color" size="10" />
                </n-button>
              </div>

              <n-grid :cols="2" :x-gap="16" :y-gap="12">
                <n-gi>
                  <n-form-item label="Tỉnh / Thành phố">
                    <n-select
                      v-model:value="form.maTinhThanh"
                      :options="tinhThanhPhoOptions"
                      filterable
                      placeholder="Chọn hoặc tìm kiếm Tỉnh / Thành phố"
                      @update:value="(val: string) => loadPhuongForIndex(index, val)"
                    />
                  </n-form-item>
                </n-gi>

                <n-gi>
                  <n-form-item label="Phường / Xã">
                    <n-select
                      v-model:value="form.maPhuongXa"
                      :options="phuongOptionsMap[index] || []"
                      placeholder="Chọn hoặc tìm kiếm Phường / Xã"
                      :disabled="!form.maTinhThanh"
                      filterable
                    />
                  </n-form-item>
                </n-gi>

                <n-gi :span="2">
                  <n-form-item label="Địa chỉ chi tiết">
                    <n-input
                      v-model:value="form.diaChiChiTiet"
                      placeholder="Nhập địa chỉ chi tiết, VD: Số nhà, ngõ,..."
                    />
                  </n-form-item>
                </n-gi>

                <n-gi :span="2">
                  <n-switch
                    :value="form.diaChiMacDinh"
                    @update:value="() => handleSetMacDinh(index)"
                  />
                  <span style="margin-left: 8px">Đặt làm mặc định</span>
                </n-gi>
              </n-grid>
            </div>

            <!-- Footer actions -->
            <n-space justify="flex-end" style="margin-top: 16px">
              <!-- Nút thêm form mới -->

              <n-space>
                <n-button @click="closeAddressForm">Hủy</n-button>
                <n-button type="primary" @click="saveAddress">
                  Lưu {{ addressForms.length > 1 ? `${addressForms.length} địa chỉ` : 'địa chỉ' }}
                </n-button>
              </n-space>
            </n-space>
          </div>

          <!-- Bảng địa chỉ đã lưu -->
          <n-data-table
            v-if="addressList.length && !showAddressForm"
            :columns="isAddressColumns"
            :data="addressList"
          />
          <n-pagination
            v-if="addressList.length && !showAddressForm"
            v-model:page="currentPage"
            style="margin-top: 10px"
            :page-count="Math.ceil(totalItems / pageSize)"
            :page-size="pageSize"
            show-size-picker
            :page-sizes="[10, 20, 30, 50]"
            @update:page="changePage"
            @update:page-size="
              (size: number) => {
                pageSize = size
                fetchDiaChiCustomers(1)
              }
            "
          >
            <template #prefix>Tổng {{ totalItems }} địa chỉ</template>
          </n-pagination>
        </div>
      </n-card>

      <!-- Footer -->
      <div class="page-footer">
        <n-button @click="$router.back()">Quay lại</n-button>
        <n-button
          v-if="!isDetail"
          type="primary"
          :loading="isLoading"
          @click="handleSubmit"
          :disabled="isUploading"
        >
          {{ isEdit ? 'Cập nhật' : 'Thêm mới' }}
        </n-button>
      </div>
    </div>
  </div>
</template>

<style scoped>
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
  display: inline-block;
  text-align: center;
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

.avatar-remove {
  position: absolute;
  top: -6px;
  right: -6px;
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
