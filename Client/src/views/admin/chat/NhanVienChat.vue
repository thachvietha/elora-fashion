<script setup lang="ts">
import { computed, nextTick, onMounted, onUnmounted, ref, watch } from 'vue'
import {
  NAvatar,
  NBadge,
  NButton,
  NEllipsis,
  NEmpty,
  NIcon,
  NInput,
  NScrollbar,
  NSpin,
  NTabPane,
  NTooltip,
  NTabs,
} from 'naive-ui'
import { Search, Send } from '@vicons/carbon'
import { CheckmarkDoneOutline, CheckmarkOutline, PowerOutline } from '@vicons/ionicons5'
import { Client } from '@stomp/stompjs'
import SockJS from 'sockjs-client'
import { local } from '@/utils/storage'
import { VITE_BASE_URL_CLIENT_SOCKET } from '@/constants/url'
import type { PhienChatResponse, TinNhanResponse } from '@/api/nhantin.api'
import { getDanhSachPhienChatChuaNhan, getDanhSachPhienChatChuaNhanTuNhanVien, getMessagesByPhienChat, getPhienChatForNhanVien, markAsRead, nhanPhienChat, sendMessage as sendMessageApi, ketThucPhienChat } from '@/api/nhantin.api'
import { useAppStore, useAuthStore } from '@/store'
import { useRoute, useRouter } from 'vue-router'

const WS_URL = `${VITE_BASE_URL_CLIENT_SOCKET}/ws`
const DEFAULT_AVATAR_URL = 'https://res.cloudinary.com/dkeb5f3nm/image/upload/v1771331932/circle_avatar_l5obre.png'

// ============ STATE ============
const appStore = useAppStore()
const authStore = useAuthStore()
const primaryColor = computed(() => appStore.primaryColor || '#A88148')
const chatContacts = ref<PhienChatResponse[]>([])
const pendingChats = ref<PhienChatResponse[]>([])
const tiepNhanChats = ref<PhienChatResponse[]>([])
const messages = ref<TinNhanResponse[]>([])
const selectedChatId = ref<string | null>(null)
const searchQuery = ref('')
const messageInput = ref('')
const route = useRoute()
const router = useRouter()
const tabValue = ref((route.query.tab as string) || 'mine')
const isLoadingContacts = ref(false)
const isLoadingMessages = ref(false)
const isSending = ref(false)
const wsConnected = ref(false)

let stompClient: Client | null = null
const chatScrollbar = ref<any>(null)
let currentSubscription: any = null

// ============ HELPERS ============
function decodeJwtPayload(token: string): any {
  try {
    const base64Url = token.split('.')[1]
    if (!base64Url) {
      return null
    }
    const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/')
    const jsonPayload = decodeURIComponent(
      atob(base64)
        .split('')
        .map(c => `%${`00${c.charCodeAt(0).toString(16)}`.slice(-2)}`)
        .join(''),
    )
    return JSON.parse(jsonPayload)
  }
  catch {
    return null
  }
}

function getNhanVienId(): string {
  // Ưu tiên decode từ JWT để lấy NhanVien ID chính xác
  const token = local.get('accessToken')
  if (token) {
    const payload = decodeJwtPayload(token)
    if (payload?.id) {
      return String(payload.id)
    }
  }
  // Fallback về userInfo
  const userInfo: any = local.get('userInfo')
  if (userInfo?.id) {
    return String(userInfo.id)
  }
  return ''
}

function getNhanVienName(): string {
  const userInfo: any = local.get('userInfo')
  if (userInfo?.name) {
    return userInfo.name
  }
  if (userInfo?.email) {
    return userInfo.email.split('@')[0]
  }
  return 'Nhân viên'
}

function getNhanVienAvatar(): string {
  const userInfo: any = authStore.userInfo
  return userInfo?.anhNhanVien || userInfo?.picture || userInfo?.avatar || DEFAULT_AVATAR_URL
}

function openImage(url: string) {
  window.open(url, '_blank')
}

// ============ COMPUTED ============
const filteredContacts = computed(() => {
  if (!searchQuery.value) {
    return chatContacts.value
  }
  return chatContacts.value.filter(c =>
    c.tenKhachHang?.toLowerCase().includes(searchQuery.value.toLowerCase()),
  )
})

const filteredPending = computed(() => {
  if (!searchQuery.value) {
    return pendingChats.value
  }
  return pendingChats.value.filter(c =>
    c.tenKhachHang?.toLowerCase().includes(searchQuery.value.toLowerCase()),
  )
})

