<script setup lang="ts">
import { useAppStore } from '@/store'

const router = useRouter()
const route = useRoute()
const routes = computed(() => {
  const matched = [...route.matched]
  if (route.meta?.activeMenu) {
    const parentRoute = router.getRoutes().find(r => r.path === route.meta.activeMenu)
    if (parentRoute && matched.length > 0 && !matched.some(r => r.path === parentRoute.path)) {
      matched.splice(matched.length - 1, 0, parentRoute as any)
    }
  }
  return matched
})
const appStore = useAppStore()
</script>

<template>
  <TransitionGroup
    v-if="appStore.showBreadcrumb"
    name="list"
    tag="ul"
    style="display: flex; gap: 1em"
  >
    <n-el
      v-for="item in routes"
      :key="item.path"
      tag="li"
      style="color: var(--text-color-2); transition: 0.3s var(--cubic-bezier-ease-in-out)"
      class="flex-center gap-2 cursor-pointer split"
      @click="router.push(item.path)"
    >
      <nova-icon v-if="appStore.showBreadcrumbIcon" :icon="item.meta.icon" />
      <span class="whitespace-nowrap">{{ $t(`route.${String(item.name)}`, item.meta.title) }}</span>
    </n-el>
  </TransitionGroup>
</template>

<style lang="scss">
.split:not(:first-child)::before {
  content: '/';
  padding-right: 0.6em;
}

.list-move,
.list-enter-active,
.list-leave-active {
  transition: all 0.3s ease;
}

.list-enter-from,
.list-leave-to {
  opacity: 0;
  transform: translateX(-30px);
}

.list-leave-active {
  position: absolute;
}
</style>
