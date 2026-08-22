<script setup lang="ts">
import { ref, computed, onMounted, onBeforeUnmount, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import CustomerLayout from '@/components/customer/CustomerLayout.vue'
import { NButton, NIcon, NSpin, NDivider, NTag, NInputNumber, NSelect, NFormItem, NInput } from 'naive-ui'
import { useCartStore } from '@/store/customer/useCart'
import { fetchTinhThanhPho, fetchPhuongXaQuanHuyen } from '@/service/api/admin/khachhang'
import { getShippingFee } from '@/service/api/customer/checkout'
import {
  ArrowBackOutline,
  ReceiptOutline,
  PersonOutline,
  CallOutline,
  MailOutline,
  LocationOutline,
  ChatbubbleOutline,
  HourglassOutline,
  CheckmarkCircleOutline,
  CarOutline,
  BagCheckOutline,
  CloseCircleOutline,
  AlertCircleOutline,
  ShieldCheckmarkOutline,
  CreateOutline,
  StarOutline,
  SaveOutline,
  CloseOutline,
  TimeOutline,
  BusinessOutline,
  SettingsOutline,
  CubeOutline,
} from '@vicons/ionicons5'
import {
  getChiTietDonHang,
  huyDonHang,
  suaThongTinGiaoHang,
  suaSanPhamDonHang,
  taoLaiUrlThanhToan,
  type ChiTietDonHangResponse,
} from '@/service/api/customer/donhang'
import { getPublicOrderDetail, huyDonHangPublic, taoLaiUrlThanhToanPublic, suaThongTinGiaoHangPublic, suaSanPhamDonHangPublic } from '@/service/api/customer/traCuuDonHang'

const route = useRoute()
const router = useRouter()

const loading = ref(true)
const detail = ref<ChiTietDonHangResponse | null>(null)

// ─── Cancel ──────────────────────────────────────────────────────────────────
const showCancelConfirm = ref(false)
const cancelNote = ref('')
const cancelLoading = ref(false)

// ─── Edit delivery ────────────────────────────────────────────────────────────
const editingDelivery = ref(false)
const deliveryForm = ref({ hoVaTen: '', soDienThoai: '', diaChi: '', ghiChu: '', phiVanChuyen: 0, diaChiChiTiet: '', tinhThanh: '', maTinhThanh: null as string | null, phuongXa: '', maPhuongXa: null as string | null })
const deliverySaving = ref(false)
const tinhThanhPhoOptions = ref<any[]>([])
const phuongOptions = ref<any[]>([])
const loadingShipFee = ref(false)

async function loadTinhThanhPho() {
  try {
    const res = await fetchTinhThanhPho()
    tinhThanhPhoOptions.value = res.map((p: any) => ({
      label: p.label || p.name || p.tenTinhThanh,
      value: p.value || p.code || p.id,
    }))
  } catch { tinhThanhPhoOptions.value = [] }
}

watch(() => deliveryForm.value.maTinhThanh, async (newVal) => {
  phuongOptions.value = []
  deliveryForm.value.maPhuongXa = null
  deliveryForm.value.phuongXa = ''
  if (!newVal) return
  try {
    const res = await fetchPhuongXaQuanHuyen(newVal)
    phuongOptions.value = res.map((p: any) => ({
      label: p.label || p.name || p.tenPhuongXa,
      value: p.value || p.code || p.id,
    }))
  } catch { phuongOptions.value = [] }
})

watch(() => deliveryForm.value.maPhuongXa, async (newVal) => {
  if (!newVal || !deliveryForm.value.tinhThanh) return
  loadingShipFee.value = true
  try {
    const selectedPhuong = phuongOptions.value.find(p => p.value === newVal)
    if (selectedPhuong) deliveryForm.value.phuongXa = selectedPhuong.label
    const fee = await getShippingFee({ province: deliveryForm.value.tinhThanh, district: deliveryForm.value.phuongXa })
    deliveryForm.value.phiVanChuyen = fee
  } catch { loadingShipFee.value = false }
  finally { loadingShipFee.value = false }
})

// ─── Edit products ────────────────────────────────────────────────────────────
const editingProducts = ref(false)
const productEditQty = ref<Record<string, number>>({}) // hoaDonChiTietId → soLuongMoi
const productSaving = ref(false)

const activeOrderSteps = computed(() => {
  const baseSteps = ['CHO_XAC_NHAN', 'DA_XAC_NHAN', 'CHO_GIAO_HANG', 'DANG_GIAO_HANG', 'DA_GIAO_HANG', 'DA_HOAN_THANH']
  const hasChoNhapHang = detail.value?.trangThaiHoaDon === 'CHO_NHAP_HANG' || detail.value?.lichSuList?.some((ls: any) => ls.hanhDong === 'Chờ nhập hàng' || ls.hanhDong === 'CHO_NHAP_HANG')
  
  if (hasChoNhapHang) {
    return ['CHO_XAC_NHAN', 'CHO_NHAP_HANG', 'DA_XAC_NHAN', 'CHO_GIAO_HANG', 'DANG_GIAO_HANG', 'DA_GIAO_HANG', 'DA_HOAN_THANH']
  }
  return baseSteps
})

const stepHanhDongMap: Record<string, string> = {
  'Chờ xác nhận': 'CHO_XAC_NHAN',
  'Chờ nhập hàng': 'CHO_NHAP_HANG',
  'Đã xác nhận': 'DA_XAC_NHAN',
  'Chờ giao hàng': 'CHO_GIAO_HANG',
  'Đang giao hàng': 'DANG_GIAO_HANG',
  'Đã giao hàng': 'DA_GIAO_HANG',
  'Đã hoàn thành': 'DA_HOAN_THANH',
}

const stepTimes = computed(() => {
  const map: Record<string, number> = {}
  if (!detail.value?.lichSuList) return map
  for (const ls of detail.value.lichSuList) {
    const step = stepHanhDongMap[ls.hanhDong]
    if (step && !map[step]) map[step] = ls.thoiGian ?? 0
  }
  return map
})

function isStepDone(currentStatus: string, step: string): boolean {
  return activeOrderSteps.value.indexOf(step) <= activeOrderSteps.value.indexOf(currentStatus)
}

const canEditOrder = computed(() =>
  (detail.value?.trangThaiHoaDon === 'CHO_XAC_NHAN' || detail.value?.trangThaiHoaDon === 'CHO_NHAP_HANG') &&
  (detail.value?.loaiThanhToan === 'TIEN_MAT' || detail.value?.loaiThanhToan === 'CHUYEN_KHOAN')
)

const canEditProducts = computed(() =>
  (detail.value?.trangThaiHoaDon === 'CHO_XAC_NHAN' || detail.value?.trangThaiHoaDon === 'CHO_NHAP_HANG') &&
  detail.value?.loaiThanhToan === 'TIEN_MAT'
)

const canRetryPayment = computed(() =>
  detail.value?.loaiThanhToan === 'CHUYEN_KHOAN' &&
  detail.value?.trangThaiThanhToan !== 'SUCCESS' &&
  (detail.value?.trangThaiHoaDon === 'TAO_MOI' || detail.value?.trangThaiHoaDon === 'DA_HUY')
)

const retryLoading = ref(false)
const cartStore = useCartStore()

function confirmMuaLai() {
  window.$dialog?.warning({
    title: 'Mua lại đơn hàng',
    content: 'Bạn có chắc chắn muốn thêm tất cả sản phẩm từ đơn hàng này vào giỏ hàng?',
    positiveText: 'Xác nhận',
    negativeText: 'Hủy',
    positiveButtonProps: { color: '#A98248' },
    onPositiveClick: () => {
      muaLai()
    },
  })
}

function muaLai() {
  if (!detail.value?.sanPhamList || detail.value.sanPhamList.length === 0) {
    window.$message?.warning('Đơn hàng không có sản phẩm nào')
    return
  }
  let added = 0
  for (const sp of detail.value.sanPhamList) {
    cartStore.addToCart({
      variantId: sp.sanPhamChiTietId,
      sanPhamId: sp.sanPhamChiTietId,
      productName: sp.tenSanPham,
      maSanPhamChiTiet: '',
      mauSac: sp.tenMauSac,
      kichCo: sp.tenKichCo,
      giaBan: sp.donGia,
      giaSauGiam: null,
      giaBanKhiThem: sp.donGia,
      giaSauGiamKhiThem: null,
      image: sp.anhSanPham ?? '',
      stock: sp.soLuongTonKho ?? 999,
    }, sp.soLuong, true)
    added++
  }
  if (added > 0) {
    window.$message?.success(`Đã thêm ${added} sản phẩm vào giỏ hàng`)
  }
}

function goReview(sanPhamId: string) {
  router.push({ name: 'customerProductDetail', params: { id: sanPhamId } })
}

function confirmRetryPayment() {
  window.$dialog?.warning({
    title: 'Thanh toán lại',
    content: 'Bạn sẽ được chuyển đến cổng thanh toán VNPay để thực hiện thanh toán.',
    positiveText: 'Tiếp tục',
    negativeText: 'Hủy',
    positiveButtonProps: { color: '#A98248' },
    onPositiveClick: async () => {
      openVNPayPopup()
      await handleRetryPayment()
    },
  })
}

// VNPay popup window small (giữ nguyên trang phía sau)
const vnpayPopup = ref<Window | null>(null)
let vnpayPollTimer: ReturnType<typeof setInterval> | null = null

function openVNPayPopup() {
  stopVNPayPolling()
  const w = 560
  const h = 800
  const left = Math.max(0, Math.round((window.screen.width - w) / 2))
  const top = Math.max(0, Math.round((window.screen.height - h) / 2))
  const popup = window.open(
    '',
    '_blank',
    `width=${w},height=${h},left=${left},top=${top},resizable=yes,scrollbars=yes`
  )
  vnpayPopup.value = popup
}

function stopVNPayPolling() {
  if (vnpayPollTimer) {
    clearInterval(vnpayPollTimer)
    vnpayPollTimer = null
  }
}

function navigateVNPay(url: string) {
  const popup = vnpayPopup.value
  if (popup && !popup.closed) {
    popup.location.href = url
    popup.focus()
    startVNPayPolling(popup)
  } else {
    // Popup bị chặn/đóng → fallback chuyển thẳng
    window.location.href = url
  }
}

function startVNPayPolling(popup: Window) {
  stopVNPayPolling()
  const startedAt = Date.now()
  vnpayPollTimer = setInterval(() => {
    if (popup.closed) {
      stopVNPayPolling()
      vnpayPopup.value = null
      return
    }
    try {
      const href = popup.location.href || ''
      if (href.includes('/customer/checkout/result')) {
        stopVNPayPolling()
        try {
          popup.close()
        } catch {
          // ignore
        }
        vnpayPopup.value = null
        window.location.href = href
      }
    } catch {
      // Cross-origin (cổng VNPay) — bỏ qua
    }
    if (Date.now() - startedAt > 10 * 60 * 1000) {
      stopVNPayPolling()
    }
  }, 500)
}

onBeforeUnmount(() => stopVNPayPolling())

async function handleRetryPayment() {
  if (!detail.value) return
  retryLoading.value = true
  try {
    const fn = isPublic.value ? taoLaiUrlThanhToanPublic : taoLaiUrlThanhToan
    const data = await fn(detail.value.id)
    localStorage.setItem('payment_timeout', JSON.stringify({
      orderCode: detail.value.id,
      maHoaDon: detail.value.maHoaDon,
      deadline: Date.now() + 5 * 60 * 1000
    }))
    navigateVNPay(data.paymentUrl)
  } catch (e: any) {
    window.$message?.error(e.message || 'Không thể tạo lại URL thanh toán')
  } finally {
    retryLoading.value = false
  }
}

const isPublic = computed(() => route.query.public === '1')
const isVnpayOrder = computed(() => detail.value?.loaiThanhToan === 'CHUYEN_KHOAN')

onMounted(async () => {
  const id = route.params.id as string
  try {
    detail.value = isPublic.value ? await getPublicOrderDetail(id) : await getChiTietDonHang(id)
  } catch (e: any) {
    window.$message?.error(e.message || 'Không thể tải chi tiết đơn hàng')
    router.back()
  } finally {
    loading.value = false
  }
})

async function reload() {
  if (!detail.value) return
  detail.value = isPublic.value
    ? await getPublicOrderDetail(detail.value.id)
    : await getChiTietDonHang(detail.value.id)
}

// ─── Cancel handlers ──────────────────────────────────────────────────────────
async function confirmCancel() {
  if (!cancelNote.value.trim()) {
    window.$message?.warning('Vui lòng nhập lý do hủy đơn')
    return
  }
  if (!detail.value) return
  cancelLoading.value = true
  try {
    if (isPublic.value) {
      await huyDonHangPublic(detail.value.id, cancelNote.value)
    } else {
      await huyDonHang(detail.value.id, cancelNote.value)
    }
    window.$message?.success('Đã hủy đơn hàng thành công')
    localStorage.removeItem('pending_checkout')
    showCancelConfirm.value = false
    await reload()
  } catch (e: any) {
    window.$message?.error(e.message || 'Không thể hủy đơn hàng')
  } finally {
    cancelLoading.value = false
  }
}

// ─── Delivery handlers ────────────────────────────────────────────────────────
function startEditDelivery() {
  if (!detail.value) return
  deliveryForm.value = {
    hoVaTen: detail.value.hoVaTenKhachHang,
    soDienThoai: detail.value.soDienThoaiKhachHang,
    diaChi: detail.value.diaChiKhachHang,
    ghiChu: detail.value.ghiChu ?? '',
    phiVanChuyen: detail.value.phiVanChuyen ?? 0,
    diaChiChiTiet: '',
    tinhThanh: '',
    maTinhThanh: null,
    phuongXa: '',
    maPhuongXa: null,
  }
  editingDelivery.value = true
  loadTinhThanhPho()
}

function confirmSaveDelivery() {
  window.$dialog?.warning({
    title: 'Xác nhận thay đổi',
    content: 'Lưu ý: bạn chỉ được chỉnh sửa thông tin giao hàng 1 lần duy nhất.',
    positiveText: 'Xác nhận',
    negativeText: 'Hủy',
    positiveButtonProps: { color: '#A98248' },
    onPositiveClick: async () => {
      await saveDelivery()
    },
  })
}

async function saveDelivery() {
  if (!detail.value) return
  deliverySaving.value = true
  try {
    const fn = isPublic.value ? suaThongTinGiaoHangPublic : suaThongTinGiaoHang
    if (isVnpayOrder.value) {
      await fn(detail.value.id, { hoVaTen: deliveryForm.value.hoVaTen, soDienThoai: deliveryForm.value.soDienThoai })
    } else {
      const form: any = {
        hoVaTen: deliveryForm.value.hoVaTen,
        soDienThoai: deliveryForm.value.soDienThoai,
        ghiChu: deliveryForm.value.ghiChu,
        phiVanChuyen: deliveryForm.value.phiVanChuyen,
      }
      if (deliveryForm.value.diaChiChiTiet) {
        form.diaChiChiTiet = deliveryForm.value.diaChiChiTiet
        form.tinhThanh = deliveryForm.value.tinhThanh
        form.quanHuyen = deliveryForm.value.phuongXa
        form.phuongXa = ''
      } else if (deliveryForm.value.diaChi) {
        form.diaChi = deliveryForm.value.diaChi
      }
      await fn(detail.value.id, form)
    }
    window.$message?.success('Cập nhật thông tin giao hàng thành công')
    editingDelivery.value = false
    await reload()
  } catch (e: any) {
    window.$message?.error(e.message || 'Không thể cập nhật')
  } finally {
    deliverySaving.value = false
  }
}

// ─── Product edit handlers ────────────────────────────────────────────────────
function startEditProducts() {
  if (!detail.value) return
  const map: Record<string, number> = {}
  detail.value.sanPhamList.forEach(sp => {
    map[sp.hoaDonChiTietId] = sp.soLuong
  })
  productEditQty.value = map
  editingProducts.value = true
}

function confirmSaveProducts() {
  window.$dialog?.warning({
    title: 'Xác nhận thay đổi số lượng',
    content: 'Việc thay đổi số lượng sản phẩm có thể ảnh hưởng đến tổng tiền thanh toán.',
    positiveText: 'Xác nhận',
    negativeText: 'Hủy',
    positiveButtonProps: { color: '#A98248' },
    onPositiveClick: async () => {
      await saveProducts()
    },
  })
}

async function saveProducts() {
  if (!detail.value) return
  const items = Object.entries(productEditQty.value).map(([id, qty]) => ({
    hoaDonChiTietId: id,
    soLuongMoi: qty,
  }))
  const validCount = items.filter(i => i.soLuongMoi >= 1).length
  if (validCount < 1) {
    window.$message?.error('Đơn hàng phải còn ít nhất 1 sản phẩm')
    return
  }
  productSaving.value = true
  try {
    const fn = isPublic.value ? suaSanPhamDonHangPublic : suaSanPhamDonHang
    await fn(detail.value.id, { items })
    window.$message?.success('Cập nhật sản phẩm thành công')
    editingProducts.value = false
    await reload()
  } catch (e: any) {
    window.$message?.error(e.message || 'Không thể cập nhật')
  } finally {
    productSaving.value = false
  }
}

// ─── Formatters ───────────────────────────────────────────────────────────────
function formatPrice(val: number) {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val ?? 0)
}