const filteredTiepNhan = computed(() => {
  if (!searchQuery.value) {
    return tiepNhanChats.value
  }
  return tiepNhanChats.value.filter(c =>
    c.tenKhachHang?.toLowerCase().includes(searchQuery.value.toLowerCase()),
  )
})

const selectedChat = computed(() => {
  return (
    chatContacts.value.find(c => c.id === selectedChatId.value)
    || pendingChats.value.find(c => c.id === selectedChatId.value)
    || tiepNhanChats.value.find(c => c.id === selectedChatId.value)
    || null
  )
})

const displayChats = computed(() => {
  if (tabValue.value === 'mine') {
    return filteredContacts.value
  }
  if (tabValue.value === 'pending') {
    return filteredPending.value
  }
  if (tabValue.value === 'tiepNhan') {
    return filteredTiepNhan.value
  }
  return []
})

// ============ LOAD DATA ============
async function loadMyChats() {
  const nhanVienId = getNhanVienId()
  if (!nhanVienId) {
    return
  }
  isLoadingContacts.value = true
  try {
    const res = await getPhienChatForNhanVien(nhanVienId)
    const data = res.data
    if (data?.success && Array.isArray(data?.data)) {
      chatContacts.value = data.data
    }
  }
  catch (e) {
    console.error('Lỗi load phiên chat:', e)
  }
  finally {
    isLoadingContacts.value = false
  }
}

async function loadPendingChats() {
  try {
    const res = await getDanhSachPhienChatChuaNhan()
    const data = res.data
    if (data?.success && Array.isArray(data?.data)) {
      pendingChats.value = data.data
    }
  }
  catch (e) {
    console.error('Lỗi load phiên chat chưa nhận:', e)
  }
}

async function loadTiepNhanChats() {
  try {
    const res = await getDanhSachPhienChatChuaNhanTuNhanVien()
    const data = res.data
    if (data?.success && Array.isArray(data?.data)) {
      tiepNhanChats.value = data.data
    }
  }
  catch (e) {
    console.error('Lỗi load phiên chat tiếp nhận:', e)
  }
}

async function loadMessages() {
  if (!selectedChatId.value) {
    return
  }
  isLoadingMessages.value = true
  try {
    const res = await getMessagesByPhienChat(selectedChatId.value)
    const data = res.data
    if (data?.success && Array.isArray(data?.data)) {
      const systemIndex = data.data.findIndex((m: any) => m.nguoiGuiId === 'SYSTEM')
      if (systemIndex !== -1) {
        messages.value = data.data.slice(systemIndex)
      } else {
        messages.value = data.data.filter((m: any) => m.loaiNguoiGui !== 'AI')
      }
      scrollToBottom()
    }
  }
  catch (e) {
    console.error('Lỗi load tin nhắn:', e)
  }
  finally {
    isLoadingMessages.value = false
  }
}

// ============ ACTIONS ============
async function selectChat(chatId: string) {
  selectedChatId.value = chatId
  await loadMessages()
  subscribeToPhienChat()

  // Mark as read
  const nhanVienId = getNhanVienId()
  if (nhanVienId) {
    markAsRead({ phienChatId: chatId, nguoiDocId: nhanVienId }).catch(() => {})
    // Update local unread count
    const contact = chatContacts.value.find(c => c.id === chatId)
    if (contact) {
      contact.soTinNhanChuaDoc = 0
    }
  }
}

async function handleNhanPhienChat(chatId: string) {
  const nhanVienId = getNhanVienId()
  if (!nhanVienId) {
    return
  }
  try {
    const res = await nhanPhienChat({ phienChatId: chatId, nhanVienId })
    const data = res.data
    if (data?.success) {
      window.$message?.success('Nhận phiên chat thành công')
      // Chuyển từ tiepNhan sang mine
      await loadMyChats()
      await loadPendingChats()
      await loadTiepNhanChats()
      tabValue.value = 'mine'
      await selectChat(chatId)
    }
    else {
      window.$message?.error(data?.message || 'Nhận phiên chat thất bại')
    }
  }
  catch (e) {
    console.error('Lỗi nhận phiên chat:', e)
    window.$message?.error('Nhận phiên chat thất bại')
  }
}

