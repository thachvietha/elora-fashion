<script setup lang="tsx">
import { ref, onMounted, computed, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  NCard,
  NGrid,
  NGridItem,
  NIcon,
  NButton,
  NDivider,
  NDataTable,
  NSelect,
  NCollapseTransition,
  NSpace,
  NForm,
  NFormItemGi,
  NInput,
  NTooltip,
  NPagination,
  NTag,
  NModal,
  NSlider,
  useDialog,
  useMessage,
} from 'naive-ui'
import {
  ArrowBackOutline,
  HourglassOutline,
  FlagOutline,
  LocationOutline,
  CubeOutline,
  TimeOutline,
  CheckmarkCircleOutline,
  CloseCircleOutline,
  BagCheckOutline,
  NavigateOutline,
  FilterOutline,
} from '@vicons/ionicons5'
import {
  getHoaDonById,
  getLichSuThanhToanHoaDonById,
  getSanPhamHoaDon,
  getAllMauSacCombobox,
  getAllKichCoCombobox,
  inHoaDonAPI,
  chuyenTTChoXacNhanSangDaXacNhan,
  chuyenTTChoXacNhanSangChoNhapHang,
  chuyenTTDaXacNhanSangChoGiaoHang,
  chuyenTTChoGiaoHangSangDangGiaoHang,
  chuyenTTDangGiaoHangSangDaGiaoHang,
  chuyenTTDaGiaoHangSangDaHoanThanh,
  chuyenTTChoXacNhanSangHuy,
  chuyenTTSangGapSuCo,
  muaLaiAPI
} from '@/service/api/admin/hoadon'
import { getMaxGiaBan } from '@/service/api/admin/sanpham'
import type {
  HoaDonDetailResponse,
  LichSuThanhToanHoaDonResponse,
  SanPhamHoaDonChiTietResponse
} from '@/service/api/admin/hoadon'
import LichSuThaoTacModal from '../components/LichSuThaoTacModal.vue'
import HoanTienModal from '../components/HoanTienModal.vue'
import EditRecipientHoaDonModal from '../components/EditRecipientHoaDonModal.vue'
import type { DataCombobox } from '@/typings/api/api.common.js'
import { useGiaoCaStore } from '@/store'

const router = useRouter()
const route = useRoute()
const hoaDonId = route.params.id as string

const dialog = useDialog()
const message = useMessage()
const giaoCaStore = useGiaoCaStore()
const canEdit = computed(() => giaoCaStore.hasActiveShift)

const hoaDonDetail = ref<HoaDonDetailResponse | null>(null)
const lichSuThanhToan = ref<LichSuThanhToanHoaDonResponse[]>([])
const sanPhamHoaDon = ref<SanPhamHoaDonChiTietResponse[]>([])

const showEditRecipientModal = ref(false)

const phuongThucThanhToanText = computed(() => {
  if (!lichSuThanhToan.value || lichSuThanhToan.value.length === 0) return 'Tiền mặt'
  const ls = lichSuThanhToan.value[0]
  return ls.hinhThucThucTe === 'CHUYEN_KHOAN' ? 'Chuyển khoản' : ls.hinhThucThucTe === 'TIEN_MAT' ? 'Tiền mặt' : ls.hinhThucThucTe || 'Khác'
})

const isChuaThanhToanToanBo = computed(() => {
  if (!lichSuThanhToan.value || lichSuThanhToan.value.length === 0) return true;
  return lichSuThanhToan.value.every(ls => ls.trangThaiThanhToan === 'PENDING' || ls.trangThaiThanhToan === 'FAILED');
})

const isPaidAll = computed(() => {
  if (!lichSuThanhToan.value || lichSuThanhToan.value.length === 0) return false;
  return lichSuThanhToan.value.every(ls => ls.trangThaiThanhToan === 'SUCCESS');
})

const cannotEditAddress = computed(() => {
  if (isPaidAll.value) return true
  if (hoaDonDetail.value?.daDoiDiaChi === 'DA_DOI') return true
  return false
})

const canChangeInfo = computed(() => {
  if (!hoaDonDetail.value) return false
  if (hoaDonDetail.value.daDoiDiaChi === 'DA_DOI') return false
  const isDeliveryOrOnline = hoaDonDetail.value.loaiHoaDon === 'GIAO_HANG' || hoaDonDetail.value.loaiHoaDon === 'TRUC_TUYEN'
  const isBeforeShipping = ['CHO_XAC_NHAN'].includes(hoaDonDetail.value.trangThaiHoaDon)
  return isDeliveryOrOnline && isBeforeShipping && canEdit.value
})

const showFilter = ref(true)
const filterParams = ref({
  tenOrMa: '',
  mauSacId: null as string | null,
  kichCoId: null as string | null,
  donGiaRange: [0, 10000000] as [number, number],
})
const mauSacOptions = ref<DataCombobox>([])
const kichCoOptions = ref<DataCombobox>([])

const sanPhamPage = ref(1)
const sanPhamSize = ref(5)
const sanPhamTotalItems = ref(0)
const maxDonGia = ref(10000000)
const isFirstLoad = ref(true)

const handleResetFilter = () => {
  filterParams.value.tenOrMa = ''
  filterParams.value.mauSacId = null
  filterParams.value.kichCoId = null
  filterParams.value.donGiaRange = [0, maxDonGia.value]
}

const PRIMARY = '#A88148'

const formatCurrency = (val: number) =>
  new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val || 0)

const formatDateTime = (dateVal: any) => {
  if (!dateVal) return ''
  if (Array.isArray(dateVal)) {
    const [y, m, d, h, min, s] = dateVal
    return new Date(y, m - 1, d, h || 0, min || 0, s || 0).toLocaleString('vi-VN')
  }
  return new Date(dateVal).toLocaleString('vi-VN')
}

const formatAddress = (addressString: string | undefined | null) => {
  if (!addressString) return '—'
  try {
    const obj = JSON.parse(addressString)
    if (obj && obj.diaChiChiTiet) {
      return `${obj.diaChiChiTiet}, ${obj.phuongXa}, ${obj.tinhThanh}`
    }
  } catch (e) {
    // Not JSON
  }
  return addressString
}

const fetchOptions = async () => {
  try {
    const [res1, res2] = await Promise.all([
      getAllMauSacCombobox(),
      getAllKichCoCombobox()
    ])
    mauSacOptions.value = res1
    kichCoOptions.value = res2
  } catch (error) {
    console.error('Lỗi khi tải combobox:', error)
  }
}

