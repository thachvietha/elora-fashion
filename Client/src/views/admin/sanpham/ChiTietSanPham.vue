<script setup lang="tsx">
import { onMounted, reactive, ref, watch, nextTick, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  NButton,
  NCard,
  NDataTable,
  NForm,
  NFormItem,
  NIcon,
  NImage,
  NInput,
  NInputNumber,
  NModal,
  NPagination,
  NSelect,
  NSlider,
  NSpace,
  NTag,
  NTooltip,
  NUpload,
  type UploadFileInfo,
} from 'naive-ui'
import { ArrowLeft, QrCode, Reset, View, Add, CloudUpload, Camera } from '@vicons/carbon'
import { BrowserQRCodeReader } from '@zxing/library'
import {
  getAllSanPhamChiTiet,
  addSanPhamChiTiet,
  getSanPhamChiTietDetail,
  updateSanPhamChiTiet,
  type SanPhamChiTietResponse,
  type SanPhamChiTietDetailResponse,
  type AddSanPhamChiTietRequest,
  type UpdateSanPhamChiTietRequest,
} from '@/service/api/admin/sanpham'
import { getAllMauSac } from '@/service/api/admin/mausac'
import { getAllKichCo } from '@/service/api/admin/kichco'
import { getAllThuongHieu } from '@/service/api/admin/thuonghieu'
import { getAllChatLieu } from '@/service/api/admin/chatlieu'
import { getAllCoAo } from '@/service/api/admin/coao'
import { getAllTayAo } from '@/service/api/admin/tayao'
import { getAllXuatXu } from '@/service/api/admin/xuatxu'
import { getAllKhoa } from '@/service/api/admin/khoa'
import request from '@/service/request'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const sanPhamId = route.params.id as string

const tableData = ref<SanPhamChiTietResponse[]>([])
const totalItems = ref(0)
const currentPage = ref(1)
const pageSize = ref(5)

const mauSacOptions = ref<Array<{ label: string; value: string }>>([])
const kichCoOptions = ref<Array<{ label: string; value: string }>>([])
const thuongHieuOptions = ref<Array<{ label: string; value: string }>>([])
const chatLieuOptions = ref<Array<{ label: string; value: string }>>([])
const coAoOptions = ref<Array<{ label: string; value: string }>>([])
const tayAoOptions = ref<Array<{ label: string; value: string }>>([])
const xuatXuOptions = ref<Array<{ label: string; value: string }>>([])
const khoaOptions = ref<Array<{ label: string; value: string }>>([])

const filters = reactive({
  keyword: '',
  mauSacId: null as string | null,
  kichCoId: null as string | null,
  giaRange: [0, 300000] as [number, number],
})

// Tabs for status filtering
const activeTab = ref<number | ''>('')
const tabs = [
  { label: 'Tất cả', value: '' as const },
  { label: 'Kinh doanh', value: 0 },
  { label: 'Ngừng kinh doanh', value: 1 },
]

// Modal thêm biến thể
const showAddModal = ref(false)
const addForm = reactive<AddSanPhamChiTietRequest>({
  mauSacId: '',
  kichCoId: '',
  soLuong: 0,
  giaNhap: 0,
  giaBan: 0,
  anhSanPham: '',
})
const addFileList = ref<UploadFileInfo[]>([])

// Modal xem chi tiết biến thể
const showDetailModal = ref(false)
const detailForm = ref<SanPhamChiTietDetailResponse | null>(null)
const updateForm = reactive<UpdateSanPhamChiTietRequest>({})
const detailFileList = ref<UploadFileInfo[]>([])

function statusLabel(status: number) {
  return status === 0 ? 'Kinh doanh' : 'Ngừng kinh doanh'
}

function formatCurrency(value: number) {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value)
}

function buildQueryParams(page?: number) {
  const params: any = {}
  if (page) {
    params.page = page
    params.size = pageSize.value
  }
  if (filters.keyword.trim()) params.keyword = filters.keyword.trim()
  if (filters.mauSacId) params.mauSacId = filters.mauSacId
  if (filters.kichCoId) params.kichCoId = filters.kichCoId
  if (activeTab.value !== '') params.trangThai = activeTab.value
  params.giaMin = filters.giaRange[0]
  params.giaMax = filters.giaRange[1]
  return params
}

async function fetchData(page = 1) {
  loading.value = true
  try {
    const res = await getAllSanPhamChiTiet(sanPhamId, buildQueryParams(page))
    tableData.value = res.items
    totalItems.value = res.totalItems
    currentPage.value = res.currentPage
  } catch (error: any) {
    tableData.value = []
    window.$message.error(error.message || 'Không thể tải danh sách chi tiết sản phẩm')
  } finally {
    loading.value = false
  }
}

