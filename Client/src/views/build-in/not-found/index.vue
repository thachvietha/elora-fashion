<script setup lang="ts">
import { useAuthStore } from '@/store/auth'

const authStore = useAuthStore()

function backHome() {
  authStore.logout()
}
</script>

<template>
  <div class="flex-col-center h-full">
    <img src="@/assets/svg/error-not-found.svg" alt="" class="w-1/3" />

    <n-button type="primary" @click="backHome">
      {{ $t('app.backHome') }}
    </n-button>
  </div>
</template>
