<script setup lang="ts">
import { ref } from 'vue'
import { useAuthStore } from '@/store'
import { renderIcon } from '@/utils/icon'
import IconLock from '~icons/icon-park-outline/lock'
import IconLogout from '~icons/icon-park-outline/logout'
import IconUser from '~icons/icon-park-outline/user'
import ChangePasswordModal from './ChangePasswordModal.vue'

const { t } = useI18n()

const { userInfo, logout } = useAuthStore()
const router = useRouter()

const showPasswordModal = ref(false)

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
        type: 'primary',
      },
      negativeButtonProps: {
        type: 'default',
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
        <n-avatar round :size="32" :src="userInfo?.picture || userInfo?.avatar || userInfo?.anhNhanVien">
          <template #fallback>
            <div class="wh-full flex-center bg-gray-200">
              <icon-park-outline-user class="text-gray-500" />
            </div>
          </template>
        </n-avatar>
        <div class="flex flex-col text-left">
          <span class="text-sm font-medium text-gray-700 leading-tight">{{ userInfo?.name || userInfo?.hoVaTen || 'Admin' }}</span>
          <span class="text-xs text-gray-500 leading-tight mt-0.5">{{ userInfo?.role === 'ADMIN' ? 'Quản trị viên' : 'Nhân viên' }}</span>
        </div>
      </div>
    </n-dropdown>

    <ChangePasswordModal v-model:show="showPasswordModal" />
  </div>
</template>

<style scoped></style>
