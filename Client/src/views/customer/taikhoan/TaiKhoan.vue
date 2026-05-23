<template>
  <div class="w-full bg-[#f4f7f5] py-10 flex-1">
    <div class="w-[1200px] max-w-full flex gap-8 mx-auto px-4">
      <aside class="w-[280px] shrink-0 flex flex-col gap-6">
        <div class="bg-white rounded-lg border border-gray-100 p-8 flex flex-col items-center">
          <n-avatar
            round
            :size="80"
            :src="userInfo.anhKhachHang"
            :fallback="false"
            class="bg-[#1E2A44] text-white text-3xl font-medium mb-4"
          >
            {{ userInitials }}
          </n-avatar>
          <div class="text-sm text-gray-500 font-medium tracking-wide">{{ userInfo.email }}</div>
        </div>

        <div class="bg-white rounded-lg border border-gray-100 py-4 flex flex-col">
          <div
            class="flex items-center gap-4 px-6 py-3.5 cursor-pointer transition-all mx-2 rounded-lg mb-1"
            :class="
              route.name === 'customerProfile'
                ? 'bg-[#C8A46A]/10 text-[#C8A46A] font-semibold'
                : 'text-gray-600 hover:bg-gray-50 font-medium'
            "
            @click="router.push('/customer/taikhoan')"
          >
            <n-icon size="20"><PersonOutline /></n-icon>
            <span class="text-[15px]">Thông tin cá nhân</span>
          </div>
          <div
            class="flex items-center gap-4 px-6 py-3.5 cursor-pointer transition-all mx-2 rounded-lg mb-1 text-gray-600 hover:bg-gray-50 font-medium"
          >
            <n-icon size="20"><LockClosedOutline /></n-icon>
            <span class="text-[15px]">Đổi mật khẩu</span>
          </div>
          <div class="h-px bg-gray-100 my-2 mx-6"></div>
          <div
            class="flex items-center gap-4 px-6 py-3.5 cursor-pointer transition-all mx-2 rounded-lg text-red-500 hover:bg-red-50 font-medium"
            @click="router.push('/customer/login')"
          >
            <n-icon size="20"><LogOutOutline /></n-icon>
            <span class="text-[15px]">Đăng xuất</span>
          </div>
        </div>
      </aside>

      <section class="flex-1 bg-white rounded-lg border border-gray-100 p-10 h-fit">
        <router-view />
      </section>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRoute, useRouter } from 'vue-router'
import { ref, computed, onMounted } from 'vue'
import { PersonOutline, LockClosedOutline, LogOutOutline } from '@vicons/ionicons5'
import { getProfileCustomer } from '@/api/customerAuth.api'
import { useMessage } from 'naive-ui'

const route = useRoute()
const router = useRouter()
const message = useMessage()

const userInfo = ref({
  hoVaTen: '',
  email: '',
  soDienThoai: '',
  ngaySinh: null,
  diaChi: null,
  anhKhachHang: '',
  provider: '',
})

const userInitials = computed(() => {
  const names = userInfo.value.hoVaTen.split(' ').filter(Boolean)
  if (names.length > 1) return (names[0].charAt(0) + names[names.length - 1].charAt(0)).toUpperCase()
  return userInfo.value.hoVaTen.charAt(0).toUpperCase()
})

const setUserInfo = (data: any) => {
  userInfo.value = {
    hoVaTen: data.hoVaTen || '',
    email: data.email || '',
    soDienThoai: data.soDienThoai || '',
    ngaySinh: data.ngaySinh,
    diaChi: data.diaChi,
    anhKhachHang: data.anhKhachHang || '',
    provider: data.provider || '',
  }
}

const fetchProfile = async () => {
  try {
    const res = await getProfileCustomer()
    if (res.data?.success && res.data.data) setUserInfo(res.data.data)
  } catch (error) {
    console.warn('Không lấy được thông tin profile khách hàng', error)
    message.error('Không thể tải ảnh hồ sơ hiện tại')
  }
}

onMounted(fetchProfile)
</script>
