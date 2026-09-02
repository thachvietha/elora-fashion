<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  NButton,
  NIcon,
  NTag,
  NInputNumber,
  NSpin,
  NEmpty,
} from 'naive-ui'
import { ShoppingCart, CheckmarkOutline } from '@vicons/carbon'
import CustomerLayout from '@/components/customer/CustomerLayout.vue'
import ReviewSection from '@/components/customer/review/ReviewSection.vue'
import {
  getChiTietSanPham,
  type CustomerSanPhamDetailResponse,
  type SanPhamChiTietDto,
} from '@/service/api/customer/sanpham'
import { themVaoGioSauKhiDoiChieu } from '@/utils/gio-hang'
import { flyToCart } from '@/composables/useCartFly'

const route = useRoute()

/** Mã đơn hàng khách đi từ màn đơn sang; có mã này mới được viết đánh giá. */
const hoaDonIdDanhGia = computed(() => (route.query.hoaDonId as string) || undefined)
const router = useRouter()

const loading = ref(true)
const productDetail = ref<CustomerSanPhamDetailResponse | null>(null)

// Selection states
const themLoading = ref(false)
const selectedColorId = ref<string>('')
const selectedSizeId = ref<string>('')
const quantity = ref(1)
const activeImage = ref('')

// Load product details
async function loadProductDetail() {
  const id = route.params.id as string
  if (!id) {
    window.$message?.error('Sản phẩm không hợp lệ')
    router.push('/customer/products')
    return
  }
  loading.value = true
  try {
    const data = await getChiTietSanPham(id)
    if (data) {
      productDetail.value = data
      
      // Select first color and size if available
      if (data.bienTheList && data.bienTheList.length > 0) {
        // Đi từ giỏ hàng sang thì chọn sẵn đúng biến thể khách đã bỏ vào giỏ
        const bienTheChiDinh = route.query.bienThe as string
        const firstVariant =
          (bienTheChiDinh && data.bienTheList.find(v => v.id === bienTheChiDinh)) ||
          data.bienTheList.find(v => v.soLuong > 0) ||
          data.bienTheList[0]
        selectedColorId.value = firstVariant.mauSacId
        selectedSizeId.value = firstVariant.kichCoId

        // Set first image as active (prefer variant image)
        if (firstVariant.listHinhAnh && firstVariant.listHinhAnh.length > 0) {
          activeImage.value = firstVariant.listHinhAnh[0]
        }
      }

      // Set first image as active
      if (!activeImage.value && data.listHinhAnh && data.listHinhAnh.length > 0) {
        activeImage.value = data.listHinhAnh[0]
      } else if (!activeImage.value) {
        activeImage.value = 'https://images.unsplash.com/photo-1602810318660-d452a0497d65?w=600&h=600&fit=crop'
      }
    }
  } catch (error: any) {
    window.$message?.error(error.message || 'Lỗi khi tải chi tiết sản phẩm')
  } finally {
    loading.value = false
  }
}

// Get all unique colors
const uniqueColors = computed(() => {
  if (!productDetail.value || !productDetail.value.bienTheList) return []
  const map = new Map<string, { id: string; ten: string; hex: string }>()
  for (const item of productDetail.value.bienTheList) {
    if (!map.has(item.mauSacId)) {
      map.set(item.mauSacId, {
        id: item.mauSacId,
        ten: item.tenMauSac,
        hex: item.maMauHex,
      })
    }
  }
  return Array.from(map.values())
})

// Get sizes available for currently selected color
const sizesForSelectedColor = computed(() => {
  if (!productDetail.value || !productDetail.value.bienTheList) return []
  return productDetail.value.bienTheList
    .filter(item => item.mauSacId === selectedColorId.value)
    .map(item => ({
      id: item.kichCoId,
      ten: item.tenKichCo,
      soLuong: item.soLuong,
    }))
})

// Find current selected variant
const selectedVariant = computed<SanPhamChiTietDto | null>(() => {
  if (!productDetail.value || !productDetail.value.bienTheList) return null
  return productDetail.value.bienTheList.find(
    v => v.mauSacId === selectedColorId.value && v.kichCoId === selectedSizeId.value
  ) || null
})

