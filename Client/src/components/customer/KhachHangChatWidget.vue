<script setup lang="ts">
import { ref, onMounted, nextTick, computed } from 'vue'
import { marked } from 'marked'
import { ChatboxEllipsesOutline, CloseOutline, FlashOutline, PeopleOutline, SendOutline } from '@vicons/ionicons5'
import { useCustomerAuthStore } from '@/store/customerAuth'
import { useAppStore } from '@/store'
import {
  taoPhienChat,
  getPhienChatByKhachHang,
  getMessagesByPhienChat,
  sendMessage,
  useChatSocket,
  getPhienChatAiByKhachHang,
  taoPhienChatAi,
  getMessagesByPhienChatAi,
  sendAiMessage,
  type TinNhanResponse
} from '@/api/nhantin.api'

const isOpen = ref(false)
const customerStore = useCustomerAuthStore()
const appStore = useAppStore()
const primaryColor = computed(() => appStore.primaryColor || '#A88148')

// Chat state
const phienChatId = ref<string | null>(null)
const phienChatAiId = ref<string | null>(null)
const currentMode = ref<'AI' | 'NHAN_VIEN'>('AI')
const messages = ref<TinNhanResponse[]>([])
const inputMessage = ref('')
const isCreatingSession = ref(false)
const socketPhienChatId = ref<string | null>(null)
const messagesEndRef = ref<HTMLElement | null>(null)

// Socket setup
const { connected, changePhienChat } = useChatSocket(socketPhienChatId, (msg) => {
  if (!messages.value.some((m) => m.id === msg.id)) {
    messages.value.push(msg)
    scrollToBottom()
  }
})

const scrollToBottom = async () => {
  await nextTick()
  if (messagesEndRef.value) {
    messagesEndRef.value.scrollIntoView({ behavior: 'smooth' })
  }
}

const loadSession = async () => {
  if (customerStore.isLogin && customerStore.userInfo?.id) {
    // 1. Tải phiên chat Nhân viên
    try {
      const res: any = await getPhienChatByKhachHang(customerStore.userInfo.id)
      const finalData = res?.data?.data || res?.data || res
      if (finalData?.id) {
        phienChatId.value = finalData.id
      }
    } catch (error) {
      console.error('Không tải được phiên chat nhân viên', error)
    }

    // 2. Tải phiên chat AI
    try {
      const res: any = await getPhienChatAiByKhachHang(customerStore.userInfo.id)
      const finalData = res?.data?.data || res?.data || res
      if (finalData?.id) {
        phienChatAiId.value = finalData.id
      }
    } catch (error) {
      console.error('Không tải được phiên chat AI', error)
    }
  } else {
    // Khách vãng lai
    phienChatId.value = localStorage.getItem('guest_phienChatId')
    phienChatAiId.value = localStorage.getItem('guest_phienChatAiId')
  }

  // Tải tin nhắn của chế độ mặc định (AI) và cập nhật WebSocket
  await loadMessages()
  const activeSessionId = currentMode.value === 'AI' ? phienChatAiId.value : phienChatId.value
  changePhienChat(activeSessionId, currentMode.value === 'AI')
}

const loadMessages = async () => {
  const sessionId = currentMode.value === 'AI' ? phienChatAiId.value : phienChatId.value
  if (!sessionId) {
    messages.value = []
    return
  }
  try {
    const res: any = currentMode.value === 'AI'
      ? await getMessagesByPhienChatAi(sessionId)
      : await getMessagesByPhienChat(sessionId)
    const finalData = res?.data?.data || res?.data || res
    if (Array.isArray(finalData)) {
      messages.value = finalData
      scrollToBottom()
    }
  } catch (error) {
    console.error('Không tải được tin nhắn', error)
  }
}

const switchMode = async (mode: 'AI' | 'NHAN_VIEN') => {
  currentMode.value = mode
  await loadMessages()
  const activeSessionId = mode === 'AI' ? phienChatAiId.value : phienChatId.value
  changePhienChat(activeSessionId, mode === 'AI')
  scrollToBottom()
}

