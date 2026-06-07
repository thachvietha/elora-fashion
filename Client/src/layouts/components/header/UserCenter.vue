<script setup lang="ts">
import { computed, ref } from 'vue'
import { useAuthStore } from '@/store'
import { useGiaoCaStore } from '@/store/giaoca'
import { storeToRefs } from 'pinia'
import { renderIcon } from '@/utils/icon'
import IconLock from '~icons/icon-park-outline/lock'
import IconLogout from '~icons/icon-park-outline/logout'
import IconPreviewOpen from '~icons/icon-park-outline/preview-open'
import IconUser from '~icons/icon-park-outline/user'
import ChangePasswordModal from './ChangePasswordModal.vue'

const { t } = useI18n()

const authStore = useAuthStore()
const { userInfo } = storeToRefs(authStore)
const { logout } = authStore
const giaoCaStore = useGiaoCaStore()
const router = useRouter()

const showPasswordModal = ref(false)

const roleLabel = computed(() => {
  if (userInfo.value?.vaiTro) return userInfo.value.vaiTro
  return userInfo.value?.role === 'ADMIN' ? 'Quản trị viên' : 'Nhân viên'
})
const displayName = computed(() => userInfo.value?.hoVaTen || userInfo.value?.name || userInfo.value?.email || 'Admin')
const avatarSrc = computed(() => userInfo.value?.anhNhanVien || userInfo.value?.picture || userInfo.value?.avatar || '')

const isReadOnlyStaff = computed(() => {
  return userInfo.value?.role === 'STAFF'
    && !giaoCaStore.isFetching
    && !giaoCaStore.hasActiveShift
})

const options = computed(() => {
  return [
    {
      label: 'Hồ sơ cá nhân',
      key: 'userCenter',
      icon: () => h(IconUser),
    },
    {
      label: 'Đổi mật khẩu',
      key: 'changePassword',
      icon: () => h(IconLock),
    },
    {
      type: 'divider',
      key: 'd1',
    },
    {
      label: 'Đăng xuất',
      key: 'loginOut',
      icon: () => h(IconLogout),
    },
  ]
})

function handleSelect(key: string | number) {
  if (key === 'loginOut') {
    window.$dialog?.warning({
      title: t('app.loginOutTitle'),
      content: t('app.loginOutContent'),
      positiveText: t('common.confirm'),
      negativeText: t('common.cancel'),
      positiveButtonProps: {
        style: 'background:#A88148;border:none;color:#fff;',
      },
      negativeButtonProps: {
        style: 'border:1px solid #A88148;color:#A88148;background:#fff;',
      },
      onPositiveClick: () => {
        logout()
      },
    })
  }
  if (key === 'userCenter') {
    router.push('/user-center')
  }
  if (key === 'changePassword') {
    showPasswordModal.value = true
  }
}
</script>

<template>
  <div>
    <n-dropdown trigger="click" :options="options" @select="handleSelect">
      <div class="flex items-center gap-2 cursor-pointer px-2 py-1 hover:bg-gray-100 rounded-md transition-colors">
        <n-avatar round :size="32" :src="avatarSrc">
          <template #fallback>
            <div class="wh-full flex-center bg-gray-200">
              <icon-park-outline-user class="text-gray-500" />
            </div>
          </template>
        </n-avatar>
        <div class="flex flex-col text-left">
          <span class="text-sm font-medium text-gray-700 leading-tight">{{ displayName }}</span>
          <span class="text-xs text-gray-500 leading-tight mt-0.5">{{ roleLabel }}</span>
          <span v-if="isReadOnlyStaff" class="read-only-badge">
            <IconPreviewOpen class="text-[12px]" />
            <span>Chỉ được xem</span>
          </span>
        </div>
      </div>
    </n-dropdown>

    <ChangePasswordModal v-model:show="showPasswordModal" />
  </div>
</template>

<style scoped>
.read-only-badge {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  margin-top: 2px;
  font-size: 11px;
  line-height: 1;
  color: #a16207;
}
</style>
