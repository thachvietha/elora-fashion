<script setup lang="ts">
import { ref, computed, watch, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { NButton, NCheckbox, NCheckboxGroup, NPagination, NSpin, NIcon } from 'naive-ui'
import { SearchOutline } from '@vicons/ionicons5'
import CustomerLayout from '@/components/customer/CustomerLayout.vue'
import ProductCard, { type ProductCardData } from '@/components/customer/ProductCard.vue'
import {
  getDanhSachSanPham,
  getBoLoc,
  getChiTietSanPham,
  type HienThiSanPhamOnlineResponse,
  type CustomerFilterOptionsResponse,
} from '@/service/api/customer/sanpham'
import { getDotGiamGiaActive } from '@/service/api/customer/giohang'
import { useCartStore } from '@/store/customer/useCart'
import { flyToCart } from '@/composables/useCartFly'

const route = useRoute()
const router = useRouter()
const cartStore = useCartStore()
const addingIds = ref<Set<string>>(new Set())

const loading = ref(false)
const products = ref<ProductCardData[]>([])
const totalItems = ref(0)
const totalPages = ref(0)
const currentPage = ref(1)

// Filter options from API
const filterOptions = ref<CustomerFilterOptionsResponse>({
  thuongHieu: [], kichCo: [], mauSac: [], chatLieu: [], coAo: [], tayAo: [], kieuDang: [],
})

// Active sidebar filters
const selectedBrands = ref<string[]>([])
const selectedMaterials = ref<string[]>([])
const selectedCollars = ref<string[]>([])
const selectedSleeves = ref<string[]>([])
const selectedStyles = ref<string[]>([])

// Sort mode
const sortMode = ref<'newest' | 'ban-chay' | 'price-asc' | 'price-desc'>('newest')

// Giá dropdown
const showPriceDropdown = ref(false)
const priceDropdownRef = ref<HTMLElement | null>(null)

const isPriceSort = computed(() => sortMode.value === 'price-asc' || sortMode.value === 'price-desc')

const priceBtnLabel = computed(() => {
  if (sortMode.value === 'price-asc') return 'Giá: Thấp đến Cao'
  if (sortMode.value === 'price-desc') return 'Giá: Cao đến Thấp'
  return 'Giá'
})

function toCardData(item: HienThiSanPhamOnlineResponse): ProductCardData {
  return {
    id: item.id,
    tenSanPham: item.tenSanPham,
    duongDanAnh: item.duongDanAnh,
    minGiaBan: item.minGiaBan,
    maxGiaBan: item.maxGiaBan,
    minGiaBanSauGiam: item.minGiaBanSauGiam,
    maxGiaBanSauGiam: item.maxGiaBanSauGiam,
    giaTriGiamGia: item.giaTriGiamGia,
    soLuong: item.soLuong,
    tongDaBan: item.tongDaBan ?? 0,
  }
}

async function fetchFilters() {
  try {
    const data = await getBoLoc()
    if (data) filterOptions.value = data
  } catch { /* silent */ }
}

async function fetchProducts() {
  loading.value = true
  try {
    const res = await getDanhSachSanPham({
      page: currentPage.value,
      size: 10,
      tenOrMa: (route.query.search as string) || undefined,
      dotGiamGiaId: (route.query.dotGiamGia as string) || undefined,
      thuongHieuIds: selectedBrands.value.length ? selectedBrands.value : undefined,
      chatLieuIds: selectedMaterials.value.length ? selectedMaterials.value : undefined,
      coAoIds: selectedCollars.value.length ? selectedCollars.value : undefined,
      tayAoIds: selectedSleeves.value.length ? selectedSleeves.value : undefined,
      kieuDangIds: selectedStyles.value.length ? selectedStyles.value : undefined,
      sortBy: sortMode.value === 'ban-chay' ? 'tongDaBan'
            : sortMode.value === 'price-asc' || sortMode.value === 'price-desc' ? 'minGiaBanSauGiam'
            : 'ngayTao',
      orderBy: sortMode.value === 'price-asc' ? 'asc' : 'desc',
    })
    products.value = res.items.map(toCardData)
    totalItems.value = res.totalItems
    totalPages.value = res.totalPages
  } catch (err) {
    console.error(err)
  } finally {
    loading.value = false
  }
}

function applyFilters() {
  currentPage.value = 1
  fetchProducts()
}

function setSortMode(mode: 'newest' | 'ban-chay' | 'price-asc' | 'price-desc') {
  showPriceDropdown.value = false
  if (sortMode.value === mode) return
  sortMode.value = mode
  applyFilters()
}

const dotGiamGiaId = computed(() => (route.query.dotGiamGia as string) || '')
const tenDotGiamGia = ref('')

/** Lấy tên đợt để hiển thị, đường dẫn chỉ mang id. */
async function layTenDot() {
  if (!dotGiamGiaId.value) {
    tenDotGiamGia.value = ''
    return
  }
  try {
    const ds = await getDotGiamGiaActive()
    tenDotGiamGia.value =
      ds?.find((d: any) => d.id === dotGiamGiaId.value)?.tenDotGiamGia || 'Đợt giảm giá'
  } catch {
    tenDotGiamGia.value = 'Đợt giảm giá'
  }
}

/** Bỏ lọc theo đợt: gỡ tham số khỏi đường dẫn, watch ở trên sẽ tải lại danh sách. */
function boLocDot() {
  const query = { ...route.query }
  delete query.dotGiamGia
  router.replace({ path: '/customer/products', query })
}

function resetFilters() {
  selectedBrands.value = []
  selectedMaterials.value = []
  selectedCollars.value = []
  selectedSleeves.value = []
  selectedStyles.value = []
  sortMode.value = 'newest'
  showPriceDropdown.value = false
  applyFilters()
}

function handleOutsideClick(e: MouseEvent) {
  if (priceDropdownRef.value && !priceDropdownRef.value.contains(e.target as Node)) {
    showPriceDropdown.value = false
  }
}

async function handleAddToCart(product: ProductCardData, e?: MouseEvent) {
  if (addingIds.value.has(product.id)) return
  addingIds.value.add(product.id)
  try {
    const detail = await getChiTietSanPham(product.id)
    const variant = detail?.bienTheList?.find(item => item.soLuong > 0)
    if (!detail || !variant) {
      window.$message?.warning('Sản phẩm hiện chưa có biến thể còn hàng')
      return
    }
    cartStore.addToCart({
      variantId: variant.id,
      sanPhamId: detail.id,
      productName: detail.tenSanPham,
      maSanPhamChiTiet: variant.maSanPhamChiTiet,
      mauSac: variant.tenMauSac,
      kichCo: variant.tenKichCo,
      giaBan: variant.giaBan,
      giaSauGiam: variant.giaBanSauGiam,
      giaBanKhiThem: variant.giaBan,
      giaSauGiamKhiThem: variant.giaBanSauGiam,
      image: detail.listHinhAnh?.[0] || product.duongDanAnh || '',
      stock: variant.soLuong,
    }, 1)
    if (e) flyToCart(e)
  } catch (error: any) {
    window.$message?.error(error.message || 'Không thể thêm sản phẩm vào giỏ hàng')
  } finally {
    addingIds.value.delete(product.id)
  }
}

watch(currentPage, fetchProducts)
watch([selectedBrands, selectedMaterials, selectedCollars, selectedSleeves, selectedStyles], applyFilters)
watch(() => route.query.search, () => { currentPage.value = 1; fetchProducts() })
watch(() => route.query.dotGiamGia, () => { currentPage.value = 1; fetchProducts(); layTenDot() })

onMounted(() => {
  document.addEventListener('click', handleOutsideClick, true)
  fetchFilters()
  fetchProducts()
  layTenDot()
})

onUnmounted(() => {
  document.removeEventListener('click', handleOutsideClick, true)
})
</script>

<template>
  <CustomerLayout>
    <section class="pp-section">
      <div class="pp-container">
        <div class="pp-layout">

          <!-- ── Sidebar ── -->
          <aside class="pp-sidebar">
            <div class="sb-header">
              <span class="sb-title">Bộ lọc</span>
              <NButton size="small" style="background:#f5ecd9; color:#A88148; border: none; font-weight: 600; padding: 0 12px; border-radius: 6px;" @click="resetFilters">
                Đặt lại
              </NButton>
            </div>

            <!-- Thương hiệu -->
            <div class="sb-group">
              <h3 class="sb-group-title">Thương hiệu</h3>
              <NCheckboxGroup v-model:value="selectedBrands">
                <div class="sb-options">
                  <NCheckbox
                    v-for="b in filterOptions.thuongHieu"
                    :key="b.id"
                    :value="b.id"
                    :label="b.ten"
                  />
                </div>
              </NCheckboxGroup>
            </div>

            <!-- Chất liệu -->
            <div class="sb-group">
              <h3 class="sb-group-title">Chất liệu</h3>
              <NCheckboxGroup v-model:value="selectedMaterials">
                <div class="sb-options">
                  <NCheckbox
                    v-for="m in filterOptions.chatLieu"
                    :key="m.id"
                    :value="m.id"
                    :label="m.ten"
                  />
                </div>
              </NCheckboxGroup>
            </div>

            <!-- Cổ áo -->
            <div class="sb-group">
              <h3 class="sb-group-title">Cổ áo</h3>
              <NCheckboxGroup v-model:value="selectedCollars">
                <div class="sb-options">
                  <NCheckbox
                    v-for="c in filterOptions.coAo"
                    :key="c.id"
                    :value="c.id"
                    :label="c.ten"
                  />
                </div>
              </NCheckboxGroup>
            </div>

            <!-- Tay áo -->
            <div class="sb-group">
              <h3 class="sb-group-title">Tay áo</h3>
              <NCheckboxGroup v-model:value="selectedSleeves">
                <div class="sb-options">
                  <NCheckbox
                    v-for="s in filterOptions.tayAo"
                    :key="s.id"
                    :value="s.id"
                    :label="s.ten"
                  />
                </div>
              </NCheckboxGroup>
            </div>

            <!-- Kiểu dáng -->
            <div class="sb-group">
              <h3 class="sb-group-title">Kiểu dáng</h3>
              <NCheckboxGroup v-model:value="selectedStyles">
                <div class="sb-options">
                  <NCheckbox
                    v-for="s in filterOptions.kieuDang"
                    :key="s.id"
                    :value="s.id"
                    :label="s.ten"
                  />
                </div>
              </NCheckboxGroup>
            </div>
          </aside>

          <!-- ── Main ── -->
          <main class="pp-main">

            <!-- Đang lọc theo một đợt giảm giá cụ thể -->
            <div v-if="dotGiamGiaId" class="pp-dot-banner">
              <span>
                Đang xem sản phẩm trong đợt giảm giá
                <strong>{{ tenDotGiamGia }}</strong>
              </span>
              <button class="pp-dot-clear" @click="boLocDot">Xem tất cả sản phẩm</button>
            </div>

            <!-- Toolbar -->
            <div class="pp-toolbar">
              <span class="pp-result">
                Tìm thấy <strong>{{ totalItems }}</strong> sản phẩm
              </span>

              <div class="pp-sort-group">
                <!-- Mới Nhất -->
                <button
                  class="pp-sort-btn"
                  :class="{ active: sortMode === 'newest' }"
                  @click="setSortMode('newest')"
                >
                  Mới Nhất
                </button>

                <!-- Bán Chạy -->
                <button
                  class="pp-sort-btn"
                  :class="{ active: sortMode === 'ban-chay' }"
                  @click="setSortMode('ban-chay')"
                >
                  Bán Chạy
                </button>

                <!-- Giá dropdown -->
                <div class="pp-price-wrap" ref="priceDropdownRef">
                  <button
                    class="pp-sort-btn pp-price-btn"
                    :class="{ active: isPriceSort }"
                    @click="showPriceDropdown = !showPriceDropdown"
                  >
                    {{ priceBtnLabel }}
                    <span class="pp-chevron" :class="{ open: showPriceDropdown }">&#8964;</span>
                  </button>

                  <div v-if="showPriceDropdown" class="pp-price-dropdown">
                    <button
                      class="pp-price-option"
                      :class="{ active: sortMode === 'price-asc' }"
                      @click="setSortMode('price-asc')"
                    >
                      Giá: Thấp đến Cao
                    </button>
                    <button
                      class="pp-price-option"
                      :class="{ active: sortMode === 'price-desc' }"
                      @click="setSortMode('price-desc')"
                    >
                      Giá: Cao đến Thấp
                    </button>
                  </div>
                </div>
              </div>
            </div>

            <!-- Grid -->
            <NSpin :show="loading">
              <div v-if="products.length > 0" class="pp-grid">
                <ProductCard
                  v-for="product in products"
                  :key="product.id"
                  :product="product"
                  :loading="addingIds.has(product.id)"
                  @detail="router.push(`/customer/products/${$event}`)"
                  @addToCart="handleAddToCart"
                  @wishlist="() => {}"
                />
              </div>

              <div v-else-if="!loading" class="pp-empty">
                <div class="pp-empty-icon">
                  <NIcon :component="SearchOutline" size="64" color="#ccc" />
                </div>
                <p class="pp-empty-title">Không tìm thấy sản phẩm</p>
                <p class="pp-empty-desc">Thử điều chỉnh bộ lọc để xem thêm</p>
                <NButton style="margin-top:16px;background:#A88148;color:white;border:none" @click="resetFilters">
                  Đặt lại bộ lọc
                </NButton>
              </div>
            </NSpin>

            <!-- Pagination -->
            <div v-if="totalPages > 1" class="pp-pagination">
              <NPagination v-model:page="currentPage" :page-count="totalPages" size="large" />
            </div>
          </main>

        </div>
      </div>
    </section>
  </CustomerLayout>
</template>

<style scoped>
.pp-section {
  padding: 40px 0 100px;
  min-height: 70vh;
}

.pp-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 40px;
}

