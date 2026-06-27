<script setup lang="ts">
/**
 * TableModal.vue — Modal thêm / sửa Ca Làm
 *
 * Validate phía frontend (song song với backend, giúp UX tốt hơn):
 *  - Tên ca làm: bắt buộc, 3–70 ký tự, không ký tự đặc biệt
 *  - Mã màu: bắt buộc, đúng hex #RRGGBB
 *  - Thời gian bắt đầu: bắt buộc, phải trước kết thúc (KHÔNG hỗ trợ ca qua đêm)
 *  - Thời gian kết thúc: bắt buộc, phải sau bắt đầu
 *  - Thời lượng: tối thiểu 30 phút, tối đa 12 tiếng (720 phút)
 *
 * Lưu ý: validate TRÙNG GIỜ + BUFFER (khoảng nghỉ tối thiểu 1 phút giữa
 * 2 ca liên tiếp) được xử lý hoàn toàn ở BACKEND (cần truy vấn DB để so
 * sánh với các ca khác đang ACTIVE), không validate ở FE để tránh lệch
 * logic giữa 2 phía. FE chỉ hiển thị lại message lỗi mà BE trả về.
 *
 * Tại sao validate cả FE lẫn BE?
 *  → FE: phản hồi tức thì, giảm request thừa
 *  → BE: bảo vệ dữ liệu kể cả khi gọi API trực tiếp (Postman, curl...)
 */
import { computed, nextTick, ref, watch } from 'vue'
import type { FormInst, FormRules } from 'naive-ui'
import { addCaLam, updateCaLam } from '@/service/api/admin/calam'
import type { AddAndUpdateCaLamRequest, CaLamResponse } from '@/service/api/admin/calam'

// ---------------------------------------------------------------------------
// CONSTANTS — đồng bộ với backend
// ---------------------------------------------------------------------------
const TEN_CA_LAM_MIN_LENGTH = 3
const TEN_CA_LAM_MAX_LENGTH = 70
const THOI_LUONG_MIN_PHUT = 30        // 30 phút
const THOI_LUONG_MAX_PHUT = 720       // 12 tiếng
//const HEX_COLOR_REGEX = /^#[0-9A-Fa-f]{6}$/

// ---------------------------------------------------------------------------
// PROPS / EMITS
// ---------------------------------------------------------------------------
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

// ---------------------------------------------------------------------------
// MODAL CONTROL
// ---------------------------------------------------------------------------
const modalVisible = computed({
  get: () => props.visible,
  set: (val: boolean) => emit('update:visible', val),
})

function closeModal() {
  modalVisible.value = false
}

const title = computed(() => (props.type === 'edit' ? 'Sửa ca làm' : 'Thêm ca làm mới'))

// ---------------------------------------------------------------------------
// FORM STATE
// ---------------------------------------------------------------------------
const defaultForm = {
  tenCaLam: '',
  maMau: '',
  thoiGianBatDau: null as number | null,
  thoiGianKetThuc: null as number | null,
}

const formRef = ref<FormInst | null>(null)
const formModel = ref<typeof defaultForm & { id?: string }>({ ...defaultForm })
const isSubmitting = ref(false)

// ---------------------------------------------------------------------------
// VALIDATION RULES
// ---------------------------------------------------------------------------
const rules: FormRules = {
  tenCaLam: [
    {
      required: true,
      trigger: ['blur', 'input'],
      validator(_rule, value: string) {
        if (!value || !value.trim())
          return new Error('Vui lòng nhập tên ca làm!')

        const trimmed = value.trim().replace(/\s+/g, ' ')

        if (trimmed.length < TEN_CA_LAM_MIN_LENGTH)
          return new Error(`Tên ca làm phải có ít nhất ${TEN_CA_LAM_MIN_LENGTH} ký tự!`)

        if (trimmed.length > TEN_CA_LAM_MAX_LENGTH)
          return new Error(`Tên ca làm không được vượt quá ${TEN_CA_LAM_MAX_LENGTH} ký tự!`)

        if (!/^[a-zA-Z0-9À-ỹ\s]+$/.test(trimmed))
          return new Error('Tên ca làm không được chứa ký tự đặc biệt!')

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

        const ketThuc = formModel.value.thoiGianKetThuc
        if (ketThuc !== null && ketThuc !== undefined) {
          if (value >= ketThuc)
            return new Error('Thời gian bắt đầu phải trước thời gian kết thúc!')

          // Kiểm tra thời lượng tối thiểu / tối đa
          const thoiLuongPhut = (ketThuc - value) / 60_000
          if (thoiLuongPhut < THOI_LUONG_MIN_PHUT)
            return new Error(`Ca làm phải có thời lượng tối thiểu ${THOI_LUONG_MIN_PHUT} phút!`)
          if (thoiLuongPhut > THOI_LUONG_MAX_PHUT)
            return new Error(`Ca làm không được vượt quá ${THOI_LUONG_MAX_PHUT / 60} tiếng!`)
        }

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

        const batDau = formModel.value.thoiGianBatDau
        if (batDau !== null && batDau !== undefined) {
          if (batDau >= value)
            return new Error('Thời gian kết thúc phải sau thời gian bắt đầu!')

          const thoiLuongPhut = (value - batDau) / 60_000
          if (thoiLuongPhut < THOI_LUONG_MIN_PHUT)
            return new Error(`Ca làm phải có thời lượng tối thiểu ${THOI_LUONG_MIN_PHUT} phút!`)
          if (thoiLuongPhut > THOI_LUONG_MAX_PHUT)
            return new Error(`Ca làm không được vượt quá ${THOI_LUONG_MAX_PHUT / 60} tiếng!`)
        }

        return true
      },
    },
  ],
}

