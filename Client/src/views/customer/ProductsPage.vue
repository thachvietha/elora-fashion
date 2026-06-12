<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { NCard, NButton, NIcon, NTag, NRate, NSelect, NSlider, NCheckbox, NCheckboxGroup } from 'naive-ui'
import { ShoppingCart, Filter } from '@vicons/carbon'
import { HeartOutline as Heart } from '@vicons/ionicons5'
import CustomerLayout from '@/components/customer/CustomerLayout.vue'

const router = useRouter()

// Filter states
const selectedCategories = ref<string[]>([])
const selectedSizes = ref<string[]>([])
const selectedColors = ref<string[]>([])
const priceRange = ref<[number, number]>([0, 2000000])
const sortBy = ref('popular')

const categories = [
  { label: 'Áo sơ mi nam', value: 'men' },
  { label: 'Áo sơ mi nữ', value: 'women' },
  { label: 'Áo công sở', value: 'office' },
  { label: 'Áo dạo phố', value: 'casual' },
]

const sizes = [
  { label: 'S', value: 's' },
  { label: 'M', value: 'm' },
  { label: 'L', value: 'l' },
  { label: 'XL', value: 'xl' },
  { label: 'XXL', value: 'xxl' },
]

const colors = [
  { label: 'Trắng', value: 'white', color: '#ffffff' },
  { label: 'Đen', value: 'black', color: '#000000' },
  { label: 'Xanh', value: 'blue', color: '#3b82f6' },
  { label: 'Đỏ', value: 'red', color: '#ef4444' },
  { label: 'Xám', value: 'gray', color: '#6b7280' },
]

const sortOptions = [
  { label: 'Phổ biến nhất', value: 'popular' },
  { label: 'Mới nhất', value: 'newest' },
  { label: 'Giá: Thấp đến cao', value: 'price-asc' },
  { label: 'Giá: Cao đến thấp', value: 'price-desc' },
  { label: 'Tên: A-Z', value: 'name-asc' },
]

const allProducts = ref([
  {
    id: 1,
    name: 'Áo Sơ Mi Oxford Trắng',
    price: 450000,
    originalPrice: 600000,
    image: 'https://images.unsplash.com/photo-1602810318660-d452a0497d65?w=500&h=500&fit=crop',
    rating: 4.8,
    reviews: 128,
    discount: '-25%',
    tag: 'Bán chạy',
    category: 'men',
  },
  {
    id: 2,
    name: 'Áo Sơ Mi Kẻ Caro Xanh',
    price: 380000,
    originalPrice: 500000,
    image: 'https://images.unsplash.com/photo-1596755094514-f87e34085b2c?w=500&h=500&fit=crop',
    rating: 4.6,
    reviews: 96,
    discount: '-24%',
    tag: 'Mới',
    category: 'men',
  },
  {
    id: 3,
    name: 'Áo Sơ Mi Lụa Cao Cấp',
    price: 850000,
    originalPrice: 1200000,
    image: 'https://images.unsplash.com/photo-1620012253295-c15cc3e65df4?w=500&h=500&fit=crop',
    rating: 4.9,
    reviews: 214,
    discount: '-29%',
    tag: 'Hot',
    category: 'women',
  },
  {
    id: 4,
    name: 'Áo Sơ Mi Cotton Premium',
    price: 520000,
    originalPrice: 700000,
    image: 'https://images.unsplash.com/photo-1603252109303-2751441dd157?w=500&h=500&fit=crop',
    rating: 4.7,
    reviews: 167,
    discount: '-26%',
    tag: 'Yêu thích',
    category: 'office',
  },
  {
    id: 5,
    name: 'Áo Sơ Mi Họa Tiết Hoa',
    price: 420000,
    originalPrice: 550000,
    image: 'https://images.unsplash.com/photo-1598032895397-58b1c3a32c5f?w=500&h=500&fit=crop',
    rating: 4.5,
    reviews: 89,
    discount: '-24%',
    tag: 'Mới',
    category: 'women',
  },
  {
    id: 6,
    name: 'Áo Sơ Mi Denim Xanh',
    price: 480000,
    originalPrice: 650000,
    image: 'https://images.unsplash.com/photo-1585487000160-6ebcfceb0d03?w=500&h=500&fit=crop',
    rating: 4.6,
    reviews: 142,
    discount: '-26%',
    tag: 'Bán chạy',
    category: 'casual',
  },
  {
    id: 7,
    name: 'Áo Sơ Mi Linen Trắng',
    price: 390000,
    originalPrice: 520000,
    image: 'https://images.unsplash.com/photo-1621072156002-e2fccdc0b176?w=500&h=500&fit=crop',
    rating: 4.8,
    reviews: 203,
    discount: '-25%',
    tag: 'Hot',
    category: 'casual',
  },
  {
    id: 8,
    name: 'Áo Sơ Mi Oversize Đen',
    price: 460000,
    originalPrice: 600000,
    image: 'https://images.unsplash.com/photo-1594938291221-94f18cbb5660?w=500&h=500&fit=crop',
    rating: 4.7,
    reviews: 156,
    discount: '-23%',
    tag: 'Yêu thích',
    category: 'men',
  },
  {
    id: 9,
    name: 'Áo Sơ Mi Silk Cao Cấp',
    price: 920000,
    originalPrice: 1300000,
    image: 'https://images.unsplash.com/photo-1622445275463-afa2ab738c34?w=500&h=500&fit=crop',
    rating: 4.9,
    reviews: 178,
    discount: '-29%',
    tag: 'Hot',
    category: 'office',
  },
  {
    id: 10,
    name: 'Áo Sơ Mi Sọc Ngang',
    price: 340000,
    originalPrice: 450000,
    image: 'https://images.unsplash.com/photo-1607345366928-199ea26cfe3e?w=500&h=500&fit=crop',
    rating: 4.4,
    reviews: 93,
    discount: '-24%',
    tag: 'Mới',
    category: 'casual',
  },
  {
    id: 11,
    name: 'Áo Sơ Mi Flannel Ấm',
    price: 580000,
    originalPrice: 750000,
    image: 'https://images.unsplash.com/photo-1598033129183-c4f50c736f10?w=500&h=500&fit=crop',
    rating: 4.7,
    reviews: 145,
    discount: '-23%',
    tag: 'Bán chạy',
    category: 'men',
  },
  {
    id: 12,
    name: 'Áo Sơ Mi Vintage Style',
    price: 495000,
    originalPrice: 650000,
    image: 'https://images.unsplash.com/photo-1618354691373-d851c5c3a990?w=500&h=500&fit=crop',
    rating: 4.6,
    reviews: 112,
    discount: '-24%',
    tag: 'Yêu thích',
    category: 'women',
  },
])