// Images of the selected variant (fallback to product images)
const selectedImages = computed<string[]>(() => {
  if (selectedVariant.value?.listHinhAnh?.length) return selectedVariant.value.listHinhAnh
  return productDetail.value?.listHinhAnh || []
})

// Formatted prices
const displayPrices = computed(() => {
  if (selectedVariant.value) {
    return {
      giaBan: selectedVariant.value.giaBan,
      giaBanSauGiam: selectedVariant.value.giaBanSauGiam,
      giamGiaPercent: selectedVariant.value.giaBanSauGiam < selectedVariant.value.giaBan
        ? Math.round((1 - selectedVariant.value.giaBanSauGiam / selectedVariant.value.giaBan) * 100)
        : 0,
      soLuong: selectedVariant.value.soLuong,
    }
  }

  // Fallback: get min prices from all variants
  if (!productDetail.value || !productDetail.value.bienTheList || productDetail.value.bienTheList.length === 0) {
    return { giaBan: 0, giaBanSauGiam: 0, giamGiaPercent: 0, soLuong: 0 }
  }

  const list = productDetail.value.bienTheList
  const minGia = Math.min(...list.map(v => v.giaBan))
  const minGiaGiam = Math.min(...list.map(v => v.giaBanSauGiam))
  return {
    giaBan: minGia,
    giaBanSauGiam: minGiaGiam,
    giamGiaPercent: minGiaGiam < minGia ? Math.round((1 - minGiaGiam / minGia) * 100) : 0,
    soLuong: list.reduce((acc, v) => acc + v.soLuong, 0),
  }
})

// Max quantity input constraint
const maxQuantity = computed(() => {
  return selectedVariant.value ? selectedVariant.value.soLuong : 10
})

const isMaxQuantityReached = computed(() => {
  return !!selectedVariant.value && selectedVariant.value.soLuong > 0 && quantity.value >= selectedVariant.value.soLuong
})

function selectColor(colorId: string) {
  selectedColorId.value = colorId
  // Auto select first available size for this color
  const sizes = sizesForSelectedColor.value
  if (sizes.length > 0) {
    const availableSize = sizes.find(s => s.soLuong > 0) || sizes[0]
    selectedSizeId.value = availableSize.id
  }
}

function selectSize(sizeId: string) {
  selectedSizeId.value = sizeId
}

function formatPrice(price: number) {
  if (price === undefined || price === null) return '0đ'
  return price.toLocaleString('vi-VN') + 'đ'
}

function getValidQuantity() {
  if (!selectedVariant.value) return 1
  return Math.max(1, Math.min(Number(quantity.value) || 1, selectedVariant.value.soLuong))
}

watch(selectedVariant, (nv) => {
  quantity.value = 1
  if (nv?.listHinhAnh?.length) {
    activeImage.value = nv.listHinhAnh[0]
  } else if (productDetail.value?.listHinhAnh?.length) {
    activeImage.value = productDetail.value.listHinhAnh[0]
  }
})

async function handleAddToCart(e: MouseEvent) {
  if (!selectedVariant.value || !productDetail.value) {
    window.$message?.warning('Vui lòng chọn Màu sắc và Kích cỡ')
    return
  }
  if (productDetail.value.trangThai === 1) {
    window.$message?.error('Sản phẩm đã ngừng kinh doanh')
    return
  }
  if (selectedVariant.value.soLuong <= 0) {
    window.$message?.error('Biến thể này đã hết hàng')
    return
  }

  const cartItem = {
    variantId: selectedVariant.value.id,
    sanPhamId: productDetail.value.id,
    productName: productDetail.value.tenSanPham,
    maSanPhamChiTiet: selectedVariant.value.maSanPhamChiTiet,
    mauSac: selectedVariant.value.tenMauSac,
    kichCo: selectedVariant.value.tenKichCo,
    giaBan: selectedVariant.value.giaBan,
    giaSauGiam: selectedVariant.value.giaBanSauGiam,
    giaBanKhiThem: selectedVariant.value.giaBan,
    giaSauGiamKhiThem: selectedVariant.value.giaBanSauGiam,
    image: activeImage.value || 'https://placehold.co/120x150',
    stock: selectedVariant.value.soLuong,
  }

  themLoading.value = true
  try {
    const { daThem, moiNhat } = await themVaoGioSauKhiDoiChieu(cartItem, getValidQuantity())
    // Giá trên trang đã tải từ lúc mở, đồng bộ lại để khách không tiếp tục nhìn giá cũ
    if (moiNhat) capNhatGiaHienThi(moiNhat)
    if (daThem) flyToCart(e)
  } finally {
    themLoading.value = false
  }
}

