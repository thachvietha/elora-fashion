<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { NIcon, NButton, NSpin, NEmpty } from 'naive-ui'
import {
  ChevronBackOutline,
  SparklesOutline,
  CartOutline,
  Star,
  StarOutline,
  ReloadOutline,
  InformationCircleOutline,
  ShirtOutline,
  ColorPaletteOutline,
  WalletOutline,
  ManOutline,
  GridOutline,
  ResizeOutline,
} from '@vicons/ionicons5'
import type { Component } from 'vue'
import CustomerLayout from '@/components/customer/CustomerLayout.vue'
import { goiY, getGoiYQuestions, type GoiYResponse, type SanPhamGoiY, type GoiYQuestion } from '@/service/api/customer/goiy'

const router = useRouter()

// Quiz state
const currentStep = ref(0)
const answers = ref<Record<string, string>>({})
const loading = ref(false)
const result = ref<GoiYResponse | null>(null)
const error = ref('')
const submitted = ref(false)

const questions = ref<GoiYQuestion[]>([])
const questionsLoading = ref(true)

const questionIcons: Record<string, Component> = {
  kichCo: ResizeOutline,
  chatLieu: ShirtOutline,
  mauSac: ColorPaletteOutline,
  nganSach: WalletOutline,
  coAo: ShirtOutline,
  ongTayAo: ManOutline,
  hoaTiet: GridOutline,
}

onMounted(async () => {
  await loadQuestions()
})

async function loadQuestions() {
  questionsLoading.value = true
  const qs = await getGoiYQuestions()
  if (qs.length > 0) {
    questions.value = qs
  } else {
    questions.value = [
      {
        key: 'kichCo',
        question: 'Bạn mặc size áo nào?',
        options: ['Size M', 'Size L', 'Size XL'],
      },
      {
        key: 'chatLieu',
        question: 'Chất liệu vải bạn ưa thích?',
        options: ['Cotton 100%', 'Linen'],
      },
      {
        key: 'nganSach',
        question: 'Ngân sách bạn dự kiến?',
        options: ['Dưới 200.000₫', '200.000₫ - 500.000₫', '500.000₫ - 1.000.000₫', '1.000.000₫ - 2.000.000₫', 'Trên 2.000.000₫'],
      },
      {
        key: 'coAo',
        question: 'Bạn thích kiểu cổ áo nào?',
        options: ['Cổ tròn', 'Cổ V'],
      },
      {
        key: 'ongTayAo',
        question: 'Bạn muốn tay áo như thế nào?',
        options: ['Ngắn tay', 'Dài tay'],
      },
      {
        key: 'hoaTiet',
        question: 'Bạn thích hoạ tiết ra sao?',
        options: ['Trơn basic', 'In logo'],
      },
    ]
  }
  questionsLoading.value = false
}

const totalSteps = computed(() => questions.value.length)
const isLastStep = computed(() => currentStep.value >= totalSteps.value - 1)
const currentQuestion = computed(() => questions.value[currentStep.value] || questions.value[questions.value.length - 1])
const currentIcon = computed(() => questionIcons[currentQuestion.value.key] || ShirtOutline)

function selectOption(value: string) {
  answers.value[currentQuestion.value.key] = value
  if (isLastStep.value) {
    submitGoiY()
  } else {
    nextStep()
  }
}

function nextStep() {
  if (currentStep.value < totalSteps.value - 1) {
    currentStep.value++
  }
}

function prevStep() {
  if (currentStep.value > 0) {
    currentStep.value--
  }
}

async function submitGoiY() {
  submitted.value = true
  loading.value = true
  error.value = ''
  result.value = null
  try {
    const res = await goiY(answers.value)
    if (!res.data) {
      // Server phân tích không được thì trả data rỗng kèm lời xin lỗi — phải cho khách thấy
      // thay vì để màn hình trống trơn
      error.value = res.message || 'Không thể phân tích sở thích của bạn ngay lúc này, vui lòng thử lại.'
      return
    }
    result.value = res.data
  } catch (e: any) {
    error.value = e.message || 'Đã có lỗi xảy ra'
  } finally {
    loading.value = false
  }
}

function reset() {
  currentStep.value = 0
  answers.value = {}
  result.value = null
  error.value = ''
  submitted.value = false
  if (questions.value.length === 0) {
    loadQuestions()
  }
}

