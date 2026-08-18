<script setup lang="ts">
import { computed, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useCartStore } from '@/store/customer/useCart'
import { useCustomerAuthStore } from '@/store/customerAuth'
import CustomerLayout from '@/components/customer/CustomerLayout.vue'
import { NButton, NEmpty, NInputNumber, NIcon, NCheckbox } from 'naive-ui'
import { TrashOutline, ChevronForwardOutline, ArrowBackOutline, AlertCircleOutline } from '@vicons/ionicons5'
import { getChiTietSanPham } from '@/service/api/customer/sanpham'
import { getPendingCheckoutPublic } from '@/service/api/customer/traCuuDonHang'
import request from '@/service/request'

const router = useRouter()
const cartStore = useCartStore()
const authStore = useCustomerAuthStore()

const pendingOrderId = ref<string | null>(null)
const pendingOrderCode = ref<string>('')

onMounted(async () => {
  if (authStore.isLogin) {
    try {
      const res = await request({
        url: '/api/v1/customer/hoa-don/pending-checkout',
        method: 'GET',
      })
      const data = (res as any).data?.data
      if (data?.id) {
        pendingOrderId.value = data.id
        pendingOrderCode.value = data.maHoaDon
      }
    } catch { /* silent */ }
  } else {
    // Guest: check localStorage for pending order
    try {
      const raw = localStorage.getItem('pending_checkout')
      if (raw) {
        const parsed = JSON.parse(raw)
        if (parsed?.id) {
          const data = await getPendingCheckoutPublic(parsed.id)
          if (data?.id) {
            pendingOrderId.value = data.id
            pendingOrderCode.value = data.maHoaDon
          }
        }
      }
    } catch { /* silent */ }
  }
})

const items = computed(() => cartStore.items)
const totalItemsCount = computed(() => cartStore.totalItemsCount)
const totalPriceBeforeDiscount = computed(() => cartStore.totalPriceBeforeDiscount)
const totalPriceAfterDiscount = computed(() => cartStore.totalPriceAfterDiscount)
const totalDiscountAmount = computed(() => cartStore.totalDiscountAmount)

const selectedIds = ref<string[]>(items.value.map(i => i.variantId))

watch(items, (val) => {
  selectedIds.value = selectedIds.value.filter(id => val.some(i => i.variantId === id))
  if (selectedIds.value.length === 0 && val.length > 0) {
    selectedIds.value = val.map(i => i.variantId)
  }
}, { deep: true })

const allSelected = computed(() =>
  items.value.length > 0 && selectedIds.value.length === items.value.length
)

const someSelected = computed(() =>
  selectedIds.value.length > 0 && selectedIds.value.length < items.value.length
)

const selectedItemsForCheckout = computed(() =>
  items.value.filter(i => selectedIds.value.includes(i.variantId))
)

const selectedTotalBeforeDiscount = computed(() =>
  selectedItemsForCheckout.value.reduce((sum, item) => sum + item.giaBan * item.soLuong, 0)
)

const selectedTotalAfterDiscount = computed(() =>
  selectedItemsForCheckout.value.reduce((sum, item) => {
    const p = item.giaSauGiam !== null && item.giaSauGiam !== undefined ? item.giaSauGiam : item.giaBan
    return sum + p * item.soLuong
  }, 0)
)

const selectedDiscountAmount = computed(() =>
  selectedTotalBeforeDiscount.value - selectedTotalAfterDiscount.value
)

function toggleSelectAll() {
  if (allSelected.value) {
    selectedIds.value = []
  } else {
    selectedIds.value = items.value.map(i => i.variantId)
  }
}

function toggleSelect(variantId: string) {
  const idx = selectedIds.value.indexOf(variantId)
  if (idx >= 0) {
    selectedIds.value = selectedIds.value.filter(id => id !== variantId)
  } else {
    selectedIds.value = [...selectedIds.value, variantId]
  }
}

