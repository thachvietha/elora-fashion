<script setup lang="ts">
import { ref, onMounted, onUnmounted, watch, nextTick } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { NButton } from 'naive-ui'
import CustomerLayout from '@/components/customer/CustomerLayout.vue'
import ProductCard, { type ProductCardData } from '@/components/customer/ProductCard.vue'
import { getAllSanPhamTrangChu } from '@/service/api/customer/trangchu'
import { getChiTietSanPham } from '@/service/api/customer/sanpham'
import { getBanChay, getDotGiamGiaActive } from '@/service/api/customer/giohang'
import { useCartStore } from '@/store/customer/useCart'

const router = useRouter()
const route = useRoute()
const cartStore = useCartStore()

// Mouse parallax effect
const mouseX = ref(0)
const mouseY = ref(0)

onMounted(() => {
  // Mouse parallax
  window.addEventListener('mousemove', handleMouseMove)
})

onUnmounted(() => {
  window.removeEventListener('mousemove', handleMouseMove)
})

function handleMouseMove(e: MouseEvent) {
  mouseX.value = (e.clientX / window.innerWidth - 0.5) * 20
  mouseY.value = (e.clientY / window.innerHeight - 0.5) * 20
}

// Hero slideshow images
const heroImages = [
  new URL('@/assets/Banner_Login_Fashion.png', import.meta.url).href,
  new URL('@/assets/5113037804_M1-scaled.jpg', import.meta.url).href,
  new URL('@/assets/39049638_2102566740006926_5862880974676688896_n_1024x1024.jpg', import.meta.url).href,
]

const currentHeroIndex = ref(0)
let heroInterval: any = null

// Auto change hero every 5 seconds
onMounted(() => {
  heroInterval = setInterval(() => {
    currentHeroIndex.value = (currentHeroIndex.value + 1) % heroImages.length
  }, 5000)

  // Scroll animations
  const observerOptions = {
    threshold: 0.1,
    rootMargin: '0px 0px -50px 0px'
  }

  const observer = new IntersectionObserver((entries) => {
    entries.forEach(entry => {
      if (entry.isIntersecting) {
        entry.target.classList.add('animate-in')
      }
    })
  }, observerOptions)

  document.querySelectorAll('.animate-on-scroll').forEach(el => {
    observer.observe(el)
  })
})

onUnmounted(() => {
  if (heroInterval) {
    clearInterval(heroInterval)
  }
})

function setHeroIndex(index: number) {
  currentHeroIndex.value = index
}

function nextHero() {
  currentHeroIndex.value = (currentHeroIndex.value + 1) % heroImages.length
}

function prevHero() {
  currentHeroIndex.value = (currentHeroIndex.value - 1 + heroImages.length) % heroImages.length
}

// Banner images
const bannerMen = new URL('@/assets/5113037804_M1-scaled.jpg', import.meta.url).href
const bannerWomen = new URL('@/assets/39049638_2102566740006926_5862880974676688896_n_1024x1024.jpg', import.meta.url).href

const products = ref<ProductCardData[]>([])

// ── Carousel (slide từng thẻ) ──────────────────────────────
const carouselRef = ref<HTMLElement | null>(null)
const carouselIndex = ref(0)
const carouselTransition = ref('none')
const carouselTransform = ref('translateX(0px)')
let slideTimer: ReturnType<typeof setInterval> | null = null
let cardW = 0
const CAROUSEL_GAP = 24

function goToIndex(idx: number, animate = true) {
  carouselTransition.value = animate ? 'transform 0.55s cubic-bezier(0.25, 0.46, 0.45, 0.94)' : 'none'
  carouselTransform.value = `translateX(-${idx * (cardW + CAROUSEL_GAP)}px)`
  carouselIndex.value = idx
}

function advanceSlide() {
  const n = products.value.length
  if (n === 0) return
  const next = carouselIndex.value + 1
  if (next >= n) {
    goToIndex(0, false)
  } else {
    goToIndex(next, true)
  }
}

function nextSlide() {
  stopCarousel()
  advanceSlide()
  startCarousel()
}

function prevSlide() {
  stopCarousel()
  const n = products.value.length
  if (n === 0) return
  const prev = carouselIndex.value - 1
  if (prev < 0) {
    goToIndex(n - 1, true)
  } else {
    goToIndex(prev, true)
  }
  startCarousel()
}