/** Ghi giá và tồn kho vừa hỏi được vào biến thể đang xem. */
function capNhatGiaHienThi(moiNhat: { variantId: string; soLuong: number; giaBan: number; giaBanSauGiam: number }) {
  const bienThe = productDetail.value?.bienTheList?.find(v => v.id === moiNhat.variantId)
  if (!bienThe) return
  bienThe.giaBan = moiNhat.giaBan
  bienThe.giaBanSauGiam = moiNhat.giaBanSauGiam
  bienThe.soLuong = moiNhat.soLuong
}

function handleBuyNow() {
  if (!selectedVariant.value || !productDetail.value) {
    window.$message?.warning('Vui lòng chọn Màu sắc và Kích cỡ')
    return
  }
  if (productDetail.value.trangThai === 1) {
    window.$message?.error('Sản phẩm đã ngừng kinh doanh')
    return
  }
  if (selectedVariant.value.soLuong <= 0) {
    window.$message?.error('Biến thể này đã hết hàng')
    return
  }

  router.push({
    path: '/customer/checkout',
    state: {
      buyNow: {
        variantId: selectedVariant.value.id,
        productName: productDetail.value.tenSanPham,
        maSanPhamChiTiet: selectedVariant.value.maSanPhamChiTiet,
        mauSac: selectedVariant.value.tenMauSac,
        kichCo: selectedVariant.value.tenKichCo,
        giaBan: selectedVariant.value.giaBan,
        giaSauGiam: selectedVariant.value.giaBanSauGiam,
        image: activeImage.value || 'https://placehold.co/120x150',
        stock: selectedVariant.value.soLuong,
        soLuong: getValidQuantity(),
      }
    }
  })
}

onMounted(() => {
  loadProductDetail()
})
</script>

