<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import type { FormInst, FormRules } from 'naive-ui'
import {
  NButton,
  NCard,
  NCheckbox,
  NColorPicker,
  NForm,
  NFormItem,
  NIcon,
  NInput,
  NInputNumber,
  NModal,
  NSelect,
  NSpace,
  NTag,
} from 'naive-ui'
import { Add, TrashCan, ArrowLeft } from '@vicons/carbon'
import { addSanPham, getSanPhamByTen, updateSanPhamVaBienThe, type AddSanPhamRequest, type ChiTietSanPhamRequest } from '@/service/api/admin/sanpham'
import { getAllChatLieu, addChatLieu } from '@/service/api/admin/chatlieu'
import { getAllThuongHieu, addThuongHieu } from '@/service/api/admin/thuonghieu'
import { getAllXuatXu, addXuatXu } from '@/service/api/admin/xuatxu'
import { getAllCoAo, addCoAo } from '@/service/api/admin/coao'
import { getAllKieuDang, addKieuDang } from '@/service/api/admin/kieudang'
import { getAllTayAo, addTayAo } from '@/service/api/admin/tayao'
import { getAllKhoa, addKhoa } from '@/service/api/admin/khoa'
import { getAllHoaTiet, addHoaTiet } from '@/service/api/admin/hoatiet'
import { addMauSac, getAllMauSac, type MauSacResponse } from '@/service/api/admin/mausac'
import { addKichCo, getAllKichCo, type KichCoResponse } from '@/service/api/admin/kichco'
import request from '@/service/request'
import { createProductNameRules, normalizeProductName } from '@/utils/product-validation'

const router = useRouter()
const formRef = ref<FormInst | null>(null)
const loading = ref(false)

function formatMoneyInput(value: number | null) {
  if (value === null) return ''
  return value.toString().replace(/\B(?=(\d{3})+(?!\d))/g, '.')
}

function parseMoneyInput(value: string) {
  return Number(value.replace(/\D/g, ''))
}

function confirmAction(title: string, content: string): Promise<boolean> {
  return new Promise((resolve) => {
    window.$dialog.warning({
      title,
      content,
      positiveText: 'Xác nhận',
      negativeText: 'Hủy',
      onPositiveClick: () => resolve(true),
      onNegativeClick: () => resolve(false),
      onClose: () => resolve(false),
    })
  })
}

const form = reactive({
  tenSanPham: '',
  moTa: '',
  thuongHieuId: null as string | null,
  xuatXuId: null as string | null,
  chatLieuId: null as string | null,
  coAoId: null as string | null,
  kieuDangId: null as string | null,
  tayAoId: null as string | null,
  khoaId: null as string | null,
  hoaTietId: null as string | null,
})

function normalizeGeneralInformation() {
  form.tenSanPham = normalizeProductName(form.tenSanPham)
  form.moTa = form.moTa.trim().replace(/[ \t]+/g, ' ')
}

function isDuplicateProductNameError(message?: string) {
  return !!message && message.toLocaleLowerCase('vi-VN').includes('tên sản phẩm đã tồn tại')
}

async function findExistingProductByName(productName: string) {
  return getSanPhamByTen(normalizeProductName(productName))
}

async function confirmUpdateExistingProduct(
  request: AddSanPhamRequest,
  existingProduct?: { id: string; tenSanPham: string } | null,
) {
  try {
    const product = existingProduct || await findExistingProductByName(request.tenSanPham)
    if (!product) {
      window.$message.error('Không tìm thấy sản phẩm đã tồn tại')
      return
    }
    const confirmed = await confirmAction(
      'Tên sản phẩm đã tồn tại',
      `Sản phẩm "${product.tenSanPham}" đã tồn tại. Bạn có muốn cập nhật thông tin sản phẩm và các biến thể đang nhập vào sản phẩm này không?`,
    )
    if (confirmed) {
      const res = await updateSanPhamVaBienThe(product.id, request)
      window.$message.success(res.message || 'Cập nhật sản phẩm và biến thể thành công')
      router.push(`/san-pham/${product.id}/chi-tiet`)
    }
  } catch (error: any) {
    window.$message.error(error.message || 'Không thể mở sản phẩm đã tồn tại')
  }
}

const thuongHieuOptions = ref<Array<{ label: string; value: string }>>([])
const xuatXuOptions = ref<Array<{ label: string; value: string }>>([])
const chatLieuOptions = ref<Array<{ label: string; value: string }>>([])
const coAoOptions = ref<Array<{ label: string; value: string }>>([])
const kieuDangOptions = ref<Array<{ label: string; value: string }>>([])
const tayAoOptions = ref<Array<{ label: string; value: string }>>([])
const khoaOptions = ref<Array<{ label: string; value: string }>>([])
const hoaTietOptions = ref<Array<{ label: string; value: string }>>([])
const mauSacList = ref<MauSacResponse[]>([])
const kichCoList = ref<KichCoResponse[]>([])

const thuongHieuSearch = ref('')
const chatLieuSearch = ref('')
const xuatXuSearch = ref('')
const coAoSearch = ref('')
const kieuDangSearch = ref('')
const tayAoSearch = ref('')
const khoaSearch = ref('')
const hoaTietSearch = ref('')

const thuongHieuOptionsWithAdd = computed(() => {
  if (!thuongHieuSearch.value) return thuongHieuOptions.value
  const filtered = thuongHieuOptions.value.filter((opt) =>
    opt.label.toLowerCase().includes(thuongHieuSearch.value.toLowerCase())
  )
  const hasExact = filtered.some((opt) => opt.label.toLowerCase() === thuongHieuSearch.value.toLowerCase())
  if (!hasExact && thuongHieuSearch.value.trim()) {
    return [{ label: `Thêm mới "${thuongHieuSearch.value}"`, value: `__CREATE__${thuongHieuSearch.value}` }, ...filtered]
  }
  return filtered
})

const chatLieuOptionsWithAdd = computed(() => {
  if (!chatLieuSearch.value) return chatLieuOptions.value
  const filtered = chatLieuOptions.value.filter((opt) =>
    opt.label.toLowerCase().includes(chatLieuSearch.value.toLowerCase())
  )
  const hasExact = filtered.some((opt) => opt.label.toLowerCase() === chatLieuSearch.value.toLowerCase())
  if (!hasExact && chatLieuSearch.value.trim()) {
    return [{ label: `Thêm mới "${chatLieuSearch.value}"`, value: `__CREATE__${chatLieuSearch.value}` }, ...filtered]
  }
  return filtered
})

const xuatXuOptionsWithAdd = computed(() => {
  if (!xuatXuSearch.value) return xuatXuOptions.value
  const filtered = xuatXuOptions.value.filter((opt) =>
    opt.label.toLowerCase().includes(xuatXuSearch.value.toLowerCase())
  )
  const hasExact = filtered.some((opt) => opt.label.toLowerCase() === xuatXuSearch.value.toLowerCase())
  if (!hasExact && xuatXuSearch.value.trim()) {
    return [{ label: `Thêm mới "${xuatXuSearch.value}"`, value: `__CREATE__${xuatXuSearch.value}` }, ...filtered]
  }
  return filtered
})

const coAoOptionsWithAdd = computed(() => {
  if (!coAoSearch.value) return coAoOptions.value
  const filtered = coAoOptions.value.filter((opt) =>
    opt.label.toLowerCase().includes(coAoSearch.value.toLowerCase())
  )
  const hasExact = filtered.some((opt) => opt.label.toLowerCase() === coAoSearch.value.toLowerCase())
  if (!hasExact && coAoSearch.value.trim()) {
    return [{ label: `Thêm mới "${coAoSearch.value}"`, value: `__CREATE__${coAoSearch.value}` }, ...filtered]
  }
  return filtered
})

