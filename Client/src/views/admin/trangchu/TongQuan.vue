<template>
  <div class="p-6">
    <div class="grid grid-cols-1 md:grid-cols-4 gap-4 mb-6">
      <NCard v-for="item in cards" :key="item.label" :title="item.label">
        <div class="text-2xl font-bold text-gray-950">{{ item.value }}</div>
        <div class="text-sm text-gray-500 mt-1">{{ item.note }}</div>
      </NCard>
    </div>

    <NCard title="Tổng quan Elora Fashion">
      <p class="text-gray-600 leading-7">
        Dashboard đã được chuyển sang đề tài bán áo sơ mi. Các nghiệp vụ giữ lại gồm khách hàng,
        nhân viên, bảo mật, chat, phiếu giảm giá, hóa đơn và quản lý sản phẩm.
      </p>
    </NCard>
  </div>
</template>

<script setup lang="ts">
import { NCard } from 'naive-ui'

const cards = [
  { label: 'Sản phẩm', value: 'Áo sơ mi', note: 'Quản lý danh mục và tồn kho' },
  { label: 'Khách hàng', value: 'CRM', note: 'Hồ sơ, địa chỉ, lịch sử mua' },
  { label: 'Ưu đãi', value: 'Voucher', note: 'Phiếu giảm giá giữ lại' },
  { label: 'Hỗ trợ', value: 'Chat', note: 'Kênh khách hàng và nhân viên' },
]
</script>