function formatDate(ts: number) {
  if (!ts) return '---'
  const d = new Date(ts)
  return d.toLocaleDateString('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric' }) +
    ' ' + d.toLocaleTimeString('vi-VN', { hour: '2-digit', minute: '2-digit' })
}

interface StatusInfo { label: string; color: 'default' | 'info' | 'warning' | 'success' | 'error' | 'primary'; icon: any }
function getStatusInfo(status: string): StatusInfo {
  const map: Record<string, StatusInfo> = {
    TAO_MOI:        { label: 'Chờ thanh toán',  color: 'warning', icon: HourglassOutline },
    CHO_XAC_NHAN:   { label: 'Chờ xác nhận',    color: 'warning', icon: HourglassOutline },
    CHO_NHAP_HANG:  { label: 'Chờ nhập hàng',   color: 'warning', icon: HourglassOutline },
    DA_XAC_NHAN:    { label: 'Đã xác nhận',     color: 'info',    icon: CheckmarkCircleOutline },
    CHO_GIAO_HANG:  { label: 'Chờ giao hàng',   color: 'warning', icon: CubeOutline },
    DANG_GIAO_HANG: { label: 'Đang giao hàng',  color: 'primary', icon: CarOutline },
    DA_GIAO_HANG:   { label: 'Đã giao hàng',    color: 'success', icon: BagCheckOutline },
    DA_HOAN_THANH:  { label: 'Đã hoàn thành',   color: 'success', icon: CheckmarkCircleOutline },
    DA_HUY:         { label: 'Đã hủy',          color: 'error',   icon: CloseCircleOutline },
  }
  return map[status] || { label: status, color: 'default', icon: AlertCircleOutline }
}

