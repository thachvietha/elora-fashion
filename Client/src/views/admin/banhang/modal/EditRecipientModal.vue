<script setup lang="ts">
import { ref, watch, computed } from 'vue'
import { useMessage, NModal, NInput, NRadioGroup, NRadio, NTag, NButton, NPagination, NSelect, NFormItem, NForm } from 'naive-ui'
import { getAllTTChinhSuaKhachHang, addDiaChiBanHang, updateThongTinNguoiNhan } from '@/service/api/admin/banhang'
import type { KhachHangInfoResponse } from '@/service/api/admin/banhang'
import ThemDiaChiBanHang from './ThemDiaChiBanHang.vue'
import { fetchTinhThanhPho, fetchPhuongXaQuanHuyen } from '@/service/api/admin/khachhang'

const props = defineProps<{
  show: boolean
  hoaDonId: string | null
}>()

const emit = defineEmits<{
  (e: 'update:show', val: boolean): void
  (e: 'saved', form: any): void
}>()

const message = useMessage()

const loading = ref(false)
const customerInfo = ref<KhachHangInfoResponse | null>(null)
const showAddAddress = ref(false)

// Kiểm tra có phải khách vãng lai (không có idKhachHang)
const isGuestCustomer = computed(() => !customerInfo.value?.idKhachHang)

// --- Dữ liệu tỉnh/xã cho khách vãng lai ---
const tinhThanhOptions = ref<{ label: string; value: string }[]>([])
const phuongXaOptions = ref<{ label: string; value: string }[]>([])
const loadingTinh = ref(false)
const loadingPhuong = ref(false)

const guestAddress = ref({
  maTinhThanh: null as string | null,
  tinhThanh: '',
  maPhuongXa: null as string | null,
  phuongXa: '',
  diaChiChiTiet: '',
})

async function loadTinhThanh() {
  if (tinhThanhOptions.value.length > 0) return
  loadingTinh.value = true
  try {
    const res = await fetchTinhThanhPho()
    tinhThanhOptions.value = res.map((p: any) => ({ label: p.name, value: String(p.code) }))
  } catch (e) {
    console.error(e)
  } finally {
    loadingTinh.value = false
  }
}

async function loadPhuongXa(maTinh: string) {
  loadingPhuong.value = true
  phuongXaOptions.value = []
  guestAddress.value.maPhuongXa = null
  try {
    const res = await fetchPhuongXaQuanHuyen(maTinh)
    phuongXaOptions.value = res.map((p: any) => ({ label: p.name, value: String(p.code) }))
  } catch (e) {
    console.error(e)
  } finally {
    loadingPhuong.value = false
  }
}

watch(() => guestAddress.value.maTinhThanh, (val) => {
  if (val) {
    const tinh = tinhThanhOptions.value.find(t => t.value === val)
    guestAddress.value.tinhThanh = tinh?.label || ''
    loadPhuongXa(val)
  }
})

watch(() => guestAddress.value.maPhuongXa, (val) => {
  if (val) {
    const xa = phuongXaOptions.value.find(p => p.value === val)
    guestAddress.value.phuongXa = xa?.label || ''
  }
})

// --- Form chỉnh sửa chung ---
const handleAddAddressSave = async (addressData: any) => {
  const khachHangId = (customerInfo.value as any)?.idKhachHang || (customerInfo.value as any)?.khachHangId;
  if (!khachHangId) {
    message.error('Không tìm thấy thông tin khách hàng')
    return
  }
  try {
    const payload = {
      diaChiChiTiet: addressData.diaChiChiTiet,
      maTinhThanh: addressData.maTinhThanh,
      tinhThanh: addressData.tinhThanh,
      maPhuongXa: addressData.maPhuongXa,
      phuongXa: addressData.phuongXa
    }
    await addDiaChiBanHang(khachHangId, payload)
    message.success('Thêm địa chỉ thành công')
    showAddAddress.value = false
    editRecipientForm.value.addressId = null
    fetchThongTin()
  } catch (error: any) {
    message.error(error.message || 'Thêm địa chỉ thất bại')
  }
}

