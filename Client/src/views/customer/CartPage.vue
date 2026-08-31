<script setup lang="ts">
import { computed, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useCartStore, thayDoiGia, dongIdCuaMuc, donGiaDong, giaNiemYetDong, type CartItem } from '@/store/customer/useCart'
import { useCustomerAuthStore } from '@/store/customerAuth'
import CustomerLayout from '@/components/customer/CustomerLayout.vue'
import { NButton, NEmpty, NInputNumber, NIcon, NCheckbox, NTooltip } from 'naive-ui'
import { TrashOutline, ChevronForwardOutline, ArrowBackOutline, AlertCircleOutline } from '@vicons/ionicons5'
import { getChiTietSanPham } from '@/service/api/customer/sanpham'
import { getVariantStock } from '@/service/api/customer/giohang'
import { getPendingCheckoutPublic } from '@/service/api/customer/traCuuDonHang'
import { luuVe } from '@/service/api/customer/traCuuVe'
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
          // Vé nằm ở sessionStorage nên mất khi khách mở lại trình duyệt; nạp lại từ
          // pending_checkout để banner "đơn chờ thanh toán" vẫn hiện được trong 5 phút chờ.
          luuVe(parsed.id, parsed.traCuuToken)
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

/**
 * Mở đơn đang chờ thanh toán ở màn chi tiết đơn hàng.
 *
 * <p>Trước đây đẩy sang `/checkout?retryOrderId=`, mà màn đó là biểu mẫu đặt đơn mới: vẫn bày ra
 * chọn COD / VNPay và chọn phiếu giảm giá trong khi đơn đã tạo xong, hai thứ đó không hề được áp
 * dụng nữa. Màn chi tiết đơn đã có sẵn nút "Thanh toán lại" đúng nghĩa nên dùng lại chỗ đó.
 */
function moDonDangCho() {
  if (!pendingOrderId.value) return
  router.push({
    path: `/customer/donhang/${pendingOrderId.value}`,
    query: authStore.isLogin ? {} : { public: '1' },
  })
}

const items = computed(() => cartStore.items)
const totalItemsCount = computed(() => cartStore.totalItemsCount)
const totalPriceBeforeDiscount = computed(() => cartStore.totalPriceBeforeDiscount)
const totalPriceAfterDiscount = computed(() => cartStore.totalPriceAfterDiscount)
const totalDiscountAmount = computed(() => cartStore.totalDiscountAmount)

const selectedIds = ref<string[]>(items.value.map(i => dongIdCuaMuc(i)))

watch(items, (val) => {
  selectedIds.value = selectedIds.value.filter(id => val.some(i => dongIdCuaMuc(i) === id))
  if (selectedIds.value.length === 0 && val.length > 0) {
    selectedIds.value = val.map(i => dongIdCuaMuc(i))
  }
}, { deep: true })

const allSelected = computed(() =>
  items.value.length > 0 && selectedIds.value.length === items.value.length
)

const someSelected = computed(() =>
  selectedIds.value.length > 0 && selectedIds.value.length < items.value.length
)

const selectedItemsForCheckout = computed(() =>
  items.value.filter(i => selectedIds.value.includes(dongIdCuaMuc(i)))
)

// Tổng tiền của các dòng đang chọn, tính theo giá đã chốt lúc thêm vào giỏ
const selectedTotalBeforeDiscount = computed(() =>
  selectedItemsForCheckout.value.reduce((sum, item) => sum + giaNiemYetDong(item) * item.soLuong, 0)
)

const selectedTotalAfterDiscount = computed(() =>
  selectedItemsForCheckout.value.reduce((sum, item) => sum + donGiaDong(item) * item.soLuong, 0)
)

const selectedDiscountAmount = computed(() =>
  selectedTotalBeforeDiscount.value - selectedTotalAfterDiscount.value
)

function toggleSelectAll() {
  if (allSelected.value) {
    selectedIds.value = []
  } else {
    selectedIds.value = items.value.map(i => dongIdCuaMuc(i))
  }
}

