<template>
  <div class="w-full">
    <section class="w-full bg-white border-b border-gray-100">
      <div class="max-w-[1200px] mx-auto px-4 py-16 grid grid-cols-1 lg:grid-cols-[1fr_420px] gap-10 items-center">
        <div>
          <p class="text-sm font-semibold text-[#C8A46A] mb-3">ELORA FASHION</p>
          <h1 class="text-4xl lg:text-5xl font-bold text-gray-950 leading-tight mb-5">
            Áo sơ mi chỉn chu cho công sở và cuộc sống hằng ngày
          </h1>
          <p class="text-gray-600 text-base leading-7 mb-8 max-w-2xl">
            Nền tảng bán áo sơ mi được chuyển đổi từ base hiện tại, giữ lại tài khoản khách hàng,
            nhân viên, chat, phiếu giảm giá, bảo mật và hoá đơn.
          </p>
          <div class="flex gap-3">
            <n-button type="primary" color="#1E2A44" size="large">Xem áo sơ mi</n-button>
            <n-button size="large" @click="router.push('/customer/taikhoan')">Tài khoản</n-button>
          </div>
        </div>
        <div class="bg-gray-100 rounded-lg aspect-[4/5] overflow-hidden">
          <img
            src="@/assets/Banner.png"
            alt="Elora Fashion"
            class="w-full h-full object-cover"
          />
        </div>
      </div>
    </section>

    <section class="max-w-[1200px] mx-auto px-4 py-12">
      <div class="grid grid-cols-1 md:grid-cols-3 gap-5">
        <div v-for="item in highlights" :key="item.title" class="border border-gray-100 rounded-lg p-6 bg-white">
          <h2 class="font-semibold text-gray-950 mb-2">{{ item.title }}</h2>
          <p class="text-sm text-gray-600 leading-6">{{ item.description }}</p>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()

const highlights = [
  {
    title: 'Danh mục áo sơ mi',
    description: 'Tái sử dụng module loại dịch vụ làm nền danh mục sản phẩm.',
  },
  {
    title: 'Quản lý khách hàng',
    description: 'Giữ nguyên hồ sơ, địa chỉ, đăng nhập và bảo mật khách hàng.',
  },
  {
    title: 'Hỗ trợ trực tuyến',
    description: 'Giữ lại chat khách hàng và chat nhân viên cho quy trình bán hàng.',
  },
]
</script>
