<script setup lang="ts">
import { ref, watch, nextTick } from 'vue'
import { LocationOutline, CloseOutline } from '@vicons/ionicons5'
import {
  NButton,
  NInput,
  NSelect,
  NIcon,
  NDatePicker,
  NDivider,
  NModal,
  NForm,
  NFormItem,
  NGrid,
  NGi,
  useMessage,
  type FormInst,
  type FormRules,
} from 'naive-ui'

import {addKhachHangBanHang} from '@/service/api/admin/banhang'
import { fetchTinhThanhPho, fetchPhuongXaQuanHuyen } from '@/service/api/admin/khachhang'

/* ─── PROPS & EMITS ──────────────────────────────────────────────────────── */
const props = defineProps<{ show: boolean }>()

const emit = defineEmits<{
  (e: 'update:show', value: boolean): void
  (e: 'created', customer: { id: string; tenKhachHang: string; soDienThoai: string }): void
}>()

/* ─── STATE ──────────────────────────────────────────────────────────────── */
const message = useMessage()
const adding = ref(false)
const showAddress = ref(false)
const formRef = ref<FormInst | null>(null)
const addressFormRef = ref<FormInst | null>(null)

const initForm = () => ({
  hoVaTen: '',
  soDienThoai: '',
  email: '',
  ngaySinh: null as number | null,
  gioiTinh: 'NAM' as string,
})

const initAddressForm = () => ({
  diaChiChiTiet: '',
  maTinhThanh: null as string | null,
  tinhThanh: '',
  maPhuongXa: null as string | null,
  phuongXa: '',

  diaChiMacDinh: true,
})

const form = ref(initForm())
const addressForm = ref(initAddressForm())

/* ─── RULES ──────────────────────────────────────────────────────────────── */
const rulesMain: FormRules = {
  hoVaTen: [
    { required: true, message: 'Vui lòng nhập họ tên', trigger: ['blur', 'input'] },
    {
      validator: (_: unknown, value: string) => {
        if (!value) return true
        const trimmed = value.trim()
        if (!trimmed) return new Error('Họ tên không được để trống')
        if (trimmed.length <= 2) return new Error('Họ tên phải có hơn 2 ký tự')
        if (trimmed.length >= 50) return new Error('Họ tên không được đạt 50 ký tự trở lên')
        if (/[^a-zA-ZÀ-ỹ\s]/.test(trimmed)) return new Error('Họ tên không được chứa số hoặc ký tự đặc biệt')
        return true
      },
      trigger: ['blur', 'input'],
    },
  ],
  soDienThoai: [
    { required: true, message: 'Vui lòng nhập số điện thoại', trigger: ['blur', 'input'] },
    {
      validator: (_: unknown, value: string) => {
        if (!value) return true
        const trimmed = value.trim()
        if (/[^0-9]/.test(trimmed)) return new Error('Số điện thoại chỉ được chứa chữ số')
        if (trimmed.length !== 10) return new Error('Số điện thoại phải đúng 10 chữ số')
        const regexPhone = /^(0[3|5|7|8|9])[0-9]{8}$/
        if (!regexPhone.test(trimmed)) return new Error('Số điện thoại không hợp lệ (phải bắt đầu bằng 03, 05, 07, 08, 09)')
        return true
      },
      trigger: ['blur', 'input'],
    },
  ],
  email: [
    {
      validator: (_: unknown, value: string) => {
        if (!value) return true
        const trimmed = value.trim()
        if (trimmed.length > 100) return new Error('Email không được vượt quá 100 ký tự')
        if (/\s/.test(trimmed)) return new Error('Email không được chứa khoảng trắng')
        const regexEmail = /^[a-zA-Z0-9._%+-]+@gmail\.com$/
        if (!regexEmail.test(trimmed)) return new Error('Email không hợp lệ, phải là địa chỉ @gmail.com')
        return true
      },
      trigger: ['blur', 'input'],
    },
  ],
  ngaySinh: [
    {
      validator: (_: unknown, value: number) => {
        if (!value) return true
        const now = new Date()
        const today = new Date(now.getFullYear(), now.getMonth(), now.getDate()).getTime()
        const birthDate = new Date(value)
        const birthDay = new Date(birthDate.getFullYear(), birthDate.getMonth(), birthDate.getDate()).getTime()
        if (birthDay > today) return new Error('Ngày sinh không được là ngày trong tương lai')
        if (birthDay === today) return new Error('Ngày sinh không được là ngày hôm nay')
        if (value < new Date('1900-01-01').getTime()) return new Error('Ngày sinh không hợp lệ')
        return true
      },
      trigger: ['blur', 'change'],
    },
  ],
}