const kieuDangOptionsWithAdd = computed(() => {
  if (!kieuDangSearch.value) return kieuDangOptions.value
  const filtered = kieuDangOptions.value.filter((opt) =>
    opt.label.toLowerCase().includes(kieuDangSearch.value.toLowerCase())
  )
  const hasExact = filtered.some((opt) => opt.label.toLowerCase() === kieuDangSearch.value.toLowerCase())
  if (!hasExact && kieuDangSearch.value.trim()) {
    return [{ label: `Thêm mới "${kieuDangSearch.value}"`, value: `__CREATE__${kieuDangSearch.value}` }, ...filtered]
  }
  return filtered
})

const tayAoOptionsWithAdd = computed(() => {
  if (!tayAoSearch.value) return tayAoOptions.value
  const filtered = tayAoOptions.value.filter((opt) =>
    opt.label.toLowerCase().includes(tayAoSearch.value.toLowerCase())
  )
  const hasExact = filtered.some((opt) => opt.label.toLowerCase() === tayAoSearch.value.toLowerCase())
  if (!hasExact && tayAoSearch.value.trim()) {
    return [{ label: `Thêm mới "${tayAoSearch.value}"`, value: `__CREATE__${tayAoSearch.value}` }, ...filtered]
  }
  return filtered
})

const khoaOptionsWithAdd = computed(() => {
  if (!khoaSearch.value) return khoaOptions.value
  const filtered = khoaOptions.value.filter((opt) =>
    opt.label.toLowerCase().includes(khoaSearch.value.toLowerCase())
  )
  const hasExact = filtered.some((opt) => opt.label.toLowerCase() === khoaSearch.value.toLowerCase())
  if (!hasExact && khoaSearch.value.trim()) {
    return [{ label: `Thêm mới "${khoaSearch.value}"`, value: `__CREATE__${khoaSearch.value}` }, ...filtered]
  }
  return filtered
})

const hoaTietOptionsWithAdd = computed(() => {
  if (!hoaTietSearch.value) return hoaTietOptions.value
  const filtered = hoaTietOptions.value.filter((opt) =>
    opt.label.toLowerCase().includes(hoaTietSearch.value.toLowerCase())
  )
  const hasExact = filtered.some((opt) => opt.label.toLowerCase() === hoaTietSearch.value.toLowerCase())
  if (!hasExact && hoaTietSearch.value.trim()) {
    return [{ label: `Thêm mới "${hoaTietSearch.value}"`, value: `__CREATE__${hoaTietSearch.value}` }, ...filtered]
  }
  return filtered
})

const selectedMauSac = ref<string[]>([])
const selectedKichCo = ref<string[]>([])
const showMauSacModal = ref(false)
const showKichCoModal = ref(false)
const showQuickColorModal = ref(false)
const showQuickSizeModal = ref(false)
const quickColorForm = reactive({
  tenMauSac: '',
  maMauHex: '#A98248',
})
const quickSizeForm = reactive({
  tenKichCo: '',
})
const standardSizeOptions = ['XS', 'S', 'M', 'L', 'XL', 'XXL'].map(size => ({
  label: size,
  value: size,
}))
const showBulkEditModal = ref(false)
const bulkEditColor = ref<string | null>(null)
const bulkEditData = reactive({
  soLuong: 0,
  giaBan: 0,
})

interface VariantItem {
  mauSacId: string
  mauSacTen: string
  kichCoId: string
  kichCoTen: string
  soLuong: number
  giaBan: number
  danhSachAnh: string[]
  selected?: boolean
}

const variants = ref<VariantItem[]>([])
const filterColor = ref<string | null>(null)
const selectedVariantsByColor = ref<Record<string, boolean>>({})
const showImageModal = ref(false)
const imageModalColorId = ref<string | null>(null)
const imageModalColorName = ref('')
const pendingImages = ref<string[]>([])
const imageLibraries = ref<Record<string, string[]>>({})
const currentImageLibrary = ref<string[]>([])
const uploadingImages = ref(false)

const rules: FormRules = {
  tenSanPham: createProductNameRules(),
  thuongHieuId: [{ required: true, message: 'Vui lòng chọn thương hiệu', trigger: ['blur', 'change'] }],
  xuatXuId: [{ required: true, message: 'Vui lòng chọn xuất xứ', trigger: ['blur', 'change'] }],
  chatLieuId: [{ required: true, message: 'Vui lòng chọn chất liệu', trigger: ['blur', 'change'] }],
  coAoId: [{ required: true, message: 'Vui lòng chọn cổ áo', trigger: ['blur', 'change'] }],
  kieuDangId: [{ required: true, message: 'Vui lòng chọn kiểu dáng', trigger: ['blur', 'change'] }],
  tayAoId: [{ required: true, message: 'Vui lòng chọn tay áo', trigger: ['blur', 'change'] }],
  khoaId: [{ required: true, message: 'Vui lòng chọn khóa áo', trigger: ['blur', 'change'] }],
  hoaTietId: [{ required: true, message: 'Vui lòng chọn họa tiết', trigger: ['blur', 'change'] }],
  // Giới hạn 255 ký tự cho khớp với cột mo_ta trong DB (varchar(255))
  moTa: [{
    validator: (_rule, value: string) => !value || value.trim().length <= 255,
    message: 'Mô tả không được vượt quá 255 ký tự',
    trigger: ['blur', 'input'],
  }],
}

function isAllSelectedInColor(colorId: string): boolean {
  const colorVariants = variants.value.filter((v) => v.mauSacId === colorId)
  return colorVariants.length > 0 && colorVariants.every((v) => v.selected)
}

function toggleAllInColor(colorId: string) {
  const allSelected = isAllSelectedInColor(colorId)
  variants.value.forEach((v) => {
    if (v.mauSacId === colorId) {
      v.selected = !allSelected
    }
  })
}

function getSelectedCountInColor(colorId: string): number {
  return variants.value.filter((v) => v.mauSacId === colorId && v.selected).length
}

async function loadDropdownData() {
  try {
    const [chatLieuRes, thuongHieuRes, xuatXuRes, coAoRes, tayAoRes, khoaRes, hoaTietRes, kieuDangRes, mauSacRes, kichCoRes] =
      await Promise.all([
        getAllChatLieu({ page: 1, size: 1000, trangThai: 0 }),
        getAllThuongHieu({ page: 1, size: 1000, trangThai: 0 }),
        getAllXuatXu({ page: 1, size: 1000, trangThai: 0 }),
        getAllCoAo({ page: 1, size: 1000, trangThai: 0 }),
        getAllTayAo({ page: 1, size: 1000, trangThai: 0 }),
        getAllKhoa({ page: 1, size: 1000, trangThai: 0 }),
        getAllHoaTiet({ page: 1, size: 1000, trangThai: 0 }),
        getAllKieuDang({ page: 1, size: 1000, trangThai: 0 }),
        getAllMauSac({ page: 1, size: 1000, trangThai: 0 }),
        getAllKichCo({ page: 1, size: 1000, trangThai: 0 }),
      ])
    chatLieuOptions.value = chatLieuRes.items.map((item: any) => ({ label: item.tenChatLieu, value: item.id }))
    thuongHieuOptions.value = thuongHieuRes.items.map((item: any) => ({ label: item.tenThuongHieu, value: item.id }))
    xuatXuOptions.value = xuatXuRes.items.map((item: any) => ({ label: item.tenXuatXu, value: item.id }))
    coAoOptions.value = coAoRes.items.map((item: any) => ({ label: item.tenCoAo, value: item.id }))
    kieuDangOptions.value = kieuDangRes?.items ? kieuDangRes.items.map((item: any) => ({ label: item.tenKieuDang, value: item.id })) : []
    tayAoOptions.value = tayAoRes.items.map((item: any) => ({ label: item.tenTayAo, value: item.id }))
    khoaOptions.value = khoaRes.items.map((item: any) => ({ label: item.tenKhoa, value: item.id }))
    hoaTietOptions.value = hoaTietRes.items.map((item: any) => ({ label: item.tenHoaTiet, value: item.id }))
    mauSacList.value = mauSacRes.items
    kichCoList.value = kichCoRes.items
  } catch (error: any) {
    window.$message.error('Không thể tải dữ liệu')
  }
}

