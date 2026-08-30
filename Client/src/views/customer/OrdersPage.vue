<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import CustomerLayout from '@/components/customer/CustomerLayout.vue'
import { NButton, NIcon, NSpin, NEmpty, NPagination, NInput, NModal, NTag } from 'naive-ui'
import {
  SearchOutline,
  ReceiptOutline,
  TimeOutline,
  CallOutline,
  PersonOutline,
  ChevronForwardOutline,
  CloseCircleOutline,
  CheckmarkCircleOutline,
  CarOutline,
  HourglassOutline,
  BagCheckOutline,
  AlertCircleOutline,
  CubeOutline,
} from '@vicons/ionicons5'
import {
  getDonHangKhachHang,
  getChiTietDonHang,
  huyDonHang,
  getSoLuongTheoTrangThai,
  type DonHangKhachHangResponse,
  type TrangThaiDonHang,
} from '@/service/api/customer/donhang'
import { useCartStore } from '@/store/customer/useCart'

const router = useRouter()
const cartStore = useCartStore()

// Tab counts
const tabCounts = ref<Record<string, number>>({})

async function fetchTabCounts() {
  try {
    tabCounts.value = await getSoLuongTheoTrangThai()
  } catch {
    // silent
  }
}

function tabCount(key: string): number {
  if (key === '') return Object.values(tabCounts.value).reduce((a, b) => a + b, 0)
  return tabCounts.value[key] ?? 0
}

// State
const loading = ref(false)
const orders = ref<DonHangKhachHangResponse[]>([])
const totalItems = ref(0)
const totalPages = ref(0)
const currentPage = ref(1)
const searchKeyword = ref('')
const activeTab = ref<TrangThaiDonHang | ''>('')

// Cancel
const showCancelModal = ref(false)
const cancelOrderId = ref('')
const cancelNote = ref('')
const cancelLoading = ref(false)

// Mua lai
const muaLaiLoading = ref(false)

function confirmMuaLai(orderId: string) {
  window.$dialog?.warning({
    title: 'Mua lại đơn hàng',
    content: 'Bạn có chắc chắn muốn thêm tất cả sản phẩm từ đơn hàng này vào giỏ hàng?',
    positiveText: 'Xác nhận',
    negativeText: 'Hủy',
    positiveButtonProps: { color: '#A98248' },
    onPositiveClick: async () => {
      await muaLai(orderId)
    },
  })
}

async function muaLai(orderId: string) {
  muaLaiLoading.value = true
  try {
    const detail = await getChiTietDonHang(orderId)
    if (!detail.sanPhamList || detail.sanPhamList.length === 0) {
      window.$message?.warning('Đơn hàng không có sản phẩm nào')
      return
    }
    let added = 0
    for (const sp of detail.sanPhamList) {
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
  } catch (e: any) {
    window.$message?.error(e.message || 'Không thể mua lại đơn hàng')
  } finally {
    muaLaiLoading.value = false
  }
}

const tabs = [
  { key: '', label: 'Tất cả' },
  { key: 'CHO_XAC_NHAN', label: 'Chờ xác nhận' },
  { key: 'CHO_NHAP_HANG', label: 'Chờ nhập hàng' },
  { key: 'DA_XAC_NHAN', label: 'Đã xác nhận' },
  { key: 'CHO_GIAO_HANG', label: 'Chờ giao hàng' },
  { key: 'DANG_GIAO_HANG', label: 'Đang vận chuyển' },
  { key: 'GAP_SU_CO', label: 'Gặp sự cố' },
  { key: 'DA_GIAO_HANG', label: 'Đã giao hàng' },
  { key: 'DA_HOAN_THANH', label: 'Hoàn thành' },
  { key: 'DA_HUY', label: 'Đã hủy' },
] as const

async function fetchOrders() {
  loading.value = true
  try {
    const res = await getDonHangKhachHang({
      page: currentPage.value,
      size: 10,
      maHoaDon: searchKeyword.value.trim() || undefined,
      trangThaiHoaDon: activeTab.value || undefined,
    })
    orders.value = res.items
    totalItems.value = res.totalItems
    totalPages.value = res.totalPages
  } catch (e: any) {
    window.$message?.error(e.message || 'Không thể tải đơn hàng')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchOrders()
  fetchTabCounts()
})

watch(activeTab, () => {
  currentPage.value = 1
  fetchOrders()
})

function handleSearch() {
  currentPage.value = 1
  fetchOrders()
}

function handlePageChange(page: number) {
  currentPage.value = page
  fetchOrders()
}

function openDetail(id: string) {
  router.push(`/customer/donhang/${id}`)
}

function openCancelModal(id: string) {
  cancelOrderId.value = id
  cancelNote.value = ''
  showCancelModal.value = true
}

async function confirmCancel() {
  if (!cancelNote.value.trim()) {
    window.$message?.warning('Vui lòng nhập lý do hủy đơn')
    return
  }
  cancelLoading.value = true
  try {
    await huyDonHang(cancelOrderId.value, cancelNote.value)
    window.$message?.success('Đã hủy đơn hàng thành công')
    showCancelModal.value = false
    fetchOrders()
    fetchTabCounts()
  } catch (e: any) {
    window.$message?.error(e.message || 'Không thể hủy đơn hàng')
  } finally {
    cancelLoading.value = false
  }
}

// Formatters
function formatPrice(val: number) {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val)
}