const filteredProducts = computed(() => {
  let result = [...allProducts.value]

  // Filter by categories
  if (selectedCategories.value.length > 0) {
    result = result.filter(p => selectedCategories.value.includes(p.category))
  }

  // Filter by price range
  result = result.filter(p => p.price >= priceRange.value[0] && p.price <= priceRange.value[1])

  // Sort
  switch (sortBy.value) {
    case 'newest':
      result.reverse()
      break
    case 'price-asc':
      result.sort((a, b) => a.price - b.price)
      break
    case 'price-desc':
      result.sort((a, b) => b.price - a.price)
      break
    case 'name-asc':
      result.sort((a, b) => a.name.localeCompare(b.name))
      break
  }

  return result
})

function formatPrice(price: number) {
  return price.toLocaleString('vi-VN') + 'đ'
}

function viewProductDetail(id: number) {
  router.push(`/customer/products/${id}`)
}

function addToCart(product: any) {
  window.$message.success(`Đã thêm "${product.name}" vào giỏ hàng`)
}

function addToWishlist(product: any) {
  window.$message.success(`Đã thêm "${product.name}" vào yêu thích`)
}

function resetFilters() {
  selectedCategories.value = []
  selectedSizes.value = []
  selectedColors.value = []
  priceRange.value = [0, 2000000]
  sortBy.value = 'popular'
}
</script>

