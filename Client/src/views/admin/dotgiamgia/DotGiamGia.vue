<script setup lang="tsx">
import type { DataTableColumns } from 'naive-ui'
import { useBoolean } from '@/hooks'
import { NButton, NCard, NDataTable, NDatePicker, NForm, NFormItem, NGrid, NGridItem, NInput, NInputNumber, NPagination, NSelect, NSpace, NSwitch, NTag, NTooltip } from 'naive-ui'
import { computed, onMounted, reactive, ref, watch } from 'vue'
import {
  changeStatusDotGiamGia,
  createDotGiamGia,
  getDetailDotGiamGia,
  getSanPhamChiTietList,
  searchDotGiamGia,
  updateDotGiamGia,
} from '@/service/api/admin/dotgiamgia'
import { useRoute, useRouter } from 'vue-router'
import dayjs from 'dayjs'

// ================== INTERFACE ==================
interface DotGiamGia {
  id: string
  maDotGiamGia: string
  tenDotGiamGia: string
  giaTriGiamGia: number
  ngayBatDau: string
  ngayKetThuc: string
  moTa: string | null
  trangThai: 'ACTIVE' | 'INACTIVE'
  trangThaiDotGiamGia: 'COMING_SOON' | 'ONGOING' | 'EXPIRED' | 'PAUSED' | 'CANCELLED'
}

interface SanPhamChiTiet {
  id: string
  maSanPhamChiTiet: string
  soLuong: number
  giaBan: number
  ghiChu: string | null
  mauSac?: { id: string, tenMauSac: string }
  kichCo?: { id: string, tenKichCo: string }
  sanPham?: { id: string, tenSanPnp,ham: string }
  trangThai: 'ACTIVE' | 'INACTIVE'
}

// ================== STATE ==================
const { bool: loading, setTrue: startLoading, setFalse: endLoading } = useBoolean(false)
const showForm = ref(false)
const listData = ref<DotGiamGia[]>([])

const route = useRoute()
const router = useRouter()

// Filtering models
const initialFilter = {
  searchText: '',
  trangThai: null as string | null,
  thoiGian: null as [number, number] | null,
}
const filterModel = ref({ ...initialFilter })

// Pagination
const pagination = reactive({
  page: 1,
  pageSize: 10,
  itemCount: 0,
  showSizePicker: true,
  pageSizes: [10, 20, 50, 100],
  onChange: (page: number) => {
    pagination.page = page
    fetchList()
  },
  onUpdatePageSize: (pageSize: number) => {
    pagination.pageSize = pageSize
    pagination.page = 1
    fetchList()
  },
})

// Form State
const isEdit = ref(false)
const formModel = ref({
  id: '',
  maDotGiamGia: '',
  tenDotGiamGia: '',
  giaTriGiamGia: null as number | null,
  ngayBatDau: null as number | null,
  ngayKetThuc: null as number | null,
  moTa: '',
})

// Original campaign details for change tracking
const originalCampaignDetails = ref<any>(null)

// Product catalog selection state (Right side)
const allProducts = ref<SanPhamChiTiet[]>([])
const selectedProductIds = ref<string[]>([])
const productSearchText = ref('')
const productPage = ref(1)
const productPageSize = ref(5)

// ================== FORMAT TIME ==================
function formatDateTime(time: string | number | null) {
  if (!time)
    return '---'
  return dayjs(time).format('DD/MM/YYYY HH:mm:ss')
}

function formatDateForApi(time: number | null) {
  if (!time)
    return null
  return dayjs(time).format('YYYY-MM-DD HH:mm:ss')
}

