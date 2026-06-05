<script setup lang="ts">
import { onMounted, onUnmounted } from 'vue'
import { useGiaoCaStore } from '@/store'

const giaoCaStore = useGiaoCaStore()
let pollingInterval: any = null

onMounted(() => {
  giaoCaStore.fetchShift()
  pollingInterval = setInterval(() => {
    giaoCaStore.tickTime()
  }, 10 * 1000) // check mỗi 10 giây
})

onUnmounted(() => {
  if (pollingInterval) {
    clearInterval(pollingInterval)
  }
})
</script>

<template>
  <!-- Component này chạy ngầm, không render UI, chỉ gắn vào AppMain để track state -->
  <span style="display:none"></span>
</template>
