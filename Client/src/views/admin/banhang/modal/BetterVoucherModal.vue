<script setup lang="ts">
import { computed } from 'vue'
import { NModal, NButton, NIcon, NText } from 'naive-ui'
import { CloseOutlined, InfoCircleFilled, CheckCircleFilled } from '@vicons/antd'
import type { PhieuGiamGiaThichHopResponse } from '@/service/api/admin/banhang'

const props = defineProps<{
  show: boolean
  currentVoucher: PhieuGiamGiaThichHopResponse | null
  newVoucher: PhieuGiamGiaThichHopResponse | null
  tongTienHang: number
  errorMessage?: string
}>()

const emit = defineEmits<{
  (e: 'update:show', value: boolean): void
  (e: 'keep-old'): void
  (e: 'use-new'): void
  (e: 'remove-and-continue'): void
}>()

const fmt = (v: number) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(v || 0)

function calculateGiamGia(pgg: PhieuGiamGiaThichHopResponse | null, tongTien: number): number {
  if (!pgg) return 0
  if (pgg.loaiGiamGia === 'PHAN_TRAM') {
    let giam = (tongTien * pgg.giaTriGiam) / 100
    if (pgg.giamToiDa && giam > pgg.giamToiDa) giam = pgg.giamToiDa
    return giam
  } else {
    return pgg.giaTriGiam
  }
}

const giamGiaCu = computed(() => calculateGiamGia(props.currentVoucher, props.tongTienHang))
const giamGiaMoi = computed(() => calculateGiamGia(props.newVoucher, props.tongTienHang))

const tietKiemThem = computed(() => {
  const t = giamGiaMoi.value - giamGiaCu.value
  return t > 0 ? t : 0
})

const tongThanhToanMoi = computed(() => {
  const sum = props.tongTienHang - giamGiaMoi.value
  return sum > 0 ? sum : 0
})

const handleClose = () => {
  emit('update:show', false)
}

const handleKeepOld = () => {
  emit('keep-old')
}

const handleUseNew = () => {
  emit('use-new')
}

const handleRemoveAndContinue = () => {
  emit('remove-and-continue')
}
</script>