function canCancel(status: string) { return status === 'CHO_XAC_NHAN' || status === 'CHO_NHAP_HANG' || status === 'DA_XAC_NHAN' || status === 'CHO_GIAO_HANG' || status === 'DANG_GIAO_HANG' }

function editProductTotal(sp: { hoaDonChiTietId: string; donGia: number }) {
  return formatPrice((productEditQty.value[sp.hoaDonChiTietId] ?? 0) * sp.donGia)
}
</script>

<template>
  <CustomerLayout>
    <div class="detail-page">
      <!-- Back nav -->
      <div class="back-nav">
        <NButton text @click="router.push('/customer/donhang')">
          <template #icon><NIcon><ArrowBackOutline /></NIcon></template>
          Quay lại lịch sử đơn hàng
        </NButton>
      </div>

      <NSpin :show="loading">
        <div v-if="detail" class="detail-wrap">

          <!-- Page title + status -->
          <div class="page-head">
            <div class="order-title">
              <NIcon :component="ReceiptOutline" class="title-icon" />
              <span class="order-code-text">{{ detail.maHoaDon }}</span>
            </div>
            <div class="head-right">
              <NTag v-if="detail.loaiThanhToan" size="small" :bordered="false" class="payment-tag">
                {{ detail.loaiThanhToan === 'TIEN_MAT' ? '💵 Tiền mặt' : '🏦 Chuyển khoản' }}
              </NTag>
              <NTag :type="getStatusInfo(detail.trangThaiHoaDon).color" round size="large" class="status-badge">
                <template #icon><NIcon :component="getStatusInfo(detail.trangThaiHoaDon).icon" /></template>
                {{ getStatusInfo(detail.trangThaiHoaDon).label }}
              </NTag>
            </div>
          </div>

          <!-- Status progress bar -->
          <div v-if="detail.trangThaiHoaDon !== 'DA_HUY'" class="status-progress">
            <div v-for="(step, i) in activeOrderSteps" :key="step" class="step-wrap">
              <div class="step-dot" :class="{ done: isStepDone(detail.trangThaiHoaDon, step), active: detail.trangThaiHoaDon === step }">
                <NIcon :component="getStatusInfo(step).icon" :size="14" />
              </div>
              <div class="step-label">{{ getStatusInfo(step).label }}</div>
              <div v-if="stepTimes[step]" class="step-time">{{ formatDate(stepTimes[step]) }}</div>
              <div v-if="i < activeOrderSteps.length - 1" class="step-line" :class="{ done: isStepDone(detail.trangThaiHoaDon, step) && detail.trangThaiHoaDon !== step }" />
            </div>
          </div>

          <div class="content-grid">
            <!-- LEFT COLUMN -->
            <div class="left-col">

              <!-- ── Delivery info card ── -->
              <div class="card">
                <div class="card-title-row">
                  <h3 class="card-title">Thông tin giao hàng</h3>
                  <NButton
                    v-if="canEditOrder && !editingDelivery && detail.daDoiDiaChi === 'CHUA_DOI'"
                    size="tiny" text
                    class="btn-edit-link"
                    @click="startEditDelivery"
                  >
                    <template #icon><NIcon><CreateOutline /></NIcon></template>
                    Chỉnh sửa
                  </NButton>
                  <span v-else-if="canEditOrder && detail.daDoiDiaChi === 'DA_DOI'" class="edited-label">Đã chỉnh sửa</span>
                </div>

                <!-- View mode -->
                <div v-if="!editingDelivery" class="info-list">
                  <div class="info-row">
                    <NIcon :component="PersonOutline" class="info-icon" />
                    <div><div class="info-label">Người nhận</div><div class="info-value">{{ detail.hoVaTenKhachHang }}</div></div>
                  </div>
                  <div class="info-row">
                    <NIcon :component="CallOutline" class="info-icon" />
                    <div><div class="info-label">Điện thoại</div><div class="info-value">{{ detail.soDienThoaiKhachHang }}</div></div>
                  </div>
                  <div class="info-row">
                    <NIcon :component="MailOutline" class="info-icon" />
                    <div><div class="info-label">Email</div><div class="info-value">{{ detail.emailKhachHang }}</div></div>
                  </div>
                  <div class="info-row">
                    <NIcon :component="LocationOutline" class="info-icon" />
                    <div><div class="info-label">Địa chỉ</div><div class="info-value">{{ detail.diaChiKhachHang }}</div></div>
                  </div>
                  <div v-if="detail.ghiChu" class="info-row">
                    <NIcon :component="ChatbubbleOutline" class="info-icon" />
                    <div><div class="info-label">Ghi chú</div><div class="info-value">{{ detail.ghiChu }}</div></div>
                  </div>
                </div>

                <!-- Edit mode -->
                <div v-else class="edit-delivery-form">
                  <div class="form-field">
                    <label class="form-label">Người nhận</label>
                    <input v-model="deliveryForm.hoVaTen" class="form-input" placeholder="Họ và tên" />
                  </div>
                  <div class="form-field">
                    <label class="form-label">Số điện thoại</label>
                    <input v-model="deliveryForm.soDienThoai" class="form-input" placeholder="0xxxxxxxxx" />
                  </div>
                  <template v-if="!isVnpayOrder">
                    <div class="form-field">
                      <label class="form-label">Tỉnh/Thành phố</label>
                      <NSelect
                        v-model:value="deliveryForm.maTinhThanh"
                        :options="tinhThanhPhoOptions"
                        placeholder="Chọn Tỉnh/Thành phố"
                        filterable
                        clearable
                        @update:value="(val: any) => { const opt = tinhThanhPhoOptions.find(o => o.value === val); if (opt) deliveryForm.tinhThanh = opt.label }"
                      />
                    </div>
                    <div class="form-field">
                      <label class="form-label">Quận/Huyện/Xã</label>
                      <NSelect
                        v-model:value="deliveryForm.maPhuongXa"
                        :options="phuongOptions"
                        placeholder="Chọn Quận/Huyện/Xã"
                        filterable
                        clearable
                        :disabled="!deliveryForm.maTinhThanh"
                        :loading="loadingShipFee"
                      />
                    </div>
                    <div class="form-field">
                      <label class="form-label">Số nhà, Tên đường</label>
                      <input v-model="deliveryForm.diaChiChiTiet" class="form-input" placeholder="Nhập số nhà, tên đường..." />
                    </div>
                    <div class="form-field">
                      <label class="form-label">Phí vận chuyển</label>
                      <div class="fee-display">
                        <span v-if="loadingShipFee" class="fee-loading">Đang tính...</span>
                        <span v-else class="fee-value">{{ formatPrice(deliveryForm.phiVanChuyen) }}</span>
                      </div>
                    </div>
                    <div class="form-field">
                      <label class="form-label">Ghi chú</label>
                      <input v-model="deliveryForm.ghiChu" class="form-input" placeholder="Ghi chú thêm (tuỳ chọn)" />
                    </div>
                  </template>
                  <p v-if="isVnpayOrder" class="vnpay-notice">
                    Đơn đã thanh toán, bạn chỉ được thay đổi thông tin liên hệ.
                  </p>
                  <div class="edit-actions">
                    <NButton size="small" @click="editingDelivery = false">
                      <template #icon><NIcon><CloseOutline /></NIcon></template>
                      Huỷ
                    </NButton>
                    <NButton size="small" class="btn-save" :loading="deliverySaving" @click="confirmSaveDelivery">
                      <template #icon><NIcon><SaveOutline /></NIcon></template>
                      Lưu thay đổi
                    </NButton>
                  </div>
                </div>
              </div>

              <!-- ── Products card ── -->
              <div class="card">
                <div class="card-title-row">
                  <h3 class="card-title">Sản phẩm đã đặt</h3>
                  <div v-if="canEditProducts">
                    <NButton v-if="!editingProducts" size="tiny" text class="btn-edit-link" @click="startEditProducts">
                      <template #icon><NIcon><CreateOutline /></NIcon></template>
                      Chỉnh sửa
                    </NButton>
                    <div v-else class="edit-actions">
                      <NButton size="small" @click="editingProducts = false">
                        <template #icon><NIcon><CloseOutline /></NIcon></template>
                        Huỷ
                      </NButton>
                      <NButton size="small" class="btn-save" :loading="productSaving" @click="confirmSaveProducts">
                        <template #icon><NIcon><SaveOutline /></NIcon></template>
                        Lưu
                      </NButton>
                    </div>
                  </div>
                </div>

                <!-- View mode -->
                <div v-if="!editingProducts" class="product-list">
                  <div v-for="(sp, idx) in detail.sanPhamList" :key="idx" class="product-row">
                    <div class="product-img">
                      <img v-if="sp.anhSanPham" :src="sp.anhSanPham" :alt="sp.tenSanPham" />
                      <NIcon v-else :component="BagCheckOutline" :size="26" style="color:#ccc" />
                    </div>
                    <div class="product-meta">
                      <div class="product-name">{{ sp.tenSanPham }}</div>
                      <div class="product-specs">{{ sp.tenMauSac }} · Size {{ sp.tenKichCo }} · x{{ sp.soLuong }}</div>
                      <div class="product-unit-price">{{ formatPrice(sp.donGia) }} / cái</div>
                    </div>
                    <div class="product-total">{{ formatPrice(sp.thanhTien) }}</div>
                    <NButton
                      v-if="!isPublic && detail.trangThaiHoaDon === 'DA_HOAN_THANH'"
                      size="tiny"
                      text
                      class="btn-review-product"
                      @click="goReview(sp.sanPhamId)"
                    >
                      <template #icon><NIcon :size="14"><StarOutline /></NIcon></template>
                      Đánh giá
                    </NButton>
                  </div>
                  <div v-if="!detail.sanPhamList || detail.sanPhamList.length === 0" class="no-products">
                    Không có thông tin sản phẩm
                  </div>
                </div>

                <!-- Edit mode -->
                <div v-else class="product-list">
                  <div v-for="sp in detail.sanPhamList" :key="sp.hoaDonChiTietId" class="product-row"
                       :class="{ 'row-deleted': productEditQty[sp.hoaDonChiTietId] === 0 }">
                    <div class="product-img" :style="productEditQty[sp.hoaDonChiTietId] === 0 ? 'opacity:0.35' : ''">
                      <img v-if="sp.anhSanPham" :src="sp.anhSanPham" :alt="sp.tenSanPham" />
                      <NIcon v-else :component="BagCheckOutline" :size="26" style="color:#ccc" />
                    </div>
                    <div class="product-meta" :style="productEditQty[sp.hoaDonChiTietId] === 0 ? 'opacity:0.35;text-decoration:line-through' : ''">
                      <div class="product-name">{{ sp.tenSanPham }}</div>
                      <div class="product-specs">{{ sp.tenMauSac }} · Size {{ sp.tenKichCo }}</div>
                      <div class="product-unit-price">{{ formatPrice(sp.donGia) }} / cái</div>
                    </div>
                    <div class="edit-qty-col">
                      <NInputNumber
                        v-model:value="productEditQty[sp.hoaDonChiTietId]"
                        :min="0"
                        :max="sp.soLuong + sp.soLuongTonKho"
                        size="small"
                        style="width:90px"
                      />
                      <div class="product-total" style="margin-top:4px">{{ editProductTotal(sp) }}</div>
                    </div>
                  </div>
                  <div class="edit-hint">
                    <NIcon :component="AlertCircleOutline" :size="13" style="color:#aaa" />
                    <span>Đặt số lượng = 0 để xóa sản phẩm khỏi đơn. Phải còn ít nhất 1 sản phẩm.</span>
                  </div>
                </div>
              </div>

              <!-- ── Timeline lịch sử ── -->
              <div v-if="detail.lichSuList && detail.lichSuList.length > 0" class="card">
                <div class="card-title-row">
                  <h3 class="card-title">Lịch sử đơn hàng</h3>
                </div>
                <div class="timeline">
                  <div
                    v-for="(ls, idx) in detail.lichSuList"
                    :key="idx"
                    class="timeline-item"
                  >
                    <div class="tl-dot-wrap">
                      <div class="tl-dot">
                        <NIcon
                          :component="ls.loaiNguoiThucHien === 'NHAN_VIEN' ? BusinessOutline
                                    : ls.loaiNguoiThucHien === 'HE_THONG'  ? SettingsOutline
                                    : PersonOutline"
                          :size="12"
                        />
                      </div>
                      <div v-if="idx < detail.lichSuList.length - 1" class="tl-line" />
                    </div>
                    <div class="tl-content">
                      <div class="tl-action">{{ ls.hanhDong }}</div>
                      <div class="tl-meta">
                        <span class="tl-time">
                          <NIcon :component="TimeOutline" :size="11" />
                          {{ formatDate(ls.thoiGian ?? 0) }}
                        </span>
                        <span class="tl-actor">
                          · {{ ls.tenNguoiThucHien ||
                               (ls.loaiNguoiThucHien === 'HE_THONG' ? 'Hệ thống'
                               : ls.loaiNguoiThucHien === 'KHACH_HANG' ? 'Khách hàng'
                               : 'Nhân viên') }}
                          <span v-if="ls.tenNguoiThucHien" class="tl-role">
                            ({{ ls.loaiNguoiThucHien === 'NHAN_VIEN' ? 'Nhân viên'
                               : ls.loaiNguoiThucHien === 'HE_THONG' ? 'Hệ thống'
                               : ls.loaiNguoiThucHien === 'KHACH_HANG' ? 'Khách hàng'
                               : 'Nhân viên' }})
                          </span>
                        </span>
                      </div>
                      <div v-if="ls.ghiChu" class="tl-note">{{ ls.ghiChu }}</div>
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <!-- RIGHT COLUMN -->
            <div class="right-col">
              <div class="card summary-sticky">
                <h3 class="card-title">Tổng kết đơn hàng</h3>
                <div class="meta-chip">
                  <span class="meta-label">Ngày đặt:</span>
                  <span>{{ formatDate(detail.ngayTao) }}</span>
                </div>
                <div v-if="detail.maPhieuGiamGia" class="meta-chip">
                  <span class="meta-label">Mã giảm giá:</span>
                  <span class="voucher-code">{{ detail.maPhieuGiamGia }}</span>
                  <span v-if="detail.giaTriGiamGia" class="voucher-discount-badge">
                    {{ detail.loaiGiamGia === 'PHAN_TRAM'
                       ? `-${detail.giaTriGiamGia}%`
                       : `-${formatPrice(detail.giaTriGiamGia)}` }}
                  </span>
                </div>

                <NDivider style="margin: 16px 0 12px" />

                <div class="totals">
                  <div class="total-row">
                    <span>Tiền hàng:</span>
                    <span>{{ formatPrice(detail.tongTienTruocGiam) }}</span>
                  </div>
                  <div v-if="(detail.tongTienGiamGia ?? 0) > 0" class="total-row discount">
                    <span>
                      Giảm giá<template v-if="detail.giaTriGiamGia">
                        <span class="discount-percent">
                          ({{ detail.loaiGiamGia === 'PHAN_TRAM'
                             ? `${detail.giaTriGiamGia}%`
                             : formatPrice(detail.giaTriGiamGia) }})
                        </span>
                      </template>:
                    </span>
                    <span>-{{ formatPrice(detail.tongTienGiamGia) }}</span>
                  </div>
                  <div class="total-row">
                    <span>Phí vận chuyển:</span>
                    <span>{{ formatPrice(detail.phiVanChuyen) }}</span>
                  </div>
                  <NDivider style="margin: 12px 0" />
                  <div class="total-row grand">
                    <span>Tổng thanh toán:</span>
                    <strong class="grand-val">{{ formatPrice(detail.tongTienSauGiam + (detail.phiVanChuyen || 0)) }}</strong>
                  </div>
                </div>

                <div class="security-note">
                  <NIcon :component="ShieldCheckmarkOutline" />
                  <span>Cam kết hàng chính hãng 100%</span>
                </div>

                  <!-- Retry VNPay -->
                  <div v-if="canRetryPayment" class="retry-section">
                    <NDivider style="margin: 16px 0" />
                    <NButton class="btn-retry-payment" block :loading="retryLoading" @click="confirmRetryPayment">
                      <template #icon><NIcon><AlertCircleOutline /></NIcon></template>
                      Thanh toán lại qua VNPay
                    </NButton>
                    <p class="retry-hint">Đơn hàng chưa được thanh toán. Nhấn để thử lại.</p>
                  </div>

                  <!-- Mua lai -->
                  <div v-if="!isPublic && (detail.trangThaiHoaDon === 'DA_HOAN_THANH' || detail.trangThaiHoaDon === 'DA_HUY')" class="rebuy-section">
                    <NDivider style="margin: 16px 0" />
                    <NButton class="btn-rebuy-detail" block @click="confirmMuaLai">
                      Mua lại
                    </NButton>
                  </div>

                  <!-- Cancel -->
                  <div v-if="canCancel(detail.trangThaiHoaDon)" class="cancel-section">
                    <NDivider style="margin: 16px 0" />
                    <div v-if="!showCancelConfirm">
                      <NButton class="btn-open-cancel" block @click="showCancelConfirm = true">
                        <template #icon><NIcon><CloseCircleOutline /></NIcon></template>
                        Hủy đơn hàng
                      </NButton>
                    </div>
                    <div v-else class="cancel-form">
                      <div class="cancel-warn">
                        <NIcon :component="AlertCircleOutline" :size="20" style="color:#e8632a;flex-shrink:0" />
                        <span>Thao tác hủy đơn không thể hoàn tác.</span>
                      </div>
                      <textarea
                        v-model="cancelNote"
                        class="cancel-textarea"
                        placeholder="Nhập lý do hủy đơn..."
                        rows="3"
                      />
                      <div class="cancel-btns">
                        <NButton size="small" @click="showCancelConfirm = false">Không hủy</NButton>
                        <NButton size="small" class="btn-confirm-cancel" :loading="cancelLoading" @click="confirmCancel">
                          Xác nhận hủy
                        </NButton>
                      </div>
                    </div>
                  </div>
              </div>
            </div>
          </div>
        </div>
      </NSpin>
    </div>
  </CustomerLayout>
