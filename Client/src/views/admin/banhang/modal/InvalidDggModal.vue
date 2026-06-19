<script setup lang="ts">
import { NModal, NButton, NIcon, NDivider } from 'naive-ui'
import { CloseOutlined } from '@vicons/antd'

const props = defineProps<{
  show: boolean
  dggErrorData: any
  errorMessage?: string
}>()

const emit = defineEmits<{
  (e: 'update:show', value: boolean): void
  (e: 'continue'): void
}>()

const handleClose = () => {
  emit('update:show', false)
}

const handleContinue = () => {
  emit('continue')
}
</script>

<template>
  <n-modal
    :show="show"
    @update:show="handleClose"
    preset="card"
    :style="{ width: '450px', borderRadius: '12px' }"
    :closable="true"
    title="Đợt giảm giá không hợp lệ"
  >
    <template #header>
      <div class="flex items-center gap-2">
        <n-icon size="24" color="#EF4444">
          <CloseOutlined />
        </n-icon>
        <span class="text-lg font-bold text-gray-800">
          Đợt giảm giá không hợp lệ
        </span>
      </div>
    </template>

    <div class="flex flex-col gap-4">
      <div class="flex flex-col gap-2 items-center text-center">
        <span class="text-sm text-gray-500">
          Đợt giảm giá áp dụng trên một số sản phẩm trong giỏ hàng
          <span v-if="errorMessage" style="color: #ef4444; font-weight: 500;"> - {{ errorMessage }}</span>
        </span>
        <span v-if="dggErrorData" class="px-3 py-1 rounded-full text-sm font-semibold w-max" style="background-color: #fef2f2; color: #ef4444; border: 1px solid #fca5a5;">
          [{{ dggErrorData.maDotGiamGia }}] {{ dggErrorData.tenDotGiamGia }}
        </span>
      </div>

      <n-divider style="margin: 0;" />
      
      <div class="text-sm text-gray-600 text-center">
        Vui lòng kiểm tra lại giỏ hàng hoặc tiếp tục thanh toán.
      </div>
    </div>

    <template #footer>
      <div class="flex justify-center w-full">
        <n-button 
          @click="handleContinue" 
          ghost 
          style="background-color: #fff; border: 1.5px solid #EF4444; color: #EF4444; border-radius: 6px; font-weight: 500;"
        >
          Cập nhật lại giỏ hàng
        </n-button>
      </div>
    </template>
  </n-modal>
</template>

<style scoped>
</style>