function openMauSacModal() {
  showMauSacModal.value = true
}

function openKichCoModal() {
  showKichCoModal.value = true
}

function openQuickColorModal() {
  quickColorForm.tenMauSac = ''
  quickColorForm.maMauHex = '#A98248'
  showQuickColorModal.value = true
}

function openQuickSizeModal() {
  quickSizeForm.tenKichCo = ''
  showQuickSizeModal.value = true
}

async function handleQuickCreateColor() {
  const colorName = quickColorForm.tenMauSac.trim().replace(/\s+/g, ' ')
  if (!colorName) {
    window.$message.error('Vui lòng nhập tên màu sắc')
    return
  }
  const existingColor = mauSacList.value.find(
    item => item.tenMauSac.toLocaleLowerCase('vi-VN') === colorName.toLocaleLowerCase('vi-VN'),
  )
  if (existingColor) {
    if (!selectedMauSac.value.includes(existingColor.id)) {
      selectedMauSac.value.push(existingColor.id)
    }
    generateVariants()
    showQuickColorModal.value = false
    window.$message.info('Màu sắc đã tồn tại và đã được chọn')
    return
  }
  try {
    const res = await addMauSac({
      tenMauSac: colorName,
      maMauHex: quickColorForm.maMauHex.toUpperCase(),
    })
    await loadDropdownData()
    const createdColor = mauSacList.value.find(
      item => item.tenMauSac.toLocaleLowerCase('vi-VN') === colorName.toLocaleLowerCase('vi-VN'),
    )
    if (createdColor && !selectedMauSac.value.includes(createdColor.id)) {
      selectedMauSac.value.push(createdColor.id)
    }
    generateVariants()
    showQuickColorModal.value = false
    window.$message.success(res.message || 'Tạo màu sắc thành công')
  } catch (error: any) {
    window.$message.error(error.message || 'Không thể tạo màu sắc')
  }
}

async function handleQuickCreateSize() {
  const size = quickSizeForm.tenKichCo.toUpperCase()
  if (!standardSizeOptions.some(option => option.value === size)) {
    window.$message.error('Kích cỡ chỉ nhận XS, S, M, L, XL hoặc XXL')
    return
  }
  const existingSize = kichCoList.value.find(item => item.tenKichCo.toUpperCase() === size)
  if (existingSize) {
    if (!selectedKichCo.value.includes(existingSize.id)) {
      selectedKichCo.value.push(existingSize.id)
    }
    generateVariants()
    showQuickSizeModal.value = false
    window.$message.info('Kích cỡ đã tồn tại và đã được chọn')
    return
  }
  try {
    const res = await addKichCo({ tenKichCo: size })
    await loadDropdownData()
    const createdSize = kichCoList.value.find(item => item.tenKichCo.toUpperCase() === size)
    if (createdSize && !selectedKichCo.value.includes(createdSize.id)) {
      selectedKichCo.value.push(createdSize.id)
    }
    generateVariants()
    showQuickSizeModal.value = false
    window.$message.success(res.message || 'Tạo kích cỡ thành công')
  } catch (error: any) {
    window.$message.error(error.message || 'Không thể tạo kích cỡ')
  }
}

function confirmMauSac() {
  showMauSacModal.value = false
  generateVariants()
}

function confirmKichCo() {
  showKichCoModal.value = false
  generateVariants()
}

function removeSelectedColor(colorId: string) {
  selectedMauSac.value = selectedMauSac.value.filter(id => id !== colorId)
  generateVariants()
}

function removeSelectedSize(sizeId: string) {
  selectedKichCo.value = selectedKichCo.value.filter(id => id !== sizeId)
  generateVariants()
}

function generateVariants() {
  const newVariants: VariantItem[] = []
  for (const mauSacId of selectedMauSac.value) {
    const mauSac = mauSacList.value.find((m) => m.id === mauSacId)
    const colorImages = variants.value.find((v) => v.mauSacId === mauSacId)?.danhSachAnh || []
    for (const kichCoId of selectedKichCo.value) {
      const kichCo = kichCoList.value.find((k) => k.id === kichCoId)
      const existing = variants.value.find((v) => v.mauSacId === mauSacId && v.kichCoId === kichCoId)
      newVariants.push({
        mauSacId,
        mauSacTen: mauSac?.tenMauSac || '',
        kichCoId,
        kichCoTen: kichCo?.tenKichCo || '',
        soLuong: existing?.soLuong || 0,
        giaBan: existing?.giaBan || 0,
        danhSachAnh: existing?.danhSachAnh || [...colorImages],
        selected: existing?.selected || false,
      })
    }
  }
  variants.value = newVariants
}

const filteredVariants = computed(() => {
  if (!filterColor.value) return variants.value
  return variants.value.filter((v) => v.mauSacId === filterColor.value)
})

const groupedVariants = computed(() => {
  const groups: Record<string, VariantItem[]> = {}
  filteredVariants.value.forEach((v) => {
    if (!groups[v.mauSacTen]) {
      groups[v.mauSacTen] = []
    }
    groups[v.mauSacTen].push(v)
  })
  return groups
})

function openBulkEdit(colorId: string) {
  const colorVariants = variants.value.filter((v) => v.mauSacId === colorId && v.selected)
  if (colorVariants.length === 0) {
    window.$message.warning('Vui lòng chọn ít nhất một biến thể để sửa nhanh')
    return
  }
  bulkEditColor.value = colorId
  bulkEditData.soLuong = 0
  bulkEditData.giaBan = 0
  showBulkEditModal.value = true
}

function applyBulkEdit() {
  if (!bulkEditColor.value) return
  if (bulkEditData.soLuong === null || bulkEditData.soLuong === undefined) {
    window.$message.error('Số lượng không được để trống')
    return
  }
  if (!Number.isInteger(bulkEditData.soLuong)) {
    window.$message.error('Số lượng phải là số nguyên')
    return
  }
  if (bulkEditData.soLuong < 0 || bulkEditData.soLuong > 1_000_000) {
    window.$message.error('Số lượng phải từ 0 đến 1.000.000')
    return
  }
  if (bulkEditData.giaBan === null || bulkEditData.giaBan === undefined || bulkEditData.giaBan === 0) {
    window.$message.error('Giá bán không được để trống')
    return
  }
  if (!Number.isInteger(bulkEditData.giaBan)) {
    window.$message.error('Giá bán phải là số nguyên VNĐ')
    return
  }
  if (bulkEditData.giaBan < 0 || bulkEditData.giaBan > 1_000_000_000) {
    window.$message.error('Giá bán phải từ 1 đến 1.000.000.000 VNĐ')
    return
  }
  let count = 0
  variants.value.forEach((v) => {
    if (v.mauSacId === bulkEditColor.value && v.selected) {
      v.soLuong = bulkEditData.soLuong
      v.giaBan = bulkEditData.giaBan
      count++
    }
  })
  showBulkEditModal.value = false
  window.$message.success(`Cập nhật nhanh ${count} biến thể thành công`)
}

function getColorImages(colorId: string): string[] {
  return variants.value.find((variant) => variant.mauSacId === colorId)?.danhSachAnh || []
}

function setColorImages(colorId: string, images: string[]) {
  variants.value.forEach((variant) => {
    if (variant.mauSacId === colorId) {
      variant.danhSachAnh = [...images]
    }
  })
}