</template>

<style scoped>
.detail-page {
  max-width: 1100px;
  margin: 0 auto;
  padding: 32px 20px 80px;
  font-family: 'Outfit', 'Inter', sans-serif;
}

.back-nav { margin-bottom: 24px; }

.page-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 28px;
}

.order-title { display: flex; align-items: center; gap: 10px; }
.title-icon { color: #A88148; font-size: 22px; }
.order-code-text { font-size: 22px; font-weight: 700; color: #1a1a1a; letter-spacing: 0.5px; }

.head-right { display: flex; align-items: center; gap: 10px; flex-wrap: wrap; }

.payment-tag {
  background: #f5f5f5;
  color: #555;
  font-size: 12px;
  font-weight: 600;
  border-radius: 20px;
  padding: 2px 10px;
}

.status-badge { font-weight: 600; font-size: 14px; }

/* Progress steps */
.status-progress {
  display: flex;
  align-items: flex-start;
  justify-content: center;
  margin-bottom: 36px;
  overflow-x: auto;
  padding: 20px 16px 16px;
  background: #fafaf8;
  border-radius: 12px;
  border: 1px solid #f0ece4;
}

.step-wrap {
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
  flex: 1;
  min-width: 80px;
}

.step-dot {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: #e9e9e9;
  color: #aaa;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2px solid #e9e9e9;
  transition: all 0.3s;
  z-index: 1;
  position: relative;
}

.step-dot.done { background: #A88148; border-color: #A88148; color: #fff; }
.step-dot.active { background: #fff; border-color: #A88148; color: #A88148; box-shadow: 0 0 0 4px rgba(168,129,72,0.15); }

.step-label { font-size: 11px; color: #888; text-align: center; margin-top: 6px; max-width: 80px; line-height: 1.3; }
.step-time { font-size: 10px; color: #999; text-align: center; margin-top: 2px; max-width: 80px; line-height: 1.2; }

.step-line {
  position: absolute;
  top: 15px;
  left: 50%;
  width: 100%;
  height: 2px;
  background: #e9e9e9;
  z-index: 0;
}
.step-line.done { background: #A88148; }

/* Grid */
.content-grid { display: grid; grid-template-columns: 1fr 360px; gap: 24px; align-items: start; }
@media (max-width: 900px) { .content-grid { grid-template-columns: 1fr; } }

/* Card */
.card { background: #fff; border: 1px solid #eee; border-radius: 12px; padding: 24px; margin-bottom: 20px; }

.card-title-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f5ece0;
}

.card-title {
  font-size: 13px;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 1px;
  color: #A88148;
  margin: 0;
}

.btn-edit-link { color: #A88148; font-size: 12px; }
.edited-label { font-size: 11px; color: #aaa; font-style: italic; }

/* Info list */
.info-list { display: flex; flex-direction: column; gap: 16px; }
.info-row { display: flex; align-items: flex-start; gap: 14px; }
.info-icon { color: #A88148; font-size: 18px; flex-shrink: 0; margin-top: 2px; }
.info-label { font-size: 12px; color: #999; margin-bottom: 2px; }
.info-value { font-size: 14px; color: #1a1a1a; font-weight: 500; }

/* Edit delivery form */
.edit-delivery-form { display: flex; flex-direction: column; gap: 14px; }
.vnpay-notice { font-size: 12px; color: #A98248; margin: 0; padding: 6px 10px; background: #fef6ed; border-radius: 6px; }
.form-field { display: flex; flex-direction: column; gap: 5px; }
.form-label { font-size: 12px; color: #888; font-weight: 500; }
.form-input {
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  padding: 9px 12px;
  font-size: 14px;
  font-family: inherit;
  outline: none;
  transition: border-color 0.2s;
  color: #1a1a1a;
}
.form-input:focus { border-color: #A88148; }

.fee-display { padding: 9px 0; }
.fee-loading { font-size: 13px; color: #999; font-style: italic; }
.fee-value { font-size: 15px; font-weight: 700; color: #A88148; }

.edit-actions { display: flex; gap: 8px; justify-content: flex-end; margin-top: 4px; }

.btn-save { background: #A88148; color: #fff; border: none; }
.btn-save:hover { background: #8f6c38; }

/* Products */
.product-list { display: flex; flex-direction: column; gap: 16px; }

.product-row {
  display: flex;
  align-items: center;
  gap: 14px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f5f5f5;
  transition: opacity 0.2s;
}
.product-row:last-child { border-bottom: none; padding-bottom: 0; }
.row-deleted { opacity: 0.5; }

.product-img {
  width: 64px;
  height: 80px;
  border-radius: 8px;
  background: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  overflow: hidden;
  border: 1px solid #eee;
}
.product-img img { width: 100%; height: 100%; object-fit: cover; }

.product-meta { flex: 1; min-width: 0; }
.product-name { font-size: 14px; font-weight: 600; color: #1a1a1a; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.product-specs { font-size: 12px; color: #888; margin: 4px 0; }
.product-unit-price { font-size: 12px; color: #aaa; }

.product-total { font-size: 15px; font-weight: 700; color: #A88148; white-space: nowrap; flex-shrink: 0; }

.btn-review-product { color: #A88148; flex-shrink: 0; }

.edit-qty-col { display: flex; flex-direction: column; align-items: flex-end; gap: 4px; flex-shrink: 0; }

.edit-hint {
  display: flex;
  align-items: flex-start;
  gap: 6px;
  font-size: 12px;
  color: #aaa;
  padding: 10px 0 0;
  line-height: 1.5;
}

.no-products { text-align: center; color: #aaa; font-size: 14px; padding: 16px 0; }

/* Summary */
.summary-sticky { position: sticky; top: 100px; }
.meta-chip { display: flex; align-items: center; gap: 8px; font-size: 13px; color: #555; margin-bottom: 8px; }
.meta-label { color: #999; min-width: 80px; }
.voucher-code { font-weight: 700; color: #A88148; background: #fdf5e6; padding: 2px 8px; border-radius: 4px; font-size: 12px; }
.voucher-discount-badge {
  font-weight: 700;
  font-size: 11px;
  color: #16a34a;
  background: #f0fdf4;
  padding: 2px 8px;
  border-radius: 4px;
  border: 1px solid #bbf7d0;
  white-space: nowrap;
}
.totals { display: flex; flex-direction: column; gap: 10px; }
.total-row { display: flex; justify-content: space-between; font-size: 14px; color: #666; }
.total-row.discount { color: #16a34a; }
.discount-percent { font-weight: 700; font-size: 12px; }
.total-row.grand { font-size: 16px; font-weight: 700; color: #1a1a1a; margin-top: 4px; }
.grand-val { font-size: 22px; color: #A88148; }
.security-note { display: flex; align-items: center; gap: 6px; font-size: 12px; color: #aaa; margin-top: 16px; justify-content: center; }

/* Retry payment */
.btn-retry-payment {
  background: #A98248;
  color: #fff;
  border: none;
  width: 100%;
  font-weight: 600;
}
.btn-retry-payment:hover { background: #8f6c38; }
.retry-hint { font-size: 12px; color: #888; text-align: center; margin-top: 8px; }

/* Rebuy */
.rebuy-section { margin-top: 0; }
.btn-rebuy-detail {
  background: #A88148;
  color: #fff;
  border: none;
  width: 100%;
  font-weight: 600;
}
.btn-rebuy-detail:hover { background: #8f6c38; }

/* Cancel */
.btn-open-cancel { color: #e8632a; border-color: #e8632a; width: 100%; }
.cancel-form { display: flex; flex-direction: column; gap: 12px; }
.cancel-warn { display: flex; align-items: center; gap: 8px; padding: 10px 12px; background: #fff5f0; border-radius: 8px; font-size: 13px; color: #c0411a; }
.cancel-textarea { width: 100%; border: 1px solid #e0e0e0; border-radius: 8px; padding: 10px 12px; font-size: 13px; resize: none; font-family: inherit; outline: none; box-sizing: border-box; transition: border-color 0.2s; }
.cancel-textarea:focus { border-color: #A88148; }
.cancel-btns { display: flex; gap: 8px; justify-content: flex-end; }
.btn-confirm-cancel { background: #e8632a; color: #fff; border: none; }
.btn-confirm-cancel:hover { background: #c94f1e; }

/* Timeline */
.timeline { display: flex; flex-direction: column; gap: 0; }

.timeline-item { display: flex; gap: 12px; }

.tl-dot-wrap {
  display: flex;
  flex-direction: column;
  align-items: center;
  flex-shrink: 0;
  width: 28px;
}

.tl-dot {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: #f5ece0;
  border: 2px solid #A88148;
  color: #A88148;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.tl-line {
  width: 2px;
  flex: 1;
  min-height: 16px;
  background: #f0ece4;
  margin: 4px 0;
}

.tl-content {
  flex: 1;
  padding-bottom: 20px;
}

.tl-action { font-size: 14px; font-weight: 600; color: #1a1a1a; margin-bottom: 4px; }

.tl-meta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #999;
  margin-bottom: 4px;
}

.tl-time { display: flex; align-items: center; gap: 3px; }
.tl-actor { color: #666; }
.tl-role { color: #aaa; font-size: 11px; }

.tl-note {
  font-size: 12px;
  color: #888;
  background: #fafafa;
  border-left: 3px solid #e0e0e0;
  padding: 5px 10px;
  border-radius: 0 4px 4px 0;
  white-space: pre-line;
  line-height: 1.6;
}
</style>
