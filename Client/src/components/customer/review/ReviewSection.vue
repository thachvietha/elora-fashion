<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { NIcon } from 'naive-ui'
import { LockClosedOutline, CubeOutline, CreateOutline } from '@vicons/ionicons5'
import { useCustomerAuthStore } from '@/store/customerAuth'
import ReviewStarSummary from './ReviewStarSummary.vue'
import ReviewForm from './ReviewForm.vue'
import ReviewList from './ReviewList.vue'
import {
  getDanhSachDanhGia,
  getThongKeDanhGia,
  kiemTraDanhGia,
  guiDanhGia,
  suaDanhGia,
  xoaDanhGia,
  type DanhGiaResponse,
  type ThongKeDanhGiaResponse,
  type KiemTraDanhGiaResponse,
} from '@/service/api/customer/danhgia'

interface Props {
  sanPhamId: string
  /** Đơn hàng khách đang đánh giá; không có thì phần này chỉ để đọc đánh giá của người khác. */
  hoaDonId?: string
}

const props = defineProps<Props>()
const router = useRouter()

// Auth integration
const customerAuthStore = useCustomerAuthStore()
const isLoggedIn = computed(() => customerAuthStore.isLogin)
const userId = computed(() => customerAuthStore.userInfo?.id?.toString() || '')

const thongKe = ref<ThongKeDanhGiaResponse>({
  diemTrungBinh: 0,
  soLuongDanhGia: 0,
  phanBo: { 5: 0, 4: 0, 3: 0, 2: 0, 1: 0 },
})

const kiemTra = ref<KiemTraDanhGiaResponse>({
  daMua: false,
  daDanhGia: false,
})

const reviews = ref<DanhGiaResponse[]>([])
const loading = ref(false)
const currentPage = ref(0)
const totalPages = ref(1)
const filterStar = ref<number | null>(null)

const showForm = ref(false)
const editingReviewId = ref<string | null>(null)
const uploadingImages = ref(false)
const submitting = ref(false)
const formRef = ref<InstanceType<typeof ReviewForm> | null>(null)

/** Phải khớp với SO_NGAY_DUOC_DANH_GIA bên CustomerDanhGiaServiceImpl. */
const SO_NGAY_DUOC_DANH_GIA = 7
const HAN_DANH_GIA_MS = SO_NGAY_DUOC_DANH_GIA * 24 * 60 * 60 * 1000

// Computed
const isHetHanDanhGia = computed(() => {
  if (!kiemTra.value.daMua || !kiemTra.value.ngayHoanThanh) return false
  const now = Date.now()
  return (now - kiemTra.value.ngayHoanThanh) > HAN_DANH_GIA_MS
})

const canReview = computed(() => {
  return isLoggedIn.value && kiemTra.value.daMua && !kiemTra.value.daDanhGia && !isHetHanDanhGia.value
})

const canEdit = computed(() => {
  return isLoggedIn.value && kiemTra.value.daDanhGia && !isHetHanDanhGia.value
})

const formInitialData = computed(() => {
  if (!editingReviewId.value) return undefined
  
  const review = reviews.value.find(r => r.id === editingReviewId.value)
  if (!review) return undefined
  
  return {
    soSao: review.soSao,
    noiDung: review.noiDung,
    anhUrls: review.anhUrls || [],
  }
})

// Methods
async function loadThongKe() {
  try {
    thongKe.value = await getThongKeDanhGia(props.sanPhamId)
  } catch (error: any) {
    console.error('Error loading stats:', error)
  }
}

async function loadKiemTra() {
  if (!isLoggedIn.value) return
  
  try {
    kiemTra.value = await kiemTraDanhGia(props.sanPhamId, props.hoaDonId)
  } catch (error: any) {
    console.error('Error checking review status:', error)
  }
}

async function loadReviews(page = 0) {
  loading.value = true
  try {
    const result = await getDanhSachDanhGia(props.sanPhamId, {
      page,
      size: 10,
      soSao: filterStar.value || undefined,
    })
    
    if (page === 0) {
      reviews.value = result.items
    } else {
      reviews.value.push(...result.items)
    }
    
    currentPage.value = result.currentPage
    totalPages.value = result.totalPages
  } catch (error: any) {
    console.error('Error loading reviews:', error)
  } finally {
    loading.value = false
  }
}

function handleFilterStar(star: number | null) {
  filterStar.value = star
  currentPage.value = 0
  loadReviews(0)
}

function handleLogin() {
  window.$message?.warning('Vui lòng đăng nhập để đánh giá')
  // Redirect to login page or open login modal
  // router.push('/customer/login')
}

function handleShowForm() {
  if (!isLoggedIn.value) {
    handleLogin()
    return
  }
  
  if (!kiemTra.value.daMua) {
    window.$message?.warning('Bạn cần mua sản phẩm này trước khi đánh giá')
    return
  }
  
  showForm.value = true
  editingReviewId.value = null
}

function handleEdit(reviewId: string) {
  editingReviewId.value = reviewId
  showForm.value = true
}

async function handleSubmit(data: any) {
  if (submitting.value) return
  submitting.value = true
  try {
    if (editingReviewId.value) {
      // Edit
      await suaDanhGia(editingReviewId.value, data)
      window.$message?.success('Cập nhật đánh giá thành công!')
    } else {
      // Create
      await guiDanhGia({
        sanPhamId: props.sanPhamId,
        hoaDonId: kiemTra.value.hoaDonId!,
        ...data,
      })
      window.$message?.success('Gửi đánh giá thành công!')
    }
    
    // Reset
    showForm.value = false
    editingReviewId.value = null
    
    // Reload
    await loadThongKe()
    await loadKiemTra()
    await loadReviews(0)
  } catch (error: any) {
    window.$message?.error(error.message || 'Có lỗi xảy ra')
  } finally {
    submitting.value = false
  }
}

