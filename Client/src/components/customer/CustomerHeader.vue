<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { NIcon, NDropdown, NBadge, NInput } from 'naive-ui'
import { ShoppingCart, Menu } from '@vicons/carbon'
import { SearchOutline as Search, PersonOutline as User } from '@vicons/ionicons5'
import { useCartStore } from '@/store/customer/useCart'

const router = useRouter()
const cartStore = useCartStore()
const searchKeyword = ref('')
const cartCount = computed(() => cartStore.totalItemsCount)
const isMenuOpen = ref(false)

// Logo image
const logoImage = new URL('@/assets/logo_datn.png', import.meta.url).href

const menuItems = [
  { label: 'Trang chủ', key: 'home', path: '/customer/home' },
  { label: 'Sản phẩm', key: 'products', path: '/customer/products' },
  { label: 'Săn Voucher', key: 'vouchers', path: '/customer/vouchers' },
  { label: 'Lịch sử đơn hàng', key: 'orders', path: '/customer/orders' },
]

const userMenuOptions = [
  { label: 'Tài khoản của tôi', key: 'profile' },
  { label: 'Đơn hàng của tôi', key: 'orders' },
  { label: 'Đăng xuất', key: 'logout' },
]

function handleSearch() {
  const keyword = searchKeyword.value.trim()
  if (keyword) {
    if (router.currentRoute.value.path === '/customer/home') {
      router.push(`/customer/home?search=${encodeURIComponent(keyword)}`)
    } else {
      router.push(`/customer/products?search=${encodeURIComponent(keyword)}`)
    }
  } else {
    if (router.currentRoute.value.path === '/customer/home') {
      router.push('/customer/home')
    } else if (router.currentRoute.value.path === '/customer/products') {
      router.push('/customer/products')
    }
  }
}

function handleUserMenuSelect(key: string) {
  if (key === 'profile') {
    router.push('/customer/account')
  } else if (key === 'orders') {
    router.push('/customer/orders')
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
              @click="navigateTo(item.path)"
            >
              {{ item.label }}
            </a>
          </nav>

          <!-- Search & Actions -->
          <div class="header-actions">
            <!-- Search -->
            <div class="search-box">
              <NInput
                v-model:value="searchKeyword"
                placeholder="Tìm kiếm sản phẩm..."
                size="medium"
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
              @select="handleUserMenuSelect"
            >
              <div class="action-btn">
                <NIcon :component="User" :size="24" />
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
            @click="navigateTo(item.path)"
          >
            {{ item.label }}
          </a>
        </nav>
      </div>
    </div>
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
}

.nav-link:hover {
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

.nav-link:hover::after {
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

.action-btn:hover {
  background: #f5ecd9;
  color: #A88148;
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

.mobile-nav-link:hover {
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
