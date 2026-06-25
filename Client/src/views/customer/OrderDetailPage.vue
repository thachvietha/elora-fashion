<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import CustomerLayout from '@/components/customer/CustomerLayout.vue'
import { NButton, NIcon, NSpin, NDivider, NTag } from 'naive-ui'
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
} from '@vicons/ionicons5'
import {
  getChiTietDonHang,
  huyDonHang,
  type ChiTietDonHangResponse,
} from '@/service/api/customer/donhang'

const route = useRoute()
const router = useRouter()

const loading = ref(true)
const detail = ref<ChiTietDonHangResponse | null>(null)

const showCancelConfirm = ref(false)
const cancelNote = ref('')
const cancelLoading = ref(false)

const ORDER_STEPS = ['CHO_XAC_NHAN', 'DA_XAC_NHAN', 'DANG_GIAO_HANG', 'DA_GIAO_HANG', 'DA_HOAN_THANH']

function isStepDone(currentStatus: string, step: string): boolean {
  const ci = ORDER_STEPS.indexOf(currentStatus)
  const si = ORDER_STEPS.indexOf(step)
  return si <= ci
}

onMounted(async () => {
  const id = route.params.id as string
  try {
    detail.value = await getChiTietDonHang(id)
  } catch (e: any) {
    window.$message?.error(e.message || 'Không thể tải chi tiết đơn hàng')
    router.back()
  } finally {
    loading.value = false
  }
})

async function confirmCancel() {
  if (!cancelNote.value.trim()) {
    window.$message?.warning('Vui lòng nhập lý do hủy đơn')
    return
  }
  if (!detail.value) return
  cancelLoading.value = true
  try {
    await huyDonHang(detail.value.id, cancelNote.value)
    window.$message?.success('Đã hủy đơn hàng thành công')
    showCancelConfirm.value = false
    detail.value = await getChiTietDonHang(detail.value.id)
  } catch (e: any) {
    window.$message?.error(e.message || 'Không thể hủy đơn hàng')
  } finally {
    cancelLoading.value = false
  }
}

function formatPrice(val: number) {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val ?? 0)
}

function formatDate(ts: number) {
  if (!ts) return '---'
  const d = new Date(ts)
  return d.toLocaleDateString('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric' }) +
    ' ' + d.toLocaleTimeString('vi-VN', { hour: '2-digit', minute: '2-digit' })
}

interface StatusInfo { label: string; color: 'default' | 'info' | 'warning' | 'success' | 'error' | 'primary'; icon: any; bg: string; fg: string }
function getStatusInfo(status: string): StatusInfo {
  const map: Record<string, StatusInfo> = {
    CHO_XAC_NHAN:   { label: 'Chờ xác nhận',   color: 'warning', icon: HourglassOutline,       bg: '#fff8e1', fg: '#e6a817' },
    DA_XAC_NHAN:    { label: 'Đã xác nhận',     color: 'info',    icon: CheckmarkCircleOutline, bg: '#e3f2fd', fg: '#1976d2' },
    DANG_GIAO_HANG: { label: 'Đang vận chuyển', color: 'primary', icon: CarOutline,             bg: '#e8f5e9', fg: '#388e3c' },
    DA_GIAO_HANG:   { label: 'Đã giao hàng',    color: 'success', icon: BagCheckOutline,        bg: '#e8f5e9', fg: '#388e3c' },
    DA_HOAN_THANH:  { label: 'Hoàn thành',      color: 'success', icon: CheckmarkCircleOutline, bg: '#f0fdf4', fg: '#16a34a' },
    DA_HUY:         { label: 'Đã hủy',          color: 'error',   icon: CloseCircleOutline,     bg: '#fef2f2', fg: '#dc2626' },
  }
  return map[status] || { label: status, color: 'default', icon: AlertCircleOutline, bg: '#f5f5f5', fg: '#666' }
}

