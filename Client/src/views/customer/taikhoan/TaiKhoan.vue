<script setup lang="ts">
import { h } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { NMenu, NIcon, NLayout, NLayoutSider, NLayoutContent } from 'naive-ui'
import { PersonOutline, LockClosedOutline, CubeOutline, HeartOutline } from '@vicons/ionicons5'
import CustomerLayout from '@/components/customer/CustomerLayout.vue'

const router = useRouter()
const route = useRoute()

const renderIcon = (icon: any) => {
  return () => h(NIcon, null, { default: () => h(icon) })
}

const menuOptions = [
  {
    label: 'Hồ sơ của tôi',
    key: 'customerProfile',
    icon: renderIcon(PersonOutline)
  },
  {
    label: 'Đổi mật khẩu',
    key: 'customerChangePassword',
    icon: renderIcon(LockClosedOutline)
  },
  {
    label: 'Đơn hàng của tôi',
    key: 'customerOrders',
    icon: renderIcon(CubeOutline)
  },
  {
    label: 'Sản phẩm yêu thích',
    key: 'customerWishlist',
    icon: renderIcon(HeartOutline)
  }
]

const handleMenuSelect = (key: string) => {
  if (key === 'customerOrders') {
    router.push('/customer/donhang')
  } else if (key === 'customerWishlist') {
    router.push('/customer/yeuthich')
  } else {
    router.push({ name: key })
  }
}
</script>

<template>
  <CustomerLayout>
    <div class="account-container">
      <div class="container">
      <NLayout has-sider class="account-layout" :style="{ backgroundColor: 'transparent' }">
        <NLayoutSider
          width="260"
          class="account-sider"
          :native-scrollbar="false"
          bordered
        >
          <div class="sider-header">
            <h3>Tài khoản của tôi</h3>
          </div>
          <NMenu
            :value="route.name as string"
            :options="menuOptions"
            @update:value="handleMenuSelect"
            class="account-menu"
          />
        </NLayoutSider>
        <NLayoutContent class="account-content" :native-scrollbar="false">
          <div class="content-wrapper">
            <router-view v-slot="{ Component }">
              <transition name="fade-slide" mode="out-in">
                <component :is="Component" />
              </transition>
            </router-view>
          </div>
        </NLayoutContent>
      </NLayout>
    </div>
  </div>
  </CustomerLayout>
</template>

<style scoped>
.account-container {
  padding: 40px 0;
  background-color: #f9fafb;
  min-height: calc(100vh - 120px);
}

.container {
  max-width: 1280px;
  margin: 0 auto;
  padding: 0 24px;
}

.account-layout {
  gap: 24px;
}

.account-sider {
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.03);
  overflow: hidden;
  border: none !important;
}

.sider-header {
  padding: 24px;
  border-bottom: 1px solid #f0f0f0;
}

.sider-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 700;
  color: #333;
}

.account-menu {
  padding: 12px 0;
}

:deep(.n-menu-item-content) {
  padding-left: 24px !important;
}

:deep(.n-menu-item-content--selected) {
  color: #A88148 !important;
  font-weight: 600;
}

:deep(.n-menu-item-content--selected::before) {
  background-color: #f5ecd9 !important;
  border-right: 3px solid #A88148;
}

:deep(.n-menu-item-content:hover) {
  color: #A88148 !important;
}

.account-content {
  background: transparent;
}

.content-wrapper {
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.03);
  min-height: 500px;
  padding: 32px;
}

/* Transitions */
.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.3s ease;
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateX(10px);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateX(-10px);
}
</style>
