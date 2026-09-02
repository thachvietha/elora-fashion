<script setup lang="ts">
import { ref, watch } from 'vue'
import { NButton, NCard, NForm, NFormItem, NInput, NInputNumber, NModal, NSpace, useMessage } from 'naive-ui'
import { getCurrentGiaoCa, ketCa } from '@/service/api/admin/giaoca'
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

function fmtVND(val: number | null | undefined) {
  return `${new Intl.NumberFormat('vi-VN').format(val ?? 0)} ₫`
}

function formatCurrency(value: number | null) {
  if (value === null)
    return ''
  return new Intl.NumberFormat('vi-VN').format(value)
}

function parseCurrency(input: string) {
  const nums = input.replace(/\D/g, '')
  return nums ? Number.parseInt(nums, 10) : null
}

watch(() => props.show, async (newVal) => {
  if (newVal) {
    tienMatThucTe.value = null
    tienChuyenKhoanThucTe.value = null
    ghiChu.value = ''
    await loadGiaoCaInfo()
  }
})

async function loadGiaoCaInfo() {
  fetching.value = true
  try {
    const res: any = await getCurrentGiaoCa()
    const data = res?.data?.data || res?.data || res
    if (data) {
      giaoCaInfo.value = data
      tienMatThucTe.value = data.tienMatHeThong || 0
      tienChuyenKhoanThucTe.value = (data.tienChuyenKhoanBanGiaoCaTruoc || 0) + (data.tongTienChuyenKhoan || 0) - (data.tongTienHoanChuyenKhoan || 0)
    }
  }
  catch {
    message.error('Lỗi khi lấy thông tin ca hiện tại')
  }
  finally {
    fetching.value = false
  }
}

async function onSubmit() {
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
  const tongChuyenKhoan = (giaoCaInfo.value?.tienChuyenKhoanBanGiaoCaTruoc || 0) + (giaoCaInfo.value?.tongTienChuyenKhoan || 0) - (giaoCaInfo.value?.tongTienHoanChuyenKhoan || 0)
  if (tienChuyenKhoanThucTe.value !== tongChuyenKhoan) {
    message.warning(`Số tiền chuyển khoản thực tế phải khớp với tổng tiền chuyển khoản (${fmtVND(tongChuyenKhoan)})!`)
    return
  }

  loading.value = true
  try {
    const res: any = await ketCa({
      tienMatThucTe: tienMatThucTe.value,
      tienChuyenKhoanThucTe: tienChuyenKhoanThucTe.value,
      ghiChu: ghiChu.value,
    })
    if (res.status === 200) {
      message.success('Kết ca thành công!')
      emit('success')
      emit('update:show', false)
    }
    else {
      message.error(res.message || 'Lỗi kết ca!')
    }
  }
  catch (error: any) {
    message.error(error.response?.data?.message || 'Có lỗi xảy ra!')
  }
  finally {
    loading.value = false
  }
}
</script>

<template>
  <NModal
    :show="show"
    preset="card"
    title="Kết Ca Làm Việc"
    style="width: 600px"
    :mask-closable="!forced"
    :close-on-esc="!forced"
    :closable="!forced"
    @update:show="!forced && $emit('update:show', $event)"
  >
    <NCard v-if="giaoCaInfo" :bordered="false" size="small" :loading="fetching">
      <NForm>
        <NFormItem label="Tiền mặt cuối ca" required>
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

        <NFormItem label="Tổng tiền chuyển khoản trên hệ thống (Kiểm tra tài khoản ngân hàng)" required>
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
          <NButton v-if="!forced" @click="$emit('update:show', false)">
            Hủy
          </NButton>
          <NButton type="primary" color="#A88148" :loading="loading" @click="onSubmit">
            Xác Nhận Kết Ca
          </NButton>
        </NSpace>
      </NForm>
    </NCard>
  </NModal>
</template>
