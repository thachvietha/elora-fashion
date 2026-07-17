<script setup lang="ts">
import { ref, watch, onUnmounted, computed } from 'vue'
import { NModal, NButton, useMessage, NIcon } from 'naive-ui'
import { CloseOutline, InformationCircleOutline, TimeOutline } from '@vicons/ionicons5'

const props = defineProps<{
  show: boolean
  amount: number
  orderCode: string
  isPaid: boolean // Received from parent via websocket
}>()

const emit = defineEmits<{
  (e: 'update:show', val: boolean): void
  (e: 'confirm-payment'): void
}>()

const message = useMessage()

// CONFIG YOUR BANK DETAILS HERE
const BANK_BIN = 'MB' // Hoặc mã BIN ngân hàng
const ACCOUNT_NO = '0000000001' // Số tài khoản
const ACCOUNT_NAME = 'THACH VIET HA' // Tên chủ tài khoản

const timeLeft = ref(300) // 5 minutes
let timer: ReturnType<typeof setInterval> | null = null

const startTimer = () => {
  timeLeft.value = 300
  if (timer) clearInterval(timer)
  timer = setInterval(() => {
    if (timeLeft.value > 0) {
      timeLeft.value--
    } else {
      if (timer) clearInterval(timer)
    }
  }, 1000)
}

watch(() => props.show, (newVal) => {
  if (newVal && !props.isPaid) {
    startTimer()
  } else {
    if (timer) clearInterval(timer)
  }
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})

const qrDataUrl = computed(() => {
    if (timeLeft.value === 0) return null
    // Generate VietQR URL via img.vietqr.io
    const template = 'compact'
    return `https://img.vietqr.io/image/${BANK_BIN}-${ACCOUNT_NO}-${template}.png?amount=${props.amount}&addInfo=${props.orderCode}&accountName=${encodeURIComponent(ACCOUNT_NAME)}`
})

const formatMoney = (v: number) => {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(v)
}

const formatTime = (seconds: number) => {
  const m = Math.floor(seconds / 60)
  const s = seconds % 60
  return `${m}:${s < 10 ? '0' : ''}${s}`
}

const handleConfirm = () => {
  emit('confirm-payment')
  emit('update:show', false)
}

const handleClose = () => {
  emit('update:show', false)
}
</script>

<template>
  <n-modal
    :show="show"
    @update:show="(v) => emit('update:show', v)"
    preset="card"
    style="width: 450px; border-radius: 12px; padding: 0"
    :bordered="false"
    :closable="false"
  >
    <div class="relative bg-white rounded-xl p-6 flex flex-col items-center">
      <!-- Icon & Close button -->
      <div class="absolute top-4 left-4">
        <div class="w-8 h-8 rounded-full bg-[#A88148] text-white flex items-center justify-center">
          <n-icon size="20"><InformationCircleOutline /></n-icon>
        </div>
      </div>
      <div class="absolute top-4 right-4">
        <n-button text style="font-size: 24px; color: #9ca3af;" @click="handleClose">
          <n-icon><CloseOutline /></n-icon>
        </n-button>
      </div>

      <!-- Tiêu đề / Số tiền -->
      <div class="mt-8 mb-2">
        <h2 class="text-3xl font-bold text-[#A88148] tracking-tight">{{ formatMoney(amount) }}</h2>
      </div>
      <div class="px-4 py-1 bg-gray-100 text-gray-500 rounded-full text-sm font-medium mb-6">
        Mã đơn: {{ orderCode }}
      </div>

      <!-- QR Code -->
      <div class="w-full max-w-[320px] bg-gray-50 rounded-2xl p-4 flex flex-col items-center border border-gray-100 shadow-sm relative min-h-[300px] justify-center">
        <img v-if="qrDataUrl" :src="qrDataUrl" alt="VietQR" class="w-full h-auto rounded-lg mb-4" />
        
        <div v-if="!isPaid && timeLeft === 0" class="text-red-500 font-bold mb-4 text-center">
          Mã QR đã hết hạn. Vui lòng tắt và mở lại để tạo mã mới!
        </div>
        
        <div class="text-sm font-medium text-gray-500 mb-2" v-if="!isPaid && timeLeft > 0">
          Quét mã QR qua ứng dụng Ngân hàng
        </div>
      </div>

      <!-- Countdown -->
      <div v-if="!isPaid && timeLeft > 0" class="mt-6 w-full max-w-[320px]">
        <div class="flex items-center justify-center gap-2 bg-[#fefdf0] border border-[#fde68a] text-[#d97706] py-3 rounded-lg font-medium text-[15px]">
          <n-icon size="18"><TimeOutline /></n-icon>
          Mã hết hạn sau: <span class="font-bold text-[#b45309]">{{ formatTime(timeLeft) }}</span>
        </div>
      </div>

      <div class="mt-4 w-full max-w-[320px] text-center text-sm font-medium" :class="isPaid ? 'text-[#A88148]' : (timeLeft === 0 ? 'text-red-500' : 'text-gray-500')">
        {{ isPaid ? 'Đã nhận được thanh toán từ SePay!' : (timeLeft === 0 ? '' : 'Đang chờ thanh toán từ SePay...') }}
      </div>

      <!-- Action Button -->
      <div class="mt-4 w-full max-w-[320px]">
        <n-button
          block
          size="large"
          type="primary"
          :disabled="!isPaid"
          :style="!isPaid ? 'background-color: #e5e7eb; border-color: #e5e7eb; color: #9ca3af; border-radius: 8px; font-weight: 600; font-size: 16px; height: 48px;' : 'background-color: #A88148; border-color: #A88148; color: white; border-radius: 8px; font-weight: 600; font-size: 16px; height: 48px;'"
          @click="handleConfirm"
        >
          Xác nhận đã thanh toán
        </n-button>
      </div>
    </div>
  </n-modal>
</template>