const fetchSanPham = async () => {
  try {
    const sanPham = await getSanPhamHoaDon({
      page: sanPhamPage.value,
      size: sanPhamSize.value,
      tenOrMa: filterParams.value.tenOrMa.trim() || undefined,
      mauSacId: filterParams.value.mauSacId || undefined,
      kichCoId: filterParams.value.kichCoId || undefined,
      donGiaFrom: filterParams.value.donGiaRange[0] > 0 ? filterParams.value.donGiaRange[0] : undefined,
      donGiaTo: filterParams.value.donGiaRange[1] < maxDonGia.value ? filterParams.value.donGiaRange[1] : undefined,
    }, hoaDonId)
    sanPhamHoaDon.value = sanPham.items
    sanPhamTotalItems.value = sanPham.totalItems
    
    if (isFirstLoad.value) {
      if (sanPham.items && sanPham.items.length > 0 && sanPham.items[0].maxDonGia != null) {
        const max = Number(sanPham.items[0].maxDonGia);
        if (max > 0) {
          maxDonGia.value = max;
          filterParams.value.donGiaRange = [0, max];
        }
      }
      isFirstLoad.value = false;
    }
  } catch (error) {
    console.error('Lỗi khi tải sản phẩm hóa đơn:', error)
  }
}

const fetchHoaDonDetail = async () => {
  try {
    hoaDonDetail.value = await getHoaDonById(hoaDonId)
  } catch (error) {
    console.error('Lỗi khi tải chi tiết hóa đơn:', error)
  }
}

const fetchLichSuThanhToan = async () => {
  try {
    lichSuThanhToan.value = await getLichSuThanhToanHoaDonById(hoaDonId)
  } catch (error) {
    console.error('Lỗi khi tải lịch sử thanh toán:', error)
  }
}

const fetchDetail = async () => {
  await Promise.all([
    fetchHoaDonDetail(),
    fetchLichSuThanhToan(),
    fetchSanPham()
  ])
}

let timeout: any = null
watch(
  () => [filterParams.value.tenOrMa, filterParams.value.mauSacId, filterParams.value.kichCoId, filterParams.value.donGiaRange],
  () => {
    sanPhamPage.value = 1
    clearTimeout(timeout)
    timeout = setTimeout(() => {
      fetchSanPham()
    }, 500)
  }
)

onMounted(() => {
  if (hoaDonId) {
    fetchDetail()
    fetchOptions()
  }
})

const goBack = () => {
  router.push('/hoa-don')
}

const handleInHoaDon = () => {
  dialog.warning({
    title: 'Xác nhận in hóa đơn',
    content: 'Bạn có chắc chắn muốn in hóa đơn này không?',
    positiveText: 'In hóa đơn',
    negativeText: 'Hủy',
    positiveButtonProps: { color: '#A88148' },
    onPositiveClick: () => {
      const loadingMsg = message.loading('Đang xuất hóa đơn...', { duration: 0 })

      inHoaDonAPI(hoaDonId)
        .then((res) => {
          const blob = new Blob([res.data], { type: 'application/pdf' })
          const url = window.URL.createObjectURL(blob)
          const link = document.createElement('a')
          link.href = url
          link.setAttribute('download', `hoa-don-${hoaDonId}.pdf`)
          document.body.appendChild(link)
          link.click()
          link.remove()
          window.URL.revokeObjectURL(url)
          message.success('Xuất hóa đơn thành công')
        })
        .catch((error: any) => {
          message.error(error.message || 'Lỗi khi in hóa đơn')
        })
        .finally(() => {
          loadingMsg.destroy()
        })
    }
  })
}

const productColumns = [
  { title: 'STT', key: 'stt', width: 60, align: 'center', titleAlign: 'center', render: (row: any) => row.orderNumber },
  { title: 'Mã sản phẩm', key: 'maSanPham', align: 'center', titleAlign: 'center', render: (row: any) => row.maSanPham },
  { title: 'Mã SPCT', key: 'maSanPhamChiTiet', align: 'center', titleAlign: 'center', render: (row: any) => row.maSanPhamChiTiet },
  { title: 'Tên sản phẩm', key: 'tenSanPham', align: 'center', titleAlign: 'center', render: (row: any) => row.tenSanPham },
  { title: 'Kích cỡ', key: 'tenKichCo', align: 'center', titleAlign: 'center' },
  { title: 'Màu sắc', key: 'tenMauSac', align: 'center', titleAlign: 'center' },
  { title: 'Số lượng', key: 'soLuong', align: 'center', titleAlign: 'center' },
  { title: 'Đơn giá', key: 'donGia', align: 'center', titleAlign: 'center', render: (row: any) => formatCurrency(row.donGia) },
  { title: 'Thành tiền', key: 'thanhTien', align: 'center', titleAlign: 'center', render: (row: any) => <span style={{ color: PRIMARY }} class="font-medium">{formatCurrency(row.thanhTien)}</span> },
]

const getTrangThaiText = (status: string) => {
  const map: Record<string, string> = {
    'TAO_MOI': 'Tạo mới',
    'CHO_NHAP_HANG': 'Chờ nhập hàng',
    'CHO_XAC_NHAN': 'Chờ xác nhận',
    'DA_XAC_NHAN': 'Đã xác nhận',
    'CHO_GIAO_HANG': 'Chờ giao hàng',
    'DANG_GIAO_HANG': 'Đang giao hàng',
    'GAP_SU_CO': 'Gặp sự cố',
    'DA_GIAO_HANG': 'Đã giao hàng',
    'DA_HOAN_THANH': 'Đã hoàn thành',
    'DA_HUY': 'Đã hủy',

  }
  return map[status] || status
}

const getTrangThaiStyle = (status: string) => {
  switch (status) {
    case 'CHO_NHAP_HANG':
      return { backgroundColor: '#fef3c7', color: '#d97706', border: 'none' }
    case 'CHO_XAC_NHAN':
      return { backgroundColor: '#fef3c7', color: '#d97706', border: 'none' }
    case 'DA_XAC_NHAN':
      return { backgroundColor: '#e0e7ff', color: '#4f46e5', border: 'none' }
    case 'CHO_GIAO_HANG':
      return { backgroundColor: '#fed7aa', color: '#ea580c', border: 'none' }
    case 'DANG_GIAO_HANG':
      return { backgroundColor: '#e0f2fe', color: '#0284c7', border: 'none' }
    case 'GAP_SU_CO':
      return { backgroundColor: '#fef3c7', color: '#b45309', border: 'none' }
    case 'DA_GIAO_HANG':
      return { backgroundColor: '#dcfce7', color: '#16a34a', border: 'none' }
    case 'DA_HOAN_THANH':
      return { backgroundColor: '#ccfbf1', color: '#0d9488', border: 'none' }
    case 'DA_HUY':
      return { backgroundColor: '#fee2e2', color: '#dc2626', border: 'none' }

    default:
      return { backgroundColor: '#f3f4f6', color: '#374151', border: 'none' }
  }
}

