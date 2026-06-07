<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { NButton, NModal, NIcon } from 'naive-ui'
import { CloseOutline } from '@vicons/ionicons5'
import CustomerLayout from '@/components/customer/CustomerLayout.vue'

const router = useRouter()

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

// Products with 2 images for hover effect
const products = ref([
  {
    id: 1,
    name: 'Áo Sơ Mi Oxford Trắng',
    price: 450000,
    originalPrice: 600000,
    images: [
      new URL('@/assets/ao-so-mi-trang-co-y.webp', import.meta.url).href,
      new URL('@/assets/ao_so_mi_peplum_d5820d1195ac47eabb17aa42e52eba5a.jpg', import.meta.url).href,
    ],
    description: 'Áo sơ mi Oxford cao cấp, chất liệu cotton 100%, phù hợp cho công sở và dạo phố.',
  },
  {
    id: 2,
    name: 'Áo Sơ Mi Kẻ Caro Xanh',
    price: 380000,
    originalPrice: 500000,
    images: [
      new URL('@/assets/_1_lynn_-1740553576-280-width780height1040.jpg', import.meta.url).href,
      new URL('@/assets/_2__-1740553503-834-width780height1040.jpg', import.meta.url).href,
    ],
    description: 'Họa tiết caro trẻ trung, năng động, chất vải thoáng mát.',
  },
  {
    id: 3,
    name: 'Áo Sơ Mi Lụa Premium',
    price: 850000,
    originalPrice: 1200000,
    images: [
      new URL('@/assets/17e084f37b9ba011ac3706c2d4e470eb.jpg', import.meta.url).href,
      new URL('@/assets/20150924_f4bf355f6db0f8bde07c8229e0242ce6_1443065041.jpg', import.meta.url).href,
    ],
    description: 'Lụa cao cấp, mềm mại, sang trọng, phù hợp cho các dịp quan trọng.',
  },
  {
    id: 4,
    name: 'Áo Sơ Mi Cotton Cao Cấp',
    price: 520000,
    originalPrice: 700000,
    images: [
      new URL('@/assets/39049638_2102566740006926_5862880974676688896_n_1024x1024.jpg', import.meta.url).href,
      new URL('@/assets/5113037804_M1-scaled.jpg', import.meta.url).href,
    ],
    description: 'Cotton cao cấp, thấm hút tốt, thoải mái cả ngày dài.',
  },
  {
    id: 5,
    name: 'Áo Sơ Mi Họa Tiết',
    price: 420000,
    originalPrice: 550000,
    images: [
      new URL('@/assets/6b7fd7dad53d620823a5741b272fdfc6.jpg', import.meta.url).href,
      new URL('@/assets/ace2_iypetiu8758463.webp', import.meta.url).href,
    ],
    description: 'Họa tiết độc đáo, nổi bật, thể hiện cá tính riêng.',
  },
  {
    id: 6,
    name: 'Áo Sơ Mi Denim',
    price: 480000,
    originalPrice: 650000,
    images: [
      new URL('@/assets/new_denim_19_l_n_43ed4c51a66b4501988a42124c639dff_grande.jpeg', import.meta.url).href,
      new URL('@/assets/e5a8016b486ed60402df8cc05090830b-400x600.jpg', import.meta.url).href,
    ],
    description: 'Denim bền đẹp, phong cách casual, dễ phối đồ.',
  },
  {
    id: 7,
    name: 'Áo Sơ Mi Linen',
    price: 390000,
    originalPrice: 520000,
    images: [
      new URL('@/assets/web.arc4080-1_b16f0e09430d4c75b8b354c720bf1a28_master.jpg', import.meta.url).href,
      new URL('@/assets/images.jpg', import.meta.url).href,
    ],
    description: 'Linen thoáng mát, phù hợp cho mùa hè, thân thiện môi trường.',
  },
  {
    id: 8,
    name: 'Áo Sơ Mi Oversize',
    price: 460000,
    originalPrice: 600000,
    images: [
      new URL('@/assets/Cac-mau-ao-so-mi-nam-dep-ke-soc.jpeg', import.meta.url).href,
      new URL('@/assets/ao-so-mi-trang-co-y.webp', import.meta.url).href,
    ],
    description: 'Form oversize thời thượng, thoải mái, phong cách streetwear.',
  },
])

// Quick View Modal
const showQuickView = ref(false)
const selectedProduct = ref<any>(null)
const quickViewImageIndex = ref(0)

function openQuickView(product: any) {
  selectedProduct.value = product
  quickViewImageIndex.value = 0
  showQuickView.value = true
}

function closeQuickView() {
  showQuickView.value = false
  setTimeout(() => {
    selectedProduct.value = null
  }, 300)
}

// Cart animation
const cartAnimating = ref(false)

