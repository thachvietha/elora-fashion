<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import CustomerLayout from '@/components/customer/CustomerLayout.vue'
import { getCheckoutVouchers, type VoucherResponse } from '@/service/api/customer/checkout'

const router = useRouter()

const vouchers = ref<VoucherResponse[]>([])
const loading = ref(true)
const copied = ref<string | null>(null)

onMounted(async () => {
  try {
    const data = await getCheckoutVouchers()
    vouchers.value = data || []
  } catch {
    // hiển thị trang trống nếu lỗi
  } finally {
    loading.value = false
  }
})

function formatPrice(price: number) {
  return price.toLocaleString('vi-VN') + 'đ'
}

function formatDiscount(v: VoucherResponse) {
  if (v.loaiGiamGia === 'PHAN_TRAM') return `Giảm ${v.giaTriGiam}%`
  return `Giảm ${formatPrice(v.giaTriGiam)}`
}

function formatMax(v: VoucherResponse) {
  if (v.loaiGiamGia === 'PHAN_TRAM' && v.giamToiDa > 0)
    return `Tối đa ${formatPrice(v.giamToiDa)}`
  return null
}

async function copyCode(code: string) {
  try {
    await navigator.clipboard.writeText(code)
    copied.value = code
    setTimeout(() => { copied.value = null }, 2000)
  } catch {
    // fallback silent
  }
}
</script>

<template>
  <CustomerLayout>
    <div class="vp-page">
      <!-- Header -->
      <div class="vp-header">
        <span class="vp-eyebrow">— EXCLUSIVE DEALS —</span>
        <h1 class="vp-title">SĂN VOUCHER</h1>
        <div class="vp-rule">
          <span class="rule-line"></span>
          <span class="rule-diamond">◆</span>
          <span class="rule-line"></span>
        </div>
        <p class="vp-sub">Săn ngay mã giảm giá hấp dẫn cho đơn hàng của bạn</p>
      </div>

      <!-- Loading -->
      <div v-if="loading" class="vp-skeleton-grid">
        <div v-for="i in 6" :key="i" class="vp-skeleton"></div>
      </div>

      <!-- Empty -->
      <div v-else-if="vouchers.length === 0" class="vp-empty">
        <div class="vp-empty-icon">🎫</div>
        <p>Hiện chưa có mã giảm giá nào</p>
        <button class="vp-shop-btn" @click="router.push('/customer/products')">
          Mua sắm ngay
        </button>
      </div>

      <!-- Voucher grid -->
      <div v-else class="vp-grid">
        <div v-for="v in vouchers" :key="v.id" class="vp-card">
          <div class="vp-card-left">
            <div class="vp-discount">{{ formatDiscount(v) }}</div>
            <div v-if="formatMax(v)" class="vp-max">{{ formatMax(v) }}</div>
          </div>

          <div class="vp-divider">
            <span class="vp-hole top"></span>
            <span class="vp-hole bottom"></span>
          </div>

          <div class="vp-card-right">
            <div class="vp-name">{{ v.tenPhieuGiamGia }}</div>
            <div class="vp-condition">Đơn tối thiểu {{ formatPrice(v.giaTriGiamToiThieu) }}</div>
            <div v-if="v.moTa" class="vp-desc">{{ v.moTa }}</div>
            <div class="vp-code-row">
              <span class="vp-code">{{ v.maPhieuGiamGia }}</span>
              <button
                class="vp-copy-btn"
                :class="{ copied: copied === v.maPhieuGiamGia }"
                @click="copyCode(v.maPhieuGiamGia)"
              >
                {{ copied === v.maPhieuGiamGia ? 'Đã sao chép!' : 'Sao chép' }}
              </button>
            </div>
            <div v-if="v.soLuong > 0" class="vp-qty">Còn {{ v.soLuong }} lượt dùng</div>
          </div>
        </div>
      </div>
    </div>
  </CustomerLayout>
</template>

<style scoped>
.vp-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 60px 40px 100px;
}

/* ── Header ── */
.vp-header {
  text-align: center;
  margin-bottom: 56px;
}

.vp-eyebrow {
  display: block;
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 5px;
  color: #A88148;
  margin-bottom: 14px;
}

.vp-title {
  font-size: 36px;
  font-weight: 300;
  letter-spacing: 6px;
  color: #1a1a1a;
  margin: 0 0 18px 0;
}