function startCarousel() {
  stopCarousel()
  if (products.value.length === 0 || cardW === 0) return
  slideTimer = setInterval(advanceSlide, 3000)
}

function stopCarousel() {
  if (slideTimer) { clearInterval(slideTimer); slideTimer = null }
}

async function initCarousel() {
  await nextTick()
  if (!carouselRef.value || products.value.length === 0) return
  const outer = carouselRef.value.parentElement as HTMLElement
  cardW = Math.floor((outer.clientWidth - CAROUSEL_GAP * 3) / 4)
  carouselRef.value.style.setProperty('--card-w', `${cardW}px`)
  goToIndex(0, false)
  startCarousel()
}

async function fetchProducts() {
  try {
    const res = await getAllSanPhamTrangChu({
      page: 1,
      size: 10,
      tenOrMa: (route.query.search as string) || ''
    })
    products.value = (res.items || []).map((item: any) => ({
      id: item.id,
      tenSanPham: item.tenSanPham,
      duongDanAnh: item.duongDanAnh,
      minGiaBan: item.minGiaBan,
      maxGiaBan: item.maxGiaBan,
      minGiaBanSauGiam: item.minGiaBanSauGiam,
      maxGiaBanSauGiam: item.maxGiaBanSauGiam,
      giaTriGiamGia: item.giaTriGiamGia,
      soLuong: item.soLuong,
      badge: 'Mới',
    }))
    initCarousel()
  } catch (error) {
    console.error('Failed to fetch products:', error)
  }
}

watch(() => route.query.search, () => {
  fetchProducts()
})

onMounted(() => {
  fetchProducts()
})

const addingIds = ref<Set<string>>(new Set())

async function handleAddToCart(product: ProductCardData) {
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
  } catch (error: any) {
    window.$message?.error(error.message || 'Không thể thêm sản phẩm vào giỏ hàng')
  } finally {
    addingIds.value.delete(product.id)
  }
}

// ── Bán chạy ──────────────────────────────────────────────
const banChayProducts = ref<ProductCardData[]>([])

async function fetchBanChay() {
  try {
    const data = await getBanChay(8)
    banChayProducts.value = (data || []).map((item: any) => ({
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
      badge: 'Bán chạy',
    }))
  } catch {
    // Bỏ qua lỗi - section ẩn nếu không có dữ liệu
  }
}

// ── Đợt giảm giá với countdown ────────────────────────────
interface DotGiamGia {
  id: string
  maDotGiamGia: string
  tenDotGiamGia: string
  giaTriGiamGia: number
  ngayBatDau: string
  ngayKetThuc: string
  moTa: string
  soLuongSanPham: number
  duongDanAnh: string
}

const dotGiamGiaList = ref<DotGiamGia[]>([])
const countdowns = ref<Record<string, { hours: string; minutes: string; seconds: string }>>({})
let countdownInterval: any = null

async function fetchDotGiamGia() {
  try {
    const data = await getDotGiamGiaActive()
    dotGiamGiaList.value = data || []
    updateCountdowns()
  } catch {
    // Bỏ qua lỗi
  }
}

function updateCountdowns() {
  const now = Date.now()
  const result: Record<string, { hours: string; minutes: string; seconds: string }> = {}
  dotGiamGiaList.value.forEach(dgg => {
    const end = new Date(dgg.ngayKetThuc).getTime()
    const diff = Math.max(0, end - now)
    const h = Math.floor(diff / 3_600_000)
    const m = Math.floor((diff % 3_600_000) / 60_000)
    const s = Math.floor((diff % 60_000) / 1_000)
    result[dgg.id] = {
      hours: String(h).padStart(2, '0'),
      minutes: String(m).padStart(2, '0'),
      seconds: String(s).padStart(2, '0'),
    }
  })
  countdowns.value = result
}

onMounted(() => {
  fetchBanChay()
  fetchDotGiamGia()
  countdownInterval = setInterval(updateCountdowns, 1000)
})

onUnmounted(() => {
  if (countdownInterval) clearInterval(countdownInterval)
  stopCarousel()
})
</script>