async function loadDropdownData() {
  try {
    const [mauSacRes, kichCoRes, thuongHieuRes, chatLieuRes, coAoRes, tayAoRes, xuatXuRes, khoaRes] = await Promise.all([
      getAllMauSac({ page: 1, size: 1000, trangThai: 0 }),
      getAllKichCo({ page: 1, size: 1000, trangThai: 0 }),
      getAllThuongHieu({ page: 1, size: 1000, trangThai: 0 }),
      getAllChatLieu({ page: 1, size: 1000, trangThai: 0 }),
      getAllCoAo({ page: 1, size: 1000, trangThai: 0 }),
      getAllTayAo({ page: 1, size: 1000, trangThai: 0 }),
      getAllXuatXu({ page: 1, size: 1000, trangThai: 0 }),
      getAllKhoa({ page: 1, size: 1000, trangThai: 0 }),
    ])
    mauSacOptions.value = mauSacRes.items.map((item: any) => ({
      label: item.tenMauSac,
      value: item.id,
    }))
    kichCoOptions.value = kichCoRes.items.map((item: any) => ({
      label: item.tenKichCo,
      value: item.id,
    }))
    thuongHieuOptions.value = thuongHieuRes.items.map((item: any) => ({
      label: item.tenThuongHieu,
      value: item.id,
    }))
    chatLieuOptions.value = chatLieuRes.items.map((item: any) => ({
      label: item.tenChatLieu,
      value: item.id,
    }))
    coAoOptions.value = coAoRes.items.map((item: any) => ({
      label: item.tenCoAo,
      value: item.id,
    }))
    tayAoOptions.value = tayAoRes.items.map((item: any) => ({
      label: item.tenTayAo,
      value: item.id,
    }))
    xuatXuOptions.value = xuatXuRes.items.map((item: any) => ({
      label: item.tenXuatXu,
      value: item.id,
    }))
    khoaOptions.value = khoaRes.items.map((item: any) => ({
      label: item.tenKhoa,
      value: item.id,
    }))
  } catch (error: any) {
    window.$message.error('Không thể tải dữ liệu bộ lọc')
  }
}

watch(
  () => [filters.keyword, filters.mauSacId, filters.kichCoId, filters.giaRange, activeTab.value],
  () => {
    fetchData(1)
  },
  { deep: true }
)

function resetFilters() {
  filters.keyword = ''
  filters.mauSacId = null
  filters.kichCoId = null
  filters.giaRange = [0, 300000]
  activeTab.value = ''
  fetchData(1)
}

function handleBack() {
  router.push('/san-pham')
}

function handleAddVariant() {
  addForm.mauSacId = ''
  addForm.kichCoId = ''
  addForm.soLuong = 0
  addForm.giaNhap = 0
  addForm.giaBan = 0
  addForm.danhSachAnh = []
  addForm.anhSanPham = ''
  addFileList.value = []
  showAddModal.value = true
}

async function handleSubmitAdd() {
  if (!addForm.mauSacId) {
    window.$message.error('Vui lòng chọn màu sắc')
    return
  }
  if (!addForm.kichCoId) {
    window.$message.error('Vui lòng chọn kích thước')
    return
  }
  if (addForm.giaBan <= 0) {
    window.$message.error('Giá bán phải lớn hơn 0')
    return
  }
  if (!Number.isInteger(addForm.soLuong) || addForm.soLuong < 0 || addForm.soLuong > 1_000_000) {
    window.$message.error('Số lượng phải là số nguyên từ 0 đến 1.000.000')
    return
  }
  if (!Number.isInteger(addForm.giaNhap) || addForm.giaNhap <= 0 || addForm.giaNhap > 1_000_000_000) {
    window.$message.error('Giá nhập phải là số nguyên từ 1 đến 1.000.000.000 VNĐ')
    return
  }
  if (!Number.isInteger(addForm.giaBan) || addForm.giaBan > 1_000_000_000) {
    window.$message.error('Giá bán phải là số nguyên và không vượt quá 1.000.000.000 VNĐ')
    return
  }
  if (addForm.giaBan < addForm.giaNhap) {
    window.$message.error('Giá bán không được thấp hơn giá nhập')
    return
  }
  if (!addFileList.value.length) {
    window.$message.error('Vui lòng chọn ảnh sản phẩm')
    return
  }

  try {
    // Upload ảnh nếu có
    if (addFileList.value.length > 0 && addFileList.value[0].file) {
      const formData = new FormData()
      formData.append('file', addFileList.value[0].file)
      
      const uploadRes = await request({
        url: '/api/v1/cloud/upload',
        method: 'POST',
        data: formData,
        headers: { 'Content-Type': 'multipart/form-data' },
      })
      
      addForm.danhSachAnh = [uploadRes.data.url]
      addForm.anhSanPham = undefined
    }

    const res = await addSanPhamChiTiet(sanPhamId, addForm)
    window.$message.success(res.message || 'Thêm biến thể thành công')
    showAddModal.value = false
    fetchData(currentPage.value)
  } catch (error: any) {
    window.$message.error(error.message || 'Không thể thêm biến thể')
  }
}

