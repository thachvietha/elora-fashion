<script setup lang="ts">
import { ref, watch, onUnmounted, computed } from 'vue'
import { NModal, NButton, useMessage, NIcon } from 'naive-ui'
import { CloseOutline, InformationCircleOutline, TimeOutline } from '@vicons/ionicons5'
import QRCode from 'qrcode'
import { createPayment } from '@/service/api/admin/vnpay'
import { broadcastVNPay } from '@/service/api/admin/banhang'

const props = defineProps<{
  show: boolean
  amount: number
  orderCode: string
  
  customerName?: string
  customerPhone?: string
  customerAddress?: string
  customerEmail?: string
  deliveryType?: string
  shippingFee?: number
  discountVoucher?: string
  discountDescription?: string
  discountAmount?: number
  totalBeforeDiscount?: number
  totalAfterDiscount?: number
}>()

const emit = defineEmits<{
  (e: 'update:show', val: boolean): void
  (e: 'confirm-payment'): void
}>()

const message = useMessage()

const loading = ref(false)
const qrDataUrl = ref('')
const timeLeft = ref(300)
let timer: any = null

const formattedTime = computed(() => {
  const m = Math.floor(timeLeft.value / 60)
  const s = timeLeft.value % 60
  return `${m}:${s.toString().padStart(2, '0')}`
})

const formatMoney = (v: number) => {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(v)
}

const getExpiryKey = () => `vnpay_timer_${props.orderCode}`

watch(() => props.show, async (v) => {
  if (v) {
    const expiryKey = getExpiryKey()
    const now = Date.now()

    timeLeft.value = 300
    localStorage.setItem(expiryKey, String(now + 300 * 1000))

    loading.value = true
    qrDataUrl.value = ''
    try {
      const res = await createPayment({
        amount: props.amount,
        orderInfo: `Thanh toan don hang ${props.orderCode}`,
        txnRef: `${props.orderCode}_${Date.now()}`
      })
      
      const responseData = res.data || (res as any)
      const paymentUrl = responseData.paymentUrl || (responseData.data && responseData.data.paymentUrl)
      
      if (paymentUrl) {
        qrDataUrl.value = await QRCode.toDataURL(paymentUrl, { width: 300, margin: 1, color: { dark: '#000000', light: '#ffffff' } })
        startTimer()
        // Broadcast to RN App
        broadcastVNPay(props.orderCode, {
          amount: props.amount,
          orderCode: props.orderCode,
          paymentUrl: paymentUrl,
          action: 'SHOW',
          customerName: props.customerName,
          customerPhone: props.customerPhone,
          customerAddress: props.customerAddress,
          customerEmail: props.customerEmail,
          deliveryType: props.deliveryType,
          shippingFee: props.shippingFee,
          discountVoucher: props.discountVoucher,
          discountDescription: props.discountDescription,
          discountAmount: props.discountAmount,
          totalBeforeDiscount: props.totalBeforeDiscount,
          totalAfterDiscount: props.totalAfterDiscount
        })
      } else {
        message.error('Không nhận được URL thanh toán từ VNPay')
      }
    } catch (e: any) {
      message.error(e.response?.data?.message || e.message || 'Lỗi tạo giao dịch VNPay')
    } finally {
      loading.value = false
    }
  } else {
    stopTimer()
  }
})

function startTimer() {
  stopTimer()
  timer = setInterval(() => {
    const expiryKey = getExpiryKey()
    const storedExpiry = localStorage.getItem(expiryKey)
    
    if (storedExpiry) {
      const remaining = Math.floor((Number(storedExpiry) - Date.now()) / 1000)
      if (remaining > 0) {
        timeLeft.value = remaining
      } else {
        timeLeft.value = 0
        stopTimer()
        localStorage.removeItem(expiryKey)
        message.warning('Mã thanh toán VNPay đã hết hạn!')
        handleClose()
      }
    } else {
      if (timeLeft.value > 0) {
        timeLeft.value--
      } else {
        stopTimer()
        message.warning('Mã thanh toán VNPay đã hết hạn!')
        handleClose()
      }
    }
  }, 1000)
}

function stopTimer() {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
}

onUnmounted(() => {
  stopTimer()
})

const handleConfirm = () => {
  localStorage.removeItem(getExpiryKey())
  broadcastVNPay(props.orderCode, { amount: props.amount, orderCode: props.orderCode, paymentUrl: '', action: 'SUCCESS' })
  emit('confirm-payment')
  emit('update:show', false)
}

const handleClose = () => {
  broadcastVNPay(props.orderCode, { amount: props.amount, orderCode: props.orderCode, paymentUrl: '', action: 'CLOSE' })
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
        <div v-if="loading" class="flex flex-col items-center justify-center">
          <div class="animate-spin w-8 h-8 border-4 border-[#A88148] border-t-transparent rounded-full mb-3"></div>
          <div class="text-gray-500 font-medium">Đang tạo mã QR...</div>
        </div>
        <template v-else>
          <img v-if="qrDataUrl" :src="qrDataUrl" alt="VNPay QR" class="w-full h-auto rounded-lg mb-4" />
          <div v-else class="text-red-500 font-medium mb-4">Không thể tải mã QR</div>
          
          <div class="text-sm font-medium text-gray-500 mb-2">
            Mở ứng dụng Ngân hàng để quét mã QR
          </div>
        </template>
      </div>

      <!-- Countdown -->
      <div class="mt-6 w-full max-w-[320px]">
        <div class="flex items-center justify-center gap-2 bg-[#fefdf0] border border-[#fde68a] text-[#d97706] py-3 rounded-lg font-medium text-[15px]">
          <n-icon size="18"><TimeOutline /></n-icon>
          Mã hết hạn sau: <span class="font-bold text-[#b45309]">{{ formattedTime }}</span>
        </div>
      </div>

      <!-- Action Button -->
      <div class="mt-4 w-full max-w-[320px]">
        <n-button
          block
          size="large"
          type="primary"
          style="background-color: #A88148; border-color: #A88148; color: white; border-radius: 8px; font-weight: 600; font-size: 16px; height: 48px;"
          @click="handleConfirm"
        >
          Xác nhận đã thanh toán
        </n-button>
      </div>
    </div>
  </n-modal>
</template>