function addToCart(product: any, event: MouseEvent) {
  event.stopPropagation()
  cartAnimating.value = true
  
  // Create flying element
  const button = event.target as HTMLElement
  const rect = button.getBoundingClientRect()
  const flyingDiv = document.createElement('div')
  flyingDiv.style.cssText = `
    position: fixed;
    left: ${rect.left}px;
    top: ${rect.top}px;
    width: 50px;
    height: 50px;
    background: #A88148;
    border-radius: 50%;
    z-index: 9999;
    pointer-events: none;
    transition: all 0.8s cubic-bezier(0.25, 0.46, 0.45, 0.94);
  `
  document.body.appendChild(flyingDiv)
  
  setTimeout(() => {
    const cart = document.querySelector('.action-btn .n-badge')
    if (cart) {
      const cartRect = cart.getBoundingClientRect()
      flyingDiv.style.left = cartRect.left + 'px'
      flyingDiv.style.top = cartRect.top + 'px'
      flyingDiv.style.transform = 'scale(0)'
      flyingDiv.style.opacity = '0'
    }
  }, 10)
  
  setTimeout(() => {
    document.body.removeChild(flyingDiv)
    cartAnimating.value = false
  }, 800)
}

function formatPrice(price: number) {
  return new Intl.NumberFormat('vi-VN').format(price) + 'đ'
}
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

      <!-- Hero Navigation -->
      <div class="hero-nav">
        <button class="hero-arrow prev" @click="prevHero">‹</button>
        <button class="hero-arrow next" @click="nextHero">›</button>
        <div class="hero-dots">
          <span 
            v-for="(_, index) in heroImages" 
            :key="index"
            class="hero-dot"
            :class="{ active: index === currentHeroIndex }"
            @click="setHeroIndex(index)"
          ></span>
        </div>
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
        <h2 class="section-title animate-on-scroll">SẢN PHẨM MỚI NHẤT</h2>
        <div class="products-grid">
          <div
            v-for="(product, index) in products"
            :key="product.id"
            class="product-item animate-on-scroll"
            :style="{ animationDelay: `${index * 0.1}s` }"
          >
            <div class="product-images" @click="router.push(`/customer/products/${product.id}`)">
              <img :src="product.images[0]" class="product-img main" :alt="product.name" loading="lazy" />
              <img :src="product.images[1]" class="product-img hover" :alt="product.name" loading="lazy" />
              <div class="product-badge">Mới</div>
              <button class="quick-view-btn" @click.stop="openQuickView(product)">
                Xem nhanh
              </button>
            </div>
            <div class="product-info">
              <h3 class="product-name">{{ product.name }}</h3>
              <div class="product-price">
                <span class="price-current">{{ formatPrice(product.price) }}</span>
                <span class="price-old">{{ formatPrice(product.originalPrice) }}</span>
              </div>
              <button class="add-to-cart-btn" @click="addToCart(product, $event)">
                Thêm vào giỏ
              </button>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- Quick View Modal -->
    <NModal
      v-model:show="showQuickView"
      preset="card"
      :style="{ width: '90%', maxWidth: '900px' }"
      title=" "
      :bordered="false"
      :segmented="{
        content: true,
        footer: false
      }"
    >
      <template #header-extra>
        <button class="modal-close" @click="closeQuickView">
          <NIcon :component="CloseOutline" :size="24" />
        </button>
      </template>
      
      <div v-if="selectedProduct" class="quick-view-content">
        <div class="quick-view-images">
          <div class="main-image">
            <img :src="selectedProduct.images[quickViewImageIndex]" :alt="selectedProduct.name" />
          </div>
          <div class="thumbnail-images">
            <img 
              v-for="(img, index) in selectedProduct.images" 
              :key="index"
              :src="img"
              :class="{ active: index === quickViewImageIndex }"
              @click="quickViewImageIndex = index"
              :alt="`${selectedProduct.name} ${index + 1}`"
            />
          </div>
        </div>
        
        <div class="quick-view-info">
          <h2>{{ selectedProduct.name }}</h2>
          <div class="product-price">
            <span class="price-current">{{ formatPrice(selectedProduct.price) }}</span>
            <span class="price-old">{{ formatPrice(selectedProduct.originalPrice) }}</span>
          </div>
          <p class="product-description">{{ selectedProduct.description }}</p>
          
          <div class="product-actions">
            <NButton type="primary" size="large" style="flex: 1" @click="addToCart(selectedProduct, $event)">
              Thêm vào giỏ hàng
            </NButton>
            <NButton size="large" @click="router.push(`/customer/products/${selectedProduct.id}`)">
              Xem chi tiết
            </NButton>
          </div>
        </div>
      </div>
    </NModal>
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
.hero-nav {
  position: absolute;
  bottom: 40px;
  left: 50%;
  transform: translateX(-50%);
  z-index: 3;
  display: flex;
  align-items: center;
  gap: 20px;
}

.hero-arrow {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
  border: 2px solid rgba(255, 255, 255, 0.5);
  color: white;
  font-size: 28px;
  cursor: pointer;
  transition: all 0.3s;
  backdrop-filter: blur(10px);
}