function canCancel(status: string) { return status === 'CHO_XAC_NHAN' }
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
            <NTag :type="getStatusInfo(detail.trangThaiHoaDon).color" round size="large" class="status-badge">
              <template #icon>
                <NIcon :component="getStatusInfo(detail.trangThaiHoaDon).icon" />
              </template>
              {{ getStatusInfo(detail.trangThaiHoaDon).label }}
            </NTag>
          </div>

          <!-- Status progress bar -->
          <div class="status-progress" v-if="detail.trangThaiHoaDon !== 'DA_HUY'">
            <div
              v-for="(step, i) in ORDER_STEPS"
              :key="step"
              class="step-wrap"
            >
              <div class="step-dot" :class="{ done: isStepDone(detail.trangThaiHoaDon, step), active: detail.trangThaiHoaDon === step }">
                <NIcon :component="getStatusInfo(step).icon" :size="14" />
              </div>
              <div class="step-label">{{ getStatusInfo(step).label }}</div>
              <div v-if="i < 4" class="step-line" :class="{ done: isStepDone(detail.trangThaiHoaDon, step) && detail.trangThaiHoaDon !== step }" />
            </div>
          </div>

          <div class="content-grid">
            <!-- LEFT COLUMN -->
            <div class="left-col">
              <!-- Delivery info -->
              <div class="card">
                <h3 class="card-title">Thông tin giao hàng</h3>
                <div class="info-list">
                  <div class="info-row">
                    <NIcon :component="PersonOutline" class="info-icon" />
                    <div>
                      <div class="info-label">Người nhận</div>
                      <div class="info-value">{{ detail.hoVaTenKhachHang }}</div>
                    </div>
                  </div>
                  <div class="info-row">
                    <NIcon :component="CallOutline" class="info-icon" />
                    <div>
                      <div class="info-label">Điện thoại</div>
                      <div class="info-value">{{ detail.soDienThoaiKhachHang }}</div>
                    </div>
                  </div>
                  <div class="info-row">
                    <NIcon :component="MailOutline" class="info-icon" />
                    <div>
                      <div class="info-label">Email</div>
                      <div class="info-value">{{ detail.emailKhachHang }}</div>
                    </div>
                  </div>
                  <div class="info-row">
                    <NIcon :component="LocationOutline" class="info-icon" />
                    <div>
                      <div class="info-label">Địa chỉ</div>
                      <div class="info-value">{{ detail.diaChiKhachHang }}</div>
                    </div>
                  </div>
                  <div v-if="detail.ghiChu" class="info-row">
                    <NIcon :component="ChatbubbleOutline" class="info-icon" />
                    <div>
                      <div class="info-label">Ghi chú</div>
                      <div class="info-value">{{ detail.ghiChu }}</div>
                    </div>
                  </div>
                </div>
              </div>

              <!-- Products -->
              <div class="card">
                <h3 class="card-title">Sản phẩm đã đặt</h3>
                <div class="product-list">
                  <div
                    v-for="(sp, idx) in detail.sanPhamList"
                    :key="idx"
                    class="product-row"
                  >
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
                  </div>
                  <div v-if="!detail.sanPhamList || detail.sanPhamList.length === 0" class="no-products">
                    Không có thông tin sản phẩm
                  </div>
                </div>
              </div>
            </div>

            <!-- RIGHT COLUMN -->
            <div class="right-col">
              <!-- Summary -->
              <div class="card summary-sticky">
                <h3 class="card-title">Tổng kết đơn hàng</h3>
                <div class="meta-chip">
                  <span class="meta-label">Ngày đặt:</span>
                  <span>{{ formatDate(detail.ngayTao) }}</span>
                </div>
                <div v-if="detail.maPhieuGiamGia" class="meta-chip">
                  <span class="meta-label">Mã giảm giá:</span>
                  <span class="voucher-code">{{ detail.maPhieuGiamGia }}</span>
                </div>

                <NDivider style="margin: 16px 0 12px" />

                <div class="totals">
                  <div class="total-row">
                    <span>Tiền hàng:</span>
                    <span>{{ formatPrice(detail.tongTienTruocGiam) }}</span>
                  </div>
                  <div v-if="(detail.tongTienGiamGia ?? 0) > 0" class="total-row discount">
                    <span>Giảm giá:</span>
                    <span>-{{ formatPrice(detail.tongTienGiamGia) }}</span>
                  </div>
                  <div class="total-row">
                    <span>Phí vận chuyển:</span>
                    <span>{{ formatPrice(detail.phiVanChuyen) }}</span>
                  </div>
                  <NDivider style="margin: 12px 0" />
                  <div class="total-row grand">
                    <span>Tổng thanh toán:</span>
                    <strong class="grand-val">{{ formatPrice(detail.tongTienSauGiam) }}</strong>
                  </div>
                </div>

                <div class="security-note">
                  <NIcon :component="ShieldCheckmarkOutline" />
                  <span>Cam kết hàng chính hãng 100%</span>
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

/* Page head */
.page-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 28px;
}

.order-title {
  display: flex;
  align-items: center;
  gap: 10px;
}

