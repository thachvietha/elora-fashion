<script setup lang="ts">
import { computed } from 'vue'

const fallbackImg = new URL('@/assets/5113037804_M1-scaled.jpg', import.meta.url).href

export interface ProductCardData {
  id: string
  tenSanPham: string
  duongDanAnh: string
  minGiaBan: number
  maxGiaBan: number
  minGiaBanSauGiam?: number | null
  maxGiaBanSauGiam?: number | null
  giaTriGiamGia?: number | null
  soLuong?: number
  badge?: string
  tongDaBan?: number
}

interface Props {
  product: ProductCardData
  loading?: boolean
}

const props = withDefaults(defineProps<Props>(), { loading: false })

const emit = defineEmits<{
  detail: [id: string]
  addToCart: [product: ProductCardData]
  wishlist: [product: ProductCardData]
}>()

function formatPrice(price: number) {
  if (price == null) return '0đ'
  return price.toLocaleString('vi-VN') + 'đ'
}

function formatSold(count: number) {
  if (count >= 1000) return `${(count / 1000).toFixed(1)}k`
  return count.toString()
}

/** Mức giảm của một đầu dải giá, trả 0 nếu đầu đó không được giảm. */
function mucGiam(giaGoc?: number | null, giaSauGiam?: number | null) {
  const goc = Number(giaGoc)
  const sau = Number(giaSauGiam)
  if (!goc || !Number.isFinite(sau) || sau >= goc) return 0
  return (1 - sau / goc) * 100
}

// Thẻ hiển thị một DẢI giá của nhiều biến thể, nên phải xét cả hai đầu. Trước đây chỉ so đầu min:
// sản phẩm có biến thể rẻ không giảm và biến thể đắt đang giảm 40% thì bị coi như không khuyến mãi.
const hasDiscount = computed(
  () =>
    mucGiam(props.product.minGiaBan, props.product.minGiaBanSauGiam) > 0 ||
    mucGiam(props.product.maxGiaBan, props.product.maxGiaBanSauGiam) > 0,
)

// Lấy mức giảm sâu nhất trong dải, giống cách các sàn ghi "giảm tới X%".
// Suy từ chính giá đang hiển thị chứ không lấy % của đợt giảm giá: sản phẩm nằm trong nhiều đợt
// cùng lúc thì giá là trung bình cộng của các đợt, nên % của riêng một đợt sẽ không khớp.
const discountPercent = computed(() => {
  const sauNhat = Math.max(
    mucGiam(props.product.minGiaBan, props.product.minGiaBanSauGiam),
    mucGiam(props.product.maxGiaBan, props.product.maxGiaBanSauGiam),
  )
  return sauNhat > 0 ? Math.round(sauNhat) : null
})
</script>

<template>
  <div class="pc-card" @click="emit('detail', product.id)">
    <!-- Image -->
    <div class="pc-image">
      <img
        :src="product.duongDanAnh || fallbackImg"
        :alt="product.tenSanPham"
        class="pc-img"
        loading="lazy"
      />

      <!-- Discount badge -->
      <div v-if="discountPercent" class="pc-discount-badge">
        -{{ discountPercent }}%
      </div>

      <!-- Custom badge (Mới / Bán chạy) -->
      <div v-if="product.badge" class="pc-badge">{{ product.badge }}</div>

      <!-- Hover overlay -->
      <div class="pc-overlay">
        <span class="pc-overlay-text">Xem chi tiết →</span>
      </div>
    </div>

    <!-- Info -->
    <div class="pc-info">
      <h3 class="pc-name">{{ product.tenSanPham }}</h3>

      <div class="pc-price-row">
        <template v-if="hasDiscount">
          <span class="pc-price-sale">
            {{ formatPrice(product.minGiaBanSauGiam!) }}
            <template v-if="product.minGiaBanSauGiam !== product.maxGiaBanSauGiam">
              – {{ formatPrice(product.maxGiaBanSauGiam!) }}
            </template>
          </span>
          <span class="pc-price-orig">
            {{ formatPrice(product.minGiaBan) }}
            <template v-if="product.minGiaBan !== product.maxGiaBan">
              – {{ formatPrice(product.maxGiaBan) }}
            </template>
          </span>
        </template>
        <template v-else>
          <span class="pc-price-sale">
            {{ formatPrice(product.minGiaBan) }}
            <template v-if="product.minGiaBan !== product.maxGiaBan">
              – {{ formatPrice(product.maxGiaBan) }}
            </template>
          </span>
        </template>
      </div>

      <div class="pc-footer">
        <span v-if="product.tongDaBan !== undefined" class="pc-sold">
          {{ formatSold(product.tongDaBan) }} đã bán
        </span>
        <span
          v-if="product.soLuong !== undefined"
          class="pc-stock"
          :class="product.soLuong > 0 ? 'in' : 'out'"
        >
          {{ product.soLuong > 0 ? 'Còn hàng' : 'Hết hàng' }}
        </span>
      </div>
    </div>

    <!-- Bottom accent line slides in on hover -->
    <div class="pc-accent"></div>
  </div>