async function handleSendMessage() {
  const text = messageInput.value.trim()
  if (!text || isSending.value || !selectedChatId.value) {
    return
  }

  const nhanVienId = getNhanVienId()
  if (!nhanVienId) {
    return
  }

  isSending.value = true
  messageInput.value = ''

  try {
    const res = await sendMessageApi({
      phienChatId: selectedChatId.value,
      nguoiGuiId: nhanVienId,
      noiDung: text,
    })
    const data = res.data
    if (data?.success && data?.data) {
      if (!messages.value.find(m => m.id === data.data.id)) {
        messages.value.push(data.data)
        scrollToBottom()
      }
    }
  }
  catch (e) {
    console.error('Lỗi gửi tin nhắn:', e)
    messageInput.value = text
  }
  finally {
    isSending.value = false
  }
}

async function handleEndChat() {
  const chatId = selectedChatId.value
  if (!chatId) return
  
  window.$dialog?.warning({
    title: 'Xác nhận kết thúc',
    content: 'Bạn có chắc muốn kết thúc cuộc trò chuyện này?',
    positiveText: 'Xác nhận',
    negativeText: 'Đóng',
    onPositiveClick: async () => {
      try {
        const res = await ketThucPhienChat(chatId)
        const data = res.data
        if (data?.success) {
          window.$message?.success('Kết thúc cuộc trò chuyện thành công')
          if (selectedChatId.value === chatId) {
            selectedChatId.value = null
            messages.value = []
          }
          await loadMyChats()
        } else {
          window.$message?.error(data?.message || 'Không thể kết thúc cuộc trò chuyện')
        }
      } catch (e) {
        console.error('Lỗi khi kết thúc trò chuyện:', e)
        window.$message?.error('Kết thúc cuộc trò chuyện thất bại')
      }
    }
  })
}

// Gửi ảnh đã bị loại bỏ theo yêu cầu của người dùng

function handleKeydown(e: KeyboardEvent) {
  if (e.key === 'Enter' && !e.shiftKey) {
    e.preventDefault()
    handleSendMessage()
  }
}

// ============ WEBSOCKET ============
function connectWebSocket() {
  if (stompClient) {
    return
  }

  stompClient = new Client({
    webSocketFactory: () => new (SockJS as any)(WS_URL),
    reconnectDelay: 5000,
    heartbeatIncoming: 4000,
    heartbeatOutgoing: 4000,
    connectHeaders: {
      Authorization: `Bearer ${local.get('accessToken') ?? ''}`,
    },
    onConnect: () => {
      wsConnected.value = true
      subscribeToPhienChat()
      subscribeToStaffNotifications()
    },
    onDisconnect: () => {
      wsConnected.value = false
    },
    onStompError: (frame) => {
      console.error('STOMP error', frame.headers.message)
    },
  })

  stompClient.activate()
}

let staffSubscription: any = null
let unassignedSubscription: any = null
let unassignedTiepNhanSubscription: any = null
let statusSubscription: any = null
let clearSubscription: any = null

function subscribeToStaffNotifications() {
  const nhanVienId = getNhanVienId()
  if (!nhanVienId || !stompClient?.connected) {
    return
  }

  if (staffSubscription) {
    staffSubscription.unsubscribe()
  }
  staffSubscription = stompClient.subscribe(`/topic/nhan-vien/${nhanVienId}`, (msg) => {
    try {
      const data = JSON.parse(msg.body)
      const { phienChatId, soTinNhanChuaDoc } = data
      const contact = chatContacts.value.find(c => c.id === phienChatId)
      if (contact) {
        if (selectedChatId.value !== phienChatId) {
          contact.soTinNhanChuaDoc = soTinNhanChuaDoc
        }
      }
      else {
        // Có thể load lại danh sách nếu là phiên chat mới được gán cho nhân viên
        loadMyChats()
      }
    }
    catch (e) {
      console.error('WS parse error', e)
    }
  })

  if (unassignedSubscription) {
    unassignedSubscription.unsubscribe()
  }
  unassignedSubscription = stompClient.subscribe(`/topic/phien-chat-chua-nhan`, (msg) => {
    try {
      const data = JSON.parse(msg.body)
      const { phienChatId, soTinNhanChuaDoc } = data
      const pending = pendingChats.value.find(c => c.id === phienChatId)
      if (pending) {
        pending.soTinNhanChuaDoc = soTinNhanChuaDoc
      }
      else {
        loadPendingChats()
      }
    }
    catch (e) {
      console.error('WS parse error', e)
    }
  })

  if (unassignedTiepNhanSubscription) {
    unassignedTiepNhanSubscription.unsubscribe()
  }
  unassignedTiepNhanSubscription = stompClient.subscribe(
    `/topic/phien-chat-chua-nhan-tu-nhan-vien`,
    (msg) => {
      try {
        const data = JSON.parse(msg.body)
        const { phienChatId, soTinNhanChuaDoc } = data
        const tiepNhan = tiepNhanChats.value.find(c => c.id === phienChatId)
        if (tiepNhan) {
          tiepNhan.soTinNhanChuaDoc = soTinNhanChuaDoc
        }
        else {
          loadTiepNhanChats()
        }
      }
      catch (e) {
        console.error('WS parse error', e)
      }
    },
  )

  if (clearSubscription) {
    clearSubscription.unsubscribe()
  }
  clearSubscription = stompClient.subscribe(`/topic/phien-chat-clear`, (msg) => {
    let message = 'Lịch sử chat đã được dọn dẹp, danh sách phiên chat đã được làm mới.'
    try {
      const data = JSON.parse(msg.body)
      if (data?.type === 'SHIFT_CHAT_HISTORY_DELETED') {
        message = 'Nhân viên đã kết thúc ca, lịch sử chat trong ca đã được xóa.'
      }
      else if (data?.type === 'ADMIN_AI_CHAT_HISTORY_DELETED') {
        message = 'Lịch sử chat do admin nhận và toàn bộ chat AI trong ngày đã được xóa.'
      }
    }
    catch (e) {
      console.error('WS clear parse error', e)
    }

    chatContacts.value = []
    pendingChats.value = []
    tiepNhanChats.value = []
    selectedChatId.value = null
    messages.value = []
    window.$message?.info(message)
  })
}

