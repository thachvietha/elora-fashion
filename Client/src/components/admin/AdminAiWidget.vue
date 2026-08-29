<script setup lang="ts">
import { ref, onMounted, nextTick, computed, watch } from 'vue'
import { onClickOutside } from '@vueuse/core'
import { marked } from 'marked'
import { ChatboxEllipsesOutline, CloseOutline, FlashOutline, SendOutline, ChevronUpOutline, ChevronDownOutline } from '@vicons/ionicons5'
import { useAuthStore } from '@/store'
import { useAppStore } from '@/store'
import {
  taoPhienChatAi,
  getPhienChatAiByNhanVien,
  getMessagesByPhienChatAi,
  sendAiMessage,
  useChatSocket,
  type TinNhanResponse
} from '@/api/nhantin.api'

const isOpen = ref(false)
const authStore = useAuthStore()
const appStore = useAppStore()
const primaryColor = computed(() => appStore.primaryColor || '#A88148')

// Chat state
const phienChatId = ref<string | null>(null)
const messages = ref<TinNhanResponse[]>([])
const inputMessage = ref('')
const isCreatingSession = ref(false)
const socketPhienChatId = ref<string | null>(null)
const messagesEndRef = ref<HTMLElement | null>(null)
const chatWindowRef = ref<HTMLElement | null>(null)

const headerTriggerRef = ref<HTMLElement | null>(null)
const showSuggestions = ref(true)

onClickOutside(chatWindowRef, (event) => {
  if (headerTriggerRef.value && headerTriggerRef.value.contains(event.target as Node)) {
    return
  }
  if (isOpen.value) {
    isOpen.value = false
  }
})

const toggleChat = () => {
  isOpen.value = !isOpen.value
}

// Socket setup
const { changePhienChat } = useChatSocket(socketPhienChatId, (msg) => {
  if (!messages.value.some((m) => m.id === msg.id)) {
    messages.value.push(msg)
    scrollToBottom()
  }
})

const doScroll = () => {
  if (chatWindowRef.value) {
    const chatBody = chatWindowRef.value.querySelector('.chat-body') as HTMLElement
    if (chatBody) {
      chatBody.scrollTop = chatBody.scrollHeight
    }
  }
}

const scrollToBottom = () => {
  nextTick(() => {
    doScroll()
    setTimeout(doScroll, 100)
    setTimeout(doScroll, 500)
  })
}

const loadSession = async () => {
  if (authStore.isLogin && authStore.userInfo?.id) {
    try {
      const res: any = await getPhienChatAiByNhanVien(authStore.userInfo.id.toString())
      const finalData = res?.data?.data || res?.data || res
      if (finalData?.id) {
        phienChatId.value = finalData.id
      }
    } catch (error) {
      console.error('Không tải được phiên chat AI nội bộ', error)
    }
  }

  await loadMessages()
  changePhienChat(phienChatId.value)
}

const loadMessages = async () => {
  if (!phienChatId.value) {
    messages.value = []
    return
  }
  try {
    const res: any = await getMessagesByPhienChatAi(phienChatId.value)
    const finalData = res?.data?.data || res?.data || res
    if (Array.isArray(finalData)) {
      messages.value = finalData
      scrollToBottom()
    }
  } catch (error) {
    console.error('Không tải được tin nhắn', error)
    phienChatId.value = null
    messages.value = []
  }
}

const clearCurrentSession = () => {
  phienChatId.value = null
  messages.value = []
  changePhienChat(null)
}

const startChat = async () => {
  if (phienChatId.value) return phienChatId.value
  isCreatingSession.value = true
  try {
    if (authStore.isLogin && authStore.userInfo?.id) {
      const payload = {
        nhanVienId: authStore.userInfo.id.toString(),
        tenKhachHang: authStore.userInfo.hoVaTen || authStore.userInfo.name || 'Người dùng nội bộ',
        anhKhachHang: authStore.userInfo.avatar || '',
        loaiPhienChat: 'AI' as const
      }
      const res: any = await taoPhienChatAi(payload)
      const finalData = res?.data?.data || res?.data || res
      if (finalData?.id) {
        phienChatId.value = finalData.id
        changePhienChat(finalData.id)
        await loadMessages()
        return finalData.id
      }
    }
  } catch (error) {
    console.error('Lỗi tạo phiên chat AI nội bộ', error)
  } finally {
    isCreatingSession.value = false
  }
  return null
}

