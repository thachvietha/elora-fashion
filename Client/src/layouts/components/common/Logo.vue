<script setup lang="ts">
import { useAppStore } from '@/store'

const router = useRouter()
const appStore = useAppStore()

const name = import.meta.env.VITE_APP_NAME

const hidenLogoText = computed(() => {
  if (['sidebar', 'mixed-sidebar', 'horizontal'].includes(appStore.layoutMode)) {
    return false
  }
  if (['two-column', 'mixed-two-column'].includes(appStore.layoutMode)) {
    return true
  }
  return appStore.collapsed
})
</script>

<template>
  <div
    class="h-180px flex items-center justify-center cursor-pointer p-x-2 pb-4"
    @click="router.push('/')"
  >
    <img
      src="@/assets/logo_datn.png"
      class="h-130px max-w-full object-contain transition-all duration-300"
    />
  </div>
</template>

<style scoped></style>