<template>
  <CustomerLayout>
    <!-- Breadcrumb -->
    <section class="breadcrumb-section">
      <div class="container">
        <div class="breadcrumb">
          <span class="breadcrumb-item" @click="router.push('/customer/home')">Trang chủ</span>
          <span class="separator">/</span>
          <span class="breadcrumb-item active">Sản phẩm</span>
        </div>
      </div>
    </section>

    <!-- Products Content -->
    <section class="products-content">
      <div class="container">
        <div class="products-layout">
          <!-- Sidebar Filters -->
          <aside class="filters-sidebar">
            <div class="filter-header">
              <div class="filter-title">
                <NIcon :component="Filter" :size="20" />
                <span>Bộ lọc</span>
              </div>
              <NButton text type="primary" size="small" @click="resetFilters">
                Đặt lại
              </NButton>
            </div>

            <!-- Category Filter -->
            <div class="filter-group">
              <h3 class="filter-group-title">Danh mục</h3>
              <NCheckboxGroup v-model:value="selectedCategories">
                <div class="filter-options">
                  <NCheckbox
                    v-for="cat in categories"
                    :key="cat.value"
                    :value="cat.value"
                    :label="cat.label"
                  />
                </div>
              </NCheckboxGroup>
            </div>

            <!-- Price Filter -->
            <div class="filter-group">
              <h3 class="filter-group-title">Khoảng giá</h3>
              <NSlider
                v-model:value="priceRange"
                range
                :min="0"
                :max="2000000"
                :step="50000"
                :format-tooltip="formatPrice"
              />
              <div class="price-range-display">
                <span>{{ formatPrice(priceRange[0]) }}</span>
                <span>-</span>
                <span>{{ formatPrice(priceRange[1]) }}</span>
              </div>
            </div>

            <!-- Size Filter -->
            <div class="filter-group">
              <h3 class="filter-group-title">Kích cỡ</h3>
              <NCheckboxGroup v-model:value="selectedSizes">
                <div class="size-options">
                  <label
                    v-for="size in sizes"
                    :key="size.value"
                    class="size-option"
                    :class="{ active: selectedSizes.includes(size.value) }"
                  >
                    <NCheckbox :value="size.value" style="display: none" />
                    {{ size.label }}
                  </label>
                </div>
              </NCheckboxGroup>
            </div>

            <!-- Color Filter -->
            <div class="filter-group">
              <h3 class="filter-group-title">Màu sắc</h3>
              <NCheckboxGroup v-model:value="selectedColors">
                <div class="color-options">
                  <label
                    v-for="color in colors"
                    :key="color.value"
                    class="color-option"
                    :class="{ active: selectedColors.includes(color.value) }"
                  >
                    <NCheckbox :value="color.value" style="display: none" />
                    <div class="color-swatch" :style="{ background: color.color }" />
                    <span>{{ color.label }}</span>
                  </label>
                </div>
              </NCheckboxGroup>
            </div>
          </aside>

          <!-- Products Grid -->
          <main class="products-main">
            <!-- Toolbar -->
            <div class="products-toolbar">
              <div class="result-count">
                Tìm thấy <strong>{{ filteredProducts.length }}</strong> sản phẩm
              </div>
              <NSelect
                v-model:value="sortBy"
                :options="sortOptions"
                size="medium"
                style="width: 220px"
              />
            </div>

            <!-- Products Grid -->
            <div class="products-grid">
              <div
                v-for="product in filteredProducts"
                :key="product.id"
                class="product-card"
              >
                <div class="product-image">
                  <img :src="product.image" :alt="product.name" class="product-image-img" />
                  <NTag
                    v-if="product.discount"
                    class="discount-badge"
                    type="error"
                    size="small"
                    round
                  >
                    {{ product.discount }}
                  </NTag>
                  <NTag
                    class="product-tag"
                    :type="product.tag === 'Hot' ? 'error' : 'warning'"
                    size="small"
                    round
                  >
                    {{ product.tag }}
                  </NTag>
                  <div class="product-actions">
                    <button
                      class="action-icon"
                      @click.stop="addToWishlist(product)"
                    >
                      <NIcon :component="Heart" :size="20" />
                    </button>
                    <button
                      class="action-icon"
                      @click.stop="addToCart(product)"
                    >
                      <NIcon :component="ShoppingCart" :size="20" />
                    </button>
                  </div>
                </div>
                <div class="product-info" @click="viewProductDetail(product.id)">
                  <h3 class="product-name">{{ product.name }}</h3>
                  <div class="product-rating">
                    <NRate
                      readonly
                      :value="product.rating"
                      size="small"
                      color="#A88148"
                    />
                    <span class="review-count">({{ product.reviews }})</span>
                  </div>
                  <div class="product-price">
                    <span class="current-price">{{ formatPrice(product.price) }}</span>
                    <span class="original-price">{{ formatPrice(product.originalPrice) }}</span>
                  </div>
                </div>
              </div>
            </div>

            <!-- Empty State -->
            <div v-if="filteredProducts.length === 0" class="empty-state">
              <div class="empty-icon">🔍</div>
              <h3 class="empty-title">Không tìm thấy sản phẩm</h3>
              <p class="empty-desc">Thử điều chỉnh bộ lọc để xem thêm sản phẩm</p>
              <NButton type="primary" size="large" @click="resetFilters">
                Đặt lại bộ lọc
              </NButton>
            </div>
          </main>
        </div>
      </div>
    </section>
  </CustomerLayout>
