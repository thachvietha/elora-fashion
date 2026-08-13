import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import request from '@/service/request'
import { PREFIX_API_ADMIN } from '@/constants/url'

export interface ThongBaoItem {
  id: string
  hoaDonId?: string
  maHoaDon: string
  hoVaTenKhachHang: string
  tongTien: number
  ngayTao: number
  daXem: boolean
}

export const useThongBaoStore = defineStore('thongBao', () => {
  const notifications = ref<ThongBaoItem[]>([])
  const isConnected = ref(false)

  const unreadCount = computed(() =>
    notifications.value.filter((n) => !n.daXem).length
  )

  async function fetchAll() {
    try {
      const res: any = await request({
        url: `${PREFIX_API_ADMIN}/thong-bao`,
        method: 'GET',
      })
      const data = res?.data?.data || res?.data || []
      notifications.value = data as ThongBaoItem[]
    } catch {
      // silently ignore
    }
  }

  function addNotification(item: ThongBaoItem) {
    const index = notifications.value.findIndex((n) => n.id === item.id)
    if (index >= 0) {
      notifications.value[index] = { ...notifications.value[index], ...item }
      return
    }
    notifications.value.unshift(item)
  }

  async function markAsRead(id: string) {
    try {
      await request({
        url: `${PREFIX_API_ADMIN}/thong-bao/${id}/da-xem`,
        method: 'PATCH',
      })
      const n = notifications.value.find((i) => i.id === id)
      if (n) n.daXem = true
    } catch {
      // silently ignore
    }
  }

  async function markAllAsRead() {
    try {
      await request({
        url: `${PREFIX_API_ADMIN}/thong-bao/da-xem-tat-ca`,
        method: 'PATCH',
      })
      notifications.value.forEach((n) => (n.daXem = true))
    } catch {
      // silently ignore
    }
  }

  return {
    notifications,
    isConnected,
    unreadCount,
    fetchAll,
    addNotification,
    markAsRead,
    markAllAsRead,
  }
})