function viewDetail(product: SanPhamGoiY) {
  router.push(`/customer/products/${product.id}`)
}

function formatPrice(price: number | null | undefined): string {
  if (price == null) return '?'
  return price.toLocaleString('vi-VN') + '₫'
}

// Image upload
</script>

<template>
  <CustomerLayout>
    <div class="goiy-page">
      <div class="goiy-container">
        <!-- Hero -->
        <div class="hero-section">
          <NIcon :component="SparklesOutline" :size="36" color="#A88148" />
          <h1 class="hero-title">Gợi ý thời trang</h1>
          <p class="hero-desc">Chọn cách bạn muốn nhận gợi ý!</p>
        </div>

        <!-- Quiz Section -->
        <template v-if="!submitted">
          <div v-if="questionsLoading" class="loading-state">
            <NSpin size="large" />
            <p class="loading-text">Đang tải câu hỏi...</p>
          </div>
          <div v-else-if="questions.length === 0" class="error-state">
            <NIcon :component="ReloadOutline" :size="48" color="#e74c3c" />
            <p class="error-text">Không tải được câu hỏi</p>
            <NButton type="primary" size="large" @click="reset">Thử lại</NButton>
          </div>
          <div v-else class="quiz-card">
            <div class="progress-bar">
              <div class="progress-fill" :style="{ width: ((currentStep + 1) / totalSteps * 100) + '%' }"></div>
            </div>
            <div class="step-indicator">Câu {{ currentStep + 1 }} / {{ totalSteps }}</div>

            <div class="question-content">
              <div class="question-icon">
                <NIcon :component="currentIcon" :size="56" color="#A88148" />
              </div>
              <h2 class="question-text">{{ currentQuestion.question }}</h2>
              <div class="options-grid">
                <button
                  v-for="opt in currentQuestion.options"
                  :key="opt"
                  class="option-btn"
                  :class="{ selected: answers[currentQuestion.key] === opt }"
                  @click="selectOption(opt)"
                >
                  {{ opt }}
                </button>
              </div>
            </div>

            <div class="nav-buttons">
              <NButton v-if="currentStep > 0" text @click="prevStep">
                <template #icon><NIcon :component="ChevronBackOutline" /></template>
                Quay lại
              </NButton>
              <NButton v-else text disabled style="visibility:hidden">.</NButton>
              <span class="step-dots">
                <span
                  v-for="i in totalSteps"
                  :key="i"
                  class="dot"
                  :class="{ active: i === currentStep + 1, done: answers[questions[i - 1]?.key] }"
                ></span>
              </span>
            </div>
          </div>
        </template>

        <!-- Loading -->
        <template v-if="loading">
          <div class="loading-state">
            <NSpin size="large" />
            <p class="loading-text">AI đang phân tích sở thích của bạn...</p>
          </div>
        </template>

        <!-- Error -->
        <template v-if="error && !loading">
          <div class="error-state">
            <NIcon :component="ReloadOutline" :size="48" color="#e74c3c" />
            <p class="error-text">{{ error }}</p>
            <NButton type="primary" size="large" @click="reset">Thử lại</NButton>
          </div>
        </template>

        <!-- Results -->
        <template v-if="result && !loading">
          <div class="result-section">
            <div class="result-header">
              <NIcon :component="SparklesOutline" :size="28" color="#A88148" />
              <h2>Gợi ý dành cho bạn</h2>
            </div>

            <div
              v-if="result.mucDoKhop && result.mucDoKhop !== 'KHOP_DU'"
              class="relaxed-banner"
            >
              <NIcon :component="InformationCircleOutline" :size="18" />
              <span>{{ result.mucDoKhop === 'GAN_DUNG'
                ? 'Chưa có sản phẩm nào khớp trọn bộ tiêu chí bạn chọn — dưới đây là những gợi ý gần nhất trong tầm ngân sách của bạn.'
                : 'Chưa có sản phẩm nào khớp các tiêu chí bạn chọn — dưới đây là một vài món nổi bật của cửa hàng để bạn tham khảo.' }}</span>
            </div>

            <div class="explanation-box" v-if="result.explanation">
              <p class="explanation-text">{{ result.explanation }}</p>
              <p class="explanation-hint">Sản phẩm bên dưới được lọc từ kho hàng thực tế dựa trên phân tích của AI.</p>
            </div>

            <div v-if="result.products && result.products.length > 0" class="product-grid">
              <div
                v-for="product in result.products"
                :key="product.id"
                class="product-card"
              >
                <div class="product-img-wrapper" @click="viewDetail(product)">
                  <img
                    :src="product.hinhAnh || 'https://placehold.co/300x300?text=No+Image'"
                    :alt="product.tenSanPham"
                    class="product-img"
                  />
                  <div v-if="product.diemTrungBinh > 0" class="product-badge">
                    <NIcon :component="Star" :size="12" color="#fff" />
                    {{ product.diemTrungBinh.toFixed(1) }}
                  </div>
                </div>
                <div class="product-info" @click="viewDetail(product)">
                  <div class="product-brand" v-if="product.tenThuongHieu">{{ product.tenThuongHieu }}</div>
                  <h3 class="product-name">{{ product.tenSanPham }}</h3>
                  <div class="product-tags" v-if="product.tenChatLieu">
                    <span class="tag">{{ product.tenChatLieu }}</span>
                  </div>
                  <div class="product-price">
                    <span class="price-from">{{ formatPrice(product.minGiaBan) }}</span>
                    <span v-if="product.maxGiaBan && product.maxGiaBan !== product.minGiaBan" class="price-sep"> — </span>
                    <span v-if="product.maxGiaBan && product.maxGiaBan !== product.minGiaBan" class="price-from">{{ formatPrice(product.maxGiaBan) }}</span>
                  </div>
                  <div class="product-rating" v-if="product.diemTrungBinh > 0">
                    <span v-for="i in 5" :key="i" class="star">
                      <NIcon :component="i <= Math.round(product.diemTrungBinh) ? Star : StarOutline" :size="13" color="#f5a623" />
                    </span>
                    <span class="rating-count">({{ product.soLuongDanhGia }})</span>
                  </div>
                </div>
                <button class="view-detail-btn" @click="viewDetail(product)">
                  <NIcon :component="CartOutline" :size="18" />
                  Chọn mua
                </button>
              </div>
            </div>

            <div v-else class="no-products">
              <NEmpty description="Không tìm thấy sản phẩm phù hợp" />
            </div>

            <div class="result-actions">
              <NButton quaternary size="large" @click="reset">
                <template #icon><NIcon :component="ReloadOutline" /></template>
                Làm lại
              </NButton>
            </div>
          </div>
        </template>
      </div>
    </div>
  </CustomerLayout>
