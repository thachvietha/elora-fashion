<script setup lang="ts">
import { onMounted, onUnmounted, ref } from 'vue'
import { Client } from '@stomp/stompjs'
import SockJS from 'sockjs-client'
import { useAuthStore, useGiaoCaStore } from '@/store'
import { VITE_BASE_URL_CLIENT_SOCKET } from '@/constants/url'
import { local } from '@/utils'
import { getChuaXemKetCa } from '@/service/api/admin/giaoca'
import type { GiaoCaResponse } from '@/service/api/admin/giaoca'
import ThongBaoKetCaModal from '@/views/admin/banhang/modal/ThongBaoKetCaModal.vue'

const WS_URL = `${VITE_BASE_URL_CLIENT_SOCKET}/ws`
const giaoCaStore = useGiaoCaStore()
const authStore = useAuthStore()
let pollingInterval: ReturnType<typeof setInterval> | null = null
let pollingFetchInterval: ReturnType<typeof setInterval> | null = null
let stompClient: Client | null = null
let shiftSubscriptions: Array<{ unsubscribe: () => void }> = []

const showThongBaoKetCa = ref(false)
const thongBaoShiftData = ref<GiaoCaResponse | null>(null)

async function checkChuaXemKetCa() {
  if (!authStore.isLogin || authStore.userRole !== 'STAFF')
    return
  try {
    const res = await getChuaXemKetCa()
    const responseBody: unknown = res.data
    const actualData = (
      responseBody && typeof responseBody === 'object' && 'data' in responseBody
        ? (responseBody as { data?: unknown }).data
        : responseBody
    ) as GiaoCaResponse | null
    if (actualData && actualData.id) {
      thongBaoShiftData.value = actualData
      showThongBaoKetCa.value = true
    }
    else {
      thongBaoShiftData.value = null
      showThongBaoKetCa.value = false
    }
  }
  catch {
    // Silently ignore
  }
}

async function refreshShiftFromSocket() {
  // WebSocket chỉ báo có thay đổi; dữ liệu ca luôn lấy lại qua API có xác thực.
  await Promise.all([
    giaoCaStore.fetchShift(),
    checkChuaXemKetCa(),
  ])
}

function handleAcknowledged() {
  showThongBaoKetCa.value = false
  thongBaoShiftData.value = null
  giaoCaStore.fetchShift()
}

function connectShiftSocket() {
  if (stompClient || !authStore.isLogin || authStore.userRole !== 'STAFF')
    return

  stompClient = new Client({
    webSocketFactory: () => new (SockJS as any)(WS_URL),
    reconnectDelay: 5000,
    heartbeatIncoming: 4000,
    heartbeatOutgoing: 4000,
    connectHeaders: {
      Authorization: `Bearer ${local.get('accessToken') ?? ''}`,
    },
    onConnect: () => {
      shiftSubscriptions.forEach(subscription => subscription.unsubscribe())
      shiftSubscriptions = [
        stompClient!.subscribe('/topic/giao-ca', () => {
          void refreshShiftFromSocket()
        }),
      ]
    },
    onStompError: (frame) => {
      console.error('Giao ca STOMP error', frame.headers.message)
    },
  })

  stompClient.activate()
}

function disconnectShiftSocket() {
  shiftSubscriptions.forEach(subscription => subscription.unsubscribe())
  shiftSubscriptions = []
  void stompClient?.deactivate()
  stompClient = null
}

onMounted(() => {
  giaoCaStore.fetchShift()
  connectShiftSocket()
  // Check ngay khi mount (đăng nhập vào / reload trang)
  checkChuaXemKetCa()
  // Tick đồng hồ nội bộ mỗi 10s → computed isBeforeShiftTime tự update
  pollingInterval = setInterval(() => {
    giaoCaStore.tickTime()
  }, 10 * 1000)
  // Re-fetch API mỗi 60s để đồng bộ trạng thái mới nhất từ server
  pollingFetchInterval = setInterval(() => {
    giaoCaStore.fetchShift()
  }, 60 * 1000)
})

onUnmounted(() => {
  if (pollingInterval)
    clearInterval(pollingInterval)
  if (pollingFetchInterval)
    clearInterval(pollingFetchInterval)
  disconnectShiftSocket()
  giaoCaStore.resetShift()
})
</script>

<template>
  <!-- Component này chạy ngầm, track state + hiển thị modal thông báo kết ca -->
  <ThongBaoKetCaModal
    v-model:show="showThongBaoKetCa"
    :shift-data="thongBaoShiftData"
    @acknowledged="handleAcknowledged"
  />
</template>
