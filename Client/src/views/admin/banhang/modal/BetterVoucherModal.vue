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

const isSameVoucher = computed(() => props.currentVoucher && props.newVoucher && props.currentVoucher.id === props.newVoucher.id)
const isWorse = computed(() => isSameVoucher.value && giamGiaMoi.value < giamGiaCu.value)

const modalTitle = computed(() => {
  if (props.errorMessage) return 'Phiếu giảm giá không còn đủ điều kiện'
  if (isSameVoucher.value) {
    if (giamGiaMoi.value < giamGiaCu.value) return 'Phiếu giảm giá bị giảm giá trị'
    if (giamGiaMoi.value > giamGiaCu.value) return 'Phiếu giảm giá tăng giá trị'
    return 'Phiếu giảm giá đã thay đổi'
  }
  return 'Có phiếu giảm giá tốt hơn'
})

const modalMessage = computed(() => {
  if (props.errorMessage) return props.errorMessage
  if (isWorse.value) return 'Giá trị của phiếu giảm giá đang áp dụng đã bị thay đổi xuống mức thấp hơn!'
  if (isSameVoucher.value && giamGiaMoi.value > giamGiaCu.value) return 'Giá trị của phiếu giảm giá đang áp dụng vừa được tăng lên!'
  if (isSameVoucher.value) return 'Thông tin của phiếu giảm giá đang áp dụng vừa có sự thay đổi!'
  return 'Có phiếu giảm giá tốt hơn cho đơn hàng của bạn!'
})
</script>