const formatStepTime = (val: any) => {
  if (!val) return ''
  let d: Date;
  if (Array.isArray(val)) {
    const [y, m, day, h, min, s] = val
    d = new Date(y, m - 1, day, h || 0, min || 0, s || 0)
  } else {
    d = new Date(val)
  }
  if (isNaN(d.getTime())) return ''
  const h = String(d.getHours()).padStart(2, '0')
  const m = String(d.getMinutes()).padStart(2, '0')
  const s = String(d.getSeconds()).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const year = d.getFullYear()
  return `${h}:${m}:${s} ${day}/${month}/${year}`
}


const DELIVERY_FLOW = [
  { key: 'CHO_XAC_NHAN', label: 'Chờ xác nhận', icon: HourglassOutline },
  { key: 'CHO_NHAP_HANG', label: 'Chờ nhập hàng', icon: HourglassOutline },
  { key: 'DA_XAC_NHAN', label: 'Đã xác nhận', icon: CheckmarkCircleOutline },
  { key: 'CHO_GIAO_HANG', label: 'Chờ giao hàng', icon: CubeOutline },
  { key: 'DANG_GIAO_HANG', label: 'Đang giao hàng', icon: NavigateOutline },
  { key: 'DA_GIAO_HANG', label: 'Đã giao hàng', icon: BagCheckOutline },
  { key: 'DA_HOAN_THANH', label: 'Đã hoàn thành', icon: FlagOutline },
]


const COUNTER_FLOW = [
  { key: 'DA_HOAN_THANH', label: 'Đã hoàn thành', icon: CheckmarkCircleOutline },
  { key: 'DA_HUY', label: 'Đã hủy', icon: CloseCircleOutline },
]

const isCancelledOrRefunded = computed(() => {
  const s = hoaDonDetail.value?.trangThaiHoaDon
  return s === 'DA_HUY' || s === 'YEU_CAU_HUY' || s === 'DA_HOAN_TIEN'
})


const visibleFlow = computed(() => {
  if (!hoaDonDetail.value) return []
  if (hoaDonDetail.value.loaiHoaDon === 'TAI_QUAY') return COUNTER_FLOW
  
  const flow: any[] = []
  const tList = hoaDonDetail.value.thoiGianHanhDong || []
  
  const map: Record<string, string> = {
    'TAO_MOI': 'Tạo mới',
    'CHO_NHAP_HANG': 'Chờ nhập hàng',
    'CHO_XAC_NHAN': 'Chờ xác nhận',
    'DA_XAC_NHAN': 'Đã xác nhận',
    'CHO_GIAO_HANG': 'Chờ giao hàng',
    'DANG_GIAO_HANG': 'Đang giao hàng',
    'GAP_SU_CO': 'Gặp sự cố',
    'DA_GIAO_HANG': 'Đã giao hàng',
    'DA_HOAN_THANH': 'Đã hoàn thành',
    'DA_HUY': 'Đã hủy',
    'YEU_CAU_HUY': 'Yêu cầu hủy',
    'DA_HOAN_TIEN': 'Đã hoàn tiền',
    'SU_CO_GIAO_HANG': 'Sự cố giao hàng'
  }

  tList.forEach((t: any) => {
    let key = Object.keys(map).find(k => map[k] === t.hanhDong)
    
    let icon = CubeOutline
    const baseFlowItem = DELIVERY_FLOW.find(x => x.key === key)
    if (baseFlowItem) icon = baseFlowItem.icon
    else if (key === 'GAP_SU_CO' || key === 'DA_HUY' || key === 'YEU_CAU_HUY' || key === 'SU_CO_GIAO_HANG') icon = CloseCircleOutline
    else if (key === 'TAO_MOI') icon = HourglassOutline

    flow.push({
      key: key || t.hanhDong,
      label: t.hanhDong,
      icon: icon,
      time: t.thoiGianHanhDong
    })
  })

  if (flow.length === 0) {
      flow.push({ 
          key: hoaDonDetail.value.trangThaiHoaDon, 
          label: getTrangThaiText(hoaDonDetail.value.trangThaiHoaDon), 
          icon: HourglassOutline, 
          time: new Date().toISOString() 
      })
  }

  flow.sort((a, b) => new Date(a.time).getTime() - new Date(b.time).getTime())

  return flow
})

const getThoiGianHanhDongItem = (step: any) => {
  if (!hoaDonDetail.value?.thoiGianHanhDong) return null
  return hoaDonDetail.value.thoiGianHanhDong.find((t: any) => 
    t.hanhDong && t.hanhDong.toLowerCase() === step.label.toLowerCase()
  ) || null
}

// --- Lịch sử thao tác Modal ---
const lichSuModalRef = ref<InstanceType<typeof LichSuThaoTacModal> | null>(null)
const hoanTienModalRef = ref<InstanceType<typeof HoanTienModal> | null>(null)

const openLichSuModal = () => {
  lichSuModalRef.value?.openModal()
}

const showStatusModal = ref(false)
const statusNote = ref('')
const nextStatusInfoToApply = ref<{ label: string; action: (data: any) => Promise<any>; nextState: string } | null>(null)
const isCanceling = ref(false)
const isUpdatingStatus = ref(false)

const hasSuCoGiaoHangHistory = computed(() => {
  if (!hoaDonDetail.value?.thoiGianHanhDong) return false;
  return hoaDonDetail.value.thoiGianHanhDong.some(
    (t: any) => t.hanhDong === 'Sự cố giao hàng' || t.hanhDong === 'Gặp sự cố' || t.hanhDong === 'GAP_SU_CO'
  );
})

