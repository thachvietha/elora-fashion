<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { Client, type IMessage } from '@stomp/stompjs'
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
  if (!authStore.isLogin || authStore.userRole !== 'STAFF') return
  try {
    const res = await getChuaXemKetCa()
    const data = (res as Record<string, unknown>)?.data as Record<string, unknown> || res
    const actualData = (data?.data as GiaoCaResponse) || (data as GiaoCaResponse)
    if (actualData && actualData.id) {
      thongBaoShiftData.value = actualData
      showThongBaoKetCa.value = true
    }
  } catch (error) {
    // Silently ignore
  }
}

function refreshShiftFromSocket(message?: IMessage) {
  giaoCaStore.fetchShift()

  if (message && message.body) {
    try {
      const data = JSON.parse(message.body)
      // Nếu data trả về là ca đã kết thúc và daXemKetCa = false (tự động/ép buộc đóng)
      if (data && data.id && data.trangThaiGiaoCa === 'DA_KET_CA' && data.daXemKetCa === false) {
        thongBaoShiftData.value = data
        showThongBaoKetCa.value = true
        return // Pop up instantly, skip API fallback
      }
    } catch (e) {
      console.error('Lỗi parse websocket message', e)
    }
  }

  // Backup call API nếu không có message hoặc parse thất bại
  checkChuaXemKetCa()
}

function handleAcknowledged() {
  showThongBaoKetCa.value = false
  thongBaoShiftData.value = null
  giaoCaStore.fetchShift()
}

function connectShiftSocket() {
  if (stompClient || !authStore.isLogin || authStore.userRole !== 'STAFF') return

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
        stompClient!.subscribe('/topic/giao-ca', refreshShiftFromSocket),
      ]

      const employeeId = authStore.userInfo?.id
      if (employeeId) {
        shiftSubscriptions.push(
          stompClient!.subscribe(`/topic/giao-ca/${employeeId}`, refreshShiftFromSocket),
        )
      }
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
  stompClient?.deactivate()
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
  if (pollingInterval) clearInterval(pollingInterval)
  if (pollingFetchInterval) clearInterval(pollingFetchInterval)
  disconnectShiftSocket()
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
