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
  NTabs,
} from 'naive-ui'
import { Search, Send } from '@vicons/carbon'
import { CheckmarkDoneOutline, CheckmarkOutline } from '@vicons/ionicons5'
import { Client } from '@stomp/stompjs'
import SockJS from 'sockjs-client'
import { local } from '@/utils/storage'
import { VITE_BASE_URL_CLIENT_SOCKET } from '@/constants/url'
import type { PhienChatResponse, TinNhanResponse } from '@/api/nhantin.api'
import {
  getDanhSachPhienChatChuaNhan,
  getDanhSachPhienChatChuaNhanTuNhanVien,
  getMessagesByPhienChat,
  getPhienChatForNhanVien,
  markAsRead,
  nhanPhienChat,
  sendMessage as sendMessageApi,
  uploadAnhChat,
} from '@/api/nhantin.api'

const WS_URL = `${VITE_BASE_URL_CLIENT_SOCKET}/ws`

// ============ STATE ============
const chatContacts = ref<PhienChatResponse[]>([])
const pendingChats = ref<PhienChatResponse[]>([])
const tiepNhanChats = ref<PhienChatResponse[]>([])
const messages = ref<TinNhanResponse[]>([])
const selectedChatId = ref<string | null>(null)
const searchQuery = ref('')
const messageInput = ref('')
const tabValue = ref('mine')
const isLoadingContacts = ref(false)
const isLoadingMessages = ref(false)
const isSending = ref(false)
const isUploading = ref(false)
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
        .map((c) => `%${`00${c.charCodeAt(0).toString(16)}`.slice(-2)}`)
        .join('')
    )
    return JSON.parse(jsonPayload)
  } catch {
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

function openImage(url: string) {
  window.open(url, '_blank')
}

// ============ COMPUTED ============
const filteredContacts = computed(() => {
  if (!searchQuery.value) {
    return chatContacts.value
  }
  return chatContacts.value.filter((c) =>
    c.tenKhachHang?.toLowerCase().includes(searchQuery.value.toLowerCase())
  )
})

const filteredPending = computed(() => {
  if (!searchQuery.value) {
    return pendingChats.value
  }
  return pendingChats.value.filter((c) =>
    c.tenKhachHang?.toLowerCase().includes(searchQuery.value.toLowerCase())
  )
})

const filteredTiepNhan = computed(() => {
  if (!searchQuery.value) {
    return tiepNhanChats.value
  }
  return tiepNhanChats.value.filter((c) =>
    c.tenKhachHang?.toLowerCase().includes(searchQuery.value.toLowerCase())
  )
})

const selectedChat = computed(() => {
  return (
    chatContacts.value.find((c) => c.id === selectedChatId.value) ||
    pendingChats.value.find((c) => c.id === selectedChatId.value) ||
    tiepNhanChats.value.find((c) => c.id === selectedChatId.value) ||
    null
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
  } catch (e) {
    console.error('Lỗi load phiên chat:', e)
  } finally {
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
  } catch (e) {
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
  } catch (e) {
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
      messages.value = data.data
      scrollToBottom()
    }
  } catch (e) {
    console.error('Lỗi load tin nhắn:', e)
  } finally {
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
    const contact = chatContacts.value.find((c) => c.id === chatId)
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
    } else {
      window.$message?.error(data?.message || 'Nhận phiên chat thất bại')
    }
  } catch (e) {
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
      if (!messages.value.find((m) => m.id === data.data.id)) {
        messages.value.push(data.data)
        scrollToBottom()
      }
    }
  } catch (e) {
    console.error('Lỗi gửi tin nhắn:', e)
    messageInput.value = text
  } finally {
    isSending.value = false
  }
}

async function handleSendImages(files: FileList) {
  if (!selectedChatId.value || isUploading.value) {
    return
  }
  const nhanVienId = getNhanVienId()
  if (!nhanVienId) {
    return
  }

  isUploading.value = true
  try {
    const urls: string[] = []
    for (const file of Array.from(files)) {
      const url = await uploadAnhChat(file)
      urls.push(url)
    }
    const payload = {
      phienChatId: selectedChatId.value,
      nguoiGuiId: nhanVienId,
      noiDung: '',
      anhUrls: urls,
    }
    const res = await sendMessageApi(payload)
    const data = res.data
    if (data?.success && data?.data) {
      if (!messages.value.find((m) => m.id === data.data.id)) {
        messages.value.push(data.data)
        scrollToBottom()
      }
    }
  } catch (e) {
    console.error('Lỗi gửi ảnh:', e)
    window.$message?.error('Gửi ảnh thất bại')
  } finally {
    isUploading.value = false
  }
}

