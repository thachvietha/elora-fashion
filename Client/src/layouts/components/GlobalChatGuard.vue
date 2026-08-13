<script setup lang="ts">
import { onMounted, onUnmounted, watch } from 'vue'
import { getDanhSachPhienChatChuaNhanTuNhanVien } from '@/api/nhantin.api'
import { useAppStore, useAuthStore } from '@/store'

const authStore = useAuthStore()
const appStore = useAppStore()
let chatPollingInterval: any = null

async function checkPendingChats() {
  if (authStore.userRole !== 'ADMIN' && authStore.userRole !== 'STAFF') return
  try {
    const res = await getDanhSachPhienChatChuaNhanTuNhanVien()
    if (res.data?.success && Array.isArray(res.data?.data)) {
      appStore.hasPendingChats = res.data.data.length > 0
    }
  } catch (e) {
    // ignore
  }
}

onMounted(() => {
  checkPendingChats()
  chatPollingInterval = setInterval(checkPendingChats, 10000)
})

watch(() => appStore.hasPendingChats, (val) => {
  if (val) {
    document.body.classList.add('has-pending-chats')
  } else {
    document.body.classList.remove('has-pending-chats')
  }
})

onUnmounted(() => {
  if (chatPollingInterval) {
    clearInterval(chatPollingInterval)
  }
})
</script>

<template>
  <div />
</template>