function formatDate(ts: number) {
  if (!ts) return '---'
  const d = new Date(ts)
  return d.toLocaleDateString('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric' }) +
    ' ' + d.toLocaleTimeString('vi-VN', { hour: '2-digit', minute: '2-digit' })
}

interface StatusInfo {
  label: string
  color: 'default' | 'info' | 'warning' | 'success' | 'error' | 'primary'
  icon: any
}

function getStatusInfo(status: string): StatusInfo {
  const map: Record<string, StatusInfo> = {
    TAO_MOI:        { label: 'Chờ thanh toán',   color: 'warning', icon: HourglassOutline },
    CHO_XAC_NHAN:   { label: 'Chờ xác nhận',     color: 'warning', icon: HourglassOutline },
    CHO_NHAP_HANG:  { label: 'Chờ nhập hàng',    color: 'warning', icon: HourglassOutline },
    DA_XAC_NHAN:    { label: 'Đã xác nhận',      color: 'info',    icon: CheckmarkCircleOutline },
    CHO_GIAO_HANG:  { label: 'Chờ giao hàng',    color: 'warning', icon: CubeOutline },
    DANG_GIAO_HANG: { label: 'Đang vận chuyển',  color: 'primary', icon: CarOutline },
    GAP_SU_CO:      { label: 'Gặp sự cố',        color: 'error',   icon: CloseCircleOutline },
    DA_GIAO_HANG:   { label: 'Đã giao hàng',     color: 'success', icon: BagCheckOutline },
    DA_HOAN_THANH:  { label: 'Hoàn thành',       color: 'success', icon: CheckmarkCircleOutline },
    DA_HUY:         { label: 'Đã hủy',           color: 'error',   icon: CloseCircleOutline },
  }
  return map[status] || { label: status, color: 'default', icon: AlertCircleOutline }
}

function canCancel(status: string) {
  return status === 'CHO_XAC_NHAN' || status === 'CHO_NHAP_HANG' || status === 'DA_XAC_NHAN' || status === 'DANG_GIAO_HANG'
}
</script>