.hero-arrow:hover {
  background: rgba(168, 129, 72, 0.8);
  border-color: #A88148;
  transform: scale(1.1);
}

.hero-dots {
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
  padding: 80px 0;
  background: #fafafa;
}

.container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 40px;
}

.section-title {
  text-align: center;
  font-size: 32px;
  font-weight: 300;
  letter-spacing: 4px;
  margin: 0 0 60px 0;
  color: #1a1a1a;
}

.products-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 30px;
}

.product-item {
  background: white;
  cursor: pointer;
  transition: all 0.3s;
  border-radius: 8px;
  overflow: hidden;
  position: relative;
}

.product-item::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  border: 2px solid #A88148;
  border-radius: 8px;
  opacity: 0;
  transition: opacity 0.3s;
  pointer-events: none;
  z-index: 10;
}

.product-item:hover::before {
  opacity: 1;
}

.product-item:hover {
  transform: translateY(-10px);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
}

.product-images {
  position: relative;
  overflow: hidden;
  aspect-ratio: 3/4;
  background: #f5f5f5;
}

.product-img {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: opacity 0.4s ease;
}

.product-img.hover {
  opacity: 0;
}

.product-item:hover .product-img.hover {
  opacity: 1;
}

.product-badge {
  position: absolute;
  top: 12px;
  right: 12px;
  background: #A88148;
  color: white;
  padding: 6px 16px;
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 1px;
  border-radius: 20px;
  z-index: 2;
  box-shadow: 0 2px 8px rgba(168, 129, 72, 0.3);
  animation: badge-pulse 2s ease-in-out infinite;
}

@keyframes badge-pulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.05);
  }
}

.quick-view-btn {
  position: absolute;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%) translateY(100px);
  background: white;
  color: #1a1a1a;
  border: none;
  padding: 12px 30px;
  font-size: 14px;
  font-weight: 600;
  letter-spacing: 1px;
  cursor: pointer;
  transition: all 0.3s;
  opacity: 0;
  border-radius: 4px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.product-item:hover .quick-view-btn {
  transform: translateX(-50%) translateY(0);
  opacity: 1;
}

.quick-view-btn:hover {
  background: #A88148;
  color: white;
}

.product-info {
  padding: 20px;
}

.product-name {
  font-size: 15px;
  font-weight: 400;
  margin: 0 0 10px 0;
  color: #1a1a1a;
  letter-spacing: 0.5px;
}

.product-price {
  display: flex;
  gap: 12px;
  align-items: center;
  margin-bottom: 12px;
}

.price-current {
  font-size: 16px;
  font-weight: 600;
  color: #A88148;
}

.price-old {
  font-size: 14px;
  color: #999;
  text-decoration: line-through;
}

.add-to-cart-btn {
  width: 100%;
  padding: 10px;
  background: #1a1a1a;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.add-to-cart-btn:hover {
  background: #A88148;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(168, 129, 72, 0.3);
}

/* Loading State */
.product-img {
  background: linear-gradient(
    90deg,
    #f0f0f0 25%,
    #e0e0e0 50%,
    #f0f0f0 75%
  );
  background-size: 200% 100%;
}

.product-img[src] {
  background: none;
}

/* Quick View Modal */
.modal-close {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: none;
  border: none;
  cursor: pointer;
  color: #666;
  transition: all 0.2s;
}

.modal-close:hover {
  color: #A88148;
  transform: rotate(90deg);
}

.quick-view-content {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 40px;
  padding: 20px;
}

.quick-view-images {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.main-image img {
  width: 100%;
  height: auto;
  border-radius: 8px;
}

.thumbnail-images {
  display: flex;
  gap: 12px;
}

.thumbnail-images img {
  width: 80px;
  height: 100px;
  object-fit: cover;
  border-radius: 4px;
  cursor: pointer;
  opacity: 0.6;
  transition: all 0.3s;
  border: 2px solid transparent;
}

.thumbnail-images img:hover {
  opacity: 1;
}

.thumbnail-images img.active {
  opacity: 1;
  border-color: #A88148;
}

.quick-view-info {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.quick-view-info h2 {
  font-size: 28px;
  font-weight: 400;
  margin: 0;
  color: #1a1a1a;
}

.product-description {
  color: #666;
  line-height: 1.6;
  margin: 0;
}

.product-actions {
  display: flex;
  gap: 12px;
  margin-top: auto;
}

/* Responsive */
@media (max-width: 1200px) {
  .products-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .hero-title {
    font-size: 36px;
    letter-spacing: 4px;
  }
  
  .banner-grid {
    grid-template-columns: 1fr;
  }
  
  .products-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 15px;
  }
  
  .container {
    padding: 0 20px;
  }

  .quick-view-content {
    grid-template-columns: 1fr;
    gap: 20px;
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
  
  .products-grid {
    grid-template-columns: 1fr;
  }
}
</style>
