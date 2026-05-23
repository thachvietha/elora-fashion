<script setup lang="ts">
import { useAuthStore } from '@/store'
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'

const authStore = useAuthStore()
const router = useRouter()

onMounted(async () => {
  console.log('Redirecting...', window.location.href)
  const result = await authStore.handleOAuthCallback()
  console.log('OAuth Result:', result)
  const { success } = result
  if (success) {
    router.replace(import.meta.env.VITE_HOME_PATH || '/')
  } else {
    router.replace('/login')
  }
})
</script>

<template>
  <div class="wh-full flex-center">
    <n-spin size="large" />
  </div>
</template>