function subscribeToPhienChat() {
  if (currentSubscription) {
    currentSubscription.unsubscribe()
    currentSubscription = null
  }
  if (selectedChatId.value && stompClient?.connected) {
    currentSubscription = stompClient.subscribe(
      `/topic/phien-chat/${selectedChatId.value}`,
      (msg) => {
        try {
          const data: TinNhanResponse = JSON.parse(msg.body)
          if (data.loaiNguoiGui !== 'AI' && !messages.value.find(m => m.id === data.id)) {
            messages.value.push(data)
            scrollToBottom()

            // Tự động đánh dấu đã đọc nếu đang mở đoạn chat này
            if (data.loaiNguoiGui === 'KHACH_HANG' && selectedChatId.value) {
              const nhanVienId = getNhanVienId()
              markAsRead({ phienChatId: selectedChatId.value, nguoiDocId: nhanVienId }).catch(
                () => {},
              )
              const contact = chatContacts.value.find(c => c.id === selectedChatId.value)
              if (contact) {
                contact.soTinNhanChuaDoc = 0
              }
            }
          }
          // Update contact's last activity
          const contact = chatContacts.value.find(c => c.id === selectedChatId.value)
          if (contact) {
            contact.lanCuoiHoatDong = data.thoiGianGui
          }
        }
        catch (e) {
          console.error('WS parse error', e)
        }
      },
    )

    if (statusSubscription) {
      statusSubscription.unsubscribe()
    }
    statusSubscription = stompClient.subscribe(
      `/topic/phien-chat/${selectedChatId.value}/status`,
      (msg) => {
        try {
          const data = JSON.parse(msg.body)
          if (data.type === 'MARK_AS_READ') {
            const nhanVienId = getNhanVienId()
            if (data.nguoiDocId !== nhanVienId) {
              messages.value.forEach((m) => {
                if (m.loaiNguoiGui === 'NHAN_VIEN' && m.trangThai !== 'DA_XEM') {
                  m.trangThai = 'DA_XEM'
                }
              })
            }
          }
          else if (data.type === 'SHIFT_CLOSED' || data.type === 'CHAT_HISTORY_DELETED') {
            chatContacts.value = chatContacts.value.filter(c => c.id !== data.phienChatId)
            pendingChats.value = pendingChats.value.filter(c => c.id !== data.phienChatId)
            tiepNhanChats.value = tiepNhanChats.value.filter(c => c.id !== data.phienChatId)
            if (selectedChatId.value === data.phienChatId) {
              selectedChatId.value = null
              messages.value = []
            }
          }
        }
        catch (e) {
          console.error('WS status parse error', e)
        }
      },
    )
  }
}

// ============ UTILS ============
function scrollToBottom() {
  nextTick(() => {
    // Scroll immediately
    doScroll()
    // Scroll again after a short delay to account for image loading
    setTimeout(doScroll, 100)
    setTimeout(doScroll, 500)
  })
}

