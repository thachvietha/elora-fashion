<script setup lang="ts">
import { ref, watch, computed } from 'vue'
import { useMessage, NModal, NInput, NRadioGroup, NRadio, NTag, NButton, NPagination, NSelect, NFormItem, NForm, useDialog, type FormInst, type FormRules } from 'naive-ui'
import { getAllTTChinhSuaKhachHang, addDiaChiBanHang } from '@/service/api/admin/banhang'
import { updateThongTinNguoiNhanHoaDon } from '@/service/api/admin/hoadon'
import type { KhachHangInfoResponse } from '@/service/api/admin/banhang'
import ThemDiaChiBanHang from '../../banhang/modal/ThemDiaChiBanHang.vue'
import { fetchTinhThanhPho, fetchPhuongXaQuanHuyen } from '@/service/api/admin/khachhang'
import { tinhPhiVanChuyen } from '@/service/api/admin/phivanchuyen'

const props = defineProps<{
  show: boolean
  hoaDonId: string | null
  oldPhiVanChuyen: number
  isPaid?: boolean
}>()

const emit = defineEmits<{
  (e: 'update:show', val: boolean): void
  (e: 'saved', form: any): void
}>()

const message = useMessage()
const dialog = useDialog()

const loading = ref(false)
const customerInfo = ref<KhachHangInfoResponse | null>(null)
const showAddAddress = ref(false)

// Dùng form địa chỉ trực tiếp nếu là khách vãng lai hoặc khách hàng không có địa chỉ nào trong DB
const useGuestAddressForm = computed(() => {
  if (!customerInfo.value) return false;
  if (!customerInfo.value.idKhachHang) return true;
  if (!customerInfo.value.diaChiList?.data || customerInfo.value.diaChiList.data.length === 0) return true;
  return false;
})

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