function handleImageSelect(e: Event) {
  const files = (e.target as HTMLInputElement).files
  if (files && files.length > 0) {
    handleSendImages(files)
  }
  ;(e.target as HTMLInputElement).value = ''
}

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
      const contact = chatContacts.value.find((c) => c.id === phienChatId)
      if (contact) {
        if (selectedChatId.value !== phienChatId) {
          contact.soTinNhanChuaDoc = soTinNhanChuaDoc
        }
      } else {
        // Có thể load lại danh sách nếu là phiên chat mới được gán cho nhân viên
        loadMyChats()
      }
    } catch (e) {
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
      const pending = pendingChats.value.find((c) => c.id === phienChatId)
      if (pending) {
        pending.soTinNhanChuaDoc = soTinNhanChuaDoc
      } else {
        loadPendingChats()
      }
    } catch (e) {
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
        const tiepNhan = tiepNhanChats.value.find((c) => c.id === phienChatId)
        if (tiepNhan) {
          tiepNhan.soTinNhanChuaDoc = soTinNhanChuaDoc
        } else {
          loadTiepNhanChats()
        }
      } catch (e) {
        console.error('WS parse error', e)
      }
    }
  )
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
          if (!messages.value.find((m) => m.id === data.id)) {
            messages.value.push(data)
            scrollToBottom()

            // Tự động đánh dấu đã đọc nếu đang mở đoạn chat này
            if (data.loaiNguoiGui === 'KHACH_HANG' && selectedChatId.value) {
              const nhanVienId = getNhanVienId()
              markAsRead({ phienChatId: selectedChatId.value, nguoiDocId: nhanVienId }).catch(
                () => {}
              )
              const contact = chatContacts.value.find((c) => c.id === selectedChatId.value)
              if (contact) {
                contact.soTinNhanChuaDoc = 0
              }
            }
          }
          // Update contact's last activity
          const contact = chatContacts.value.find((c) => c.id === selectedChatId.value)
          if (contact) {
            contact.lanCuoiHoatDong = data.thoiGianGui
          }
        } catch (e) {
          console.error('WS parse error', e)
        }
      }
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
        } catch (e) {
          console.error('WS status parse error', e)
        }
      }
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
  return (
    chat.anhKhachHang ||
    `https://ui-avatars.com/api/?name=${encodeURIComponent(chat.tenKhachHang || 'KH')}&background=16a34a&color=fff&size=128`
  )
}