function doScroll() {
  if (chatScrollbar.value) {
    chatScrollbar.value.scrollTo({ position: 'bottom' })
  }
  const scrollbar = document.querySelector('.chat-messages-area .n-scrollbar-container')
  if (scrollbar) {
    scrollbar.scrollTop = scrollbar.scrollHeight
  }
}

function formatTime(timestamp: number): string {
  if (!timestamp) {
    return ''
  }
  const date = new Date(timestamp)
  const now = new Date()
  const diffMs = now.getTime() - date.getTime()
  const diffMins = Math.floor(diffMs / 60000)
  const diffHours = Math.floor(diffMs / 3600000)
  const diffDays = Math.floor(diffMs / 86400000)

  if (diffMins < 1) {
    return 'vừa xong'
  }
  if (diffMins < 60) {
    return `${diffMins}p`
  }
  if (diffHours < 24) {
    return `${diffHours}h`
  }
  if (diffDays === 1) {
    return 'hôm qua'
  }
  if (diffDays < 7) {
    return `${diffDays}d`
  }
  return date.toLocaleDateString('vi-VN')
}

function formatMsgTime(timestamp: number): string {
  if (!timestamp) {
    return ''
  }
  const date = new Date(timestamp)
  return date.toLocaleTimeString('vi-VN', { hour: '2-digit', minute: '2-digit' })
}

function getAvatar(chat: PhienChatResponse): string {
  return chat.anhKhachHang || DEFAULT_AVATAR_URL
}

// ============ LIFECYCLE ============
onMounted(async () => {
  await authStore.getUserInfo()
  await loadMyChats()
  await loadPendingChats()
  await loadTiepNhanChats()
  connectWebSocket()

  // Auto-refresh phiên chat chưa nhận mỗi 15s
  const interval = setInterval(() => {
    loadPendingChats()
    loadTiepNhanChats()
  }, 15000)

  onUnmounted(() => {
    clearInterval(interval)
    if (stompClient) {
      stompClient.deactivate()
      stompClient = null
    }
  })
})

watch(tabValue, (newVal) => {
  router.replace({ query: { ...route.query, tab: newVal } })
  if (newVal === 'pending') {
    loadPendingChats()
  }
  else if (tabValue.value === 'tiepNhan') {
    loadTiepNhanChats()
  }
})
</script>

