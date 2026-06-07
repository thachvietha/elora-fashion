<script setup lang="ts">
import { computed, nextTick, ref, watch } from 'vue'
import type { FormInst, FormRules } from 'naive-ui'
import { addCaLam, updateCaLam } from '@/service/api/admin/calam'

import type { AddAndUpdateCaLamRequest, CaLamResponse } from '@/service/api/admin/calam'

interface Props {
  visible: boolean
  type?: 'add' | 'edit'
  modalData?: CaLamResponse | null
}

const props = defineProps<Props>()
const emit = defineEmits<{
  (e: 'update:visible', visible: boolean): void
  (e: 'refresh'): void
}>()

const modalVisible = computed({
  get: () => props.visible,
  set: (val: boolean) => emit('update:visible', val),
})

function closeModal() {
  modalVisible.value = false
}

const title = computed(() => (props.type === 'edit' ? 'Sửa ca làm' : 'Thêm ca làm mới'))

const defaultForm = {
  tenCaLam: '',
  maMau: '',
  thoiGianBatDau: null as number |string| null,
  thoiGianKetThuc: null as number |string| null,
}

const formRef = ref<FormInst | null>(null)
const formModel = ref<typeof defaultForm & { id?: string }>({ ...defaultForm })
const isSubmitting = ref(false)

const rules: FormRules = {
  tenCaLam: [
    {
      required: true,
      trigger: ['blur', 'input'],
      validator(_rule, value: string) {
        if (!value || !value.trim()) return new Error('Vui lòng nhập tên ca làm!')
        if (value.trim().length <= 2) return new Error('Tên ca làm phải dài hơn 2 ký tự!')
        if (value.trim().length > 70) return new Error('Tên ca làm không được vượt quá 70 ký tự!')
        return true
      },
    },
  ],
  thoiGianBatDau: [
    {
      required: true,
      trigger: ['blur', 'change'],
      validator(_rule, value: number | null) {
        if (value === null || value === undefined)
          return new Error('Vui lòng nhập thời gian bắt đầu!')
        return true
      },
    },
  ],
  thoiGianKetThuc: [
    {
      required: true,
      trigger: ['blur', 'change'],
      validator(_rule, value: number | null) {
        if (value === null || value === undefined)
          return new Error('Vui lòng nhập thời gian kết thúc!')
        return true
      },
    },
  ],
  maMau: [
    {
      required: true,
      trigger: ['blur', 'change'],
      validator(_rule, value: string) {
        if (!value || !value.trim()) return new Error('Vui lòng chọn hoặc nhập mã màu!')
        return true
      },
    },
  ],
}

watch(
  () => props.modalData,
  (val) => {
    if (props.type === 'edit' && val) {
      formModel.value = {
        id: val.id,
        tenCaLam: val.tenCaLam || '',
        maMau: val.maMau || '',
        thoiGianBatDau: parseStringToTimestamp(val.thoiGianBatDau),
        thoiGianKetThuc: parseStringToTimestamp(val.thoiGianKetThuc),
      }
    } else {
      formModel.value = { ...defaultForm }
    }
    nextTick(() => formRef.value?.restoreValidation())
  },
  { immediate: true }
)