// ============ LIFECYCLE ============
onMounted(async () => {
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

watch(tabValue, () => {
  if (tabValue.value === 'pending') {
    loadPendingChats()
  } else if (tabValue.value === 'tiepNhan') {
    loadTiepNhanChats()
  }
})
</script>

<template>
  <div
    class="h-[calc(100vh-64px)] flex bg-white dark:bg-gray-900 overflow-hidden relative rounded-lg border border-gray-100 dark:border-gray-800"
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
              class="px-3 py-3 rounded-xl cursor-pointer transition-all duration-200 group"
              :class="
                selectedChatId === chat.id
                  ? 'bg-blue-50 dark:bg-blue-900/20 shadow-sm'
                  : 'hover:bg-white dark:hover:bg-gray-800'
              "
              @click="tabValue === 'tiepNhan' ? handleNhanPhienChat(chat.id) : selectChat(chat.id)"
            >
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
      class="flex-1 flex flex-col h-full bg-[#f4f7f6] dark:bg-[#121212] relative overflow-hidden"
    >
      <template v-if="selectedChat">
        <!-- Chat Header (Thêm flex-shrink-0, bỏ sticky top-0 vì dùng flex column là đủ) -->
        <div
          class="flex-shrink-0 px-6 py-4 bg-white/80 dark:bg-gray-900/80 backdrop-blur-md border-b border-gray-100 dark:border-gray-800 flex items-center justify-between z-10"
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
                <p class="text-gray-500 dark:text-gray-400">Hãy là người đầu tiên gửi tin nhắn!</p>
              </div>
            </template>

            <template v-for="msg in messages" :key="msg.id">
              <div
                class="flex gap-2.5"
                :class="msg.loaiNguoiGui === 'NHAN_VIEN' ? 'flex-row-reverse' : 'flex-row'"
              >
                <!-- Avatar -->
                <div class="flex-shrink-0 flex items-end">
                  <NAvatar
                    v-if="msg.loaiNguoiGui === 'NHAN_VIEN'"
                    :src="`https://ui-avatars.com/api/?name=${encodeURIComponent(getNhanVienName())}&background=3b82f6&color=fff`"
                    :size="28"
                    round
                    class="shadow-sm"
                  />
                  <NAvatar
                    v-else
                    :src="getAvatar(selectedChat)"
                    :size="28"
                    round
                    class="shadow-sm"
                  />
                </div>

                <!-- Message Bubble -->
                <div
                  class="max-w-[65%] flex flex-col"
                  :class="msg.loaiNguoiGui === 'NHAN_VIEN' ? 'items-end' : 'items-start'"
                >
                  <!-- Text bubble -->
                  <div
                    v-if="msg.noiDung"
                    class="px-4 py-2.5 break-words text-[14.5px] leading-relaxed shadow-sm transition-all"
                    :class="
                      msg.loaiNguoiGui === 'NHAN_VIEN'
                        ? 'bg-gradient-to-br from-blue-500 to-blue-600 text-white rounded-2xl rounded-br-[4px]'
                        : 'bg-white dark:bg-gray-800 text-gray-800 dark:text-gray-100 rounded-2xl rounded-bl-[4px] border border-gray-100 dark:border-gray-700'
                    "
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
                    />
                  </div>

                  <!-- Timestamp and Status -->
                  <div
                    class="flex items-center gap-1.5 mt-1 px-1 opacity-0 hover:opacity-100 transition-opacity"
                  >
                    <span class="text-[11px] text-gray-400 font-medium">
                      {{ formatMsgTime(msg.thoiGianGui) }}
                    </span>
                    <template v-if="msg.loaiNguoiGui === 'NHAN_VIEN'">
                      <NIcon v-if="msg.trangThai === 'DA_XEM'" size="14" class="text-blue-500">
                        <CheckmarkDoneOutline />
                      </NIcon>
                      <NIcon v-else size="14" class="text-gray-400">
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
          class="flex-shrink-0 p-4 bg-white dark:bg-gray-900 border-t border-gray-100 dark:border-gray-800"
        >
          <div class="flex items-end gap-2 max-w-5xl mx-auto">
            <!-- Image Upload Button -->
            <label class="cursor-pointer flex-shrink-0 mb-1" title="Gửi ảnh">
              <input
                id="nhanvien-img-input"
                type="file"
                accept="image/*"
                multiple
                class="hidden"
                @change="handleImageSelect"
              />
              <span
                class="block p-2.5 text-blue-500 hover:bg-blue-50 dark:hover:bg-gray-800 rounded-full transition-colors"
                :class="isUploading ? 'opacity-50 pointer-events-none' : ''"
              >
                <NSpin v-if="isUploading" size="small" />
                <svg
                  v-else
                  xmlns="http://www.w3.org/2000/svg"
                  class="h-6 w-6"
                  fill="none"
                  viewBox="0 0 24 24"
                  stroke="currentColor"
                >
                  <path
                    stroke-linecap="round"
                    stroke-linejoin="round"
                    stroke-width="2"
                    d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z"
                  />
                </svg>
              </span>
            </label>

            <!-- Input Field -->
            <div
              class="flex-1 bg-gray-100 dark:bg-gray-800 rounded-[24px] px-2 py-1 relative shadow-inner"
            >
              <NInput
                v-model:value="messageInput"
                type="textarea"
                placeholder="Nhắn tin..."
                :autosize="{ minRows: 1, maxRows: 5 }"
                :bordered="false"
                class="!bg-transparent text-[15px]"
                @keydown.enter.prevent="handleKeydown"
              />
            </div>

            <!-- Send Button -->
            <button
              class="mb-1 p-2.5 flex-shrink-0 rounded-full transition-all duration-200 flex items-center justify-center"
              :class="
                messageInput.trim()
                  ? 'bg-blue-500 text-white shadow-md hover:bg-blue-600 hover:-translate-y-0.5'
                  : 'bg-gray-200 text-gray-400 cursor-not-allowed dark:bg-gray-800'
              "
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
              class="w-20 h-20 bg-blue-50 dark:bg-blue-900/30 rounded-full flex items-center justify-center mx-auto mb-5 text-3xl"
            >
              💬
            </div>
            <h3 class="text-lg font-bold text-gray-800 dark:text-white mb-2">Chào mừng bạn!</h3>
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
  --n-bar-color: #3b82f6;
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
</style>