function toggleSelect(dongId: string) {
  const idx = selectedIds.value.indexOf(dongId)
  if (idx >= 0) {
    selectedIds.value = selectedIds.value.filter(id => id !== dongId)
  } else {
    selectedIds.value = [...selectedIds.value, dongId]
  }
}

/** Dòng đang hỏi lại server, dùng để hiện spinner trên ô số lượng. */
const dongDangLamMoi = ref<string | null>(null)

// variantId → quantity that was in the cart before it got auto-clamped to live stock
const qtyAdjustedFrom = ref<Map<string, number>>(new Map())

// Tính sẵn một lần cho mỗi biến thể để template khỏi gọi lặp lại
const thayDoiGiaTheoBienThe = computed(
  () => new Map(cartStore.items.map((i: any) => [dongIdCuaMuc(i), thayDoiGia(i)]))
)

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
            qtyAdjustedFrom.value = new Map(qtyAdjustedFrom.value).set(dongIdCuaMuc(cartItem), cartItem.soLuong)
            cartItem.soLuong = Math.max(1, fresh.soLuong)
            if (fresh.soLuong <= 0) {
              // Out of stock entirely — can't be checked out, drop it from the selection.
              selectedIds.value = selectedIds.value.filter(id => id !== dongIdCuaMuc(cartItem))
            }
          }
          // Đồng bộ giá mới nhất từ server; việc so sánh với giá lúc thêm giỏ
          // để cảnh báo do thayDoiGia() lo, không cần đánh dấu riêng ở đây.
          cartItem.giaBan = fresh.giaBan
          cartItem.giaSauGiam = fresh.giaBanSauGiam
        })
    } catch (_) { /* network fail — silently skip */ }
  }))
})

/**
 * Phần trăm giảm của đợt giảm giá đang áp cho dòng hàng, làm tròn như badge bên bán tại quầy.
 * Trả về 0 khi không có giảm giá để template khỏi hiện badge.
 */
function phanTramGiam(item: any) {
  const niemYet = giaNiemYetDong(item)
  const donGia = donGiaDong(item)
  if (!niemYet || donGia >= niemYet) return 0
  return Math.round((1 - donGia / niemYet) * 100)
}

/** Dòng hàng đang giữ mức giá cũ, không cho tăng thêm số lượng ở mức giá đó. */
function giaDaDoi(item: any) {
  return thayDoiGiaTheoBienThe.value.get(dongIdCuaMuc(item)) != null
}

function giaDaTang(item: any) {
  const td = thayDoiGiaTheoBienThe.value.get(dongIdCuaMuc(item))
  return !!td && td.giaMoi > td.giaCu
}

/**
 * Hỏi lại server giá và tồn kho mới nhất của đúng một biến thể, rồi ghi vào dòng giỏ hàng.
 *
 * Trước đây giá chỉ được đồng bộ một lần lúc mở trang, nên admin đổi giá xong khách phải F5 mới
 * thấy. Giờ mỗi lần bấm tăng số lượng đều hỏi lại, giống cách màn bán tại quầy luôn làm việc trên
 * số liệu mới.
 */
async function lamMoiDong(item: any) {
  try {
    const fresh = await getVariantStock(item.variantId)
    item.stock = fresh.soLuong
    item.giaBan = fresh.giaBan
    item.giaSauGiam = fresh.giaBanSauGiam
  } catch {
    // Mất mạng thì giữ nguyên số cũ; lúc bấm đặt hàng vẫn còn lớp kiểm tra lại ở server
  }
}

function formatPrice(val: number) {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val)
}

function xacNhan(noiDung: string): Promise<boolean> {
  return new Promise((resolve) => {
    window.$dialog?.warning({
      title: 'Xoá khỏi giỏ hàng',
      content: noiDung,
      positiveText: 'Xoá',
      negativeText: 'Giữ lại',
      onPositiveClick: () => resolve(true),
      onNegativeClick: () => resolve(false),
      onClose: () => resolve(false),
    })
  })
}

