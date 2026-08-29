<script setup lang="ts">
import { ref, computed, onMounted, h } from 'vue'
import { useRouter } from 'vue-router'
import { NIcon, NDropdown, NBadge, NInput, NAvatar } from 'naive-ui'
import { ShoppingCart, Menu } from '@vicons/carbon'
import { SearchOutline as Search, PersonOutline as User, LogOutOutline, PersonCircleOutline, CubeOutline, LogInOutline, SparklesOutline } from '@vicons/ionicons5'
import { useCustomerAuthStore } from '@/store/customerAuth'
import { useCartStore } from '@/store/customer/useCart'
import AuthModal from './AuthModal.vue'
const router = useRouter()
const authStore = useCustomerAuthStore()
const showAuthModal = ref(false)
const authModalTab = ref<'login' | 'register'>('login')
const hideAuthTab = ref(false)
const searchKeyword = ref('')
const cartStore = useCartStore()
const cartCount = computed(() => cartStore.totalItemsCount)
const isMenuOpen = ref(false)

// Logo image
const logoImage = new URL('@/assets/logo_datn.png', import.meta.url).href

const menuItems = [
  { label: 'Trang chủ', key: 'home', path: '/customer/home' },
  { label: 'Sản phẩm', key: 'products', path: '/customer/products' },
  { label: 'Gợi ý', key: 'recommend', action: 'openGoiY' },
  { label: 'Tin tức', key: 'news', path: '/customer/tin-tuc' },
  { label: 'Tra cứu đơn hàng', key: 'order-lookup', path: '/customer/tra-cuu-don-hang' },
  { label: 'Liên hệ', key: 'contact', path: '/customer/lien-he' },
]

const renderIcon = (icon: any) => {
  return () => {
    return h(NIcon, null, {
      default: () => h(icon)
    })
  }
}

// Fetch user info when header loads
onMounted(() => {
  if (authStore.isLogin) {
    authStore.getCustomerInfo()
  }
})

const userMenuOptions = computed(() => {
  if (authStore.isLogin) {
    return [
      {
        key: 'header',
        type: 'render',
        render: () => {
          const userName = authStore.userInfo?.hoVaTen || 'Khách hàng'
          const userContact = authStore.userInfo?.email || authStore.userInfo?.soDienThoai || ''
          const avatar = authStore.userInfo?.anhKhachHang || ''
          return h(
            'div',
            {
              style: 'display: flex; align-items: center; padding: 12px 16px; border-bottom: 1px solid #f0f0f0;'
            },
            [
              avatar ? h('img', {
                src: avatar,
                referrerpolicy: 'no-referrer',
                style: 'width: 40px; height: 40px; border-radius: 50%; object-fit: cover; margin-right: 12px; border: 1.5px solid #A88148; flex-shrink: 0;'
              }) : h(NAvatar, {
                round: true,
                style: 'margin-right: 12px; background-color: #f5ecd9; color: #A88148;',
                size: 'large'
              }, { default: () => userName.charAt(0).toUpperCase() }),
              h('div', null, [
                h('div', { style: 'font-weight: 600; color: #333;' }, userName),
                h('div', { style: 'font-size: 12px; color: #888;' }, userContact)
              ])
            ]
          )
        }
      },
      { label: 'Tài khoản của tôi', key: 'profile', icon: renderIcon(PersonCircleOutline) },
      { label: 'Đơn hàng của tôi', key: 'orders', icon: renderIcon(CubeOutline) },
      { type: 'divider', key: 'd1' },
      { label: 'Đăng xuất', key: 'logout', icon: renderIcon(LogOutOutline) },
    ]
  }

  return [
    { label: 'Đăng nhập', key: 'login', icon: renderIcon(LogInOutline) },
    { label: 'Đăng ký mới', key: 'register', icon: renderIcon(PersonCircleOutline) },
  ]
})

let searchTimeout: any = null

function handleSearch(e: any) {
  const isEnter = e?.key === 'Enter'
  if (searchTimeout) clearTimeout(searchTimeout)

  if (isEnter) {
    executeSearch()
  } else {
    searchTimeout = setTimeout(executeSearch, 500)
  }
}

