<script setup lang="tsx">
import { onMounted, reactive, ref, watch, nextTick, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  NButton,
  NCard,
  NColorPicker,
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
import { ArrowLeft, QrCode, Reset, View, Add, CloudUpload, Download, TrashCan } from '@vicons/carbon'
import { BrowserQRCodeReader } from '@zxing/library'
import {
  getAllSanPhamChiTiet,
  addSanPhamChiTiet,
  getSanPhamChiTietDetail,
  updateSanPhamChiTiet,
  deleteSanPhamChiTiet,
  getMaxGiaBanBySanPhamId,
  type SanPhamChiTietResponse,
  type SanPhamChiTietDetailResponse,
  type AddSanPhamChiTietRequest,
  type UpdateSanPhamChiTietRequest,
  hienThiSoLuongTrangThaiBienThe,
} from '@/service/api/admin/sanpham'
import { addMauSac, getAllMauSac } from '@/service/api/admin/mausac'
import { addKichCo, getAllKichCo } from '@/service/api/admin/kichco'
import { getAllThuongHieu } from '@/service/api/admin/thuonghieu'
import { getAllChatLieu } from '@/service/api/admin/chatlieu'
import { getAllCoAo } from '@/service/api/admin/coao'
import { getAllKieuDang } from '@/service/api/admin/kieudang'
import { getAllTayAo } from '@/service/api/admin/tayao'
import { getAllXuatXu } from '@/service/api/admin/xuatxu'
import { getAllKhoa } from '@/service/api/admin/khoa'
import request from '@/service/request'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const downloadingAllQR = ref(false)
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
const kieuDangOptions = ref<Array<{ label: string; value: string }>>([])
const tayAoOptions = ref<Array<{ label: string; value: string }>>([])
const xuatXuOptions = ref<Array<{ label: string; value: string }>>([])
const khoaOptions = ref<Array<{ label: string; value: string }>>([])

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

async function handleDownloadQR(row: SanPhamChiTietResponse) {
  try {
    const downloaded = await downloadVariantQR(row)
    if (!downloaded) {
      window.$message.warning('Biến thể chưa có mã QR')
    }
  } catch (error: any) {
    window.$message.error(error.message || 'Không thể tải mã QR')
  }
}

async function handleDeleteVariant(row: SanPhamChiTietResponse) {
  const confirmed = await confirmAction(
    'Xóa biến thể',
    `Bạn có chắc muốn xóa biến thể "${row.maSanPhamChiTiet}"?`
  )
  if (!confirmed) return
  try {
    await deleteSanPhamChiTiet(row.id)
    window.$message.success('Xóa biến thể thành công')
    fetchData(currentPage.value)
  } catch (error: any) {
    window.$message.error(error.message || 'Không thể xóa biến thể')
  }
}

async function downloadVariantQR(row: SanPhamChiTietResponse) {
  const detail = await getSanPhamChiTietDetail(row.id)
  if (!detail.qrCode) {
    return false
  }
  const link = document.createElement('a')
  link.href = detail.qrCode
  link.download = `QR-${row.maSanPhamChiTiet}.png`
  document.body.appendChild(link)
  link.click()
  link.remove()
  return true
}

async function handleDownloadAllQR() {
  if (downloadingAllQR.value) return
  const confirmed = await confirmAction(
    'Tải tất cả QR',
    'Tải mã QR của toàn bộ biến thể thuộc sản phẩm này?',
  )
  if (!confirmed) return

  downloadingAllQR.value = true
  try {
    const res = await getAllSanPhamChiTiet(sanPhamId, {
      page: 1,
      size: Math.max(totalItems.value || 0, 1000),
    })
    if (!res.items.length) {
      window.$message.warning('Không có biến thể để tải QR')
      return
    }
    let downloadedCount = 0
    for (const item of res.items) {
      const downloaded = await downloadVariantQR(item)
      if (downloaded) {
        downloadedCount++
      }
    }
    if (downloadedCount === 0) {
      window.$message.warning('Không có biến thể nào có mã QR')
      return
    }
    window.$message.success(`Đã tải ${downloadedCount} mã QR`)
  } catch (error: any) {
    window.$message.error(error.message || 'Không thể tải tất cả mã QR')
  } finally {
    downloadingAllQR.value = false
  }
}

const maxGia = ref(10000000)

const filters = reactive({
  keyword: '',
  mauSacId: null as string | null,
  kichCoId: null as string | null,
  giaRange: [0, 10000000] as [number, number],
})



// Modal thêm biến thể
const showAddModal = ref(false)
const addForm = reactive<AddSanPhamChiTietRequest>({
  mauSacId: '',
  kichCoId: '',
  soLuong: 0,
  giaBan: 0,
  anhSanPham: '',
})
const addFileList = ref<UploadFileInfo[]>([])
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

// Modal xem chi tiết biến thể
const showDetailModal = ref(false)
const detailForm = ref<SanPhamChiTietDetailResponse | null>(null)
const updateForm = reactive<UpdateSanPhamChiTietRequest>({})
const detailFileList = ref<UploadFileInfo[]>([])

function buildDetailImageFileList(detail: SanPhamChiTietDetailResponse): UploadFileInfo[] {
  const imageUrls = detail.danhSachAnh?.length
    ? detail.danhSachAnh
    : detail.anhSanPham
      ? [detail.anhSanPham]
      : []

  return imageUrls.map((url, index) => ({
    id: `existing-image-${index}`,
    name: `Ảnh sản phẩm ${index + 1}`,
    status: 'finished',
    url,
  }))
}

async function resolveDetailImageUrls(): Promise<string[]> {
  const imageUrls: string[] = []

  for (const item of detailFileList.value) {
    if (item.file) {
      const formData = new FormData()
      formData.append('file', item.file)

      const uploadRes = await request({
        url: '/api/v1/cloud/upload',
        method: 'POST',
        data: formData,
        headers: { 'Content-Type': 'multipart/form-data' },
      })
      imageUrls.push(uploadRes.data.url)
    } else if (item.url) {
      imageUrls.push(item.url)
    }
  }

  return [...new Set(imageUrls)]
}

function statusLabel(status: number) {
  return status === 0 ? 'Kinh doanh' : 'Ngừng kinh doanh'
}

function formatCurrency(value: number) {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value)
}

