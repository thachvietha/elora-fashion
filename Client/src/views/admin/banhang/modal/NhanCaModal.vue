<script setup lang="ts">
import { ref, watch, computed } from 'vue'
import { NModal, NForm, NFormItem, NInputNumber, NButton, useMessage, NText, NSpace, NAlert } from 'naive-ui'
import { nhanCa } from '@/service/api/admin/giaoca'
import { useGiaoCaStore } from '@/store'

const props = defineProps<{
  show: boolean
  expectedAmount: number
  expectedAmountChuyenKhoan: number
}>()

const emit = defineEmits<{
  (e: 'update:show', val: boolean): void
  (e: 'success'): void
  (e: 'dismiss'): void
}>()

const giaoCaStore = useGiaoCaStore()
const message = useMessage()
const loading = ref(false)
const tienMat = ref<number | null>(null)
const tienChuyenKhoan = ref<number | null>(null)

const tongTien = computed(() => (tienMat.value ?? 0) + (tienChuyenKhoan.value ?? 0))

const fmtVND = (val: number) => new Intl.NumberFormat('vi-VN').format(val) + ' ₫'

const formatCurrency = (value: number | null) => {
  if (value === null) return ''
  return new Intl.NumberFormat('vi-VN').format(value)
}

const parseCurrency = (input: string) => {
  const nums = input.replace(/[^0-9]/g, '')
  return nums ? parseInt(nums, 10) : null
}

watch(() => props.show, (newVal) => {
  if (newVal) {
    tienMat.value = props.expectedAmount
    tienChuyenKhoan.value = props.expectedAmountChuyenKhoan

    if (giaoCaStore.isAfterShiftTime) {
      message.error('Đã hết giờ nhận ca! Bạn không thể nhận ca sau khi hết giờ quy định.')
      emit('update:show', false)
      return
    }
    if (giaoCaStore.isBeforeShiftTime) {
      message.warning('Chưa đến giờ nhận ca! Vui lòng chờ đến giờ bắt đầu ca.')
      emit('update:show', false)
      return
    }
  }
})

const handleDismiss = () => {
  emit('update:show', false)
  emit('dismiss')
}

const handleSubmit = async () => {
  if (tienMat.value === null || tienMat.value < 0) {
    message.warning('Vui lòng nhập số tiền mặt đầu ca!')
    return
  }
  if (tienMat.value !== props.expectedAmount) {
    message.warning(`Tiền mặt đầu ca phải khớp với tiền bàn giao từ ca trước (${fmtVND(props.expectedAmount)})!`)
    return
  }
  if (tienChuyenKhoan.value === null || tienChuyenKhoan.value < 0) {
    message.warning('Vui lòng nhập số tiền chuyển khoản đầu ca!')
    return
  }
  if (tienChuyenKhoan.value !== props.expectedAmountChuyenKhoan) {
    message.warning(`Tiền chuyển khoản đầu ca phải khớp với tiền chuyển khoản bàn giao từ ca trước (${fmtVND(props.expectedAmountChuyenKhoan)})!`)
    return
  }

  loading.value = true
  try {
    const res: any = await nhanCa({
      tienMat: tienMat.value,
      tienChuyenKhoan: tienChuyenKhoan.value,
      tongTien: tongTien.value
    })

    if (res.status === 200 || res.data) {
      message.success('Nhận ca thành công!')
      emit('success')
      emit('update:show', false)
    } else {
      message.error(res?.message || 'Lỗi nhận ca!')
    }
  } catch (error: any) {
    message.error(error.response?.data?.message || 'Có lỗi xảy ra!')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <NModal
    :show="show"
    @update:show="() => {}"
    preset="card"
    title="Nhận Ca Làm Việc"
    style="width: 480px"
    :mask-closable="false"
    :closable="false"
  >
    <NAlert type="info" style="margin-bottom: 24px;">
      Vui lòng kiểm đếm tiền trong két trước khi nhận ca.
      <br />
      Tiền mặt bàn giao từ ca trước: <NText strong type="error">{{ fmtVND(expectedAmount) }}</NText>
      <br />
      Tiền chuyển khoản bàn giao từ ca trước: <NText strong type="error">{{ fmtVND(expectedAmountChuyenKhoan) }}</NText>
    </NAlert>

    <NForm>
      <NFormItem label="Tiền mặt đầu ca" required>
        <NInputNumber
          v-model:value="tienMat"
          :min="0"
          :step="1000"
          :show-button="false"
          :format="formatCurrency"
          :parse="parseCurrency"
          style="width: 100%"
          placeholder="Nhập số tiền mặt đầu ca..."
        >
          <template #suffix>
            <span style="color: #aaa;">₫</span>
          </template>
        </NInputNumber>
      </NFormItem>

      <NFormItem label="Tiền chuyển khoản đầu ca" required>
        <NInputNumber
          v-model:value="tienChuyenKhoan"
          :min="0"
          :step="1000"
          :show-button="false"
          :format="formatCurrency"
          :parse="parseCurrency"
          style="width: 100%"
          placeholder="Nhập số tiền chuyển khoản đầu ca..."
        >
          <template #suffix>
            <span style="color: #aaa;">₫</span>
          </template>
        </NInputNumber>
      </NFormItem>

      <NFormItem label="Tổng tiền">
        <NInputNumber
          :value="tongTien"
          :show-button="false"
          :format="formatCurrency"
          disabled
          style="width: 100%"
        >
          <template #suffix>
            <span style="color: #aaa;">₫</span>
          </template>
        </NInputNumber>
      </NFormItem>

      <NSpace justify="space-between" align="center" style="margin-top: 8px;">
        <NButton
          secondary
          size="small"
          style="color: #888;"
          :disabled="loading"
          @click="handleDismiss"
        >
          Chưa nhận ca vội
        </NButton>
        <NButton type="primary" color="#A88148" :loading="loading" @click="handleSubmit">
          Xác Nhận Nhận Ca
        </NButton>
      </NSpace>
    </NForm>
  </NModal>
</template>