<template>
  <CustomerLayout>
    <!-- Hero Fullscreen with Slideshow -->
    <section class="hero">
      <div 
        v-for="(image, index) in heroImages" 
        :key="index"
        class="hero-slide"
        :class="{ active: index === currentHeroIndex }"
      >
        <div 
          class="hero-bg" 
          :style="{ 
            backgroundImage: `url(${image})`,
            transform: `translate(${mouseX * 0.5}px, ${mouseY * 0.5}px) scale(1.1)`
          }"
        ></div>
        <div class="hero-overlay"></div>
      </div>
      
      <div class="hero-content">
        <h1 class="hero-title">BỘ SƯU TẬP MÙA HÈ 2026</h1>
        <p class="hero-subtitle">Phong cách tinh tế, chất lượng hoàn hảo</p>
        <NButton class="hero-btn" size="large" @click="router.push('/customer/products')">
          Khám phá ngay
        </NButton>
      </div>

      <!-- Hero Navigation Arrows -->
      <button class="hero-arrow prev" @click="prevHero">‹</button>
      <button class="hero-arrow next" @click="nextHero">›</button>

      <!-- Hero Dots -->
      <div class="hero-dots">
        <span 
          v-for="(_, index) in heroImages" 
          :key="index"
          class="hero-dot"
          :class="{ active: index === currentHeroIndex }"
          @click="setHeroIndex(index)"
        ></span>
      </div>
    </section>

    <!-- Collection Banner -->
    <section class="collection-banner animate-on-scroll">
      <div class="banner-grid">
        <div class="banner-item" @click="router.push('/customer/products')">
          <div 
            class="banner-bg" 
            :style="{ 
              backgroundImage: `url(${bannerMen})`,
              transform: `translate(${mouseX * 0.3}px, ${mouseY * 0.3}px)`
            }"
          ></div>
          <div class="banner-overlay">
            <h3>ÁO SƠ MI NAM</h3>
            <span class="banner-link">Xem ngay →</span>
          </div>
        </div>
        <div class="banner-item" @click="router.push('/customer/products')">
          <div 
            class="banner-bg" 
            :style="{ 
              backgroundImage: `url(${bannerWomen})`,
              transform: `translate(${mouseX * 0.3}px, ${mouseY * 0.3}px)`
            }"
          ></div>
          <div class="banner-overlay">
            <h3>ÁO SƠ MI NỮ</h3>
            <span class="banner-link">Xem ngay →</span>
          </div>
        </div>
      </div>
    </section>

    <!-- Products Grid -->
    <section class="products">
      <div class="container">
        <div class="new-head animate-on-scroll">
          <span class="new-head-eyebrow">— NEW ARRIVALS —</span>
          <h2 class="new-head-title">SẢN PHẨM MỚI NHẤT</h2>
          <div class="new-head-rule">
            <span class="rule-line"></span>
            <span class="rule-diamond">◆</span>
            <span class="rule-line"></span>
          </div>
          <p class="new-head-sub">Cập nhật xu hướng thời trang mới nhất mỗi tuần</p>
        </div>
        <div class="carousel-wrap">
          <button class="carousel-arrow prev" @click="prevSlide" aria-label="Trước">&#8249;</button>
          <div class="carousel-outer" @mouseenter="stopCarousel" @mouseleave="startCarousel">
            <div
              ref="carouselRef"
              class="carousel-track"
              :style="{ transform: carouselTransform, transition: carouselTransition }"
            >
              <ProductCard
                v-for="(product, i) in products"
                :key="`${product.id}-${i}`"
                :product="product"
                :loading="addingIds.has(product.id)"
                @detail="router.push(`/customer/products/${$event}`)"
                @addToCart="handleAddToCart"
                @wishlist="() => {}"
              />
            </div>
          </div>
          <button class="carousel-arrow next" @click="nextSlide" aria-label="Sau">&#8250;</button>
        </div>
      </div>
    </section>

    <!-- Bán chạy Section -->
    <section v-if="banChayProducts.length > 0" class="bestseller-section">
      <div class="container">
        <div class="hot-head">
          <span class="hot-head-eyebrow">— BEST SELLERS —</span>
          <h2 class="hot-head-title">SẢN PHẨM BÁN CHẠY</h2>
          <div class="hot-head-rule">
            <span class="rule-line"></span>
            <span class="rule-diamond">◆</span>
            <span class="rule-line"></span>
          </div>
          <p class="hot-head-sub">Những sản phẩm được hàng nghìn khách hàng tin chọn</p>
        </div>
        <div class="products-grid">
          <ProductCard
            v-for="product in banChayProducts"
            :key="product.id"
            :product="product"
            :loading="addingIds.has(product.id)"
            @detail="router.push(`/customer/products/${$event}`)"
            @addToCart="handleAddToCart"
            @wishlist="() => {}"
          />
        </div>
        <div class="section-footer">
          <NButton class="view-all-btn" @click="router.push('/customer/products')">
            Xem tất cả sản phẩm →
          </NButton>
        </div>
      </div>
    </section>

    <!-- Đợt giảm giá Countdown Section -->
    <section v-if="dotGiamGiaList.length > 0" class="promo-section">
      <div class="container">
        <h2 class="section-title light">ĐỢT GIẢM GIÁ ĐANG DIỄN RA</h2>
        <div class="promo-grid">
          <div
            v-for="dgg in dotGiamGiaList"
            :key="dgg.id"
            class="promo-card"
            @click="router.push({ path: '/customer/products', query: { dotGiamGia: dgg.id } })"
          >
            <div class="promo-img-wrap">
              <img
                :src="dgg.duongDanAnh || 'https://placehold.co/400x300/A88148/fff?text=SALE'"
                :alt="dgg.tenDotGiamGia"
                class="promo-img"
              />
              <div class="promo-discount-badge">-{{ dgg.giaTriGiamGia }}%</div>
            </div>
            <div class="promo-info">
              <h3 class="promo-name">{{ dgg.tenDotGiamGia }}</h3>
              <p class="promo-desc">{{ dgg.moTa || `Áp dụng cho ${dgg.soLuongSanPham} sản phẩm` }}</p>
              <div v-if="countdowns[dgg.id]" class="countdown">
                <span class="countdown-label">Kết thúc sau:</span>
                <div class="countdown-boxes">
                  <div class="countdown-box">
                    <span class="countdown-num">{{ countdowns[dgg.id].hours }}</span>
                    <span class="countdown-unit">Giờ</span>
                  </div>
                  <span class="countdown-sep">:</span>
                  <div class="countdown-box">
                    <span class="countdown-num">{{ countdowns[dgg.id].minutes }}</span>
                    <span class="countdown-unit">Phút</span>
                  </div>
                  <span class="countdown-sep">:</span>
                  <div class="countdown-box">
                    <span class="countdown-num">{{ countdowns[dgg.id].seconds }}</span>
                    <span class="countdown-unit">Giây</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

  </CustomerLayout>