// ================== FETCH DATA ==================
async function fetchList() {
  startLoading()
  try {
    const payload = {
      keyword: filterModel.value.searchText || null,
      ngayBatDau: filterModel.value.thoiGian ? formatDateForApi(filterModel.value.thoiGian[0]) : null,
      ngayKetThuc: filterModel.value.thoiGian ? formatDateForApi(filterModel.value.thoiGian[1]) : null,
      trangThai: filterModel.value.trangThai || null,
      page: pagination.page,
      size: pagination.pageSize,
    }
    const res = await searchDotGiamGia(payload)
    const responseBody = res.data
    let items: any[] = []
    let totalElements = 0
    if (responseBody) {
      if (responseBody.data && typeof responseBody.data === 'object' && !Array.isArray(responseBody.data)) {
        items = responseBody.data.data || responseBody.data.content || []
        totalElements = responseBody.data.totalElements ?? items.length
      }
      else if (Array.isArray(responseBody.data)) {
        items = responseBody.data
        totalElements = responseBody.totalElements ?? items.length
      }
      else {
        items = responseBody.content || []
        totalElements = responseBody.totalElements ?? items.length
      }
    }
    listData.value = items.map((item: any) => ({
      id: item.id,
      maDotGiamGia: item.maDotGiamGia,
      tenDotGiamGia: item.tenDotGiamGia,
      giaTriGiamGia: item.giaTriGiamGia,
      ngayBatDau: item.ngayBatDau,
      ngayKetThuc: item.ngayKetThuc,
      moTa: item.moTa,
      trangThai: item.trangThai,
      trangThaiDotGiamGia: item.trangThaiDotGiamGia,
    }))
    pagination.itemCount = totalElements
  }
  catch (error: any) {
    window.$message?.error(`Lỗi khi tải danh sách: ${error?.response?.data?.message || error.message}`)
  }
  finally {
    endLoading()
  }
}

async function fetchAllProducts() {
  try {
    const res = await getSanPhamChiTietList()
    allProducts.value = res.data || []
  }
  catch (error: any) {
    window.$message?.error(`Lỗi khi tải danh sách sản phẩm: ${error.message}`)
  }
}

async function loadDetail(id: string) {
  try {
    const res = await getDetailDotGiamGia(id)
    const data = res.data?.data || res.data
    originalCampaignDetails.value = data
    formModel.value = {
      id: data.id,
      maDotGiamGia: data.maDotGiamGia,
      tenDotGiamGia: data.tenDotGiamGia,
      giaTriGiamGia: data.giaTriGiamGia,
      ngayBatDau: dayjs(data.ngayBatDau).valueOf(),
      ngayKetThuc: dayjs(data.ngayKetThuc).valueOf(),
      moTa: data.moTa ?? '',
    }
    selectedProductIds.value = (data.chiTiets || []).map((ct: any) => ct.sanPhamChiTietId)
  }
  catch (error: any) {
    window.$message?.error(`Không thể tải chi tiết đợt giảm giá: ${error.message}`)
  }
}

// ================== ACTIONS ==================
function handleResetFilter() {
  filterModel.value = { ...initialFilter }
}

function handleAdd() {
  isEdit.value = false
  formModel.value = {
    id: '',
    maDotGiamGia: '',
    tenDotGiamGia: '',
    giaTriGiamGia: null as any,
    ngayBatDau: null,
    ngayKetThuc: null,
    moTa: '',
  }
  selectedProductIds.value = []
  originalCampaignDetails.value = null
  productSearchText.value = ''
  productPage.value = 1
  showForm.value = true
  router.push('/dot-giam-gia/add')
}

async function handleEdit(row: DotGiamGia) {
  isEdit.value = true
  productSearchText.value = ''
  productPage.value = 1
  await loadDetail(row.id)
  showForm.value = true
  router.push(`/dot-giam-gia/update/${row.id}`)
}

function handleCancelForm() {
  showForm.value = false
  router.push('/dot-giam-gia')
  fetchList()
}

const isStartDateDisabled = computed(() => {
  if (!isEdit.value)
    return false
  const original = listData.value.find(d => d.id === formModel.value.id)
  if (original) {
    return dayjs(original.ngayBatDau).isBefore(dayjs())
  }
  return false
})

