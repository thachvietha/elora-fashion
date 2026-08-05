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
  <div class="h-[100px] flex items-center justify-center cursor-pointer p-x-2 pb-2" @click="router.push('/')">
    <img src="@/assets/logo_datn.png" class="h-[75px] max-w-full object-contain transition-all duration-300" />
  </div>
</template>

<style scoped></style>
