<script setup lang="ts">
import { ref, watch } from 'vue'
import { useMessage, NModal, NInput, NRadioGroup, NRadio, NTag, NButton, NPagination } from 'naive-ui'
import { getAllTTChinhSuaKhachHang, addDiaChiBanHang, updateThongTinNguoiNhan } from '@/service/api/admin/banhang'
import type { KhachHangInfoResponse } from '@/service/api/admin/banhang'
import ThemDiaChiBanHang from './ThemDiaChiBanHang.vue'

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
const totalPages = ref(1) // Placeholder do API hiện chưa trả về phân trang tổng

const fetchThongTin = async () => {
  if (!props.hoaDonId) return
  try {
    loading.value = true
    const res = await getAllTTChinhSuaKhachHang(props.hoaDonId, { page: page.value, size: size.value })
    customerInfo.value = res
    
    // Gán dữ liệu form
    if (res) {
      editRecipientForm.value.name = res.hoVaTenKhachHang || ''
      editRecipientForm.value.phone = res.soDienThoaiKhachHang || ''
      editRecipientForm.value.email = res.emailKhachHang || ''
      editRecipientForm.value.note = res.ghiChu || ''
      
      // Auto-select địa chỉ mặc định
      if (!editRecipientForm.value.addressId && res.diaChiList?.data) {
        const defaultAddr = res.diaChiList.data.find(a => a.diaChiMacDinh)
        if (defaultAddr) {
          editRecipientForm.value.addressId = defaultAddr.id
        }
      }
      
      // Cập nhật phân trang
      if (res.diaChiList?.totalPages) {
        totalPages.value = res.diaChiList.totalPages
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
  if (!editRecipientForm.value.addressId) {
    message.warning('Vui lòng chọn địa chỉ giao hàng')
    return
  }
  if (!props.hoaDonId) {
    message.error('Không tìm thấy mã hóa đơn')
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
          <n-button v-if="customerInfo?.idKhachHang" size="small" type="primary" dashed @click="showAddAddress = true" color="#A88148">Thêm địa chỉ mới</n-button>
        </div>
        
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
