<script setup lang="ts">
import { computed, ref, onMounted, onBeforeUnmount, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useCustomerAuthStore } from '@/store/customerAuth'
import CustomerLayout from '@/components/customer/CustomerLayout.vue'
import { NButton, NCard, NIcon, NResult } from 'naive-ui'
import { CheckmarkCircle, CloseCircle, ArrowBack, List, SearchOutline, RefreshOutline, TimeOutline } from '@vicons/ionicons5'
import { taoLaiUrlThanhToan } from '@/service/api/customer/donhang'
import { taoLaiUrlThanhToanPublic } from '@/service/api/customer/traCuuDonHang'
import { luuVe } from '@/service/api/customer/traCuuVe'

const route = useRoute()
const router = useRouter()
const authStore = useCustomerAuthStore()

const isSuccess = computed(() => route.query.code === '00')
const orderCode = computed(() => (route.query.txnRef as string) || '')
const amount = computed(() => Number(route.query.amount || 0))
const maHoaDonDisplay = computed(() => (route.query.maHoaDon as string) || orderCode.value)

const retryLoading = ref(false)
const countdown = ref('')
let countdownTimer: ReturnType<typeof setInterval> | null = null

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

function formatCountdown(ms: number) {
  if (ms <= 0) return 'Đã hết thời gian thanh toán'
  const m = Math.floor(ms / 60000)
  const s = Math.floor((ms % 60000) / 1000)
  return `${m}:${s.toString().padStart(2, '0')}`
}

function startCountdown() {
  stopCountdown()
  const raw = localStorage.getItem('payment_timeout')
  if (!raw) return
  try {
    const { deadline } = JSON.parse(raw)
    countdownTimer = setInterval(() => {
      const remaining = deadline - Date.now()
      countdown.value = formatCountdown(remaining)
      if (remaining <= 0) stopCountdown()
    }, 1000)
  } catch { /* ignore */ }
}

function stopCountdown() {
  if (countdownTimer) {
    clearInterval(countdownTimer)
    countdownTimer = null
  }
}

function clearTimeoutStorage() {
  localStorage.removeItem('payment_timeout')
  localStorage.removeItem('pending_checkout')
  stopCountdown()
  countdown.value = ''
}

onMounted(() => {
  if (isSuccess.value) {
    clearTimeoutStorage()
  } else {
    startCountdown()
  }
})

onUnmounted(() => stopCountdown())

function formatPrice(val: number) {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val)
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

/**
 * Id hoá đơn để thanh toán lại.
 *
 * VNPay trả về `txnRef` (dạng yyyyMMddHHmmss_random) chứ không phải id hoá đơn, nên phải lấy id
 * thật từ `pending_checkout` mà trình duyệt đã lưu lúc đặt hàng.
 */
function layHoaDonId(): string {
  try {
    const raw = localStorage.getItem('pending_checkout')
    if (raw) {
      const parsed = JSON.parse(raw)
      if (parsed?.id) {
        luuVe(parsed.id, parsed.traCuuToken)
        return parsed.id
      }
    }
  } catch { /* ignore */ }
  return ''
}

async function handleRetryPayment() {
  const hoaDonId = layHoaDonId()
  if (!hoaDonId) {
    window.$message?.error('Không tìm thấy đơn hàng để thanh toán lại, vui lòng tra cứu đơn hàng')
    return
  }
  retryLoading.value = true
  try {
    const fn = authStore.isLogin ? taoLaiUrlThanhToan : taoLaiUrlThanhToanPublic
    const data = await fn(hoaDonId)
    localStorage.setItem('payment_timeout', JSON.stringify({
      orderCode: orderCode.value,
      maHoaDon: maHoaDonDisplay.value,
      deadline: Date.now() + 5 * 60 * 1000
    }))
    navigateVNPay(data.paymentUrl)
  } catch (e: any) {
    window.$message?.error(e.message || 'Không thể tạo lại URL thanh toán')
  } finally {
    retryLoading.value = false
  }
}

function goToProducts() {
  router.push('/customer/products')
}

function goToOrders() {
  if (authStore.isLogin) {
    router.push('/customer/donhang')
  } else {
    router.push({ path: '/customer/tra-cuu-don-hang', query: { maDonHang: maHoaDonDisplay.value } })
  }
}
</script>