async function handleSaveCampaign() {
  if (!formModel.value.tenDotGiamGia) {
    window.$message?.error('Vui lòng nhập tên đợt giảm giá')
    return
  }
  if (isEdit.value && !formModel.value.maDotGiamGia) {
    window.$message?.error('Vui lòng nhập mã đợt giảm giá')
    return
  }
  if (!formModel.value.giaTriGiamGia || formModel.value.giaTriGiamGia <= 0) {
    window.$message?.error('Giá trị giảm phải lớn hơn 0')
    return
  }
  if (formModel.value.giaTriGiamGia > 100) {
    window.$message?.error('Giảm theo phần trăm không được vượt quá 100%')
    return
  }
  if (!formModel.value.ngayBatDau || !formModel.value.ngayKetThuc) {
    window.$message?.error('Vui lòng chọn thời gian bắt đầu và kết thúc')
    return
  }

  const now = dayjs()

  // Validate start date (only if it's new or the campaign has not started yet)
  if (!isEdit.value || !isStartDateDisabled.value) {
    // 1-minute tolerance for latency
    if (dayjs(formModel.value.ngayBatDau).isBefore(now.subtract(1, 'minute'))) {
      window.$message?.error('Thời gian bắt đầu không được nhỏ hơn thời gian hiện tại')
      return
    }
  }

  // Validate end date (must always be in the future)
  if (dayjs(formModel.value.ngayKetThuc).isBefore(now)) {
    window.$message?.error('Thời gian kết thúc không được nhỏ hơn thời gian hiện tại')
    return
  }

  if (formModel.value.ngayBatDau >= formModel.value.ngayKetThuc) {
    window.$message?.error('Ngày bắt đầu phải nhỏ hơn ngày kết thúc')
    return
  }

  // Check start hour cannot be 00h
  const startHour = dayjs(formModel.value.ngayBatDau).hour()
  if (startHour === 0) {
    window.$message?.error('Không được chọn giờ bắt đầu là 00h')
    return
  }

  // Check end time cannot be 23h59
  const endDate = dayjs(formModel.value.ngayKetThuc)
  if (endDate.hour() === 23 && endDate.minute() === 59) {
    window.$message?.error('Không được chọn giờ kết thúc là 23h59')
    return
  }

  const actualVariantIds = selectedProductIds.value.filter(id => !String(id).startsWith('prod_'))

  const payload = {
    id: formModel.value.id || undefined,
    maDotGiamGia: formModel.value.maDotGiamGia,
    tenDotGiamGia: formModel.value.tenDotGiamGia,
    giaTriGiamGia: formModel.value.giaTriGiamGia,
    ngayBatDau: dayjs(formModel.value.ngayBatDau).format('YYYY-MM-DD HH:mm:ss'),
    ngayKetThuc: dayjs(formModel.value.ngayKetThuc).format('YYYY-MM-DD HH:mm:ss'),
    moTa: formModel.value.moTa || null,
    sanPhamChiTietIds: actualVariantIds,
  }

  try {
    if (isEdit.value) {
      await updateDotGiamGia(payload)
      window.$message?.success('Cập nhật đợt giảm giá thành công')
      showForm.value = false
      router.push('/dot-giam-gia')
      fetchList()
    }
    else {
      await createDotGiamGia(payload)
      window.$message?.success('Tạo đợt giảm giá thành công')
      showForm.value = false
      router.push('/dot-giam-gia')
      fetchList()
    }
  }
  catch (error: any) {
    window.$message?.error(`${error?.response?.data?.message || error.message}`)
  }
}

async function handleToggleStatus(row: any) {
  const newStatus = row.trangThai === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE'
  const actionText = newStatus === 'ACTIVE' ? 'kích hoạt' : 'hủy'

  window.$dialog?.warning({
    title: 'Xác nhận thay đổi',
    content: `Bạn có chắc muốn ${actionText} đợt giảm giá này?`,
    positiveText: 'Xác nhận',
    negativeText: 'Đóng',
    positiveButtonProps: { color: '#b08d57' },
    onPositiveClick: async () => {
      try {
        await changeStatusDotGiamGia(row.id, newStatus)
        window.$message?.success('Thay đổi trạng thái thành công')
        fetchList()
      }
      catch (error: any) {
        window.$message?.error(`Lỗi: ${error?.response?.data?.message || error.message}`)
      }
    },
  })
}

// ================== RIGHT SIDE PRODUCT SELECTION CATALOG ==================
const filteredProducts = computed(() => {
  const txt = productSearchText.value.toLowerCase().trim()
  let filtered = allProducts.value

  if (txt) {
    filtered = allProducts.value.filter((v) => {
      const ma = (v.maSanPhamChiTiet || '').toLowerCase()
      const color = (v.mauSac?.tenMauSac || '').toLowerCase()
      const size = (v.kichCo?.tenKichCo || '').toLowerCase()
      const prodName = (v.sanPham?.tenSanPham || '').toLowerCase()
      return ma.includes(txt) || color.includes(txt) || size.includes(txt) || prodName.includes(txt)
    })
  }

  const map = new Map<string, any>()
  filtered.forEach((v) => {
    const spId = v.sanPham?.id || 'unknown'
    if (!map.has(spId)) {
      map.set(spId, {
        id: `prod_${spId}`,
        isGroup: true,
        sanPham: v.sanPham,
        tenSanPham: v.sanPham?.tenSanPham,
        variants: [],
      })
    }
    map.get(spId).variants.push(v)
  })
  return Array.from(map.values())
})

