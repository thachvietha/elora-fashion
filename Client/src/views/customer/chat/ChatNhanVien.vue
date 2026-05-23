<template>
  <div class="fixed bottom-6 right-6 z-50 flex flex-col items-end">
    <!-- Staff Chat Window -->
    <transition name="fade-slide">
      <div
        v-if="isOpen"
        class="w-[380px] bg-[#f8fafc] rounded-2xl shadow-2xl overflow-hidden flex flex-col mb-4 border border-gray-100 font-sans"
        style="height: 520px"
      >
        <!-- Header -->
        <div class="bg-[#1E2A44] p-4 flex items-center justify-between shadow-sm">
          <div class="flex items-center gap-3">
            <div
              class="w-10 h-10 rounded-full bg-white/20 flex items-center justify-center border border-white/30 backdrop-blur-sm"
            >
              <n-icon size="24" class="text-white"><HeadsetOutline /></n-icon>
            </div>
            <div class="flex flex-col">
              <span class="text-white font-bold text-[15px]">Hỗ trợ nhân viên</span>
              <div class="flex items-center gap-1.5">
                <div
                  class="w-2 h-2 rounded-full"
                  :class="wsConnected ? 'bg-white' : 'bg-yellow-300'"
                ></div>
                <span class="text-blue-50 text-xs font-medium">
                  {{ wsConnected ? 'Đang kết nối' : 'Đang kết nối...' }}
                </span>
              </div>
            </div>
          </div>
          <n-icon
            size="20"
            class="text-white/80 hover:text-white cursor-pointer transition-colors"
            @click="isOpen = false"
          >
            <CloseOutline />
          </n-icon>
        </div>

        <!-- Messages Area -->
        <div
          ref="messagesContainer"
          class="flex-1 overflow-y-auto p-4 flex flex-col gap-3 custom-scrollbar bg-white"
        >
          <!-- Welcome Msg (chỉ hiện khi không có tin nhắn) -->
          <div v-if="messages.length === 0 && !isLoadingMessages" class="flex gap-2">
            <div
              class="w-8 h-8 rounded-full bg-[#1E2A44] flex items-center justify-center shrink-0 mt-1"
            >
              <n-icon size="16" class="text-white"><HeadsetOutline /></n-icon>
            </div>
            <div class="flex flex-col gap-1 max-w-[85%]">
              <div
                class="bg-gray-100 text-gray-800 rounded-2xl rounded-tl-sm p-3 text-[13.5px] leading-relaxed shadow-sm"
              >
                Chào bạn! 👋 Rất vui được hỗ trợ bạn. Hãy gửi tin nhắn để bắt đầu cuộc trò chuyện
                nhé!
              </div>
              <span class="text-gray-400 text-[11px] ml-1">Vừa xong</span>
            </div>
          </div>

          <!-- Loading -->
          <div v-if="isLoadingMessages" class="flex justify-center py-4">
            <n-spin size="small" />
          </div>

          <!-- Messages -->
          <template v-for="msg in messages" :key="msg.id">
            <!-- Tin nhan tu nhan vien (ben trai) -->
            <div v-if="msg.loaiNguoiGui === 'NHAN_VIEN'" class="flex gap-2">
              <div
                class="w-8 h-8 rounded-full bg-[#1E2A44] flex items-center justify-center shrink-0 mt-1"
              >
                <n-icon size="16" class="text-white"><HeadsetOutline /></n-icon>
              </div>
              <div class="flex flex-col gap-1 max-w-[80%]">
                <div
                  v-if="msg.noiDung"
                  class="bg-gray-100 text-gray-800 rounded-2xl rounded-tl-sm p-3 text-[13.5px] leading-relaxed shadow-sm"
                >
                  {{ msg.noiDung }}
                </div>
                <div v-if="msg.anhUrls && msg.anhUrls.length > 0" class="flex flex-wrap gap-1">
                  <img
                    v-for="(url, idx) in msg.anhUrls"
                    :key="idx"
                    :src="url"
                    class="max-w-[160px] max-h-[160px] rounded-xl object-cover cursor-pointer hover:opacity-90"
                    @click="() => window.open(url, '_blank')"
                  />
                </div>
                <span class="text-gray-400 text-[11px] ml-1">{{
                  formatTime(msg.thoiGianGui)
                }}</span>
              </div>
            </div>

            <!-- Tin nhan tu khach hang (ben phai) -->
            <div v-else class="flex gap-2 flex-row-reverse">
              <div class="flex flex-col gap-1 max-w-[80%] items-end">
                <div
                  v-if="msg.noiDung"
                  class="bg-[#1E2A44] text-white rounded-2xl rounded-tr-sm p-3 text-[13.5px] leading-relaxed shadow-sm"
                >
                  {{ msg.noiDung }}
                </div>
                <div
                  v-if="msg.anhUrls && msg.anhUrls.length > 0"
                  class="flex flex-wrap gap-1 justify-end"
                >
                  <img
                    v-for="(url, idx) in msg.anhUrls"
                    :key="idx"
                    :src="url"
                    class="max-w-[160px] max-h-[160px] rounded-xl object-cover cursor-pointer hover:opacity-90"
                    @click="() => window.open(url, '_blank')"
                  />
                </div>
                <div class="flex items-center gap-1">
                  <span class="text-gray-400 text-[11px] mr-1">{{
                    formatTime(msg.thoiGianGui)
                  }}</span>
                  <n-icon v-if="msg.trangThai === 'DA_XEM'" size="12" class="text-[#C8A46A]"
                    ><CheckmarkDoneOutline
                  /></n-icon>
                  <n-icon v-else size="12" class="text-gray-400"><CheckmarkOutline /></n-icon>
                </div>
              </div>
            </div>
          </template>
        </div>

        <!-- Input Area -->
        <div class="p-4 bg-white border-t border-gray-100">
          <div class="flex items-center gap-2 bg-gray-50 rounded-full p-1 border border-gray-200">
            <!-- Image Upload -->
            <label class="cursor-pointer flex-shrink-0 pl-1" title="Gui anh">
              <input
                id="kh-img-input"
                type="file"
                accept="image/*"
                multiple
                class="hidden"
                @change="handleImageSelect"
              />
              <div
                class="w-7 h-7 flex items-center justify-center text-gray-400 hover:text-[#C8A46A] transition-colors"
              >
                <svg
                  v-if="!isUploading"
                  xmlns="http://www.w3.org/2000/svg"
                  viewBox="0 0 24 24"
                  fill="currentColor"
                  class="w-5 h-5"
                >
                  <path
                    d="M21 19V5c0-1.1-.9-2-2-2H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2zM8.5 13.5l2.5 3.01L14.5 12l4.5 6H5l3.5-4.5z"
                  />
                </svg>
                <n-spin v-else size="small" />
              </div>
            </label>
            <input
              ref="chatInput"
              v-model="messageInput"
              type="text"
              placeholder="Gui tin nhan cho chung toi..."
              class="flex-1 bg-transparent border-none text-sm text-gray-800 px-2 h-9 outline-none placeholder-gray-400"
              @keydown.enter="handleSendMessage"
              :disabled="isSending"
            />
            <div
              @click="handleSendMessage"
              class="w-9 h-9 rounded-full flex items-center justify-center transition-colors shrink-0 mr-0.5 shadow-sm cursor-pointer"
              :class="
                messageInput.trim()
                  ? 'bg-[#1E2A44] hover:bg-[#2A3A5C]'
                  : 'bg-gray-300 cursor-not-allowed'
              "
            >
              <n-icon size="16" class="text-white"><SendOutline class="ml-0.5" /></n-icon>
            </div>
          </div>
        </div>
      </div>
    </transition>

    <!-- Staff Chat Button -->
    <div
      @click="toggleChat"
      class="flex items-center justify-center w-[54px] h-[54px] bg-[#1E2A44] text-white rounded-full shadow-[0_8px_20px_rgba(30,42,68,0.4)] cursor-pointer hover:-translate-y-1 hover:scale-105 transition-all relative border-2"
      :class="isOpen ? 'border-[#2A3A5C]' : 'border-transparent'"
      title="Chat với nhân viên"
    >
      <n-icon
        size="26"
        class="absolute transition-all duration-300 transform"
        :class="isOpen ? 'rotate-90 scale-0 opacity-0' : 'rotate-0 scale-100 opacity-100'"
        ><HeadsetOutline
      /></n-icon>
      <n-icon
        size="26"
        class="absolute transition-all duration-300 transform"
        :class="isOpen ? 'rotate-0 scale-100 opacity-100' : '-rotate-90 scale-0 opacity-0'"
        ><CloseOutline
      /></n-icon>

      <!-- Unread count badge instead of simple pulse -->
      <div
        v-show="!isOpen && unreadCount > 0"
        class="absolute -top-1 -right-1 min-w-[20px] h-[20px] px-1 bg-red-500 rounded-full border-2 border-white flex items-center justify-center text-[10px] font-bold text-white z-10"
      >
        {{ unreadCount > 99 ? '99+' : unreadCount }}
      </div>
      <!-- Fallback to pulse if no specific count but hasUnread is true -->
      <div
        v-show="!isOpen && unreadCount === 0 && hasUnread"
        class="absolute top-0 right-0 w-3.5 h-3.5 bg-red-500 rounded-full border-2 border-[#1E2A44] animate-pulse"
      ></div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, nextTick, watch, onMounted, onUnmounted } from 'vue'