async function handleViewVariantDetail(row: SanPhamChiTietResponse) {
  try {
    const detail = await getSanPhamChiTietDetail(row.id)
    detailForm.value = detail
    updateForm.thuongHieuId = detail.thuongHieuId
    updateForm.chatLieuId = detail.chatLieuId
    updateForm.khoaId = detail.khoaId
    updateForm.coAoId = detail.coAoId
    updateForm.tayAoId = detail.tayAoId
    updateForm.xuatXuId = detail.xuatXuId
    updateForm.mauSacId = detail.mauSacId
    updateForm.kichCoId = detail.kichCoId
    updateForm.giaBan = detail.giaBan
    updateForm.soLuong = detail.soLuong
    updateForm.moTa = detail.moTa
    updateForm.danhSachAnh = [...(detail.danhSachAnh || [])]
    updateForm.anhSanPham = undefined
    
    // Load existing images into file list for preview
    detailFileList.value = []
    if (detail.anhSanPham && detail.anhSanPham.trim() !== '') {
      detailFileList.value = [{
        id: 'existing-image',
        name: 'Ảnh hiện tại',
        status: 'finished',
        url: detail.anhSanPham,
      }]
    }
    
    showDetailModal.value = true
  } catch (error: any) {
    window.$message.error(error.message || 'Không thể tải chi tiết biến thể')
  }
}

async function handleSubmitUpdate() {
  if (!detailForm.value) return
  if (updateForm.giaBan !== undefined
    && (!Number.isInteger(updateForm.giaBan) || updateForm.giaBan <= 0 || updateForm.giaBan > 1_000_000_000)) {
    window.$message.error('Giá bán phải là số nguyên từ 1 đến 1.000.000.000 VNĐ')
    return
  }
  if (updateForm.soLuong !== undefined
    && (!Number.isInteger(updateForm.soLuong) || updateForm.soLuong < 0 || updateForm.soLuong > 1_000_000)) {
    window.$message.error('Số lượng phải là số nguyên từ 0 đến 1.000.000')
    return
  }

  try {
    // Upload ảnh mới nếu có
    if (detailFileList.value.length > 0 && detailFileList.value[0].file) {
      const formData = new FormData()
      formData.append('file', detailFileList.value[0].file)
      
      const uploadRes = await request({
        url: '/api/v1/cloud/upload',
        method: 'POST',
        data: formData,
        headers: { 'Content-Type': 'multipart/form-data' },
      })
      
      updateForm.danhSachAnh = [uploadRes.data.url]
      updateForm.anhSanPham = undefined
    }

    const res = await updateSanPhamChiTiet(detailForm.value.id, updateForm)
    window.$message.success(res.message || 'Cập nhật biến thể thành công')
    showDetailModal.value = false
    fetchData(currentPage.value)
  } catch (error: any) {
    window.$message.error(error.message || 'Không thể cập nhật biến thể')
  }
}

const showQRScanModal = ref(false)
const qrScanResult = ref('')
const videoRef = ref<HTMLVideoElement | null>(null)
const cameraError = ref('')

let qrCodeReader: BrowserQRCodeReader | null = null

function handleViewAllVariants() {
  router.push('/san-pham/bien-the')
}

function handleScanQR() {
  qrScanResult.value = ''
  cameraError.value = ''
  showQRScanModal.value = true
}

async function startQRScanner() {
  await nextTick()
  
  if (!videoRef.value) {
    console.error('Video element not found')
    return
  }

  stopQRScanner()

  try {
    qrCodeReader = new BrowserQRCodeReader()
    console.log('Starting QR scanner...')
    
    qrCodeReader.decodeFromVideoDevice(null, videoRef.value, (result, error) => {
      if (result) {
        const qrText = result.getText()
        console.log('QR Code detected:', qrText)
        qrScanResult.value = qrText
        window.$message.success('Đã quét thành công mã QR: ' + qrText)
        
        // Tự động tìm và mở modal chi tiết
        searchByQRCode()
      }
      if (error && error.name !== 'NotFoundException') {
        console.error('QR decode error:', error)
      }
    })
  } catch (error: any) {
    console.error('Camera error:', error)
    cameraError.value = error.message || 'Không thể truy cập camera'
    window.$message.error('Lỗi camera: ' + cameraError.value)
  }
}

