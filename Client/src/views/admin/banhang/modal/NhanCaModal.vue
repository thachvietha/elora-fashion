<script setup lang="ts">
import { ref, watch, computed } from 'vue'
import { NModal, NCard, NForm, NFormItem, NInputNumber, NButton, useMessage, NText, NSpace, NAlert } from 'naive-ui'
import { nhanCa } from '@/service/api/admin/giaoca'

const props = defineProps<{
  show: boolean
  expectedAmount: number
}>()

const emit = defineEmits<{
  (e: 'update:show', val: boolean): void
  (e: 'success'): void
}>()

const message = useMessage()
const loading = ref(false)
const tienMat = ref<number | null>(null)
const tienChuyenKhoan = ref<number | null>(0)

const tongTien = computed(() => {
  return (tienMat.value || 0) + (tienChuyenKhoan.value || 0)
})

watch(() => props.show, (newVal) => {
  if (newVal) {
    tienMat.value = props.expectedAmount || 0
    tienChuyenKhoan.value = 0
  }
})

const onSubmit = async () => {
  if (tienMat.value === null) {
    message.warning('Vui lòng nhập số tiền mặt đầu ca!')
    return
  }
  if (tienChuyenKhoan.value === null) {
    message.warning('Vui lòng nhập số tiền chuyển khoản đầu ca!')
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
    style="width: 500px"
    :mask-closable="false"
    :closable="false"
  >
    <NAlert type="info" style="margin-bottom: 20px;">
      Vui lòng kiểm đếm tiền mặt trong két và nhập số tiền nhận đầu ca.
      <br>
      Tiền mặt bàn giao từ ca trước: <NText strong type="error">{{ new Intl.NumberFormat('vi-VN').format(expectedAmount) }} VNĐ</NText>
    </NAlert>
    <NForm>
      <NFormItem label="Số tiền mặt (VNĐ)" required>
        <NInputNumber 
          v-model:value="tienMat" 
          :min="0"
          :step="1000"
          style="width: 100%"
          placeholder="Nhập số tiền mặt đầu ca..."
        />
      </NFormItem>

      <NFormItem label="Số tiền chuyển khoản (VNĐ)" required>
        <NInputNumber 
          v-model:value="tienChuyenKhoan" 
          :min="0"
          :step="1000"
          style="width: 100%"
          placeholder="Nhập số tiền chuyển khoản đầu ca..."
        />
      </NFormItem>

      <NFormItem label="Tổng tiền (VNĐ)">
        <NInputNumber 
          v-model:value="tongTien" 
          readonly
          style="width: 100%"
        />
      </NFormItem>
      
      <NSpace justify="end">
        <NButton type="primary" color="#A88148" :loading="loading" @click="onSubmit">Xác Nhận Nhận Ca</NButton>
      </NSpace>
    </NForm>
  </NModal>
</template>