import {
  HeadsetOutline,
  CloseOutline,
  SendOutline,
  CheckmarkOutline,
  CheckmarkDoneOutline,
} from '@vicons/ionicons5'
import { Client } from '@stomp/stompjs'
import SockJS from 'sockjs-client'
import { local } from '@/utils/storage'
import { VITE_BASE_URL_CLIENT_SOCKET } from '@/constants/url'
import type { TinNhanResponse, PhienChatResponse } from '@/api/nhantin.api'
import {
  taoPhienChat,
  getPhienChatByKhachHang,
  getMessagesByPhienChat,
  sendMessage as sendMessageApi,
  markAsRead,
  uploadAnhChat,
} from '@/api/nhantin.api'

const WS_URL = `${VITE_BASE_URL_CLIENT_SOCKET}/ws`

const isOpen = ref(false)
const messageInput = ref('')
const messages = ref<TinNhanResponse[]>([])
const phienChatId = ref<string | null>(null)
const isLoadingMessages = ref(false)
const isSending = ref(false)
const isUploading = ref(false)
const hasUnread = ref(false)
const unreadCount = ref(0)
const wsConnected = ref(false)
const messagesContainer = ref<HTMLElement | null>(null)
const chatInput = ref<HTMLInputElement | null>(null)

let stompClient: Client | null = null