<template>
  <div
    class="h-[calc(100vh-140px)] flex bg-white dark:bg-gray-900 overflow-hidden relative rounded-lg border border-gray-100 dark:border-gray-800"
  >
    <!-- Left Sidebar - Chat List (Thêm flex-shrink-0 và h-full) -->
    <div
      class="w-80 flex-shrink-0 h-full border-r border-gray-100 dark:border-gray-800 flex flex-col bg-gray-50/50 dark:bg-gray-900/50"
    >
      <!-- Search Bar -->
      <div class="p-4 flex-shrink-0">
        <NInput
          v-model:value="searchQuery"
          type="text"
          placeholder="Tìm kiếm trò chuyện..."
          :bordered="false"
          size="medium"
          class="!bg-white dark:!bg-gray-800 shadow-sm hover:shadow transition-shadow !rounded-xl"
        >
          <template #prefix>
            <NIcon :component="Search" class="text-gray-400" />
          </template>
        </NInput>
      </div>

      <!-- Tabs -->
      <div class="px-4 pt-1 flex-shrink-0">
        <NTabs
          v-model:value="tabValue"
          type="line"
          size="small"
          animated
          class="!text-sm font-medium"
        >
          <NTabPane name="mine" tab="Của tôi" />
          <NTabPane name="tiepNhan">
            <template #tab>
              Tiếp nhận
              <NBadge
                v-if="tiepNhanChats.length > 0"
                :value="tiepNhanChats.length"
                :max="99"
                :offset="[8, -4]"
                color="#ef4444"
              />
            </template>
          </NTabPane>
        </NTabs>
      </div>

      <!-- Chat List (Tự động scroll với flex-1) -->
      <NScrollbar class="flex-1 mt-2">
        <!-- Loading -->
        <div v-if="isLoadingContacts" class="flex justify-center py-8">
          <NSpin size="medium" />
        </div>

        <div v-else class="px-2 pb-2 space-y-1">
          <template v-if="displayChats.length > 0">
            <div
              v-for="chat in displayChats"
              :key="chat.id"
              class="relative px-4 py-3 rounded-xl cursor-pointer transition-all duration-300 group overflow-hidden"
              :class="
                selectedChatId === chat.id
                  ? 'bg-amber-50/70 dark:bg-amber-950/20 shadow-sm border border-amber-100/50 dark:border-amber-900/20 translate-x-1'
                  : 'hover:bg-white dark:hover:bg-gray-800/80 border border-transparent hover:translate-x-0.5'
              "
              @click="tabValue === 'tiepNhan' ? handleNhanPhienChat(chat.id) : selectChat(chat.id)"
            >
              <!-- Left active indicator pill -->
              <div
                v-if="selectedChatId === chat.id"
                class="absolute left-0 top-3 bottom-3 w-1 rounded-r-full"
                :style="{ backgroundColor: primaryColor }"
              />
              <div class="flex items-center gap-3">
                <!-- Avatar with Badge -->
                <div class="flex-shrink-0 relative">
                  <NBadge
                    v-if="chat.soTinNhanChuaDoc > 0"
                    :value="chat.soTinNhanChuaDoc"
                    :max="99"
                    :offset="[-2, 2]"
                    color="#ef4444"
                  >
                    <NAvatar
                      :src="getAvatar(chat)"
                      :size="48"
                      round
                      class="border-2 border-white dark:border-gray-800 shadow-sm"
                    />
                  </NBadge>
                  <NAvatar
                    v-else
                    :src="getAvatar(chat)"
                    :size="48"
                    round
                    class="border-2 border-transparent"
                  />
                </div>

                <!-- Chat Info -->
                <div class="flex-1 min-w-0">
                  <div class="flex items-center justify-between gap-2 mb-0.5">
                    <span
                      class="text-[15px] truncate text-gray-900 dark:text-gray-100"
                      :class="chat.soTinNhanChuaDoc > 0 ? 'font-bold' : 'font-medium'"
                    >
                      {{ chat.tenKhachHang || 'Khách hàng' }}
                    </span>
                    <span class="text-xs text-gray-400 flex-shrink-0 group-hover:text-gray-500">
                      {{ formatTime(chat.lanCuoiHoatDong) }}
                    </span>
                  </div>

                  <!-- Nút nhận phiên chat (tab pending) -->
                  <div v-if="tabValue === 'tiepNhan'" class="mt-1.5">
                    <NButton
                      size="tiny"
                      type="info"
                      secondary
                      round
                      @click.stop="handleNhanPhienChat(chat.id)"
                    >
                      Nhận phiên chat
                    </NButton>
                  </div>
                  <NEllipsis
                    v-else
                    class="text-[13px]"
                    :class="
                      chat.soTinNhanChuaDoc > 0
                        ? 'text-gray-800 dark:text-gray-200 font-semibold'
                        : 'text-gray-500'
                    "
                    :line-clamp="1"
                  >
                    {{
                      chat.soTinNhanChuaDoc > 0
                        ? `${chat.soTinNhanChuaDoc} tin nhắn chưa đọc`
                        : 'Bạn: Bấm để xem tin nhắn'
                    }}
                  </NEllipsis>
                </div>
              </div>
            </div>
          </template>
          <template v-else>
            <div class="p-8 mt-10 text-center">
              <NEmpty
                :description="
                  tabValue === 'pending'
                    ? 'Không có phiên chat chờ nhận'
                    : 'Chưa có cuộc trò chuyện'
                "
              />
            </div>
          </template>
        </div>
      </NScrollbar>
    </div>

    <!-- Main Chat Area (Thêm h-full và overflow-hidden) -->
    <div
      class="flex-1 flex flex-col h-full bg-gradient-to-b from-slate-50 to-slate-100 dark:from-zinc-950 dark:to-zinc-900 relative overflow-hidden"
    >
      <template v-if="selectedChat">
        <!-- Chat Header (Thêm flex-shrink-0, bỏ sticky top-0 vì dùng flex column là đủ) -->
        <div
          class="flex-shrink-0 px-6 py-4 bg-white/90 dark:bg-zinc-900/90 backdrop-blur-md border-b border-gray-200/50 dark:border-zinc-800/50 flex items-center justify-between z-10 shadow-sm"
        >
          <div class="flex items-center gap-3">
            <NAvatar
              :src="getAvatar(selectedChat)"
              :size="42"
              round
              class="shadow-sm border border-gray-100 dark:border-gray-700"
            />
            <div>
              <div class="font-bold text-gray-800 dark:text-white text-[15px]">
                {{ selectedChat.tenKhachHang || 'Khách hàng' }}
              </div>
              <div class="text-xs text-gray-500 flex items-center gap-1.5 mt-0.5">
                <span class="relative flex h-2.5 w-2.5">
                  <span
                    v-if="wsConnected"
                    class="animate-ping absolute inline-flex h-full w-full rounded-full bg-green-400 opacity-75"
                  />
                  <span
                    class="relative inline-flex rounded-full h-2.5 w-2.5"
                    :class="wsConnected ? 'bg-green-500' : 'bg-gray-400'"
                  />
                </span>
                {{ wsConnected ? 'Đang hoạt động' : 'Mất kết nối' }}
              </div>
            </div>
          </div>
          <div>
            <NTooltip v-if="selectedChatId" trigger="hover">
              <template #trigger>
                <NButton 
                  text
                  :style="{ color: primaryColor, fontSize: '24px' }"
                  @click="handleEndChat"
                >
                  <template #icon>
                    <NIcon><PowerOutline /></NIcon>
                  </template>
                </NButton>
              </template>
              Kết thúc phiên chat
            </NTooltip>
          </div>
        </div>

        <!-- Messages Area -->
        <NScrollbar ref="chatScrollbar" class="flex-1 h-full chat-messages-area">
          <div v-if="isLoadingMessages" class="flex justify-center py-12">
            <NSpin size="medium" />
          </div>
          <div v-else class="p-6 space-y-5">
            <template v-if="messages.length === 0">
              <div class="flex flex-col items-center justify-center py-20 opacity-60">
                <div
                  class="w-20 h-20 bg-gray-200 dark:bg-gray-800 rounded-full flex items-center justify-center mb-4"
                >
                  👋
                </div>
                <p class="text-gray-500 dark:text-gray-400">
                  Hãy là người đầu tiên gửi tin nhắn!
                </p>
              </div>
            </template>

            <template v-for="msg in messages" :key="msg.id">
              <div
                class="flex gap-2.5"
                :class="msg.loaiNguoiGui === 'NHAN_VIEN' ? 'flex-row-reverse' : 'flex-row'"
              >
                <!-- Avatar -->
                <div class="flex-shrink-0 flex items-start">
                  <NAvatar
                    v-if="msg.loaiNguoiGui === 'NHAN_VIEN'"
                    :src="getNhanVienAvatar()"
                    :size="40"
                    round
                    class="shadow-sm"
                  />
                  <NAvatar
                    v-else
                    :src="getAvatar(selectedChat)"
                    :size="40"
                    round
                    class="shadow-sm"
                  />
                </div>

                <!-- Message Bubble -->
                <div
                  class="max-w-[70%] flex flex-col group/msg"
                  :class="msg.loaiNguoiGui === 'NHAN_VIEN' ? 'items-end' : 'items-start'"
                >
                  <!-- Text bubble -->
                  <div
                    v-if="msg.noiDung"
                    class="px-4.5 py-3 break-words text-[14.5px] leading-relaxed shadow-sm hover:shadow-md transition-all duration-200"
                    :class="
                      msg.loaiNguoiGui === 'NHAN_VIEN'
                        ? 'text-white rounded-2xl rounded-tr-none'
                        : 'bg-white dark:bg-zinc-800 text-gray-800 dark:text-zinc-100 rounded-2xl rounded-tl-none border border-gray-200/60 dark:border-zinc-700/80'
                    "
                    :style="msg.loaiNguoiGui === 'NHAN_VIEN' ? { backgroundColor: primaryColor } : {}"
                  >
                    {{ msg.noiDung }}
                  </div>

                  <!-- Images -->
                  <div
                    v-if="msg.anhUrls && msg.anhUrls.length > 0"
                    class="flex flex-wrap gap-1.5 mt-1.5"
                    :class="msg.loaiNguoiGui === 'NHAN_VIEN' ? 'justify-end' : 'justify-start'"
                  >
                    <img
                      v-for="(url, idx) in msg.anhUrls"
                      :key="idx"
                      :src="url"
                      alt="Ảnh đính kèm"
                      class="max-w-[220px] max-h-[220px] rounded-xl object-cover cursor-pointer hover:opacity-90 shadow-sm border border-gray-100 dark:border-gray-800 transition-opacity"
                      @click="openImage(url)"
                    >
                  </div>

                  <!-- Timestamp and Status -->
                  <div
                    class="flex items-center gap-1.5 mt-1 px-1 text-[11px] text-gray-400/80 dark:text-gray-500 font-normal transition-opacity duration-200"
                  >
                    <span>
                      {{ formatMsgTime(msg.thoiGianGui) }}
                    </span>
                    <template v-if="msg.loaiNguoiGui === 'NHAN_VIEN'">
                      <NIcon v-if="msg.trangThai === 'DA_XEM'" size="14" class="opacity-90" :style="{ color: primaryColor }">
                        <CheckmarkDoneOutline />
                      </NIcon>
                      <NIcon v-else size="14" class="text-gray-400/80 dark:text-gray-600">
                        <CheckmarkOutline />
                      </NIcon>
                    </template>
                  </div>
                </div>
              </div>
            </template>
          </div>
        </NScrollbar>

        <!-- Message Input (Thêm flex-shrink-0 để luôn nằm dưới cùng) -->
        <div
          class="flex-shrink-0 pl-6 py-4 pr-[90px] bg-white dark:bg-zinc-900 border-t border-gray-100 dark:border-zinc-800"
        >
          <div class="flex items-center gap-3 w-full">
            <!-- Input Field -->
            <div
              class="flex-1 bg-gray-50 dark:bg-zinc-800/80 border border-gray-200/80 dark:border-zinc-700/80 focus-within:ring-2 rounded-2xl px-2 py-1 relative transition-all duration-200"
              :style="{ '--tw-ring-color': primaryColor + '33', '--tw-border-color': primaryColor }"
              style="border-color: var(--tw-border-color, transparent);"
            >
              <NInput
                v-model:value="messageInput"
                type="textarea"
                placeholder="Nhắn tin..."
                :autosize="{ minRows: 1, maxRows: 5 }"
                :bordered="false"
                class="!bg-transparent text-[15px] w-full chat-textarea-centered"
                @keydown.enter.prevent="handleKeydown"
              />
            </div>

            <!-- Send Button -->
            <button
              class="p-3 flex-shrink-0 rounded-xl transition-all duration-200 flex items-center justify-center"
              :class="
                messageInput.trim()
                  ? 'text-white shadow-md hover:-translate-y-0.5 hover:shadow-lg active:scale-95'
                  : 'bg-gray-100 text-gray-400 cursor-not-allowed dark:bg-zinc-800 dark:text-zinc-600'
              "
              :style="messageInput.trim() ? { backgroundColor: primaryColor } : {}"
              :disabled="!messageInput.trim() || isSending"
              @click="handleSendMessage"
            >
              <NIcon size="20">
                <Send />
              </NIcon>
            </button>
          </div>
        </div>
      </template>

      <!-- Empty State -->
      <template v-else>
        <div class="flex-1 flex items-center justify-center bg-[#f4f7f6] dark:bg-[#121212]">
          <div
            class="text-center bg-white dark:bg-gray-900 p-10 rounded-2xl shadow-sm border border-gray-100 dark:border-gray-800 max-w-sm"
          >
            <div
              class="w-20 h-20 rounded-full flex items-center justify-center mx-auto mb-5 text-3xl"
              :style="{ backgroundColor: primaryColor + '20' }"
            >
              💬
            </div>
            <h3 class="text-lg font-bold text-gray-800 dark:text-white mb-2">
              Chào mừng bạn!
            </h3>
            <p class="text-sm text-gray-500 dark:text-gray-400">
              Hãy chọn một cuộc trò chuyện từ danh sách bên trái hoặc kiểm tra tab "Tiếp nhận" để
              bắt đầu hỗ trợ khách hàng.
            </p>
          </div>
        </div>
      </template>
    </div>
  </div>
</template>

<style>
/* QUAN TRỌNG: Ngăn trình duyệt tự tạo thanh cuộn cho toàn bộ trang web */
body {
  margin: 0;
  padding: 0;
  overflow: hidden;
}
</style>

<style scoped>
:deep(.n-tabs) {
  --n-tab-text-color: currentColor;
  --n-bar-color: v-bind('primaryColor');
}

:deep(.n-input__textarea) {
  padding: 10px 14px !important;
}

:deep(.n-input:not(.n-input--disabled).n-input--focus) {
  background-color: transparent !important;
}

/* Đảm bảo ảnh không phá vỡ khung */
.chat-messages-area img {
  max-width: 100%;
  object-fit: cover;
}

:deep(.chat-textarea-centered .n-input__textarea-el) {
  padding-top: 10px !important;
  padding-bottom: 10px !important;
  line-height: 22px !important;
}
</style>