const startChatWithAI = async () => {
  if (phienChatAiId.value) return phienChatAiId.value
  isCreatingSession.value = true
  try {
    const payload = customerStore.isLogin && customerStore.userInfo
      ? {
          khachHangId: customerStore.userInfo.id,
          tenKhachHang: customerStore.userInfo.hoVaTen,
          anhKhachHang: customerStore.userInfo.anhDaiDien || '',
          loaiPhienChat: 'AI'
        }
      : {
          tenKhachHang: 'Khách vãng lai',
          anhKhachHang: '',
          loaiPhienChat: 'AI'
        }
    const res: any = await taoPhienChatAi(payload)
    const finalData = res?.data?.data || res?.data || res
    if (finalData?.id) {
      phienChatAiId.value = finalData.id
      if (!customerStore.isLogin) {
        localStorage.setItem('guest_phienChatAiId', finalData.id)
      }
      changePhienChat(finalData.id, true)
      await loadMessages()
      return finalData.id
    }
  } catch (error) {
    console.error('Lỗi tạo phiên chat AI', error)
  } finally {
    isCreatingSession.value = false
  }
  return null
}

const startChatWithStaff = async () => {
  if (phienChatId.value) return phienChatId.value
  isCreatingSession.value = true
  try {
    const payload = customerStore.isLogin && customerStore.userInfo
      ? {
          khachHangId: customerStore.userInfo.id,
          tenKhachHang: customerStore.userInfo.hoVaTen,
          anhKhachHang: customerStore.userInfo.anhDaiDien || '',
          loaiPhienChat: 'NHAN_VIEN'
        }
      : {
          tenKhachHang: 'Khách vãng lai',
          anhKhachHang: '',
          loaiPhienChat: 'NHAN_VIEN'
        }
    const res: any = await taoPhienChat(payload)
    const finalData = res?.data?.data || res?.data || res
    if (finalData?.id) {
      phienChatId.value = finalData.id
      if (!customerStore.isLogin) {
        localStorage.setItem('guest_phienChatId', finalData.id)
      }
      changePhienChat(finalData.id, false)
      await loadMessages()
      return finalData.id
    }
  } catch (error) {
    console.error('Lỗi tạo phiên chat nhân viên', error)
  } finally {
    isCreatingSession.value = false
  }
  return null
}

const handleSendMessage = async () => {
  if (!inputMessage.value.trim() || isCreatingSession.value) return
  
  const noiDung = inputMessage.value.trim()
  inputMessage.value = ''

  let activeSessionId = currentMode.value === 'AI' ? phienChatAiId.value : phienChatId.value

  if (!activeSessionId) {
    if (currentMode.value === 'AI') {
      activeSessionId = await startChatWithAI()
    } else {
      activeSessionId = await startChatWithStaff()
    }
  }
  
  if (!activeSessionId) return
  
  const payload = {
    phienChatId: activeSessionId,
    nguoiGuiId: customerStore.userInfo?.id || 'GUEST',
    noiDung: noiDung
  }
  
  if (currentMode.value === 'AI') {
    sendAiMessage(payload).then(() => {
      loadMessages() 
    }).catch(e => console.error(e))
  } else {
    sendMessage(payload).then(() => {
      loadMessages() 
    }).catch(e => console.error(e))
  }
}

const selectFaq = (tag: string) => {
  inputMessage.value = tag
  handleSendMessage()
}

onMounted(() => {
  loadSession()
})
</script>