// ======= Lấy thông tin khách hàng từ JWT token =======
function decodeJwtPayload(token: string): any {
  try {
    const base64Url = token.split('.')[1]
    if (!base64Url) return null
    const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/')
    const jsonPayload = decodeURIComponent(
      atob(base64)
        .split('')
        .map((c) => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2))
        .join('')
    )
    return JSON.parse(jsonPayload)
  } catch {
    return null
  }
}

function getCustomerInfo() {
  const token = local.get('accessToken')
  if (!token) return null
  const payload = decodeJwtPayload(token)
  if (!payload) return null
  return {
    id: payload.id,
    email: payload.sub,
    name: payload.sub ? payload.sub.split('@')[0] : 'Khách hàng',
    role: payload.role,
    type: payload.type,
  }
}

function getCustomerId(): string | null {
  const info = getCustomerInfo()
  return info?.id || null
}

// ======= Tạo/lấy phiên chat =======
async function initPhienChat() {
  const customerId = getCustomerId()
  if (!customerId) return

  try {
    // Thử lấy phiên chat đang hoạt động trước
    const existingRes = await getPhienChatByKhachHang(customerId)
    const existingData = existingRes.data
    if (existingData?.success && existingData?.data) {
      phienChatId.value = existingData.data.id
      unreadCount.value = existingData.data.soTinNhanChuaDoc || 0
      hasUnread.value = unreadCount.value > 0
      await loadMessages()
      return
    }
  } catch (e) {
    // Không tìm thấy → tạo mới
  }

  try {
    const info = getCustomerInfo()
    const res = await taoPhienChat({
      khachHangId: customerId,
      tenKhachHang: info?.name || 'Khách hàng',
      anhKhachHang: null,
    })
    const data = res.data
    if (data?.success && data?.data) {
      phienChatId.value = data.data.id
      unreadCount.value = 0
      hasUnread.value = false
      await loadMessages()
    }
  } catch (e) {
    console.error('Lỗi tạo phiên chat:', e)
  }
}