const nextStatusInfo = computed(() => {
  if (!hoaDonDetail.value) return null
  const current = hoaDonDetail.value.trangThaiHoaDon
  if (current === 'CHO_XAC_NHAN' || current === 'CHO_NHAP_HANG') {
    if (current === 'CHO_NHAP_HANG' && hasSuCoGiaoHangHistory.value) {
      return {
        label: 'Chờ giao hàng',
        action: (data: any) => chuyenTTDaXacNhanSangChoGiaoHang(hoaDonId, data),
        nextState: 'CHO_GIAO_HANG',
        icon: CubeOutline
      }
    }
    return {
      label: 'Xác nhận đơn hàng',
      action: (data: any) => chuyenTTChoXacNhanSangDaXacNhan(hoaDonId, data),
      nextState: 'DA_XAC_NHAN',
      icon: CheckmarkCircleOutline
    }
  }
  if (current === 'DA_XAC_NHAN') {
    return {
      label: 'Chờ giao hàng',
      action: (data: any) => chuyenTTDaXacNhanSangChoGiaoHang(hoaDonId, data),
      nextState: 'CHO_GIAO_HANG',
      icon: CubeOutline
    }
  }
  if (current === 'CHO_GIAO_HANG') {
    return {
      label: 'Giao hàng',
      action: (data: any) => chuyenTTChoGiaoHangSangDangGiaoHang(hoaDonId, data),
      nextState: 'DANG_GIAO_HANG',
      icon: NavigateOutline
    }
  }
  if (current === 'DANG_GIAO_HANG') {
    return {
      label: 'Xác nhận đã giao',
      action: (data: any) => chuyenTTDangGiaoHangSangDaGiaoHang(hoaDonId, data),
      nextState: 'DA_GIAO_HANG',
      icon: BagCheckOutline
    }
  }
  if (current === 'DA_GIAO_HANG') {
    return {
      label: 'Hoàn thành',
      action: (data: any) => chuyenTTDaGiaoHangSangDaHoanThanh(hoaDonId, data),
      nextState: 'DA_HOAN_THANH',
      icon: FlagOutline
    }
  }
  return null
})

const handleChuyenTrangThai = () => {
  const info = nextStatusInfo.value
  if (!info) return
  nextStatusInfoToApply.value = info
  isCanceling.value = false
  statusNote.value = ''
  showStatusModal.value = true
}

const handleChoNhapHang = () => {
  nextStatusInfoToApply.value = {
    label: 'Chờ nhập hàng',
    action: (data: any) => chuyenTTChoXacNhanSangChoNhapHang(hoaDonId, data),
    nextState: 'CHO_NHAP_HANG'
  }
  isCanceling.value = false
  statusNote.value = ''
  showStatusModal.value = true
}

const handleChoGiaoHang = () => {
  nextStatusInfoToApply.value = {
    label: 'Chờ giao hàng',
    action: (data: any) => chuyenTTDaXacNhanSangChoGiaoHang(hoaDonId, data),
    nextState: 'CHO_GIAO_HANG'
  }
  isCanceling.value = false
  statusNote.value = ''
  showStatusModal.value = true
}

const handleSuCoGiaoHang = () => {
  nextStatusInfoToApply.value = {
    label: 'Gặp sự cố giao hàng',
    action: (data: any) => chuyenTTSangGapSuCo(hoaDonId, data),
    nextState: 'GAP_SU_CO'
  }
  isCanceling.value = false
  statusNote.value = ''
  showStatusModal.value = true
}

const handleHuyDonHang = () => {
  nextStatusInfoToApply.value = {
    label: 'Hủy đơn hàng',
    action: (data: any) => chuyenTTChoXacNhanSangHuy(hoaDonId, data),
    nextState: 'DA_HUY'
  }
  isCanceling.value = true
  statusNote.value = ''
  showStatusModal.value = true
}

const confirmStatusChange = async () => {
  if (!nextStatusInfoToApply.value) return

  const nextState = nextStatusInfoToApply.value.nextState
  if (nextState === 'GAP_SU_CO' && !statusNote.value.trim()) {
    message.warning('Vui lòng nhập ghi chú sự cố giao hàng!')
    return
  }

  isUpdatingStatus.value = true
  try {
    await nextStatusInfoToApply.value.action({ ghiChu: statusNote.value })
    message.success(isCanceling.value ? 'Hủy đơn hàng thành công' : 'Cập nhật trạng thái đơn hàng thành công')
    showStatusModal.value = false
    await fetchHoaDonDetail()
    await fetchLichSuThanhToan()
  } catch (error: any) {
    message.error(error.message || 'Lỗi khi cập nhật trạng thái')
  } finally {
    isUpdatingStatus.value = false
  }
}
const handleHoanTien = () => {
  hoanTienModalRef.value?.openModal()
}

const isMuaLaiLoading = ref(false)
const handleMuaLai = async () => {
  if (!canEdit.value) {
    message.warning('Bạn chưa mở ca làm việc!')
    return
  }
  isMuaLaiLoading.value = true
  const loadingMsg = message.loading('Đang xử lý mua lại...', { duration: 0 })
  try {
    const newHdId = await muaLaiAPI(hoaDonId)
    message.success('Tạo đơn mua lại thành công, đang chuyển đến màn bán hàng...')
    router.push({ path: '/ban-hang', query: { id: newHdId } })
  } catch (error: any) {
    message.error(error.message || 'Lỗi khi mua lại đơn hàng')
  } finally {
    loadingMsg.destroy()
    isMuaLaiLoading.value = false
  }
}

const handleSavedInfo = () => {
  fetchDetail()
}
</script>