<template>
  <div class="chat-widget-container">
    <!-- Nút mở chat -->
    <n-button 
      v-if="!isOpen" 
      circle 
      type="primary" 
      size="large" 
      class="chat-toggle-btn"
      @click="isOpen = true"
    >
      <template #icon>
        <n-icon><ChatboxEllipsesOutline /></n-icon>
      </template>
    </n-button>

    <!-- Khung chat -->
    <div v-else class="chat-window">
      <!-- Header -->
      <div class="chat-header bg-primary">
        <div class="header-info">
          <n-avatar round :size="32" style="background-color: rgba(255,255,255,0.2)">
            <n-icon v-if="currentMode === 'AI'"><FlashOutline /></n-icon>
            <n-icon v-else><PeopleOutline /></n-icon>
          </n-avatar>
          <div class="header-text">
            <div class="title">Hỗ trợ Khách hàng</div>
            <div class="subtitle">
              <span class="dot" :style="{ backgroundColor: currentMode === 'AI' ? '#a7f3d0' : '#4ade80' }"></span>
              {{ currentMode === 'AI' ? 'Trợ lý AI trực tuyến' : 'Phản hồi ngay lập tức' }}
            </div>
          </div>
        </div>
        <n-button text style="color: white" @click="isOpen = false">
          <template #icon><n-icon><CloseOutline /></n-icon></template>
        </n-button>
      </div>

      <!-- Mode Selector (Tabs) -->
      <div class="chat-tabs">
        <div 
          class="chat-tab" 
          :class="{ active: currentMode === 'AI' }" 
          @click="switchMode('AI')"
        >
          <n-icon class="tab-icon"><FlashOutline /></n-icon>
          <span class="tab-text">Tư vấn AI</span>
        </div>
        <div 
          class="chat-tab" 
          :class="{ active: currentMode === 'NHAN_VIEN' }" 
          @click="switchMode('NHAN_VIEN')"
        >
          <n-icon class="tab-icon"><PeopleOutline /></n-icon>
          <span class="tab-text">Nhân viên</span>
        </div>
      </div>

      <!-- Chat Body -->
      <div class="chat-body">
        <div v-if="isCreatingSession" class="loading-state">
          Đang kết nối...
        </div>
        
        <template v-else>
          <!-- Welcome Message if empty -->
          <div v-if="messages.length === 0" class="welcome-box">
            <n-avatar round :size="48" :style="{ backgroundColor: currentMode === 'AI' ? primaryColor + '15' : '#fffbeb', color: currentMode === 'AI' ? primaryColor : '#d97706' }">
              <n-icon v-if="currentMode === 'AI'"><FlashOutline /></n-icon>
              <n-icon v-else><PeopleOutline /></n-icon>
            </n-avatar>
            <div class="welcome-title">
              {{ currentMode === 'AI' ? 'Trợ lý AI Elora Fashion' : 'Trò chuyện với Nhân viên' }}
            </div>
            <div class="welcome-subtitle">
              {{ currentMode === 'AI' ? 'Tôi có thể tư vấn sản phẩm, tìm kiếm size, kiểm tra đổi trả... Hãy hỏi tôi nhé!' : 'Chào bạn! Gửi tin nhắn để bắt đầu cuộc trò chuyện. Nhân viên sẽ hỗ trợ bạn ngay lập tức.' }}
            </div>
          </div>

          <!-- Messages list -->
          <div v-else class="messages-list">
            <div 
              v-for="msg in messages" 
              :key="msg.id" 
              class="message-wrapper"
              :class="{ 'mine': msg.loaiNguoiGui === 'KHACH_HANG', 'theirs': msg.loaiNguoiGui !== 'KHACH_HANG' }"
            >
              <div class="message-bubble" :class="msg.loaiNguoiGui === 'KHACH_HANG' ? 'mine' : 'theirs'">
                <template v-if="msg.loaiNguoiGui !== 'KHACH_HANG'">
                  <div class="markdown-body" v-html="marked.parse(msg.noiDung)"></div>
                </template>
                <template v-else>
                  {{ msg.noiDung }}
                </template>
              </div>
            </div>
            
            <!-- Link switch helper in AI mode -->
            <div v-if="currentMode === 'AI' && messages.length > 0" class="ai-helper-bar">
              <span>Cần thêm thông tin chi tiết?</span>
              <span class="link-switch" @click="switchMode('NHAN_VIEN')">Gặp nhân viên tư vấn</span>
            </div>
            
            <div ref="messagesEndRef"></div>
          </div>
        </template>
      </div>

      <!-- FAQ tag helper (only when empty or in AI mode) -->
      <div class="faq-section" v-if="currentMode === 'AI'">
        <div class="faq-header">
          <span class="faq-title">CÂU HỎI THƯỜNG GẶP</span>
        </div>
        <div class="faq-tags">
          <span class="faq-tag" @click="selectFaq('Đặt hàng')">Đặt hàng</span>
          <span class="faq-tag" @click="selectFaq('Đổi trả')">Đổi trả</span>
          <span class="faq-tag" @click="selectFaq('Sản phẩm mới')">Sản phẩm mới</span>
        </div>
      </div>

      <!-- Footer input -->
      <div class="chat-footer">
        <n-input
          v-model:value="inputMessage"
          placeholder="Nhập câu hỏi của bạn..."
          @keyup.enter="handleSendMessage"
          :disabled="isCreatingSession"
        >
          <template #suffix>
            <n-button text type="primary" @click="handleSendMessage" :disabled="!inputMessage.trim() || isCreatingSession">
              <template #icon><n-icon><SendOutline /></n-icon></template>
            </n-button>
          </template>
        </n-input>
        <div class="powered-by">
          Powered by <span class="brand">Elora Fashion</span>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.chat-widget-container {
  position: fixed;
  bottom: 24px;
  right: 24px;
  z-index: 9999;
}

.chat-toggle-btn {
  width: 56px;
  height: 56px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
  transition: transform 0.3s ease;
}

