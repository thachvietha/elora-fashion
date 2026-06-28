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
const tienChuyenKhoanThucTe = ref<number | null>(null)
const ghiChu = ref('')

const fmtVND = (val: number | null | undefined) =>
  new Intl.NumberFormat('vi-VN').format(val ?? 0) + ' ₫'

const formatCurrency = (value: number | null) => {
  if (value === null) return ''
  return new Intl.NumberFormat('vi-VN').format(value)
}

const parseCurrency = (input: string) => {
  const nums = input.replace(/[^0-9]/g, '')
  return nums ? parseInt(nums, 10) : null
}

watch(() => props.show, async (newVal) => {
  if (newVal) {
    tienMatThucTe.value = null
    tienChuyenKhoanThucTe.value = null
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
      tienChuyenKhoanThucTe.value = data.tongTienChuyenKhoan || 0
    }
  } catch (error) {
    message.error('Lỗi khi lấy thông tin ca hiện tại')
  } finally {
    fetching.value = false
  }
}



const onSubmit = async () => {
  if (tienMatThucTe.value === null) {
    message.warning('Vui lòng nhập số tiền mặt thực tế!')
    return
  }
  if (tienMatThucTe.value !== giaoCaInfo.value?.tienMatHeThong) {
    message.warning(`Số tiền mặt thực đếm phải khớp với tiền mặt hệ thống (${fmtVND(giaoCaInfo.value?.tienMatHeThong)})!`)
    return
  }
  if (tienChuyenKhoanThucTe.value === null) {
    message.warning('Vui lòng nhập số tiền chuyển khoản thực tế!')
    return
  }
  if (tienChuyenKhoanThucTe.value !== giaoCaInfo.value?.tongTienChuyenKhoan) {
    message.warning(`Số tiền chuyển khoản thực tế phải khớp với tổng tiền chuyển khoản (${fmtVND(giaoCaInfo.value?.tongTienChuyenKhoan)})!`)
    return
  }

  loading.value = true
  try {
    const res: any = await ketCa({
      tienMatThucTe: tienMatThucTe.value,
      tienChuyenKhoanThucTe: tienChuyenKhoanThucTe.value,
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
          <NText strong>{{ fmtVND(giaoCaInfo.tienDauCa) }}</NText>
        </NDescriptionsItem>
        <NDescriptionsItem label="Doanh thu tạm tính">
          <NText strong type="success">{{ fmtVND(giaoCaInfo.doanhThuTamTinh) }}</NText>
        </NDescriptionsItem>

        <NDescriptionsItem label="Tổng tiền mặt (Khách trả)">
          {{ fmtVND(giaoCaInfo.tongTienMat) }}
        </NDescriptionsItem>
        <NDescriptionsItem label="Tổng tiền chuyển khoản">
          {{ fmtVND(giaoCaInfo.tongTienChuyenKhoan) }}
        </NDescriptionsItem>

        <NDescriptionsItem label="Tổng tiền hoàn (Tiền mặt)" :span="2">
          <NText type="error">{{ fmtVND(giaoCaInfo.tongTienHoan) }}</NText>
        </NDescriptionsItem>
      </NDescriptions>

      <div style="margin-top: 20px; font-size: 16px; background-color: #f9f9f9; padding: 15px; border-radius: 8px;">
        <NSpace justify="space-between">
          <span>Tổng tiền phát sinh trong ca:</span>
          <NText strong type="warning" style="font-size: 18px">
            {{ fmtVND(giaoCaInfo.doanhThuTamTinh) }}
          </NText>
        </NSpace>
        <div style="font-size: 12px; color: #888; text-align: right;">
          (Tiền mặt + Chuyển khoản - Hoàn tiền)
        </div>
      </div>

      <NForm style="margin-top: 20px;">
        <NFormItem label="Tiền mặt cuối ca (Đếm trong két)" required>
          <NInputNumber
            v-model:value="tienMatThucTe"
            :min="0"
            :step="1000"
            :show-button="false"
            :format="formatCurrency"
            :parse="parseCurrency"
            style="width: 100%"
            placeholder="Nhập tiền mặt cuối ca..."
          >
            <template #suffix>
              <span style="color: #aaa;">₫</span>
            </template>
          </NInputNumber>
        </NFormItem>

        <NFormItem label="Tiền chuyển khoản ca này (Kiểm tra tài khoản ngân hàng)" required>
          <NInputNumber
            v-model:value="tienChuyenKhoanThucTe"
            :min="0"
            :step="1000"
            :show-button="false"
            :format="formatCurrency"
            :parse="parseCurrency"
            style="width: 100%"
            placeholder="Nhập tiền chuyển khoản ca này..."
          >
            <template #suffix>
              <span style="color: #aaa;">₫</span>
            </template>
          </NInputNumber>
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