</template>

<style scoped>
.goiy-page {
  min-height: 70vh;
  padding: 40px 24px 60px;
  background: linear-gradient(180deg, #fdf8f0 0%, #fff 30%);
}

.goiy-container {
  max-width: 800px;
  margin: 0 auto;
}

/* Hero */
.hero-section {
  text-align: center;
  margin-bottom: 36px;
}

.hero-title {
  font-size: 28px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 12px 0 8px;
}

.hero-desc {
  color: #888;
  font-size: 15px;
  margin: 0;
}

/* Quiz Card */
.quiz-card {
  background: white;
  border-radius: 20px;
  padding: 36px 32px 28px;
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.06);
  border: 1px solid #f0f0f0;
}

.progress-bar {
  height: 5px;
  background: #f0f0f0;
  border-radius: 4px;
  margin-bottom: 12px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #A88148, #c9a86c);
  border-radius: 4px;
  transition: width 0.4s ease;
}

.step-indicator {
  font-size: 13px;
  color: #999;
  margin-bottom: 36px;
  text-align: center;
}

.question-content {
  text-align: center;
  margin-bottom: 36px;
}

.question-icon {
  margin-bottom: 12px;
  display: flex;
  justify-content: center;
}

.question-text {
  font-size: 22px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0 0 32px;
}

.options-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  max-width: 540px;
  margin: 0 auto;
}

.option-btn {
  padding: 16px 24px;
  border: 2px solid #e5e7eb;
  border-radius: 12px;
  background: white;
  font-size: 16px;
  font-weight: 500;
  color: #333;
  cursor: pointer;
  transition: all 0.25s;
}