// variantId → true means price has changed since add-to-cart
const priceChangedIds = ref<Set<string>>(new Set())
// variantId → quantity that was in the cart before it got auto-clamped to live stock
const qtyAdjustedFrom = ref<Map<string, number>>(new Map())

onMounted(async () => {
  const sanPhamIds = [...new Set(
    cartStore.items
      .filter(i => i.sanPhamId)
      .map(i => i.sanPhamId)
  )]
  await Promise.allSettled(sanPhamIds.map(async (pid) => {
    try {
      const detail = await getChiTietSanPham(pid)
      cartStore.items
        .filter(i => i.sanPhamId === pid)
        .forEach(cartItem => {
          const fresh = detail.bienTheList?.find(v => v.id === cartItem.variantId)
          if (!fresh) return
          // Update stock
          cartItem.stock = fresh.soLuong
          // If the quantity already in the cart no longer fits the live stock, clamp it
          // down and remember the original value so we can show a clear warning below.
          if (cartItem.soLuong > fresh.soLuong) {
            qtyAdjustedFrom.value = new Map(qtyAdjustedFrom.value).set(cartItem.variantId, cartItem.soLuong)
            cartItem.soLuong = Math.max(1, fresh.soLuong)
            if (fresh.soLuong <= 0) {
              // Out of stock entirely — can't be checked out, drop it from the selection.
              selectedIds.value = selectedIds.value.filter(id => id !== cartItem.variantId)
            }
          }
          // Detect price change vs snapshot at add-to-cart
          const snapshotGia = cartItem.giaBanKhiThem ?? cartItem.giaBan
          const snapshotSauGiam = cartItem.giaSauGiamKhiThem !== undefined
            ? cartItem.giaSauGiamKhiThem
            : cartItem.giaSauGiam
          const changed =
            fresh.giaBan !== snapshotGia ||
            fresh.giaBanSauGiam !== snapshotSauGiam
          if (changed) {
            priceChangedIds.value = new Set([...priceChangedIds.value, cartItem.variantId])
            // Update current price in cart to fresh price
            cartItem.giaBan = fresh.giaBan
            cartItem.giaSauGiam = fresh.giaBanSauGiam
          }
        })
    } catch (_) { /* network fail — silently skip */ }
  }))
})

function formatPrice(val: number) {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val)
}

function handleQuantityChange(variantId: string, val: number | null) {
  if (val !== null) {
    cartStore.updateQuantity(variantId, val)
  }
}

function handleRemoveItem(variantId: string) {
  cartStore.removeItem(variantId)
}

function goToProducts() {
  router.push('/customer/products')
}

function goToCheckout() {
  if (selectedIds.value.length === 0) {
    window.$message?.warning('Vui lòng chọn ít nhất 1 sản phẩm để thanh toán')
    return
  }
  const outOfStockSelected = items.value.some(
    i => selectedIds.value.includes(i.variantId) && i.stock <= 0
  )
  if (outOfStockSelected) {
    window.$message?.warning('Có sản phẩm đã hết hàng trong lựa chọn của bạn, vui lòng bỏ chọn trước khi thanh toán')
    return
  }
  cartStore.selectedCheckoutIds = selectedIds.value
  router.push('/customer/checkout')
}
</script>

