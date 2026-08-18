<script setup lang="ts">
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'
import NoticeList from '../common/NoticeList.vue'
import { useThongBaoStore } from '@/store/admin/useThongBao'

const showPopover = ref(false)

const router = useRouter()
const thongBaoStore = useThongBaoStore()

const orderNotifications = computed<Entity.Message[]>(() => {
  return thongBaoStore.notifications.map((n, idx) => ({
    id: idx,
    type: 0 as const,
    title: `Đơn hàng mới #${n.maHoaDon}`,
    icon: 'icon-park-outline:mail',
    tagTitle: n.daXem ? 'Đã xem' : 'Mới',
    tagType: n.daXem ? 'info' : 'error',
    description: `${n.hoVaTenKhachHang} · ${Number(n.tongTien).toLocaleString('vi-VN')}₫`,
    date: n.ngayTao ? new Date(n.ngayTao).toLocaleString('vi-VN') : '',
    isRead: n.daXem,
    hoaDonId: n.hoaDonId,
  })) as Entity.Message[]
})

const thongBaoIdByMsgId = computed(() => {
  const map = new Map<number, string>()
  thongBaoStore.notifications.forEach((n, idx) => map.set(idx, n.id))
  return map
})

function handleRead(idx: number) {
  showPopover.value = false
  const tbId = thongBaoIdByMsgId.value.get(idx)
  const hoaDonId = orderNotifications.value.find((i) => i.id === idx)?.hoaDonId
  if (tbId) {
    thongBaoStore.markAsRead(tbId)
  }
  if (hoaDonId) {
    router.push({ name: 'chiTietHoaDon', params: { id: hoaDonId } })
  } else {
    router.push({ name: 'hoaDon' })
  }
}

</script>

<template>
  <n-popover v-model:show="showPopover" placement="bottom" trigger="click" arrow-point-to-center class="!p-0">
    <template #trigger>
      <n-tooltip placement="bottom" trigger="hover">
        <template #trigger>
          <CommonWrapper>
            <n-badge :value="thongBaoStore.unreadCount" :max="99" style="color: unset">
              <icon-park-outline-remind />
            </n-badge>
          </CommonWrapper>
        </template>
        <span>{{ $t('app.notificationsTips') }}</span>
      </n-tooltip>
    </template>
    <NoticeList :list="orderNotifications" @read="handleRead" />
  </n-popover>
</template>

<style scoped></style>