</template>

<style scoped>
/* Smooth scroll */
:deep(html) {
  scroll-behavior: smooth;
}

/* Hero Fullscreen with Slideshow */
.hero {
  position: relative;
  height: 100vh;
  min-height: 600px;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
}

.hero-slide {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  opacity: 0;
  transition: opacity 1s ease-in-out;
}

.hero-slide.active {
  opacity: 1;
  z-index: 1;
}

.hero-bg {
  position: absolute;
  top: -5%;
  left: -5%;
  width: 110%;
  height: 110%;
  background-size: cover;
  background-position: center;
  filter: brightness(0.7);
  transition: transform 0.3s ease-out;
}

.hero-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(to bottom, rgba(0,0,0,0.3), rgba(0,0,0,0.5));
}

.hero-content {
  text-align: center;
  color: white;
  z-index: 2;
  width: 90%;
  max-width: 800px;
  position: relative;
  animation: fadeInUp 1s ease-out;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.hero-title {
  font-size: 64px;
  font-weight: 300;
  letter-spacing: 8px;
  margin: 0 0 20px 0;
  text-shadow: 0 2px 20px rgba(0,0,0,0.3);
}

.hero-subtitle {
  font-size: 18px;
  font-weight: 300;
  letter-spacing: 2px;
  margin: 0 0 40px 0;
  text-shadow: 0 2px 10px rgba(0,0,0,0.3);
}

.hero-btn {
  background: white;
  color: #1a1a1a;
  border: none;
  padding: 15px 50px;
  font-size: 14px;
  letter-spacing: 2px;
  text-transform: uppercase;
  font-weight: 500;
  transition: all 0.3s;
}

.hero-btn:hover {
  background: #A88148;
  color: white;
  transform: translateY(-2px);
  box-shadow: 0 10px 30px rgba(168, 129, 72, 0.3);
}

/* Hero Navigation */
.hero-arrow {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  z-index: 3;
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
  border: 2px solid rgba(255, 255, 255, 0.5);
  color: white;
  font-size: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding-bottom: 4px; /* Adjust optical vertical centering for these characters */
  cursor: pointer;
  transition: all 0.3s;
  backdrop-filter: blur(10px);
}

.hero-arrow.prev {
  left: 40px;
}

.hero-arrow.next {
  right: 40px;
}

.hero-arrow:hover {
  background: rgba(168, 129, 72, 0.8);
  border-color: #A88148;
  transform: translateY(-50%) scale(1.1);
}

.hero-dots {
  position: absolute;
  bottom: 40px;
  left: 50%;
  transform: translateX(-50%);
  z-index: 3;
  display: flex;
  gap: 12px;
}

.hero-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.4);
  cursor: pointer;
  transition: all 0.3s;
}

