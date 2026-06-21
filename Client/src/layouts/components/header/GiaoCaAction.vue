<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { NButton, NTooltip } from 'naive-ui'
import { useAuthStore, useGiaoCaStore } from '@/store'
import NhanCaModal from '@/views/admin/banhang/modal/NhanCaModal.vue'
import KetCaModal from '@/views/admin/banhang/modal/KetCaModal.vue'
import dayjs from 'dayjs'

const giaoCaStore = useGiaoCaStore()
const authStore = useAuthStore()

const showNhanCaModal = ref(false)
const showKetCaModal = ref(false)
const promptedReceiveShiftId = ref<string | null>(null)
const promptedCloseShiftId = ref<string | null>(null)

// Khi user bấm "Chưa nhận ca vội" — hiện nút ở header để mở lại
const userDismissedNhanCa = ref(false)

const handleGiaoCaClick = () => {
  const trangThai = giaoCaStore.currentShift?.trangThaiGiaoCa
  if (trangThai === 'DANG_LAM') {
    showKetCaModal.value = true
  } else if (giaoCaStore.canReceiveShift) {
    userDismissedNhanCa.value = false
    showNhanCaModal.value = true
  }
}

// Khi user bấm "Chưa nhận ca vội" trong modal
const handleNhanCaDismiss = () => {
  userDismissedNhanCa.value = true
}

const handleSuccess = () => {
  showNhanCaModal.value = false
  showKetCaModal.value = false
  userDismissedNhanCa.value = false
  giaoCaStore.fetchShift()
  window.location.reload()
}

watch(
  () => ({
    userRole: authStore.userRole,
    shiftId: giaoCaStore.currentShift?.id || '',
    scheduleId: giaoCaStore.currentShift?.lichLamViecId || '',
    status: giaoCaStore.currentShift?.trangThaiGiaoCa || '',
    canReceive: giaoCaStore.canReceiveShift,
    expired: giaoCaStore.isShiftExpired,
  }),
  (state) => {
    if (state.userRole !== 'STAFF') return

    if (state.status === 'CHUA_NHAN' && state.canReceive && state.scheduleId) {
      if (promptedReceiveShiftId.value !== state.scheduleId) {
        promptedReceiveShiftId.value = state.scheduleId
        userDismissedNhanCa.value = false
        showNhanCaModal.value = true
      }
      return
    }

    if (state.status === 'DANG_LAM' && state.expired && state.shiftId) {
      if (promptedCloseShiftId.value !== state.shiftId) {
        promptedCloseShiftId.value = state.shiftId
        showKetCaModal.value = true
      }
    }
  },
  { immediate: true },
)

// ===========================================================
// Tính toán UI theo 4 trạng thái
// ===========================================================

// 1. DANG_LAM + hết giờ -> "Quá giờ! Kết ca" - đỏ
// 2. DANG_LAM + còn giờ -> "Kết ca" - xanh
// 3. CHUA_NHAN + đến giờ -> "Nhận ca" - vàng/cam  (hiện khi user đã dismiss modal)
// 4. CHUA_NHAN + chưa đến giờ -> "Chưa đến ca" - xám disabled
const shouldShowButton = computed(() => {
  if (authStore.userRole !== 'STAFF') return false
  const shift = giaoCaStore.currentShift
  if (!shift) return false
  if (shift.trangThaiGiaoCa === 'DANG_LAM') return true
  
  if (shift.trangThaiGiaoCa === 'CHUA_NHAN') {
    if (giaoCaStore.isBeforeShiftTime) return true
    if (giaoCaStore.isAfterShiftTime) return true
    if (userDismissedNhanCa.value) return true
  }
  
  return false
})