<template>
  <CustomerLayout>
    <div class="orders-page">
      <!-- Page Header -->
      <div class="page-header">
        <p class="eyebrow">Tài khoản của tôi</p>
        <h1 class="page-title">Lịch sử đơn hàng</h1>
        <div class="title-rule">
          <span class="diamond"></span>
          <span class="line"></span>
          <span class="diamond"></span>
        </div>
      </div>

      <!-- Tab Filter -->
      <div class="tabs-wrap">
        <div class="tabs">
          <button
            v-for="tab in tabs"
            :key="tab.key"
            class="tab-btn"
            :class="{ active: activeTab === tab.key }"
            @click="activeTab = tab.key as any"
          >
            {{ tab.label }}
            <span v-if="tabCount(tab.key) > 0" class="tab-count">{{ tabCount(tab.key) }}</span>
          </button>
        </div>
      </div>

      <!-- Search -->
      <div class="search-wrap">
        <NInput
          v-model:value="searchKeyword"
          placeholder="Tìm theo mã đơn hàng..."
          size="large"
          clearable
          @keyup.enter="handleSearch"
        >
          <template #prefix>
            <NIcon :component="SearchOutline" />
          </template>
        </NInput>
        <NButton class="search-btn" size="large" @click="handleSearch">
          Tìm kiếm
        </NButton>
      </div>

      <!-- Orders List -->
      <NSpin :show="loading" class="spin-wrap">
        <div v-if="!loading && orders.length === 0" class="empty-wrap">
          <NEmpty description="Bạn chưa có đơn hàng nào">
            <template #extra>
              <NButton @click="router.push('/customer/products')">
                Mua sắm ngay
              </NButton>
            </template>
          </NEmpty>
        </div>

        <div v-else class="orders-list">
          <div v-for="order in orders" :key="order.id" class="order-card">
            <!-- Card Header -->
            <div class="card-header">
              <div class="order-code-wrap">
                <NIcon :component="ReceiptOutline" class="receipt-icon" />
                <span class="order-label">Mã đơn:</span>
                <span class="order-code">{{ order.maHoaDon }}</span>
              </div>
              <NTag :type="getStatusInfo(order.trangThaiHoaDon).color" round size="medium" class="status-tag">
                <template #icon>
                  <NIcon :component="getStatusInfo(order.trangThaiHoaDon).icon" />
                </template>
                {{ getStatusInfo(order.trangThaiHoaDon).label }}
              </NTag>
            </div>

            <!-- Card Body -->
            <div class="card-body">
              <div class="card-meta">
                <span class="meta-item">
                  <NIcon :component="TimeOutline" />
                  {{ formatDate(order.ngayTao) }}
                </span>
                <span class="meta-divider">·</span>
                <span class="meta-item">
                  <NIcon :component="ReceiptOutline" />
                  {{ order.soLuongSanPham ?? 0 }} sản phẩm
                </span>
                <span class="meta-divider">·</span>
                <span class="meta-item price">
                  {{ formatPrice(order.tongTienSauGiam + (order.phiVanChuyen || 0)) }}
                </span>
              </div>
              <div class="card-contact">
                <span class="meta-item">
                  <NIcon :component="PersonOutline" />
                  {{ order.hoVaTen }}
                </span>
                <span class="meta-divider">·</span>
                <span class="meta-item">
                  <NIcon :component="CallOutline" />
                  {{ order.soDienThoai }}
                </span>
              </div>
            </div>

            <!-- Card Footer -->
            <div class="card-footer">
            <div class="footer-left">
              <NButton
                v-if="order.trangThaiHoaDon === 'DA_HOAN_THANH' || order.trangThaiHoaDon === 'DA_HUY'"
                size="small"
                class="btn-rebuy"
                :loading="muaLaiLoading"
                @click="confirmMuaLai(order.id)"
              >
                Mua lại
              </NButton>
            </div>
            <div class="footer-right">
              <NButton
                v-if="canCancel(order.trangThaiHoaDon)"
                size="small"
                class="btn-cancel"
                @click="openCancelModal(order.id)"
              >
                Hủy đơn
              </NButton>
              <NButton
                class="btn-detail"
                size="small"
                @click="openDetail(order.id)"
              >
                Xem chi tiết
                <template #icon>
                  <NIcon :component="ChevronForwardOutline" />
                </template>
              </NButton>
            </div>
            </div>
          </div>
        </div>

        <!-- Pagination -->
        <div v-if="totalPages > 1" class="pagination-wrap">
          <NPagination
            v-model:page="currentPage"
            :page-count="totalPages"
            :item-count="totalItems"
            :page-size="10"
            @update:page="handlePageChange"
          />
        </div>
      </NSpin>
    </div>

    <!-- Cancel Confirm Modal -->
    <NModal v-model:show="showCancelModal" preset="card" title="Xác nhận hủy đơn hàng" :style="{ width: '440px', maxWidth: '95vw' }">
      <div class="cancel-modal-content">
        <div class="cancel-warning">
          <NIcon :component="AlertCircleOutline" :size="32" style="color:#e8632a" />
          <p>Bạn có chắc chắn muốn hủy đơn hàng này không? Thao tác này không thể hoàn tác.</p>
        </div>
        <div class="cancel-note-label">Lý do hủy đơn:</div>
        <NInput
          v-model:value="cancelNote"
          type="textarea"
          placeholder="Nhập lý do hủy..."
          :rows="3"
        />
        <div class="cancel-actions">
          <NButton @click="showCancelModal = false">Không, giữ đơn</NButton>
          <NButton class="btn-confirm-cancel" :loading="cancelLoading" @click="confirmCancel">
            Xác nhận hủy
          </NButton>
        </div>
      </div>
    </NModal>
  </CustomerLayout>