async function handleQuantityChange(dongId: string, val: number | null) {
  if (val === null) return
  const item = cartStore.items.find((i: any) => dongIdCuaMuc(i) === dongId)
  if (!item) return

  // Tăng số lượng thì hỏi lại server trước: giá hoặc tồn kho có thể đã đổi kể từ lúc mở trang.
  // Nạp xong mới xét, nên nút + tự khoá lại ngay mà khách không phải tải lại trang.
  if (val > item.soLuong) {
    dongDangLamMoi.value = dongId
    try {
      await lamMoiDong(item)
    } finally {
      dongDangLamMoi.value = null
    }

    if (val > item.stock) {
      window.$message?.warning(
        item.stock > 0
          ? `Sản phẩm này chỉ còn ${item.stock} sản phẩm trong kho`
          : 'Sản phẩm này đã hết hàng',
      )
      return
    }
  }

  // Dòng đang giữ mức giá cũ: chỉ cho giảm hoặc xoá, không cho mua thêm ở mức giá đó nữa.
  // Muốn mua thêm thì thêm lại từ trang sản phẩm, khi đó sinh dòng mới theo giá hiện tại.
  if (giaDaDoi(item) && val > item.soLuong) {
    window.$message?.warning('Giá đã thay đổi không thể tăng số lượng')
    return
  }

  // Giảm hết số lượng nghĩa là bỏ sản phẩm khỏi giỏ, hỏi lại cho chắc
  if (val <= 0) {
    const dongY = await xacNhan(`Bỏ "${item.productName}" khỏi giỏ hàng?`)
    if (!dongY) return
    cartStore.removeItem(dongId)
    return
  }

  cartStore.updateQuantity(dongId, val)
}

async function handleRemoveItem(dongId: string) {
  const item = cartStore.items.find((i: any) => dongIdCuaMuc(i) === dongId)
  const dongY = await xacNhan(`Bỏ "${item?.productName ?? 'sản phẩm này'}" khỏi giỏ hàng?`)
  if (!dongY) return
  cartStore.removeItem(dongId)
}

function goToProducts() {
  router.push('/customer/products')
}

/**
 * Mở trang chi tiết của đúng sản phẩm trong dòng giỏ hàng.
 *
 * <p>Trước đây đẩy thẳng `variantId` vào đường dẫn — mà route `products/:id` cần id sản phẩm cha,
 * nên bấm vào là lạc sang trang báo không tìm thấy. Kèm `bienThe` để trang chi tiết chọn sẵn
 * đúng màu và size khách đã bỏ vào giỏ.
 */
function moChiTiet(item: CartItem) {
  if (!item.sanPhamId) return
  router.push(`/customer/products/${item.sanPhamId}?bienThe=${item.variantId}`)
}