const handleSendMessage = async () => {
  if (!inputMessage.value.trim() || isCreatingSession.value) return
  
  const noiDung = inputMessage.value.trim()
  inputMessage.value = ''

  let activeSessionId = phienChatId.value
  if (!activeSessionId) {
    activeSessionId = await startChat()
  }
  
  if (!activeSessionId) return
  
  const payload = {
    phienChatId: activeSessionId,
    nguoiGuiId: authStore.userInfo?.id?.toString() || 'ADMIN',
    noiDung: noiDung
  }
  
  sendAiMessage(payload).then(() => {
    loadMessages() 
  }).catch((e) => {
    console.error(e)
    clearCurrentSession()
  })
}

const selectFaq = (tag: string) => {
  inputMessage.value = tag
  handleSendMessage()
}

watch(() => authStore.userInfo?.id, (newId) => {
  if (newId) {
    loadSession()
  }
}, { immediate: true })

// Khi mở widget, tự cuộn xuống cuối
watch(isOpen, (val) => {
  if (val) {
    scrollToBottom()
  }
})
</script>

<template>
  <div ref="headerTriggerRef" class="inline-flex">
    <n-tooltip placement="bottom" trigger="hover">
      <template #trigger>
        <CommonWrapper @click="toggleChat">
          <div class="flex items-center gap-1.5 px-1.5 cursor-pointer select-none">
            <n-icon size="18">
              <ChatboxEllipsesOutline />
            </n-icon>
            <span class="text-xs font-medium text-gray-700 whitespace-nowrap">Trợ lý AI</span>
          </div>
        </CommonWrapper>
      </template>
      <span>Trợ lý AI nội bộ</span>
    </n-tooltip>
  </div>

  <Teleport to="body">
    <div v-if="isOpen" class="chat-floating-container" ref="chatWindowRef">
      <div class="chat-window">
        <!-- Header -->
        <div class="chat-header bg-primary">
          <div class="header-info">
            <n-avatar round :size="32" style="background-color: rgba(255,255,255,0.2)">
              <n-icon><FlashOutline /></n-icon>
            </n-avatar>
            <div class="header-text">
              <div class="title">AI Assistant</div>
              <div class="subtitle">
                <span class="dot" style="background-color: #a7f3d0"></span>
                Trợ lý công việc nội bộ
              </div>
            </div>
          </div>
          <n-button text style="color: white" @click="isOpen = false">
            <template #icon><n-icon><CloseOutline /></n-icon></template>
          </n-button>
        </div>

        <!-- Chat Body -->
        <div class="chat-body">
          <div v-if="isCreatingSession" class="loading-state">
            Đang kết nối...
          </div>
          
          <template v-else>
            <div v-if="messages.length === 0" class="welcome-box">
              <n-avatar round :size="48" :style="{ backgroundColor: primaryColor + '15', color: primaryColor }">
                <n-icon><FlashOutline /></n-icon>
              </n-avatar>
              <div class="welcome-title">
                Trợ lý AI nội bộ
              </div>
              <div class="welcome-subtitle">
                Xin chào! Tôi có thể tóm tắt công việc trong ngày theo dữ liệu nội bộ hiện có. Với nhân viên, tôi sẽ kèm thêm ngữ cảnh ca làm hiện tại.
              </div>
            </div>

            <div v-else class="messages-list">
              <div 
                v-for="msg in messages" 
                :key="msg.id" 
                class="message-wrapper"
                :class="{ 'mine': msg.loaiNguoiGui === 'NHAN_VIEN' || msg.loaiNguoiGui === 'KHACH_HANG', 'theirs': msg.loaiNguoiGui === 'AI' || msg.loaiNguoiGui === 'SYSTEM' }"
              >
                <div class="message-bubble" :class="(msg.loaiNguoiGui === 'NHAN_VIEN' || msg.loaiNguoiGui === 'KHACH_HANG') ? 'mine' : 'theirs'">
                  <template v-if="(msg.loaiNguoiGui === 'AI' || msg.loaiNguoiGui === 'SYSTEM')">
                    <div class="markdown-body" v-html="marked.parse(msg.noiDung)"></div>
                  </template>
                  <template v-else>
                    {{ msg.noiDung }}
                  </template>
                </div>
              </div>
              
              <div ref="messagesEndRef"></div>
            </div>
          </template>
        </div>

        <div class="faq-section">
          <div class="faq-header">
            <span class="faq-title">GỢI Ý LỆNH</span>
            <n-button text style="color: #9ca3af; font-size: 16px" @click="showSuggestions = !showSuggestions">
              <template #icon>
                <n-icon><ChevronDownOutline v-if="showSuggestions" /><ChevronUpOutline v-else /></n-icon>
              </template>
            </n-button>
          </div>
          <div v-show="showSuggestions" class="faq-tags">
            <span class="faq-tag" @click="selectFaq('Hôm nay tôi cần xử lý những việc gì?')">Tóm tắt công việc</span>
            <span class="faq-tag" @click="selectFaq('Ca làm hiện tại của tôi như thế nào?')">Ca làm hiện tại</span>
          </div>
        </div>

        <div class="chat-footer">
          <n-input
            v-model:value="inputMessage"
            placeholder="Yêu cầu AI hỗ trợ..."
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
            Powered by <span class="brand">Elora Fashion AI</span>
          </div>
        </div>
      </div>
    </div>
  </Teleport>
