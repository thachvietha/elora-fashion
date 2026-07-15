<script setup lang="ts">
import { computed } from 'vue'

interface Props {
  diemTrungBinh: number
  soLuongDanhGia: number
  phanBo: Record<number, number> // { 5: 18, 4: 6, 3: 3, 2: 1, 1: 0 }
  activeFilter?: number | null
}

const props = withDefaults(defineProps<Props>(), {
  activeFilter: null
})

const emit = defineEmits<{
  filterStar: [star: number | null]
}>()

// Tính phần trăm cho mỗi sao
const starPercentages = computed(() => {
  const total = props.soLuongDanhGia || 1
  return {
    5: ((props.phanBo[5] || 0) / total) * 100,
    4: ((props.phanBo[4] || 0) / total) * 100,
    3: ((props.phanBo[3] || 0) / total) * 100,
    2: ((props.phanBo[2] || 0) / total) * 100,
    1: ((props.phanBo[1] || 0) / total) * 100,
  }
})

function renderStars(count: number) {
  return '★'.repeat(count) + '☆'.repeat(5 - count)
}
</script>

<template>
  <div class="rss-container">
    <h3 class="rss-title">ĐÁNH GIÁ SẢN PHẨM</h3>
    <div class="rss-divider"></div>

    <div class="rss-content">
      <!-- Left: Điểm tổng -->
      <div class="rss-score">
        <div class="rss-score-num">{{ diemTrungBinh.toFixed(1) }}</div>
        <div class="rss-score-stars">{{ renderStars(Math.round(diemTrungBinh)) }}</div>
        <div class="rss-score-count">{{ soLuongDanhGia }} đánh giá</div>
      </div>

      <!-- Right: Phân bố sao -->
      <div class="rss-distribution">
        <div
          v-for="star in [5, 4, 3, 2, 1]"
          :key="star"
          class="rss-bar-row"
          :class="{ active: activeFilter === star }"
          @click="emit('filterStar', activeFilter === star ? null : star)"
        >
          <span class="rss-bar-label">{{ star }}★</span>
          <div class="rss-bar-bg">
            <div class="rss-bar-fill" :style="{ width: starPercentages[star] + '%' }"></div>
          </div>
          <span class="rss-bar-count">{{ phanBo[star] || 0 }}</span>
        </div>
      </div>
    </div>

    <!-- Filter chips -->
    <div class="rss-filters">
      <button
        class="rss-filter-chip"
        :class="{ active: activeFilter === null }"
        @click="emit('filterStar', null)"
      >
        Tất cả
      </button>
      <button
        v-for="star in [5, 4, 3, 2, 1]"
        :key="star"
        class="rss-filter-chip"
        :class="{ active: activeFilter === star }"
        @click="emit('filterStar', star)"
      >
        {{ star }}★
      </button>
    </div>
  </div>
</template>

<style scoped>
.rss-container {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.rss-title {
  font-size: 18px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0 0 12px 0;
  letter-spacing: 0.5px;
}

.rss-divider {
  height: 2px;
  background: linear-gradient(90deg, #A88148, transparent);
  margin-bottom: 20px;
}

.rss-content {
  display: grid;
  grid-template-columns: 140px 1fr;
  gap: 30px;
  margin-bottom: 20px;
}

/* Score */
.rss-score {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding: 16px;
  background: #f9f7f4;
  border-radius: 10px;
}

.rss-score-num {
  font-size: 42px;
  font-weight: 800;
  color: #A88148;
  line-height: 1;
}

.rss-score-stars {
  font-size: 18px;
  color: #fbbf24;
  letter-spacing: 2px;
}

.rss-score-count {
  font-size: 12px;
  color: #888;
  margin-top: 2px;
}

/* Distribution bars */
.rss-distribution {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.rss-bar-row {
  display: grid;
  grid-template-columns: 32px 1fr 36px;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 6px;
  transition: background 0.2s;
}

.rss-bar-row:hover {
  background: #f9f7f4;
}

.rss-bar-row.active {
  background: #fef3c7;
}

.rss-bar-label {
  font-size: 13px;
  font-weight: 600;
  color: #666;
}

.rss-bar-bg {
  height: 10px;
  background: #e5e7eb;
  border-radius: 5px;
  overflow: hidden;
  position: relative;
}

.rss-bar-fill {
  height: 100%;
  background: linear-gradient(90deg, #fbbf24, #f59e0b);
  border-radius: 5px;
  transition: width 0.4s ease;
}

.rss-bar-count {
  font-size: 13px;
  font-weight: 600;
  color: #888;
  text-align: right;
}

/* Filter chips */
.rss-filters {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  padding-top: 16px;
  border-top: 1px solid #e5e7eb;
}

.rss-filter-chip {
  padding: 6px 14px;
  border: 1px solid #d1d5db;
  border-radius: 20px;
  background: #fff;
  color: #666;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.rss-filter-chip:hover {
  border-color: #A88148;
  color: #A88148;
}

.rss-filter-chip.active {
  background: #A88148;
  border-color: #A88148;
  color: #fff;
}

@media (max-width: 768px) {
  .rss-content {
    grid-template-columns: 1fr;
    gap: 20px;
  }

  .rss-score {
    flex-direction: row;
    justify-content: space-around;
  }

  .rss-score-num {
    font-size: 36px;
  }
}
</style>