const buttonConfig = computed(() => {
  const shift = giaoCaStore.currentShift
  if (!shift) return { text: '', color: '#A88148', disabled: true }

  if (shift.trangThaiGiaoCa === 'DANG_LAM') {
    if (giaoCaStore.isShiftExpired) {
      return { text: 'Quá giờ! Kết ca', color: '#d03050', disabled: false }
    }
    return { text: 'Kết ca', color: '#18a058', disabled: false }
  }

  // CHUA_NHAN + user đã dismiss -> hiện nút Nhận ca
  if (shift.trangThaiGiaoCa === 'CHUA_NHAN') {
    if (giaoCaStore.isBeforeShiftTime) {
      const startTime = shift.thoiGianBatDauCaLichPhan
        ? dayjs(shift.thoiGianBatDauCaLichPhan).format('HH:mm')
        : ''
      return {
        text: `Chưa đến ca (${startTime})`,
        color: '#999',
        disabled: true
      }
    }
    if (giaoCaStore.isAfterShiftTime) {
      const endTime = shift.thoiGianKetThucCaLichPhan
        ? dayjs(shift.thoiGianKetThucCaLichPhan).format('HH:mm')
        : ''
      return {
        text: endTime ? `Đã hết ca (${endTime})` : 'Đã hết ca',
        color: '#d03050',
        disabled: true
      }
    }
    return { text: 'Nhận ca', color: '#A88148', disabled: false }
  }

  return { text: 'Nhận ca', color: '#A88148', disabled: false }
})

const tooltipText = computed(() => {
  const shift = giaoCaStore.currentShift
  if (!shift) return 'Bấm để nhận ca làm việc'
  if (shift.trangThaiGiaoCa === 'DANG_LAM') {
    if (giaoCaStore.isShiftExpired) return 'Ca của bạn đã quá giờ. Hãy kết ca ngay!'
    const endTime = shift.thoiGianKetThucCaLichPhan
      ? dayjs(shift.thoiGianKetThucCaLichPhan).format('HH:mm')
      : ''
    return endTime ? `Ca kết thúc lúc ${endTime}` : 'Bấm để kết thúc ca làm việc'
  }
  if (giaoCaStore.isBeforeShiftTime) {
    const startTime = shift.thoiGianBatDauCaLichPhan
      ? dayjs(shift.thoiGianBatDauCaLichPhan).format('HH:mm')
      : ''
    return `Ca ${shift.tenCaLam || ''} bắt đầu lúc ${startTime}`
  }
  if (giaoCaStore.isAfterShiftTime) {
    const endTime = shift.thoiGianKetThucCaLichPhan
      ? dayjs(shift.thoiGianKetThucCaLichPhan).format('HH:mm')
      : ''
    return endTime ? `Ca đã kết thúc lúc ${endTime}` : 'Ca đã kết thúc'
  }
  return 'Bấm để nhận ca làm việc'
})
</script>

<template>
  <div class="px-2">
    <NTooltip v-if="shouldShowButton" trigger="hover" :delay="300">
      <template #trigger>
        <NButton
          size="small"
          :disabled="buttonConfig.disabled"
          :style="{
            height: '32px',
            borderRadius: '6px',
            borderColor: buttonConfig.disabled ? '#ccc' : buttonConfig.color,
            color: buttonConfig.disabled ? '#999' : buttonConfig.color,
            animation: giaoCaStore.isShiftExpired ? 'pulse-border 1.5s infinite' : 'none'
          }"
          @click="handleGiaoCaClick"
        >
          {{ buttonConfig.text }}
        </NButton>
      </template>
      {{ tooltipText }}
    </NTooltip>

    <NhanCaModal
      v-model:show="showNhanCaModal"
      :expected-amount="giaoCaStore.currentShift?.tienMatBanGiaoCaTruoc || 0"
      :expected-amount-chuyen-khoan="giaoCaStore.currentShift?.tienChuyenKhoanBanGiaoCaTruoc || 0"
      @success="handleSuccess"
      @dismiss="handleNhanCaDismiss"
    />
    <KetCaModal v-model:show="showKetCaModal" :forced="giaoCaStore.isShiftExpired" @success="handleSuccess" />
  </div>
</template>

<style scoped>
@keyframes pulse-border {
  0%, 100% { box-shadow: 0 0 0 0 rgba(208, 48, 80, 0.4); }
  50% { box-shadow: 0 0 0 6px rgba(208, 48, 80, 0); }
}
</style>
