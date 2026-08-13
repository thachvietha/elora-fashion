<script setup lang="ts">
import { onMounted, onUnmounted, watch } from 'vue'
import { Client, type IMessage } from '@stomp/stompjs'
import SockJS from 'sockjs-client'
import { useAuthStore } from '@/store'
import { useThongBaoStore } from '@/store/admin/useThongBao'
import { VITE_BASE_URL_CLIENT_SOCKET } from '@/constants/url'
import { local } from '@/utils'

const WS_URL = `${VITE_BASE_URL_CLIENT_SOCKET}/ws`
const authStore = useAuthStore()
const thongBaoStore = useThongBaoStore()
let stompClient: Client | null = null

function connectThongBaoSocket() {
  if (stompClient || !authStore.isLogin) return
  if (authStore.userRole !== 'ADMIN' && authStore.userRole !== 'STAFF') return

  stompClient = new Client({
    webSocketFactory: () => new (SockJS as any)(WS_URL),
    reconnectDelay: 5000,
    heartbeatIncoming: 4000,
    heartbeatOutgoing: 4000,
    connectHeaders: {
      Authorization: `Bearer ${local.get('accessToken') ?? ''}`,
    },
    onConnect: () => {
      thongBaoStore.isConnected = true
      thongBaoStore.fetchAll()
      stompClient!.subscribe('/topic/admin/thong-bao', (message: IMessage) => {
        try {
          const data = JSON.parse(message.body)
          thongBaoStore.addNotification(data)
        } catch (e) {
          console.error('Lỗi parse thông báo admin', e)
        }
      })
    },
    onStompError: (frame) => {
      console.error('Thông báo STOMP error', frame.headers.message)
    },
    onDisconnect: () => {
      thongBaoStore.isConnected = false
    },
  })

  stompClient.activate()
}

function disconnectThongBaoSocket() {
  stompClient?.deactivate()
  stompClient = null
  thongBaoStore.isConnected = false
}

onMounted(() => {
  thongBaoStore.fetchAll()
  connectThongBaoSocket()
})

onUnmounted(() => {
  disconnectThongBaoSocket()
})
</script>

<template>
  <div />
</template>