const paginatedProducts = computed(() => {
  const start = (productPage.value - 1) * productPageSize.value
  const end = start + productPageSize.value
  return filteredProducts.value.slice(start, end)
})

const productPageCount = computed(() => {
  return Math.ceil(filteredProducts.value.length / productPageSize.value)
})

function handleProductPageChange(page: number) {
  productPage.value = page
}

watch(productPageSize, () => {
  productPage.value = 1
})

function handleProductSearch() {
  productPage.value = 1
}

// Status Display Configuration
const statusMap: Record<string, { type: 'default' | 'success' | 'error' | 'warning' | 'info', label: string }> = {
  COMING_SOON: { type: 'warning', label: 'Sắp diễn ra' },
  ONGOING: { type: 'success', label: 'Đang diễn ra' },
  EXPIRED: { type: 'error', label: 'Kết thúc' },
  PAUSED: { type: 'info', label: 'Tạm dừng' },
  CANCELLED: { type: 'error', label: 'Bị hủy' },
}

// ================== FLAT VARIANT TABLE COLUMNS ==================
// ================== INNER VARIANT TABLE COLUMNS ==================
const innerProductColumns = [
  {
    type: 'selection' as const,
    width: 50,
    align: 'center' as const,
  },
  {
    title: 'Mã biến thể',
    key: 'maSanPhamChiTiet',
    width: 120,
    align: 'center' as const,
  },
  {
    title: 'Màu sắc',
    key: 'mauSac',
    width: 100,
    align: 'center' as const,
    render: (v: any) => v.mauSac?.tenMauSac || '---',
  },
  {
    title: 'Kích cỡ',
    key: 'kichCo',
    width: 100,
    align: 'center' as const,
    render: (v: any) => v.kichCo?.tenKichCo || '---',
  },
  {
    title: 'Giá bán',
    key: 'giaBan',
    width: 120,
    align: 'center' as const,
    render: (v: any) => (
      <span class="font-semibold text-rose-500">
        {v.giaBan ? v.giaBan.toLocaleString() : 0}
        {' '}
        đ
      </span>
    ),
  },
  {
    title: 'Số lượng',
    key: 'soLuong',
    width: 100,
    align: 'center' as const,
  },
  {
    title: 'Trạng thái',
    key: 'trangThai',
    width: 120,
    align: 'center' as const,
    render: (v: any) => {
      const isAvailable = v.soLuong > 0
      return (
        <NTag type={isAvailable ? 'success' : 'error'} bordered={false}>
          {isAvailable ? 'Còn hàng' : 'Hết hàng'}
        </NTag>
      )
    },
  },
]

function handleInnerSelectionChange(keys: Array<string | number>, rowData: any) {
  const childIds = rowData.variants.map((c: any) => c.id)
  const newSelected = selectedProductIds.value.filter(id => !childIds.includes(id))
  newSelected.push(...(keys as string[]))
  selectedProductIds.value = newSelected
}