<template>
  <CustomerLayout>
    <div class="cart-container">
      <div class="cart-header-title">
        <h1>Giỏ hàng của bạn</h1>
        <p v-if="items.length > 0">Có {{ totalItemsCount }} sản phẩm trong giỏ hàng</p>
      </div>

      <div v-if="pendingOrderId" class="pending-checkout-banner">
        <NIcon :component="AlertCircleOutline" :size="22" style="flex-shrink:0;color:#A98248" />
        <div class="banner-text">
          <span>Bạn có đơn hàng <strong>{{ pendingOrderCode }}</strong> đang chờ thanh toán.</span>
        </div>
        <NButton size="small" color="#A98248" @click="router.push(`/customer/checkout?retryOrderId=${pendingOrderId}`)">
          Thanh toán ngay
        </NButton>
      </div>

      <div v-if="items.length === 0" class="empty-cart-state">
        <NEmpty description="Giỏ hàng của bạn đang trống">
          <template #extra>
            <NButton class="btn-primary" size="large" @click="goToProducts">
              <template #icon>
                <NIcon><ArrowBackOutline /></NIcon>
              </template>
              Mua sắm ngay
            </NButton>
          </template>
        </NEmpty>
      </div>

      <div v-else class="cart-layout">
        <!-- Left: Cart Items List -->
        <div class="cart-items-section">
          <div class="cart-select-all">
            <NCheckbox :checked="allSelected" :indeterminate="someSelected" @update:checked="toggleSelectAll">
              Chọn tất cả ({{ items.length }} sản phẩm)
            </NCheckbox>
          </div>
          <div v-for="item in items" :key="item.variantId" class="cart-item-card" :class="{ 'item-dimmed': !selectedIds.includes(item.variantId), 'item-outofstock': item.stock <= 0 }">
            <NCheckbox
              :checked="selectedIds.includes(item.variantId)"
              :disabled="item.stock <= 0"
              @update:checked="toggleSelect(item.variantId)"
              class="item-checkbox"
            />
            <div class="item-image">
              <img :src="item.image || 'https://placehold.co/120x150'" :alt="item.productName" />
            </div>

            <div class="item-details">
              <h3 class="product-name" @click="router.push(`/customer/products/${item.variantId}`)">
                {{ item.productName }}
              </h3>

              <div class="product-specs">
                <span class="spec-badge">Màu: {{ item.mauSac }}</span>
                <span class="spec-badge">Size: {{ item.kichCo }}</span>
                <span class="spec-badge stock-badge">Kho: {{ item.stock }}</span>
              </div>

              <div v-if="priceChangedIds.has(item.variantId)" class="price-changed-notice">
                <NIcon :component="AlertCircleOutline" :size="14" style="flex-shrink:0" />
                <span>
                  Giá đã thay đổi từ
                  <s>{{ formatPrice(item.giaBanKhiThem ?? item.giaBan) }}</s>
                  sang {{ formatPrice(item.giaSauGiam !== null ? item.giaSauGiam : item.giaBan) }}
                </span>
              </div>

              <div v-if="item.stock <= 0" class="qty-changed-notice out-of-stock">
                <NIcon :component="AlertCircleOutline" :size="14" style="flex-shrink:0" />
                <span>Sản phẩm này đã hết hàng. Vui lòng xóa khỏi giỏ hoặc quay lại sau.</span>
              </div>
              <div v-else-if="qtyAdjustedFrom.has(item.variantId)" class="qty-changed-notice">
                <NIcon :component="AlertCircleOutline" :size="14" style="flex-shrink:0" />
                <span>
                  Kho chỉ còn {{ item.stock }} sản phẩm, số lượng đã được tự động điều chỉnh từ
                  <s>{{ qtyAdjustedFrom.get(item.variantId) }}</s>
                  xuống còn {{ item.soLuong }}.
                </span>
              </div>

              <div class="item-price-quantity">
                <div class="price-box">
                  <template v-if="item.giaSauGiam !== null && item.giaSauGiam < item.giaBan">
                    <span class="price-current">{{ formatPrice(item.giaSauGiam) }}</span>
                    <span class="price-old">{{ formatPrice(item.giaBan) }}</span>
                  </template>
                  <template v-else>
                    <span class="price-current">{{ formatPrice(item.giaBan) }}</span>
                  </template>
                </div>

                <div v-if="item.stock > 0" class="qty-selector">
                  <NInputNumber
                    v-model:value="item.soLuong"
                    :min="1"
                    :max="item.stock"
                    size="small"
                    style="width: 100px;"
                    @update:value="(val) => handleQuantityChange(item.variantId, val)"
                  />
                </div>
              </div>
            </div>

            <div class="item-actions">
              <div class="subtotal-item">
                Thành tiền: <b>{{ formatPrice((item.giaSauGiam !== null ? item.giaSauGiam : item.giaBan) * item.soLuong) }}</b>
              </div>
              <NButton circle type="error" ghost size="small" @click="handleRemoveItem(item.variantId)">
                <template #icon>
                  <NIcon><TrashOutline /></NIcon>
                </template>
              </NButton>
            </div>
          </div>

          <div class="cart-back-btn">
            <NButton text @click="goToProducts">
              <template #icon>
                <NIcon><ArrowBackOutline /></NIcon>
              </template>
              Tiếp tục mua sắm
            </NButton>
          </div>
        </div>

        <!-- Right: Summary Panel -->
        <div class="cart-summary-section">
          <div class="summary-card">
            <h2>TÓM TẮT ĐƠN HÀNG</h2>
            <hr class="divider" />
            
            <div class="summary-row">
              <span>Giá tạm tính ({{ selectedItemsForCheckout.length }} sp):</span>
              <span>{{ formatPrice(selectedTotalBeforeDiscount) }}</span>
            </div>
            
            <div v-if="selectedDiscountAmount > 0" class="summary-row discount-row">
              <span>Tiết kiệm giảm giá:</span>
              <span>-{{ formatPrice(selectedDiscountAmount) }}</span>
            </div>

            <div class="summary-row shipping-notice">
              <span>Phí vận chuyển:</span>
              <span class="ship-badge">Tính ở bước tiếp theo</span>
            </div>

            <hr class="divider" />

            <div class="summary-row total-row">
              <span>Tổng thanh toán:</span>
              <span class="total-price">{{ formatPrice(selectedTotalAfterDiscount) }}</span>
            </div>

            <NButton class="btn-checkout" size="large" expand @click="goToCheckout">
              Thực hiện thanh toán
              <template #icon>
                <NIcon><ChevronForwardOutline /></NIcon>
              </template>
            </NButton>
          </div>
        </div>
      </div>
    </div>
  </CustomerLayout>