const editRecipientForm = ref({
  name: '',
  phone: '',
  email: '',
  addressId: null as string | null,
  note: ''
})

const page = ref(1)
const size = ref(3)
const totalPages = ref(1)

const fetchThongTin = async () => {
  if (!props.hoaDonId) return
  try {
    loading.value = true
    const res = await getAllTTChinhSuaKhachHang(props.hoaDonId, { page: page.value, size: size.value })
    customerInfo.value = res
    
    if (res) {
      editRecipientForm.value.name = res.hoVaTenKhachHang || ''
      editRecipientForm.value.phone = res.soDienThoaiKhachHang || ''
      editRecipientForm.value.email = res.emailKhachHang || ''
      editRecipientForm.value.note = res.ghiChu || ''
      
      if (!editRecipientForm.value.addressId && res.diaChiList?.data) {
        const defaultAddr = res.diaChiList.data.find(a => a.diaChiMacDinh)
        if (defaultAddr) {
          editRecipientForm.value.addressId = defaultAddr.id
        }
      }
      
      if (res.diaChiList?.totalPages) {
        totalPages.value = res.diaChiList.totalPages
      }

      // Nếu là khách vãng lai, load danh sách tỉnh/thành
      if (!res.idKhachHang) {
        loadTinhThanh()
      }
    }
  } catch (error: any) {
    message.error(error.message || 'Lỗi khi lấy thông tin người nhận')
  } finally {
    loading.value = false
  }
}

watch(() => props.show, (newVal) => {
  if (newVal) {
    page.value = 1
    editRecipientForm.value.addressId = null
    // Reset địa chỉ khách vãng lai
    guestAddress.value = {
      maTinhThanh: null,
      tinhThanh: '',
      maPhuongXa: null,
      phuongXa: '',
      diaChiChiTiet: '',
    }
    phuongXaOptions.value = []
    fetchThongTin()
  }
})

watch([page, size], () => {
  fetchThongTin()
})

const handleSave = async () => {
  if (!editRecipientForm.value.name || !editRecipientForm.value.phone) {
    message.warning('Vui lòng nhập tên và số điện thoại')
    return
  }
  if (!props.hoaDonId) {
    message.error('Không tìm thấy mã hóa đơn')
    return
  }

  // Trường hợp khách vãng lai: kiểm tra địa chỉ JSON
  if (isGuestCustomer.value) {
    if (!guestAddress.value.maTinhThanh) {
      message.warning('Vui lòng chọn tỉnh/thành phố')
      return
    }
    if (!guestAddress.value.maPhuongXa) {
      message.warning('Vui lòng chọn phường/xã')
      return
    }
    if (!guestAddress.value.diaChiChiTiet.trim()) {
      message.warning('Vui lòng nhập địa chỉ chi tiết')
      return
    }
    try {
      loading.value = true
      const addressJson = JSON.stringify({
        maTinhThanh: guestAddress.value.maTinhThanh,
        tinhThanh: guestAddress.value.tinhThanh,
        maPhuongXa: guestAddress.value.maPhuongXa,
        phuongXa: guestAddress.value.phuongXa,
        diaChiChiTiet: guestAddress.value.diaChiChiTiet.trim(),
      })
      const payload = {
        hoVaTenKhachHang: editRecipientForm.value.name,
        soDienThoaiKhachHang: editRecipientForm.value.phone,
        emailKhachHang: editRecipientForm.value.email || '',
        diaChiId: null as any,
        diaChiKhachHang: addressJson,
        ghiChu: editRecipientForm.value.note
      }
      await updateThongTinNguoiNhan(props.hoaDonId, payload)
      const addressString = `${guestAddress.value.diaChiChiTiet}, ${guestAddress.value.phuongXa}, ${guestAddress.value.tinhThanh}`
      emit('saved', { ...editRecipientForm.value, addressString })
      emit('update:show', false)
      message.success('Cập nhật thông tin người nhận thành công')
    } catch (error: any) {
      message.error(error.message || 'Lỗi cập nhật thông tin người nhận')
    } finally {
      loading.value = false
    }
    return
  }

  // Trường hợp khách có tài khoản: yêu cầu chọn địa chỉ
  if (!editRecipientForm.value.addressId) {
    message.warning('Vui lòng chọn địa chỉ giao hàng')
    return
  }
  try {
    loading.value = true
    const payload = {
      hoVaTenKhachHang: editRecipientForm.value.name,
      soDienThoaiKhachHang: editRecipientForm.value.phone,
      emailKhachHang: editRecipientForm.value.email || '',
      diaChiId: editRecipientForm.value.addressId,
      ghiChu: editRecipientForm.value.note
    }
    await updateThongTinNguoiNhan(props.hoaDonId, payload)
    const selectedAddress = customerInfo.value?.diaChiList?.data?.find(a => a.id === editRecipientForm.value.addressId)
    const addressString = selectedAddress 
      ? `${selectedAddress.diaChiChiTiet}, ${selectedAddress.phuongXa}, ${selectedAddress.tinhThanh}`
      : ''
    
    emit('saved', { ...editRecipientForm.value, addressString })
    emit('update:show', false)
    message.success('Cập nhật thông tin người nhận thành công')
  } catch (error: any) {
    message.error(error.message || 'Lỗi cập nhật thông tin người nhận')
  } finally {
    loading.value = false
  }
}

