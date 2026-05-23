<template>
  <div class="min-h-screen flex flex-col bg-[#F8FAFC]">
    <header class="bg-white border-b border-gray-100 sticky top-0 z-50">
      <div class="max-w-[1200px] mx-auto px-4 h-16 flex items-center justify-between gap-6">
        <div class="font-bold text-xl text-[#1E2A44] cursor-pointer" @click="router.push('/customer/home')">
          Elora Fashion
        </div>

        <n-input placeholder="Tìm kiếm áo sơ mi..." class="max-w-[460px]">
          <template #prefix>
            <n-icon><SearchIcon /></n-icon>
          </template>
        </n-input>

        <div class="flex items-center gap-3">
          <n-button text @click="router.push('/customer/taikhoan')">Tài khoản</n-button>
          <n-button type="primary" color="#1E2A44">Giỏ hàng</n-button>
        </div>
      </div>
    </header>

    <main class="flex-1 w-full flex flex-col items-center">
      <router-view />
    </main>

    <footer class="bg-white border-t border-gray-100 py-8 w-full mt-auto">
      <div class="max-w-[1200px] mx-auto px-4 flex flex-col md:flex-row justify-between gap-4 text-sm text-gray-500">
        <span>© 2026 Elora Fashion. All rights reserved.</span>
        <span>contact@elorafashion.vn · 1900 1234</span>
      </div>
    </footer>

    <ChatBot />
    <ChatNhanVien />
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import ChatBot from '@/views/customer/chat/ChatBot.vue'
import ChatNhanVien from '@/views/customer/chat/ChatNhanVien.vue'
import { SearchOutline as SearchIcon } from '@vicons/ionicons5'

const router = useRouter()
</script>