function openImageModal(colorId: string, colorName: string) {
  imageModalColorId.value = colorId
  imageModalColorName.value = colorName
  pendingImages.value = [...getColorImages(colorId)]
  const existingLibrary = imageLibraries.value[colorId] || []
  currentImageLibrary.value = Array.from(new Set([...existingLibrary, ...pendingImages.value]))
  imageLibraries.value[colorId] = [...currentImageLibrary.value]
  showImageModal.value = true
}

function triggerMultipleImageUpload() {
  const input = document.createElement('input')
  input.type = 'file'
  input.accept = 'image/*'
  input.multiple = true
  input.onchange = handleMultipleImageUpload
  input.click()
}

async function handleMultipleImageUpload(event: Event) {
  const input = event.target as HTMLInputElement
  const files = Array.from(input.files || [])
  const availableSlots = 20 - currentImageLibrary.value.length
  const selectedFiles = files.slice(0, availableSlots)
  if (!selectedFiles.length) return

  uploadingImages.value = true
  try {
    for (const file of selectedFiles) {
      const formData = new FormData()
      formData.append('file', file)
      const uploadRes = await request({
        url: '/api/v1/cloud/upload',
        method: 'POST',
        data: formData,
        headers: { 'Content-Type': 'multipart/form-data' },
      })
      const imageUrl = uploadRes.data?.url
      if (imageUrl) {
        currentImageLibrary.value.push(imageUrl)
        if (pendingImages.value.length < 5) {
          pendingImages.value.push(imageUrl)
        }
      }
    }
    if (files.length > availableSlots) {
      window.$message.warning('Thư viện của mỗi màu chứa tối đa 20 ảnh')
    }
  } catch (error: any) {
    window.$message.error(error.response?.data?.message || 'Không thể tải ảnh lên')
  } finally {
    uploadingImages.value = false
  }
}

async function removePendingImage(index: number) {
  const confirmed = await confirmAction('Xác nhận bỏ ảnh', 'Bỏ ảnh này khỏi danh sách đã chọn?')
  if (!confirmed) return
  pendingImages.value.splice(index, 1)
}

function isImageSelected(image: string): boolean {
  return pendingImages.value.includes(image)
}

function toggleLibraryImage(image: string) {
  const selectedIndex = pendingImages.value.indexOf(image)
  if (selectedIndex >= 0) {
    pendingImages.value.splice(selectedIndex, 1)
    return
  }
  if (pendingImages.value.length >= 5) {
    window.$message.warning('Mỗi màu chỉ được chọn tối đa 5 ảnh')
    return
  }
  pendingImages.value.push(image)
}

function confirmColorImages() {
  if (!imageModalColorId.value) return
  setColorImages(imageModalColorId.value, pendingImages.value)
  imageLibraries.value[imageModalColorId.value] = [...currentImageLibrary.value]
  showImageModal.value = false
}

function closeImageModal() {
  if (uploadingImages.value) return
  showImageModal.value = false
  pendingImages.value = []
  currentImageLibrary.value = []
}

async function removeVariant(index: number) {
  const variant = variants.value[index]
  if (!variant) return
  const confirmed = await confirmAction(
    'Xác nhận xóa biến thể',
    `Xóa biến thể ${variant.mauSacTen} - ${variant.kichCoTen} khỏi danh sách?`,
  )
  if (!confirmed) return
  variants.value.splice(index, 1)
}

async function handleThuongHieuChange(value: string | null) {
  if (value?.startsWith('__CREATE__')) {
    const name = value.replace('__CREATE__', '').trim()
    try {
      await addThuongHieu({ tenThuongHieu: name })
      window.$message.success('Thêm thương hiệu thành công')
      await loadDropdownData()
      thuongHieuSearch.value = ''
      const searchName = name.normalize('NFC').replace(/\s+/g, ' ').toLowerCase()
      const newItem = thuongHieuOptions.value.find((item) => item.label.normalize('NFC').replace(/\s+/g, ' ').toLowerCase() === searchName) || thuongHieuOptions.value[0]
      if (newItem) {
        form.thuongHieuId = newItem.value
      } else {
        form.thuongHieuId = null
      }
    } catch (error: any) {
      window.$message.error(error.message || 'Không thể thêm thương hiệu')
      form.thuongHieuId = null
    }
  }
}

async function handleChatLieuChange(value: string | null) {
  if (value?.startsWith('__CREATE__')) {
    const name = value.replace('__CREATE__', '').trim()
    try {
      await addChatLieu({ tenChatLieu: name })
      window.$message.success('Thêm chất liệu thành công')
      await loadDropdownData()
      chatLieuSearch.value = ''
      const searchName = name.normalize('NFC').replace(/\s+/g, ' ').toLowerCase()
      const newItem = chatLieuOptions.value.find((item) => item.label.normalize('NFC').replace(/\s+/g, ' ').toLowerCase() === searchName) || chatLieuOptions.value[0]
      if (newItem) {
        form.chatLieuId = newItem.value
      } else {
        form.chatLieuId = null
      }
    } catch (error: any) {
      window.$message.error(error.message || 'Không thể thêm chất liệu')
      form.chatLieuId = null
    }
  }
}

async function handleXuatXuChange(value: string | null) {
  if (value?.startsWith('__CREATE__')) {
    const name = value.replace('__CREATE__', '').trim()
    try {
      await addXuatXu({ tenXuatXu: name })
      window.$message.success('Thêm xuất xứ thành công')
      await loadDropdownData()
      xuatXuSearch.value = ''
      const searchName = name.normalize('NFC').replace(/\s+/g, ' ').toLowerCase()
      const newItem = xuatXuOptions.value.find((item) => item.label.normalize('NFC').replace(/\s+/g, ' ').toLowerCase() === searchName) || xuatXuOptions.value[0]
      if (newItem) {
        form.xuatXuId = newItem.value
      } else {
        form.xuatXuId = null
      }
    } catch (error: any) {
      window.$message.error(error.message || 'Không thể thêm xuất xứ')
      form.xuatXuId = null
    }
  }
}

async function handleCoAoChange(value: string | null) {
  if (value?.startsWith('__CREATE__')) {
    const name = value.replace('__CREATE__', '').trim()
    try {
      await addCoAo({ tenCoAo: name })
      window.$message.success('Thêm cổ áo thành công')
      await loadDropdownData()
      coAoSearch.value = ''
      const searchName = name.normalize('NFC').replace(/\s+/g, ' ').toLowerCase()
      const newItem = coAoOptions.value.find((item) => item.label.normalize('NFC').replace(/\s+/g, ' ').toLowerCase() === searchName) || coAoOptions.value[0]
      if (newItem) {
        form.coAoId = newItem.value
      } else {
        form.coAoId = null
      }
    } catch (error: any) {
      window.$message.error(error.message || 'Không thể thêm cổ áo')
      form.coAoId = null
    }
  }
}

async function handleKieuDangChange(value: string | null) {
  if (value?.startsWith('__CREATE__')) {
    const name = value.replace('__CREATE__', '').trim()
    try {
      await addKieuDang({ tenKieuDang: name })
      window.$message.success('Thêm kiểu dáng thành công')
      await loadDropdownData()
      kieuDangSearch.value = ''
      const searchName = name.normalize('NFC').replace(/\s+/g, ' ').toLowerCase()
      const newItem = kieuDangOptions.value.find((item) => item.label.normalize('NFC').replace(/\s+/g, ' ').toLowerCase() === searchName) || kieuDangOptions.value[0]
      if (newItem) {
        form.kieuDangId = newItem.value
      } else {
        form.kieuDangId = null
      }
    } catch (error: any) {
      window.$message.error(error.message || 'Không thể thêm kiểu dáng')
      form.kieuDangId = null
    }
  }
}