watch(() => guestAddress.value.maTinhThanh, (val, oldVal) => {
  if (val) {
    const tinh = tinhThanhOptions.value.find(t => t.value === val)
    guestAddress.value.tinhThanh = tinh?.label || ''
    if (val !== oldVal) {
      loadPhuongXa(val)
    }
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

const formRef = ref<FormInst | null>(null)
const guestFormRef = ref<FormInst | null>(null)

const rulesMain: FormRules = {
  name: [
    { required: true, message: 'Vui lòng nhập tên người nhận', trigger: ['blur', 'input'] },
    {
      validator: (_: unknown, value: string) => {
        if (!value) return true
        const trimmed = value.trim()
        if (!trimmed) return new Error('Tên người nhận không được để trống')
        if (trimmed.length <= 2) return new Error('Tên người nhận phải có hơn 2 ký tự')
        if (trimmed.length >= 50) return new Error('Tên người nhận không được đạt 50 ký tự trở lên')
        if (/[^a-zA-ZÀ-ỹ\s]/.test(trimmed)) return new Error('Tên người nhận không được chứa số hoặc ký tự đặc biệt')
        return true
      },
      trigger: ['blur', 'input']
    }
  ],
  phone: [
    { required: true, message: 'Vui lòng nhập số điện thoại', trigger: ['blur', 'input'] },
    {
      validator: (_: unknown, value: string) => {
        if (!value) return true
        const trimmed = value.trim()
        if (/[^0-9]/.test(trimmed)) return new Error('Số điện thoại chỉ được chứa chữ số')
        if (trimmed.length !== 10) return new Error('Số điện thoại phải đúng 10 chữ số')
        if (!/^(0[3|5|7|8|9])[0-9]{8}$/.test(trimmed)) return new Error('Số điện thoại không hợp lệ (phải bắt đầu bằng 03, 05, 07, 08, 09)')
        return true
      },
      trigger: ['blur', 'input']
    }
  ],
  email: [
    {
      validator: (_: unknown, value: string) => {
        if (!value) return true
        const trimmed = value.trim()
        if (trimmed.length > 100) return new Error('Email không được vượt quá 100 ký tự')
        if (/\s/.test(trimmed)) return new Error('Email không được chứa khoảng trắng')
        if (!/^[a-zA-Z0-9._%+-]+@gmail\.com$/.test(trimmed)) return new Error('Email không hợp lệ, phải là địa chỉ @gmail.com')
        return true
      },
      trigger: ['blur', 'input']
    }
  ]
}

const rulesGuestAddress: FormRules = {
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
  ]
}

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

      if (useGuestAddressForm.value) {
        await loadTinhThanh();
        if (res.diaChiKhachHang) {
          try {
            const parsed = JSON.parse(res.diaChiKhachHang);
            guestAddress.value.maTinhThanh = parsed.maTinhThanh;
            guestAddress.value.tinhThanh = parsed.tinhThanh;
            guestAddress.value.diaChiChiTiet = parsed.diaChiChiTiet;
            if (parsed.maTinhThanh) {
              await loadPhuongXa(parsed.maTinhThanh);
              guestAddress.value.maPhuongXa = parsed.maPhuongXa;
              guestAddress.value.phuongXa = parsed.phuongXa;
            }
          } catch(e) {
            // Trường hợp không phải JSON (là địa chỉ string cũ)
            const parts = res.diaChiKhachHang.split(',').map((p: string) => p.trim());
            if (parts.length >= 3) {
              const tinhThanhStr = parts[parts.length - 1];
              const phuongXaStr = parts[parts.length - 2];
              const chiTietStr = parts.slice(0, parts.length - 2).join(', ');
              
              const matchedTinh = tinhThanhOptions.value.find(t => t.label.toLowerCase() === tinhThanhStr.toLowerCase());
              if (matchedTinh) {
                guestAddress.value.maTinhThanh = matchedTinh.value;
                guestAddress.value.tinhThanh = matchedTinh.label;
                await loadPhuongXa(matchedTinh.value);
                const matchedXa = phuongXaOptions.value.find(x => x.label.toLowerCase() === phuongXaStr.toLowerCase());
                if (matchedXa) {
                  guestAddress.value.maPhuongXa = matchedXa.value;
                  guestAddress.value.phuongXa = matchedXa.label;
                }
              }
              guestAddress.value.diaChiChiTiet = chiTietStr;
            } else {
              guestAddress.value.diaChiChiTiet = res.diaChiKhachHang;
            }
          }
        }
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

const proceedUpdate = async (payload: any, addressString: string) => {
  try {
    loading.value = true
    await updateThongTinNguoiNhanHoaDon(props.hoaDonId!, payload)
    emit('saved', { ...editRecipientForm.value, addressString })
    emit('update:show', false)
    message.success('Cập nhật thông tin người nhận thành công')
  } catch (error: any) {
    message.error(error.message || 'Lỗi cập nhật thông tin người nhận')
  } finally {
    loading.value = false
  }
}

const handleSave = async () => {
  try {
    await formRef.value?.validate()
  } catch {
    return
  }

  if (!props.hoaDonId) {
    message.error('Không tìm thấy mã hóa đơn')
    return
  }

  let addressForShipping = { tinhThanh: '', phuongXa: '', diaChiChiTiet: '' }
  let payload: any = {}
  let addressString = ''

  if (useGuestAddressForm.value) {
    if (!props.isPaid) {
      try {
        await guestFormRef.value?.validate()
      } catch {
        return
      }
    }
    if (!props.isPaid) {
      addressForShipping = {
        tinhThanh: guestAddress.value.tinhThanh,
        phuongXa: guestAddress.value.phuongXa,
        diaChiChiTiet: guestAddress.value.diaChiChiTiet.trim(),
      }
      const addressJson = JSON.stringify({
        maTinhThanh: guestAddress.value.maTinhThanh,
        ...addressForShipping
      })
      payload = {
        hoVaTenKhachHang: editRecipientForm.value.name,
        soDienThoaiKhachHang: editRecipientForm.value.phone,
        emailKhachHang: editRecipientForm.value.email || '',
        diaChiId: null,
        diaChiKhachHang: addressJson,
        ghiChu: editRecipientForm.value.note
      }
      addressString = `${addressForShipping.diaChiChiTiet}, ${addressForShipping.phuongXa}, ${addressForShipping.tinhThanh}`
    } else {
      payload = {
        hoVaTenKhachHang: editRecipientForm.value.name,
        soDienThoaiKhachHang: editRecipientForm.value.phone,
        emailKhachHang: editRecipientForm.value.email || '',
        diaChiId: null,
        ghiChu: editRecipientForm.value.note
      }
    }
  } else {
    if (!editRecipientForm.value.addressId && !props.isPaid) {
      message.warning('Vui lòng chọn địa chỉ giao hàng')
      return
    }
    const selectedAddress = customerInfo.value?.diaChiList?.data?.find(a => a.id === editRecipientForm.value.addressId)
    if (selectedAddress && !props.isPaid) {
      addressForShipping = {
        tinhThanh: selectedAddress.tinhThanh,
        phuongXa: selectedAddress.phuongXa,
        diaChiChiTiet: selectedAddress.diaChiChiTiet
      }
      addressString = `${selectedAddress.diaChiChiTiet}, ${selectedAddress.phuongXa}, ${selectedAddress.tinhThanh}`
    }
    payload = {
      hoVaTenKhachHang: editRecipientForm.value.name,
      soDienThoaiKhachHang: editRecipientForm.value.phone,
      emailKhachHang: editRecipientForm.value.email || '',
      diaChiId: props.isPaid ? undefined : editRecipientForm.value.addressId,
      ghiChu: editRecipientForm.value.note
    }
  }

  loading.value = true
  let newPhiVanChuyen = props.oldPhiVanChuyen
  if (!props.isPaid) {
    try {
      const feeRes = await tinhPhiVanChuyen({
        address: addressForShipping.diaChiChiTiet,
        district: addressForShipping.phuongXa,
        province: addressForShipping.tinhThanh
      })
      if (feeRes?.data?.fee?.fee !== undefined) {
        newPhiVanChuyen = feeRes.data.fee.fee
      }
    } catch (e: any) {
      console.error('Không thể tính toán phí giao hàng mới:', e)
    }
  }
  loading.value = false

  if (newPhiVanChuyen !== props.oldPhiVanChuyen) {
    const diff = newPhiVanChuyen - props.oldPhiVanChuyen
    const diffStr = Math.abs(diff).toLocaleString('vi-VN') + ' ₫'
    const oldStr = props.oldPhiVanChuyen.toLocaleString('vi-VN') + ' ₫'
    const newStr = newPhiVanChuyen.toLocaleString('vi-VN') + ' ₫'
    const typeStr = diff > 0 ? `Tăng ${diffStr}` : `Giảm ${diffStr}`
    
    dialog.warning({
      title: 'Xác nhận thay đổi phí vận chuyển',
      content: `Phí vận chuyển đã thay đổi từ ${oldStr} thành ${newStr} (${typeStr}). Bạn có chắc chắn muốn cập nhật?`,
      positiveText: 'Xác nhận',
      negativeText: 'Hủy',
      onPositiveClick: () => {
        payload.phiVanChuyen = newPhiVanChuyen
        proceedUpdate(payload, addressString)
      }
    })
  } else {
    payload.phiVanChuyen = newPhiVanChuyen
    proceedUpdate(payload, addressString)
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
    
    <div class="flex flex-col gap-2">
      <n-form ref="formRef" :model="editRecipientForm" :rules="rulesMain">
        <div class="grid grid-cols-2 gap-4">
          <div>
            <div class="mb-1 text-sm text-gray-600">Tên người nhận <span class="text-red-500">*</span></div>
            <n-form-item path="name" :show-label="false">
              <n-input v-model:value="editRecipientForm.name" placeholder="Nhập tên người nhận" :disabled="loading" />
            </n-form-item>
          </div>
          <div>
            <div class="mb-1 text-sm text-gray-600">Số điện thoại <span class="text-red-500">*</span></div>
            <n-form-item path="phone" :show-label="false">
              <n-input v-model:value="editRecipientForm.phone" placeholder="Nhập số điện thoại" :disabled="loading" />
            </n-form-item>
          </div>
        </div>
        <div>
          <div class="mb-1 text-sm text-gray-600">Email (Tùy chọn)</div>
          <n-form-item path="email" :show-label="false">
            <n-input v-model:value="editRecipientForm.email" placeholder="Nhập email" :disabled="loading" />
          </n-form-item>
        </div>

        <div>
          <div class="mb-1 text-sm text-gray-600">Ghi chú đơn hàng</div>
          <n-form-item path="note" :show-label="false">
            <n-input 
              v-model:value="editRecipientForm.note" 
              type="textarea" 
              placeholder="Nhập ghi chú đơn hàng..." 
              :maxlength="220" 
              :disabled="loading" 
            />
          </n-form-item>
        </div>
      </n-form>

      <div class="border border-gray-100 bg-gray-50/30 rounded-lg p-4 mt-2 relative min-h-[100px]">
        <div v-if="loading" class="absolute inset-0 bg-white/50 z-10 flex items-center justify-center">
          <div class="animate-spin w-6 h-6 border-2 border-[#A88148] border-t-transparent rounded-full"></div>
        </div>

        <div v-if="isPaid" class="absolute inset-0 bg-white/60 z-[5] flex items-center justify-center rounded-lg backdrop-blur-[1px]">
          <div class="bg-yellow-50 text-yellow-800 text-sm px-4 py-2 border border-yellow-200 rounded-md shadow-sm font-medium flex items-center gap-2">
            <icon-park-outline-info /> Không thể thay đổi địa chỉ giao hàng.
          </div>
        </div>
        
        <div class="flex justify-between items-center mb-3">
          <div class="font-bold text-sm">Giao đến địa chỉ:</div>
          <n-button v-if="!useGuestAddressForm" size="small" type="primary" dashed @click="showAddAddress = true" color="#A88148" :disabled="isPaid">Thêm địa chỉ mới</n-button>
        </div>

        <!-- Khách vãng lai: nhập địa chỉ trực tiếp -->
        <div v-if="useGuestAddressForm" class="flex flex-col gap-1">
          <n-form ref="guestFormRef" :model="guestAddress" :rules="rulesGuestAddress">
            <div class="grid grid-cols-2 gap-3">
              <div>
                <div class="mb-1 text-xs text-gray-500">Tỉnh / Thành phố <span class="text-red-500">*</span></div>
                <n-form-item path="maTinhThanh" :show-label="false">
                  <n-select
                    v-model:value="guestAddress.maTinhThanh"
                    :options="tinhThanhOptions"
                    :loading="loadingTinh"
                    filterable
                    placeholder="Chọn tỉnh / thành phố"
                    :disabled="loading"
                  />
                </n-form-item>
              </div>
              <div>
                <div class="mb-1 text-xs text-gray-500">Phường / Xã <span class="text-red-500">*</span></div>
                <n-form-item path="maPhuongXa" :show-label="false">
                  <n-select
                    v-model:value="guestAddress.maPhuongXa"
                    :options="phuongXaOptions"
                    :loading="loadingPhuong"
                    filterable
                    placeholder="Chọn phường / xã"
                    :disabled="!guestAddress.maTinhThanh || loading"
                  />
                </n-form-item>
              </div>
            </div>
            <div>
              <div class="mb-1 text-xs text-gray-500">Địa chỉ chi tiết <span class="text-red-500">*</span></div>
              <n-form-item path="diaChiChiTiet" :show-label="false">
                <n-input
                  v-model:value="guestAddress.diaChiChiTiet"
                  placeholder="Số nhà, ngõ, đường..."
                  :disabled="loading"
                />
              </n-form-item>
            </div>
          </n-form>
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