</template>

<style scoped>
.cart-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 20px;
  min-height: 80vh;
  font-family: 'Outfit', 'Inter', sans-serif;
}

.pending-checkout-banner {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 16px 20px;
  background: #fdf5e6;
  border: 1px solid #e0c99a;
  border-radius: 12px;
  margin-bottom: 24px;
}

.banner-text {
  flex: 1;
  font-size: 14px;
  color: #5a4020;
}

.cart-header-title {
  margin-bottom: 30px;
  border-bottom: 2px solid #f0f0f0;
  padding-bottom: 15px;
}

.cart-header-title h1 {
  font-size: 28px;
  font-weight: 700;
  color: #1a1a1a;
  letter-spacing: 1px;
}

.cart-header-title p {
  color: #666;
  margin-top: 5px;
}

.empty-cart-state {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 80px 0;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.btn-primary {
  background-color: #A98248;
  color: #fff;
  border: none;
  font-weight: 600;
  transition: all 0.3s ease;
}

.btn-primary:hover {
  background-color: #8f6c38;
}

.cart-layout {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 30px;
}

@media (max-width: 900px) {
  .cart-layout {
    grid-template-columns: 1fr;
  }
}

.cart-items-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.cart-item-card {
  display: flex;
  background: #fff;
  border: 1px solid #eaeaea;
  border-radius: 12px;
  padding: 20px;
  gap: 20px;
  align-items: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.02);
  transition: all 0.3s ease;
}

.cart-item-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.06);
  border-color: #A98248;
}

.item-dimmed {
  opacity: 0.5;
}

.item-checkbox {
  flex-shrink: 0;
}