.pp-layout {
  display: grid;
  grid-template-columns: 260px 1fr;
  gap: 28px;
  align-items: flex-start;
}

/* ── Sidebar ─────────────────────────────────────────────── */
.pp-sidebar {
  display: flex;
  flex-direction: column;
  gap: 16px;
  position: sticky;
  top: 100px;
}

.sb-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: white;
  border-radius: 12px;
  padding: 16px 18px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

.sb-title {
  font-size: 16px;
  font-weight: 700;
  color: #1a1a1a;
}

.sb-group {
  background: white;
  border-radius: 12px;
  padding: 18px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

.sb-group-title {
  font-size: 14px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0 0 14px 0;
  padding-bottom: 8px;
  border-bottom: 1.5px solid #f5ecd9;
}

.sb-options {
  display: flex;
  flex-direction: column;
  gap: 10px;
  max-height: 180px;
  overflow-y: auto;
  padding-right: 2px;
}

.sb-options::-webkit-scrollbar { width: 3px; }
.sb-options::-webkit-scrollbar-thumb { background: #A88148; border-radius: 3px; }

:deep(.n-checkbox__label) { font-size: 13px; color: #444; }

/* ── Main ───────────────────────────────────────────────── */
.pp-main {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* ── Toolbar ────────────────────────────────────────────── */
.pp-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: white;
  border-radius: 12px;
  padding: 12px 18px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  gap: 12px;
}

.pp-result {
  font-size: 14px;
  color: #666;
  white-space: nowrap;
}

.pp-result strong { color: #A88148; font-weight: 700; }

.pp-sort-group {
  display: flex;
  align-items: center;
  gap: 8px;
}

.pp-sort-btn {
  padding: 6px 18px;
  border-radius: 20px;
  border: 1.5px solid #e0d0b8;
  background: white;
  color: #666;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  white-space: nowrap;
}

.pp-sort-btn:hover {
  border-color: #A88148;
  color: #A88148;
}

.pp-sort-btn.active {
  background: #A88148;
  border-color: #A88148;
  color: white;
  font-weight: 600;
}

.pp-price-btn {
  display: flex;
  align-items: center;
  gap: 5px;
}

.pp-chevron {
  font-size: 15px;
  display: inline-block;
  transition: transform 0.2s;
}

.pp-chevron.open { transform: rotate(180deg); }

/* ── Price Dropdown ──────────────────────────────────────── */
.pp-price-wrap { position: relative; }

.pp-price-dropdown {
  position: absolute;
  top: calc(100% + 8px);
  right: 0;
  background: white;
  border-radius: 10px;
  box-shadow: 0 8px 28px rgba(0,0,0,0.13);
  padding: 6px;
  min-width: 170px;
  z-index: 100;
  border: 1px solid #f0e8d8;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.pp-price-option {
  width: 100%;
  text-align: left;
  padding: 9px 14px;
  border: none;
  background: transparent;
  border-radius: 7px;
  font-size: 13px;
  color: #444;
  cursor: pointer;
  transition: background 0.15s, color 0.15s;
}

.pp-price-option:hover {
  background: #f5ecd9;
  color: #A88148;
}

.pp-price-option.active {
  background: #A88148;
  color: white;
  font-weight: 600;
}

/* ── Grid ───────────────────────────────────────────────── */
.pp-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

/* ── Empty ──────────────────────────────────────────────── */
.pp-empty {
  text-align: center;
  padding: 60px 20px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

.pp-empty-icon { font-size: 64px; margin-bottom: 12px; }
.pp-empty-title { font-size: 20px; font-weight: 700; color: #1a1a1a; margin: 0 0 6px; }
.pp-empty-desc { font-size: 14px; color: #888; margin: 0; }

/* ── Pagination ─────────────────────────────────────────── */
.pp-pagination { display: flex; justify-content: center; }

/* ── Responsive ─────────────────────────────────────────── */
@media (max-width: 1100px) {
  .pp-grid { grid-template-columns: repeat(2, 1fr); }
}

@media (max-width: 900px) {
  .pp-layout { grid-template-columns: 1fr; }
  .pp-sidebar { position: static; display: none; }
  .pp-grid { grid-template-columns: repeat(2, 1fr); }
  .pp-container { padding: 0 16px; }
}

@media (max-width: 480px) {
  .pp-grid { grid-template-columns: 1fr; }
  .pp-toolbar { flex-direction: column; align-items: flex-start; }
}

.pp-dot-banner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 16px;
  padding: 12px 16px;
  border: 1px solid #ecd9b0;
  border-left: 3px solid #A88148;
  border-radius: 8px;
  background: #fdf8ef;
  font-size: 14px;
  color: #5c4a2e;
}

.pp-dot-banner strong {
  color: #A88148;
}

.pp-dot-clear {
  border: none;
  background: none;
  padding: 0;
  font-size: 13px;
  font-weight: 600;
  color: #A88148;
  text-decoration: underline;
  cursor: pointer;
}

.pp-dot-clear:hover {
  color: #8f6d3a;
}
</style>
