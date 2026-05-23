<template>
  <div>
    <h2 class="text-[22px] font-bold text-gray-900 mb-8 tracking-tight">Thông tin cá nhân</h2>

    <div class="grid grid-cols-2 gap-x-12 gap-y-8 max-w-[800px]">
      <!-- Họ và tên -->
      <div class="flex flex-col gap-2.5">
        <label
          class="text-[13px] font-semibold text-gray-700 flex items-center gap-2 uppercase tracking-wide"
        >
          <n-icon size="16" class="text-gray-400"><PersonOutline /></n-icon>
          Họ và tên
        </label>
        <n-input
          v-model:value="form.name"
          placeholder=""
          size="large"
          class="bg-gray-50 hover:bg-gray-100 focus:bg-white rounded-lg transition-colors border-none"
          style="--n-height: 44px"
        />
      </div>

      <!-- Email -->
      <div class="flex flex-col gap-2.5">
        <label
          class="text-[13px] font-semibold text-gray-700 flex items-center gap-2 uppercase tracking-wide"
        >
          <n-icon size="16" class="text-gray-400"><MailOutline /></n-icon>
          Email
        </label>
        <n-input
          v-model:value="form.email"
          placeholder=""
          size="large"
          class="bg-gray-50 rounded-lg border-none"
          disabled
          style="--n-height: 44px"
        />
      </div>

      <!-- Số điện thoại -->
      <div class="flex flex-col gap-2.5">
        <label
          class="text-[13px] font-semibold text-gray-700 flex items-center gap-2 uppercase tracking-wide"
        >
          <n-icon size="16" class="text-gray-400"><CallOutline /></n-icon>
          Số điện thoại
        </label>
        <n-input
          v-model:value="form.phone"
          placeholder=""
          size="large"
          class="bg-gray-50 hover:bg-gray-100 focus:bg-white rounded-lg transition-colors border-none"
          style="--n-height: 44px"
        />
      </div>

      <!-- Ngày sinh -->
      <div class="flex flex-col gap-2.5">
        <label
          class="text-[13px] font-semibold text-gray-700 flex items-center gap-2 uppercase tracking-wide"
        >
          <n-icon size="16" class="text-gray-400"><CalendarOutline /></n-icon>
          Ngày sinh
        </label>
        <n-date-picker
          v-model:value="form.dob"
          type="date"
          placeholder="dd/mm/yyyy"
          size="large"
          class="bg-gray-50 hover:bg-gray-100 focus:bg-white rounded-lg transition-colors border-none"
          clearable
          style="--n-height: 44px"
        />
      </div>

      <!-- Địa chỉ -->
      <div class="flex flex-col gap-2.5 col-span-2">
        <label
          class="text-[13px] font-semibold text-gray-700 flex items-center gap-2 uppercase tracking-wide"
        >
          <n-icon size="16" class="text-gray-400"><LocationOutline /></n-icon>
          Địa chỉ
        </label>
        <n-input
          v-model:value="form.address"
          placeholder=""
          size="large"
          class="bg-gray-50 hover:bg-gray-100 focus:bg-white rounded-lg transition-colors border-none"
          style="--n-height: 44px"
        />
      </div>
    </div>

    <div class="mt-10 flex gap-4 items-center">
      <n-button
        type="primary"
        color="#1E2A44"
        size="large"
        class="px-8 font-semibold rounded-xl"
        style="height: 44px"
        @click="handleUpdateProfile"
      >
        Cập nhật thông tin
      </n-button>
      <n-button
        v-if="showChangePassword"
        type="default"
        size="large"
        class="px-8 font-semibold rounded-xl"
        style="height: 44px"
        @click="openChangePassword"
      >
        Đổi mật khẩu
      </n-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'

// Naive UI may not export a DatePickerValue type depending on version.
// Define a local union that covers common value shapes (single date, timestamp, string, or numeric tuple).
type DatePickerValue = Date | string | number | [number, number]
import {
  PersonOutline,
  MailOutline,
  CallOutline,
  CalendarOutline,
  LocationOutline,
} from '@vicons/ionicons5'
import {
  getProfileCustomer,
  updateProfileCustomer,
  changePasswordCustomer,
} from '@/api/customerAuth.api'
import { useMessage } from 'naive-ui'

const message = useMessage()
interface ProfileForm {
  name: string
  email: string
  phone: string
  dob: DatePickerValue | null
  address: string
}

const form = ref<ProfileForm>({
  name: '',
  email: '',
  phone: '',
  dob: null,
  address: '',
})
const provider = ref('local')
const showChangePassword = ref(true)

// Lấy thông tin profile
const fetchProfile = async () => {
  try {
    const res = await getProfileCustomer()
    if (res.data?.success && res.data.data) {
      const data = res.data.data
      form.value.name = data.hoVaTen
      form.value.email = data.email
      form.value.phone = data.soDienThoai
      form.value.dob = data.ngaySinh ? new Date(data.ngaySinh) : null
      form.value.address = data.diaChi
      provider.value = data.provider || 'local'
      showChangePassword.value = provider.value === 'local'
    }
  } catch (e) {
    message.error('Không lấy được thông tin cá nhân')
  }
}

onMounted(fetchProfile)

// Cập nhật thông tin
const handleUpdateProfile = async () => {
  try {
    // Normalize dob: if the date-picker returns a tuple/array, take the first element.
    const rawDob = Array.isArray(form.value.dob) ? form.value.dob[0] : form.value.dob
    const payload = {
      hoVaTen: form.value.name,
      soDienThoai: form.value.phone,
      ngaySinh: rawDob ? new Date(rawDob).toISOString().slice(0, 10) : '',
      diaChi: form.value.address,
    }
    const res = await updateProfileCustomer(payload)
    if (res.data?.success) {
      message.success('Cập nhật thành công!')
      fetchProfile()
    } else {
      message.error(res.data?.message || 'Cập nhật thất bại!')
    }
  } catch (e) {
    message.error('Cập nhật thất bại!')
  }
}

// Đổi mật khẩu (gọi dialog ngoài, ở đây chỉ emit)
const openChangePassword = () => {
  // Bạn có thể mở dialog đổi mật khẩu ở đây
  message.info('Mở dialog đổi mật khẩu (cần implement ngoài)')
}
</script>

<style scoped>
:deep(.n-input) {
  --n-border: 1px solid transparent !important;
  --n-border-hover: 1px solid #C8A46A !important;
  --n-border-focus: 1px solid #C8A46A !important;
  --n-box-shadow-focus: 0 0 0 2px rgba(200, 164, 106, 0.2) !important;
  border-radius: 8px !important;
}

:deep(.n-date-picker) {
  --n-border: 1px solid transparent !important;
  --n-border-hover: 1px solid #C8A46A !important;
  --n-border-focus: 1px solid #C8A46A !important;
  --n-box-shadow-focus: 0 0 0 2px rgba(200, 164, 106, 0.2) !important;
  border-radius: 8px !important;
  width: 100%;
}
</style>