async function handleTayAoChange(value: string | null) {
  if (value?.startsWith('__CREATE__')) {
    const name = value.replace('__CREATE__', '').trim()
    try {
      await addTayAo({ tenTayAo: name })
      window.$message.success('Thêm tay áo thành công')
      await loadDropdownData()
      tayAoSearch.value = ''
      const searchName = name.normalize('NFC').replace(/\s+/g, ' ').toLowerCase()
      const newItem = tayAoOptions.value.find((item) => item.label.normalize('NFC').replace(/\s+/g, ' ').toLowerCase() === searchName) || tayAoOptions.value[0]
      if (newItem) {
        form.tayAoId = newItem.value
      } else {
        form.tayAoId = null
      }
    } catch (error: any) {
      window.$message.error(error.message || 'Không thể thêm tay áo')
      form.tayAoId = null
    }
  }
}

async function handleKhoaChange(value: string | null) {
  if (value?.startsWith('__CREATE__')) {
    const name = value.replace('__CREATE__', '').trim()
    try {
      await addKhoa({ tenKhoa: name })
      window.$message.success('Thêm khoá thành công')
      await loadDropdownData()
      khoaSearch.value = ''
      const searchName = name.normalize('NFC').replace(/\s+/g, ' ').toLowerCase()
      const newItem = khoaOptions.value.find((item) => item.label.normalize('NFC').replace(/\s+/g, ' ').toLowerCase() === searchName) || khoaOptions.value[0]
      if (newItem) {
        form.khoaId = newItem.value
      } else {
        form.khoaId = null
      }
    } catch (error: any) {
      window.$message.error(error.message || 'Không thể thêm khoá')
      form.khoaId = null
    }
  }
}

async function handleHoaTietChange(value: string | null) {
  if (value?.startsWith('__CREATE__')) {
    const name = value.replace('__CREATE__', '').trim()
    try {
      await addHoaTiet({ tenHoaTiet: name })
      window.$message.success('Thêm hoạ tiết thành công')
      await loadDropdownData()
      hoaTietSearch.value = ''
      const searchName = name.normalize('NFC').replace(/\s+/g, ' ').toLowerCase()
      const newItem = hoaTietOptions.value.find((item) => item.label.normalize('NFC').replace(/\s+/g, ' ').toLowerCase() === searchName) || hoaTietOptions.value[0]
      if (newItem) {
        form.hoaTietId = newItem.value
      } else {
        form.hoaTietId = null
      }
    } catch (error: any) {
      window.$message.error(error.message || 'Không thể thêm hoạ tiết')
      form.hoaTietId = null
    }
  }
}

async function handleSubmit() {
  normalizeGeneralInformation()
  await formRef.value?.validate()
  if (variants.value.length === 0) {
    window.$message.error('Vui lòng thêm ít nhất một biến thể sản phẩm')
    return
  }
  for (const variant of variants.value) {
    const variantLabel = `${variant.mauSacTen} - ${variant.kichCoTen}`
    if (variant.soLuong === null || variant.soLuong === undefined) {
      window.$message.error(`${variantLabel}: số lượng không được để trống`)
      return
    }
    if (!Number.isInteger(variant.soLuong)) {
      window.$message.error(`${variantLabel}: số lượng phải là số nguyên`)
      return
    }
    if (variant.soLuong < 0 || variant.soLuong > 1_000_000) {
      window.$message.error(`${variantLabel}: số lượng phải từ 0 đến 1.000.000`)
      return
    }
    if (variant.giaBan === null || variant.giaBan === undefined || variant.giaBan === 0) {
      window.$message.error(`${variantLabel}: giá bán không được để trống`)
      return
    }
    if (!Number.isInteger(variant.giaBan)) {
      window.$message.error(`${variantLabel}: giá bán phải là số nguyên VNĐ`)
      return
    }
    if (variant.giaBan < 0 || variant.giaBan > 1_000_000_000) {
      window.$message.error(`${variantLabel}: giá bán phải từ 1 đến 1.000.000.000 VNĐ`)
      return
    }
  }
  const confirmed = await confirmAction(
    'Xác nhận tạo sản phẩm',
    `Tạo sản phẩm "${form.tenSanPham}" với ${variants.value.length} biến thể?`,
  )
  if (!confirmed) return

  const chiTietList: ChiTietSanPhamRequest[] = variants.value.map((variant) => ({
    mauSacId: variant.mauSacId,
    kichCoId: variant.kichCoId,
    soLuong: variant.soLuong,
    giaBan: variant.giaBan,
    danhSachAnh: variant.danhSachAnh,
  }))
  const productRequest: AddSanPhamRequest = {
    tenSanPham: normalizeProductName(form.tenSanPham),
    moTa: form.moTa.trim(),
    thuongHieuId: form.thuongHieuId || undefined,
    xuatXuId: form.xuatXuId || undefined,
    chatLieuId: form.chatLieuId || undefined,
    coAoId: form.coAoId || undefined,
    kieuDangId: form.kieuDangId || undefined,
    tayAoId: form.tayAoId || undefined,
    khoaId: form.khoaId || undefined,
    hoaTietId: form.hoaTietId || undefined,
    chiTietList,
  }

  loading.value = true
  try {
    const existingProduct = await findExistingProductByName(productRequest.tenSanPham)
    if (existingProduct) {
      await confirmUpdateExistingProduct(productRequest, existingProduct)
      return
    }

    const res = await addSanPham(productRequest)
    window.$message.success(res.message || 'Tạo sản phẩm thành công')
    router.push('/san-pham/danh-sach')
  } catch (error: any) {
    if (isDuplicateProductNameError(error.message)) {
      await confirmUpdateExistingProduct(productRequest)
      return
    }
    window.$message.error(error.message || 'Không thể tạo sản phẩm')
  } finally {
    loading.value = false
  }
}

function handleCancel() {
  router.push('/san-pham/danh-sach')
}

onMounted(() => {
  loadDropdownData()
})
</script>