function executeSearch() {
  const keyword = searchKeyword.value.trim()
  const currentPath = router.currentRoute.value.path
  
  if (keyword) {
    if (currentPath === '/customer/home' || currentPath === '/customer/products') {
      router.replace(`${currentPath}?search=${encodeURIComponent(keyword)}`)
    } else {
      router.push(`/customer/products?search=${encodeURIComponent(keyword)}`)
    }
  } else {
    if (currentPath === '/customer/home' || currentPath === '/customer/products') {
      router.replace(currentPath)
    }
  }
}

function handleNavClick(item: any) {
  if (item.action === 'openGoiY') {
    navigateTo('/customer/goi-y')
  } else if (item.path) {
    navigateTo(item.path)
  }
}

function handleUserMenuSelect(key: string) {
  if (key === 'login') {
    authModalTab.value = 'login'
    hideAuthTab.value = true   // chỉ hiện form login, ẩn tab switcher
    showAuthModal.value = true
  } else if (key === 'register') {
    authModalTab.value = 'register'
    hideAuthTab.value = true  // nhảy thẳng vào form đăng ký, ẩn tab switcher
    showAuthModal.value = true
  } else if (key === 'logout') {
    authStore.logout()
  } else if (key === 'profile') {
    navigateTo('/customer/taikhoan')
  } else if (key === 'orders') {
    navigateTo('/customer/donhang')
  }
}

function navigateTo(path: string) {
  router.push(path)
}
</script>

<template>
  <header class="customer-header">
    <!-- Main Header -->
    <div class="main-header">
      <div class="container">
        <div class="header-content">
          <!-- Logo -->
          <div class="logo" @click="navigateTo('/customer/home')">
            <img :src="logoImage" alt="Elora Fashion" class="logo-img" />
          </div>

          <!-- Desktop Navigation -->
          <nav class="desktop-nav">
            <a
              v-for="item in menuItems"
              :key="item.key"
              class="nav-link"
              :class="{ 
                'active': $route.path === item.path || (item.key === 'home' && $route.path === '/customer')
              }"
              @click="handleNavClick(item)"
            >
              {{ item.label }}
            </a>
          </nav>

          <!-- Search & Actions -->
          <div class="header-actions">
            <!-- Search Box -->
            <div class="search-box">
              <NInput
                v-model:value="searchKeyword"
                placeholder="Tìm kiếm sản phẩm..."
                clearable
                @input="handleSearch"
                @keyup.enter="handleSearch"
              >
                <template #prefix>
                  <NIcon :component="Search" />
                </template>
              </NInput>
            </div>

            <!-- Cart -->
            <div id="cart-icon-btn" class="action-btn" @click="navigateTo('/customer/cart')">
              <NBadge :value="cartCount" :max="99">
                <NIcon :component="ShoppingCart" :size="24" />
              </NBadge>
            </div>

            <!-- User Menu -->
            <NDropdown
              :options="userMenuOptions"
              placement="bottom-end"
              trigger="click"
              @select="handleUserMenuSelect"
              :style="{ width: authStore.isLogin ? '260px' : '200px', borderRadius: '12px', padding: '8px 0' }"
            >
              <div class="user-action-btn" :class="{ 'active': authStore.isLogin }">
                <template v-if="authStore.isLogin">
                  <img 
                    v-if="authStore.userInfo?.anhKhachHang"
                    :src="authStore.userInfo?.anhKhachHang"
                    referrerpolicy="no-referrer"
                    style="width: 28px; height: 28px; border-radius: 50%; object-fit: cover; border: 1.5px solid #A88148; flex-shrink: 0;"
                  />
                  <NAvatar 
                    v-else
                    round 
                    size="small" 
                    style="background-color: transparent; color: #A88148; font-weight: bold; border: 1.5px solid #A88148; flex-shrink: 0;"
                  >
                    {{ authStore.userInfo?.hoVaTen ? authStore.userInfo.hoVaTen.charAt(0).toUpperCase() : 'K' }}
                  </NAvatar>
                  <span class="user-text">Chào, {{ authStore.userInfo && authStore.userInfo.hoVaTen ? authStore.userInfo.hoVaTen.split(' ').pop() : 'Bạn' }}</span>
                </template>
                <template v-else>
                  <NIcon :component="User" :size="24" />
                  <span class="user-text">Đăng nhập / Đăng ký</span>
                </template>
              </div>
            </NDropdown>

            <!-- Mobile Menu Toggle -->
            <div class="mobile-menu-btn" @click="isMenuOpen = !isMenuOpen">
              <NIcon :component="Menu" :size="24" />
            </div>
          </div>
        </div>

        <!-- Mobile Navigation -->
        <nav v-if="isMenuOpen" class="mobile-nav">
          <a
            v-for="item in menuItems"
            :key="item.key"
            class="mobile-nav-link"
            :class="{ 
              'active': $route.path === item.path || (item.key === 'home' && $route.path === '/customer')
            }"
            @click="handleNavClick(item)"
          >
            {{ item.label }}
          </a>
        </nav>
      </div>
    </div>

    <!-- Auth Modal -->
    <AuthModal v-model:show="showAuthModal" :initial-tab="authModalTab" :hide-tab="hideAuthTab"></AuthModal>
  </header>