<template>
  <CustomerLayout>
    <div class="result-container">
      <NCard class="result-card">
        <div v-if="isSuccess" class="result-content">
          <NResult
            status="success"
            title="ĐẶT HÀNG THÀNH CÔNG"
            description="Cảm ơn bạn đã tin tưởng mua sắm tại Elora Fashion. Đơn hàng của bạn đang được chờ xác nhận bởi đội ngũ nhân viên."
          >
            <template #icon>
              <NIcon class="success-icon" :size="72" color="#27ae60">
                <CheckmarkCircle />
              </NIcon>
            </template>
          </NResult>

          <div class="order-details-box">
            <div class="detail-row">
              <span class="label">Mã hóa đơn/Giao dịch:</span>
              <span class="val highlight">{{ maHoaDonDisplay }}</span>
            </div>
            <div class="detail-row" v-if="amount > 0">
              <span class="label">Tổng số tiền thanh toán:</span>
              <span class="val price">{{ formatPrice(amount) }}</span>
            </div>
            <div class="detail-row">
              <span class="label">Trạng thái đơn hàng:</span>
              <span class="val status-pending">Chờ xác nhận</span>
            </div>
          </div>
        </div>

        <div v-else class="result-content">
          <NResult
            status="error"
            title="THANH TOÁN THẤT BẠI"
            description="Giao dịch thanh toán trực tuyến qua cổng VNPay đã bị hủy hoặc gặp lỗi trong quá trình xử lý."
          >
            <template #icon>
              <NIcon class="error-icon" :size="72" color="#e74c3c">
                <CloseCircle />
              </NIcon>
            </template>
          </NResult>

          <div class="order-details-box failed">
            <div class="detail-row">
              <span class="label">Mã hóa đơn:</span>
              <span class="val highlight">{{ maHoaDonDisplay }}</span>
            </div>
            <p style="margin-top:12px;color:#666;font-size:13px;line-height:1.6">
              Đơn hàng vẫn được lưu lại. Bạn có thể thử thanh toán lại hoặc liên hệ nhân viên để chuyển sang COD.
            </p>
          </div>

          <div v-if="countdown" class="countdown-bar">
            <NIcon size="18" color="#e8632a"><TimeOutline /></NIcon>
            <span>{{ countdown }}</span>
          </div>

          <NButton
            class="btn-retry"
            size="large"
            :loading="retryLoading"
            @click="confirmRetryPayment"
          >
            <template #icon><NIcon><RefreshOutline /></NIcon></template>
            Thử thanh toán lại
          </NButton>
        </div>

        <div class="result-actions">
          <NButton class="btn-outline" size="medium" @click="goToProducts">
            <template #icon>
              <NIcon><ArrowBack /></NIcon>
            </template>
            Tiếp tục mua sắm
          </NButton>

          <NButton class="btn-primary" size="medium" @click="goToOrders">
            <template #icon>
              <NIcon><component :is="authStore.isLogin ? List : SearchOutline" /></NIcon>
            </template>
            {{ authStore.isLogin ? 'Xem lịch sử đơn hàng' : 'Tra cứu đơn hàng' }}
          </NButton>
        </div>
      </NCard>
    </div>
  </CustomerLayout>
</template>

<style scoped>
.result-container {
  max-width: 650px;
  margin: 60px auto;
  padding: 0 20px;
  font-family: 'Outfit', 'Inter', sans-serif;
}

.result-card {
  border-radius: 16px;
  border: 1px solid #eaeaea;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.05);
  padding: 20px;
}

.result-content {
  text-align: center;
}

.success-icon,
.error-icon {
  margin-bottom: 10px;
  filter: drop-shadow(0 4px 10px rgba(39, 174, 96, 0.15));
}

.error-icon {
  filter: drop-shadow(0 4px 10px rgba(231, 76, 60, 0.15));
}

.order-details-box {
  background: #fcfcfc;
  border: 1px solid #f0f0f0;
  border-radius: 8px;
  padding: 20px;
  margin: 30px 0;
  text-align: left;
}

.order-details-box.failed {
  text-align: center;
  color: #666;
  font-size: 14px;
  line-height: 1.6;
}

.detail-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
  font-size: 14px;
  color: #555;
  border-bottom: 1px dashed #eaeaea;
  padding-bottom: 8px;
}

.detail-row:last-child {
  margin-bottom: 0;
  border-bottom: none;
  padding-bottom: 0;
}

.detail-row .label {
  font-weight: 500;
}

.detail-row .val {
  font-weight: 600;
  color: #1a1a1a;
}

.detail-row .val.highlight {
  color: #A98248;
}

.detail-row .val.price {
  font-size: 16px;
  color: #A98248;
  font-weight: 700;
}

.detail-row .val.status-pending {
  color: #e6a23c;
  background: #fdf6ec;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.result-actions {
  display: flex;
  justify-content: center;
  gap: 15px;
  margin-top: 10px;
}

@media (max-width: 500px) {
  .result-actions {
    flex-direction: column;
  }
}

.btn-primary {
  background-color: #A98248;
  color: #fff;
  border: none;
  font-weight: 600;
}

.btn-primary:hover {
  background-color: #8f6c38;
}

.btn-outline {
  border: 1.5px solid #A98248;
  color: #A98248;
  background: transparent;
  font-weight: 600;
}

.btn-outline:hover {
  background: #fdfbf7;
}

.countdown-bar {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 10px;
  margin-bottom: 12px;
  background: #fff5f0;
  border: 1px solid #fadbd8;
  border-radius: 8px;
  font-size: 15px;
  font-weight: 700;
  color: #e8632a;
}

.btn-retry {
  background-color: #e8632a;
  color: #fff;
  border: none;
  font-weight: 700;
  width: 100%;
  margin-bottom: 16px;
}

.btn-retry:hover {
  background-color: #c94f1e;
}
</style>