<template>
  <div class="flex flex-col p-4 bg-gray-50 min-h-screen">
    <div class="mb-4 flex items-center gap-3">
      <NButton circle @click="router.back()">
        <template #icon>
          <NIcon>
            <ArrowLeft />
          </NIcon>
        </template>
      </NButton>
      <h1 class="text-2xl font-bold text-gray-800 tracking-tight m-0">Thêm sản phẩm</h1>
    </div>

    <NCard class="form-card" :bordered="false" title="THÔNG TIN CHUNG">
      <NForm ref="formRef" :model="form" :rules="rules" label-placement="top">
        <NFormItem label="Tên sản phẩm" path="tenSanPham">
          <NInput v-model:value="form.tenSanPham" placeholder="Nhập tên sản phẩm"
            @blur="form.tenSanPham = normalizeProductName(form.tenSanPham)" />
        </NFormItem>
        <div class="form-grid">
          <NFormItem label="Thương hiệu" path="thuongHieuId">
            <NSelect v-model:value="form.thuongHieuId" :options="thuongHieuOptionsWithAdd" filterable clearable
              placeholder="Tìm hoặc chọn thương hiệu..." @search="(value) => (thuongHieuSearch = value)"
              @update:value="handleThuongHieuChange" />
          </NFormItem>
          <NFormItem label="Chất liệu" path="chatLieuId">
            <NSelect v-model:value="form.chatLieuId" :options="chatLieuOptionsWithAdd" filterable clearable
              placeholder="Tìm hoặc chọn chất liệu..." @search="(value) => (chatLieuSearch = value)"
              @update:value="handleChatLieuChange" />
          </NFormItem>
        </div>
        <div class="form-grid">
          <NFormItem label="Cổ áo" path="coAoId">
            <NSelect v-model:value="form.coAoId" :options="coAoOptionsWithAdd" filterable clearable
              placeholder="Tìm hoặc chọn cổ áo..." @search="(value) => (coAoSearch = value)"
              @update:value="handleCoAoChange" />
          </NFormItem>
          <NFormItem label="Kiểu dáng" path="kieuDangId">
            <NSelect v-model:value="form.kieuDangId" :options="kieuDangOptionsWithAdd" filterable clearable
              placeholder="Tìm hoặc chọn kiểu dáng..." @search="(value) => (kieuDangSearch = value)"
              @update:value="handleKieuDangChange" />
          </NFormItem>
        </div>
        <div class="form-grid">
          <NFormItem label="Tay áo" path="tayAoId">
            <NSelect v-model:value="form.tayAoId" :options="tayAoOptionsWithAdd" filterable clearable
              placeholder="Tìm hoặc chọn tay áo..." @search="(value) => (tayAoSearch = value)"
              @update:value="handleTayAoChange" />
          </NFormItem>
          <NFormItem label="Xuất xứ" path="xuatXuId">
            <NSelect v-model:value="form.xuatXuId" :options="xuatXuOptionsWithAdd" filterable clearable
              placeholder="Tìm hoặc chọn xuất xứ..." @search="(value) => (xuatXuSearch = value)"
              @update:value="handleXuatXuChange" />
          </NFormItem>
        </div>
        <div class="form-grid">
          <NFormItem label="Khoá" path="khoaId">
            <NSelect v-model:value="form.khoaId" :options="khoaOptionsWithAdd" filterable clearable
              placeholder="Tìm hoặc chọn khoá..." @search="(value) => (khoaSearch = value)"
              @update:value="handleKhoaChange" />
          </NFormItem>
                  <NFormItem label="Hoạ tiết" path="hoaTietId">
          <NSelect v-model:value="form.hoaTietId" :options="hoaTietOptionsWithAdd" filterable clearable
            placeholder="Tìm hoặc chọn hoạ tiết..." @search="(value) => (hoaTietSearch = value)"
            @update:value="handleHoaTietChange" />
        </NFormItem>
        </div>
        <NFormItem label="Mô tả sản phẩm" path="moTa">
          <NInput v-model:value="form.moTa" type="textarea" :rows="4" placeholder="Nhập mô tả chi tiết..."
            maxlength="255" show-count
            @blur="form.moTa = form.moTa.trim().replace(/[ \t]+/g, ' ')" />
        </NFormItem>
      </NForm>
    </NCard>

    <NCard class="variant-card" :bordered="false" title="MÀU SẮC & KÍCH CỠ">
      <div class="variant-selector">
        <div class="selector-row">
          <div class="selector-label">Màu sắc:</div>
          <div class="selector-tags">
            <NTag v-for="id in selectedMauSac" :key="id" closable @close="removeSelectedColor(id)">
              <div style="display: flex; align-items: center; gap: 6px;">
                <div
                  :style="{ backgroundColor: mauSacList.find((m) => m.id === id)?.maMauHex || '#ccc', width: '14px', height: '14px', borderRadius: '50%', border: '1px solid #e5e7eb' }">
                </div>
                {{mauSacList.find((m) => m.id === id)?.tenMauSac}}
              </div>
            </NTag>
            <NButton size="small" @click="openMauSacModal">
              <template #icon>
                <NIcon>
                  <Add />
                </NIcon>
              </template>
            </NButton>
          </div>
        </div>
        <div class="selector-row">
          <div class="selector-label">Kích cỡ:</div>
          <div class="selector-tags">
            <NTag v-for="id in selectedKichCo" :key="id" closable @close="removeSelectedSize(id)">
              {{kichCoList.find((k) => k.id === id)?.tenKichCo}}
            </NTag>
            <NButton size="small" @click="openKichCoModal">
              <template #icon>
                <NIcon>
                  <Add />
                </NIcon>
              </template>
            </NButton>
          </div>
        </div>
      </div>
    </NCard>

    <div v-if="variants.length > 0" class="variants-section">
      <div class="filter-bar">
        <NSelect v-model:value="filterColor" :options="[
          { label: 'Tất cả màu', value: null },
          ...selectedMauSac.map((id) => ({
            label: mauSacList.find((m) => m.id === id)?.tenMauSac || '',
            value: id,
          })),
        ]" placeholder="Lọc theo màu" style="width: 200px" />
      </div>

      <div v-for="(items, colorName) in groupedVariants" :key="colorName" class="color-group">
        <NCard :bordered="false" class="color-group-card">
          <template #header>
            <div class="color-group-header">
              <span class="color-group-title" style="display: flex; align-items: center; gap: 8px;">
                Danh sách sản phẩm màu {{ colorName }}
                <div
                  :style="{ backgroundColor: mauSacList.find((m) => m.id === items[0].mauSacId)?.maMauHex || '#ccc', width: '16px', height: '16px', borderRadius: '50%', border: '1px solid #e5e7eb' }">
                </div>
              </span>
              <NSpace>
                <NButton size="small" @click="openBulkEdit(items[0].mauSacId)">Khôi phục</NButton>
                <NButton size="small" color="#A88148" @click="openBulkEdit(items[0].mauSacId)">
                  Sửa nhanh ({{ getSelectedCountInColor(items[0].mauSacId) }})
                </NButton>
              </NSpace>
            </div>
          </template>
          <div class="color-group-content">
            <div class="variant-table">
              <div class="variant-table-header">
                <div class="col-checkbox">
                  <NCheckbox :checked="isAllSelectedInColor(items[0].mauSacId)"
                    @update:checked="() => toggleAllInColor(items[0].mauSacId)" />
                </div>
                <div class="col-size">Kích cỡ</div>
                <div class="col-qty">Số lượng</div>
                <div class="col-price">Giá bán (VNĐ)</div>
                <div class="col-image">Xóa</div>
              </div>
              <div v-for="(item, index) in items" :key="index" class="variant-table-row">
                <div class="col-checkbox">
                  <NCheckbox v-model:checked="item.selected" />
                </div>
                <div class="col-size">{{ item.kichCoTen }}</div>
                <div class="col-qty">
                  <NInputNumber v-model:value="item.soLuong" :min="0" :max="1000000" :precision="0"
                    :format="formatMoneyInput" :parse="parseMoneyInput" size="small"
                    style="width: 100%" />
                </div>
                <div class="col-price">
                  <NInputNumber v-model:value="item.giaBan" :min="0" :max="1000000000" :format="formatMoneyInput"
                    :parse="parseMoneyInput" size="small" style="width: 100%" />
                </div>
                <div class="col-image">
                  <NButton size="small" quaternary circle @click="removeVariant(variants.indexOf(item))">
                    <template #icon>
                      <NIcon color="#ef4444">
                        <TrashCan />
                      </NIcon>
                    </template>
                  </NButton>
                </div>
              </div>
            </div>
            <div class="color-image-panel">
              <span class="color-image-label">Ảnh sản phẩm màu {{ colorName }}</span>
              <div class="color-image-body">
                <div v-if="getColorImages(items[0].mauSacId).length" class="color-image-preview"
                  title="Bấm để quản lý ảnh" @click="openImageModal(items[0].mauSacId, String(colorName))">
                  <div v-for="slotIndex in 5" :key="slotIndex" class="color-image-tile"
                    :class="{ empty: !getColorImages(items[0].mauSacId)[slotIndex - 1] }">
                    <img v-if="getColorImages(items[0].mauSacId)[slotIndex - 1]"
                      :src="getColorImages(items[0].mauSacId)[slotIndex - 1]"
                      :alt="`Ảnh ${slotIndex} màu ${colorName}`" />
                    <span v-else>+</span>
                  </div>
                  <span class="color-image-count">{{ getColorImages(items[0].mauSacId).length }} ảnh</span>
                </div>
                <div v-else class="color-image-placeholder"
                  @click="openImageModal(items[0].mauSacId, String(colorName))">
                  Chọn ảnh
                </div>
              </div>
            </div>
          </div>
        </NCard>
      </div>
    </div>

    <div class="form-actions">
      <NSpace justify="end">
        <NButton @click="handleCancel">Huỷ bỏ</NButton>
        <NButton class="gold-button" :loading="loading" @click="handleSubmit">Hoàn tất</NButton>
      </NSpace>
    </div>

    <NModal v-model:show="showMauSacModal" preset="card" title="Chọn Màu sắc" style="width: 600px">
      <div class="attribute-modal-toolbar">
        <NButton color="#A88148" @click="openQuickColorModal">
          <template #icon>
            <NIcon>
              <Add />
            </NIcon>
          </template>
          Thêm nhanh màu sắc
        </NButton>
      </div>
      <div class="color-grid">
        <div v-for="mauSac in mauSacList" :key="mauSac.id"
          class="color-item flex flex-col items-center justify-center gap-2"
          :class="{ selected: selectedMauSac.includes(mauSac.id) }" @click="
            selectedMauSac.includes(mauSac.id)
              ? (selectedMauSac = selectedMauSac.filter((i) => i !== mauSac.id))
              : selectedMauSac.push(mauSac.id)
            ">
          <div
            :style="{ backgroundColor: mauSac.maMauHex || '#ccc', width: '20px', height: '20px', borderRadius: '50%', border: '1px solid #e5e7eb' }">
          </div>
          <span>{{ mauSac.tenMauSac }}</span>
        </div>
      </div>
      <template #footer>
        <NSpace justify="end">
          <NButton @click="showMauSacModal = false">Đóng</NButton>
          <NButton class="gold-button" @click="confirmMauSac">Xác nhận</NButton>
        </NSpace>
      </template>
    </NModal>

    <NModal v-model:show="showKichCoModal" preset="card" title="Chọn Kích cỡ" style="width: 600px">
      <div class="attribute-modal-toolbar">
        <NButton color="#A88148" @click="openQuickSizeModal">
          <template #icon>
            <NIcon>
              <Add />
            </NIcon>
          </template>
          Thêm nhanh kích cỡ
        </NButton>
      </div>
      <div class="size-grid">
        <div v-for="kichCo in kichCoList" :key="kichCo.id" class="size-item"
          :class="{ selected: selectedKichCo.includes(kichCo.id) }" @click="
            selectedKichCo.includes(kichCo.id)
              ? (selectedKichCo = selectedKichCo.filter((i) => i !== kichCo.id))
              : selectedKichCo.push(kichCo.id)
            ">
          {{ kichCo.tenKichCo }}
        </div>
      </div>
      <template #footer>
        <NSpace justify="end">
          <NButton @click="showKichCoModal = false">Đóng</NButton>
          <NButton class="gold-button" @click="confirmKichCo">Xác nhận</NButton>
        </NSpace>
      </template>
    </NModal>

    <NModal v-model:show="showQuickColorModal" preset="card" title="Thêm nhanh màu sắc"
      :style="{ width: '380px', maxWidth: 'calc(100vw - 32px)' }">
      <NForm label-placement="top">
        <NFormItem label="Tên màu" required>
          <NInput v-model:value="quickColorForm.tenMauSac" placeholder="Nhập tên màu" />
        </NFormItem>
        <NFormItem label="Màu sắc" required>
          <NColorPicker v-model:value="quickColorForm.maMauHex" :show-alpha="false" />
        </NFormItem>
      </NForm>
      <template #footer>
        <NSpace justify="end">
          <NButton @click="showQuickColorModal = false">Hủy</NButton>
          <NButton class="gold-button" @click="handleQuickCreateColor">Thêm màu</NButton>
        </NSpace>
      </template>
    </NModal>

    <NModal v-model:show="showQuickSizeModal" preset="card" title="Thêm nhanh kích cỡ"
      :style="{ width: '360px', maxWidth: 'calc(100vw - 32px)' }">
      <NForm label-placement="top">
        <NFormItem label="Kích cỡ" required>
          <NSelect v-model:value="quickSizeForm.tenKichCo" :options="standardSizeOptions"
            placeholder="Chọn XS, S, M, L, XL hoặc XXL" />
        </NFormItem>
      </NForm>
      <template #footer>
        <NSpace justify="end">
          <NButton @click="showQuickSizeModal = false">Hủy</NButton>
          <NButton class="gold-button" @click="handleQuickCreateSize">Thêm kích cỡ</NButton>
        </NSpace>
      </template>
    </NModal>

    <NModal v-model:show="showBulkEditModal" preset="card"
      :title="`Cập nhật nhanh: Màu ${bulkEditColor ? mauSacList.find(m => m.id === bulkEditColor)?.tenMauSac : ''}`"
      style="width: 400px">
      <div class="bulk-edit-form">
        <div class="bulk-edit-note">Đang áp dụng cho {{ bulkEditColor ? getSelectedCountInColor(bulkEditColor) : 0 }}
          phân
          loại.</div>
        <NFormItem label="Số lượng">
          <NInputNumber v-model:value="bulkEditData.soLuong" :min="0" :max="1000000" :precision="0"
            :format="formatMoneyInput" :parse="parseMoneyInput"
            style="width: 100%" />
        </NFormItem>
        <NFormItem label="Giá bán">
          <NInputNumber v-model:value="bulkEditData.giaBan" :min="0" :max="1000000000" :format="formatMoneyInput"
            :parse="parseMoneyInput" style="width: 100%" />
        </NFormItem>
      </div>
      <template #footer>
        <NSpace justify="end">
          <NButton @click="showBulkEditModal = false">Đóng</NButton>
          <NButton class="gold-button" @click="applyBulkEdit">Áp dụng</NButton>
        </NSpace>
      </template>
    </NModal>

    <NModal v-model:show="showImageModal" preset="card" :title="`Quản lý ảnh cho màu: ${imageModalColorName}`"
      class="image-manager-modal" style="width: 600px; max-width: calc(100vw - 32px)" :mask-closable="false"
      :closable="!uploadingImages" :close-on-esc="!uploadingImages" @close="closeImageModal">
      <div class="image-manager-summary">
        <strong>Ảnh đã chọn ({{ pendingImages.length }}/5)</strong>
      </div>

      <div v-if="pendingImages.length" class="selected-image-grid">
        <div v-for="(image, index) in pendingImages" :key="`${image.slice(-20)}-${index}`" class="selected-image-item">
          <img :src="image" :alt="`Ảnh ${index + 1} của màu ${imageModalColorName}`" />
          <span v-if="index === 0" class="main-image-indicator">Chính</span>
          <button class="remove-selected-image" type="button" title="Bỏ chọn ảnh"
            @click="removePendingImage(index)">×</button>
        </div>
      </div>
      <div v-else class="empty-selected-state">Chưa chọn ảnh nào</div>

      <div class="image-library-header">
        <strong>Thư viện ảnh</strong>
        <NButton class="gold-button" size="small" :loading="uploadingImages"
          :disabled="currentImageLibrary.length >= 20" @click="triggerMultipleImageUpload">
          <template #icon>
            <NIcon>
              <Add />
            </NIcon>
          </template>
          Tải ảnh mới
        </NButton>
      </div>

      <div v-if="currentImageLibrary.length" class="image-library-grid">
        <button v-for="(image, index) in currentImageLibrary" :key="`${image.slice(-20)}-library-${index}`"
          type="button" class="library-image-item" :class="{ selected: isImageSelected(image) }"
          @click="toggleLibraryImage(image)">
          <img :src="image" :alt="`Ảnh thư viện ${index + 1}`" />
          <span v-if="isImageSelected(image)" class="library-selected-mark">✓</span>
        </button>
      </div>
      <div v-else class="empty-library-state">Chưa có ảnh trong thư viện</div>

      <template #footer>
        <NSpace justify="end">
          <NButton :disabled="uploadingImages" @click="closeImageModal">Hủy</NButton>
          <NButton class="gold-button" :disabled="uploadingImages" @click="confirmColorImages">Xác nhận</NButton>
        </NSpace>
      </template>
    </NModal>
  </div>