async function handleDelete(reviewId: string) {
  window.$dialog?.warning({
    title: 'Xác nhận xoá',
    content: 'Bạn có chắc muốn xoá đánh giá này?',
    positiveText: 'Xoá',
    negativeText: 'Huỷ',
    onPositiveClick: async () => {
      try {
        await xoaDanhGia(reviewId)
        window.$message?.success('Xoá đánh giá thành công!')
        
        // Reload
        await loadThongKe()
        await loadKiemTra()
        await loadReviews(0)
      } catch (error: any) {
        window.$message?.error(error.message || 'Có lỗi xảy ra')
      }
    }
  })
}

async function handleUploadImages(files: File[]) {
  uploadingImages.value = true
  
  try {
    // Upload từng ảnh lên Cloudinary using shared API
    if (!formRef.value?.uploadImage) {
      throw new Error('Upload function not available')
    }
    
    const uploadPromises = files.map(file => formRef.value!.uploadImage(file))
    const urls = await Promise.all(uploadPromises)
    
    if (urls.length === 0) {
      throw new Error('Upload không trả về URL')
    }
    
    formRef.value?.addUploadedUrls(urls)
    window.$message?.success(`Đã upload ${urls.length} ảnh thành công`)
  } catch (error: any) {
    console.error('Upload error:', error)
    window.$message?.error('Upload ảnh thất bại: ' + (error.message || 'Vui lòng thử lại'))
  } finally {
    uploadingImages.value = false
  }
}

function handleCancel() {
  showForm.value = false
  editingReviewId.value = null
}

// Lifecycle
onMounted(async () => {
  // Auth integration complete - using customerAuthStore
  await loadThongKe()
  await loadKiemTra()
  await loadReviews(0)
})

// Watch filter changes
watch(filterStar, () => {
  loadReviews(0)
})
</script>

<template>
  <div class="rs-container">
    <!-- Summary & Filter -->
    <ReviewStarSummary
      :diem-trung-binh="thongKe.diemTrungBinh"
      :so-luong-danh-gia="thongKe.soLuongDanhGia"
      :phan-bo="thongKe.phanBo"
      :active-filter="filterStar"
      @filter-star="handleFilterStar"
    />

    <!-- Write review button/prompt -->
    <div class="rs-write-section">
      <!-- Not logged in -->
      <button v-if="!isLoggedIn" class="rs-write-btn" @click="handleLogin">
        <NIcon :component="LockClosedOutline" :size="18" />
        Đăng nhập để đánh giá
      </button>

      <!-- Logged in but not purchased -->
      <div v-else-if="!kiemTra.daMua" class="rs-write-disabled">
        <NIcon :component="CubeOutline" :size="18" />
        Mua sản phẩm để đánh giá
      </div>

      <!-- Can write review -->
      <button v-else-if="canReview" class="rs-write-btn" @click="handleShowForm">
        <NIcon :component="CreateOutline" :size="18" />
        Viết đánh giá của bạn
      </button>

      <!-- Already reviewed - can edit -->
      <button v-else-if="canEdit" class="rs-write-btn rs-write-edit" @click="handleEdit(kiemTra.danhGiaId!)">
        <NIcon :component="CreateOutline" :size="18" />
        Chỉnh sửa đánh giá của bạn
      </button>
      
      <!-- Expired review -->
      <div v-else-if="isHetHanDanhGia" class="rs-write-disabled">
        <NIcon :component="LockClosedOutline" :size="18" />
        Đã quá hạn {{ SO_NGAY_DUOC_DANH_GIA }} ngày để đánh giá hoặc sửa đánh giá
      </div>
    </div>

    <!-- Review form -->
    <ReviewForm
      v-if="showForm"
      ref="formRef"
      :edit-mode="!!editingReviewId"
      :initial-data="formInitialData"
      :uploading="uploadingImages"
      :submitting="submitting"
      @submit="handleSubmit"
      @cancel="handleCancel"
      @upload-images="handleUploadImages"
    />

    <!-- Review list -->
    <ReviewList
      :reviews="reviews"
      :loading="loading"
      :total-pages="totalPages"
      :current-page="currentPage"
      @edit="handleEdit"
      @delete="handleDelete"
      @load-more="loadReviews"
    />
  </div>
</template>

<style scoped>
.rs-container {
  margin-top: 48px;
  padding-top: 48px;
  border-top: 2px solid #e5e7eb;
}

.rs-write-section {
  margin: 24px 0;
}

.rs-write-btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 12px 24px;
  border: 2px solid #A88148;
  border-radius: 10px;
  background: #fff;
  color: #A88148;
  font-size: 15px;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.2s;
}

.rs-write-btn:hover {
  background: #A88148;
  color: #fff;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(168, 129, 72, 0.3);
}

.rs-write-edit {
  border-color: #3b82f6;
  color: #3b82f6;
}

.rs-write-edit:hover {
  background: #3b82f6;
  color: #fff;
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.3);
}

.rs-write-disabled {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 12px 24px;
  border: 2px dashed #d1d5db;
  border-radius: 10px;
  background: #f9fafb;
  color: #999;
  font-size: 15px;
  font-weight: 600;
}
</style>
