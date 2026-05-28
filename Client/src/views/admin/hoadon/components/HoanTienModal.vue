<script setup lang="ts">
import { ref } from 'vue'
import { NModal, NButton, NIcon, useMessage } from 'naive-ui'
import { hoanTienHoaDon } from '@/service/api/admin/hoadon'
import { CheckmarkCircleOutline, ArrowBackOutline, InformationCircleOutline, CloseOutline } from '@vicons/ionicons5'

const props = defineProps<{
  hoaDonId: string
  maHoaDon: string
  tenKhachHang: string
  phuongThucThanhToan: string
  soTienHoan: number
}>()

const emit = defineEmits(['success'])
const message = useMessage()

const showModal = ref(false)
const isLoading = ref(false)

const openModal = () => {
  showModal.value = true
}

const closeModal = () => {
  showModal.value = false
}

const formatCurrency = (val: number) =>
  new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val || 0)

const handleConfirm = async () => {
  if (!props.hoaDonId) return
  isLoading.value = true
  try {
    await hoanTienHoaDon(props.hoaDonId)
    message.success('Đã xác nhận hoàn phí thành công')
    emit('success')
    closeModal()
  } catch (error: any) {
    message.error(error.message || 'Lỗi khi hoàn tiền hóa đơn')
  } finally {
    isLoading.value = false
  }
}

defineExpose({ openModal, closeModal })
</script>

<template>
  <NModal v-model:show="showModal" :mask-closable="false">
    <div class="bg-white rounded-xl w-[450px] overflow-hidden flex flex-col relative shadow-xl">
      <!-- Header -->
      <div class="px-6 py-4 border-b flex justify-between items-start">
        <div class="flex items-center gap-3">
          <div class="w-8 h-8 rounded-full bg-orange-50 flex items-center justify-center text-orange-500 cursor-pointer" @click="closeModal">
            <NIcon size="18"><ArrowBackOutline /></NIcon>
          </div>
          <div>
            <h2 class="text-lg font-bold text-gray-800 m-0 leading-tight">Xác nhận hoàn phí</h2>
            <p class="text-xs text-gray-500 m-0 mt-0.5">Mã đơn: <span class="font-semibold text-gray-700">{{ maHoaDon }}</span></p>
          </div>
        </div>
        <div class="w-8 h-8 flex items-center justify-center text-gray-400 cursor-pointer hover:bg-gray-100 rounded" @click="closeModal">
          <NIcon size="20"><CloseOutline /></NIcon>
        </div>
      </div>

      <!-- Content -->
      <div class="p-6 pb-2">
        <!-- Info Card -->
        <div class="bg-[#fff8f3] border border-[#ffedd5] rounded-xl p-4 mb-4">
          <div class="flex items-center gap-2 text-orange-600 font-semibold mb-3 text-sm">
            <NIcon size="16"><InformationCircleOutline /></NIcon>
            Thông tin hoàn phí
          </div>
          
          <div class="space-y-3 text-[14px]">
            <div class="flex justify-between text-gray-600">
              <span>Khách hàng:</span>
              <span class="font-bold text-gray-800">{{ tenKhachHang || 'Khách lẻ' }}</span>
            </div>
            <div class="flex justify-between text-gray-600">
              <span>Phương thức đã thanh toán:</span>
              <span class="font-bold text-gray-800">{{ phuongThucThanhToan || 'Tiền mặt' }}</span>
            </div>
            <div class="border-t border-orange-100 my-1 pt-3 flex justify-between items-center">
              <span class="text-gray-700 font-semibold">Số tiền cần hoàn:</span>
              <span class="text-orange-600 font-bold text-lg">{{ formatCurrency(soTienHoan) }}</span>
            </div>
          </div>
        </div>

        <!-- Note Card -->
        <div class="bg-[#f0f9ff] text-[#0284c7] rounded-xl p-4 text-[13px] leading-relaxed flex items-start gap-2">
          <NIcon size="18" class="mt-0.5 shrink-0"><InformationCircleOutline /></NIcon>
          <span>
            Đây là đơn hàng online đã thanh toán chuyển khoản và bị hủy. Sau khi xác nhận, hệ thống sẽ ghi nhận cửa hàng đã hoàn trả tiền cho khách.
          </span>
        </div>
      </div>

      <!-- Footer -->
      <div class="px-6 py-4 flex justify-end gap-3 mt-2">
        <NButton 
          size="large"
          class="px-6 rounded font-semibold text-gray-600 border border-gray-200 bg-white"
          @click="closeModal"
          :disabled="isLoading"
        >
          Hủy bỏ
        </NButton>
        <NButton 
          size="large"
          type="warning" 
          class="px-6 rounded font-semibold text-white border-none"
          style="background-color: #A88148;"
          :loading="isLoading"
          @click="handleConfirm"
        >
          <template #icon v-if="!isLoading">
            <NIcon><CheckmarkCircleOutline /></NIcon>
          </template>
          Xác nhận đã hoàn phí
        </NButton>
      </div>
    </div>
  </NModal>
</template>