// ======= Load tin nhắn =======
async function loadMessages() {
  if (!phienChatId.value) return
  isLoadingMessages.value = true
  try {
    const res = await getMessagesByPhienChat(phienChatId.value)
    const data = res.data
    if (data?.success && Array.isArray(data?.data)) {
      messages.value = data.data

      // Calculate unread count initially
      const customerId = getCustomerId()
      if (customerId && !isOpen.value) {
        unreadCount.value = messages.value.filter(
          (m) => m.loaiNguoiGui !== 'KHACH_HANG' && m.trangThai !== 'DA_XEM'
        ).length
        hasUnread.value = unreadCount.value > 0
      }

      scrollToBottom()
    }
  } catch (e) {
    console.error('Lỗi load tin nhắn:', e)
  } finally {
    isLoadingMessages.value = false
  }
}

// ======= Gửi tin nhắn =======
async function handleSendMessage() {
  const text = messageInput.value.trim()
  if (!text || isSending.value) return

  const customerId = getCustomerId()
  if (!customerId) {
    window.$message?.warning('Vui lòng đăng nhập để chat')
    return
  }

  // Chưa có phiên chat → tạo
  if (!phienChatId.value) {
    await initPhienChat()
    if (!phienChatId.value) return
  }

  isSending.value = true
  messageInput.value = ''

  try {
    const res = await sendMessageApi({
      phienChatId: phienChatId.value,
      nguoiGuiId: customerId,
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
    console.error('Loi gui tin nhan:', e)
    messageInput.value = text
  } finally {
    isSending.value = false
  }
}

// ======= Gui anh =======
async function handleSendImages(files: FileList) {
  if (!phienChatId.value || isUploading.value) return
  const customerId = getCustomerId()
  if (!customerId) return

  isUploading.value = true
  try {
    const urls: string[] = []
    for (const file of Array.from(files)) {
      const url = await uploadAnhChat(file)
      urls.push(url)
    }
    const payload = {
      phienChatId: phienChatId.value,
      nguoiGuiId: customerId,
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
    console.error('Loi gui anh:', e)
  } finally {
    isUploading.value = false
  }
}

function handleImageSelect(e: Event) {
  const files = (e.target as HTMLInputElement).files
  if (files && files.length > 0) handleSendImages(files)
  ;(e.target as HTMLInputElement).value = ''
}

// ======= WebSocket =======
function connectWebSocket() {
  if (stompClient) return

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
    },
    onDisconnect: () => {
      wsConnected.value = false
    },
    onStompError: (frame) => console.error('STOMP error', frame.headers['message']),
  })

  stompClient.activate()
}

let currentSubscription: any = null
let statusSubscription: any = null

