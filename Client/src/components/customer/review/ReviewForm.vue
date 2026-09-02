<script setup lang="ts">
import { ref, computed } from 'vue'
import { NIcon } from 'naive-ui'
import { CreateOutline, SparklesOutline } from '@vicons/ionicons5'
import { uploadImage, validateImageFile } from '@/service/api/upload'
import type { GuiDanhGiaRequest, SuaDanhGiaRequest } from '@/service/api/customer/danhgia'

interface Props {
  editMode?: boolean
  initialData?: {
    soSao: number
    noiDung: string
    anhUrls: string[]
  }
  uploading?: boolean
  submitting?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  editMode: false,
  uploading: false,
  submitting: false,
})

const emit = defineEmits<{
  submit: [data: SuaDanhGiaRequest]
  cancel: []
  uploadImages: [files: File[]]
}>()

const soSao = ref(props.initialData?.soSao || 5)
const noiDung = ref(props.initialData?.noiDung || '')
const anhUrls = ref<string[]>(props.initialData?.anhUrls || [])
const hoverStar = ref(0)

const isValid = computed(() => {
  return soSao.value >= 1 && soSao.value <= 5 && noiDung.value.trim().length > 0
})

function selectStar(star: number) {
  soSao.value = star
}

async function handleFileSelect(event: Event) {
  const input = event.target as HTMLInputElement
  if (!input.files || input.files.length === 0) return

  // Giới hạn 5 ảnh
  const remaining = 5 - anhUrls.value.length
  if (remaining <= 0) {
    window.$message?.warning('Tối đa 5 ảnh')
    return
  }

  const files = Array.from(input.files).slice(0, remaining)
  
  // Validate files
  try {
    for (const file of files) {
      validateImageFile(file) // Uses shared validator
    }
  } catch (error: any) {
    window.$message?.error(error.message)
    return
  }

  // Upload
  emit('uploadImages', files)
  
  // Reset input
  input.value = ''
}

function removeImage(index: number) {
  anhUrls.value.splice(index, 1)
}

function handleSubmit() {
  if (!isValid.value) return

  const data: SuaDanhGiaRequest = {
    soSao: soSao.value,
    noiDung: noiDung.value.trim(),
    anhUrls: anhUrls.value,
  }

  emit('submit', data)
}

// Expose method để parent update anhUrls sau khi upload
defineExpose({
  addUploadedUrls: (urls: string[]) => {
    anhUrls.value.push(...urls.slice(0, 5 - anhUrls.value.length))
  },
  uploadImage, // Export shared upload function
})
</script>

<template>
  <div class="rf-container">
    <h4 class="rf-title">
      <NIcon :component="CreateOutline" :size="18" style="vertical-align: middle" />
      {{ editMode ? ' Chỉnh sửa đánh giá' : ' Đánh giá của bạn' }}
    </h4>

    <!-- Star picker -->
    <div class="rf-section">
      <label class="rf-label">Chất lượng sản phẩm:</label>
      <div class="rf-stars">
        <span
          v-for="star in 5"
          :key="star"
          class="rf-star"
          :class="{
            filled: star <= (hoverStar || soSao),
            hover: hoverStar >= star
          }"
          @mouseenter="hoverStar = star"
          @mouseleave="hoverStar = 0"
          @click="selectStar(star)"
        >
          {{ star <= (hoverStar || soSao) ? '★' : '☆' }}
        </span>
      </div>
    </div>

    <!-- Content textarea -->
    <div class="rf-section">
      <label class="rf-label">Nội dung đánh giá:</label>
      <textarea
        v-model="noiDung"
        class="rf-textarea"
        placeholder="Chia sẻ cảm nhận của bạn về sản phẩm..."
        rows="5"
        maxlength="1000"
      ></textarea>
      <div class="rf-char-count">{{ noiDung.length }}/1000</div>
    </div>

    <!-- Image upload -->
    <div class="rf-section">
      <label class="rf-label">Thêm ảnh (tối đa 5):</label>
      <div class="rf-images">
        <!-- Existing images -->
        <div v-for="(url, idx) in anhUrls" :key="idx" class="rf-image-wrap">
          <img :src="url" alt="Preview" class="rf-image" />
          <button class="rf-image-remove" @click="removeImage(idx)">×</button>
        </div>

        <!-- Upload button -->
        <label v-if="anhUrls.length < 5" class="rf-image-upload">
          <input
            type="file"
            accept="image/*"
            multiple
            style="display: none"
            @change="handleFileSelect"
            :disabled="uploading"
          />
          <span v-if="uploading" class="rf-upload-spinner"></span>
          <span v-else class="rf-upload-icon">+</span>
          <span class="rf-upload-text">{{ uploading ? 'Đang tải...' : 'Chọn ảnh' }}</span>
        </label>
      </div>
    </div>

    <!-- Actions -->
    <div class="rf-actions">
      <button class="rf-btn rf-btn-cancel" @click="emit('cancel')">
        Huỷ
      </button>
      <button
        class="rf-btn rf-btn-submit"
        :disabled="!isValid || uploading || submitting"
        @click="handleSubmit"
      >
        <span v-if="submitting" class="rf-upload-spinner" style="border-color: #fff; border-right-color: transparent; width: 14px; height: 14px; display: inline-block; margin-right: 8px; vertical-align: text-bottom;"></span>
        {{ submitting ? 'Đang xử lý...' : (editMode ? 'Cập nhật đánh giá →' : 'Gửi đánh giá →') }}
      </button>
    </div>
  </div>