.vp-rule {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 14px;
  margin-bottom: 14px;
}

.rule-line {
  display: block;
  width: 80px;
  height: 1px;
  background: linear-gradient(90deg, transparent, #A88148);
}

.rule-line:last-child {
  background: linear-gradient(90deg, #A88148, transparent);
}

.rule-diamond {
  font-size: 10px;
  color: #A88148;
}

.vp-sub {
  font-size: 14px;
  color: #888;
  letter-spacing: 0.5px;
  margin: 0;
}

/* ── Grid ── */
.vp-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(400px, 1fr));
  gap: 20px;
}

/* ── Card ── */
.vp-card {
  background: white;
  border-radius: 14px;
  display: flex;
  box-shadow: 0 4px 20px rgba(168, 129, 72, 0.1);
  overflow: hidden;
  border: 1px solid #f0e8d8;
  transition: transform 0.25s, box-shadow 0.25s;
}

.vp-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 10px 32px rgba(168, 129, 72, 0.18);
}

.vp-card-left {
  background: linear-gradient(160deg, #A88148, #c9a06a);
  color: white;
  padding: 28px 22px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6px;
  min-width: 120px;
  text-align: center;
}

.vp-discount {
  font-size: 15px;
  font-weight: 800;
  line-height: 1.3;
}

.vp-max {
  font-size: 11px;
  opacity: 0.85;
}

.vp-divider {
  width: 1px;
  background: repeating-linear-gradient(
    to bottom,
    transparent,
    transparent 6px,
    #e5e7eb 6px,
    #e5e7eb 12px
  );
  position: relative;
  flex-shrink: 0;
}

.vp-hole {
  position: absolute;
  left: 50%;
  transform: translateX(-50%);
  width: 18px;
  height: 18px;
  border-radius: 50%;
  background: #f8f4ee;
}

.vp-hole.top { top: -9px; }
.vp-hole.bottom { bottom: -9px; }

.vp-card-right {
  flex: 1;
  padding: 22px 20px;
  display: flex;
  flex-direction: column;
  gap: 5px;
  justify-content: center;
}

.vp-name {
  font-size: 15px;
  font-weight: 700;
  color: #1a1a1a;
}

.vp-condition {
  font-size: 12px;
  color: #888;
}

.vp-desc {
  font-size: 12px;
  color: #aaa;
  font-style: italic;
}

.vp-code-row {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 6px;
}

.vp-code {
  font-size: 13px;
  font-weight: 700;
  color: #A88148;
  letter-spacing: 1.5px;
  background: #f5ecd9;
  padding: 5px 12px;
  border-radius: 6px;
}

.vp-copy-btn {
  font-size: 12px;
  font-weight: 600;
  color: #A88148;
  border: 1.5px solid #A88148;
  background: transparent;
  padding: 4px 12px;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s;
  white-space: nowrap;
}

.vp-copy-btn:hover {
  background: #A88148;
  color: white;
}

.vp-copy-btn.copied {
  background: #059669;
  border-color: #059669;
  color: white;
}

.vp-qty {
  font-size: 11px;
  color: #bbb;
  margin-top: 2px;
}

/* ── Skeleton ── */
.vp-skeleton-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(400px, 1fr));
  gap: 20px;
}

.vp-skeleton {
  height: 120px;
  border-radius: 14px;
  background: linear-gradient(90deg, #f0e8d8 25%, #f9f5ef 50%, #f0e8d8 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
}

@keyframes shimmer {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}

/* ── Empty ── */
.vp-empty {
  text-align: center;
  padding: 80px 0;
  color: #aaa;
}

.vp-empty-icon {
  font-size: 64px;
  margin-bottom: 20px;
}

.vp-empty p {
  font-size: 16px;
  margin-bottom: 24px;
}

.vp-shop-btn {
  background: #A88148;
  color: white;
  border: none;
  padding: 12px 36px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  letter-spacing: 0.5px;
  transition: background 0.2s;
}

.vp-shop-btn:hover {
  background: #8c6a38;
}

@media (max-width: 768px) {
  .vp-page {
    padding: 40px 20px 80px;
  }

  .vp-grid,
  .vp-skeleton-grid {
    grid-template-columns: 1fr;
  }

  .vp-title {
    font-size: 26px;
    letter-spacing: 4px;
  }
}
</style>