<template>
  <n-modal
    :show="show"
    @update:show="handleClose"
    preset="card"
    :style="{ width: '500px', borderRadius: '12px' }"
    :closable="true"
    :title="(errorMessage && !newVoucher) ? 'Phiếu giảm giá không hợp lệ' : 'Có phiếu giảm giá tốt hơn'"
  >
    <template #header>
      <div class="flex items-center gap-2">
        <n-icon size="24" :color="(errorMessage && !newVoucher) ? '#EF4444' : '#A88148'">
          <InfoCircleFilled v-if="!(errorMessage && !newVoucher)" />
          <CloseOutlined v-else />
        </n-icon>
        <span class="text-lg font-bold text-gray-800">
          {{ (errorMessage && !newVoucher) ? 'Phiếu giảm giá không hợp lệ' : 'Có phiếu giảm giá tốt hơn' }}
        </span>
      </div>
    </template>

    <div class="flex flex-col gap-4">
      <!-- Banner -->
      <div v-if="newVoucher" style="background-color: #FDF9F1; border: 1px solid #e8d5b0;" class="rounded-md p-3 flex items-center gap-2" >
        <n-icon size="18" color="#A88148"><CheckCircleFilled /></n-icon>
        <span class="font-medium" style="color: #A88148;">Có phiếu giảm giá tốt hơn cho đơn hàng của bạn!</span>
      </div>

      <!-- Compare Vouchers -->
      <div :class="['grid gap-4', (newVoucher && currentVoucher) ? 'grid-cols-2' : 'grid-cols-1']">
        <!-- Voucher Hiện tại -->
        <div v-if="currentVoucher" :class="['flex flex-col gap-2', !newVoucher ? 'items-center text-center' : '']">
          <span class="text-sm text-gray-500">
            Phiếu giảm giá hiện tại 
            <span v-if="errorMessage" style="color: #ef4444; font-weight: 500;"> - {{ errorMessage }}</span>
          </span>
          <span class="px-3 py-1 rounded-full text-sm font-semibold w-max" :style="errorMessage ? 'background-color: #fef2f2; color: #ef4444; border: 1px solid #fca5a5;' : 'background-color: #f3f4f6; color: #6b7280; border: 1px solid #d1d5db;'">
            {{ currentVoucher?.maPhieuGiamGia || 'Không có' }}
          </span>
          <span v-if="currentVoucher?.doiTuongApDung" class="text-xs text-gray-500">
            Đối tượng: {{ currentVoucher.doiTuongApDung === 'TAT_CA' ? 'Công khai' : 'Cá nhân' }}
            <span v-if="currentVoucher.doiTuongApDung === 'CA_NHAN' && currentVoucher.trangThaiPhieuGiamGiaCaNhan && currentVoucher.trangThaiPhieuGiamGiaCaNhan !== 'ACTIVE'"
                  style="color: #ef4444">
              (Đã huỷ)
            </span>
          </span>
          <span v-if="giamGiaCu > 0" class="text-gray-600 text-sm">
            Giảm: <span class="line-through text-gray-400">{{ fmt(giamGiaCu) }}</span>
          </span>
        </div>

        <!-- Voucher Mới -->
        <div v-if="newVoucher" :class="['flex flex-col gap-2', !currentVoucher ? 'items-center text-center' : '']">
          <span class="text-sm font-semibold" style="color: #A88148;">Phiếu giảm giá mới</span>
          <span class="px-3 py-1 rounded-full text-sm font-semibold w-max" style="background-color: #FDF9F1; color: #A88148; border: 1px solid #e8d5b0;">
            {{ newVoucher?.maPhieuGiamGia || 'Không có' }}
          </span>
          <span v-if="newVoucher?.doiTuongApDung" class="text-xs text-gray-500">
            Đối tượng: {{ newVoucher.doiTuongApDung === 'TAT_CA' ? 'Công khai' : 'Cá nhân' }}
            <span v-if="newVoucher.doiTuongApDung === 'CA_NHAN' && newVoucher.trangThaiPhieuGiamGiaCaNhan && newVoucher.trangThaiPhieuGiamGiaCaNhan !== 'ACTIVE'"
                  style="color: #ef4444">
              (Đã huỷ)
            </span>
          </span>
          <span class="text-gray-600 text-sm font-medium">
            Giảm: <span style="color: #A88148; font-weight: bold;">{{ fmt(giamGiaMoi) }}</span>
          </span>
        </div>
      </div>

      <!-- Tiết kiệm thêm -->
      <div v-if="!errorMessage && tietKiemThem > 0" style="background-color: #FDF9F1;" class="rounded-md p-3 flex justify-between items-center text-sm">
        <span class="font-bold text-gray-800">{{ currentVoucher ? 'Bạn tiết kiệm thêm:' : 'Bạn tiết kiệm được:' }}</span>
        <span class="font-bold" style="color: #A88148;">+{{ fmt(tietKiemThem) }}</span>
      </div>

      <n-divider style="margin: 0;" />

      <!-- Tổng tiền -->
      <div class="flex flex-col gap-2 text-sm">
        <div class="flex justify-between text-gray-500">
          <span>Tổng tiền hàng:</span>
          <span class="font-bold text-gray-800">{{ fmt(tongTienHang) }}</span>
        </div>
        <div v-if="giamGiaMoi > 0" class="flex justify-between text-gray-500">
          <span>Giảm giá:</span>
          <span class="font-bold" style="color: #A88148;">-{{ fmt(giamGiaMoi) }}</span>
        </div>
      </div>

      <n-divider style="margin: 0;" />
      
      <div class="flex justify-between items-center">
        <span class="font-bold text-gray-800">Tổng thanh toán:</span>
        <span class="font-bold text-lg" style="color: #A88148;">{{ fmt(tongThanhToanMoi) }}</span>
      </div>
    </div>

    <!-- Actions -->
    <template #footer>
      <div class="flex justify-center gap-3 w-full">
        <n-button 
          v-if="!errorMessage"
          @click="handleKeepOld" 
          ghost 
          style="background-color: #fff; border: 1.5px solid #A88148; color: #A88148; border-radius: 6px; font-weight: 500;"
        >
          {{ currentVoucher ? 'Giữ phiếu giảm giá cũ' : 'Bỏ qua' }}
        </n-button>
        <n-button 
          v-if="errorMessage"
          @click="handleRemoveAndContinue" 
          ghost 
          style="background-color: #fff; border: 1.5px solid #EF4444; color: #EF4444; border-radius: 6px; font-weight: 500;"
        >
          Bỏ phiếu giảm giá cũ và tiếp tục
        </n-button>
        <n-button 
          v-if="newVoucher"
          @click="handleUseNew" 
          style="background-color: #A88148; border: none; color: white; border-radius: 6px; font-weight: 500;"
        >
          {{ currentVoucher ? 'Dùng phiếu giảm giá mới' : 'Áp dụng mã này' }}
        </n-button>
      </div>
    </template>
  </n-modal>
</template>

<style scoped>
/* Tuỳ chỉnh font theo thiết kế, vicons */
</style>