.option-btn:hover {
  border-color: #A88148;
  background: #fdf8f0;
  transform: translateY(-2px);
}

.option-btn.selected {
  border-color: #A88148;
  background: #A88148;
  color: white;
  box-shadow: 0 4px 16px rgba(168, 129, 72, 0.3);
}

.nav-buttons {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.step-dots {
  display: flex;
  gap: 6px;
}

.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #e5e7eb;
  transition: all 0.2s;
}

.dot.done {
  background: #c9a86c;
}

.dot.active {
  background: #A88148;
  transform: scale(1.3);
}

/* Loading */
.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 0;
  gap: 24px;
}

.loading-text {
  color: #888;
  font-size: 16px;
}

/* Error */
.error-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20px;
  padding: 60px 0;
}

.error-text {
  color: #e74c3c;
  font-size: 16px;
}

/* Results */
.result-section {
  padding: 0;
}

.result-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
}

.result-header h2 {
  font-size: 24px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0;
}

.relaxed-banner {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  margin-bottom: 14px;
  padding: 12px 16px;
  border: 1px solid #ecd9b0;
  border-left: 3px solid #A88148;
  border-radius: 8px;
  background: #fdf8ef;
  font-size: 14px;
  line-height: 1.6;
  color: #5c4a2e;
  text-align: left;
}

.explanation-box {
  margin: 0 0 32px;
  padding: 20px 24px;
  background: #fdf8f0;
  border-radius: 12px;
  border-left: 4px solid #A88148;
}

.explanation-text {
  color: #666;
  font-size: 15px;
  line-height: 1.6;
  margin: 0;
}

.explanation-hint {
  color: #aaa;
  font-size: 12px;
  margin: 8px 0 0;
  font-style: italic;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 20px;
}

.product-card {
  background: white;
  border: 1px solid #f0f0f0;
  border-radius: 16px;
  overflow: hidden;
  transition: all 0.25s;
  display: flex;
  flex-direction: column;
}

.product-card:hover {
  border-color: #A88148;
  box-shadow: 0 8px 24px rgba(168, 129, 72, 0.12);
  transform: translateY(-4px);
}

.product-img-wrapper {
  position: relative;
  width: 100%;
  aspect-ratio: 1;
  overflow: hidden;
  background: #f9f9f9;
  cursor: pointer;
}

.product-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.product-card:hover .product-img {
  transform: scale(1.05);
}

.product-badge {
  position: absolute;
  top: 10px;
  left: 10px;
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  background: rgba(0, 0, 0, 0.6);
  color: white;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
}

.product-info {
  padding: 14px 16px 12px;
  flex: 1;
  cursor: pointer;
}

.product-brand {
  font-size: 12px;
  color: #A88148;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  margin-bottom: 4px;
}

.product-name {
  font-size: 15px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0 0 4px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.product-tags {
  display: flex;
  gap: 6px;
  margin-bottom: 6px;
}

.tag {
  display: inline-block;
  padding: 2px 8px;
  background: #fdf8f0;
  color: #A88148;
  font-size: 11px;
  font-weight: 600;
  border-radius: 4px;
  border: 1px solid #e8dcc8;
}

.product-price {
  font-size: 16px;
  font-weight: 700;
  color: #A88148;
  margin-bottom: 6px;
}

.price-sep {
  color: #ccc;
}

.product-rating {
  display: flex;
  align-items: center;
  gap: 2px;
}

.star {
  display: flex;
  align-items: center;
}

.rating-count {
  font-size: 12px;
  color: #999;
  margin-left: 4px;
}

.view-detail-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 12px;
  border: none;
  background: #A88148;
  color: white;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
  margin: 0 16px 16px;
  border-radius: 10px;
}

.view-detail-btn:hover {
  background: #8e6d3a;
}

.no-products {
  padding: 60px 0;
}

.result-actions {
  margin-top: 32px;
  text-align: center;
}

@media (max-width: 640px) {
  .goiy-page { padding: 24px 16px 40px; }
  .hero-title { font-size: 22px; }
  .quiz-card { padding: 24px 20px; }
  .question-text { font-size: 18px; }
  .options-grid { grid-template-columns: 1fr; }
  .product-grid { grid-template-columns: 1fr; }
}
</style>
