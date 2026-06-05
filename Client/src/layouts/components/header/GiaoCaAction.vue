<script setup lang="ts">
import { ref, computed } from 'vue'
import { NButton, NIcon, NTooltip } from 'naive-ui'
import { useGiaoCaStore } from '@/store'
import NhanCaModal from '@/views/admin/banhang/modal/NhanCaModal.vue'
import KetCaModal from '@/views/admin/banhang/modal/KetCaModal.vue'
import dayjs from 'dayjs'

const giaoCaStore = useGiaoCaStore()

const showNhanCaModal = ref(false)
const showKetCaModal = ref(false)

const handleGiaoCaClick = () => {
  const trangThai = giaoCaStore.currentShift?.trangThaiGiaoCa
  if (trangThai === 'DANG_LAM') {
    showKetCaModal.value = true
  } else if (giaoCaStore.canReceiveShift) {
    showNhanCaModal.value = true
  }
  // Nếu chưa đến giờ (isBeforeShiftTime) thì nút bị disabled, không làm gì
}

const handleSuccess = () => {
  showNhanCaModal.value = false
  showKetCaModal.value = false
  giaoCaStore.fetchShift()
  window.location.reload()
}

// ===========================================================
// Tính toán UI theo 4 trạng thái
// ===========================================================

// 1. DANG_LAM + hết giờ -> "Quá giờ! Kết ca" - đỏ
// 2. DANG_LAM + còn giờ -> "Kết ca" - xanh
// 3. CHUA_NHAN + đến giờ -> "Nhận ca" - vàng/cam
// 4. CHUA_NHAN + chưa đến giờ -> "Chưa đến ca" - xám disabled

// Quyết định CÓ hiện nút không:
// - Đang làm ca (DANG_LAM) -> luôn hiện (để Kết ca)
// - Chưa nhận ca nhưng CÓ lịch hôm nay -> hiện (Nhận ca hoặc Chưa đến ca)
// - Không có lịch hôm nay -> ẨN hoàn toàn
const shouldShowButton = computed(() => {
  const shift = giaoCaStore.currentShift
  if (!shift) return false
  if (shift.trangThaiGiaoCa === 'DANG_LAM') return true
  // CHUA_NHAN: chỉ hiện nếu có lịch hôm nay (có thoiGianBatDauCaLichPhan)
  return !!shift.thoiGianBatDauCaLichPhan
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

  // CHUA_NHAN + có lịch hôm nay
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

    <NhanCaModal v-model:show="showNhanCaModal" @success="handleSuccess" />
    <KetCaModal v-model:show="showKetCaModal" :forced="false" @success="handleSuccess" />
  </div>
</template>

<style scoped>
@keyframes pulse-border {
  0%, 100% { box-shadow: 0 0 0 0 rgba(208, 48, 80, 0.4); }
  50% { box-shadow: 0 0 0 6px rgba(208, 48, 80, 0); }
}
</style>