function stopQRScanner() {
  if (qrCodeReader) {
    qrCodeReader.reset()
    qrCodeReader = null
  }
}

async function searchByQRCode() {
  if (!qrScanResult.value.trim()) {
    window.$message.warning('Vui lòng nhập mã sản phẩm')
    return
  }
  
  stopQRScanner()
  showQRScanModal.value = false
  
  try {
    // Tìm sản phẩm theo mã
    const res = await getAllSanPhamChiTiet(sanPhamId, { 
      keyword: qrScanResult.value.trim(),
      page: 1,
      size: pageSize.value 
    })
    
    if (res.items && res.items.length > 0) {
      // Nếu tìm thấy, mở modal chi tiết của sản phẩm đầu tiên
      await handleViewVariantDetail(res.items[0])
      window.$message.success('Đã tìm thấy sản phẩm!')
    } else {
      window.$message.warning('Không tìm thấy sản phẩm với mã: ' + qrScanResult.value)
    }
  } catch (error: any) {
    window.$message.error(error.message || 'Không thể tìm sản phẩm')
  }
}

// Watch modal to start/stop scanner
watch(showQRScanModal, (val) => {
  if (val) {
    startQRScanner()
  } else {
    stopQRScanner()
  }
})

// Cleanup on unmount
onBeforeUnmount(() => {
  stopQRScanner()
})

function handleShowAll() {
  resetFilters()
}

const columns = [
  {
    type: 'selection',
  },
  {
    title: 'STT',
    key: 'orderNumber',
    align: 'center',
    titleAlign: 'center',
    width: 80,
    render: (row: SanPhamChiTietResponse) => row.orderNumber,
  },
  {
    title: 'Ảnh',
    key: 'anhSanPham',
    align: 'center',
    titleAlign: 'center',
    width: 80,
    render: (row: SanPhamChiTietResponse) => (
      <div style="display: flex; align-items: center; justify-content: center; height: 60px; position: relative">
        {!row.anhSanPham || row.anhSanPham.trim() === '' ? (
          <div style="display: flex; align-items: center; justify-content: center; width: 50px; height: 50px; background: #f1f5f9; border-radius: 6px; color: #94a3b8; font-size: 11px; text-align: center; line-height: 1.2; padding: 4px">
            📷
          </div>
        ) : (
          <div style="position: relative">
            <NImage
              width={50}
              height={50}
              src={row.anhSanPham}
              objectFit="cover"
              style="border-radius: 6px"
            />
            {row.giaTriGiamGia && (
              <div style="position: absolute; top: -4px; right: -4px; background: #ef4444; color: white; font-size: 10px; font-weight: 600; padding: 2px 4px; border-radius: 4px; line-height: 1;">
                -{row.giaTriGiamGia}%
              </div>
            )}
          </div>
        )}
      </div>
    ),
  },
  {
    title: 'Mã SP',
    key: 'maSanPham',
    align: 'center',
    titleAlign: 'center',
    width: 120,
    render: (row: SanPhamChiTietResponse) => <span class="font-semibold text-slate-700">{row.maSanPham}</span>,
  },
  {
    title: 'Mã SKU',
    key: 'maSanPhamChiTiet',
    align: 'center',
    titleAlign: 'center',
    width: 140,
    render: (row: SanPhamChiTietResponse) => <span class="font-semibold text-blue-600">{row.maSanPhamChiTiet}</span>,
  },
  {
    title: 'Màu sắc',
    key: 'tenMauSac',
    align: 'center',
    titleAlign: 'center',
    width: 120,
    render: (row: SanPhamChiTietResponse) => row.tenMauSac || '-',
  },
  {
    title: 'Kích thước',
    key: 'tenKichCo',
    align: 'center',
    titleAlign: 'center',
    width: 120,
    render: (row: SanPhamChiTietResponse) => row.tenKichCo || '-',
  },
  {
    title: 'Giá bán',
    key: 'giaBan',
    align: 'center',
    titleAlign: 'center',
    width: 160,
    render: (row: SanPhamChiTietResponse) => (
      <div style="display: flex; flex-direction: column; align-items: center; gap: 2px">
        {row.giaTriGiamGia ? (
          <>
            <span style="font-size: 11px; color: #94a3b8; text-decoration: line-through">{formatCurrency(row.giaBan)}</span>
            <span class="font-semibold" style="color: #ef4444">{formatCurrency(row.giaSauGiam || 0)}</span>
          </>
        ) : (
          <span class="font-semibold text-green-600">{formatCurrency(row.giaBan)}</span>
        )}
      </div>
    ),
  },
  {
    title: 'Tồn kho',
    key: 'soLuong',
    align: 'center',
    titleAlign: 'center',
    width: 100,
    render: (row: SanPhamChiTietResponse) => <span class="font-semibold text-blue-600">{row.soLuong}</span>,
  },
  {
    title: 'Trạng thái',
    key: 'trangThai',
    align: 'center',
    titleAlign: 'center',
    width: 160,
    render: (row: SanPhamChiTietResponse) => (
      <NTag type={row.trangThai === 0 ? 'success' : 'default'} round bordered={false}>
        {statusLabel(row.trangThai)}
      </NTag>
    ),
  },
  {
    title: 'Thao tác',
    key: 'actions',
    align: 'center',
    titleAlign: 'center',
    width: 100,
    render: (row: SanPhamChiTietResponse) => (
      <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
        {{
          trigger: () => (
            <NButton
              size="medium"
              style="background:#f5ecd9;padding:6px 10px;border:none;border-radius:8px;"
              onClick={() => handleViewVariantDetail(row)}
            >
              <NIcon component={View} size="18" color="#A88148" />
            </NButton>
          ),
          default: () => 'Xem chi tiết'
        }}
      </NTooltip>
    ),
  },
]

