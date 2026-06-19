<script setup lang="tsx">
import type { DataTableColumns } from 'naive-ui'
import { useBoolean } from '@/hooks'
import {
  NButton, NCard, NDataTable, NDatePicker, NForm, NFormItem,
  NGrid, NGridItem, NInput, NInputNumber, NPagination, NSelect,
  NSpace, NSwitch, NTag, NTooltip, NCheckbox,
} from 'naive-ui'
import { computed, onMounted, reactive, ref, watch } from 'vue'
import {
  changeStatusDotGiamGia,
  createDotGiamGia,
  getDetailDotGiamGia,
  getDanhSachMauSac,
  getDanhSachKichCo,
  searchDotGiamGia,
  searchSanPhamChiTietDotGiamGia,
  updateDotGiamGia,
  getSanPhamList,
} from '@/service/api/admin/dotgiamgia'
import { useRoute, useRouter } from 'vue-router'
import dayjs from 'dayjs'

const PRIMARY = '#A88148'
const DEFAULT_PRODUCT_IMAGE = '/default-product.svg'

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

// ================== STATE ==================
const { bool: loading, setTrue: startLoading, setFalse: endLoading } = useBoolean(false)
const showForm = ref(false)
const listData = ref<DotGiamGia[]>([])

const route = useRoute()
const router = useRouter()

// Filtering
const filterModel = ref({
  searchText: '',
  ngayBatDau: null as number | null,
  ngayKetThuc: null as number | null,
  trangThai: null as string | null,
})

// Main pagination
const pagination = reactive({
  page: 1,
  pageSize: 5,
  itemCount: 0,
  onChange: (page: number) => { pagination.page = page; fetchList() },
  onUpdatePageSize: (pageSize: number) => { pagination.pageSize = pageSize; pagination.page = 1; fetchList() },
})

// Form state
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
const originalCampaignDetails = ref<any>(null)

// ================== BẢNG CHỌN SPCT (phía phải trên) ==================
const spctFilterKeyword = ref('')
const spctFilterMauSac = ref<string | null>(null)
const spctFilterKichCo = ref<string | null>(null)
const spctPage = ref(1)
const spctPageSize = ref(5)
const spctTotalItems = ref(0)
const spctList = ref<any[]>([])
const selectedVariantIds = ref<string[]>([])
const variantsMap = ref<Record<string, any[]>>({})
const expandedRowKeys = ref<string[]>([])

// Danh sách màu sắc / kích cỡ cho dropdown filter
const mauSacOptions = ref<{ label: string; value: string }[]>([])
const kichCoOptions = ref<{ label: string; value: string }[]>([])

// ================== BẢNG SPCT ĐÃ CHỌN (phía phải dưới) ==================
const selectedSpctList = ref<any[]>([])
const selectedSpctKeyword = ref('')
const selectedSpctPage = ref(1)
const selectedSpctPageSize = ref(5)
const checkedSelectedSpctIds = ref<string[]>([])
const selectedSpctFilterMauSac = ref<string | null>(null)
const selectedSpctFilterKichCo = ref<string | null>(null)

// ================== HELPERS ==================
function formatDateTime(time: string | number | null) {
  if (!time) return '---'
  return dayjs(time).format('DD/MM/YYYY HH:mm:ss')
}
function formatDateForApi(time: number | null) {
  if (!time) return null
  return dayjs(time).format('YYYY-MM-DD HH:mm:ss')
}
function parsePageable(body: any): { data: any[], total: number } {
  // Cấu trúc: { status, data: { data: [...], totalElements, totalPages, currentPage } }
  if (body?.data?.data !== undefined) {
    return { data: body.data.data || [], total: body.data.totalElements || 0 }
  }
  if (body?.data?.content !== undefined) {
    return { data: body.data.content || [], total: body.data.totalElements || 0 }
  }
  if (Array.isArray(body?.data)) {
    return { data: body.data, total: body.totalElements || body.data.length }
  }
  return { data: [], total: 0 }
}

// ================== FETCH MAIN LIST ==================
async function fetchList() {
  startLoading()
  try {
    const payload = {
      keyword: filterModel.value.searchText || null,
      ngayBatDau: filterModel.value.ngayBatDau ? formatDateForApi(filterModel.value.ngayBatDau) : null,
      ngayKetThuc: filterModel.value.ngayKetThuc ? dayjs(filterModel.value.ngayKetThuc).endOf('day').format('YYYY-MM-DD HH:mm:ss') : null,
      trangThai: filterModel.value.trangThai || null,
      page: pagination.page,
      size: pagination.pageSize,
    }
    const res = await searchDotGiamGia(payload)
    const { data: items, total } = parsePageable(res.data)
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
    pagination.itemCount = total
  }
  catch (error: any) {
    window.$message?.error(`Lỗi khi tải danh sách: ${error?.response?.data?.message || error.message}`)
  }
  finally {
    endLoading()
  }
}

// ================== FETCH BẢNG SẢN PHẨM ==================
async function fetchSanPhamList() {
  try {
    const res = await getSanPhamList({
      page: spctPage.value,
      size: spctPageSize.value,
      keyword: spctFilterKeyword.value || null,
    })
    const { data, total } = parsePageable(res.data)
    spctList.value = data
    spctTotalItems.value = total
    
    // Pre-fetch variants for these products
    if (data.length > 0) {
      const productIds = data.map((p: any) => p.id)
      const varRes = await searchSanPhamChiTietDotGiamGia({
        page: 1,
        size: 1000,
        idSanPham: productIds,
        idMauSac: spctFilterMauSac.value || null,
        idKichCo: spctFilterKichCo.value || null,
      })
      const { data: variants } = parsePageable(varRes.data)
      const vMap: Record<string, any[]> = {}
      data.forEach((p: any) => vMap[p.id] = [])
      variants.forEach((v: any) => {
        if (vMap[v.idSanPham]) {
          vMap[v.idSanPham].push(v)
        }
      })
      variantsMap.value = vMap
    } else {
      variantsMap.value = {}
    }
  }
  catch (error: any) {
    console.error('fetchSanPhamList error:', error)
  }
}