</template>

<style scoped>
.rf-container {
  background: #f9f7f4;
  border-radius: 12px;
  padding: 24px;
  border: 2px solid #e5e7eb;
}

.rf-title {
  font-size: 16px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0 0 20px 0;
}

.rf-section {
  margin-bottom: 20px;
}

.rf-label {
  display: block;
  font-size: 13px;
  font-weight: 600;
  color: #555;
  margin-bottom: 8px;
}

/* Stars */
.rf-stars {
  display: flex;
  gap: 4px;
}

.rf-star {
  font-size: 36px;
  color: #d1d5db;
  cursor: pointer;
  transition: all 0.2s;
  user-select: none;
}

.rf-star.filled {
  color: #fbbf24;
}

.rf-star.hover {
  transform: scale(1.15);
}

/* Textarea */
.rf-textarea {
  width: 100%;
  padding: 12px;
  border: 2px solid #d1d5db;
  border-radius: 8px;
  font-size: 14px;
  font-family: inherit;
  resize: vertical;
  transition: border-color 0.2s;
}

.rf-textarea:focus {
  outline: none;
  border-color: #A88148;
}

.rf-char-count {
  text-align: right;
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}

/* Images */
.rf-images {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.rf-image-wrap {
  position: relative;
  width: 100px;
  height: 100px;
}

.rf-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 8px;
  border: 2px solid #d1d5db;
}

.rf-image-remove {
  position: absolute;
  top: -6px;
  right: -6px;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: #ef4444;
  color: #fff;
  border: none;
  font-size: 16px;
  font-weight: 700;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: transform 0.2s;
}

.rf-image-remove:hover {
  transform: scale(1.15);
}

.rf-image-upload {
  width: 100px;
  height: 100px;
  border: 2px dashed #d1d5db;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  cursor: pointer;
  transition: all 0.2s;
}

.rf-image-upload:hover {
  border-color: #A88148;
  background: #fff;
}

.rf-upload-icon {
  font-size: 24px;
  color: #A88148;
}

.rf-upload-text {
  font-size: 11px;
  font-weight: 600;
  color: #666;
}

.rf-upload-spinner {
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

/* Actions */
.rf-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding-top: 16px;
  border-top: 1px solid #d1d5db;
}

.rf-btn {
  padding: 10px 24px;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.rf-btn-cancel {
  background: #e5e7eb;
  color: #666;
}

.rf-btn-cancel:hover {
  background: #d1d5db;
}

.rf-btn-submit {
  background: #A88148;
  color: #fff;
}

.rf-btn-submit:hover:not(:disabled) {
  background: #8f6d3a;
  transform: translateX(4px);
}

.rf-btn-submit:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
</style>