.hero-dot.active {
  background: white;
  width: 32px;
  border-radius: 6px;
}

.hero-dot:hover {
  background: rgba(255, 255, 255, 0.7);
}

/* Scroll Animations */
.animate-on-scroll {
  opacity: 0;
  transform: translateY(30px);
  transition: all 0.8s ease-out;
}

.animate-on-scroll.animate-in {
  opacity: 1;
  transform: translateY(0);
}

/* Collection Banner */
.collection-banner {
  padding: 0;
}

.banner-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0;
}

.banner-item {
  position: relative;
  overflow: hidden;
  cursor: pointer;
  height: 500px;
  transition: transform 0.3s;
}

.banner-bg {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-size: cover;
  background-position: center;
  transition: all 0.6s cubic-bezier(0.25, 0.46, 0.45, 0.94);
  will-change: transform;
}

.banner-item:hover .banner-bg {
  transform: scale(1.1) !important;
}

.banner-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 40px;
  background: linear-gradient(to top, rgba(0,0,0,0.7), transparent);
  color: white;
}

.banner-overlay h3 {
  font-size: 28px;
  font-weight: 300;
  letter-spacing: 3px;
  margin: 0 0 10px 0;
}

.banner-link {
  font-size: 14px;
  letter-spacing: 1px;
  opacity: 0;
  transform: translateX(-10px);
  transition: all 0.3s;
}

.banner-item:hover .banner-link {
  opacity: 1;
  transform: translateX(0);
}

/* Products Section */
.products {
  padding: 80px 0 60px;
  background: #fafafa;
}

.container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 40px;
}

/* ── "Mới nhất" header ─────────────────────────────────── */
.new-head {
  text-align: center;
  margin-bottom: 48px;
}

.new-head-eyebrow {
  display: block;
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 5px;
  color: #A88148;
  margin-bottom: 14px;
}

.new-head-title {
  font-size: 36px;
  font-weight: 300;
  letter-spacing: 6px;
  color: #1a1a1a;
  margin: 0 0 18px 0;
}

.new-head-rule {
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

.new-head-sub {
  font-size: 14px;
  color: #888;
  letter-spacing: 0.5px;
  margin: 0;
}

/* ── Bán chạy grid ──────────────────────────────────────────── */
.products-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}

@media (max-width: 1200px) {
  .products-grid { grid-template-columns: repeat(3, 1fr); }
}
@media (max-width: 768px) {
  .products-grid { grid-template-columns: repeat(2, 1fr); gap: 16px; }
}
@media (max-width: 480px) {
  .products-grid { grid-template-columns: 1fr; }
}

/* ── Carousel ─────────────────────────────────────────────── */
.carousel-wrap {
  position: relative;
  display: flex;
  align-items: center;
  gap: 12px;
}

.carousel-outer {
  overflow: hidden;
  flex: 1;
}

.carousel-track {
  display: flex;
  gap: 24px;
  will-change: transform;
}

.carousel-track > * {
  flex: 0 0 var(--card-w, 280px);
  width: var(--card-w, 280px);
}

.carousel-arrow {
  flex-shrink: 0;
  width: 44px;
  height: 44px;
  border-radius: 50%;
  border: 1.5px solid #d4b483;
  background: white;
  color: #A88148;
  font-size: 26px;
  line-height: 1;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background 0.22s, color 0.22s, border-color 0.22s, box-shadow 0.22s;
  box-shadow: 0 2px 8px rgba(168, 129, 72, 0.12);
}

