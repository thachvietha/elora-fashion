<script setup lang="ts">
import { ref } from 'vue'
import { NIcon } from 'naive-ui'
import { ChatboxOutline, CreateOutline, TrashOutline } from '@vicons/ionicons5'
import type { DanhGiaResponse } from '@/service/api/customer/danhgia'

interface Props {
  review: DanhGiaResponse
}

const props = defineProps<Props>()

const emit = defineEmits<{
  edit: [id: string]
  delete: [id: string]
}>()

const showImageModal = ref(false)
const selectedImage = ref('')

function renderStars(count: number) {
  return '★'.repeat(count) + '☆'.repeat(5 - count)
}

function formatDate(timestamp: number) {
  const date = new Date(timestamp)
  return date.toLocaleDateString('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric' })
}

function openImage(url: string) {
  selectedImage.value = url
  showImageModal.value = true
}
</script>

<template>
  <div class="ri-card">
    <!-- Header -->
    <div class="ri-header">
      <div class="ri-avatar">{{ review.tenKhachHang.charAt(0) }}</div>
      <div class="ri-user">
        <div class="ri-name">{{ review.tenKhachHang }}</div>
        <div class="ri-stars">{{ renderStars(review.soSao) }}</div>
      </div>
      <div class="ri-date">{{ formatDate(review.ngayTao) }}</div>
    </div>

    <!-- Verified badge -->
    <div class="ri-verified">✓ Đã mua hàng</div>

    <!-- Content -->
    <div class="ri-content">{{ review.noiDung }}</div>

    <!-- Images -->
    <div v-if="review.anhUrls && review.anhUrls.length > 0" class="ri-images">
      <img
        v-for="(url, idx) in review.anhUrls"
        :key="idx"
        :src="url"
        :alt="`Ảnh ${idx + 1}`"
        class="ri-image"
        @click="openImage(url)"
      />
    </div>

    <!-- Admin reply -->
    <div v-if="review.phanHoiAdmin" class="ri-reply">
      <div class="ri-reply-header">
        <NIcon :component="ChatboxOutline" :size="16" color="#A88148" />
        <span class="ri-reply-label">Phản hồi từ Elora Fashion</span>
        <span class="ri-reply-date">{{ formatDate(review.ngayPhanHoi!) }}</span>
      </div>
      <div class="ri-reply-content">{{ review.phanHoiAdmin }}</div>
    </div>

    <!-- Actions (chỉ hiện với chủ review) -->
    <div v-if="review.laOfMine" class="ri-actions">
      <button class="ri-btn ri-btn-edit" @click="emit('edit', review.id)">
        <NIcon :component="CreateOutline" :size="16" /> Sửa
      </button>
      <button class="ri-btn ri-btn-delete" @click="emit('delete', review.id)">
        <NIcon :component="TrashOutline" :size="16" /> Xoá
      </button>
    </div>

    <!-- Image modal -->
    <Teleport to="body">
      <div v-if="showImageModal" class="ri-modal" @click="showImageModal = false">
        <img :src="selectedImage" alt="Preview" class="ri-modal-img" />
      </div>
    </Teleport>
  </div>
</template>

<style scoped>
.ri-card {
  background: #fff;
  border-radius: 10px;
  padding: 18px;
  box-shadow: 0 1px 6px rgba(0, 0, 0, 0.06);
  border: 1px solid #e5e7eb;
}

/* Header */
.ri-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.ri-avatar {
  width: 42px;
  height: 42px;
  border-radius: 50%;
  background: linear-gradient(135deg, #A88148, #d4a96a);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  font-weight: 700;
}

.ri-user {
  flex: 1;
}

.ri-name {
  font-size: 14px;
  font-weight: 700;
  color: #1a1a1a;
  margin-bottom: 2px;
}

.ri-stars {
  font-size: 14px;
  color: #fbbf24;
  letter-spacing: 1px;
}

.ri-date {
  font-size: 12px;
  color: #999;
}

/* Verified */
.ri-verified {
  display: inline-block;
  font-size: 11px;
  font-weight: 600;
  color: #059669;
  background: #d1fae5;
  padding: 3px 10px;
  border-radius: 12px;
  margin-bottom: 12px;
}

/* Content */
.ri-content {
  font-size: 14px;
  line-height: 1.6;
  color: #333;
  margin-bottom: 12px;
  white-space: pre-wrap;
}

/* Images */
.ri-images {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  margin-bottom: 12px;
}

.ri-image {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 8px;
  cursor: pointer;
  border: 2px solid transparent;
  transition: all 0.2s;
}

.ri-image:hover {
  border-color: #A88148;
  transform: scale(1.05);
}

/* Admin reply */
.ri-reply {
  background: #f9f7f4;
  border-left: 3px solid #A88148;
  border-radius: 8px;
  padding: 12px;
  margin-top: 12px;
}

.ri-reply-header {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 8px;
}

.ri-reply-label {
  font-size: 12px;
  font-weight: 700;
  color: #A88148;
  flex: 1;
}

.ri-reply-date {
  font-size: 11px;
  color: #999;
}

.ri-reply-content {
  font-size: 13px;
  line-height: 1.5;
  color: #555;
  white-space: pre-wrap;
}

/* Actions */
.ri-actions {
  display: flex;
  gap: 8px;
  padding-top: 12px;
  border-top: 1px solid #e5e7eb;
  margin-top: 12px;
}

.ri-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 6px 12px;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  background: #fff;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.ri-btn-edit {
  color: #3b82f6;
  border-color: #3b82f6;
}

.ri-btn-edit:hover {
  background: #3b82f6;
  color: #fff;
}

.ri-btn-delete {
  color: #ef4444;
  border-color: #ef4444;
}

.ri-btn-delete:hover {
  background: #ef4444;
  color: #fff;
}

/* Image modal */
.ri-modal {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.85);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
  cursor: pointer;
}

.ri-modal-img {
  max-width: 90vw;
  max-height: 90vh;
  border-radius: 8px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.5);
}
</style>
