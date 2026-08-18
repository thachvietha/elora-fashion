<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import CustomerLayout from '@/components/customer/CustomerLayout.vue'
import { NButton, NIcon, NSpin, NEmpty, NPagination, NInput, NTag } from 'naive-ui'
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
} from '@vicons/ionicons5'
import { traCuuDonHang, type DonHangTraCuuItem } from '@/service/api/customer/traCuuDonHang'

const router = useRouter()
const route = useRoute()

const searchTerm = ref('')
const loading = ref(false)
const searched = ref(false)
const orders = ref<DonHangTraCuuItem[]>([])
const totalItems = ref(0)
const totalPages = ref(0)
const currentPage = ref(1)

onMounted(() => {
  const maDonHang = route.query.maDonHang as string
  if (maDonHang) {
    searchTerm.value = maDonHang
    handleSearch()
  }
})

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
    DA_XAC_NHAN:    { label: 'Đã xác nhận',      color: 'info',    icon: CheckmarkCircleOutline },
    DANG_GIAO_HANG: { label: 'Đang vận chuyển',  color: 'primary', icon: CarOutline },
    DA_GIAO_HANG:   { label: 'Đã giao hàng',     color: 'success', icon: BagCheckOutline },
    DA_HOAN_THANH:  { label: 'Hoàn thành',       color: 'success', icon: CheckmarkCircleOutline },
    DA_HUY:         { label: 'Đã hủy',           color: 'error',   icon: CloseCircleOutline },
  }
  return map[status] || { label: status, color: 'default', icon: AlertCircleOutline }
}

async function handleSearch() {
  const term = searchTerm.value.trim()
  if (!term) {
    window.$message?.warning('Vui lòng nhập số điện thoại hoặc mã đơn hàng')
    return
  }
  currentPage.value = 1
  searched.value = true
  await fetchOrders()
}

async function fetchOrders() {
  loading.value = true
  try {
    const res = await traCuuDonHang(searchTerm.value.trim(), currentPage.value, 10)
    orders.value = res.items
    totalItems.value = res.totalItems
    totalPages.value = res.totalPages
  } catch (e: any) {
    window.$message?.error(e.message || 'Không thể tra cứu đơn hàng')
    orders.value = []
  } finally {
    loading.value = false
  }
}

function handlePageChange(page: number) {
  currentPage.value = page
  fetchOrders()
}

function openDetail(order: DonHangTraCuuItem) {
  router.push({ path: `/customer/donhang/${order.id}`, query: { public: '1' } })
}
</script>

<template>
  <CustomerLayout>
    <div class="lookup-page">
      <div class="page-header">
        <p class="eyebrow">Tra cứu đơn hàng</p>
        <h1 class="page-title">Tra cứu đơn hàng</h1>
        <div class="title-rule">
          <span class="diamond"></span>
          <span class="line"></span>
          <span class="diamond"></span>
        </div>
      </div>

      <div class="search-section">
        <div class="search-box">
          <NInput
            v-model:value="searchTerm"
            placeholder="Nhập số điện thoại hoặc mã đơn hàng..."
            size="large"
            clearable
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <NIcon :component="SearchOutline" />
            </template>
          </NInput>
          <NButton class="search-btn" size="large" @click="handleSearch">
            Tra cứu
          </NButton>
        </div>
      </div>

      <NSpin :show="loading" class="spin-wrap">
        <div v-if="searched && !loading && orders.length === 0" class="empty-wrap">
          <NEmpty description="Không tìm thấy đơn hàng phù hợp" />
        </div>

        <div v-else-if="orders.length > 0" class="orders-list">
          <div v-for="order in orders" :key="order.id" class="order-card">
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

            <div class="card-footer">
              <NButton class="btn-detail" size="small" @click="openDetail(order)">
                Xem chi tiết
                <template #icon>
                  <NIcon :component="ChevronForwardOutline" />
                </template>
              </NButton>
            </div>
          </div>
        </div>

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
  </CustomerLayout>
</template>

<style scoped>
.lookup-page {
  max-width: 800px;
  margin: 0 auto;
  padding: 48px 20px 80px;
  font-family: 'Outfit', 'Inter', sans-serif;
}

.page-header {
  text-align: center;
  margin-bottom: 32px;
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
}

.title-rule {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-top: 16px;
}

.diamond {
  width: 6px;
  height: 6px;
  background: #A88148;
  transform: rotate(45deg);
}

.line {
  width: 60px;
  height: 1px;
  background: #e5e7eb;
}

.search-section {
  margin-bottom: 32px;
}

.search-box {
  display: flex;
  gap: 12px;
  max-width: 600px;
  margin: 0 auto;
}

.search-box .n-input-wrapper {
  flex: 1;
}

.search-btn {
  background: #A88148 !important;
  color: #fff !important;
  border: none !important;
  border-radius: 8px;
  padding: 0 28px;
  font-weight: 600;
}

.search-btn:hover {
  background: #8f6d3a !important;
}

.spin-wrap {
  min-height: 200px;
}

.empty-wrap {
  padding: 60px 0;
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
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: #fafaf8;
  border-bottom: 1px solid #f0f0f0;
}

.order-code-wrap {
  display: flex;
  align-items: center;
  gap: 8px;
}

.receipt-icon {
  color: #A88148;
  font-size: 18px;
}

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

.card-meta,
.card-contact {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
  font-size: 14px;
  color: #555;
}

.meta-item {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  white-space: nowrap;
}

.meta-divider {
  color: #ccc;
}

.price {
  font-weight: 700;
  color: #A88148;
  font-size: 15px;
}

.card-footer {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 10px;
  padding: 12px 20px;
  border-top: 1px solid #f5f5f5;
}

.btn-detail {
  background: #1a1a1a;
  color: #fff;
  border: none;
  font-weight: 600;
}

.btn-detail:hover {
  background: #A88148;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 40px;
}
</style>