.chat-toggle-btn:hover {
  transform: scale(1.08);
}

.chat-window {
  width: 380px;
  height: 580px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 12px 32px rgba(0,0,0,0.15);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  border: 1px solid rgba(0,0,0,0.06);
}

.bg-primary {
  background-color: v-bind('primaryColor');
}

.chat-header {
  padding: 16px;
  color: white;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-text .title {
  font-weight: 600;
  font-size: 15px;
}

.header-text .subtitle {
  font-size: 12px;
  opacity: 0.9;
  display: flex;
  align-items: center;
  gap: 4px;
}

.dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  display: inline-block;
}

.chat-tabs {
  display: flex;
  background-color: #f3f4f6;
  padding: 4px;
  border-bottom: 1px solid #e5e7eb;
}

.chat-tab {
  flex: 1;
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  cursor: pointer;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 500;
  color: #6b7280;
  transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);
}

.chat-tab:hover {
  color: #374151;
  background-color: rgba(255, 255, 255, 0.5);
}

.chat-tab.active {
  background-color: white;
  color: v-bind('primaryColor');
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.06);
}

.tab-icon {
  font-size: 16px;
}

.chat-body {
  flex: 1;
  padding: 16px;
  overflow-y: auto;
  background-color: #f9fafb;
  display: flex;
  flex-direction: column;
}

.welcome-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  padding: 32px 16px;
  margin-top: auto;
  margin-bottom: auto;
  gap: 12px;
}

.welcome-title {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
}

.welcome-subtitle {
  font-size: 13px;
  color: #6b7280;
  line-height: 1.6;
  max-width: 280px;
}

.message-bubble {
  padding: 10px 14px;
  border-radius: 12px;
  font-size: 14px;
  line-height: 1.5;
  max-width: 85%;
  word-wrap: break-word;
}

.message-wrapper {
  display: flex;
  margin-bottom: 12px;
}

.message-wrapper.mine {
  justify-content: flex-end;
}

.message-wrapper.theirs {
  justify-content: flex-start;
}

.message-bubble.mine {
  background-color: v-bind('primaryColor');
  color: white;
  border-bottom-right-radius: 4px;
}

.message-bubble.theirs {
  background-color: white;
  color: #374151;
  border: 1px solid #e5e7eb;
  border-bottom-left-radius: 4px;
}

.ai-helper-bar {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  padding: 12px;
  margin: 16px 0 8px;
  background-color: #f3f4f6;
  border-radius: 8px;
  font-size: 12px;
  color: #4b5563;
  text-align: center;
}

.link-switch {
  color: v-bind('primaryColor');
  font-weight: 600;
  cursor: pointer;
  text-decoration: underline;
}

.link-switch:hover {
  opacity: 0.8;
}

.chat-footer {
  padding: 12px 16px;
  background: white;
  border-top: 1px solid #f3f4f6;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.powered-by {
  font-size: 11px;
  color: #9ca3af;
  text-align: center;
}

.powered-by .brand {
  color: v-bind('primaryColor');
  font-weight: 600;
}

.faq-section {
  padding: 12px 16px;
  border-top: 1px solid #f3f4f6;
  background-color: white;
}

.faq-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.faq-title {
  font-size: 11px;
  font-weight: 600;
  color: #9ca3af;
  letter-spacing: 0.05em;
}

.faq-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.faq-tag {
  padding: 6px 12px;
  border: 1px solid #e5e7eb;
  border-radius: 16px;
  font-size: 13px;
  color: #4b5563;
  cursor: pointer;
  background-color: #f9fafb;
  transition: all 0.2s ease;
}

.faq-tag:hover {
  background-color: #f3f4f6;
  border-color: v-bind('primaryColor');
  color: v-bind('primaryColor');
}

.loading-state {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
  color: #6b7280;
  font-size: 14px;
}

.messages-list {
  display: flex;
  flex-direction: column;
}

.markdown-body :deep(img) {
  max-width: 100%;
  border-radius: 8px;
  margin: 8px 0;
  display: block;
}

.markdown-body :deep(a) {
  color: v-bind('primaryColor');
  text-decoration: underline;
  font-weight: 500;
}

.markdown-body :deep(p) {
  margin: 0 0 8px 0;
}

.markdown-body :deep(p:last-child) {
  margin: 0;
}

.markdown-body :deep(ul), .markdown-body :deep(ol) {
  margin: 4px 0 8px 0;
  padding-left: 20px;
}

.markdown-body :deep(strong) {
  font-weight: 600;
}
</style>