async function handleSubmit() {
  if (isSubmitting.value) return

  try {
    await formRef.value?.validate()
  } catch {
    return
  }

  isSubmitting.value = true
  try {
    const payload: AddAndUpdateCaLamRequest = {
      tenCaLam: formModel.value.tenCaLam.trim(),
      maMau: formModel.value.maMau.trim().slice(0, 7),
      thoiGianBatDau: formatTimeToString(formModel.value.thoiGianBatDau as number | null),
      thoiGianKetThuc: formatTimeToString(formModel.value.thoiGianKetThuc as number | null),
    }

    let res
    if (props.type === 'edit' && formModel.value.id) {
      res = await updateCaLam(formModel.value.id, payload)
      window.$message.success(res?.message || 'Cập nhật ca làm thành công!')
    } else {
      res = await addCaLam(payload)
      window.$message.success(res?.message || 'Thêm ca làm thành công!')
    }

    emit('refresh')
    closeModal()
  } catch (error: any) {
    window.$message.error(error.message || 'Lỗi thao tác ca làm')
  } finally {
    isSubmitting.value = false
    formModel.value = { ...defaultForm }
  }
}
function formatTimeToString(timestamp: number | null): string {
  if (!timestamp) return '';
  const date = new Date(timestamp);
  const hours = String(date.getHours()).padStart(2, '0');
  const minutes = String(date.getMinutes()).padStart(2, '0');
  return `${hours}:${minutes}:00`; 
}

// Hàm 2: Backend trả về Frontend (String "HH:mm:ss" -> Timestamp)
function parseStringToTimestamp(timeStr: any): number | null {
  if (!timeStr) return null;
  // Tách "08:30:00" thành [08, 30]
  const [hours, minutes] = String(timeStr).split(':');
  const date = new Date();
  date.setHours(Number(hours), Number(minutes), 0, 0);
  return date.getTime(); // Trả về dạng mili-giây cho n-time-picker
}
</script>

<template>
  <n-modal
    v-model:show="modalVisible"
    :mask-closable="false"
    preset="card"
    :title="title"
    class="w-700px"
    :segmented="{ content: true, action: true }"
  >
    <n-form
      ref="formRef"
      label-placement="left"
      :model="formModel"
      :rules="rules"
      label-align="left"
      :label-width="160"
    >
      <n-grid :cols="24" :x-gap="18" :y-gap="4">
        <!-- Tên ca làm -->
        <n-form-item-gi :span="24" label="Tên ca làm" path="tenCaLam">
          <n-input
            v-model:value="formModel.tenCaLam"
            placeholder="Nhập tên ca làm (3 - 70 ký tự)"
            :maxlength="70"
            show-count
            clearable
          />
        </n-form-item-gi>

        <!-- Mã màu -->
        <n-form-item-gi :span="24" label="Mã màu" path="maMau">
          <n-color-picker
            v-model:value="formModel.maMau"
            :modes="['hex']"
            :show-alpha="false"
            placeholder="Chọn mã màu"
            show-preview
            clearable
          />
        </n-form-item-gi>

        <!-- Thời gian bắt đầu (Đã đổi sang n-time-picker) -->
        <n-form-item-gi :span="12" label="Thời gian bắt đầu" path="thoiGianBatDau">
          <n-time-picker
            v-model:value="formModel.thoiGianBatDau"
            format="HH:mm"
            placeholder="Chọn giờ bắt đầu"
            style="width: 100%"
          />
        </n-form-item-gi>

        <!-- Thời gian kết thúc (Đã đổi sang n-time-picker) -->
        <n-form-item-gi :span="12" label="Thời gian kết thúc" path="thoiGianKetThuc">
          <n-time-picker
            v-model:value="formModel.thoiGianKetThuc"
            format="HH:mm"
            placeholder="Chọn giờ kết thúc"
            style="width: 100%"
          />
        </n-form-item-gi>
      </n-grid>
    </n-form>

    <template #action>
      <n-space justify="center">
        <n-button @click="closeModal">Hủy</n-button>
        <n-button class="shift-guard-mutate" type="primary" :loading="isSubmitting" @click="handleSubmit">Lưu</n-button>
      </n-space>
    </template>
  </n-modal>
</template>

<style scoped>
.w-700px {
  width: 700px;
}
:deep(.n-card-header) {
  font-size: 18px;
  font-weight: 600;
}
:deep(.n-form-item-label) {
  font-size: 17px;
}
:deep(.n-input__input-el),
:deep(.n-input-number),
:deep(.n-button__content) {
  font-size: 17px;
}
</style>