function formatDiscountPercent(value?: number) {
  const num = Number(value) || 0
  return Number.isInteger(num) ? num : Number(num.toFixed(1))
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
    const [mauSacRes, kichCoRes, thuongHieuRes, chatLieuRes, coAoRes, tayAoRes, xuatXuRes, khoaRes, kieuDangRes] = await Promise.all([
      getAllMauSac({ page: 1, size: 1000, trangThai: 0 }),
      getAllKichCo({ page: 1, size: 1000, trangThai: 0 }),
      getAllThuongHieu({ page: 1, size: 1000, trangThai: 0 }),
      getAllChatLieu({ page: 1, size: 1000, trangThai: 0 }),
      getAllCoAo({ page: 1, size: 1000, trangThai: 0 }),
      getAllTayAo({ page: 1, size: 1000, trangThai: 0 }),
      getAllXuatXu({ page: 1, size: 1000, trangThai: 0 }),
      getAllKhoa({ page: 1, size: 1000, trangThai: 0 }),
      getAllKieuDang({ page: 1, size: 1000, trangThai: 0 }),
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
  () => [filters.keyword, filters.mauSacId, filters.kichCoId, filters.giaRange],
  () => {
    fetchData(1)
  },
  { deep: true }
)

function resetFilters() {
  filters.keyword = ''
  filters.mauSacId = null
  filters.kichCoId = null
  filters.giaRange = [0, maxGia.value]
  fetchData(1)
}

function handleBack() {
  router.push('/san-pham')
}

function handleAddVariant() {
  addForm.mauSacId = ''
  addForm.kichCoId = ''
  addForm.soLuong = 0
  addForm.giaBan = 0
  addForm.danhSachAnh = []
  addForm.anhSanPham = ''
  addFileList.value = []
  showAddModal.value = true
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
  const existingColor = mauSacOptions.value.find(
    option => option.label.toLocaleLowerCase('vi-VN') === colorName.toLocaleLowerCase('vi-VN'),
  )
  if (existingColor) {
    addForm.mauSacId = existingColor.value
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
    addForm.mauSacId = mauSacOptions.value.find(
      option => option.label.toLocaleLowerCase('vi-VN') === colorName.toLocaleLowerCase('vi-VN'),
    )?.value || ''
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
  const existingSize = kichCoOptions.value.find(option => option.label.toUpperCase() === size)
  if (existingSize) {
    addForm.kichCoId = existingSize.value
    showQuickSizeModal.value = false
    window.$message.info('Kích cỡ đã tồn tại và đã được chọn')
    return
  }
  try {
    const res = await addKichCo({ tenKichCo: size })
    await loadDropdownData()
    addForm.kichCoId = kichCoOptions.value.find(
      option => option.label.toUpperCase() === size,
    )?.value || ''
    showQuickSizeModal.value = false
    window.$message.success(res.message || 'Tạo kích cỡ thành công')
  } catch (error: any) {
    window.$message.error(error.message || 'Không thể tạo kích cỡ')
  }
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
  if (addForm.giaBan === null || addForm.giaBan === undefined || addForm.giaBan === 0) {
    window.$message.error('Giá bán không được để trống')
    return
  }
  if (addForm.soLuong === null || addForm.soLuong === undefined) {
    window.$message.error('Số lượng không được để trống')
    return
  }
  if (!Number.isInteger(addForm.soLuong)) {
    window.$message.error('Số lượng phải là số nguyên')
    return
  }
  if (addForm.soLuong < 0 || addForm.soLuong > 1_000_000) {
    window.$message.error('Số lượng phải từ 0 đến 1.000.000')
    return
  }
  if (!Number.isInteger(addForm.giaBan)) {
    window.$message.error('Giá bán phải là số nguyên VNĐ')
    return
  }
  if (addForm.giaBan < 0 || addForm.giaBan > 1_000_000_000) {
    window.$message.error('Giá bán phải từ 1 đến 1.000.000.000 VNĐ')
    return
  }
  if (!addFileList.value.length) {
    window.$message.error('Vui lòng chọn ảnh sản phẩm')
    return
  }
  const confirmed = await confirmAction(
    'Xác nhận thêm biến thể',
    'Biến thể sẽ được thêm vào sản phẩm hiện tại theo màu sắc và kích cỡ đã chọn.',
  )
  if (!confirmed) return

  try {
    const uploadedImages: string[] = []
    for (const item of addFileList.value) {
      if (!item.file) continue
      const formData = new FormData()
      formData.append('file', item.file)

      const uploadRes = await request({
        url: '/api/v1/cloud/upload',
        method: 'POST',
        data: formData,
        headers: { 'Content-Type': 'multipart/form-data' },
      })
      uploadedImages.push(uploadRes.data.url)
    }
    addForm.danhSachAnh = uploadedImages
    addForm.anhSanPham = undefined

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
    updateForm.kieuDangId = detail.kieuDangId
    updateForm.tayAoId = detail.tayAoId
    updateForm.xuatXuId = detail.xuatXuId
    updateForm.mauSacId = detail.mauSacId
    updateForm.kichCoId = detail.kichCoId
    updateForm.giaBan = detail.giaBan
    updateForm.soLuong = detail.soLuong
    updateForm.moTa = detail.moTa
    updateForm.danhSachAnh = [...(detail.danhSachAnh || [])]
    updateForm.anhSanPham = undefined

    detailFileList.value = buildDetailImageFileList(detail)

    showDetailModal.value = true
  } catch (error: any) {
    window.$message.error(error.message || 'Không thể tải chi tiết biến thể')
  }
}

async function handleSubmitUpdate() {
  if (!detailForm.value) return
  if (updateForm.giaBan === null || updateForm.giaBan === undefined || updateForm.giaBan === 0) {
    window.$message.error('Giá bán không được để trống')
    return
  }
  if (!Number.isInteger(updateForm.giaBan)) {
    window.$message.error('Giá bán phải là số nguyên VNĐ')
    return
  }
  if (updateForm.giaBan < 0 || updateForm.giaBan > 1_000_000_000) {
    window.$message.error('Giá bán phải từ 1 đến 1.000.000.000 VNĐ')
    return
  }
  if (updateForm.soLuong === null || updateForm.soLuong === undefined) {
    window.$message.error('Số lượng không được để trống')
    return
  }
  if (!Number.isInteger(updateForm.soLuong)) {
    window.$message.error('Số lượng phải là số nguyên')
    return
  }
  if (updateForm.soLuong < 0 || updateForm.soLuong > 1_000_000) {
    window.$message.error('Số lượng phải từ 0 đến 1.000.000')
    return
  }

  try {
    if (detailFileList.value.length === 0) {
      window.$message.error('Sản phẩm chi tiết phải có ít nhất 1 ảnh')
      return
    }
    updateForm.moTa = updateForm.moTa?.trim().replace(/[ \t]+/g, ' ')
    const confirmed = await confirmAction(
      'Xác nhận cập nhật biến thể',
      `Lưu thay đổi cho biến thể ${detailForm.value.maSanPhamChiTiet}?`,
    )
    if (!confirmed) return

    updateForm.danhSachAnh = await resolveDetailImageUrls()
    updateForm.anhSanPham = undefined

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
                -{formatDiscountPercent(row.giaTriGiamGia)}%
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
    title: 'Mã SPCT',
    key: 'maSanPhamChiTiet',
    align: 'center',
    titleAlign: 'center',
    width: 140,
    render: (row: SanPhamChiTietResponse) => <span class="font-semibold text-slate-700">{row.maSanPhamChiTiet}</span>,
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
          <span class="font-semibold text-slate-700">{formatCurrency(row.giaBan)}</span>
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
    render: (row: SanPhamChiTietResponse) => <span class="font-semibold text-slate-700">{row.soLuong}</span>,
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
    width: 220,
    render: (row: SanPhamChiTietResponse) => (
      <NSpace justify="center" size={8}>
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
        <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
          {{
            trigger: () => (
              <NButton
                size="medium"
                style="background:#f5ecd9;padding:6px 10px;border:none;border-radius:8px;"
                onClick={() => handleDownloadQR(row)}
              >
                <NIcon component={Download} size="18" color="#A88148" />
              </NButton>
            ),
            default: () => 'Tải QR nhanh'
          }}
        </NTooltip>
        <NTooltip trigger="hover" style="--n-color: #d03050; background-color: #d03050; color: white;">
          {{
            trigger: () => (
              <NButton
                size="medium"
                style="background:#fde8e8;padding:6px 10px;border:none;border-radius:8px;"
                onClick={() => handleDeleteVariant(row)}
              >
                <NIcon component={TrashCan} size="18" color="#d03050" />
              </NButton>
            ),
            default: () => 'Xóa biến thể'
          }}
        </NTooltip>
      </NSpace>
    ),
  },
]

onMounted(async () => {
  const max = await getMaxGiaBanBySanPhamId(sanPhamId)
  if (max > 0) {
    maxGia.value = max
    filters.giaRange = [0, max]
  }
  loadDropdownData()
  fetchData(1)
})
</script>

<template>
  <div class="h-full flex flex-col p-4 bg-gray-50 min-h-screen gap-4">
    <!-- Header -->
    <div class="flex justify-between items-stretch mb-4">
      <div class="flex flex-col gap-1">
        <div class="flex items-center gap-3">
          <div
            class="w-8 h-8 rounded-full bg-gray-200 flex items-center justify-center text-gray-700 cursor-pointer hover:bg-gray-300 transition-colors"
            @click="handleBack"
          >
            <NIcon size="18"><ArrowLeft /></NIcon>
          </div>
          <h1 class="text-2xl font-bold text-gray-800 tracking-tight m-0">
            Biến thể sản phẩm
          </h1>
        </div>
      </div>
    </div>

    <!-- Filter Card -->
    <NCard title="Bộ lọc tìm kiếm" class="shadow-sm border-none rounded-xl mb-4">
      <NForm :model="filters" label-placement="top" :show-feedback="false">
        <NGrid :cols="24" :x-gap="12" :y-gap="12">
          <NFormItemGi :span="8" label="Từ khóa">
            <NInput v-model:value="filters.keyword" clearable placeholder="Tìm theo mã SKU..." />
          </NFormItemGi>

          <NFormItemGi :span="8" label="Màu sắc">
            <NSelect
              v-model:value="filters.mauSacId"
              :options="mauSacOptions"
              clearable
              placeholder="Tất cả màu sắc"
            />
          </NFormItemGi>

          <NFormItemGi :span="8" label="Kích cỡ">
            <NSelect
              v-model:value="filters.kichCoId"
              :options="kichCoOptions"
              clearable
              placeholder="Tất cả kích cỡ"
            />
          </NFormItemGi>

          <NFormItemGi :span="23" label="Khoảng giá">
            <div style="display: flex; align-items: center; width: 100%; height: 100%; padding: 0 4px;">
              <div style="width: 100%; display: flex; align-items: center; gap: 12px;">
                <span style="font-size: 13px; font-weight: 500; color: #4b5563; white-space: nowrap;">0 ₫</span>
                <NSlider
                  v-model:value="filters.giaRange"
                  :min="0"
                  :max="maxGia"
                  :step="Math.max(1, Math.round(maxGia / 100))"
                  range
                  :format-tooltip="(value: number) => formatCurrency(value)"
                  style="flex: 1;"
                />
                <span style="font-size: 13px; font-weight: 500; color: #4b5563; white-space: nowrap;">{{ formatCurrency(maxGia) }}</span>
              </div>
            </div>
          </NFormItemGi>

          <NFormItemGi :span="1" label=" ">
            <div style="display: flex; justify-content: flex-end; width: 100%;">
              <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
                <template #trigger>
                  <NButton
                    color="#A88148"
                    style="padding: 0 14px; border-radius: 4px; width: 100%; height: 34px;"
                    @click="resetFilters">
                    <template #icon>
                      <NIcon><Reset /></NIcon>
                    </template>
                  </NButton>
                </template>
                <span>Làm mới bộ lọc</span>
              </NTooltip>
            </div>
          </NFormItemGi>
        </NGrid>
      </NForm>
    </NCard>

    <NCard class="table-card shadow-sm border-none rounded-xl" :bordered="false" content-style="padding: 24px">
      <div class="mb-6 flex items-start gap-3 flex-col">
        <div class="flex items-center justify-between w-full">
          <div class="flex items-center gap-3">
            <div>
              <h2 class="text-lg font-bold text-gray-800 m-0">
                Danh sách biến thể sản phẩm
              </h2>
            </div>
          </div>
          <NSpace class="table-actions" align="center">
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
            <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
              <template #trigger>
                <NButton
                  color="#A88148"
                  :loading="downloadingAllQR"
                  style="border-radius: 6px; font-weight: 600; padding: 0 18px; height: 34px;"
                  @click="handleDownloadAllQR">
                  <template #icon>
                    <NIcon><Download /></NIcon>
                  </template>
                </NButton>
              </template>
              Tải tất cả QR
            </NTooltip>
          </NSpace>
        </div>
      </div>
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
            <div class="quick-select-row">
              <NSelect v-model:value="addForm.mauSacId" :options="mauSacOptions" placeholder="Chọn màu sắc" />
              <NTooltip trigger="hover">
                <template #trigger>
                  <NButton color="#A88148" circle @click="openQuickColorModal">
                    <template #icon><NIcon><Add /></NIcon></template>
                  </NButton>
                </template>
                Thêm nhanh màu sắc
              </NTooltip>
            </div>
          </NFormItem>
          <NFormItem label="Kích thước" required>
            <div class="quick-select-row">
              <NSelect v-model:value="addForm.kichCoId" :options="kichCoOptions" placeholder="Chọn kích thước" />
              <NTooltip trigger="hover">
                <template #trigger>
                  <NButton color="#A88148" circle @click="openQuickSizeModal">
                    <template #icon><NIcon><Add /></NIcon></template>
                  </NButton>
                </template>
                Thêm nhanh kích cỡ
              </NTooltip>
            </div>
          </NFormItem>
          <NFormItem label="Giá bán" required>
            <NInputNumber
              v-model:value="addForm.giaBan"
              :min="0"
              :max="1000000000"
              :format="formatMoneyInput"
              :parse="parseMoneyInput"
              style="width: 100%"
              placeholder="0"
            />
          </NFormItem>
          <NFormItem label="Số lượng" required>
            <NInputNumber v-model:value="addForm.soLuong" :min="0" :max="1000000" :precision="0" style="width: 100%" placeholder="0" />
          </NFormItem>
        </div>
        <NCard size="small" class="modal-section-card" title="Ảnh biến thể">
          <NUpload
            v-model:file-list="addFileList"
            list-type="image-card"
            :max="5"
            multiple
            :default-upload="false"
            accept="image/*"
          >
            <NButton>
              <template #icon>
                <NIcon><CloudUpload /></NIcon>
              </template>
              + Ảnh
            </NButton>
          </NUpload>
        </NCard>
      </NForm>
      <template #footer>
        <NSpace justify="end">
          <NButton @click="showAddModal = false">Hủy</NButton>
          <NButton color="#A88148" @click="handleSubmitAdd">Thêm biến thể</NButton>
        </NSpace>
      </template>
    </NModal>

    <NModal
      v-model:show="showQuickColorModal"
      preset="card"
      title="Thêm nhanh màu sắc"
      :style="{ width: '380px', maxWidth: 'calc(100vw - 32px)' }"
    >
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
          <NButton color="#A88148" @click="handleQuickCreateColor">Thêm màu</NButton>
        </NSpace>
      </template>
    </NModal>

    <NModal
      v-model:show="showQuickSizeModal"
      preset="card"
      title="Thêm nhanh kích cỡ"
      :style="{ width: '360px', maxWidth: 'calc(100vw - 32px)' }"
    >
      <NForm label-placement="top">
        <NFormItem label="Kích cỡ" required>
          <NSelect
            v-model:value="quickSizeForm.tenKichCo"
            :options="standardSizeOptions"
            placeholder="Chọn XS, S, M, L, XL hoặc XXL"
          />
        </NFormItem>
      </NForm>
      <template #footer>
        <NSpace justify="end">
          <NButton @click="showQuickSizeModal = false">Hủy</NButton>
          <NButton color="#A88148" @click="handleQuickCreateSize">Thêm kích cỡ</NButton>
        </NSpace>
      </template>
    </NModal>

    <!-- Modal xem chi tiết biến thể -->
    <NModal v-model:show="showDetailModal" preset="card" title="Cập nhật chi tiết sản phẩm" style="width: 1100px; max-height: 90vh">
      <div style="max-height: calc(90vh - 180px); overflow-y: auto; padding-right: 8px">
        <NForm v-if="detailForm" label-placement="top" label-width="auto">
          <div class="detail-information-grid">
            <!-- CỘT 1: Thông tin cơ bản -->
            <div>
              <div style="font-weight: 600; font-size: 14px; color: #1f2937; margin-bottom: 12px; padding-bottom: 8px; border-bottom: 2px solid #e5e7eb">
                Thông tin cơ bản
              </div>
              <NFormItem label="Mã biến thể">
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
                <NInputNumber v-model:value="updateForm.giaBan" :min="0" :max="1000000000" style="width: 100%" placeholder="0" :format="formatMoneyInput" :parse="parseMoneyInput" />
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
              <NFormItem label="Kiểu dáng">
                <NSelect v-model:value="updateForm.kieuDangId" :options="kieuDangOptions" placeholder="Chọn kiểu dáng" />
              </NFormItem>
              <NFormItem label="Tay áo">
                <NSelect v-model:value="updateForm.tayAoId" :options="tayAoOptions" placeholder="Chọn tay áo" />
              </NFormItem>
              <NFormItem label="Xuất xứ">
                <NSelect v-model:value="updateForm.xuatXuId" :options="xuatXuOptions" placeholder="Chọn xuất xứ" />
              </NFormItem>
            </div>

            <!-- CỘT 3: QR & Ảnh biến thể -->
            <div>
              <div style="font-weight: 600; font-size: 14px; color: #1f2937; margin-bottom: 12px; padding-bottom: 8px; border-bottom: 2px solid #e5e7eb">
                Ảnh & Mã QR
              </div>
              <NFormItem label="Ảnh biến thể">
                <NUpload
                  v-model:file-list="detailFileList"
                  list-type="image-card"
                  :max="5"
                  multiple
                  :default-upload="false"
                  accept="image/*"
                  :image-group-props="{ showToolbar: true }"
                  style="--n-item-size: 80px; width: 100%"
                >
                  <div style="display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 4px; font-size: 11px; color: #64748b">
                    <NIcon size="16"><CloudUpload /></NIcon>
                    <span>Tải ảnh</span>
                  </div>
                </NUpload>
              </NFormItem>
              <div v-if="detailForm.qrCode" style="display: flex; flex-direction: column; align-items: center; justify-content: center; margin-top: 16px; border: 1px solid #e2e8f0; border-radius: 8px; padding: 16px; background-color: #f8fafc">
                <div style="font-size: 11px; color: #64748b; margin-bottom: 8px; font-weight: 600">MÃ QR BIẾN THỂ</div>
                <NImage
                  :src="detailForm.qrCode"
                  width="160"
                  height="160"
                  object-fit="contain"
                  style="border-radius: 4px;"
                />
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

    <NModal
      v-model:show="showQRScanModal"
      preset="card"
      title="Quét mã QR sản phẩm"
      :style="{ width: '520px', maxWidth: 'calc(100vw - 32px)' }"
      content-style="padding: 0"
    >
      <video
        ref="videoRef"
        autoplay
        muted
        playsinline
        class="qr-camera"
      ></video>
    </NModal>
  </div>
</template>

<style scoped>
.chi-tiet-san-pham-page {
  min-height: 100%;
  padding: 24px;
  background: #f4f6f9;
}

.qr-camera {
  display: block;
  width: 100%;
  aspect-ratio: 4 / 3;
  background: #111;
  object-fit: cover;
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
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  margin-top: 16px;
}

.price-filter-box {
  flex: 10 1 auto;
  min-width: 0;
  max-width: none;
}

.price-label {
  display: block;
  margin-bottom: 8px;
  color: #475569;
  font-size: 13px;
  font-weight: 500;
}

.filter-actions {
  display: flex;
  gap: 8px;
  flex: 0 0 auto;
  align-items: flex-end;
}

.table-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 18px 24px 12px;
}

.table-toolbar h2 {
  margin: 0;
  color: #1f2937;
  font-size: 16px;
  font-weight: 700;
}

.table-toolbar p {
  margin: 2px 0 0;
  color: #64748b;
  font-size: 12px;
}

.table-actions {
  margin-left: auto;
}

.detail-information-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

.detail-media-grid {
  display: grid;
  grid-template-columns: 1.5fr 1fr;
  gap: 16px;
  margin-top: 20px;
}

.modal-section-card {
  border: 1px solid #e5e7eb;
  box-shadow: none;
}

.quick-select-row {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 34px;
  gap: 8px;
  width: 100%;
}

.qr-preview {
  display: flex;
  align-items: center;
  justify-content: center;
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

@media (max-width: 720px) {
  .filter-grid {
    grid-template-columns: 1fr;
  }

  .filter-row-2,
  .table-toolbar {
    align-items: flex-start;
    flex-direction: column;
  }

  .price-filter-box,
  .table-actions,
  .detail-information-grid,
  .detail-media-grid {
    width: 100%;
  }

  .detail-information-grid,
  .detail-media-grid {
    grid-template-columns: 1fr;
  }

  .table-actions {
    margin-left: 0;
  }
}
</style>