function goToCheckout() {
  if (selectedIds.value.length === 0) {
    window.$message?.warning('Vui lòng chọn ít nhất 1 sản phẩm để thanh toán')
    return
  }
  const outOfStockSelected = items.value.some(
    i => selectedIds.value.includes(dongIdCuaMuc(i)) && i.stock <= 0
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
        <NButton size="small" color="#A98248" @click="moDonDangCho">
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
          <div v-for="item in items" :key="dongIdCuaMuc(item)" class="cart-item-card" :class="{ 'item-dimmed': !selectedIds.includes(dongIdCuaMuc(item)), 'item-outofstock': item.stock <= 0 }">
            <NCheckbox
              :checked="selectedIds.includes(dongIdCuaMuc(item))"
              :disabled="item.stock <= 0"
              @update:checked="toggleSelect(dongIdCuaMuc(item))"
              class="item-checkbox"
            />
            <div class="item-image" @click="moChiTiet(item)">
              <img :src="item.image || 'https://placehold.co/120x150'" :alt="item.productName" />
              <span v-if="phanTramGiam(item)" class="discount-badge">-{{ phanTramGiam(item) }}%</span>
            </div>

            <div class="item-details">
              <h3 class="product-name" @click="moChiTiet(item)">
                {{ item.productName }}
              </h3>

              <div class="product-specs">
                <span class="spec-badge">Màu: {{ item.mauSac }}</span>
                <span class="spec-badge">Size: {{ item.kichCo }}</span>
                <span class="spec-badge stock-badge">Kho: {{ item.stock }}</span>
              </div>

              <div v-if="thayDoiGiaTheoBienThe.get(dongIdCuaMuc(item))" class="price-changed-notice"
                :class="giaDaTang(item) ? 'price-up' : 'price-down'">
                <span class="price-change-label">
                  {{ giaDaTang(item) ? '▲ Giá đã tăng' : '▼ Giá đã giảm' }}
                </span>
                <span class="price-change-values">
                  {{ formatPrice(thayDoiGiaTheoBienThe.get(dongIdCuaMuc(item))!.giaCu) }}
                  <span class="arrow">→</span>
                  {{ formatPrice(thayDoiGiaTheoBienThe.get(dongIdCuaMuc(item))!.giaMoi) }}
                </span>
              </div>

              <div v-if="item.stock <= 0" class="qty-changed-notice out-of-stock">
                <NIcon :component="AlertCircleOutline" :size="14" style="flex-shrink:0" />
                <span>Sản phẩm này đã hết hàng. Vui lòng xóa khỏi giỏ hoặc quay lại sau.</span>
              </div>
              <div v-else-if="qtyAdjustedFrom.has(dongIdCuaMuc(item))" class="qty-changed-notice">
                <NIcon :component="AlertCircleOutline" :size="14" style="flex-shrink:0" />
                <span>
                  Kho chỉ còn {{ item.stock }} sản phẩm, số lượng đã được tự động điều chỉnh từ
                  <s>{{ qtyAdjustedFrom.get(dongIdCuaMuc(item)) }}</s>
                  xuống còn {{ item.soLuong }}.
                </span>
              </div>

              <div class="item-price-quantity">
                <div class="price-box">
                  <template v-if="phanTramGiam(item) > 0">
                    <span class="price-current">{{ formatPrice(donGiaDong(item)) }}</span>
                    <span class="price-old">{{ formatPrice(giaNiemYetDong(item)) }}</span>
                    <span class="price-discount-tag">-{{ phanTramGiam(item) }}%</span>
                  </template>
                  <template v-else>
                    <span class="price-current">{{ formatPrice(donGiaDong(item)) }}</span>
                  </template>
                </div>

                <div v-if="item.stock > 0" class="qty-selector">
                  <NTooltip trigger="hover" :disabled="!giaDaDoi(item)">
                    <template #trigger>
                      <div :style="giaDaDoi(item) ? 'cursor: not-allowed; display: inline-flex;' : 'display: inline-flex;'">
                        <NInputNumber
                          :value="item.soLuong"
                          :min="0"
                          :max="giaDaDoi(item) ? item.soLuong : item.stock"
                          :loading="dongDangLamMoi === dongIdCuaMuc(item)"
                          size="small"
                          style="width: 100px;"
                          @update:value="(val) => handleQuantityChange(dongIdCuaMuc(item), val)"
                        />
                      </div>
                    </template>
                    Giá đã thay đổi không thể tăng số lượng
                  </NTooltip>
                </div>
              </div>
            </div>

            <div class="item-actions">
              <div class="subtotal-item">
                Thành tiền: <b>{{ formatPrice(donGiaDong(item) * item.soLuong) }}</b>
              </div>
              <NButton circle type="error" ghost size="small" @click="handleRemoveItem(dongIdCuaMuc(item))">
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

.discount-badge {
  position: absolute;
  top: -6px;
  right: -6px;
  background: #ef4444;
  color: #fff;
  font-size: 10px;
  font-weight: 700;
  padding: 2px 5px;
  border-radius: 4px;
  line-height: 1.3;
  z-index: 1;
}

.price-discount-tag {
  font-size: 11px;
  font-weight: 700;
  color: #ef4444;
  background: #fee2e2;
  padding: 1px 5px;
  border-radius: 4px;
}

.item-image {
  cursor: pointer;
  position: relative;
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

.price-change-label {
  font-weight: 600;
}

.price-changed-notice.price-down .price-change-label {
  color: #dc2626;
}

.price-changed-notice.price-up .price-change-label {
  color: #16a34a;
}

.price-change-values {
  color: #1f2937;
}

.price-change-values .arrow {
  margin: 0 4px;
  color: #9ca3af;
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