</template>

<style scoped>
.breadcrumb-section {
  background: white;
  padding: 20px 0;
  border-bottom: 1px solid #e5e7eb;
}

.container {
  max-width: 1280px;
  margin: 0 auto;
  padding: 0 24px;
}

.breadcrumb {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 14px;
}

.breadcrumb-item {
  color: #666;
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
  color: #d1d5db;
}

.products-content {
  padding: 40px 0 80px;
}

.products-layout {
  display: grid;
  grid-template-columns: 280px 1fr;
  gap: 32px;
}

/* Filters Sidebar */
.filters-sidebar {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.filter-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.filter-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: 700;
  color: #1a1a1a;
}

.filter-group {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.filter-group-title {
  font-size: 15px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0 0 16px 0;
}

.filter-options {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

:deep(.n-checkbox__label) {
  font-size: 14px;
  color: #374151;
}

.price-range-display {
  display: flex;
  justify-content: space-between;
  margin-top: 12px;
  font-size: 14px;
  font-weight: 600;
  color: #A88148;
}

.size-options {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
}

.size-option {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 40px;
  border: 2px solid #e5e7eb;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 600;
  transition: all 0.2s;
}

.size-option:hover {
  border-color: #A88148;
  background: #f5ecd9;
}

.size-option.active {
  border-color: #A88148;
  background: #A88148;
  color: white;
}

.color-options {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.color-option {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px;
  border: 2px solid transparent;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}

.color-option:hover {
  background: #f9fafb;
}

.color-option.active {
  border-color: #A88148;
  background: #f5ecd9;
}

.color-swatch {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  border: 2px solid #e5e7eb;
}

/* Products Main */
.products-main {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.products-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 24px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.result-count {
  font-size: 15px;
  color: #374151;
}

.result-count strong {
  color: #A88148;
  font-weight: 700;
}

.products-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}

.product-card {
  background: white;
  border-radius: 16px;
  overflow: hidden;
  transition: all 0.3s;
  cursor: pointer;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.product-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.1);
}

.product-image {
  position: relative;
  width: 100%;
  aspect-ratio: 1;
  background: #f5ecd9;
  overflow: hidden;
}

.product-image-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.product-card:hover .product-image-img {
  transform: scale(1.1);
}

.discount-badge {
  position: absolute;
  top: 12px;
  left: 12px;
  font-weight: 700;
}

.product-tag {
  position: absolute;
  top: 12px;
  right: 12px;
  font-weight: 600;
}

.product-actions {
  position: absolute;
  bottom: 12px;
  right: 12px;
  display: flex;
  gap: 8px;
  opacity: 0;
  transform: translateY(10px);
  transition: all 0.3s;
}

.product-card:hover .product-actions {
  opacity: 1;
  transform: translateY(0);
}

.action-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: white;
  border: none;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  color: #A88148;
}

.action-icon:hover {
  background: #A88148;
  color: white;
  transform: scale(1.1);
}

.product-info {
  padding: 20px;
}

.product-name {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0 0 8px 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.product-rating {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

.review-count {
  font-size: 13px;
  color: #666;
}

.product-price {
  display: flex;
  align-items: center;
  gap: 12px;
}

.current-price {
  font-size: 20px;
  font-weight: 800;
  color: #A88148;
}

.original-price {
  font-size: 14px;
  color: #999;
  text-decoration: line-through;
}

/* Empty State */
.empty-state {
  text-align: center;
  padding: 80px 20px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.empty-icon {
  font-size: 80px;
  margin-bottom: 20px;
}

.empty-title {
  font-size: 24px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0 0 8px 0;
}

.empty-desc {
  font-size: 16px;
  color: #666;
  margin: 0 0 24px 0;
}

/* Responsive */
@media (max-width: 1024px) {
  .products-layout {
    grid-template-columns: 1fr;
  }

  .filters-sidebar {
    display: none;
  }

  .products-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 640px) {
  .products-grid {
    grid-template-columns: 1fr;
  }

  .products-toolbar {
    flex-direction: column;
    gap: 16px;
    align-items: stretch;
  }
}
</style>