function subscribeToPhienChat() {
  if (currentSubscription) {
    currentSubscription.unsubscribe()
    currentSubscription = null
  }
  if (statusSubscription) {
    statusSubscription.unsubscribe()
    statusSubscription = null
  }
  if (phienChatId.value && stompClient?.connected) {
    currentSubscription = stompClient.subscribe(`/topic/phien-chat/${phienChatId.value}`, (msg) => {
      try {
        const data: TinNhanResponse = JSON.parse(msg.body)
        // Tránh duplicate
        if (!messages.value.find((m) => m.id === data.id)) {
          messages.value.push(data)
          scrollToBottom()
          // Nếu tin nhắn từ nhân viên
          if (data.loaiNguoiGui === 'NHAN_VIEN') {
            if (!isOpen.value) {
              // Đang đóng -> tăng badge
              unreadCount.value++
              hasUnread.value = true
            } else {
              // Đang mở -> tự động đánh dấu đã đọc
              const customerId = getCustomerId()
              if (customerId && phienChatId.value) {
                markAsRead({ phienChatId: phienChatId.value, nguoiDocId: customerId }).catch(
                  () => {}
                )
              }
            }
          }
        }
      } catch (e) {
        console.error('WS parse error', e)
      }
    })

    statusSubscription = stompClient.subscribe(
      `/topic/phien-chat/${phienChatId.value}/status`,
      (msg) => {
        try {
          const data = JSON.parse(msg.body)
          if (data.type === 'MARK_AS_READ') {
            const customerId = getCustomerId()
            if (data.nguoiDocId !== customerId) {
              messages.value.forEach((m) => {
                if (m.loaiNguoiGui === 'KHACH_HANG' && m.trangThai !== 'DA_XEM') {
                  m.trangThai = 'DA_XEM'
                }
              })
            }
          } else if (data.type === 'DANG_HOAT_DONG') {
            // Có thể xử lý cập nhật UI nếu cần
          }
        } catch (e) {
          console.error('WS status parse error', e)
        }
      }
    )
  }
}

// ======= Scroll & utils =======
function scrollToBottom() {
  nextTick(() => {
    doScroll()
    setTimeout(doScroll, 100)
    setTimeout(doScroll, 500)
  })
}

function doScroll() {
  if (messagesContainer.value) {
    messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
  }
}

function formatTime(timestamp: number): string {
  if (!timestamp) return ''
  const date = new Date(timestamp)
  return date.toLocaleTimeString('vi-VN', {
    hour: '2-digit',
    minute: '2-digit',
  })
}

// ======= Toggle chat =======
async function toggleChat() {
  isOpen.value = !isOpen.value
  if (isOpen.value) {
    hasUnread.value = false
    unreadCount.value = 0
    if (!phienChatId.value) {
      await initPhienChat()
    } else {
      await loadMessages()
    }
    connectWebSocket()
    nextTick(() => {
      chatInput.value?.focus()
      scrollToBottom()
    })
    // Mark as read
    const customerId = getCustomerId()
    if (phienChatId.value && customerId) {
      markAsRead({ phienChatId: phienChatId.value, nguoiDocId: customerId }).catch(() => {})
    }
  }
}

// ======= Watch phienChatId để re-subscribe =======
watch(phienChatId, () => {
  subscribeToPhienChat()
})

onMounted(async () => {
  // Pre-fetch check unread on load if customer logged in
  const customerId = getCustomerId()
  if (customerId) {
    try {
      const existingRes = await getPhienChatByKhachHang(customerId)
      const existingData = existingRes.data
      if (existingData?.success && existingData?.data) {
        phienChatId.value = existingData.data.id
        unreadCount.value = existingData.data.soTinNhanChuaDoc || 0
        hasUnread.value = unreadCount.value > 0

        // Connect WebSocket silently to receive updates even when chat is closed
        connectWebSocket()
      }
    } catch (e) {
      // ignore
    }
  }
})

// ======= Cleanup =======
onUnmounted(() => {
  if (stompClient) {
    stompClient.deactivate()
    stompClient = null
  }
})
</script>

<style scoped>
.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  transform-origin: bottom right;
}

.fade-slide-enter-from,
.fade-slide-leave-to {
  opacity: 0;
  transform: scale(0.9) translateY(20px);
}

.custom-scrollbar::-webkit-scrollbar {
  width: 5px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background: #e2e8f0;
  border-radius: 10px;
}
.custom-scrollbar::-webkit-scrollbar-thumb:hover {
  background: #cbd5e1;
}
</style>