<template>
  <CustomerLayout>
    <div class="product-detail-container">
      <section style="display:none">
      </section>

      <!-- Main Content -->
      <div class="container main-content-wrapper">
        <NSpin :show="loading">
          <div v-if="productDetail" class="detail-grid">
            <!-- Left: Gallery -->
            <div class="gallery-wrapper">
              <div class="active-image-card">
                <img :src="activeImage" alt="Active Image" class="active-img" />
              </div>
              <div class="thumbnails-row" v-if="selectedImages.length > 0">
                <div
                  v-for="(img, idx) in selectedImages"
                  :key="idx"
                  class="thumbnail-card"
                  :class="{ active: activeImage === img }"
                  @click="activeImage = img"
                >
                  <img :src="img" alt="Thumbnail" />
                </div>
              </div>
            </div>

            <!-- Right: Product Info & Config -->
            <div class="info-wrapper">
              <span class="brand-tag" v-if="productDetail.tenThuongHieu">
                {{ productDetail.tenThuongHieu }}
              </span>
              <h1 class="product-title">{{ productDetail.tenSanPham }}</h1>
              <p class="product-code">Mã sản phẩm: <strong>{{ productDetail.maSanPham }}</strong></p>

              <!-- Price section -->
              <div class="price-section">
                <div class="price-row" v-if="displayPrices.giamGiaPercent > 0">
                  <span class="promo-price">{{ formatPrice(displayPrices.giaBanSauGiam) }}</span>
                  <span class="old-price">{{ formatPrice(displayPrices.giaBan) }}</span>
                  <NTag type="error" size="medium" round class="promo-tag">
                    -{{ displayPrices.giamGiaPercent }}%
                  </NTag>
                </div>
                <div class="price-row" v-else>
                  <span class="promo-price">{{ formatPrice(displayPrices.giaBan) }}</span>
                </div>
              </div>

              <!-- Color Picker -->
              <div class="config-group" v-if="uniqueColors.length > 0">
                <span class="config-label">Màu sắc</span>
                <div class="color-options-row">
                  <button
                    v-for="color in uniqueColors"
                    :key="color.id"
                    class="color-btn"
                    :class="{ active: selectedColorId === color.id }"
                    @click="selectColor(color.id)"
                  >
                    <div class="color-dot" :style="{ background: color.hex || '#ccc' }" />
                    <span>{{ color.ten }}</span>
                    <NIcon v-if="selectedColorId === color.id" :component="CheckmarkOutline" class="check-icon" />
                  </button>
                </div>
              </div>

              <!-- Size Picker -->
              <div class="config-group" v-if="sizesForSelectedColor.length > 0">
                <span class="config-label">Kích cỡ</span>
                <div class="size-options-row">
                  <button
                    v-for="size in sizesForSelectedColor"
                    :key="size.id"
                    class="size-btn"
                    :class="{
                      active: selectedSizeId === size.id,
                      'out-of-stock': size.soLuong <= 0
                    }"
                    @click="size.soLuong > 0 && selectSize(size.id)"
                  >
                    <span>{{ size.ten }}</span>
                    <small class="stock-badge" v-if="size.soLuong <= 0">(Hết)</small>
                  </button>
                </div>
              </div>

              <!-- Product Status -->
              <div v-if="productDetail.trangThai === 1" class="stock-info">
                <span class="out-stock">Sản phẩm đã ngừng kinh doanh</span>
              </div>
              <!-- Stock Availability -->
              <div v-else class="stock-info">
                Tình trạng:
                <span v-if="selectedVariant && selectedVariant.soLuong > 0" class="in-stock">
                  Còn hàng ({{ selectedVariant.soLuong }} sản phẩm)
                </span>
                <span v-else-if="selectedVariant && selectedVariant.soLuong <= 0" class="out-stock">
                  Hết hàng
                </span>
                <span v-else class="in-stock">
                  Có sẵn hàng
                </span>
              </div>

              <!-- Quantity Selector -->
              <div class="quantity-section">
                <span class="config-label">Số lượng</span>
                <div class="quantity-input-row">
                  <NInputNumber
                    v-model:value="quantity"
                    :min="1"
                    :max="maxQuantity"
                    size="large"
                    style="width: 140px;"
                  />
                  <span v-if="isMaxQuantityReached" class="max-qty-stock">{{ selectedVariant?.soLuong }} sản phẩm có sẵn</span>
                </div>
                <div v-if="isMaxQuantityReached" class="max-qty-warning">
                  <p>Bạn đã đạt số lượng tối đa có thể mua cho sản phẩm này</p>
                </div>
              </div>

              <!-- CTA Buttons -->
              <div class="action-buttons-row">
                <NButton
                  type="primary"
                  ghost
                  size="large"
                  class="cart-btn"
                  :loading="themLoading"
                  :disabled="productDetail.trangThai === 1 || themLoading"
                  @click="(e) => handleAddToCart(e)"
                >
                  <template #icon>
                    <NIcon :component="ShoppingCart" />
                  </template>
                  Thêm vào giỏ hàng
                </NButton>

                <NButton
                  type="primary"
                  size="large"
                  class="buy-btn"
                  :disabled="productDetail.trangThai === 1"
                  @click="handleBuyNow"
                >
                  Mua ngay
                </NButton>
              </div>

              <!-- Accordion / Metadata Tabs -->
              <div class="specification-panel">
                <h3 class="spec-heading">Thông số sản phẩm</h3>
                <div class="specs-grid">
                  <div class="spec-item" v-if="productDetail.tenChatLieu">
                    <span class="spec-label">Chất liệu:</span>
                    <span class="spec-val">{{ productDetail.tenChatLieu }}</span>
                  </div>
                  <div class="spec-item" v-if="productDetail.tenXuatXu">
                    <span class="spec-label">Xuất xứ:</span>
                    <span class="spec-val">{{ productDetail.tenXuatXu }}</span>
                  </div>
                  <div class="spec-item" v-if="productDetail.tenCoAo">
                    <span class="spec-label">Cổ áo:</span>
                    <span class="spec-val">{{ productDetail.tenCoAo }}</span>
                  </div>
                  <div class="spec-item" v-if="productDetail.tenTayAo">
                    <span class="spec-label">Tay áo:</span>
                    <span class="spec-val">{{ productDetail.tenTayAo }}</span>
                  </div>
                </div>

                <h3 class="spec-heading" style="margin-top: 24px;">Mô tả sản phẩm</h3>
                <p class="product-description">
                  {{ productDetail.moTa || 'Không có mô tả chi tiết cho sản phẩm này.' }}
                </p>
              </div>
            </div>
          </div>

          <!-- Review Section -->
          <div v-if="productDetail" class="review-section-container">
            <ReviewSection :san-pham-id="productDetail.id" :hoa-don-id="hoaDonIdDanhGia" />
          </div>

          <!-- Empty State -->
          <div v-else-if="!loading" class="empty-detail">
            <NEmpty description="Không tìm thấy chi tiết sản phẩm">
              <template #extra>
                <NButton size="medium" @click="router.push('/customer/products')">
                  Quay lại danh sách sản phẩm
                </NButton>
              </template>
            </NEmpty>
          </div>
        </NSpin>
      </div>
    </div>
  </CustomerLayout>
