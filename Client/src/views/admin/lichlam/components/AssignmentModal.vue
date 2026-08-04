<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { getAllNhanVien } from '@/service/api/admin/nhanvien'
import { saveLichLam } from '@/service/api/admin/lichlam'
import type { LichLamResponse, NhanVienInfo } from '@/service/api/admin/lichlam'
import type { CaLamResponse } from '@/service/api/admin/calam'
import dayjs from 'dayjs'
import { useAuthStore } from '@/store'

const authStore = useAuthStore()
const isAdmin = computed(() => authStore.userRole === 'ADMIN')

interface Props {
  visible: boolean
  date: string | null
  shift: CaLamResponse | null
  assignedEmployees: NhanVienInfo[]
  description: string
}

const props = defineProps<Props>()

// Đồng bộ với rule nghiệp vụ ở backend (LichLamServiceImpl.isValidScheduleDateTime):
// - Ngày quá khứ -> luôn chặn.
// - Ngày hôm nay -> còn phải so GIỜ BẮT ĐẦU CA với giờ hiện tại; ca đã bắt đầu (giờ bắt đầu
//   <= giờ hiện tại) thì coi như đã trôi qua, không cho sửa nữa.
// - Ngày tương lai -> không cần so giờ.
const isPastDate = computed(() => {
  if (!props.date) return false
  const today = dayjs().startOf('day')
  const targetDate = dayjs(props.date).startOf('day')

  if (targetDate.isBefore(today)) return true
  if (targetDate.isSame(today) && props.shift?.thoiGianBatDau) {
    const [h, m] = props.shift.thoiGianBatDau.split(':').map(Number)
    const shiftStart = dayjs().hour(h).minute(m).second(0)
    return !shiftStart.isAfter(dayjs())
  }
  return false
})
const canEdit = computed(() => isAdmin.value && !isPastDate.value)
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

const title = computed(() => {
  if (!props.date || !props.shift) return 'Phân ca làm việc'
  const formattedDate = dayjs(props.date).format('DD/MM/YYYY')
  return `Phân ca làm việc: ${props.shift.tenCaLam} (${formattedDate})`
})

const selectedNhanVienIds = ref<string[]>([])
const moTa = ref('')
const nhanVienOptions = ref<{ label: string; value: string }[]>([])
const isLoadingNhanVien = ref(false)
const isSubmitting = ref(false)

async function fetchActiveNhanVien() {
  isLoadingNhanVien.value = true
  try {
    const res = await getAllNhanVien({ page: 1, size: 1000, status: 0 })
    nhanVienOptions.value = res.items
      .filter((item: any) => item.tenVaiTro && item.tenVaiTro.toLowerCase() === 'nhân viên')
      .map((item: any) => ({
      label: `${item.hoVaTen} (${item.maNhanVien})`,
      value: item.id,
    }))
  } catch (error: any) {
    window.$message.error(error.message || 'Không thể tải danh sách nhân viên')
  } finally {
    isLoadingNhanVien.value = false
  }
}

watch(
  () => props.visible,
  (val) => {
    if (val) {
      selectedNhanVienIds.value = props.assignedEmployees.map((nv) => nv.id)
      moTa.value = props.description || ''
      fetchActiveNhanVien()
    }
  }
)

async function handleSubmit() {
  if (isSubmitting.value || !props.date || !props.shift) return

  isSubmitting.value = true
  try {
    await saveLichLam({
      ngayLamViec: props.date,
      caLamId: props.shift.id,
      nhanVienIds: selectedNhanVienIds.value,
      moTa: moTa.value.trim(),
    })
    window.$message.success('Cập nhật phân ca làm việc thành công!')
    emit('refresh')
    closeModal()
  } catch (error: any) {
    window.$message.error(error.message || 'Lỗi khi cập nhật phân ca')
  } finally {
    isSubmitting.value = false
  }
}
</script>

<template>
  <n-modal
    v-model:show="modalVisible"
    :mask-closable="false"
    preset="card"
    :title="title"
    class="w-650px"
    :segmented="{ content: true, action: true }"
  >
    <n-space vertical size="large">
      <div v-if="shift" class="shift-info-summary">
        <n-tag :color="{ color: shift.maMau, textColor: '#fff' }" bordered="false">
          {{ shift.tenCaLam }}
        </n-tag>
        <span class="ml-3 font-semibold text-gray-600">
          Thời gian: {{ shift.thoiGianBatDau }} - {{ shift.thoiGianKetThuc }}
        </span>
      </div>

      <n-form label-placement="top" size="large">
        <n-form-item label="Nhân viên làm việc">
          <n-select
            v-model:value="selectedNhanVienIds"
            multiple
            filterable
            placeholder="Chọn nhân viên phân ca"
            :options="nhanVienOptions"
            :loading="isLoadingNhanVien"
            :disabled="!canEdit"
            clearable
          />
        </n-form-item>

        <n-form-item label="Mô tả / Ghi chú">
          <n-input
            v-model:value="moTa"
            type="textarea"
            placeholder="Nhập ghi chú hoặc mô tả công việc của ca này..."
            :rows="3"
            :disabled="!canEdit"
            clearable
          />
        </n-form-item>
      </n-form>
    </n-space>

    <template #action>
      <n-space justify="center">
        <n-button @click="closeModal">{{ canEdit ? 'Hủy' : 'Đóng' }}</n-button>
        <n-button v-if="canEdit" class="shift-guard-mutate" color="#A88148" :loading="isSubmitting" @click="handleSubmit">Lưu</n-button>
      </n-space>
    </template>
  </n-modal>
</template>

<style scoped>
.w-650px {
  width: 650px;
}
.shift-info-summary {
  display: flex;
  align-items: center;
  padding: 12px;
  background-color: #f8fafc;
  border-radius: 8px;
  border: 1px solid #e2e8f0;
}
:deep(.n-card-header) {
  font-size: 18px;
  font-weight: 600;
}
:deep(.n-form-item-label) {
  font-size: 16px;
  font-weight: 500;
}
:deep(.n-select),
:deep(.n-input),
:deep(.n-button__content) {
  font-size: 16px;
}
</style>