const rulesAddress: FormRules = {
  maTinhThanh: [
    {
      validator: (_rule, value) => {
        if (!value) return new Error('Vui lòng chọn Tỉnh / Thành phố')
        return true
      },
      trigger: ['blur', 'change'],
    },
  ],
  maPhuongXa: [
    {
      validator: (_rule, value) => {
        if (!value) return new Error('Vui lòng chọn Phường / Xã')
        return true
      },
      trigger: ['blur', 'change'],
    },
  ],
  diaChiChiTiet: [
    { required: true, message: 'Vui lòng nhập địa chỉ chi tiết', trigger: ['blur', 'input'] },
    {
      validator: (_: unknown, value: string) => {
        if (!value) return true
        const trimmed = value.trim()
        if (!trimmed) return new Error('Địa chỉ không được để trống')
        if (trimmed.length <= 2) return new Error('Địa chỉ phải có hơn 2 ký tự')
        if (trimmed.length >= 70) return new Error('Địa chỉ không được vượt quá 70 ký tự')
        const invalidChars = /[#@!$%^&*(){}\[\]<>?|\\=+"'`~;]/
        if (invalidChars.test(trimmed)) return new Error('Địa chỉ không được chứa ký tự đặc biệt')
        return true
      },
      trigger: ['blur', 'input']
    }
  ],
}

/* ─── ĐỊA CHỈ ────────────────────────────────────────────────────────────── */
const listTinhThanh = ref<any[]>([])
const listPhuongXa = ref<any[]>([])
const loadingDiaChi = ref(false)
const disableFutureDate = (ts: number) => ts > Date.now()

async function loadTinhThanh() {
  listTinhThanh.value = await fetchTinhThanhPho()
}

async function handleTinhChange(code: string, option: any) {
  addressForm.value.maTinhThanh = code
  addressForm.value.tinhThanh = option?.name ?? ''
  addressForm.value.maPhuongXa = null
  addressForm.value.phuongXa = ''
  listPhuongXa.value = []
  // Trigger validate lại field maTinhThanh sau khi set
  await nextTick()
  addressFormRef.value?.validate(undefined, (rule) => rule.key === 'maTinhThanh')
  if (!code) return
  loadingDiaChi.value = true
  try {
    listPhuongXa.value = await fetchPhuongXaQuanHuyen(code)
  } finally {
    loadingDiaChi.value = false
  }
}

async function handlePhuongChange(code: string, option: any) {
  addressForm.value.maPhuongXa = code
  addressForm.value.phuongXa = option?.name ?? ''
  // Trigger validate lại field maPhuongXa sau khi set
  await nextTick()
  addressFormRef.value?.validate(undefined, (rule) => rule.key === 'maPhuongXa')
}

/* ─── SUBMIT ─────────────────────────────────────────────────────────────── */
async function handleSubmit() {
  try {
    await formRef.value?.validate()
  } catch {
    return
  }

  if (showAddress.value) {
    try {
      await addressFormRef.value?.validate()
    } catch {
      return
    }
  }

  try {
    adding.value = true
    const payload: any = { ...form.value, tenKhachHang: form.value.hoVaTen }

    if (payload.ngaySinh) {
      const d = new Date(payload.ngaySinh)
      payload.ngaySinh = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
    }

    if (showAddress.value && addressForm.value.maTinhThanh) {
      payload.diaChiRequests = { ...addressForm.value }
    }

    const res = await addKhachHangBanHang(payload)
    message.success('Thêm khách hàng thành công')

    const responseData = res?.data?.data || res?.data || {}
    const newId = typeof responseData === 'string' ? responseData : responseData.id

    emit('created', {
      id: newId,
      tenKhachHang: form.value.hoVaTen,
      soDienThoai: form.value.soDienThoai,
    })

    handleClose()
  } catch (e: any) {
    message.error(
      e?.response?.data?.message || e?.response?.data?.error || e?.message || 'Thêm khách thất bại'
    )
  } finally {
    adding.value = false
  }
}

/* ─── CLOSE ──────────────────────────────────────────────────────────────── */
function handleClose() {
  emit('update:show', false)
  formRef.value?.restoreValidation()
  addressFormRef.value?.restoreValidation()
  form.value = initForm()
  addressForm.value = initAddressForm()
  showAddress.value = false
}

/* ─── WATCH ──────────────────────────────────────────────────────────────── */
watch(
  () => props.show,
  (v) => {
    if (v) loadTinhThanh()
  }
)

watch(showAddress, (v) => {
  if (!v) {
    addressFormRef.value?.restoreValidation()
    addressForm.value = initAddressForm()
    listPhuongXa.value = []
  }
})
</script>

<template>
  <NModal
    :show="show"
    :mask-closable="false"
    preset="card"
    title="Tạo khách hàng mới"
    style="width: 680px; border-radius: 20px; max-height: 90vh; overflow-y: auto"
    closable
    @close="handleClose"
    class="shadow-2xl"
  >
    <!-- Form thông tin chính -->
    <NForm ref="formRef" :model="form" :rules="rulesMain" label-placement="top">
      <NGrid :cols="2" :x-gap="16" :y-gap="4">
        <NGi>
          <NFormItem label="Họ và tên" path="hoVaTen">
            <NInput v-model:value="form.hoVaTen" placeholder="Nguyễn Văn A"  />
          </NFormItem>
        </NGi>

        <NGi>
          <NFormItem label="Ngày sinh" path="ngaySinh">
            <NDatePicker
              v-model:value="form.ngaySinh"
              style="width: 100%"
              type="date"
              format="dd-MM-yyyy"
              value-format="x"
              placeholder="dd-MM-yyyy"
              clearable
              
              :default-calendar-start-time="new Date(2000, 0, 1).getTime()"
              :is-date-disabled="disableFutureDate"
            />
          </NFormItem>
        </NGi>

        <NGi :span="2">
          <NFormItem label="Email" path="email">
            <NInput v-model:value="form.email" placeholder="vi-du@gmail.com"  />
          </NFormItem>
        </NGi>

        <NGi>
          <NFormItem label="Số điện thoại" path="soDienThoai">
            <NInput v-model:value="form.soDienThoai" placeholder="09xxxxxxxx"  />
          </NFormItem>
        </NGi>

        <NGi>
          <NFormItem label="Giới tính" path="gioiTinh">
            <NSelect
              v-model:value="form.gioiTinh"
              
              :options="[
                { label: 'Nam', value: 'NAM' },
                { label: 'Nữ', value: 'NU' },
              ]"
            />
          </NFormItem>
        </NGi>
      </NGrid>
    </NForm>

    <!-- Toggle địa chỉ -->
    <div class="mb-3">
      <button
        type="button"
        @click="showAddress = !showAddress"
        :class="[
          'flex items-center gap-2 px-4 py-2 rounded-xl border text-[13px] font-semibold transition-all',
          showAddress
            ? 'bg-red-50 border-red-200 text-red-600 hover:bg-red-100'
            : 'bg-blue-50 border-blue-200 text-blue-600 hover:bg-blue-100',
        ]"
      >
        <NIcon size="15">
          <CloseOutline v-if="showAddress" />
          <LocationOutline v-else />
        </NIcon>
        {{ showAddress ? 'Bỏ qua địa chỉ' : 'Thêm địa chỉ (tuỳ chọn)' }}
      </button>
    </div>

    <!-- Form địa chỉ -->
    <template v-if="showAddress">
      <NDivider title-placement="left" class="mb-3">
        <span class="text-blue-600 font-bold text-[11px] uppercase tracking-wider"
          >Địa chỉ khách hàng</span
        >
      </NDivider>

      <NForm
        ref="addressFormRef"
        :model="addressForm"
        :rules="showAddress ? rulesAddress : {}"
        label-placement="top"
      >
        <NGrid :cols="2" :x-gap="16" :y-gap="4">
          <NGi>
            <NFormItem label="Tỉnh / Thành phố" path="maTinhThanh">
              <NSelect
                filterable
                placeholder="Chọn Tỉnh / Thành phố"
                
                :options="listTinhThanh"
                label-field="name"
                value-field="code"
                v-model:value="addressForm.maTinhThanh"
                @update:value="handleTinhChange"
                to="body"
              />
            </NFormItem>
          </NGi>

          <NGi>
            <NFormItem label="Phường / Xã / Quận" path="maPhuongXa">
              <NSelect
                filterable
                
                :loading="loadingDiaChi"
                :disabled="!addressForm.maTinhThanh"
                placeholder="Chọn Phường / Xã"
                :options="listPhuongXa"
                label-field="name"
                value-field="code"
                v-model:value="addressForm.maPhuongXa"
                @update:value="handlePhuongChange"
                to="body"
              />
            </NFormItem>
          </NGi>

          <NGi :span="2">
            <NFormItem label="Địa chỉ chi tiết" path="diaChiChiTiet">
              <NInput
                v-model:value="addressForm.diaChiChiTiet"
                placeholder="Số nhà, tên đường..."
                
              />
            </NFormItem>
          </NGi>
        </NGrid>
      </NForm>
    </template>

    <template #action>
      <div class="flex justify-center gap-3">
        <NButton :disabled="adding" @click="handleClose" style="border: 1.5px solid #A88148; color: #A88148; border-radius: 6px; font-weight: 600; padding: 0 20px;">Hủy</NButton>
        <NButton :loading="adding" @click="handleSubmit" style="background-color: #A88148; border: none; color: white; border-radius: 6px; font-weight: 600; padding: 0 20px;">Lưu</NButton>
      </div>
    </template>
  </NModal>
</template>
