<script setup lang="ts">
import { ref, watch, computed } from 'vue'
import { NModal, NCard, NForm, NFormItem, NInputNumber, NButton, useMessage, NText, NSpace, NDescriptions, NDescriptionsItem, NInput } from 'naive-ui'
import { ketCa, getCurrentGiaoCa } from '@/service/api/admin/giaoca'
import type { GiaoCaResponse } from '@/service/api/admin/giaoca'

const props = defineProps<{
  show: boolean
  forced?: boolean
}>()

const emit = defineEmits<{
  (e: 'update:show', val: boolean): void
  (e: 'success'): void
}>()

const message = useMessage()
const loading = ref(false)
const fetching = ref(false)
const giaoCaInfo = ref<GiaoCaResponse | null>(null)

const tienMatThucTe = ref<number | null>(null)
const ghiChuChenhLech = ref('')
const ghiChu = ref('')

watch(() => props.show, async (newVal) => {
  if (newVal) {
    tienMatThucTe.value = null
    ghiChuChenhLech.value = ''
    ghiChu.value = ''
    await loadGiaoCaInfo()
  }
})

const loadGiaoCaInfo = async () => {
  fetching.value = true
  try {
    const res: any = await getCurrentGiaoCa()
    const data = res?.data?.data || res?.data || res
    if (data) {
      giaoCaInfo.value = data
      tienMatThucTe.value = data.tienMatHeThong || 0
    }
  } catch (error) {
    message.error('Lỗi khi lấy thông tin ca hiện tại')
  } finally {
    fetching.value = false
  }
}

const tienChenhLech = computed(() => {
  if (!giaoCaInfo.value || tienMatThucTe.value === null) return 0
  return tienMatThucTe.value - giaoCaInfo.value.tienMatHeThong
})

const onSubmit = async () => {
  if (tienMatThucTe.value === null) {
    message.warning('Vui lòng nhập số tiền mặt thực tế!')
    return
  }
  if (tienChenhLech.value !== 0 && !ghiChuChenhLech.value.trim()) {
    message.warning('Vui lòng nhập lý do chênh lệch tiền!')
    return
  }
  
  loading.value = true
  try {
    const res: any = await ketCa({ 
      tienMatThucTe: tienMatThucTe.value,
      ghiChuChenhLech: ghiChuChenhLech.value,
      ghiChu: ghiChu.value
    })
    if (res.status === 200) {
      message.success('Kết ca thành công!')
      emit('success')
      emit('update:show', false)
    } else {
      message.error(res.message || 'Lỗi kết ca!')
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
    @update:show="!forced && $emit('update:show', $event)"
    preset="card"
    title="Kết Ca Làm Việc"
    style="width: 600px"
    :mask-closable="!forced"
    :close-on-esc="!forced"
    :closable="!forced"
  >
    <NCard :bordered="false" size="small" v-if="giaoCaInfo" :loading="fetching">
      <NDescriptions bordered column="2" size="small">
        <NDescriptionsItem label="Tiền đầu ca">
          <NText strong>{{ new Intl.NumberFormat('vi-VN').format(giaoCaInfo.tienDauCa) }} đ</NText>
        </NDescriptionsItem>
        <NDescriptionsItem label="Doanh thu tạm tính">
          <NText strong type="success">{{ new Intl.NumberFormat('vi-VN').format(giaoCaInfo.doanhThuTamTinh) }} đ</NText>
        </NDescriptionsItem>
        
        <NDescriptionsItem label="Tổng tiền mặt (Khách trả)">
          {{ new Intl.NumberFormat('vi-VN').format(giaoCaInfo.tongTienMat) }} đ
        </NDescriptionsItem>
        <NDescriptionsItem label="Tổng tiền chuyển khoản">
          {{ new Intl.NumberFormat('vi-VN').format(giaoCaInfo.tongTienChuyenKhoan) }} đ
        </NDescriptionsItem>
        
        <NDescriptionsItem label="Tổng tiền hoàn (Tiền mặt)" :span="2">
          <NText type="error">{{ new Intl.NumberFormat('vi-VN').format(giaoCaInfo.tongTienHoan) }} đ</NText>
        </NDescriptionsItem>
      </NDescriptions>

      <div style="margin-top: 20px; font-size: 16px; background-color: #f9f9f9; padding: 15px; border-radius: 8px;">
        <NSpace justify="space-between">
          <span>Tiền mặt hệ thống ước tính (Két):</span>
          <NText strong type="warning" style="font-size: 18px">
            {{ new Intl.NumberFormat('vi-VN').format(giaoCaInfo.tienMatHeThong) }} đ
          </NText>
        </NSpace>
        <div style="font-size: 12px; color: #888; text-align: right;">
          (Tiền đầu ca + Khách trả tiền mặt - Hoàn tiền)
        </div>
      </div>

      <NForm style="margin-top: 20px;">
        <NFormItem label="Tiền mặt thực tế (Đếm trong két)" required>
          <NInputNumber 
            v-model:value="tienMatThucTe" 
            :min="0"
            :step="1000"
            style="width: 100%"
            placeholder="Nhập tiền mặt thực đếm..."
          />
        </NFormItem>

        <div v-if="tienChenhLech !== 0" style="margin-bottom: 20px;">
          <NSpace justify="space-between">
            <span>Chênh lệch:</span>
            <NText strong :type="tienChenhLech > 0 ? 'success' : 'error'">
              {{ tienChenhLech > 0 ? '+' : '' }}{{ new Intl.NumberFormat('vi-VN').format(tienChenhLech) }} đ
            </NText>
          </NSpace>
        </div>

        <NFormItem v-if="tienChenhLech !== 0" label="Lý do chênh lệch" required>
          <NInput v-model:value="ghiChuChenhLech" type="textarea" placeholder="Nhập lý do chênh lệch... (Bắt buộc)" />
        </NFormItem>

        <NFormItem label="Ghi chú kết ca (Tùy chọn)">
          <NInput v-model:value="ghiChu" type="textarea" placeholder="Nhập ghi chú thêm..." />
        </NFormItem>
        
        <NSpace justify="end">
          <NButton v-if="!forced" @click="$emit('update:show', false)">Hủy</NButton>
          <NButton type="primary" color="#A88148" :loading="loading" @click="onSubmit">Xác Nhận Kết Ca</NButton>
        </NSpace>
      </NForm>
    </NCard>
  </NModal>
</template>
