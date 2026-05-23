<script setup lang="ts">
import { ref, watch, onMounted, computed } from 'vue'
import { fetchTinhThanhPho, fetchPhuongXaQuanHuyen } from '@/service/api/admin/khachhang'
import type { DataTableColumns, FormInst, FormRules } from 'naive-ui'

const formDiaChiRef = ref<FormInst | null>(null)
interface CustomerAddress {
  id: string
  diaChiChiTiet: string
  diaChiMacDinh: boolean
  maTinhThanh: string | null
  tinhThanh: string
  maPhuongXa: string | null
  phuongXa: string
}

const props = defineProps<{
  show: boolean
  modelValue: CustomerAddress | null
  isEdit: boolean
}>()

const emit = defineEmits(['update:show', 'save', 'ready'])

const formModel = ref<CustomerAddress>({
  id: '',
  diaChiChiTiet: '',
  diaChiMacDinh: false,
  maTinhThanh: null, // ❌ null → ✅ undefined
  tinhThanh: '',
  maPhuongXa: null, // ❌ null → ✅ undefined
  phuongXa: '',
})

const tinhThanhPhoOptions = ref<any[]>([])
const phuongOptions = ref<any[]>([])
const ready = ref(false)

onMounted(loadTinhThanhPho)

// ✅ Mới
async function loadTinhThanhPho() {
  const res = await fetchTinhThanhPho()
  tinhThanhPhoOptions.value = res.map((p: any) => ({
    label: p.name, // API v2 trả về đầy đủ rồi
    value: String(p.code), // ✅ p.code
  }))
}

async function loadPhuong(maTinh: string) {
  const res = await fetchPhuongXaQuanHuyen(maTinh)
  phuongOptions.value = res.map((p: any) => ({
    label: p.name, // ✅ p.name
    value: String(p.code), // ✅ p.code
  }))
}

watch(
  () => props.modelValue,
  async (v) => {
    if (!v) return

    ready.value = false

    formModel.value = {
      id: v.id,
      diaChiChiTiet: v.diaChiChiTiet,
      diaChiMacDinh: v.diaChiMacDinh,
      maTinhThanh: v.maTinhThanh,
      tinhThanh: v.tinhThanh,
      maPhuongXa: null,
      phuongXa: '',
    }

    if (v.maTinhThanh) {
      await loadPhuong(String(v.maTinhThanh))
    }

    formModel.value.maPhuongXa = String(v.maPhuongXa)

    ready.value = true

    // 🔥 báo cho cha biết: xong rồi
    emit('ready')
  },
  { immediate: true }
)

watch(
  () => formModel.value.maTinhThanh,
  async (newTinh, oldTinh) => {
    if (!newTinh) return

    // nếu user đổi tỉnh khác tỉnh ban đầu → reset phường
    if (oldTinh && newTinh !== oldTinh) {
      formModel.value.maPhuongXa = null
    }

    await loadPhuong(String(newTinh))
  }
)
watch(
  () => props.show,
  async (val) => {
    if (val && !props.isEdit) {
      formModel.value.maTinhThanh = null
      formModel.value.maPhuongXa = null
      phuongOptions.value = []
    }
  }
)

function close() {
  emit('update:show', false)
}

async function save() {
  try {
    await formDiaChiRef.value?.validate()
  } catch (err) {
    return // 🔥 nếu validate fail thì dừng
  }

  const tinh = tinhThanhPhoOptions.value.find((t) => t.value === formModel.value.maTinhThanh)

  const phuong = phuongOptions.value.find((p) => p.value === formModel.value.maPhuongXa)

  emit('save', {
    ...formModel.value,
    tinhThanh: tinh?.label || '',
    phuongXa: phuong?.label || '',
  })
}

const showProxy = computed({
  get: () => props.show,
  set: (v) => emit('update:show', v),
})
const rulesDiaChi: FormRules = {
  maTinhThanh: [
    {
      required: true,
      message: 'Vui lòng chọn tỉnh/thành',
      trigger: 'change',
    },
  ],
  maPhuongXa: [
    {
      required: true,
      message: 'Vui lòng chọn phường/xã',
      trigger: 'change',
    },
  ],
  diaChiChiTiet: [
    {
      required: true,
      message: 'Vui lòng nhập địa chỉ chi tiết',
      trigger: ['blur', 'input'],
    },
    {
      validator: (_: unknown, value: string) => {
        if (!value) return true
        const invalidChars = /[#@!$%^&*(){}\[\]<>?|\\=+"'`~;]/
        if (invalidChars.test(value)) {
          return new Error('Địa chỉ không được chứa ký tự đặc biệt')
        }
        if (value.trim().length <= 2) {
          return new Error('Địa chỉ phải có hơn 2 ký tự')
        }
        if (value.trim().length >= 70) {
          return new Error('Địa chỉ không được vượt quá 70 ký tự')
        }
        return true
      },
      trigger: ['blur', 'input'],
    },
  ],
}
</script>

<template>
  <n-modal v-model:show="showProxy" preset="card" style="width: 650px">
    <template #header>
      {{ isEdit ? 'Cập nhật địa chỉ' : 'Thêm địa chỉ' }}
    </template>

    <n-form
      v-if="ready"
      ref="formDiaChiRef"
      :model="formModel"
      :rules="rulesDiaChi"
      label-placement="top"
    >
      <n-grid :cols="2" :x-gap="16" :y-gap="12">
        <n-gi>
          <n-form-item label="Tỉnh / Thành phố" path="maTinhThanh">
            <n-select
              v-model:value="formModel.maTinhThanh"
              :options="tinhThanhPhoOptions"
              filterable
              placeholder="Chọn hoặc tìm kiếm Tỉnh / Thành phố"
            />
          </n-form-item>
        </n-gi>

        <n-gi>
          <n-form-item label="Phường / Xã" path="maPhuongXa">
            <n-select
              v-model:value="formModel.maPhuongXa"
              :options="phuongOptions"
              placeholder="Chọn hoặc tìm kiếm Phường / Xã"
              :disabled="!formModel.maTinhThanh"
              filterable
            />
          </n-form-item>
        </n-gi>

        <n-gi :span="2">
          <n-form-item label="Địa chỉ chi tiết" path="diaChiChiTiet">
            <n-input
              v-model:value="formModel.diaChiChiTiet"
              placeholder="Nhập địa chỉ chi tiết, VD: Số nhà , ngõ ,... "
            />
          </n-form-item>
        </n-gi>

        <n-gi :span="2">
          <n-switch v-model:value="formModel.diaChiMacDinh" />
          Đặt làm mặc định
        </n-gi>
      </n-grid>
    </n-form>

    <div v-else style="text-align: center; padding: 40px">Đang tải địa chỉ...</div>

    <template #footer>
      <n-space justify="center">
        <n-button @click="close">Hủy</n-button>
        <n-button type="primary" @click="save">
          {{ isEdit ? 'Cập nhật' : 'Lưu' }}
        </n-button>
      </n-space>
    </template>
  </n-modal>
</template>
