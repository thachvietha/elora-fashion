import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { getCurrentGiaoCa } from '@/service/api/admin/giaoca'
import type { GiaoCaResponse } from '@/service/api/admin/giaoca'
import { useAuthStore } from '@/store/auth'
import dayjs from 'dayjs'
import isSameOrBefore from 'dayjs/plugin/isSameOrBefore'

dayjs.extend(isSameOrBefore)

export const useGiaoCaStore = defineStore('giaoCa', () => {
  const authStore = useAuthStore()
  const currentShift = ref<GiaoCaResponse | null>(null)
  const isFetching = ref(false)
  const now = ref(dayjs())
  const requiresShiftGuard = computed(() => authStore.userRole === 'STAFF')

  // =========================================================
  // TÍNH TOÁN TRẠNG THÁI
  // =========================================================

  // Ca đang làm nhưng đã lố giờ theo lịch
  const isShiftExpired = computed(() => {
    if (!currentShift.value)
      return false
    if (currentShift.value.trangThaiGiaoCa !== 'DANG_LAM')
      return false
    // Nếu ca có thoiGianKetThucCaLichPhan từ lịch phân công
    if (currentShift.value.thoiGianKetThucCaLichPhan) {
      const endTime = dayjs(currentShift.value.thoiGianKetThucCaLichPhan)
      return endTime.isSameOrBefore(now.value)
    }
    return false
  })

  const hasActiveShift = computed(() => {
    if (!requiresShiftGuard.value)
      return true // ADMIN luôn có quyền
    if (!currentShift.value)
      return false
    if (currentShift.value.trangThaiGiaoCa !== 'DANG_LAM')
      return false
    if (currentShift.value.thoiGianKetThucCa) {
      // Nếu backend đã lưu thoiGianKetThucCa (đã kết ca), thì không còn active
      return false
    }
    if (isShiftExpired.value)
      return false
    return true
  })

  // Chưa đến giờ ca (CHUA_NHAN + có lịch hôm nay + chưa đến giờ bắt đầu)
  const isBeforeShiftTime = computed(() => {
    if (!currentShift.value)
      return false
    if (currentShift.value.trangThaiGiaoCa !== 'CHUA_NHAN')
      return false
    if (currentShift.value.thoiGianBatDauCaLichPhan) {
      const startTime = dayjs(currentShift.value.thoiGianBatDauCaLichPhan)
      return startTime.isAfter(now.value)
    }
    return false
  })

  const isAfterShiftTime = computed(() => {
    if (!currentShift.value)
      return false
    if (currentShift.value.trangThaiGiaoCa !== 'CHUA_NHAN')
      return false
    if (currentShift.value.thoiGianKetThucCaLichPhan) {
      const endTime = dayjs(currentShift.value.thoiGianKetThucCaLichPhan)
      return endTime.isSameOrBefore(now.value)
    }
    return false
  })

  // Trong giờ ca có thể nhận (CHUA_NHAN + có lịch hôm nay + đã đến giờ bắt đầu + chưa qua giờ kết thúc)
  const canReceiveShift = computed(() => {
    if (!currentShift.value)
      return false
    if (currentShift.value.trangThaiGiaoCa !== 'CHUA_NHAN')
      return false
    if (
      !currentShift.value.lichLamViecId
      || !currentShift.value.thoiGianBatDauCaLichPhan
      || !currentShift.value.thoiGianKetThucCaLichPhan
    ) {
      return false
    }
    if (currentShift.value.thoiGianBatDauCaLichPhan) {
      const startTime = dayjs(currentShift.value.thoiGianBatDauCaLichPhan)
      if (!startTime.isSameOrBefore(now.value))
        return false // Chưa đến giờ
    }
    if (currentShift.value.thoiGianKetThucCaLichPhan) {
      const endTime = dayjs(currentShift.value.thoiGianKetThucCaLichPhan)
      if (endTime.isSameOrBefore(now.value))
        return false // Đã hết giờ nhận ca
    }
    return true
  })

  const updateBodyClass = () => {
    if (typeof document === 'undefined')
      return
    if (!requiresShiftGuard.value) {
      document.body.classList.remove('is-read-only')
      return
    }

    if (hasActiveShift.value) {
      document.body.classList.remove('is-read-only')
    }
    else {
      document.body.classList.add('is-read-only')
    }
  }

  const resetShift = () => {
    currentShift.value = null
    isFetching.value = false
    now.value = dayjs()
    if (typeof document !== 'undefined') {
      document.body.classList.remove('is-read-only')
    }
  }

  const fetchShift = async () => {
    if (!requiresShiftGuard.value) {
      resetShift()
      return
    }

    isFetching.value = true
    try {
      const res: any = await getCurrentGiaoCa()
      const shiftData = res?.data?.data || res?.data || res
      if (shiftData && shiftData.trangThaiGiaoCa) {
        currentShift.value = shiftData
      }
      else {
        currentShift.value = null
      }
    }
    catch {
      currentShift.value = null
    }
    finally {
      isFetching.value = false
      now.value = dayjs()
      updateBodyClass()
    }
  }

  // Cập nhật đồng hồ nội bộ (không gọi API)
  const tickTime = () => {
    now.value = dayjs()
    updateBodyClass()
  }

  return {
    currentShift,
    isFetching,
    now,
    hasActiveShift,
    isShiftExpired,
    isBeforeShiftTime,
    isAfterShiftTime,
    canReceiveShift,
    requiresShiftGuard,
    fetchShift,
    tickTime,
    updateBodyClass,
    resetShift,
  }
})