.title-icon { color: #A88148; font-size: 22px; }

.order-code-text {
  font-size: 22px;
  font-weight: 700;
  color: #1a1a1a;
  letter-spacing: 0.5px;
}

.status-badge { font-weight: 600; font-size: 14px; }

/* Progress steps */
.status-progress {
  display: flex;
  align-items: flex-start;
  justify-content: center;
  gap: 0;
  margin-bottom: 36px;
  overflow-x: auto;
  padding: 20px 0 8px;
  background: #fafaf8;
  border-radius: 12px;
  border: 1px solid #f0ece4;
}

.step-wrap {
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
  min-width: 80px;
  flex: 1;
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
  font-size: 13px;
  border: 2px solid #e9e9e9;
  transition: all 0.3s;
  z-index: 1;
  position: relative;
}

.step-dot.done {
  background: #A88148;
  border-color: #A88148;
  color: #fff;
}

.step-dot.active {
  background: #fff;
  border-color: #A88148;
  color: #A88148;
  box-shadow: 0 0 0 4px rgba(168,129,72,0.15);
}

.step-label {
  font-size: 11px;
  color: #888;
  text-align: center;
  margin-top: 6px;
  max-width: 80px;
  line-height: 1.3;
}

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

/* Grid layout */
.content-grid {
  display: grid;
  grid-template-columns: 1fr 360px;
  gap: 24px;
  align-items: start;
}

@media (max-width: 900px) {
  .content-grid { grid-template-columns: 1fr; }
}

/* Card */
.card {
  background: #fff;
  border: 1px solid #eee;
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 20px;
}

.card-title {
  font-size: 13px;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 1px;
  color: #A88148;
  margin: 0 0 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f5ece0;
}

/* Info list */
.info-list { display: flex; flex-direction: column; gap: 16px; }

.info-row {
  display: flex;
  align-items: flex-start;
  gap: 14px;
}

.info-icon { color: #A88148; font-size: 18px; flex-shrink: 0; margin-top: 2px; }

.info-label { font-size: 12px; color: #999; margin-bottom: 2px; }

.info-value { font-size: 14px; color: #1a1a1a; font-weight: 500; }

/* Products */
.product-list { display: flex; flex-direction: column; gap: 16px; }

.product-row {
  display: flex;
  align-items: center;
  gap: 14px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f5f5f5;
}

.product-row:last-child { border-bottom: none; padding-bottom: 0; }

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

.product-name {
  font-size: 14px;
  font-weight: 600;
  color: #1a1a1a;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.product-specs { font-size: 12px; color: #888; margin: 4px 0; }

.product-unit-price { font-size: 12px; color: #aaa; }

.product-total {
  font-size: 15px;
  font-weight: 700;
  color: #A88148;
  white-space: nowrap;
  flex-shrink: 0;
}

.no-products { text-align: center; color: #aaa; font-size: 14px; padding: 16px 0; }

/* Summary */
.summary-sticky { position: sticky; top: 100px; }

.meta-chip {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #555;
  margin-bottom: 8px;
}

.meta-label { color: #999; min-width: 80px; }

.voucher-code {
  font-weight: 700;
  color: #A88148;
  background: #fdf5e6;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.totals { display: flex; flex-direction: column; gap: 10px; }

.total-row {
  display: flex;
  justify-content: space-between;
  font-size: 14px;
  color: #666;
}

.total-row.discount { color: #16a34a; }

.total-row.grand {
  font-size: 16px;
  font-weight: 700;
  color: #1a1a1a;
  margin-top: 4px;
}

.grand-val { font-size: 22px; color: #A88148; }

.security-note {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #aaa;
  margin-top: 16px;
  justify-content: center;
}

/* Cancel */
.cancel-section { }

.btn-open-cancel {
  color: #e8632a;
  border-color: #e8632a;
  width: 100%;
}

.cancel-form { display: flex; flex-direction: column; gap: 12px; }

.cancel-warn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 12px;
  background: #fff5f0;
  border-radius: 8px;
  font-size: 13px;
  color: #c0411a;
}

.cancel-textarea {
  width: 100%;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  padding: 10px 12px;
  font-size: 13px;
  resize: none;
  font-family: inherit;
  outline: none;
  box-sizing: border-box;
  transition: border-color 0.2s;
}

.cancel-textarea:focus { border-color: #A88148; }

.cancel-btns { display: flex; gap: 8px; justify-content: flex-end; }

.btn-confirm-cancel {
  background: #e8632a;
  color: #fff;
  border: none;
}

.btn-confirm-cancel:hover { background: #c94f1e; }
</style>