</template>

<style scoped>
.chat-floating-container {
  position: fixed;
  bottom: 24px;
  right: 24px;
  z-index: 9999;
  animation: slide-up-fade 0.25s cubic-bezier(0.16, 1, 0.3, 1);
}

@keyframes slide-up-fade {
  from {
    opacity: 0;
    transform: translateY(16px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.chat-window {
  width: 360px;
  height: 540px;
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

.chat-footer {
  padding: 16px;
  background: white;
  border-top: 1px solid rgba(0,0,0,0.04);
  display: flex;
  flex-direction: column;
  gap: 12px;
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
  padding: 16px;
  border-top: 1px solid rgba(0,0,0,0.04);
  background: linear-gradient(180deg, rgba(249,250,251,0) 0%, rgba(249,250,251,0.5) 100%);
}

.faq-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.faq-title {
  font-size: 12px;
  font-weight: 700;
  color: #6b7280;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  display: flex;
  align-items: center;
  gap: 6px;
}

.faq-title::before {
  content: '';
  display: inline-block;
  width: 4px;
  height: 12px;
  background-color: v-bind('primaryColor');
  border-radius: 2px;
}

.faq-tags {
  display: flex;
  flex-wrap: nowrap;
  gap: 10px;
  overflow-x: auto;
  padding-bottom: 4px;
  -ms-overflow-style: none;  /* IE and Edge */
  scrollbar-width: none;  /* Firefox */
}

.faq-tags::-webkit-scrollbar {
  display: none;
}

.faq-tag {
  white-space: nowrap;
  flex-shrink: 0;
  padding: 8px 14px;
  border: 1px solid rgba(0,0,0,0.06);
  border-radius: 20px;
  font-size: 13px;
  color: #4b5563;
  cursor: pointer;
  background-color: white;
  transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 1px 2px rgba(0,0,0,0.02);
  font-weight: 500;
}

.faq-tag:hover {
  background-color: white;
  border-color: v-bind('primaryColor');
  color: v-bind('primaryColor');
  box-shadow: 0 4px 12px rgba(0,0,0,0.08);
  transform: translateY(-1px);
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
