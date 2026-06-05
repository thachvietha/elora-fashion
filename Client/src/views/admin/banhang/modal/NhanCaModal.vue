<script setup lang="ts">
import { ref, watch } from 'vue'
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
const tienDauCa = ref<number | null>(null)

watch(() => props.show, (newVal) => {
  if (newVal) {
    tienDauCa.value = props.expectedAmount || 0
  }
})

const onSubmit = async () => {
  if (tienDauCa.value === null) {
    message.warning('Vui lòng nhập số tiền đầu ca!')
    return
  }
  if (tienDauCa.value !== props.expectedAmount) {
    message.error(`Số tiền đầu ca không khớp với ca trước (${new Intl.NumberFormat('vi-VN').format(props.expectedAmount)} VNĐ).`)
    return
  }
  
  loading.value = true
  try {
    const res: any = await nhanCa({ tienDauCa: tienDauCa.value })
    if (res.status === 200) {
      message.success('Nhận ca thành công!')
      emit('success')
      emit('update:show', false)
    } else {
      message.error(res.message || 'Lỗi nhận ca!')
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
    @update:show="$emit('update:show', $event)"
    preset="card"
    title="Nhận Ca Làm Việc"
    style="width: 500px"
    :mask-closable="false"
  >
    <NAlert type="info" style="margin-bottom: 20px;">
      Vui lòng kiểm đếm tiền mặt trong két và nhập số tiền nhận đầu ca.
      <br>
      Tiền mặt bàn giao từ ca trước: <NText strong type="error">{{ new Intl.NumberFormat('vi-VN').format(expectedAmount) }} VNĐ</NText>
    </NAlert>
    <NForm>
      <NFormItem label="Số tiền đầu ca (VNĐ)" required>
        <NInputNumber 
          v-model:value="tienDauCa" 
          :min="0"
          :step="1000"
          style="width: 100%"
          placeholder="Nhập số tiền mặt đầu ca..."
        />
      </NFormItem>
      
      <NSpace justify="end">
        <NButton @click="$emit('update:show', false)">Hủy</NButton>
        <NButton type="primary" color="#A88148" :loading="loading" @click="onSubmit">Xác Nhận Nhận Ca</NButton>
      </NSpace>
    </NForm>
  </NModal>
</template>