</template>

<style scoped>
.product-detail-container {
  background: #fcfbfa;
  min-height: 100vh;
  padding-bottom: 80px;
}

.breadcrumb-section {
  background: white;
  padding: 16px 0;
  border-bottom: 1px solid #f0edf0;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 16px;
}

.breadcrumb {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
}

.breadcrumb-item {
  color: #888;
  cursor: pointer;
  transition: color 0.2s;
}

.breadcrumb-item:hover {
  color: #A88148;
}

.breadcrumb-item.active {
  color: #A88148;
  font-weight: 600;
}

.separator {
  color: #ccc;
}

.main-content-wrapper {
  margin-top: 32px;
}

.detail-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 48px;
}

/* Left side gallery */
.gallery-wrapper {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.active-image-card {
  width: 100%;
  aspect-ratio: 1;
  background: white;
  border: 1px solid #eae6df;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.02);
}

.active-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.active-img:hover {
  transform: scale(1.05);
}

.thumbnails-row {
  display: flex;
  gap: 12px;
  overflow-x: auto;
  padding-bottom: 8px;
}

.thumbnail-card {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  border: 2px solid #eae6df;
  overflow: hidden;
  cursor: pointer;
  flex-shrink: 0;
  transition: all 0.2s;
}

.thumbnail-card img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.thumbnail-card.active,
.thumbnail-card:hover {
  border-color: #A88148;
  transform: scale(1.03);
}

/* Right side info */
.info-wrapper {
  display: flex;
  flex-direction: column;
}

.brand-tag {
  align-self: flex-start;
  background: #f5ecd9;
  color: #A88148;
  font-weight: 700;
  font-size: 12px;
  text-transform: uppercase;
  letter-spacing: 1px;
  padding: 4px 12px;
  border-radius: 4px;
  margin-bottom: 12px;
}

.product-title {
  font-size: 28px;
  font-weight: 800;
  color: #1a1a1a;
  margin: 0 0 6px 0;
  line-height: 1.2;
}

.product-code {
  color: #666;
  font-size: 14px;
  margin-bottom: 24px;
}

.price-section {
  background: #fbf9f6;
  border-left: 4px solid #A88148;
  padding: 16px 20px;
  border-radius: 0 8px 8px 0;
  margin-bottom: 24px;
}

.price-row {
  display: flex;
  align-items: baseline;
  gap: 16px;
}

.promo-price {
  font-size: 32px;
  font-weight: 900;
  color: #A88148;
}

.old-price {
  font-size: 18px;
  color: #aaa;
  text-decoration: line-through;
}

.promo-tag {
  font-weight: 700;
}

/* Config Pickers */
.config-group {
  margin-bottom: 20px;
}

.config-label {
  display: block;
  font-size: 14px;
  font-weight: 700;
  color: #333;
  margin-bottom: 10px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.color-options-row {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.color-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  background: white;
  border: 1px solid #dcd7cd;
  border-radius: 20px;
  padding: 6px 16px;
  cursor: pointer;
  transition: all 0.2s;
  font-size: 14px;
  font-weight: 600;
  color: #333;
}

.color-dot {
  width: 16px;
  height: 16px;
  border-radius: 50%;
  border: 1px solid #d1c8b8;
}

.color-btn.active {
  border-color: #A88148;
  background: #fcf7ed;
  box-shadow: 0 0 0 1px #A88148;
}

.check-icon {
  color: #A88148;
  margin-left: 2px;
}

.size-options-row {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.size-btn {
  position: relative;
  background: white;
  border: 1px solid #dcd7cd;
  border-radius: 8px;
  height: 44px;
  min-width: 50px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s;
  font-weight: 700;
  font-size: 15px;
  color: #333;
  padding: 0 12px;
}

.size-btn.active {
  border-color: #A88148;
  background: #A88148;
  color: white;
}

.size-btn.out-of-stock {
  opacity: 0.5;
  background: #f7f7f7;
  color: #333;
  cursor: not-allowed;
  border-style: dashed;
}

.size-btn.active.out-of-stock {
  background: #f7f7f7;
  color: #999;
  border-color: #A88148;
  opacity: 0.7;
}

.stock-badge {
  font-size: 10px;
  font-weight: 500;
}

.stock-info {
  font-size: 14px;
  margin-bottom: 24px;
  font-weight: 500;
}

.in-stock {
  color: #2e7d32;
  font-weight: 700;
}

.out-stock {
  color: #c62828;
  font-weight: 700;
}

.quantity-section {
  margin-bottom: 32px;
}

.quantity-input-row {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.max-qty-stock {
  font-size: 13px;
  color: #666;
}

.max-qty-warning {
  margin-top: 8px;
}

.max-qty-warning p {
  margin: 2px 0;
  font-size: 13px;
  color: #d0021b;
  line-height: 1.5;
}

/* Action Rows */
.action-buttons-row {
  display: flex;
  gap: 16px;
  margin-bottom: 40px;
}

.cart-btn {
  flex: 1;
  font-weight: 700;
  border-color: #A88148;
  color: #A88148;
}

.cart-btn:hover {
  background: #fcf7ed;
}

.buy-btn {
  flex: 1;
  background: #A88148;
  font-weight: 700;
}

.buy-btn:hover {
  background: #8e6c3a;
}

/* Specifications */
.specification-panel {
  border-top: 1px solid #eae6df;
  padding-top: 24px;
}

.spec-heading {
  font-size: 16px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0 0 16px 0;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.specs-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px 24px;
  font-size: 14px;
}

.spec-item {
  display: flex;
  justify-content: space-between;
  border-bottom: 1px solid #f3eff3;
  padding-bottom: 8px;
}

.spec-label {
  color: #777;
}

.spec-val {
  font-weight: 600;
  color: #333;
}

.product-description {
  font-size: 14px;
  color: #555;
  line-height: 1.6;
  white-space: pre-wrap;
}

.empty-detail {
  padding: 80px 0;
  text-align: center;
}

/* Review Section */
.review-section-container {
  margin-top: 64px;
  grid-column: 1 / -1;
}

/* Responsive */
@media (max-width: 768px) {
  .detail-grid {
    grid-template-columns: 1fr;
    gap: 32px;
  }
}
</style>