// ================== FLAT VARIANT TABLE COLUMNS ==================
const flatProductColumns = [
  {
    type: 'expand' as const,
    renderExpand: (rowData: any) => {
      return (
        <div style="padding: 16px; background: #f8fafc; border-radius: 6px; margin: 8px 0; border: 1px solid #e2e8f0;">
          <NDataTable
            columns={innerProductColumns}
            data={rowData.variants}
            row-key={(row: { id: any }) => row.id}
            checked-row-keys={selectedProductIds.value}
            onUpdateCheckedRowKeys={keys => handleInnerSelectionChange(keys, rowData)}
            size="small"
            bordered={false}
          />
        </div>
      )
    },
  },
  {
    title: 'STT',
    key: 'stt',
    width: 60,
    align: 'center' as const,
    render: (_: any, index: number) => (productPage.value - 1) * productPageSize.value + index + 1,
  },
  {
    title: 'Ảnh',
    key: 'hinhAnh',
    width: 60,
    align: 'center' as const,
    render: (v: any) => {
      const imgUrl = v.sanPham?.hinhAnh || 'https://nayemdevs.com/wp-content/uploads/2020/03/default-product-image.png'
      return (
        <img
          src={imgUrl}
          alt="Hình ảnh"
          style="width: 40px; height: 40px; object-fit: cover; border-radius: 4px;"
        />
      )
    },
  },
  {
    title: 'Tên sản phẩm',
    key: 'tenSanPham',
    align: 'left' as const,
    render: (v: any) => {
      return <span class="font-semibold text-slate-800">{v.tenSanPham || '---'}</span>
    },
  },
  {
    title: 'Giá (Khoảng)',
    key: 'giaBan',
    width: 160,
    align: 'center' as const,
    render: (v: any) => {
      if (!v.variants || v.variants.length === 0)
        return '---'
      const prices = v.variants.map((c: any) => c.giaBan || 0)
      const min = Math.min(...prices)
      const max = Math.max(...prices)
      if (min === max) {
        return (
          <span class="font-semibold text-rose-500">
            {min.toLocaleString()}
            {' '}
            đ
          </span>
        )
      }
      return (
        <span class="font-semibold text-rose-500">
          {min.toLocaleString()}
          {' '}
          -
          {' '}
          {max.toLocaleString()}
          {' '}
          đ
        </span>
      )
    },
  },
  {
    title: 'Tổng số lượng',
    key: 'soLuong',
    width: 120,
    align: 'center' as const,
    render: (v: any) => {
      const total = v.variants.reduce((acc: number, c: any) => acc + (c.soLuong || 0), 0)
      return <span class="font-semibold text-slate-700">{total}</span>
    },
  },
  {
    title: 'Hành động',
    key: 'actions',
    width: 140,
    align: 'center' as const,
    render: (v: any) => {
      const childIds = v.variants.map((c: any) => c.id)
      const selectedCount = childIds.filter((id: string) => selectedProductIds.value.includes(id)).length
      const isAllSelected = selectedCount === childIds.length && childIds.length > 0
      const isSomeSelected = selectedCount > 0 && selectedCount < childIds.length

      return (
        <NButton
          size="small"
          type={isAllSelected ? 'error' : (isSomeSelected ? 'warning' : 'primary')}
          onClick={() => {
            let newIds = [...selectedProductIds.value]
            if (isAllSelected) {
              newIds = newIds.filter(id => !childIds.includes(id))
            }
            else {
              childIds.forEach((id: string) => {
                if (!newIds.includes(id))
                  newIds.push(id)
              })
            }
            selectedProductIds.value = newIds
          }}
        >
          {isAllSelected ? 'Bỏ chọn tất cả' : (isSomeSelected ? `Đã chọn ${selectedCount}` : 'Chọn tất cả')}
        </NButton>
      )
    },
  },
]

// ================== MAIN TABLE COLUMNS ==================
const columns: DataTableColumns<DotGiamGia> = [
  {
    title: 'STT',
    key: 'stt',
    align: 'center',
    width: 60,
    render: (_, index) => (pagination.page - 1) * pagination.pageSize + index + 1,
  },
  { title: 'Mã đợt', key: 'maDotGiamGia', align: 'center', width: 130 },
  {
    title: 'Tên đợt giảm giá',
    key: 'tenDotGiamGia',
    align: 'center',
    width: 220,
    ellipsis: { tooltip: true },
  },
  {
    title: 'Giá trị giảm',
    key: 'giaTriGiamGia',
    align: 'center',
    width: 160,
    render: (row) => {
      return (
        <div>
          <div style="font-weight:600;color:#d03050">
            Giảm:
            {' '}
            {row.giaTriGiamGia}
            %
          </div>
        </div>
      )
    },
  },
  {
    title: 'Thời gian áp dụng',
    key: 'thoiGian',
    align: 'center',
    width: 320,
    render: row => (
      <div style="text-align:left;padding-left:10px">
        <div>
          <span style="display:inline-block;width:35px;color:#888">Từ:</span>
          {' '}
          {formatDateTime(row.ngayBatDau)}
        </div>
        <div style="margin-top:4px">
          <span style="display:inline-block;width:35px;color:#888">Đến:</span>
          {' '}
          {formatDateTime(row.ngayKetThuc)}
        </div>
      </div>
    ),
  },

  {
    title: 'Trạng thái',
    key: 'trangThai',
    align: 'center',
    width: 140,
    render: (row) => {
      const cfg = statusMap[row.trangThaiDotGiamGia] || { type: 'default', label: 'Không xác định' }
      return <NTag type={cfg.type} bordered={false}>{cfg.label}</NTag>
    },
  },
  {
    title: 'Hành động',
    key: 'actions',
    align: 'center',
    width: 130,
    render: (row) => {
      const isEnded = row.trangThaiDotGiamGia === 'EXPIRED' || row.trangThaiDotGiamGia === 'CANCELLED'
      return (
        <NSpace justify="center">
          {!isEnded && (
            <NTooltip trigger="hover">
              {{
                trigger: () => (
                  <NButton size="small" color="#b08d57" onClick={() => handleEdit(row)}>
                    <icon-park-outline-edit />
                  </NButton>
                ),
                default: () => 'Chỉnh sửa đợt giảm giá',
              }}
            </NTooltip>
          )}
          <NTooltip trigger="hover">
            {{
              trigger: () => (
                <NSwitch
                  size="small"
                  value={row.trangThaiDotGiamGia === 'EXPIRED' ? false : row.trangThai === 'ACTIVE'}
                  disabled={row.trangThaiDotGiamGia === 'EXPIRED'}
                  onUpdateValue={() => handleToggleStatus(row)}
                />
              ),
              default: () =>
                row.trangThaiDotGiamGia === 'EXPIRED'
                  ? 'Không thể thay đổi trạng thái (Đã kết thúc)'
                  : row.trangThai === 'ACTIVE'
                    ? 'Đang hoạt động'
                    : 'Không hoạt động',
            }}
          </NTooltip>
        </NSpace>
      )
    },
  },
]