// ================== FETCH DROPDOWN MÀU SẮC / KÍCH CỠ ==================
async function fetchMauSac() {
  try {
    const res = await getDanhSachMauSac()
    const list = res.data?.data || res.data || []
    mauSacOptions.value = list.map((m: any) => ({ label: m.tenMauSac, value: m.id }))
  }
  catch (e) { console.error('fetchMauSac error:', e) }
}

async function fetchKichCo() {
  try {
    const res = await getDanhSachKichCo()
    const list = res.data?.data || res.data || []
    kichCoOptions.value = list.map((k: any) => ({ label: k.tenKichCo, value: k.id }))
  }
  catch (e) { console.error('fetchKichCo error:', e) }
}

// ================== LOAD DETAIL (khi edit) ==================
async function loadDetail(id: string) {
  try {
    const res = await getDetailDotGiamGia(id)
    const data = res.data?.data || res.data
    originalCampaignDetails.value = data
    formModel.value = {
      id: data.id,
      maDotGiamGia: data.maDotGiamGia,
      tenDotGiamGia: data.tenDotGiamGia,
      giaTriGiamGia: Number(data.giaTriGiamGia),
      ngayBatDau: dayjs(data.ngayBatDau).valueOf(),
      ngayKetThuc: dayjs(data.ngayKetThuc).valueOf(),
      moTa: data.moTa ?? '',
    }
    // Ghi nhớ các SPCT đã được lưu trước
    const chiTiets = data.chiTiets || []
    selectedVariantIds.value = chiTiets.map((ct: any) => ct.sanPhamChiTietId)
    // Fetch đủ thông tin SPCT đã chọn để hiện bảng dưới
    if (selectedVariantIds.value.length > 0) {
      try {
        const spctRes = await searchSanPhamChiTietDotGiamGia({
          page: 1,
          size: 200,
          idSanPham: null,
          keyword: null,
        })
        const { data: allSpct } = parsePageable(spctRes.data)
        const savedPriceMap = new Map(chiTiets.map((ct: any) => [ct.sanPhamChiTietId, ct]))
        selectedSpctList.value = allSpct
          .filter((s: any) => selectedVariantIds.value.includes(s.id))
          .map((s: any) => ({
            ...s,
            giaTrcGiamGia: savedPriceMap.get(s.id)?.giaTrcGiamGia,
            giaSauGiam: savedPriceMap.get(s.id)?.giaSauGiam,
          }))
        checkedSelectedSpctIds.value = [...selectedVariantIds.value]
      }
      catch (e) { console.error('Failed to load selected SPCTs:', e) }
    }
  }
  catch (error: any) {
    window.$message?.error(`Không thể tải chi tiết đợt giảm giá: ${error.message}`)
  }
}

// ================== HANDLERS ==================
function handleResetFilter() {
  filterModel.value = {
    searchText: '',
    ngayBatDau: null,
    ngayKetThuc: null,
    trangThai: null,
  }
}

function resetFormState() {
  formModel.value = { id: '', maDotGiamGia: '', tenDotGiamGia: '', giaTriGiamGia: null, ngayBatDau: null, ngayKetThuc: null, moTa: '' }
  selectedVariantIds.value = []
  selectedSpctList.value = []
  spctList.value = []
  spctPage.value = 1
  spctTotalItems.value = 0
  variantsMap.value = {}
  expandedRowKeys.value = []
  spctFilterKeyword.value = ''
  spctFilterMauSac.value = null
  spctFilterKichCo.value = null
  selectedSpctKeyword.value = ''
  selectedSpctFilterMauSac.value = null
  selectedSpctFilterKichCo.value = null
  selectedSpctPage.value = 1
  checkedSelectedSpctIds.value = []
  originalCampaignDetails.value = null
}

function handleAdd() {
  isEdit.value = false
  resetFormState()
  showForm.value = true
  fetchSanPhamList()
  router.push('/dot-giam-gia/add')
}

async function handleEdit(row: DotGiamGia) {
  isEdit.value = true
  resetFormState()
  await loadDetail(row.id)
  showForm.value = true
  fetchSanPhamList()
  router.push(`/dot-giam-gia/update/${row.id}`)
}

function handleCancelForm() {
  showForm.value = false
  router.push('/dot-giam-gia')
  fetchList()
}

function updateSelectedSpctList(items: any[], isAdd: boolean) {
  let list = [...selectedSpctList.value]
  let checkedIds = [...checkedSelectedSpctIds.value]
  
  if (isAdd) {
    items.forEach(item => {
      if (!list.some(x => x.id === item.id)) {
        list.push(item)
      }
      if (!checkedIds.includes(item.id)) {
        checkedIds.push(item.id)
      }
    })
  } else {
    const idsToRemove = items.map(x => x.id)
    list = list.filter(x => !idsToRemove.includes(x.id))
    checkedIds = checkedIds.filter(x => !idsToRemove.includes(x))
  }
  
  selectedSpctList.value = list
  checkedSelectedSpctIds.value = checkedIds
}

const selectedProductKeys = computed(() => {
  return spctList.value.filter(p => {
    const vars = variantsMap.value[p.id] || []
    return vars.length > 0 && vars.every(v => selectedVariantIds.value.includes(v.id))
  }).map(p => p.id)
})

