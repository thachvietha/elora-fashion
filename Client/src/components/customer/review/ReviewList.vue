<script setup lang="ts">
import { ref, watch } from 'vue'
import { NIcon } from 'naive-ui'
import { ClipboardOutline } from '@vicons/ionicons5'
import ReviewItem from './ReviewItem.vue'
import type { DanhGiaResponse } from '@/service/api/customer/danhgia'

interface Props {
  reviews: DanhGiaResponse[]
  loading?: boolean
  totalPages?: number
  currentPage?: number
}

const props = withDefaults(defineProps<Props>(), {
  loading: false,
  totalPages: 1,
  currentPage: 0,
})

const emit = defineEmits<{
  edit: [id: string]
  delete: [id: string]
  loadMore: [page: number]
}>()

const localPage = ref(props.currentPage)

watch(() => props.currentPage, (newPage) => {
  localPage.value = newPage
})

function loadMore() {
  localPage.value++
  emit('loadMore', localPage.value)
}
</script>

<template>
  <div class="rl-container">
    <!-- Empty state -->
    <div v-if="!loading && reviews.length === 0" class="rl-empty">
      <div class="rl-empty-icon"><NIcon :component="ClipboardOutline" :size="48" color="#ccc" /></div>
      <div class="rl-empty-text">Chưa có đánh giá nào</div>
      <div class="rl-empty-sub">Hãy là người đầu tiên đánh giá sản phẩm này!</div>
    </div>

    <!-- Review list -->
    <div v-else class="rl-list">
      <ReviewItem
        v-for="review in reviews"
        :key="review.id"
        :review="review"
        @edit="emit('edit', $event)"
        @delete="emit('delete', $event)"
      />
    </div>

    <!-- Loading -->
    <div v-if="loading" class="rl-loading">
      <div class="rl-spinner"></div>
      <span>Đang tải...</span>
    </div>

    <!-- Load more -->
    <div v-if="!loading && reviews.length > 0 && currentPage < totalPages - 1" class="rl-more">
      <button class="rl-more-btn" @click="loadMore">
        Xem thêm đánh giá
      </button>
    </div>

    <!-- End message -->
    <div v-if="!loading && reviews.length > 0 && currentPage >= totalPages - 1" class="rl-end">
      <span>─── Đã hiển thị hết {{ reviews.length }} đánh giá ───</span>
    </div>
  </div>
</template>

<style scoped>
.rl-container {
  margin-top: 24px;
}

/* Empty state */
.rl-empty {
  text-align: center;
  padding: 60px 20px;
  background: #f9f7f4;
  border-radius: 12px;
}

.rl-empty-icon {
  margin-bottom: 16px;
  display: flex;
  justify-content: center;
  opacity: 0.5;
}

.rl-empty-text {
  font-size: 18px;
  font-weight: 700;
  color: #666;
  margin-bottom: 8px;
}

.rl-empty-sub {
  font-size: 14px;
  color: #999;
}

/* List */
.rl-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

/* Loading */
.rl-loading {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  padding: 24px;
  font-size: 14px;
  color: #666;
}

.rl-spinner {
  width: 20px;
  height: 20px;
  border: 3px solid #e5e7eb;
  border-top-color: #A88148;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

/* Load more */
.rl-more {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}

.rl-more-btn {
  padding: 10px 28px;
  border: 2px solid #A88148;
  border-radius: 24px;
  background: #fff;
  color: #A88148;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.rl-more-btn:hover {
  background: #A88148;
  color: #fff;
}

/* End */
.rl-end {
  text-align: center;
  margin-top: 24px;
  font-size: 13px;
  color: #999;
}
</style>