</template>

<style scoped>
.customer-header {
  position: sticky;
  top: 0;
  z-index: 1000;
  background: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

/* Main Header */
.main-header {
  background: white;
  padding: 16px 0;
}

.container {
  max-width: 1280px;
  margin: 0 auto;
  padding: 0 24px;
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 32px;
}

.logo {
  display: flex;
  align-items: center;
  cursor: pointer;
  transition: transform 0.2s;
}

.logo:hover {
  transform: scale(1.02);
}

.logo-img {
  height: 75px;
  width: auto;
}

.desktop-nav {
  display: flex;
  align-items: center;
  gap: 32px;
  flex: 1;
}

.nav-link {
  color: #333;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  position: relative;
  padding: 8px 0;
  transition: color 0.2s;
  white-space: nowrap;
}

.nav-link:hover, .nav-link.active {
  color: #A88148;
}


.nav-link::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 0;
  height: 2px;
  background: #A88148;
  transition: width 0.3s;
}

.nav-link:hover::after, .nav-link.active::after {
  width: 100%;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.search-box {
  width: 280px;
}

:deep(.n-input) {
  border-radius: 24px;
  border-color: #e5e7eb;
}

:deep(.n-input:hover) {
  border-color: #A88148;
}

:deep(.n-input.n-input--focus) {
  border-color: #A88148;
  box-shadow: 0 0 0 2px rgba(168, 129, 72, 0.1);
}

.action-btn {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  border-radius: 50%;
  transition: all 0.2s;
  color: #333;
}

.action-btn.active {
  background: #f5ecd9;
  color: #A88148;
}

.action-btn:hover {
  background: #f5ecd9;
  color: #A88148;
}

.user-action-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 12px;
  cursor: pointer;
  border-radius: 24px;
  transition: all 0.2s;
  color: #333;
}

.user-action-btn.active {
  background: #f5ecd9;
  color: #A88148;
}

.user-action-btn:hover {
  background: #f5ecd9;
  color: #A88148;
}

.user-text {
  font-size: 14px;
  font-weight: 500;
  white-space: nowrap;
}

.mobile-menu-btn {
  display: none;
  width: 40px;
  height: 40px;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  border-radius: 8px;
  transition: all 0.2s;
}

.mobile-menu-btn:hover {
  background: #f5ecd9;
  color: #A88148;
}

.mobile-nav {
  display: none;
  flex-direction: column;
  gap: 8px;
  padding: 16px 0;
  border-top: 1px solid #e5e7eb;
  margin-top: 16px;
}

.mobile-nav-link {
  color: #333;
  font-size: 15px;
  font-weight: 600;
  padding: 12px 16px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}

.mobile-nav-link:hover, .mobile-nav-link.active {
  background: #f5ecd9;
  color: #A88148;
}

@media (max-width: 968px) {
  .desktop-nav {
    display: none;
  }

  .search-box {
    width: 200px;
  }

  .mobile-menu-btn {
    display: flex;
  }

  .mobile-nav {
    display: flex;
  }

  .top-left,
  .top-right {
    font-size: 11px;
  }

  .top-right {
    display: none;
  }
}

@media (max-width: 640px) {
  .search-box {
    display: none;
  }

  .logo-name {
    font-size: 20px;
  }

  .logo-icon {
    width: 40px;
    height: 40px;
    font-size: 24px;
  }
}
</style>
