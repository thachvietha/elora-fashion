<script setup lang="ts">
import { useAppStore, useAuthStore, useGiaoCaStore, useRouteStore } from '@/store'
import {
  Breadcrumb,
  CollapaseButton,
  GiaoCaAction,
  GlobalGiaoCaGuard,
  GlobalThongBaoGuard,
  Logo,
  MobileDrawer,
  Notices,
  SettingDrawer,
  UserCenter,
  GlobalChatGuard,
} from './components'
import Content from './Content.vue'
import { ProLayout, useLayoutMenu } from 'pro-naive-ui'
import AdminAiWidget from '@/components/admin/AdminAiWidget.vue'

const route = useRoute()
const appStore = useAppStore()
const routeStore = useRouteStore()
const giaoCaStore = useGiaoCaStore()
const authStore = useAuthStore()

const { layoutMode } = storeToRefs(useAppStore())

const displayMenus = computed(() => {
  let baseMenus = routeStore.menus

  if (giaoCaStore.requiresShiftGuard && !giaoCaStore.hasActiveShift) {
    const filterMenus = (menus: any[]) => {
      return menus.map(m => ({ ...m })).filter((menu) => {
        // if (menu.key === '/ban-hang')
        //   return false
        if (menu.children && menu.children.length) {
          menu.children = filterMenus(menu.children)
        }
        return true
      })
    }
    baseMenus = filterMenus(baseMenus)
  }

  const modifyMenus = (menus: any[]) => {
    return menus.map(m => {
      const menu = { ...m }
      if (menu.key === '/nhan-vien-chat') {
        menu.className = appStore.hasPendingChats ? 'blinking-chat-menu' : ''
      }
      if (menu.children && menu.children.length) {
        menu.children = modifyMenus(menu.children)
      }
      return menu
    })
  }

  return modifyMenus(baseMenus)
})

const { layout, activeKey } = useLayoutMenu({
  mode: layoutMode,
  accordion: false,
  menus: displayMenus as any,
})

watch(
  () => route.path,
  () => {
    activeKey.value = routeStore.activeMenu
  },
  { immediate: true },
)

// 移动端抽屉控制
const showMobileDrawer = ref(false)

const sidebarWidth = ref(240)
const sidebarCollapsedWidth = ref(64)

const hasHorizontalMenu = computed(() =>
  ['horizontal', 'mixed-two-column', 'mixed-sidebar'].includes(layoutMode.value),
)

const hidenCollapaseButton = computed(
  () => ['horizontal'].includes(layoutMode.value) || appStore.isMobile,
)

const showInternalAiWidget = computed(() => ['STAFF', 'ADMIN'].includes(authStore.userRole))
</script>

<template>
  <SettingDrawer />
  <ProLayout
    v-model:collapsed="appStore.collapsed" :mode="layoutMode" :is-mobile="appStore.isMobile"
    :show-logo="appStore.showLogo && !appStore.isMobile" :show-footer="appStore.showFooter" :show-tabbar="false"
    nav-fixed show-nav show-sidebar :nav-height="100" :tabbar-height="45" :footer-height="40"
    :sidebar-width="sidebarWidth" :sidebar-collapsed-width="sidebarCollapsedWidth"
  >
    <template #logo>
      <Logo />
    </template>

    <template #nav-left>
      <template v-if="appStore.isMobile">
        <Logo />
      </template>

      <template v-else>
        <div v-if="!hasHorizontalMenu || !hidenCollapaseButton" class="h-full flex-y-center gap-1 p-x-sm">
          <CollapaseButton v-if="!hidenCollapaseButton" />
          <Breadcrumb v-if="!hasHorizontalMenu" />
        </div>
      </template>
    </template>

    <template #nav-center>
      <div class="h-full flex-y-center gap-1">
        <n-menu v-if="hasHorizontalMenu" v-bind="layout.horizontalMenuProps" />
      </div>
    </template>

    <template #nav-right>
      <div class="h-full flex-y-center gap-1 p-x-xl">
        <template v-if="appStore.isMobile">
          <AdminAiWidget v-if="showInternalAiWidget" />
          <GiaoCaAction />
          <n-button quaternary @click="showMobileDrawer = true">
            <template #icon>
              <n-icon size="18">
                <icon-park-outline-hamburger-button />
              </n-icon>
            </template>
          </n-button>
        </template>

        <template v-else>
          <!-- <Search /> -->
          <AdminAiWidget v-if="showInternalAiWidget" />
          <Notices />
          <!-- <FullScreen /> -->
          <!-- <DarkModeSwitch /> -->
          <!-- <LangsSwitch /> -->
          <GiaoCaAction />
          <!-- <Setting /> -->
          <UserCenter />
        </template>
      </div>
    </template>

    <template #sidebar>
      <n-scrollbar class="flex-[1_0_0] hide-n-scrollbar">
        <div class="pt-2 pb-4">
          <n-menu v-bind="layout.verticalMenuProps" :collapsed-width="sidebarCollapsedWidth" />
        </div>
      </n-scrollbar>
    </template>

    <template #sidebar-extra>
      <n-scrollbar class="flex-[1_0_0]">
        <div class="pt-8">
          <n-menu v-bind="layout.verticalExtraMenuProps" :collapsed-width="sidebarCollapsedWidth" />
        </div>
      </n-scrollbar>
    </template>

    <!-- <template #tabbar>
      <TabBar />
    </template> -->

    <template #footer>
      <div class="flex-center h-full">
        {{ appStore.footerText }}
      </div>
    </template>
    <Content />
    <SettingDrawer />

    <MobileDrawer v-model:show="showMobileDrawer">
      <n-menu v-bind="layout.verticalMenuProps" />
    </MobileDrawer>

    <GlobalGiaoCaGuard />
    <GlobalThongBaoGuard />
    <GlobalChatGuard />
  </ProLayout>
</template>

<style scoped>
.hide-scrollbar {
  scrollbar-width: none; /* Firefox */
  -ms-overflow-style: none; /* IE and Edge */
}
.hide-scrollbar::-webkit-scrollbar {
  display: none; /* Chrome, Safari and Opera */
}
:deep(.hide-n-scrollbar .n-scrollbar-rail) {
  display: none !important;
}
:deep(.blinking-chat-menu),
:global(body.has-pending-chats .n-menu-item-content:has(a[href="/nhan-vien-chat"])) {
  position: relative;
}

:deep(.blinking-chat-menu::after),
:global(body.has-pending-chats .n-menu-item-content:has(a[href="/nhan-vien-chat"])::after) {
  content: '';
  position: absolute;
  right: 16px;
  top: 50%;
  transform: translateY(-50%);
  width: 8px;
  height: 8px;
  background-color: #fbbf24;
  border-radius: 50%;
  animation: blink-dot 1s infinite alternate;
}

@keyframes blink-dot {
  0% { opacity: 1; box-shadow: 0 0 6px #fbbf24; }
  100% { opacity: 0.2; box-shadow: none; }
}
</style>