<template>
  <div class="h-full flex flex-col p-4 bg-gray-50 min-h-screen gap-4">
    <!-- Header -->
    <div class="flex justify-between items-stretch mb-4">
      <div v-if="hoaDonDetail" class="flex flex-col gap-1">
        <div class="flex items-center gap-3">
          <div
            class="w-8 h-8 rounded-full bg-gray-200 flex items-center justify-center text-gray-700 cursor-pointer hover:bg-gray-300 transition-colors"
            @click="goBack">
            <NIcon size="18">
              <ArrowBackOutline />
            </NIcon>
          </div>
          <h1 class="text-2xl font-bold text-gray-800 tracking-tight m-0 flex items-center gap-2">
            Chi tiết hóa đơn
          </h1>
        </div>
        <p class="text-sm text-gray-500 m-0">
          Mã hóa đơn: <span class="font-semibold text-gray-700">{{ hoaDonDetail.maHoaDon }}</span> | Ngày tạo: {{ new
            Date(hoaDonDetail.ngayTao).toLocaleString('vi-VN') }}
        </p>
        <p class="text-xs text-gray-400 m-0">
          Tạo bởi: {{ hoaDonDetail.nguoiTao }}
        </p>
      </div>

      <div v-else class="flex flex-col gap-1">
        <div class="flex items-center gap-3">
          <div
            class="w-8 h-8 rounded-full bg-gray-200 flex items-center justify-center text-gray-700 cursor-pointer hover:bg-gray-300 transition-colors"
            @click="goBack">
            <NIcon size="18">
              <ArrowBackOutline />
            </NIcon>
          </div>
          <h1 class="text-2xl font-bold text-gray-800 tracking-tight m-0">Chi tiết hóa đơn</h1>
        </div>
        <p class="text-sm text-gray-500 m-0">Đang tải dữ liệu...</p>
      </div>

      <div class="flex flex-col justify-end items-end">
        <div class="flex gap-2">
          <NButton v-if="canChangeInfo" class="shift-guard-mutate" color="#A88148"
            style="border-radius: 6px; font-weight: 600; padding: 0 14px; font-size: 14px; height: 34px;"
            @click="showEditRecipientModal = true">
            <template #icon><icon-park-outline-edit /></template>
            Thay đổi thông tin
          </NButton>
          <NButton v-if="canEdit" class="shift-guard-mutate" color="#A88148"
            style="border-radius: 6px; font-weight: 600; padding: 0 14px; font-size: 14px; height: 34px;"
            @click="handleInHoaDon">
            <template #icon><icon-park-outline-printer /></template>
            In hóa đơn
          </NButton>
          <NButton
            v-if="(hoaDonDetail?.trangThaiHoaDon === 'DA_HUY' || hoaDonDetail?.trangThaiHoaDon === 'DA_HOAN_THANH')"
            class="shift-guard-mutate" color="#A88148"
            style="border-radius: 6px; font-weight: 600; padding: 0 14px; font-size: 14px; height: 34px;"
            @click="handleMuaLai" :loading="isMuaLaiLoading">
            <template #icon><icon-park-outline-shopping-cart /></template>
            Mua lại
          </NButton>
        </div>
      </div>
    </div>

    <!-- Hàng 1 -->
    <NGrid :cols="24" :x-gap="16" :y-gap="16">
      <NGridItem :span="16">
        <NCard class="shadow-sm border-none rounded-xl h-full">
          <div class="flex items-center gap-2 mb-6">
            <icon-park-outline-delivery class="text-gray-500 text-lg" />
            <h3 class="font-semibold text-gray-700 text-sm m-0">Trạng thái đơn hàng</h3>
          </div>

          <!-- Stepper động -->
          <div v-if="hoaDonDetail" class="status-stepper px-4 py-4">

            <!-- Loại Tại Quầy: chỉ hiển thị Hoàn thành hoặc Hủy -->
            <div v-if="hoaDonDetail.loaiHoaDon === 'TAI_QUAY'" class="relative flex items-center justify-center px-2">
              <!-- Đường kẻ có màu -->
              <div class="absolute h-[2px] z-0 top-7 transition-all duration-500"
                :style="{ left: '24px', right: '24px', background: hoaDonDetail.trangThaiHoaDon === 'DA_HUY' ? '#dc2626' : PRIMARY }">
              </div>
              <div v-for="(step, idx) in COUNTER_FLOW.filter(s => s.key === hoaDonDetail?.trangThaiHoaDon)"
                :key="step.key" class="relative z-10 flex flex-col items-center gap-1">
                <div
                  class="w-14 h-14 rounded-full flex items-center justify-center text-2xl shadow-md border-4 border-white transition-all duration-300"
                  :style="hoaDonDetail.trangThaiHoaDon === step.key
                    ? (step.key === 'DA_HUY' ? 'background:#dc2626;color:white;' : `background:${PRIMARY};color:white;`)
                    : 'background:#f3f4f6;color:#9ca3af;'">
                  <NIcon>
                    <component :is="step.icon" />
                  </NIcon>
                </div>
                <div class="text-center">
                  <div class="font-semibold text-sm mt-1" :style="hoaDonDetail.trangThaiHoaDon === step.key
                    ? (step.key === 'DA_HUY' ? 'color:#dc2626' : `color:${PRIMARY}`)
                    : 'color:#9ca3af'">
                    {{ step.label }}
                  </div>
                  <div v-if="hoaDonDetail.trangThaiHoaDon === step.key && getThoiGianHanhDongItem(step)"
                    class="text-[10px] text-gray-400 mt-0.5 whitespace-nowrap">
                    {{ formatStepTime(getThoiGianHanhDongItem(step)?.thoiGianHanhDong as string) }}
                  </div>
                </div>
              </div>
            </div>

            <!-- Loại Giao hàng / Trực tuyến: hiển thị flow từ đầu đến trạng thái hiện tại -->
            <div v-else>
              <div class="relative flex items-center justify-between px-2">
                <!-- Đường kẻ PRIMARY luôn hiện xuyên suốt -->
                <div class="absolute h-[2px] z-0 top-6 transition-all duration-500"
                  :style="{ left: '24px', right: '24px', background: PRIMARY }"></div>

                <div v-for="(step, idx) in visibleFlow" :key="step.key + '_' + idx"
                  class="relative z-10 flex flex-col items-center gap-1 flex-1">
                  <div
                    class="w-12 h-12 rounded-full flex items-center justify-center text-xl border-4 border-white shadow transition-all duration-300"
                    :style="`background:${PRIMARY};color:white;`">
                    <NIcon>
                      <component :is="step.icon" />
                    </NIcon>
                  </div>
                  <div class="text-[11px] font-medium text-center max-w-[80px] transition-all duration-300"
                    :style="`color:${PRIMARY};`">
                    {{ step.label }}
                  </div>
                  <div v-if="step.time"
                    class="text-[10px] text-center leading-tight transition-all duration-300 whitespace-nowrap"
                    :style="`color:${PRIMARY}99;`">
                    {{ formatStepTime(step.time) }}
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div class="flex justify-end mt-4">
            <NSpace size="medium">
              <!-- Nút hoàn tiền -->
              <NButton
                v-if="(hoaDonDetail?.trangThaiHoaDon === 'DA_HUY' || hoaDonDetail?.trangThaiHoaDon === 'YEU_CAU_HUY') && hoaDonDetail?.daHoanPhi !== 'DA_HOAN_PHI' && canEdit && !isChuaThanhToanToanBo"
                class="shift-guard-mutate" color="#A88148" ghost
                style="border-radius: 6px; font-weight: 600; padding: 0 14px; font-size: 14px; height: 34px;"
                @click="handleHoanTien">
                Hoàn tiền
              </NButton>

              <!-- Nút hủy đơn hàng -->
              <NButton
                v-if="['CHO_XAC_NHAN', 'CHO_NHAP_HANG', 'DA_XAC_NHAN', 'CHO_GIAO_HANG', 'DANG_GIAO_HANG', 'GAP_SU_CO'].includes(hoaDonDetail?.trangThaiHoaDon || '') && canEdit"
                class="shift-guard-mutate" color="#A88148" ghost
                style="border-radius: 6px; font-weight: 600; padding: 0 14px; font-size: 14px; height: 34px;"
                @click="handleHuyDonHang">
                <template #icon>
                  <NIcon>
                    <CloseCircleOutline />
                  </NIcon>
                </template>
                Hủy đơn hàng
              </NButton>

              <!-- Nút chờ nhập hàng -->
              <NButton v-if="['CHO_XAC_NHAN', 'GAP_SU_CO'].includes(hoaDonDetail?.trangThaiHoaDon || '') && canEdit" class="shift-guard-mutate" color="#A88148" ghost
                style="border-radius: 6px; font-weight: 600; padding: 0 14px; font-size: 14px; height: 34px;"
                @click="handleChoNhapHang">
                <template #icon>
                  <NIcon>
                    <HourglassOutline />
                  </NIcon>
                </template>
                Chờ nhập hàng
              </NButton>

              <!-- Nút chờ giao hàng (từ sự cố) -->
              <NButton v-if="hoaDonDetail?.trangThaiHoaDon === 'GAP_SU_CO' && canEdit" class="shift-guard-mutate" color="#A88148" ghost
                style="border-radius: 6px; font-weight: 600; padding: 0 14px; font-size: 14px; height: 34px;"
                @click="handleChoGiaoHang">
                <template #icon>
                  <NIcon>
                    <CubeOutline />
                  </NIcon>
                </template>
                Chờ giao hàng
              </NButton>

              <!-- Nút Gặp sự cố giao hàng -->
              <NButton v-if="hoaDonDetail?.trangThaiHoaDon === 'DANG_GIAO_HANG' && canEdit" class="shift-guard-mutate" color="#A88148" ghost
                style="border-radius: 6px; font-weight: 600; padding: 0 14px; font-size: 14px; height: 34px;"
                @click="handleSuCoGiaoHang">
                <template #icon>
                  <NIcon>
                    <CloseCircleOutline />
                  </NIcon>
                </template>
                Sự cố giao hàng
              </NButton>

              <!-- Nút chuyển trạng thái tiếp theo -->
              <NButton v-if="nextStatusInfo && canEdit" class="shift-guard-mutate" color="#A88148"
                style="border-radius: 6px; font-weight: 600; padding: 0 14px; font-size: 14px; height: 34px;"
                @click="handleChuyenTrangThai">
                <template #icon>
                  <NIcon>
                    <component :is="nextStatusInfo.icon" />
                  </NIcon>
                </template>
                {{ nextStatusInfo.label }}
              </NButton>

              <NButton color="#A88148"
                style="border-radius: 6px; font-weight: 600; padding: 0 14px; font-size: 14px; height: 34px;"
                @click="openLichSuModal">
                <template #icon>
                  <NIcon>
                    <TimeOutline />
                  </NIcon>
                </template>
                Lịch sử thao tác
              </NButton>
            </NSpace>
          </div>
        </NCard>
      </NGridItem>

      <NGridItem :span="8">
        <NCard class="shadow-sm border-none rounded-xl h-full"
          content-style="display: flex; flex-direction: column; height: 100%;">
          <div class="flex items-center justify-between mb-4">
            <div class="flex items-center gap-2">
              <icon-park-outline-wallet class="text-gray-500 text-lg" />
              <h3 class="font-semibold text-gray-700 text-sm m-0">Tổng kết thanh toán</h3>
            </div>
            <NTag v-if="hoaDonDetail?.daHoanPhi === 'DA_HOAN_PHI'" type="warning" size="small" class="font-semibold"
              :bordered="false" style="color: #ea580c; background-color: #ffedd5;">Đã hoàn phí</NTag>
          </div>
          <div class="flex flex-col flex-1 text-sm mt-2" v-if="hoaDonDetail">
            <div class="flex flex-col justify-around flex-1">
              <div class="flex justify-between items-center text-gray-600 py-2">
                <span>Tổng tiền hàng</span>
                <span class="font-medium text-gray-800">{{ formatCurrency(hoaDonDetail.tongTienTruocGiam) }}</span>
              </div>
              <div v-if="hoaDonDetail.maPhieuGiamGia" class="flex justify-between items-center text-gray-600 py-2">
                <span class="flex items-center gap-2">
                  Giảm giá {{ hoaDonDetail.loaiGiamGia === 'PHAN_TRAM' ? hoaDonDetail.giaTriGiam + '%' :
                    formatCurrency(hoaDonDetail.giaTriGiam) }}
                  <span class="text-xs font-semibold px-2 py-0.5 rounded-full border"
                    style="background:#fff7ed; color:#A88148; border-color:#A88148;">
                    {{ hoaDonDetail.maPhieuGiamGia }}
                  </span>
                </span>
                <span class="font-medium text-green-600">- {{ formatCurrency(hoaDonDetail.tongTienGiamGia) }}</span>
              </div>
              <div v-if="hoaDonDetail.loaiHoaDon !== 'TAI_QUAY'"
                class="flex justify-between items-center text-gray-600 py-2">
                <span class="flex items-center gap-2">
                  Phí vận chuyển
                  <img src="https://res.cloudinary.com/dkeb5f3nm/image/upload/v1780324701/pezqyuc7yttwgd7p2noj.png"
                    alt="GHTK" class="h-10 object-contain" style="max-width: 100px;" />
                </span>
                <span v-if="hoaDonDetail.phiVanChuyen == null || hoaDonDetail.phiVanChuyen === 0"
                  class="font-medium text-green-600">Miễn phí</span>
                <span v-else class="font-medium text-gray-800">+ {{ formatCurrency(hoaDonDetail.phiVanChuyen) }}</span>
              </div>
            </div>

            <div class="mt-2 pb-2">
              <NDivider class="!my-4" />
              <div class="flex justify-between items-center">
                <span class="font-bold text-base uppercase" :style="`color:${PRIMARY}`">TỔNG TIỀN</span>
                <span class="font-bold text-lg" :style="`color:${PRIMARY}`">{{
                  formatCurrency(hoaDonDetail.tongTienSauGiam +
                    (hoaDonDetail.phiVanChuyen || 0)) }}</span>
              </div>
            </div>
          </div>
        </NCard>
      </NGridItem>
    </NGrid>

    <!-- Hàng 2 -->
    <NGrid :cols="24" :x-gap="16" :y-gap="16">
      <NGridItem :span="8">
        <NCard class="shadow-sm border-none rounded-xl h-full">
          <div class="flex items-center gap-2 mb-4">
            <icon-park-outline-user class="text-gray-500 text-lg" />
            <h3 class="font-semibold text-gray-700 text-sm m-0">Thông tin khách hàng</h3>
          </div>
          <div class="space-y-6 text-[13px] mt-6" v-if="hoaDonDetail">
            <div class="flex justify-between items-start gap-4">
              <span class="text-gray-500 whitespace-nowrap">Tên khách hàng:</span>
              <span class="font-semibold text-gray-800 text-right break-words">{{ hoaDonDetail.hoVaTenKhachHang ||
                'Khách vãng lai' }}</span>
            </div>
            <div class="flex justify-between items-start gap-4">
              <span class="text-gray-500 whitespace-nowrap">Số điện thoại:</span>
              <span class="font-medium text-gray-800 text-right break-words">{{ hoaDonDetail.soDienThoaiKhachHang ||
                'Không xác định' }}</span>
            </div>
            <div class="flex justify-between items-start gap-4">
              <span class="text-gray-500 whitespace-nowrap">Email:</span>
              <span class="font-medium text-gray-800 text-right break-all">{{ hoaDonDetail.emailKhachHang || '—'
                }}</span>
            </div>
          </div>
        </NCard>
      </NGridItem>

      <NGridItem :span="8">
        <NCard class="shadow-sm border-none rounded-xl h-full">
          <div class="flex items-center gap-2 mb-4 justify-between">
            <div class="flex items-center gap-2">
              <NIcon class="text-gray-500 text-lg">
                <LocationOutline />
              </NIcon>
              <h3 class="font-semibold text-gray-700 text-sm m-0">Thông tin giao hàng</h3>
            </div>
            <div class="flex items-center gap-2">
              <NTag v-if="isPaidAll" type="default" size="small" class="font-semibold" :bordered="false"
                style="color: #A88148; background-color: #f5f0e6;">Đã thanh toán không được sửa</NTag>
              <NTag v-else-if="hoaDonDetail?.daDoiDiaChi === 'DA_DOI'" type="default" size="small" class="font-semibold"
                :bordered="false" style="color: #A88148; background-color: #f5f0e6;">Đã thay đổi địa chỉ</NTag>
              <NTag v-else-if="hoaDonDetail?.loaiHoaDon !== 'TAI_QUAY'" type="default" size="small"
                class="font-semibold" :bordered="false" style="color: #A88148; background-color: #f5f0e6;">Chưa đổi
                thông tin giao hàng</NTag>
            </div>
          </div>
          <div class="space-y-6 text-[13px] mt-6" v-if="hoaDonDetail">
            <div class="flex justify-between items-start gap-4">
              <span class="text-gray-500 whitespace-nowrap">Địa chỉ:</span>
              <span class="font-medium text-gray-800 text-right break-words">{{
                formatAddress(hoaDonDetail.diaChiKhachHang)
                }}</span>
            </div>
            <div class="flex justify-between items-start gap-4">
              <span class="text-gray-500 whitespace-nowrap">Loại đơn:</span>
              <span class="font-medium text-gray-800 text-right break-words">
                {{ hoaDonDetail.loaiHoaDon === 'TAI_QUAY' ? 'Tại quầy' : hoaDonDetail.loaiHoaDon === 'GIAO_HANG' ? 'Giao hàng' : 'Trực tuyến' }}
              </span>
            </div>
            <div class="flex justify-between items-start gap-4">
              <span class="text-gray-500 whitespace-nowrap">Ghi chú:</span>
              <span class="text-gray-800 text-right break-all">{{ hoaDonDetail.ghiChu || 'Trống' }}</span>
            </div>
          </div>
        </NCard>
      </NGridItem>

      <NGridItem :span="8">
        <NCard class="shadow-sm border-none rounded-xl h-full">
          <div class="flex items-center gap-2 mb-4">
            <icon-park-outline-history class="text-gray-500 text-lg" />
            <h3 class="font-semibold text-gray-700 text-sm m-0">Lịch sử thanh toán</h3>
          </div>
          <div class="mt-4" v-if="lichSuThanhToan.length">
            <div class="flex justify-between items-start mb-4" v-for="(ls, index) in lichSuThanhToan" :key="index">
              <div class="flex items-center gap-2">
                <img
                  v-if="(ls.anhDaiDien && !ls.tenPhuongThuc?.toLowerCase().includes('tiền mặt')) || ls.hinhThucThucTe === 'CHUYEN_KHOAN'"
                  :src="ls.hinhThucThucTe === 'CHUYEN_KHOAN' ? (ls.anhDaiDien || 'https://res.cloudinary.com/dkeb5f3nm/image/upload/v1780107867/udxrr8zxixq8fumuxj4o.jpg') : ls.anhDaiDien"
                  :alt="ls.tenPhuongThuc" class="w-12 h-12 rounded-full object-cover border border-gray-200" />
                <span class="text-gray-700 text-sm font-medium">
                  {{
                    (ls.tenPhuongThuc?.toLowerCase().includes('tiền mặt') &&
                      (ls.tenPhuongThuc?.toLowerCase().includes('chuyển khoản') ||
                        ls.tenPhuongThuc?.toLowerCase().includes('ck')))
                      ? (ls.hinhThucThucTe === 'CHUYEN_KHOAN' ? 'Chuyển khoản VNPay' : ls.hinhThucThucTe === 'TIEN_MAT' ?
                        'Tiền mặt' : ls.tenPhuongThuc)
                      : (ls.tenPhuongThuc || 'Khác')
                  }}
                </span>
              </div>
              <div class="text-right">
                <div class="font-bold text-sm" :style="`color:${PRIMARY}`">{{ formatCurrency(ls.soTien) }}</div>
                <div class="text-gray-400 text-xs mt-1">
                  <span v-if="ls.trangThaiThanhToan === 'PENDING'" class="text-yellow-500 font-medium mr-1">Chưa thanh
                    toán
                  </span>
                  <span v-else-if="ls.trangThaiThanhToan === 'SUCCESS' && ls.thoiGianThanhToan">
                    <span class="text-yellow-500 font-medium mr-1">Đã thanh toán</span> - {{
                      formatDateTime(ls.thoiGianThanhToan) }}
                  </span>
                  <span v-else-if="ls.thoiGianThanhToan">
                    {{ formatDateTime(ls.thoiGianThanhToan) }}
                  </span>
                </div>
              </div>
            </div>
          </div>
          <div class="mt-4 text-center text-gray-400 text-sm" v-else>
            Chưa có lịch sử thanh toán
          </div>
        </NCard>


      </NGridItem>
    </NGrid>

    <!-- Hàng 3 -->
    <NCard class="shadow-sm border-none rounded-xl mt-2 flex-1">
      <div class="flex items-center justify-between mb-4">
        <div class="flex items-center gap-2">
          <NIcon class="text-lg" :style="`color:${PRIMARY}`">
            <CubeOutline />
          </NIcon>
          <h3 class="font-semibold text-gray-700 text-sm m-0">Danh sách sản phẩm ({{ sanPhamTotalItems }})</h3>
        </div>
        <NButton color="#A88148" ghost style="border-radius: 6px; height: 34px; padding: 0 14px;"
          @click="showFilter = !showFilter">
          <template #icon>
            <NIcon>
              <FilterOutline />
            </NIcon>
          </template>
          Bộ lọc
        </NButton>
      </div>

      <NCollapseTransition :show="showFilter">
        <div class="bg-white p-4 rounded-lg mb-4 border border-gray-100 shadow-sm">
          <NForm :model="filterParams" label-placement="top" :show-feedback="false">
            <NGrid :cols="24" :x-gap="16" :y-gap="16">
              <NFormItemGi :span="7" label="Tên hoặc mã sản phẩm">
                <NInput v-model:value="filterParams.tenOrMa" placeholder="Nhập tên hoặc mã sản phẩm" clearable />
              </NFormItemGi>
              <NFormItemGi :span="5" label="Màu sắc">
                <NSelect v-model:value="filterParams.mauSacId" :options="mauSacOptions" placeholder="Chọn màu sắc"
                  clearable />
              </NFormItemGi>
              <NFormItemGi :span="5" label="Kích cỡ">
                <NSelect v-model:value="filterParams.kichCoId" :options="kichCoOptions" placeholder="Chọn kích cỡ"
                  clearable />
              </NFormItemGi>
              <NFormItemGi :span="6"
                :label="`Đơn giá: ${new Intl.NumberFormat('vi-VN').format(filterParams.donGiaRange[0])}đ — ${new Intl.NumberFormat('vi-VN').format(filterParams.donGiaRange[1])}đ`">
                <NSlider v-model:value="filterParams.donGiaRange" range :min="0" :max="maxDonGia"
                  :step="Math.max(1000, Math.floor(maxDonGia / 200))"
                  :format-tooltip="(v: number) => new Intl.NumberFormat('vi-VN').format(v) + 'đ'"
                  :style="`--n-fill-color: #A88148; --n-handle-color: #A88148; --n-indicator-color: #A88148; --n-indicator-text-color: #ffffff;`" />
              </NFormItemGi>
              <NFormItemGi :span="1" label=" ">
                <div style="display: flex; justify-content: flex-end; width: 100%;">
                  <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
                    <template #trigger>
                      <NButton color="#A88148" style="padding: 0 14px; border-radius: 4px; width: 100%; height: 34px;"
                        @click="handleResetFilter">
                        <template #icon><icon-park-outline-refresh style="color: white;" /></template>
                      </NButton>
                    </template>
                    <span>Làm mới bộ lọc</span>
                  </NTooltip>
                </div>
              </NFormItemGi>
            </NGrid>
          </NForm>
        </div>
      </NCollapseTransition>
      <NDataTable :columns="productColumns" :data="sanPhamHoaDon" :bordered="true" size="small"
        class="product-table mb-4" />
      <div class="flex items-center justify-between w-full pb-4">
        <!-- Trái: tổng số -->
        <span class="text-sm text-gray-500">Tổng {{ sanPhamTotalItems }} sản phẩm</span>

        <!-- Giữa: số trang -->
        <NPagination v-model:page="sanPhamPage" :page-count="Math.ceil(sanPhamTotalItems / sanPhamSize)"
          :page-size="sanPhamSize" :page-slot="7" :show-size-picker="false" @update:page="fetchSanPham" />

        <!-- Phải: chọn số phần tử / trang -->
        <NSelect v-model:value="sanPhamSize" :options="[
          { label: '5 / trang', value: 5 },
          { label: '10 / trang', value: 10 },
          { label: '20 / trang', value: 20 },
        ]" size="small" style="width: 120px;"
          @update:value="(size: number) => { sanPhamSize = size; sanPhamPage = 1; fetchSanPham() }" />
      </div>
    </NCard>

    <LichSuThaoTacModal ref="lichSuModalRef" :hoaDonId="hoaDonId" />
    <HoanTienModal ref="hoanTienModalRef" :hoaDonId="hoaDonId" :maHoaDon="hoaDonDetail?.maHoaDon || ''"
      :tenKhachHang="hoaDonDetail?.hoVaTenKhachHang || ''" :phuongThucThanhToan="phuongThucThanhToanText"
      :soTienHoan="Number(hoaDonDetail?.tongTienSauGiam || 0) + Number(hoaDonDetail?.phiVanChuyen || 0)" @success="fetchHoaDonDetail" />

    <EditRecipientHoaDonModal v-model:show="showEditRecipientModal" :hoa-don-id="hoaDonId" :is-paid="cannotEditAddress"
      :old-phi-van-chuyen="hoaDonDetail?.phiVanChuyen || 0" @saved="handleSavedInfo" />

    <NModal v-model:show="showStatusModal" preset="card" style="width: 500px" title="Xác nhận chuyển trạng thái">
      <div class="mb-4">
        <p v-if="hoaDonDetail && nextStatusInfoToApply" class="mb-4 text-gray-700">
          Chuyển trạng thái từ <span class="font-semibold">{{ getTrangThaiText(hoaDonDetail.trangThaiHoaDon) }}</span>
          sang
          <span class="font-semibold" :style="`color: ${PRIMARY}`">{{ getTrangThaiText(nextStatusInfoToApply.nextState)
            }}</span>
        </p>
        <div class="font-medium text-gray-700 mb-1.5">Ghi chú</div>
        <NInput v-model:value="statusNote" type="textarea" placeholder="Nhập ghi chú (tối đa 220 ký tự)..."
          :maxlength="220" show-count :rows="4" />
      </div>
      <template #footer>
        <div class="flex justify-end gap-2">
          <NButton style="height: 34px; border-radius: 6px; padding: 0 14px;" @click="showStatusModal = false">Hủy
          </NButton>
          <NButton color="#A88148" style="height: 34px; border-radius: 6px; padding: 0 14px;"
            @click="confirmStatusChange" :loading="isUpdatingStatus">
            Xác nhận
          </NButton>
        </div>
      </template>
    </NModal>
  </div>
</template>

<style scoped>
:deep(.n-data-table-th) {
  @apply bg-gray-50 font-semibold text-gray-600 text-[13px] py-3;
}

:deep(.n-data-table-td) {
  @apply py-4 text-[13px] text-gray-600;
}

.status-stepper {
  min-height: 120px;
}
</style>