</template>

<style scoped>
.attribute-modal-toolbar {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 16px;
}

.them-san-pham-page {
  min-height: 100%;
  padding: 24px;
  background: #f4f6f9;
}

.page-header {
  margin-bottom: 18px;
}

.page-header h1 {
  margin: 0;
  color: #111827;
  font-size: 22px;
  font-weight: 800;
}

.form-card,
.variant-card {
  margin-bottom: 16px;
  border-radius: 8px;
  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.06);
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.variant-selector {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.selector-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.selector-label {
  min-width: 80px;
  font-weight: 600;
  color: #111827;
}

.selector-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  flex: 1;
}

.filter-bar {
  margin-bottom: 16px;
}

.variants-section {
  margin-bottom: 16px;
}

.color-group {
  margin-bottom: 16px;
}

.color-group-card {
  border-radius: 8px;
  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.06);
}

.color-group-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
}

.color-group-title {
  font-weight: 700;
  color: #111827;
}

.color-group-content {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.color-image-panel {
  width: 100%;
  border-top: 1px solid #e5e7eb;
  padding-top: 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.color-image-label {
  display: flex;
  align-items: center;
  justify-content: flex-start;
  color: #475569;
  font-size: 13px;
  font-weight: 600;
}

.color-image-body {
  position: relative;
  width: 100%;
}

.color-image-placeholder,
.color-image-preview {
  width: 100%;
  flex: none;
  border-radius: 6px;
  cursor: pointer;
}

.color-image-placeholder {
  height: 150px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2px dashed #d1d5db;
  color: #9ca3af;
  font-size: 12px;
}

.color-image-placeholder:hover,
.color-image-preview:hover {
  border-color: #a98248;
}

.color-image-preview {
  min-height: 150px;
  padding: 10px;
  border: 2px solid #e5e7eb;
  background: #fff;
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 10px;
  position: relative;
}

.color-image-tile {
  min-width: 0;
  aspect-ratio: 1 / 1;
  overflow: hidden;
  border: 1px solid #e5e7eb;
  border-radius: 6px;
  background: #f8fafc;
}

.color-image-tile img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.color-image-tile.empty {
  display: flex;
  align-items: center;
  justify-content: center;
  border-style: dashed;
  color: #a98248;
  font-size: 24px;
  font-weight: 500;
}

.color-image-count {
  position: absolute;
  right: 8px;
  bottom: 8px;
  padding: 3px 8px;
  border-radius: 12px;
  background: rgba(17, 24, 39, 0.78);
  color: #fff;
  font-size: 12px;
  font-weight: 600;
}

.image-manager-summary,
.image-library-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.image-manager-summary {
  padding-bottom: 10px;
}

.selected-image-grid {
  min-height: 72px;
  padding-bottom: 18px;
  border-bottom: 1px solid #e5e7eb;
  display: flex;
  align-items: flex-start;
  gap: 8px;
}

.selected-image-item {
  position: relative;
  width: 58px;
  height: 58px;
  flex: 0 0 58px;
  overflow: hidden;
  border: 1px solid #d1d5db;
  border-radius: 4px;
  background: #f8fafc;
}

.selected-image-item:first-child {
  border-color: #a98248;
}

.selected-image-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.main-image-indicator {
  position: absolute;
  bottom: 2px;
  left: 2px;
  padding: 1px 4px;
  border-radius: 3px;
  background: rgba(169, 130, 72, 0.9);
  color: #fff;
  font-size: 9px;
}

.remove-selected-image {
  position: absolute;
  top: 2px;
  right: 2px;
  width: 16px;
  height: 16px;
  padding: 0;
  border: 0;
  border-radius: 50%;
  background: rgba(17, 24, 39, 0.72);
  color: #fff;
  cursor: pointer;
  font-size: 13px;
  line-height: 15px;
}

.empty-selected-state {
  height: 72px;
  border-bottom: 1px solid #e5e7eb;
  display: flex;
  align-items: center;
  color: #94a3b8;
  font-size: 13px;
}

.image-library-header {
  padding: 14px 0 10px;
}

.image-library-grid {
  min-height: 110px;
  display: grid;
  grid-template-columns: repeat(4, 92px);
  gap: 10px;
}

.library-image-item {
  position: relative;
  width: 92px;
  height: 92px;
  padding: 0;
  overflow: hidden;
  border: 2px solid transparent;
  border-radius: 5px;
  background: #f8fafc;
  cursor: pointer;
}

.library-image-item:hover {
  border-color: #d6b784;
}

.library-image-item.selected {
  border-color: #a98248;
  box-shadow: 0 0 0 1px rgba(169, 130, 72, 0.18);
}

.library-image-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.library-selected-mark {
  position: absolute;
  top: 4px;
  right: 4px;
  width: 17px;
  height: 17px;
  border-radius: 50%;
  background: #a98248;
  color: #fff;
  font-size: 11px;
  line-height: 17px;
  text-align: center;
}

.empty-library-state {
  min-height: 110px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #94a3b8;
  font-size: 13px;
}

.variant-table {
  display: flex;
  flex-direction: column;
}

.variant-table-header,
.variant-table-row {
  display: grid;
  grid-template-columns: 44px 70px minmax(100px, 1fr) minmax(120px, 1.2fr) 52px;
  gap: 12px;
  align-items: center;
  padding: 12px 0;
}

.variant-table-header {
  font-weight: 600;
  color: #475569;
  border-bottom: 1px solid #e5e7eb;
}

.variant-table-row {
  border-bottom: 1px solid #f1f5f9;
}

.col-checkbox {
  text-align: center;
}

.col-size {
  font-weight: 600;
}

.col-qty,
.col-price {
  display: flex;
  align-items: center;
}

.col-image {
  display: flex;
  justify-content: center;
}

.form-actions {
  margin-top: 24px;
}

.color-grid,
.size-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
  gap: 12px;
}

.color-item,
.size-item {
  padding: 12px 16px;
  border: 2px solid #e5e7eb;
  border-radius: 8px;
  text-align: center;
  cursor: pointer;
  transition: all 0.2s;
  font-weight: 500;
}

.color-item:hover,
.size-item:hover {
  border-color: #a98248;
  background: #fff7ed;
}

.color-item.selected,
.size-item.selected {
  border-color: #a98248;
  background: #a98248;
  color: #fff;
}

.bulk-edit-form {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.bulk-edit-note {
  padding: 12px;
  background: #f0f9ff;
  border-radius: 6px;
  color: #0369a1;
  font-size: 13px;
}

.gold-button {
  background-color: #a98248;
  border-color: #a98248;
  color: #fff;
  font-weight: 600;
}

.gold-button:hover,
.gold-button:focus {
  background-color: #b89158;
  border-color: #b89158;
  color: #fff;
}

.gold-button:active {
  background-color: #92723f;
  border-color: #92723f;
  color: #fff;
}

@media (max-width: 1200px) {
  .form-grid {
    grid-template-columns: 1fr;
  }

  .variant-table-header,
  .variant-table-row {
    grid-template-columns: 40px 64px minmax(90px, 1fr) minmax(110px, 1.2fr) 46px;
    gap: 8px;
  }
}

@media (max-width: 992px) {
  .image-library-grid {
    grid-template-columns: repeat(3, 82px);
  }

  .library-image-item {
    width: 82px;
    height: 82px;
  }
}

@media (max-width: 640px) {
  .color-group-header {
    align-items: flex-start;
    flex-direction: column;
  }

  .variant-table {
    overflow-x: auto;
  }

  .variant-table-header,
  .variant-table-row {
    min-width: 650px;
  }
}
</style>