const handleCancel = () => {
  emit('update:show', false)
}
</script>

<template>
  <n-modal 
    :show="show" 
    @update:show="(v) => emit('update:show', v)" 
    preset="card" 
    style="width: 600px; border-radius: 8px;"
  >
    <template #header>
      <div class="flex items-center gap-2">
        <div class="w-6 h-6 rounded-full bg-[#A88148] text-white flex items-center justify-center font-bold text-sm">i</div>
        <span class="font-bold text-lg">Thông tin người nhận</span>
      </div>
    </template>
    
    <div class="flex flex-col gap-4">
      <div class="grid grid-cols-2 gap-4">
        <div>
          <div class="mb-1 text-sm text-gray-600">Tên người nhận <span class="text-red-500">*</span></div>
          <n-input v-model:value="editRecipientForm.name" placeholder="Nhập tên người nhận" :disabled="loading" />
        </div>
        <div>
          <div class="mb-1 text-sm text-gray-600">Số điện thoại <span class="text-red-500">*</span></div>
          <n-input v-model:value="editRecipientForm.phone" placeholder="Nhập số điện thoại" :disabled="loading" />
        </div>
      </div>
      <div>
        <div class="mb-1 text-sm text-gray-600">Email (Tùy chọn)</div>
        <n-input v-model:value="editRecipientForm.email" placeholder="Nhập email" :disabled="loading" />
      </div>

      <div>
        <div class="mb-1 text-sm text-gray-600">Ghi chú đơn hàng</div>
        <n-input 
          v-model:value="editRecipientForm.note" 
          type="textarea" 
          placeholder="Nhập ghi chú đơn hàng..." 
          :maxlength="220" 
          :disabled="loading" 
        />
      </div>

      <div class="border border-gray-100 bg-gray-50/30 rounded-lg p-4 mt-2 relative min-h-[100px]">
        <div v-if="loading" class="absolute inset-0 bg-white/50 z-10 flex items-center justify-center">
          <div class="animate-spin w-6 h-6 border-2 border-[#A88148] border-t-transparent rounded-full"></div>
        </div>
        
        <div class="flex justify-between items-center mb-3">
          <div class="font-bold text-sm">Giao đến địa chỉ:</div>
          <n-button v-if="!isGuestCustomer" size="small" type="primary" dashed @click="showAddAddress = true" color="#A88148">Thêm địa chỉ mới</n-button>
        </div>

        <!-- Khách vãng lai: nhập địa chỉ trực tiếp -->
        <div v-if="isGuestCustomer" class="flex flex-col gap-3">
          <div class="grid grid-cols-2 gap-3">
            <div>
              <div class="mb-1 text-xs text-gray-500">Tỉnh / Thành phố <span class="text-red-500">*</span></div>
              <n-select
                v-model:value="guestAddress.maTinhThanh"
                :options="tinhThanhOptions"
                :loading="loadingTinh"
                filterable
                placeholder="Chọn tỉnh / thành phố"
                :disabled="loading"
              />
            </div>
            <div>
              <div class="mb-1 text-xs text-gray-500">Phường / Xã <span class="text-red-500">*</span></div>
              <n-select
                v-model:value="guestAddress.maPhuongXa"
                :options="phuongXaOptions"
                :loading="loadingPhuong"
                filterable
                placeholder="Chọn phường / xã"
                :disabled="!guestAddress.maTinhThanh || loading"
              />
            </div>
          </div>
          <div>
            <div class="mb-1 text-xs text-gray-500">Địa chỉ chi tiết <span class="text-red-500">*</span></div>
            <n-input
              v-model:value="guestAddress.diaChiChiTiet"
              placeholder="Số nhà, ngõ, đường..."
              :disabled="loading"
            />
          </div>
        </div>

        <!-- Khách có tài khoản: chọn địa chỉ đã lưu -->
        <template v-else>
          <div v-if="!customerInfo?.diaChiList?.data || customerInfo.diaChiList.data.length === 0" class="text-gray-500 text-sm italic mb-2">
            Chưa có địa chỉ nào được lưu
          </div>
          <n-radio-group v-else v-model:value="editRecipientForm.addressId" name="addressGroup" class="flex flex-col gap-4 w-full">
            <n-radio v-for="addr in customerInfo.diaChiList.data" :key="addr.id" :value="addr.id" class="w-full">
              <div class="flex flex-col ml-1 w-full">
                <span class="font-semibold" :class="editRecipientForm.addressId === addr.id ? 'text-[#A88148]' : 'text-gray-700'">
                  {{ addr.diaChiChiTiet }}, {{ addr.phuongXa }}, {{ addr.tinhThanh }} 
                </span>
                <span class="text-xs mt-0.5 mb-1.5" :class="editRecipientForm.addressId === addr.id ? 'text-[#A88148] opacity-80' : 'text-gray-500'">
                  <n-tag v-if="addr.diaChiMacDinh" size="small" type="success" :bordered="false" style="color: white; background-color: #A88148; font-size: 11px;">Mặc định</n-tag>
                </span>
              </div>
            </n-radio>
          </n-radio-group>
          
          <div v-if="customerInfo?.diaChiList?.data && customerInfo.diaChiList.data.length > 0" class="mt-4 flex items-center justify-between w-full px-1">
            <span class="text-sm text-gray-500">Tổng {{ customerInfo?.diaChiList?.totalElements || 0 }} địa chỉ</span>
            <n-pagination 
              v-model:page="page" 
              :page-count="totalPages" 
              :page-size="size" 
              :page-slot="5"
              size="small" 
              :show-size-picker="false" 
            />
            <n-select
              v-model:value="size"
              :options="[
                { label: '3 / trang', value: 3 },
                { label: '5 / trang', value: 5 },
                { label: '10 / trang', value: 10 }
              ]"
              size="small"
              class="w-[120px]"
            />
          </div>
        </template>
      </div>

    </div>

    <template #action>
      <div class="flex justify-center gap-3 w-full border-t border-gray-100 pt-3">
        <n-button @click="handleCancel">Hủy</n-button>
        <n-button color="#A88148" style="font-weight: 600;" @click="handleSave" :loading="loading">Lưu </n-button>
      </div>
    </template>
  </n-modal>
  
  <ThemDiaChiBanHang
    v-model:show="showAddAddress"
    :model-value="null"
    :is-edit="false"
    @save="handleAddAddressSave"
  />
</template>