function handleProductCheck(keys: Array<string | number>) {
  const newProductIds = keys as string[]
  const currentProductIds = spctList.value.map(p => p.id)
  
  const addedProducts = newProductIds.filter(id => !selectedProductKeys.value.includes(id))
  const removedProducts = currentProductIds.filter(id => selectedProductKeys.value.includes(id) && !newProductIds.includes(id))

  let currentVarIds = [...selectedVariantIds.value]
  
  addedProducts.forEach(pId => {
    const vars = variantsMap.value[pId] || []
    const varIds = vars.map(v => v.id)
    const newIds = new Set([...currentVarIds, ...varIds])
    currentVarIds = Array.from(newIds)
    updateSelectedSpctList(vars, true)
  })

  removedProducts.forEach(pId => {
    const vars = variantsMap.value[pId] || []
    const varIds = vars.map(v => v.id)
    currentVarIds = currentVarIds.filter(id => !varIds.includes(id))
    updateSelectedSpctList(vars, false)
  })

  selectedVariantIds.value = currentVarIds
}

function handleSpctPageChange(p: number) {
  spctPage.value = p
  fetchSanPhamList()
}

function handleResetSpctFilter() {
  spctFilterKeyword.value = ''
  spctFilterMauSac.value = null
  spctFilterKichCo.value = null
  spctPage.value = 1
  fetchSanPhamList()
}

// Tính toán danh sách SPCT đã chọn (filtered by keyword, color, size)
const filteredSelectedSpct = computed(() => {
  let list = selectedSpctList.value
  if (selectedSpctKeyword.value) {
    const kw = selectedSpctKeyword.value.toLowerCase()
    list = list.filter(s =>
      (s.maSanPhamChiTiet || '').toLowerCase().includes(kw)
      || (s.tenSanPham || '').toLowerCase().includes(kw)
    )
  }
  if (selectedSpctFilterMauSac.value) {
    list = list.filter(s => s.idMauSac === selectedSpctFilterMauSac.value || s.mauSac === selectedSpctFilterMauSac.value)
  }
  if (selectedSpctFilterKichCo.value) {
    list = list.filter(s => s.idKichCo === selectedSpctFilterKichCo.value || s.kichCo === selectedSpctFilterKichCo.value)
  }
  return list
})

function handleDeleteSelectedSpct(id: string) {
  selectedVariantIds.value = selectedVariantIds.value.filter(x => x !== id)
  selectedSpctList.value = selectedSpctList.value.filter(x => x.id !== id)
  checkedSelectedSpctIds.value = checkedSelectedSpctIds.value.filter(x => x !== id)
}

function handleCheckedSelectedSpctChange(keys: Array<string | number>) {
  checkedSelectedSpctIds.value = keys as string[]
}

function handleBulkDeleteSelectedSpct() {
  if (checkedSelectedSpctIds.value.length === 0) return
  selectedVariantIds.value = selectedVariantIds.value.filter(id => !checkedSelectedSpctIds.value.includes(id))
  selectedSpctList.value = selectedSpctList.value.filter(s => !checkedSelectedSpctIds.value.includes(s.id))
  checkedSelectedSpctIds.value = []
}

function handleResetSelectedSpctFilter() {
  selectedSpctKeyword.value = ''
  selectedSpctFilterMauSac.value = null
  selectedSpctFilterKichCo.value = null
  selectedSpctPage.value = 1
}

const pagedSelectedSpct = computed(() => {
  const start = (selectedSpctPage.value - 1) * selectedSpctPageSize.value
  return filteredSelectedSpct.value.slice(start, start + selectedSpctPageSize.value)
})

// ================== VALIDATE & SAVE ==================
const isStartDateDisabled = computed(() => {
  if (!isEdit.value) return false
  const original = listData.value.find(d => d.id === formModel.value.id)
  if (original) return dayjs(original.ngayBatDau).isBefore(dayjs())
  return false
})

const tenDotGiamGiaError = computed(() => {
  const ten = formModel.value.tenDotGiamGia
  if (ten && ten.length > 0) {
    if (ten.trim().length === 0) {
      return 'Tên đợt giảm giá không được chỉ chứa khoảng trắng'
    }
    if (ten.trim().length < 3) {
      return 'Tên đợt giảm giá phải có ít nhất 3 ký tự'
    }
  }
  return ''
})

const ngayBatDauError = computed(() => {
  const start = formModel.value.ngayBatDau
  const end = formModel.value.ngayKetThuc
  if (!start) return ''
  
  const now = dayjs()
  if (!isEdit.value || !isStartDateDisabled.value) {
    if (dayjs(start).isBefore(now.subtract(1, 'minute'))) {
      return 'Thời gian bắt đầu không được nhỏ hơn thời gian hiện tại'
    }
  }
  
  const startHour = dayjs(start).hour()
  if (startHour === 0) {
    return 'Không được chọn giờ bắt đầu là 00h'
  }
  
  if (end && start >= end) {
    return 'Ngày bắt đầu phải nhỏ hơn ngày kết thúc'
  }
  
  return ''
})

const ngayKetThucError = computed(() => {
  const start = formModel.value.ngayBatDau
  const end = formModel.value.ngayKetThuc
  if (!end) return ''
  
  const now = dayjs()
  if (dayjs(end).isBefore(now)) {
    return 'Thời gian kết thúc không được nhỏ hơn thời gian hiện tại'
  }
  
  const endDate = dayjs(end)
  if (endDate.hour() === 23 && endDate.minute() === 59) {
    return 'Không được chọn giờ kết thúc là 23h59'
  }
  
  if (start && start >= end) {
    return 'Ngày kết thúc phải lớn hơn ngày bắt đầu'
  }
  
  return ''
})