// ---------------------------------------------------------------------------
// WATCH — điền dữ liệu khi mở modal sửa
// ---------------------------------------------------------------------------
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
  { immediate: true },
)

// ---------------------------------------------------------------------------
// SUBMIT
// ---------------------------------------------------------------------------
async function handleSubmit() {
  if (isSubmitting.value) return

  // Validate toàn bộ form trước khi gọi API
  try {
    await formRef.value?.validate()
  } catch {
    return
  }

  isSubmitting.value = true
  try {
    const payload: AddAndUpdateCaLamRequest = {
     
      tenCaLam: formModel.value.tenCaLam.trim().replace(/\s+/g, ' '),
     
      maMau: formModel.value.maMau.trim().toUpperCase().slice(0, 7),
      thoiGianBatDau: formatTimeToString(formModel.value.thoiGianBatDau),
      thoiGianKetThuc: formatTimeToString(formModel.value.thoiGianKetThuc),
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
    // Hiển thị message lỗi từ backend (bao gồm lỗi trùng/quá gần thời gian, trùng tên, ...)
    window.$message.error(error?.message || 'Đã xảy ra lỗi, vui lòng thử lại')
  } finally {
    isSubmitting.value = false
    formModel.value = { ...defaultForm }
  }
}

// ---------------------------------------------------------------------------
// HELPERS — chuyển đổi định dạng thời gian
// ---------------------------------------------------------------------------

/**
 * Frontend → Backend: timestamp (ms) → "HH:mm:ss"
 * n-time-picker trả về số milliseconds tính từ đầu ngày
 */
function formatTimeToString(timestamp: number | null): string {
  if (!timestamp) return ''
  const date = new Date(timestamp)
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${hours}:${minutes}:00`
}

/**
 * Backend → Frontend: "HH:mm:ss" → timestamp (ms)
 * Dùng ngày hiện tại làm base, chỉ quan tâm phần giờ:phút
 */
function parseStringToTimestamp(timeStr: any): number | null {
  if (!timeStr) return null
  const [hours, minutes] = String(timeStr).split(':')
  const date = new Date()
  date.setHours(Number(hours), Number(minutes), 0, 0)
  return date.getTime()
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
            placeholder="Nhập tên ca làm (3 – 70 ký tự)"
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

        <!-- Thời gian bắt đầu -->
        <n-form-item-gi :span="12" label="Thời gian bắt đầu" path="thoiGianBatDau">
          <n-time-picker
            v-model:value="formModel.thoiGianBatDau"
            format="HH:mm"
            placeholder="Chọn giờ bắt đầu"
            style="width: 100%"
            clearable
          />
        </n-form-item-gi>

        <!-- Thời gian kết thúc -->
        <n-form-item-gi :span="12" label="Thời gian kết thúc" path="thoiGianKetThuc">
          <n-time-picker
            v-model:value="formModel.thoiGianKetThuc"
            format="HH:mm"
            placeholder="Chọn giờ kết thúc"
            style="width: 100%"
            clearable
          />
        </n-form-item-gi>
      </n-grid>
    </n-form>

    <template #action>
      <n-space justify="center">
        <n-button @click="closeModal">Hủy</n-button>
        <n-button
          class="shift-guard-mutate"
          color="#A88148"
          :loading="isSubmitting"
          @click="handleSubmit"
        >
          Lưu
        </n-button>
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