// Watch filters to refresh
watch(
  filterModel,
  () => {
    pagination.page = 1
    fetchList()
  },
  { deep: true },
)

function processRoute() {
  if (route.path === '/dot-giam-gia/add') {
    isEdit.value = false
    formModel.value = {
      id: '',
      maDotGiamGia: '',
      tenDotGiamGia: '',
      giaTriGiamGia: null as any,
      ngayBatDau: null,
      ngayKetThuc: null,
      moTa: '',
    }
    selectedProductIds.value = []
    originalCampaignDetails.value = null
    productSearchText.value = ''
    productPage.value = 1
    showForm.value = true
  }
  else if (route.path.startsWith('/dot-giam-gia/update/')) {
    const id = route.params.id as string || route.path.split('/').pop()
    if (id) {
      isEdit.value = true
      productSearchText.value = ''
      productPage.value = 1
      loadDetail(id).then(() => {
        showForm.value = true
      })
    }
  }
  else {
    showForm.value = false
  }
}

watch(() => route.path, () => {
  processRoute()
})

onMounted(() => {
  fetchList()
  fetchAllProducts()
  processRoute()
})
</script>

<template>
  <div class="flex flex-col p-4 bg-gray-50">
    <NSpace v-if="!showForm" vertical size="large">
      <div class="mb-2">
        <h1 class="text-2xl font-bold text-gray-800 tracking-tight m-0">
          Quản lý đợt giảm giá
        </h1>
      </div>
      <div v-if="!showForm" class="space-y-6 animate-fade-in">
        <NCard title="Bộ lọc tìm kiếm" class="shadow-sm border-none rounded-xl mb-4">
          <NForm label-placement="top" :show-feedback="false" size="large">
            <NGrid :cols="24" :x-gap="12" :y-gap="12">
              <NGridItem :span="8">
                <NFormItem label="Từ khóa tìm kiếm">
                  <NInput
                    v-model:value="filterModel.searchText"
                    placeholder="Mã hoặc tên đợt giảm giá"
                    clearable
                    size="large"
                  />
                </NFormItem>
              </NGridItem>

              <NGridItem :span="8">
                <NFormItem label="Trạng thái">
                  <NSelect
                    v-model:value="filterModel.trangThai"
                    placeholder="Chọn trạng thái"
                    :options="[
                      { label: 'Sắp diễn ra', value: 'COMING_SOON' },
                      { label: 'Đang diễn ra', value: 'ONGOING' },
                      { label: 'Kết thúc', value: 'EXPIRED' },
                      { label: 'Tạm dừng', value: 'PAUSED' },
                      { label: 'Bị hủy', value: 'CANCELLED' },
                    ]"
                    clearable
                    size="large"
                  />
                </NFormItem>
              </NGridItem>

              <NGridItem :span="8">
                <NFormItem label="Khoảng thời gian áp dụng">
                  <div style="display: flex; gap: 8px; width: 100%;">
                    <NDatePicker
                      v-model:value="filterModel.thoiGian"
                      type="datetimerange"
                      clearable
                      style="flex: 1"
                      format="dd/MM/yyyy HH:mm:ss"
                      :actions="null"
                      size="large"
                    />
                    <NTooltip trigger="hover">
                      <template #trigger>
                        <NButton size="large" style="background-color: #A88148; border: 1px solid #A88148; padding: 0 14px; border-radius: 4px;" @click="handleResetFilter">
                          <template #icon>
                            <icon-park-outline-refresh style="color: white;" />
                          </template>
                        </NButton>
                      </template>
                      <span>Làm mới bộ lọc</span>
                    </NTooltip>
                  </div>
                </NFormItem>
              </NGridItem>
            </NGrid>
          </NForm>
        </NCard>

        <NCard class="shadow-sm border-none rounded-xl">
          <div class="mb-6 flex items-start gap-3 flex-col">
            <div class="flex items-center gap-2 w-full">
              <div class="w-8 h-8 rounded-lg bg-orange-50 flex items-center justify-center text-[#A88148]">
                <icon-park-outline-file-editing />
              </div>
              <div>
                <h2 class="text-base font-bold text-gray-800 m-0">
                  Danh sách đợt giảm giá
                </h2>
                <p class="text-xs text-gray-500 m-0">
                  Quản lý các đợt giảm giá
                </p>
              </div>

              <div class="ml-auto flex items-center gap-2">
                <NTooltip trigger="hover">
                  <template #trigger>
                    <NButton size="large" style="background-color: #A88148; border: none; color: white; border-radius: 6px; font-weight: 600; padding: 0 14px; font-size: 15px; height: 42px;" @click="handleAdd">
                      <template #icon>
                        <icon-park-outline-plus style="color: white; font-size: 18px;" />
                      </template>
                    </NButton>
                  </template>
                  <span>Thêm đợt giảm giá mới</span>
                </NTooltip>
              </div>
            </div>
          </div>

          <NSpace vertical size="large">
            <NDataTable
              :columns="columns"
              :data="listData"
              :loading="loading"
              :scroll-x="1400"
              bordered
              striped
              size="small"
            />

            <div class="flex items-center justify-between w-full">
              <!-- Trái: tổng số -->
              <span class="text-sm text-gray-500">Tổng {{ pagination.itemCount }} đợt giảm giá</span>

              <!-- Giữa: số trang -->
              <NPagination
                v-model:page="pagination.page"
                :page-count="Math.ceil(pagination.itemCount / pagination.pageSize)"
                :page-size="pagination.pageSize"
                :page-slot="7"
                :show-size-picker="false"
                @update:page="pagination.onChange"
              />

              <!-- Phải: chọn số phần tử / trang -->
              <NSelect
                v-model:value="pagination.pageSize"
                :options="[
                  { label: '5 / trang', value: 5 },
                  { label: '10 / trang', value: 10 },
                  { label: '20 / trang', value: 20 },
                  { label: '30 / trang', value: 30 },
                  { label: '50 / trang', value: 50 },
                ]"
                size="small"
                style="width: 120px;"
                @update:value="pagination.onUpdatePageSize"
              />
            </div>
          </NSpace>
        </NCard>
      </div>
    </NSpace>

    <!-- ==================== VIEW 2: FORM CREATE/EDIT (SIDE-BY-SIDE) ==================== -->
    <div v-else class="animate-fade-in space-y-6">
      <div class="flex items-center gap-3 mb-4">
        <NButton circle quaternary size="medium" @click="handleCancelForm">
          <template #icon>
            <icon-park-outline-arrow-left class="text-xl" />
          </template>
        </NButton>
        <h1 class="text-2xl font-bold text-slate-800">
          {{ isEdit ? 'Cập nhật đợt giảm giá' : 'Thêm đợt giảm giá mới' }}
        </h1>
      </div>

      <NGrid :cols="24" :x-gap="20" :y-gap="20">
        <!-- LEFT COLUMN: CAMPAIGN INFO -->
        <NGridItem :span="8">
          <NCard class="shadow-md border-slate-100 min-h-[500px]">
            <template #header>
              <div class="flex items-center gap-2">
                <div class="w-8 h-8 rounded bg-rose-50 flex items-center justify-center text-rose-500">
                  <icon-park-outline-ticket-one class="text-lg" />
                </div>
                <span class="font-bold text-slate-800 text-lg">Thông tin đợt giảm</span>
              </div>
            </template>

            <NForm ref="formRef" :model="formModel" label-placement="top" class="mt-4">
              <NFormItem label="Tên đợt" required>
                <NInput v-model:value="formModel.tenDotGiamGia" placeholder="Nhập tên đợt giảm giá" />
              </NFormItem>

              <div class="flex gap-4">
                <NFormItem label="Giá trị giảm (%)" required class="flex-1">
                  <NInputNumber
                    v-model:value="formModel.giaTriGiamGia"
                    :min="1"
                    :max="100"
                    style="width: 100%"
                  />
                </NFormItem>
              </div>

              <div class="flex gap-4">
                <NFormItem label="Từ ngày" required class="flex-1">
                  <NDatePicker
                    v-model:value="formModel.ngayBatDau"
                    type="datetime"
                    format="dd/MM/yyyy HH:mm:ss"
                    style="width: 100%"
                    :disabled="isStartDateDisabled"
                  />
                </NFormItem>
                <NFormItem label="Đến ngày" required class="flex-1">
                  <NDatePicker
                    v-model:value="formModel.ngayKetThuc"
                    type="datetime"
                    format="dd/MM/yyyy HH:mm:ss"
                    style="width: 100%"
                  />
                </NFormItem>
              </div>

              <NFormItem label="Mô tả">
                <NInput
                  v-model:value="formModel.moTa"
                  type="textarea"
                  placeholder="Nhập mô tả..."
                  :autosize="{ minRows: 2, maxRows: 4 }"
                />
              </NFormItem>
            </NForm>

            <NButton
              color="#b08d57"
              block
              size="large"
              class="mt-6 font-bold"
              @click="handleSaveCampaign"
            >
              <template #icon>
                <icon-park-outline-check-one />
              </template>
              {{ isEdit ? 'Cập nhật đợt giảm giá' : 'Tạo đợt giảm giá' }}
            </NButton>
          </NCard>
        </NGridItem>

        <!-- RIGHT COLUMN: CHỌN SẢN PHẨM ÁP DỤNG -->
        <NGridItem :span="16">
          <NCard class="shadow-md border-slate-100 min-h-[500px]">
            <template #header>
              <div class="flex justify-between items-center w-full">
                <div class="flex items-center gap-2">
                  <div class="w-8 h-8 rounded bg-blue-50 flex items-center justify-center text-blue-500">
                    <icon-park-outline-search class="text-lg" />
                  </div>
                  <div>
                    <span class="font-bold text-slate-800 text-lg">Chọn sản phẩm áp dụng</span>
                    <div class="text-sm font-medium text-slate-600">
                      Đã chọn {{ selectedProductIds.filter(id => !String(id).startsWith('prod_')).length }} biến thể
                    </div>
                  </div>
                </div>
              </div>
            </template>

            <!-- PRODUCT SEARCH FILTER -->
            <div class="flex gap-3 mb-4 mt-2">
              <NInput
                v-model:value="productSearchText"
                placeholder="Tìm theo tên hoặc mã sản phẩm..."
                clearable
                class="flex-1"
                @keyup.enter="handleProductSearch"
              />
              <NButton color="#b08d57" @click="handleProductSearch">
                <template #icon>
                  <icon-park-outline-search />
                </template>
                Tìm kiếm
              </NButton>
            </div>

            <!-- PRODUCTS TABLE -->
            <NDataTable
              v-model:checked-row-keys="selectedProductIds"
              :columns="flatProductColumns"
              :data="paginatedProducts"
              :row-key="(row) => row.id"
              class="border border-slate-100 rounded"
              :scroll-x="900"
            />

            <!-- CUSTOM PAGINATION FOR PRODUCTS -->
            <div class="flex justify-between items-center mt-4">
              <div class="flex items-center gap-2 text-slate-500">
                <span>Hiển thị</span>
                <NSelect
                  v-model:value="productPageSize"
                  :options="[
                    { label: '5 dòng', value: 5 },
                    { label: '10 dòng', value: 10 },
                    { label: '20 dòng', value: 20 },
                    { label: '50 dòng', value: 50 },
                  ]"
                  style="width: 100px"
                  size="small"
                />
              </div>
              <NPagination
                v-model:page="productPage"
                :page-count="productPageCount"
                size="medium"
                @update:page="handleProductPageChange"
              />
            </div>
          </NCard>
        </NGridItem>
      </NGrid>
    </div>
  </div>
</template>

<style scoped>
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

/* Animations and other existing styles */
.animate-fade-in {
  animation: fadeIn 0.4s ease-out;
}
@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