onMounted(() => {
  loadDropdownData()
  fetchData(1)
})
</script>

<template>
  <div class="chi-tiet-san-pham-page">
    <div class="page-header">
      <div class="breadcrumb">
        <span class="breadcrumb-item">Quản lý sản phẩm</span>
        <span class="breadcrumb-separator">/</span>
        <span class="breadcrumb-item active">Chi tiết sản phẩm</span>
      </div>
      <NButton strong secondary @click="handleBack">
        <template #icon>
          <NIcon><ArrowLeft /></NIcon>
        </template>
        Quay lại danh sách
      </NButton>
    </div>

    <NCard class="filter-card" :bordered="false">
      <div class="filter-title">Bộ lọc tìm kiếm</div>
      
      <!-- Status Tabs -->
      <div class="flex flex-wrap items-center w-full gap-3 mb-4">
        <button 
          v-for="tab in tabs" 
          :key="String(tab.value)"
          class="px-5 py-1.5 rounded-full text-[13px] font-medium transition-all duration-200 border cursor-pointer relative"
          :class="activeTab === tab.value ? 'bg-[#A88148] text-white border-[#A88148] shadow-md' : 'bg-white text-gray-500 border-gray-200 hover:border-gray-300'"
          @click="activeTab = tab.value">
          {{ tab.label }}
        </button>
      </div>
      
      <div class="filter-grid">
        <NInput v-model:value="filters.keyword" clearable placeholder="Tìm theo mã SKU..." />
        <NSelect
          v-model:value="filters.mauSacId"
          :options="mauSacOptions"
          clearable
          placeholder="Tất cả màu sắc"
        />
        <NSelect
          v-model:value="filters.kichCoId"
          :options="kichCoOptions"
          clearable
          placeholder="Tất cả kích cỡ"
        />
      </div>
      <div class="filter-row-2">
        <div class="price-filter-box">
          <div class="price-label">Giá: {{ formatCurrency(filters.giaRange[0]) }} - {{ formatCurrency(filters.giaRange[1]) }}</div>
          <NSlider
            v-model:value="filters.giaRange"
            :min="0"
            :max="300000"
            :step="10000"
            range
            :format-tooltip="(value: number) => formatCurrency(value)"
          />
        </div>
        <div class="filter-actions">
          <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
            <template #trigger>
              <NButton
                color="#A88148"
                style="padding: 0 14px; border-radius: 4px; height: 34px;"
                @click="resetFilters">
                <template #icon>
                  <NIcon><Reset /></NIcon>
                </template>
              </NButton>
            </template>
            Đặt lại bộ lọc
          </NTooltip>
          <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
            <template #trigger>
              <NButton
                color="#A88148"
                ghost
                style="border-radius: 6px; font-weight: 600; padding: 0 18px; height: 34px;"
                @click="handleViewAllVariants">
                <template #icon>
                  <NIcon><View /></NIcon>
                </template>
              </NButton>
            </template>
            Xem toàn bộ biến thể
          </NTooltip>
          <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
            <template #trigger>
              <NButton
                color="#A88148"
                style="border-radius: 6px; font-weight: 600; padding: 0 18px; height: 34px;"
                @click="handleAddVariant">
                <template #icon>
                  <NIcon><Add /></NIcon>
                </template>
              </NButton>
            </template>
            Thêm biến thể
          </NTooltip>
          <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
            <template #trigger>
              <NButton
                color="#A88148"
                style="border-radius: 6px; font-weight: 600; padding: 0 18px; height: 34px;"
                @click="handleScanQR">
                <template #icon>
                  <NIcon><QrCode /></NIcon>
                </template>
              </NButton>
            </template>
            Quét QR
          </NTooltip>
        </div>
      </div>
    </NCard>

    <NCard class="table-card" :bordered="false" content-style="padding: 0">
      <NDataTable
        :columns="columns"
        :data="tableData"
        :loading="loading"
        bordered
        striped
        size="small"
        :single-line="false"
        remote
      />
      <div class="table-footer">
        <!-- Trái: tổng số -->
        <span class="text-sm text-gray-500">Tổng {{ totalItems }} biến thể</span>

        <!-- Giữa: phân trang -->
        <NPagination
          v-model:page="currentPage"
          :page-count="Math.ceil(totalItems / pageSize)"
          :page-size="pageSize"
          :page-slot="7"
          :show-size-picker="false"
          @update:page="fetchData"
        />

        <!-- Phải: chọn số phần tử / trang -->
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
          style="width: 120px;"
          @update:value="(size: number) => { pageSize = size; fetchData(1) }"
        />
      </div>
    </NCard>

    <!-- Modal thêm biến thể -->
    <NModal v-model:show="showAddModal" preset="card" title="Thêm biến thể mới" style="width: 600px">
      <NForm label-placement="top" label-width="auto">
        <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 16px">
          <NFormItem label="Màu sắc" required>
            <NSelect v-model:value="addForm.mauSacId" :options="mauSacOptions" placeholder="Chọn màu sắc" />
          </NFormItem>
          <NFormItem label="Kích thước" required>
            <NSelect v-model:value="addForm.kichCoId" :options="kichCoOptions" placeholder="Chọn kích thước" />
          </NFormItem>
          <NFormItem label="Giá nhập">
            <NInputNumber v-model:value="addForm.giaNhap" :min="0" :max="1000000000" :precision="0" style="width: 100%" placeholder="0" />
          </NFormItem>
          <NFormItem label="Giá bán" required>
            <NInputNumber v-model:value="addForm.giaBan" :min="0" :max="1000000000" :precision="0" style="width: 100%" placeholder="0" />
          </NFormItem>
          <NFormItem label="Số lượng" required>
            <NInputNumber v-model:value="addForm.soLuong" :min="0" :max="1000000" :precision="0" style="width: 100%" placeholder="0" />
          </NFormItem>
        </div>
        <NFormItem label="Hình ảnh biến thể">
          <NUpload
            v-model:file-list="addFileList"
            list-type="image-card"
            :max="1"
            accept="image/*"
          >
            <NButton>
              <template #icon>
                <NIcon><CloudUpload /></NIcon>
              </template>
              + Ảnh
            </NButton>
          </NUpload>
        </NFormItem>
      </NForm>
      <template #footer>
        <NSpace justify="end">
          <NButton @click="showAddModal = false">Hủy</NButton>
          <NButton color="#A88148" @click="handleSubmitAdd">Thêm biến thể</NButton>
        </NSpace>
      </template>
    </NModal>

    <!-- Modal xem chi tiết biến thể -->
    <NModal v-model:show="showDetailModal" preset="card" title="Cập nhật chi tiết sản phẩm" style="width: 1100px; max-height: 90vh">
      <div style="max-height: calc(90vh - 180px); overflow-y: auto; padding-right: 8px">
        <NForm v-if="detailForm" label-placement="top" label-width="auto">
          <div style="display: grid; grid-template-columns: 1fr 1fr 1fr; gap: 16px">
            <!-- CỘT 1: Thông tin cơ bản -->
            <div>
              <div style="font-weight: 600; font-size: 14px; color: #1f2937; margin-bottom: 12px; padding-bottom: 8px; border-bottom: 2px solid #e5e7eb">
                Thông tin cơ bản
              </div>
              <NFormItem label="Mã SPCT">
                <NInput :value="detailForm.maSanPhamChiTiet" disabled />
              </NFormItem>
              <NFormItem label="Tên sản phẩm">
                <NInput :value="detailForm.tenSanPham" disabled />
              </NFormItem>
              <NFormItem label="Màu sắc">
                <NSelect v-model:value="updateForm.mauSacId" :options="mauSacOptions" placeholder="Chọn màu sắc" />
              </NFormItem>
              <NFormItem label="Kích thước">
                <NSelect v-model:value="updateForm.kichCoId" :options="kichCoOptions" placeholder="Chọn kích thước" />
              </NFormItem>
              <NFormItem label="Giá bán" required>
                <NInputNumber v-model:value="updateForm.giaBan" :min="0" :max="1000000000" :precision="0" style="width: 100%" placeholder="0" :format-value="(val) => new Intl.NumberFormat('vi-VN').format(val)" :parse-value="(val) => Number(val.replace(/\D/g, ''))" />
              </NFormItem>
              <NFormItem label="Số lượng tồn" required>
                <NInputNumber v-model:value="updateForm.soLuong" :min="0" :max="1000000" :precision="0" style="width: 100%" placeholder="0" />
              </NFormItem>
            </div>

            <!-- CỘT 2: Thông tin chi tiết -->
            <div>
              <div style="font-weight: 600; font-size: 14px; color: #1f2937; margin-bottom: 12px; padding-bottom: 8px; border-bottom: 2px solid #e5e7eb">
                Thông tin chi tiết
              </div>
              <NFormItem label="Thương hiệu">
                <NSelect v-model:value="updateForm.thuongHieuId" :options="thuongHieuOptions" placeholder="Chọn thương hiệu" />
              </NFormItem>
              <NFormItem label="Chất liệu">
                <NSelect v-model:value="updateForm.chatLieuId" :options="chatLieuOptions" placeholder="Chọn chất liệu" />
              </NFormItem>
              <NFormItem label="Khoá">
                <NSelect v-model:value="updateForm.khoaId" :options="khoaOptions" placeholder="Chọn khoá" />
              </NFormItem>
              <NFormItem label="Cổ áo">
                <NSelect v-model:value="updateForm.coAoId" :options="coAoOptions" placeholder="Chọn cổ áo" />
              </NFormItem>
              <NFormItem label="Tay áo">
                <NSelect v-model:value="updateForm.tayAoId" :options="tayAoOptions" placeholder="Chọn tay áo" />
              </NFormItem>
              <NFormItem label="Xuất xứ">
                <NSelect v-model:value="updateForm.xuatXuId" :options="xuatXuOptions" placeholder="Chọn xuất xứ" />
              </NFormItem>
            </div>

            <!-- CỘT 3: QR & Ảnh -->
            <div style="display: flex; flex-direction: column; gap: 16px">
              <div style="font-weight: 600; font-size: 14px; color: #1f2937; margin-bottom: 0; padding-bottom: 8px; border-bottom: 2px solid #e5e7eb">
                Hình ảnh & QR
              </div>
              <!-- QR Code -->
              <div v-if="detailForm.qrCode">
                <div style="margin-bottom: 8px; font-size: 13px; color: #64748b; font-weight: 500">Mã QR:</div>
                <div style="display: flex; justify-content: center">
                  <NImage
                    :src="detailForm.qrCode"
                    width="200"
                    height="200"
                    object-fit="contain"
                    style="border: 1px solid #e5e7eb; border-radius: 6px; padding: 8px; background: white"
                  />
                </div>
              </div>
              <!-- Upload ảnh -->
              <div>
                <div style="margin-bottom: 8px; font-size: 13px; color: #64748b; font-weight: 500">Ảnh sản phẩm:</div>
                <NUpload
                  v-model:file-list="detailFileList"
                  list-type="image-card"
                  :max="3"
                  accept="image/*"
                  :image-group-props="{ showToolbar: true }"
                  style="--n-item-size: 150px"
                >
                  <NButton size="small" style="width: 100%">
                    <template #icon>
                      <NIcon><CloudUpload /></NIcon>
                    </template>
                    Tải ảnh
                  </NButton>
                </NUpload>
              </div>
            </div>
          </div>

          <!-- Mô tả - full width ở dưới -->
          <div style="margin-top: 16px">
            <NFormItem label="Mô tả sản phẩm">
              <NInput v-model:value="updateForm.moTa" type="textarea" :rows="3" placeholder="Nhập mô tả sản phẩm..." />
            </NFormItem>
          </div>
        </NForm>
      </div>
      <template #footer>
        <NSpace justify="end">
          <NButton @click="showDetailModal = false">Đóng</NButton>
          <NButton 
            style="background-color: #A88148; border-color: #A88148; color: white;"
            @click="handleSubmitUpdate">
            Lưu thay đổi
          </NButton>
        </NSpace>
      </template>
    </NModal>

    <!-- Modal quét QR code -->
    <NModal v-model:show="showQRScanModal" preset="card" title="Quét mã QR sản phẩm" style="width: 600px">
      <NForm label-placement="top">
        <NFormItem label="Nhập hoặc quét mã sản phẩm chi tiết (SPCT)">
          <NInput 
            v-model:value="qrScanResult" 
            placeholder="Nhập mã SPCT hoặc đang tự động quét..." 
            clearable
            @keyup.enter="searchByQRCode"
          />
        </NFormItem>
        
        <!-- Camera viewer -->
        <div style="margin-bottom: 16px">
          <div style="position: relative; width: 100%; max-width: 500px; margin: 0 auto; height: 400px; overflow: hidden; border-radius: 8px; border: 2px solid #3b82f6">
            <video 
              ref="videoRef" 
              autoplay
              style="width: 100%; height: 100%; object-fit: cover"
            ></video>
            <div style="position: absolute; top: 10px; right: 10px; background: rgba(0,0,0,0.7); color: white; padding: 8px 12px; border-radius: 6px; font-size: 12px">
              📷 Đang quét...
            </div>
          </div>
        </div>

        <div v-if="cameraError" style="color: red; margin-top: 8px; padding: 12px; background: #fee; border-radius: 6px">
          {{ cameraError }}
        </div>

        <div style="padding: 12px; background: #f8fafc; border-radius: 8px; margin-top: 12px">
          <div style="color: #64748b; font-size: 13px; line-height: 1.6">
            <div style="font-weight: 600; margin-bottom: 8px; color: #475569">💡 Hướng dẫn:</div>
            <ul style="margin: 0; padding-left: 20px">
              <li>Camera sẽ tự động bật khi mở modal</li>
              <li>Đưa QR code vào khung hình để quét tự động</li>
              <li>Hoặc nhập mã sản phẩm chi tiết thủ công (vd: SPCT1, SPCT2...)</li>
              <li>Nhấn Enter hoặc nút "Tìm kiếm" để lọc kết quả</li>
            </ul>
          </div>
        </div>
      </NForm>
      <template #footer>
        <NSpace justify="end">
          <NButton @click="showQRScanModal = false">Hủy</NButton>
          <NButton color="#A88148" @click="searchByQRCode">
            <template #icon>
              <NIcon><QrCode /></NIcon>
            </template>
            Tìm kiếm
          </NButton>
        </NSpace>
      </template>
    </NModal>
  </div>