</template>

<style scoped>
.orders-page {
  max-width: 1300px;
  margin: 0 auto;
  padding: 48px 20px 80px;
  font-family: 'Outfit', 'Inter', sans-serif;
}

/* Header */
.page-header {
  text-align: center;
  margin-bottom: 40px;
}

.eyebrow {
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 3px;
  text-transform: uppercase;
  color: #A88148;
  margin-bottom: 12px;
}

.page-title {
  font-size: 32px;
  font-weight: 300;
  letter-spacing: 1px;
  color: #1a1a1a;
  margin: 0 0 16px;
}

.title-rule {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
}

.diamond {
  width: 6px;
  height: 6px;
  background: #A88148;
  transform: rotate(45deg);
  flex-shrink: 0;
}

.line {
  width: 60px;
  height: 1px;
  background: #A88148;
}

/* Tabs */
.tabs-wrap {
  border-bottom: 1px solid #ebebeb;
  margin-bottom: 24px;
  overflow-x: auto;
  scrollbar-width: none;
}
.tabs-wrap::-webkit-scrollbar {
  display: none;
}

.tabs {
  display: flex;
  flex-wrap: nowrap;
  justify-content: flex-start;
  min-width: max-content;
  gap: 0;
}

.tab-btn {
  padding: 12px 20px;
  border: none;
  background: none;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  color: #666;
  white-space: nowrap;
  position: relative;
  transition: color 0.2s;
}

.tab-btn::after {
  content: '';
  position: absolute;
  bottom: -1px;
  left: 0;
  right: 0;
  height: 2px;
  background: #A88148;
  transform: scaleX(0);
  transition: transform 0.2s;
}