.carousel-arrow:hover {
  background: #A88148;
  color: white;
  border-color: #A88148;
  box-shadow: 0 4px 16px rgba(168, 129, 72, 0.28);
}

@media (max-width: 768px) {
  .hero-title {
    font-size: 36px;
    letter-spacing: 4px;
  }

  .banner-grid {
    grid-template-columns: 1fr;
  }

  .container {
    padding: 0 20px;
  }

  .hero-arrow {
    width: 40px;
    height: 40px;
    font-size: 24px;
  }
}

@media (max-width: 480px) {
  .hero-title {
    font-size: 28px;
  }
}

/* ── Bán chạy Section ─────────────────────────────────── */
.bestseller-section {
  padding: 80px 0 60px;
  background: #f5ede0;
}

.hot-head {
  text-align: center;
  margin-bottom: 48px;
}

.hot-head-eyebrow {
  display: block;
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 5px;
  color: #8c6530;
  margin-bottom: 14px;
}

.hot-head-title {
  font-size: 36px;
  font-weight: 300;
  letter-spacing: 6px;
  color: #1a1a1a;
  margin: 0 0 18px 0;
}

.hot-head-rule {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 14px;
  margin-bottom: 14px;
}

.hot-head-rule .rule-line {
  background: linear-gradient(90deg, transparent, #8c6530);
}

.hot-head-rule .rule-line:last-child {
  background: linear-gradient(90deg, #8c6530, transparent);
}

.hot-head-rule .rule-diamond {
  color: #8c6530;
}

.hot-head-sub {
  font-size: 14px;
  color: #7a5c35;
  letter-spacing: 0.5px;
  margin: 0;
}

.section-footer {
  display: flex;
  justify-content: center;
  margin-top: 48px;
}

.view-all-btn {
  background: transparent;
  border: 1.5px solid #A88148;
  color: #A88148;
  padding: 12px 40px;
  font-size: 14px;
  font-weight: 600;
  letter-spacing: 1px;
  transition: all 0.3s;
}

.view-all-btn:hover {
  background: #A88148;
  color: white;
}

/* section-title dùng cho DGG + Voucher */
.section-title {
  text-align: center;
  font-size: 32px;
  font-weight: 300;
  letter-spacing: 4px;
  margin: 0 0 40px 0;
  color: #1a1a1a;
}

/* ── Promo / DGG Section ──────────────────────────────── */
.promo-section {
  padding: 80px 0;
  background: linear-gradient(135deg, #1a1a1a 0%, #2d2d2d 100%);
}

.promo-section .section-title.light {
  color: white;
}

.promo-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 24px;
  margin-top: 48px;
}

.promo-card {
  background: white;
  border-radius: 16px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  flex-direction: column;
}

.promo-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 16px 40px rgba(0, 0, 0, 0.3);
}

.promo-img-wrap {
  position: relative;
  height: 200px;
  overflow: hidden;
}

.promo-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.4s;
}

.promo-card:hover .promo-img {
  transform: scale(1.08);
}

.promo-discount-badge {
  position: absolute;
  top: 16px;
  right: 16px;
  background: #ef4444;
  color: white;
  font-size: 18px;
  font-weight: 800;
  padding: 8px 16px;
  border-radius: 12px;
}

.promo-info {
  padding: 20px;
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.promo-name {
  font-size: 18px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0;
}

.promo-desc {
  font-size: 13px;
  color: #666;
  margin: 0;
}

.countdown {
  margin-top: 12px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.countdown-label {
  font-size: 12px;
  color: #888;
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.countdown-boxes {
  display: flex;
  align-items: center;
  gap: 8px;
}

.countdown-box {
  background: #1a1a1a;
  color: white;
  border-radius: 8px;
  padding: 8px 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  min-width: 52px;
}

.countdown-num {
  font-size: 22px;
  font-weight: 800;
  font-variant-numeric: tabular-nums;
  line-height: 1;
}

.countdown-unit {
  font-size: 10px;
  color: #aaa;
  margin-top: 2px;
  text-transform: uppercase;
}

.countdown-sep {
  font-size: 24px;
  font-weight: 800;
  color: #A88148;
  line-height: 1;
}

@media (max-width: 768px) {
  .promo-grid {
    grid-template-columns: 1fr;
  }
}
</style>