</template>

<style scoped>
.chi-tiet-san-pham-page {
  min-height: 100%;
  padding: 24px;
  background: #f4f6f9;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 18px;
}

.breadcrumb {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #64748b;
  font-size: 14px;
}

.breadcrumb-item {
  color: #64748b;
}

.breadcrumb-item.active {
  color: #111827;
  font-weight: 600;
}

.breadcrumb-separator {
  color: #cbd5e1;
}

.filter-card,
.table-card {
  border-radius: 8px;
  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.06);
}

.filter-card {
  margin-bottom: 16px;
}

.filter-title {
  margin-bottom: 14px;
  color: #111827;
  font-size: 15px;
  font-weight: 700;
}

.filter-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 14px;
  margin-bottom: 14px;
}

.filter-row-2 {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  margin-top: 14px;
}

.price-filter-box {
  flex: 1;
  padding: 14px;
  background: #f9fafb;
  border-radius: 8px;
  border: 1px solid #e5e7eb;
}

.price-label {
  font-size: 13px;
  color: #6b7280;
  margin-bottom: 10px;
  font-weight: 500;
}

.filter-actions {
  display: flex;
  gap: 10px;
  flex-shrink: 0;
}

.table-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 24px;
  border-top: 1px solid #e5e7eb;
}

:deep(.n-card-header__main) {
  font-size: 16px;
  font-weight: 600;
}

:deep(.n-form-item-label) {
  font-size: 15px;
}

:deep(.n-data-table-th),
:deep(.n-data-table-td) {
  border-right: 1px solid #e5e7eb;
  font-size: 14px;
}

:deep(.n-data-table th:last-child),
:deep(.n-data-table td:last-child) {
  border-right: none;
}

:deep(.n-data-table-th__title) {
  font-size: 14px;
  font-weight: 600;
}

:deep(.n-tag) {
  font-size: 13px;
}

:deep(.n-pagination) {
  font-size: 14px;
}

:deep(.n-base-select-option__content) {
  font-size: 14px;
}
</style>