.cart-select-all {
  background: #fff;
  border: 1px solid #eaeaea;
  border-radius: 12px;
  padding: 12px 20px;
  font-size: 14px;
}

.item-image {
  flex-shrink: 0;
}

.item-image img {
  width: 100px;
  height: 125px;
  object-fit: cover;
  border-radius: 8px;
  border: 1px solid #f0f0f0;
}

.item-details {
  flex-grow: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.product-name {
  font-size: 18px;
  font-weight: 600;
  color: #1a1a1a;
  cursor: pointer;
  margin: 0;
  transition: color 0.2s ease;
}

.product-name:hover {
  color: #A98248;
}

.product-specs {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.spec-badge {
  background: #f5f5f5;
  color: #555;
  padding: 3px 8px;
  font-size: 12px;
  border-radius: 4px;
}

.stock-badge {
  background: #fdf6ec;
  color: #e6a23c;
}

.price-changed-notice {
  display: flex;
  align-items: flex-start;
  gap: 6px;
  background: #fffbe6;
  border: 1px solid #ffe58f;
  border-radius: 6px;
  padding: 6px 10px;
  font-size: 12px;
  color: #92610a;
  margin-top: 4px;
  line-height: 1.5;
}

.price-changed-notice s {
  color: #aaa;
}

.qty-changed-notice {
  display: flex;
  align-items: flex-start;
  gap: 6px;
  background: #fffbe6;
  border: 1px solid #ffe58f;
  border-radius: 6px;
  padding: 6px 10px;
  font-size: 12px;
  color: #92610a;
  margin-top: 4px;
  line-height: 1.5;
}

.qty-changed-notice s {
  color: #aaa;
}

.qty-changed-notice.out-of-stock {
  background: #fff1f0;
  border-color: #ffccc7;
  color: #cf1322;
}

.item-outofstock {
  opacity: 0.75;
}

.item-price-quantity {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-top: 5px;
}

.price-box {
  display: flex;
  align-items: baseline;
  gap: 10px;
}

.price-current {
  font-size: 16px;
  font-weight: 700;
  color: #A98248;
}

.price-old {
  font-size: 14px;
  color: #999;
  text-decoration: line-through;
}

.item-actions {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  justify-content: space-between;
  gap: 15px;
  min-width: 150px;
}

.subtotal-item {
  font-size: 14px;
  color: #555;
}

.subtotal-item b {
  color: #1a1a1a;
  font-size: 16px;
}

.cart-back-btn {
  margin-top: 10px;
}

.cart-summary-section {
  position: sticky;
  top: 100px;
  height: fit-content;
}

.summary-card {
  background: #fff;
  border: 1px solid #eaeaea;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.03);
}

.summary-card h2 {
  font-size: 20px;
  font-weight: 700;
  margin-top: 0;
  margin-bottom: 20px;
  color: #1a1a1a;
  letter-spacing: 0.5px;
}

.divider {
  border: 0;
  border-top: 1px solid #eaeaea;
  margin: 16px 0;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
  font-size: 15px;
  color: #666;
}

.discount-row {
  color: #27ae60;
  font-weight: 500;
}

.shipping-notice {
  font-style: italic;
  font-size: 13px;
}

.ship-badge {
  background: #f0f0f0;
  padding: 2px 6px;
  border-radius: 4px;
  color: #777;
  font-size: 12px;
}

.total-row {
  margin-top: 15px;
  font-size: 18px;
  font-weight: 700;
  color: #1a1a1a;
}

.total-price {
  font-size: 22px;
  color: #A98248;
}

.btn-checkout {
  width: 100%;
  margin-top: 20px;
  background-color: #A98248;
  color: #fff;
  border: none;
  font-weight: 700;
  letter-spacing: 0.5px;
  transition: all 0.3s ease;
}

.btn-checkout:hover {
  background-color: #8f6c38;
}
</style>