<template>
  <n-modal
    :show="show"
    @update:show="handleClose"
    preset="card"
    :style="{ width: '500px', borderRadius: '12px' }"
    :closable="true"
    :title="modalTitle"
  >
    <template #header>
      <div class="flex items-center gap-2">
        <n-icon size="24" :color="errorMessage || (!newVoucher) || isWorse ? '#EF4444' : '#A88148'">
          <InfoCircleFilled v-if="!errorMessage && newVoucher && !isWorse" />
          <CloseOutlined v-else />
        </n-icon>
        <span class="text-lg font-bold text-gray-800">
          {{ modalTitle }}
        </span>
      </div>
    </template>

    <div class="flex flex-col gap-4">
      <!-- Banner -->
      <div :style="`background-color: ${errorMessage || (!newVoucher) || isWorse ? '#fef2f2' : '#FDF9F1'}; border: 1px solid ${errorMessage || (!newVoucher) || isWorse ? '#fca5a5' : '#e8d5b0'};`" class="rounded-md p-3 flex items-center gap-2" >
        <n-icon size="18" :color="errorMessage || (!newVoucher) || isWorse ? '#EF4444' : '#A88148'"><CheckCircleFilled v-if="!errorMessage && newVoucher && !isWorse"/><InfoCircleFilled v-else/></n-icon>
        <span class="font-medium" :style="`color: ${errorMessage || (!newVoucher) || isWorse ? '#ef4444' : '#A88148'};`">{{ modalMessage }}</span>
      </div>

      <!-- Compare Vouchers -->
      <div :class="['grid gap-4', (newVoucher && currentVoucher) ? 'grid-cols-2' : 'grid-cols-1']">
        <!-- Voucher Hiện tại -->
        <div v-if="currentVoucher" :class="['flex flex-col gap-2', !newVoucher ? 'items-center text-center' : '']">
          <span class="text-sm text-gray-500">
            {{ isSameVoucher ? 'Giá trị cũ' : 'Phiếu giảm giá hiện tại' }}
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
          <span v-if="currentVoucher" class="text-xs text-gray-500">
            Loại: {{ currentVoucher.loaiGiamGia === 'PHAN_TRAM' ? 'Phần trăm (' + currentVoucher.giaTriGiam + '%)' : 'Tiền mặt (' + fmt(currentVoucher.giaTriGiam) + ')' }}
          </span>
          <span v-if="currentVoucher?.loaiGiamGia === 'PHAN_TRAM' && currentVoucher?.giamToiDa" class="text-xs text-gray-500">
            Tối đa: {{ fmt(currentVoucher.giamToiDa) }}
          </span>
          <span v-if="currentVoucher?.giaTriGiamToiThieu" class="text-xs text-gray-500">
            Đơn tối thiểu: {{ fmt(currentVoucher.giaTriGiamToiThieu) }}
          </span>
          <span v-if="giamGiaCu > 0" class="text-gray-600 text-sm mt-1">
            Mức giảm: <span class="line-through text-gray-400">{{ fmt(giamGiaCu) }}</span>
          </span>
        </div>

        <!-- Voucher Mới -->
        <div v-if="newVoucher" :class="['flex flex-col gap-2', !currentVoucher ? 'items-center text-center' : '']">
          <span class="text-sm font-semibold" style="color: #A88148;">{{ isSameVoucher ? 'Giá trị mới' : 'Phiếu giảm giá mới' }}</span>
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
          <span v-if="newVoucher" class="text-xs text-gray-500">
            Loại: <span style="font-weight: 500; color: #A88148;">{{ newVoucher.loaiGiamGia === 'PHAN_TRAM' ? 'Phần trăm (' + newVoucher.giaTriGiam + '%)' : 'Tiền mặt (' + fmt(newVoucher.giaTriGiam) + ')' }}</span>
          </span>
          <span v-if="newVoucher?.loaiGiamGia === 'PHAN_TRAM' && newVoucher?.giamToiDa" class="text-xs text-gray-500">
            Tối đa: <span style="color: #A88148;">{{ fmt(newVoucher.giamToiDa) }}</span>
          </span>
          <span v-if="newVoucher?.giaTriGiamToiThieu" class="text-xs text-gray-500">
            Đơn tối thiểu: <span style="color: #A88148;">{{ fmt(newVoucher.giaTriGiamToiThieu) }}</span>
          </span>
          <span class="text-gray-600 text-sm font-medium mt-1">
            Mức giảm: <span style="color: #A88148; font-weight: bold; font-size: 1.1em;">{{ fmt(giamGiaMoi) }}</span>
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
        <div v-if="giamGiaMoi > 0 && !errorMessage" class="flex justify-between text-gray-500">
          <span>Giảm giá:</span>
          <span class="font-bold" style="color: #A88148;">-{{ fmt(giamGiaMoi) }}</span>
        </div>
      </div>

      <n-divider style="margin: 0;" />
      
      <div class="flex justify-between items-center">
        <span class="font-bold text-gray-800">Tổng thanh toán:</span>
        <span class="font-bold text-lg" style="color: #A88148;">{{ fmt(errorMessage ? tongTienHang : tongThanhToanMoi) }}</span>
      </div>
    </div>

    <!-- Actions -->
    <template #footer>
      <div class="flex justify-center gap-3 w-full">
        <n-button 
          v-if="!errorMessage && !isSameVoucher && newVoucher"
          @click="handleKeepOld" 
          ghost 
          style="background-color: #fff; border: 1.5px solid #A88148; color: #A88148; border-radius: 6px; font-weight: 500;"
        >
          {{ currentVoucher ? 'Giữ phiếu giảm giá cũ' : 'Bỏ qua' }}
        </n-button>
        <n-button 
          v-if="errorMessage || isSameVoucher || !newVoucher"
          @click="handleRemoveAndContinue" 
          ghost 
          style="background-color: #fff; border: 1.5px solid #EF4444; color: #EF4444; border-radius: 6px; font-weight: 500;"
        >
          Bỏ phiếu giảm giá
        </n-button>
        <n-button 
          v-if="newVoucher && (!errorMessage || !isSameVoucher)"
          @click="handleUseNew" 
          style="background-color: #A88148; border: none; color: white; border-radius: 6px; font-weight: 500;"
        >
          {{ isSameVoucher ? 'Xác nhận áp dụng mức mới' : (currentVoucher ? 'Dùng phiếu giảm giá mới' : 'Áp dụng mã này') }}
        </n-button>
      </div>
    </template>
  </n-modal>
</template>

<style scoped>
/* Tuỳ chỉnh font theo thiết kế, vicons */
</style>