.tab-btn:hover { color: #A88148; }

.tab-btn.active {
  color: #A88148;
  font-weight: 600;
}

.tab-btn.active::after { transform: scaleX(1); }

.tab-count {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 18px;
  height: 18px;
  padding: 0 5px;
  margin-left: 5px;
  border-radius: 9px;
  background: #A88148;
  color: #fff;
  font-size: 11px;
  font-weight: 700;
  line-height: 1;
  vertical-align: middle;
}

.tab-btn:not(.active) .tab-count {
  background: #e0e0e0;
  color: #666;
}

/* Search */
.search-wrap {
  display: flex;
  gap: 12px;
  margin-bottom: 28px;
}

.search-btn {
  background: #A88148;
  color: #fff;
  border: none;
  padding: 0 28px;
  flex-shrink: 0;
}

.search-btn:hover { background: #8f6c38; }

:deep(.n-input) {
  border-radius: 8px;
}

/* Order cards */
.spin-wrap { min-height: 200px; }

.empty-wrap {
  padding: 80px 0;
}

.orders-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.order-card {
  background: #fff;
  border: 1px solid #eee;
  border-radius: 12px;
  overflow: hidden;
  transition: box-shadow 0.2s, border-color 0.2s;
}

.order-card:hover {
  box-shadow: 0 4px 20px rgba(0,0,0,0.07);
  border-color: #e0c99a;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  background: #fafaf8;
  border-bottom: 1px solid #f0f0f0;
}

.order-code-wrap {
  display: flex;
  align-items: center;
  gap: 8px;
}

.receipt-icon { color: #A88148; }

.order-label {
  font-size: 13px;
  color: #888;
}

.order-code {
  font-size: 15px;
  font-weight: 700;
  color: #1a1a1a;
  letter-spacing: 0.5px;
}

.status-tag {
  font-weight: 600;
  font-size: 13px;
}

.card-body {
  padding: 16px 20px 12px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.card-meta, .card-contact {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
}

.meta-item {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 14px;
  color: #555;
}

.meta-item.price {
  font-weight: 700;
  color: #A88148;
  font-size: 15px;
}

.meta-divider {
  color: #ccc;
}

.card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  padding: 12px 20px;
  border-top: 1px solid #f5f5f5;
}

.footer-left, .footer-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.btn-rebuy {
  color: #A88148;
  border-color: #A88148;
  font-weight: 600;
}

.btn-rebuy:hover {
  background: #fdf5e6;
}

.btn-cancel {
  color: #e8632a;
  border-color: #e8632a;
}

.btn-cancel:hover {
  background: #fff5f0;
}

.btn-detail {
  background: #1a1a1a;
  color: #fff;
  border: none;
  font-weight: 600;
}

.btn-detail:hover { background: #A88148; }

/* Pagination */
.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 36px;
}

/* Detail Modal */
.detail-content { display: flex; flex-direction: column; gap: 0; }

.detail-status-banner {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px 18px;
  border-radius: 10px;
  font-size: 15px;
  font-weight: 600;
  margin-bottom: 20px;
}

.status-CHO_XAC_NHAN { background: #fff8e1; color: #e6a817; }
.status-DA_XAC_NHAN { background: #e3f2fd; color: #1976d2; }
.status-DANG_GIAO_HANG { background: #e8f5e9; color: #388e3c; }
.status-DA_GIAO_HANG { background: #e8f5e9; color: #388e3c; }
.status-DA_HOAN_THANH { background: #f0fdf4; color: #16a34a; }
.status-DA_HUY { background: #fef2f2; color: #dc2626; }

.detail-section { margin-bottom: 4px; }

.detail-section-title {
  font-size: 13px;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 1px;
  color: #A88148;
  margin: 0 0 14px;
}

.info-grid { display: flex; flex-direction: column; gap: 8px; }

.info-row {
  display: flex;
  gap: 12px;
  font-size: 14px;
}

.info-row span:first-child {
  color: #888;
  min-width: 90px;
  flex-shrink: 0;
}

.product-list { display: flex; flex-direction: column; gap: 12px; }

.product-row {
  display: flex;
  align-items: center;
  gap: 14px;
}

.product-img-placeholder {
  width: 56px;
  height: 72px;
  border-radius: 6px;
  background: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  overflow: hidden;
}

.product-img-placeholder img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-info { flex: 1; }

.product-name {
  font-size: 14px;
  font-weight: 600;
  color: #1a1a1a;
}

.product-specs {
  font-size: 12px;
  color: #888;
  margin-top: 3px;
}

.product-price {
  font-size: 14px;
  font-weight: 700;
  color: #A88148;
  white-space: nowrap;
}

.no-products { color: #aaa; font-size: 14px; padding: 16px 0; text-align: center; }

.totals-grid { display: flex; flex-direction: column; gap: 8px; }

.total-row {
  display: flex;
  justify-content: space-between;
  font-size: 14px;
  color: #555;
}

.total-row.discount { color: #16a34a; }

.total-row.grand {
  font-size: 16px;
  font-weight: 700;
  color: #1a1a1a;
}

.grand-val {
  color: #A88148;
  font-size: 20px;
}

.detail-actions {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}

.btn-cancel-detail {
  color: #e8632a;
  border-color: #e8632a;
}

/* Cancel Modal */
.cancel-modal-content { display: flex; flex-direction: column; gap: 16px; }

.cancel-warning {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 14px;
  background: #fff5f0;
  border-radius: 8px;
}

.cancel-warning p {
  margin: 0;
  font-size: 14px;
  color: #555;
  line-height: 1.6;
}

.cancel-note-label {
  font-size: 14px;
  font-weight: 600;
  color: #333;
}

.cancel-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

.btn-confirm-cancel {
  background: #e8632a;
  color: #fff;
  border: none;
}

.btn-confirm-cancel:hover { background: #c94f1e; }

@media (max-width: 640px) {
  .orders-page { padding: 32px 16px 60px; }
  .page-title { font-size: 24px; }
  .card-meta, .card-contact { gap: 6px; }
  .search-wrap { flex-direction: column; }
}
</style>
