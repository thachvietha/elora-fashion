<script setup lang="ts">
import { ref, watch, onUnmounted, computed } from 'vue'
import { NModal, NButton, NIcon } from 'naive-ui'
import { CloseOutline, TimeOutline, QrCodeOutline } from '@vicons/ionicons5'
import QRCode from 'qrcode'

const props = defineProps<{
  show: boolean
  paymentUrl: string
  orderCode: string
  totalAmount: number
}>()

const emit = defineEmits<{
  (e: 'update:show', val: boolean): void
  (e: 'confirm-payment'): void
  (e: 'cancel'): void
}>()

const loading = ref(false)
const qrDataUrl = ref('')
const timeLeft = ref(900) // 15 phút
let timer: any = null

const formattedTime = computed(() => {
  const m = Math.floor(timeLeft.value / 60)
  const s = timeLeft.value % 60
  return `${m}:${s.toString().padStart(2, '0')}`
})

const formatMoney = (v: number) =>
  new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(v)

watch(
  () => props.show,
  async (v) => {
    if (v) {
      await generateQR()
      startTimer()
    } else {
      stopTimer()
    }
  }
)

async function generateQR() {
  loading.value = true
  qrDataUrl.value = ''
  try {
    qrDataUrl.value = await QRCode.toDataURL(props.paymentUrl, {
      width: 280,
      margin: 1,
      color: { dark: '#000000', light: '#ffffff' }
    })
  } catch {
    qrDataUrl.value = ''
  } finally {
    loading.value = false
  }
}

function startTimer() {
  timeLeft.value = 900
  stopTimer()
  timer = setInterval(() => {
    if (timeLeft.value > 0) {
      timeLeft.value--
    } else {
      stopTimer()
      window.$message?.warning('Mã QR VNPay đã hết hạn!')
      emit('cancel')
      emit('update:show', false)
    }
  }, 1000)
}

function stopTimer() {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
}

onUnmounted(() => stopTimer())

function handleConfirm() {
  stopTimer()
  emit('confirm-payment')
  emit('update:show', false)
}

function handleClose() {
  stopTimer()
  emit('cancel')
  emit('update:show', false)
}
</script>

<template>
  <NModal
    :show="show"
    @update:show="(v) => emit('update:show', v)"
    preset="card"
    style="width: 440px; border-radius: 16px; padding: 0; overflow: hidden"
    :bordered="false"
    :closable="false"
    :mask-closable="false"
  >
    <div class="relative bg-white flex flex-col items-center px-6 pb-6 pt-10">
      <!-- Close button -->
      <button
        class="absolute top-3 right-3 w-8 h-8 rounded-full bg-gray-100 hover:bg-gray-200 flex items-center justify-center transition-colors"
        @click="handleClose"
      >
        <NIcon size="18" :component="CloseOutline" />
      </button>

      <!-- Header -->
      <div class="flex flex-col items-center mb-5">
        <div class="w-12 h-12 rounded-full bg-[#A88148] flex items-center justify-center mb-3">
          <NIcon size="26" color="white" :component="QrCodeOutline" />
        </div>
        <h2 class="text-2xl font-bold text-[#A88148]">{{ formatMoney(totalAmount) }}</h2>
        <div class="mt-1 px-3 py-0.5 bg-amber-50 text-amber-700 rounded-full text-sm font-medium border border-amber-200">
          Mã đơn: {{ orderCode }}
        </div>
      </div>

      <!-- QR box -->
      <div
        class="w-full max-w-[300px] bg-gray-50 rounded-2xl p-4 flex flex-col items-center border border-gray-100 shadow-sm min-h-[280px] justify-center"
      >
        <div v-if="loading" class="flex flex-col items-center gap-3">
          <div class="animate-spin w-8 h-8 border-4 border-[#A88148] border-t-transparent rounded-full" />
          <span class="text-gray-500 text-sm">Đang tạo mã QR...</span>
        </div>
        <template v-else>
          <img v-if="qrDataUrl" :src="qrDataUrl" alt="VNPay QR" class="w-full h-auto rounded-lg" />
          <span v-else class="text-red-500 text-sm font-medium">Không thể tải mã QR</span>
        </template>
      </div>

      <p class="mt-3 text-gray-500 text-sm text-center">
        Mở <span class="font-semibold text-gray-700">ứng dụng ngân hàng</span> và quét mã QR để thanh toán
      </p>

      <!-- Countdown -->
      <div class="mt-4 w-full max-w-[300px]">
        <div
          class="flex items-center justify-center gap-2 bg-amber-50 border border-amber-200 text-amber-700 py-2.5 rounded-lg text-sm font-medium"
        >
          <NIcon size="16" :component="TimeOutline" />
          Mã hết hạn sau:
          <span class="font-bold text-amber-800">{{ formattedTime }}</span>
        </div>
      </div>

      <!-- Confirm button -->
      <div class="mt-4 w-full max-w-[300px] flex flex-col gap-2">
        <NButton
          block
          size="large"
          type="primary"
          style="background-color: #A88148; border-color: #A88148; border-radius: 8px; font-weight: 600; font-size: 15px; height: 46px;"
          @click="handleConfirm"
        >
          Tôi đã thanh toán xong
        </NButton>
        <NButton block size="medium" quaternary @click="handleClose" style="color: #6b7280;">
          Hủy thanh toán
        </NButton>
      </div>
    </div>
  </NModal>
</template>
