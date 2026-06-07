<script setup lang="ts">
import { onMounted, onUnmounted } from 'vue'
import { Client } from '@stomp/stompjs'
import SockJS from 'sockjs-client'
import { useAuthStore, useGiaoCaStore } from '@/store'
import { VITE_BASE_URL_CLIENT_SOCKET } from '@/constants/url'
import { local } from '@/utils'

const WS_URL = `${VITE_BASE_URL_CLIENT_SOCKET}/ws`
const giaoCaStore = useGiaoCaStore()
const authStore = useAuthStore()
let pollingInterval: any = null
let pollingFetchInterval: any = null
let stompClient: Client | null = null
let shiftSubscriptions: Array<{ unsubscribe: () => void }> = []

function refreshShiftFromSocket() {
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
  <!-- Component này chạy ngầm, không render UI, chỉ gắn vào AppMain để track state -->
  <span style="display:none"></span>
</template>