async function handleSaveCampaign() {
  formModel.value.tenDotGiamGia = formModel.value.tenDotGiamGia.trim()
  if (!formModel.value.tenDotGiamGia) {
    window.$message?.error('Vui lòng nhập tên đợt giảm giá'); return
  }
  if (formModel.value.tenDotGiamGia.length < 3) {
    window.$message?.error('Tên đợt giảm giá phải có ít nhất 3 ký tự'); return
  }
  // Validate trùng tên đợt giảm giá
  try {
    const checkRes = await searchDotGiamGia({ keyword: formModel.value.tenDotGiamGia.trim(), page: 1, size: 50 })
    const { data: existingItems } = parsePageable(checkRes.data)
    const tenInput = formModel.value.tenDotGiamGia.trim().toLowerCase()
    const isDuplicate = existingItems.some((item: any) => {
      const tenExisting = (item.tenDotGiamGia || '').trim().toLowerCase()
      if (isEdit.value) {
        return tenExisting === tenInput && item.id !== formModel.value.id
      }
      return tenExisting === tenInput
    })
    if (isDuplicate) {
      window.$message?.error('Tên đợt giảm giá đã tồn tại, vui lòng chọn tên khác'); return
    }
  }
  catch {
    // Bỏ qua lỗi kiểm tra trùng tên, tiếp tục lưu
  }
  if (!formModel.value.giaTriGiamGia || formModel.value.giaTriGiamGia <= 0) {
    window.$message?.error('Giá trị giảm phải lớn hơn 0'); return
  }
  if (formModel.value.giaTriGiamGia > 100) {
    window.$message?.error('Giảm theo phần trăm không được vượt quá 100%'); return
  }
  if (formModel.value.moTa && formModel.value.moTa.length > 255) {
    window.$message?.error('Mô tả không được vượt quá 255 ký tự'); return
  }
  if (!formModel.value.ngayBatDau || !formModel.value.ngayKetThuc) {
    window.$message?.error('Vui lòng chọn thời gian bắt đầu và kết thúc'); return
  }
  const now = dayjs()
  if (!isEdit.value || !isStartDateDisabled.value) {
    if (dayjs(formModel.value.ngayBatDau).isBefore(now.subtract(1, 'minute'))) {
      window.$message?.error('Thời gian bắt đầu không được nhỏ hơn thời gian hiện tại'); return
    }
  }
  if (dayjs(formModel.value.ngayKetThuc).isBefore(now)) {
    window.$message?.error('Thời gian kết thúc không được nhỏ hơn thời gian hiện tại'); return
  }
  if (formModel.value.ngayBatDau >= formModel.value.ngayKetThuc) {
    window.$message?.error('Ngày bắt đầu phải nhỏ hơn ngày kết thúc'); return
  }
  const startHour = dayjs(formModel.value.ngayBatDau).hour()
  if (startHour === 0) {
    window.$message?.error('Không được chọn giờ bắt đầu là 00h'); return
  }
  const endDate = dayjs(formModel.value.ngayKetThuc)
  if (endDate.hour() === 23 && endDate.minute() === 59) {
    window.$message?.error('Không được chọn giờ kết thúc là 23h59'); return
  }
  if (checkedSelectedSpctIds.value.length === 0) {
    window.$message?.error('Vui lòng chọn ít nhất 1 sản phẩm chi tiết trong danh sách đã áp dụng'); return
  }

  const payload = {
    id: formModel.value.id || undefined,
    maDotGiamGia: formModel.value.maDotGiamGia,
    tenDotGiamGia: formModel.value.tenDotGiamGia,
    giaTriGiamGia: formModel.value.giaTriGiamGia,
    ngayBatDau: dayjs(formModel.value.ngayBatDau).format('YYYY-MM-DD HH:mm:ss'),
    ngayKetThuc: dayjs(formModel.value.ngayKetThuc).format('YYYY-MM-DD HH:mm:ss'),
    moTa: formModel.value.moTa || null,
    sanPhamChiTietIds: checkedSelectedSpctIds.value,
  }

  try {
    if (isEdit.value) {
      await updateDotGiamGia(payload)
      window.$message?.success('Cập nhật đợt giảm giá thành công')
    }
    else {
      await createDotGiamGia(payload)
      window.$message?.success('Tạo đợt giảm giá thành công')
    }
    showForm.value = false
    router.push('/dot-giam-gia')
    fetchList()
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

// renderVariantsTable removed

const spctColumns = computed(() => [
  { type: 'selection' as const, width: 40, align: 'center' as const },
  {
    title: 'STT', key: 'stt', width: 50, align: 'center' as const,
    render: (_: any, index: number) => (spctPage.value - 1) * spctPageSize.value + index + 1,
  },
  {
    title: 'Mã', key: 'maSanPham', width: 110, align: 'center' as const,
    render: (v: any) => <span style="font-family:monospace;color:#111827;font-weight:600;font-size:12px">{v.maSanPham}</span>,
  },
  {
    title: 'Tên SP', key: 'tenSanPham', align: 'center' as const, ellipsis: { tooltip: true },
    render: (v: any) => <span class="text-slate-800" style="font-size:13px">{v.tenSanPham || '---'}</span>,
  },
  {
    title: 'Thương hiệu', key: 'tenThuongHieu', width: 130, align: 'center' as const,
    render: (v: any) => <span style="color:#18a058;font-weight:600">{v.tenThuongHieu || '---'}</span>,
  },
])

// ================== COLUMNS BẢNG SPCT ĐÃ CHỌN (phía dưới) ==================
const selectedSpctColumns = computed(() => [
  { type: 'selection' as const, width: 40, align: 'center' as const },
  {
    title: 'STT', key: 'stt', width: 64, align: 'center' as const,
    render: (_: any, index: number) => (selectedSpctPage.value - 1) * selectedSpctPageSize.value + index + 1,
  },
  {
    title: 'Ảnh', key: 'hinhAnh', width: 110, align: 'center' as const,
    render: (v: any) => (
      <div style="position:relative;width:64px;height:64px;margin:0 auto">
        <img
          src={v.hinhAnh || DEFAULT_PRODUCT_IMAGE}
          alt="ảnh"
          style="width:100%;height:100%;object-fit:cover;border-radius:8px;border:1px solid #e5e7eb;background:#fff;"
          onError={(e: any) => {
            if (e.target.src.endsWith(DEFAULT_PRODUCT_IMAGE))
              return
            e.target.src = DEFAULT_PRODUCT_IMAGE
          }}
        />
        {formModel.value.giaTriGiamGia && (
          <span style="position:absolute;top:-6px;right:-8px;background-color:#e11d48;color:white;font-size:10px;font-weight:700;padding:2px 6px;border-radius:999px;line-height:1">
            -{formModel.value.giaTriGiamGia}%
          </span>
        )}
      </div>
    ),
  },
  {
    title: 'Mã', key: 'maSanPhamChiTiet', width: 150, align: 'center' as const,
    render: (v: any) => <span style="font-family:monospace;color:#111827;font-weight:600;font-size:12px">{v.maSanPhamChiTiet}</span>,
  },
  {
    title: 'Tên SP', key: 'tenSanPham', minWidth: 220, align: 'center' as const, ellipsis: { tooltip: true },
    render: (v: any) => <span class="font-medium" style={`color:${PRIMARY};font-size:13px`}>{v.tenSanPham || '---'}</span>,
  },
  {
    title: 'Màu sắc', key: 'mauSac', width: 140, align: 'center' as const,
    render: (v: any) => <span style="font-size:12px;color:#4b5563;font-weight:500">{v.mauSac || '---'}</span>,
  },
  {
    title: 'Kích cỡ', key: 'kichCo', width: 120, align: 'center' as const,
    render: (v: any) => <span style="font-size:12px;color:#4b5563;font-weight:500">{v.kichCo || '---'}</span>,
  },
  {
    title: 'Giá áp dụng', key: 'giaApDung', width: 180, align: 'center' as const,
    render: (v: any) => {
      const giaBan = Number(v.giaTrcGiamGia ?? v.giaBan) || 0
      const pct = Number(formModel.value.giaTriGiamGia) || 0
      const giaGiam = v.giaSauGiam != null
        ? Number(v.giaSauGiam)
        : (pct > 0 ? Math.round(giaBan * (1 - pct / 100)) : giaBan)
      return (
        <div style="line-height:1.45;font-size:13px;text-align:center">
          {pct > 0 && (
            <div style="text-decoration:line-through;color:#9ca3af;font-size:11px">
              {giaBan.toLocaleString('vi-VN')} đ
            </div>
          )}
          <div style="color:#dc2626;font-weight:700">
            {giaGiam.toLocaleString('vi-VN')} đ
          </div>
        </div>
      )
    },
  },
])
const statusMap: Record<string, { type: 'default' | 'success' | 'error' | 'warning' | 'info', label: string }> = {
  COMING_SOON: { type: 'warning', label: 'Sắp diễn ra' },
  ONGOING: { type: 'success', label: 'Đang diễn ra' },
  EXPIRED: { type: 'error', label: 'Kết thúc' },
  PAUSED: { type: 'info', label: 'Tạm dừng' },
  CANCELLED: { type: 'error', label: 'Bị hủy' },
}

const columns: DataTableColumns<DotGiamGia> = [
  {
    title: 'STT', key: 'stt', align: 'center', width: 60,
    render: (_, index) => (pagination.page - 1) * pagination.pageSize + index + 1,
  },
  { title: 'Mã đợt', key: 'maDotGiamGia', align: 'center', width: 130 },
  { title: 'Tên đợt giảm giá', key: 'tenDotGiamGia', align: 'center', width: 220, ellipsis: { tooltip: true } },
  {
    title: 'Giá trị giảm', key: 'giaTriGiamGia', align: 'center', width: 130,
    render: (row) => (
      <span style="font-weight:600;color:#d03050">Giảm {row.giaTriGiamGia}%</span>
    ),
  },
  {
    title: 'Thời gian áp dụng', key: 'thoiGian', align: 'center', width: 320,
    render: row => (
      <div style="display:inline-block;text-align:left;">
        <div><span style="display:inline-block;width:35px;color:#888">Từ:</span> {formatDateTime(row.ngayBatDau)}</div>
        <div style="margin-top:4px"><span style="display:inline-block;width:35px;color:#888">Đến:</span> {formatDateTime(row.ngayKetThuc)}</div>
      </div>
    ),
  },
  {
    title: 'Trạng thái', key: 'trangThai', align: 'center', width: 140,
    render: (row) => {
      const cfg = statusMap[row.trangThaiDotGiamGia] || { type: 'default', label: 'Không xác định' }
      return <NTag type={cfg.type} bordered={false} round={true}>{cfg.label}</NTag>
    },
  },
  {
    title: 'Hành động', key: 'actions', align: 'center', width: 130,
    render: (row) => {
      const isEnded = row.trangThaiDotGiamGia === 'EXPIRED' || row.trangThaiDotGiamGia === 'CANCELLED'
      return (
        <NSpace justify="center">
          <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
            {{
              trigger: () => (
                <NButton class="shift-guard-mutate" size="medium" style="background:#f5ecd9;padding:6px 10px;border:none;border-radius:8px;" onClick={() => handleEdit(row)}>
                  <icon-park-outline-edit style="color: #A88148; font-size: 18px;" />
                </NButton>
              ),
              default: () => isEnded ? 'Xem thông tin đợt giảm giá' : 'Chỉnh sửa đợt giảm giá',
            }}
          </NTooltip>
          <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
            {{
              trigger: () => (
                <div style="display: flex; align-items: center; justify-content: center; height: 100%;">
                  <NSwitch
                    class="shift-guard-mutate"
                    size="small"
                    value={row.trangThaiDotGiamGia === 'EXPIRED' ? false : row.trangThai === 'ACTIVE'}
                    disabled={row.trangThaiDotGiamGia === 'EXPIRED'}
                    themeOverrides={{ railColorActive: '#A88148' }}
                    onUpdateValue={() => handleToggleStatus(row)}
                  />
                </div>
              ),
              default: () =>
                row.trangThaiDotGiamGia === 'EXPIRED'
                  ? 'Không thể thay đổi trạng thái (Đã kết thúc)'
                  : row.trangThai === 'ACTIVE' ? 'Đang hoạt động' : 'Không hoạt động',
            }}
          </NTooltip>
        </NSpace>
      )
    },
  },
]

// ================== WATCHERS ==================
watch(filterModel, () => { pagination.page = 1; fetchList() }, { deep: true })
watch(() => route.path, () => processRoute())

// ================== ROUTE HANDLING ==================
function processRoute() {
  if (route.path === '/dot-giam-gia/add') {
    isEdit.value = false
    resetFormState()
    showForm.value = true
    fetchSanPhamList()
    fetchMauSac()
    fetchKichCo()
  }
  else if (route.path.startsWith('/dot-giam-gia/update/')) {
    const id = route.params.id as string || route.path.split('/').pop()
    if (id) {
      isEdit.value = true
      resetFormState()
      loadDetail(id).then(() => {
        showForm.value = true
        fetchSanPhamList()
        fetchMauSac()
        fetchKichCo()
      })
    }
  }
  else {
    showForm.value = false
  }
}

onMounted(() => {
  fetchList()
  processRoute()
})
</script>

<template>
  <div class="flex flex-col p-4 bg-gray-50">
    <!-- ==================== VIEW 1: DANH SÁCH ==================== -->
    <NSpace v-if="!showForm" vertical size="large">
      <div class="mb-2">
        <h1 class="text-2xl font-bold text-gray-800 tracking-tight m-0">
          Quản lý đợt giảm giá
        </h1>
      </div>

      <div class="space-y-6 animate-fade-in">
        <!-- Bộ lọc -->
        <NCard title="Bộ lọc tìm kiếm" class="shadow-sm border-none rounded-xl mb-4">
          <NForm :model="filterModel" label-placement="top" :show-feedback="false">
            <NGrid :cols="24" :x-gap="12" :y-gap="12">
              <NFormItemGi :span="6" label="Từ khóa tìm kiếm">
                <NInput
                  v-model:value="filterModel.searchText"
                  placeholder="Mã hoặc tên đợt giảm giá"
                  clearable
                />
              </NFormItemGi>

              <NFormItemGi :span="6" label="Ngày bắt đầu">
                <NDatePicker
                  v-model:value="filterModel.ngayBatDau"
                  type="date"
                  format="dd-MM-yyyy"
                  clearable
                  style="width: 100%"
                />
              </NFormItemGi>

              <NFormItemGi :span="6" label="Ngày kết thúc">
                <NDatePicker
                  v-model:value="filterModel.ngayKetThuc"
                  type="date"
                  format="dd-MM-yyyy"
                  clearable
                  style="width: 100%"
                />
              </NFormItemGi>

              <NFormItemGi :span="5" label="Trạng thái">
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
                />
              </NFormItemGi>

              <NFormItemGi :span="1" label=" ">
                <div style="display: flex; justify-content: flex-end; width: 100%;">
                  <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
                    <template #trigger>
                      <NButton
                        color="#A88148"
                        style="padding: 0 14px; border-radius: 4px; width: 100%; height: 34px;"
                        @click="handleResetFilter"
                      >
                        <template #icon>
                          <icon-park-outline-refresh style="color: white;" />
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

        <!-- Bảng danh sách -->
        <NCard class="shadow-sm border-none rounded-xl">
          <div class="flex items-center justify-between mb-4">
            <div class="flex items-center gap-2">
              <div class="w-8 h-8 rounded-lg bg-orange-50 flex items-center justify-center text-[#A88148]">
                <icon-park-outline-ticket />
              </div>
              <div>
                <h2 class="text-base font-bold text-gray-800 m-0">Danh sách đợt giảm giá</h2>
                <p class="text-xs text-gray-500 m-0">Quản lý các đợt giảm giá</p>
              </div>
            </div>
            <div class="ml-auto flex items-center gap-2">
              <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
                <template #trigger>
                  <NButton class="shift-guard-mutate" color="#A88148" style="border-radius: 6px; font-weight: 600; padding: 0 14px; font-size: 15px; height: 34px;" @click="handleAdd">
                    <template #icon>
                      <icon-park-outline-plus style="color: white; font-size: 18px;" />
                    </template>
                  </NButton>
                </template>
                <span>Thêm đợt giảm giá mới</span>
              </NTooltip>
            </div>
          </div>

          <NSpace vertical size="large">
            <NDataTable
              :columns="columns"
              :data="listData"
              :loading="loading"
              :scroll-x="1200"
              bordered
              striped
              size="small"
            />

            <div class="flex items-center justify-between w-full">
              <span class="text-sm text-gray-500">Tổng {{ pagination.itemCount }} đợt giảm giá</span>
              <NPagination
                v-model:page="pagination.page"
                :page-count="Math.ceil(pagination.itemCount / pagination.pageSize)"
                :page-size="pagination.pageSize"
                :page-slot="7"
                :show-size-picker="false"
                @update:page="pagination.onChange"
              />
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

    <!-- ==================== VIEW 2: FORM THÊM / CHỈNH SỬA ==================== -->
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

      <NGrid class="discount-top-grid" :cols="24" :x-gap="20" :y-gap="20">
        <!-- CỘT TRÁI: THÔNG TIN ĐỢT GIẢM GIÁ -->
        <NGridItem class="discount-top-item" :span="10">
          <NCard class="discount-top-card discount-info-card shadow-sm border-slate-100 rounded-xl">
            <template #header>
              <span class="font-bold text-slate-800 text-lg">Thông tin đợt giảm giá</span>
            </template>

            <NForm :model="formModel" label-placement="top" class="mt-2">
              <div class="discount-form-grid discount-form-grid--name">
                <div>
                  <NFormItem 
                    label="Tên đợt giảm giá" 
                    required
                    :validation-status="tenDotGiamGiaError ? 'error' : undefined"
                    :feedback="tenDotGiamGiaError || undefined"
                  >
                    <NInput
                      v-model:value="formModel.tenDotGiamGia"
                      placeholder="Đợt giảm giá hay"
                      show-count
                      :maxlength="100"
                      @blur="formModel.tenDotGiamGia = formModel.tenDotGiamGia.trim()"
                    />
                  </NFormItem>
                </div>
                <div>
                  <NFormItem
                    label="Phần trăm giảm giá (%)"
                    required
                    :validation-status="formModel.giaTriGiamGia !== null && formModel.giaTriGiamGia > 100 ? 'error' : undefined"
                    :feedback="formModel.giaTriGiamGia !== null && formModel.giaTriGiamGia > 100 ? 'Phần trăm giảm giá không được vượt quá 100%' : undefined"
                  >
                    <NInputNumber
                      v-model:value="formModel.giaTriGiamGia"
                      :min="1"
                      :max="1000"
                      style="width: 100%"
                      placeholder="10"
                      @update:value="(v: number | null) => { if (v !== null && v > 1000) formModel.giaTriGiamGia = 1000 }"
                    />
                  </NFormItem>
                </div>
              </div>

              <div class="discount-form-grid">
                <div>
                  <NFormItem
                    label="Ngày bắt đầu"
                    required
                    :validation-status="ngayBatDauError ? 'error' : undefined"
                    :feedback="ngayBatDauError || undefined"
                  >
                    <NDatePicker
                      v-model:value="formModel.ngayBatDau"
                      type="datetime"
                      format="yyyy-MM-dd HH:mm:ss"
                      style="width: 100%"
                      :disabled="isStartDateDisabled"
                    />
                  </NFormItem>
                </div>
                <div>
                  <NFormItem
                    label="Ngày kết thúc"
                    required
                    :validation-status="ngayKetThucError ? 'error' : undefined"
                    :feedback="ngayKetThucError || undefined"
                  >
                    <NDatePicker
                      v-model:value="formModel.ngayKetThuc"
                      type="datetime"
                      format="yyyy-MM-dd HH:mm:ss"
                      style="width: 100%"
                    />
                  </NFormItem>
                </div>
              </div>

              <NFormItem label="Mô tả">
                <NInput
                  v-model:value="formModel.moTa"
                  type="textarea"
                  placeholder="Mô tả..."
                  show-count
                  :maxlength="255"
                  :autosize="{ minRows: 4, maxRows: 6 }"
                />
              </NFormItem>
            </NForm>

            <div class="flex justify-between items-center mt-6">
              <NButton
                style="border-radius: 6px; padding: 0 20px; font-weight: 500;"
                @click="handleCancelForm"
              >
                Hủy
              </NButton>
              <NButton
                class="shift-guard-mutate"
                color="#A88148"
                style="border-radius: 6px; padding: 0 20px; font-weight: 600;"
                @click="handleSaveCampaign"
              >
                {{ isEdit ? 'Cập nhật và Áp dụng' : 'Tạo và Áp dụng' }}
              </NButton>
            </div>
          </NCard>
        </NGridItem>

        <!-- CỘT PHẢI: CHỌN SPCT -->
        <NGridItem class="discount-top-item" :span="14">
          <div class="flex flex-col gap-5 h-full">

            <!-- BẢNG TRÊN: DANH SÁCH SPCT ĐỂ CHỌN -->
            <NCard class="discount-top-card shadow-sm border-slate-100 rounded-xl">
              <template #header>
                <span class="font-bold text-slate-800 text-lg">Danh sách sản phẩm</span>
              </template>

              <div class="product-filter-grid mb-4">
                <div class="filter-field product-filter-keyword">
                  <span class="filter-label">Tên SP / Mã SP</span>
                  <NInput
                    v-model:value="spctFilterKeyword"
                    placeholder="Tìm tên/mã..."
                    clearable
                    @update:value="() => { spctPage = 1; fetchSanPhamChiTiet() }"
                  />
                </div>
                <div class="filter-action">
                  <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
                    <template #trigger>
                      <NButton
                        color="#A88148"
                        class="discount-filter-refresh"
                        @click="handleResetSpctFilter"
                      >
                        <template #icon>
                          <icon-park-outline-refresh style="color: white;" />
                        </template>
                      </NButton>
                    </template>
                    <span>Làm mới bộ lọc</span>
                  </NTooltip>
                </div>
              </div>

              <NDataTable
                :columns="spctColumns"
                :data="spctList"
                :row-key="row => row.id"
                :checked-row-keys="selectedProductKeys"
                @update:checked-row-keys="handleProductCheck"
                :scroll-x="600"
                size="small"
                bordered
                striped
              />

              <div class="flex items-center justify-between mt-4">
                <span class="text-sm text-gray-500">Tổng: {{ spctTotalItems }} sản phẩm</span>
                <NPagination
                  v-model:page="spctPage"
                  :page-count="Math.ceil(spctTotalItems / spctPageSize) || 1"
                  :page-size="spctPageSize"
                  :show-size-picker="false"
                  @update:page="handleSpctPageChange"
                />
                <NSelect
                  v-model:value="spctPageSize"
                  :options="[{ label: '5 / trang', value: 5 }, { label: '10 / trang', value: 10 }, { label: '20 / trang', value: 20 }]"
                  size="small"
                  style="width: 110px"
                  @update:value="(v: number) => { spctPageSize = v; spctPage = 1; fetchSanPhamChiTiet() }"
                />
              </div>
            </NCard>

          </div>
        </NGridItem>
      </NGrid>

      <!-- BẢNG DƯỚI: DANH SÁCH SPCT ĐÃ CHỌN -->
      <NCard v-if="selectedSpctList.length > 0" class="shadow-sm border-slate-100 rounded-xl">
        <template #header>
          <span class="font-bold text-slate-800 text-lg">Danh sách Sản Phẩm Chi Tiết đã áp dụng</span>
        </template>

        <div class="selected-spct-filter mb-4">
          <div class="filter-field">
            <span class="filter-label">Tên SP</span>
            <NInput
              v-model:value="selectedSpctKeyword"
              placeholder="Tìm kiếm theo mã hoặc tên..."
              clearable
            />
          </div>
          <div class="filter-field">
            <span class="filter-label">Màu sắc</span>
            <NSelect
              v-model:value="selectedSpctFilterMauSac"
              :options="mauSacOptions"
              placeholder="Màu"
              clearable
            />
          </div>
          <div class="filter-field">
            <span class="filter-label">Kích cỡ</span>
            <NSelect
              v-model:value="selectedSpctFilterKichCo"
              :options="kichCoOptions"
              placeholder="Kích cỡ"
              clearable
            />
          </div>
          <div class="filter-action">
            <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
              <template #trigger>
                <NButton
                  color="#A88148"
                  class="discount-filter-refresh"
                  @click="handleResetSelectedSpctFilter"
                >
                  <template #icon>
                    <icon-park-outline-refresh style="color: white;" />
                  </template>
                </NButton>
              </template>
              <span>Làm mới bộ lọc</span>
            </NTooltip>
          </div>
        </div>

        <NDataTable
          :columns="selectedSpctColumns"
          :data="pagedSelectedSpct"
          :row-key="(row: any) => row.id"
          :checked-row-keys="checkedSelectedSpctIds"
          keep-selection
          size="small"
          class="selected-products-table"
          bordered
          striped
          :scroll-x="1120"
          @update:checked-row-keys="handleCheckedSelectedSpctChange"
        />

        <div class="flex items-center justify-between mt-4">
          <span class="text-sm text-gray-500">Tổng: {{ filteredSelectedSpct.length }} sản phẩm đã chọn</span>
          <NPagination
            v-model:page="selectedSpctPage"
            :page-count="Math.ceil(filteredSelectedSpct.length / selectedSpctPageSize) || 1"
            :page-size="selectedSpctPageSize"
            :show-size-picker="false"
          />
          <NSelect
            v-model:value="selectedSpctPageSize"
            :options="[{ label: '5 / trang', value: 5 }, { label: '10 / trang', value: 10 }, { label: '20 / trang', value: 20 }]"
            size="small"
            style="width: 110px"
          />
        </div>
      </NCard>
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
:deep(.n-form-item-label__text) {
  white-space: nowrap;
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
:deep(.n-data-table-th) {
  background-color: #f9fafb;
  color: #4b5563;
  padding-top: 12px;
  padding-bottom: 12px;
}
:deep(.n-data-table-td) {
  color: #4b5563;
  padding-top: 14px;
  padding-bottom: 14px;
}
:deep(.selected-products-table .n-data-table-td) {
  padding-top: 12px;
  padding-bottom: 12px;
}
:deep(.n-tag) {
  font-size: 13px;
}
:deep(.n-pagination) {
  font-size: 14px;
}
.discount-top-grid :deep(.n-grid-item) {
  display: flex;
}
.discount-top-card {
  width: 100%;
  height: 100%;
}
.discount-info-card :deep(.n-card__content) {
  display: flex;
  flex-direction: column;
  height: calc(100% - 58px);
}
.discount-info-card :deep(.n-form) {
  flex: 1;
}
.discount-filter-card :deep(.n-card-header) {
  padding-bottom: 8px;
}
.discount-filter-card :deep(.n-card__content) {
  padding-top: 0;
}
.discount-filter-grid {
  display: grid;
  grid-template-columns: minmax(220px, 1fr) minmax(260px, 1fr) minmax(220px, 1fr) 34px;
  gap: 12px;
  align-items: end;
}
.filter-field {
  display: flex;
  flex-direction: column;
  gap: 6px;
  min-width: 0;
}
.filter-label {
  color: #6b7280;
  font-size: 12px;
  font-weight: 600;
  line-height: 1;
}
.filter-action {
  display: flex;
  align-items: flex-end;
  justify-content: flex-end;
  height: 56px;
}
.discount-filter-refresh {
  width: 34px;
  min-width: 34px;
  height: 34px;
  padding: 0;
  border-radius: 4px;
}
.discount-form-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 1fr);
  gap: 12px;
}
.discount-form-grid--name {
  grid-template-columns: minmax(0, 1fr) minmax(0, 1fr);
}
.discount-form-grid :deep(.n-input),
.discount-form-grid :deep(.n-input-number),
.discount-form-grid :deep(.n-date-picker) {
  width: 100%;
}
.product-filter-grid,
.selected-spct-filter {
  display: grid;
  grid-template-columns: minmax(260px, 1.5fr) minmax(180px, 1fr) minmax(180px, 1fr) 34px;
  gap: 12px;
  align-items: end;
  width: 100%;
}
.product-filter-grid {
  grid-template-columns: minmax(0, 1fr) 34px;
  justify-content: stretch;
}
.animate-fade-in {
  animation: fadeIn 0.35s ease-out;
}
@media (max-width: 900px) {
  .discount-filter-grid,
  .product-filter-grid,
  .selected-spct-filter {
    grid-template-columns: 1fr;
    max-width: none;
  }
  .filter-action {
    justify-content: flex-start;
    height: auto;
  }
  .discount-form-grid,
  .discount-form-grid--name {
    grid-template-columns: 1fr;
  }
}
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(8px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