</template>

<style scoped>
.pc-card {
  background: #fff;
  border-radius: 10px;
  overflow: hidden;
  cursor: pointer;
  display: flex;
  flex-direction: column;
  position: relative;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.07);
  transition: transform 0.28s ease, box-shadow 0.28s ease;
}

.pc-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 14px 32px rgba(0, 0, 0, 0.13);
}

/* ── Image ── */
.pc-image {
  position: relative;
  width: 100%;
  aspect-ratio: 3/4;
  background: #f5ecd9;
  overflow: hidden;
}

.pc-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.45s ease;
}

.pc-card:hover .pc-img {
  transform: scale(1.07);
}

/* ── Badges ── */
.pc-discount-badge {
  position: absolute;
  top: 10px;
  left: 10px;
  background: #e53e3e;
  color: #fff;
  font-size: 12px;
  font-weight: 700;
  padding: 3px 8px;
  border-radius: 4px;
  z-index: 2;
  letter-spacing: 0.2px;
}

.pc-badge {
  position: absolute;
  top: 10px;
  right: 10px;
  background: #A88148;
  color: #fff;
  font-size: 11px;
  font-weight: 700;
  padding: 3px 9px;
  border-radius: 4px;
  z-index: 2;
  letter-spacing: 0.4px;
}

/* ── Hover overlay ── */
.pc-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.22);
  display: flex;
  align-items: flex-end;
  justify-content: center;
  padding-bottom: 18px;
  opacity: 0;
  transition: opacity 0.28s ease;
}

.pc-card:hover .pc-overlay {
  opacity: 1;
}

.pc-overlay-text {
  color: #fff;
  font-size: 13px;
  font-weight: 600;
  background: rgba(168, 129, 72, 0.88);
  padding: 7px 18px;
  border-radius: 20px;
  transform: translateY(8px);
  transition: transform 0.28s ease;
  letter-spacing: 0.3px;
}

.pc-card:hover .pc-overlay-text {
  transform: translateY(0);
}

/* ── Info ── */
.pc-info {
  padding: 12px 13px 10px;
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.pc-name {
  font-size: 14px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.45;
  min-height: 40px;
}

.pc-price-row {
  display: flex;
  align-items: baseline;
  gap: 7px;
  flex-wrap: wrap;
}

.pc-price-sale {
  font-size: 15px;
  font-weight: 800;
  color: #A88148;
}

.pc-price-orig {
  font-size: 12px;
  color: #bbb;
  text-decoration: line-through;
}

.pc-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 2px;
}

.pc-sold {
  font-size: 11px;
  color: #888;
}

.pc-stock {
  font-size: 11px;
  font-weight: 600;
  padding: 2px 7px;
  border-radius: 3px;
}

.pc-stock.in {
  color: #059669;
  background: #d1fae5;
}

.pc-stock.out {
  color: #dc2626;
  background: #fee2e2;
}

/* ── Bottom accent ── */
.pc-accent {
  height: 3px;
  background: linear-gradient(90deg, #A88148, #d4a96a);
  transform: scaleX(0);
  transform-origin: left;
  transition: transform 0.32s ease;
}

.pc-card:hover .pc-accent {
  transform: scaleX(1);
}
</style>
