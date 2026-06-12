<script setup lang="ts">
import { h, onMounted, reactive, ref, watch } from 'vue'
import { LocalTwo, AddThree } from '@icon-park/vue-next'
import { Star, StarOutline } from '@vicons/ionicons5'
import { NIcon, NTag, NButton, NSelect, NPagination, NTooltip, NPopconfirm } from 'naive-ui'
import type { DataTableColumns, FormInst, FormRules } from 'naive-ui'
import { useBoolean } from '@/hooks'
import {
  fetchTinhThanhPho,
  fetchPhuongXaQuanHuyen,
  addDiaChiKhachHang,
  setDiaChiMacDinh,
  getDetailCustomers,
} from '@/service/api/admin/khachhang'
import type { DiaChiResponse } from '@/service/api/admin/khachhang'

interface CustomerAddress {
  id?: string
  diaChiChiTiet?: string
  diaChiMacDinh?: boolean
  maTinhThanh?: string | null
  tinhThanh?: string
  maPhuongXa?: string | null
  phuongXa?: string
  khachHangId?: string
  trangThai?: number
}

const props = defineProps<{
  show: boolean
  customerId?: string
  customerName?: string
  customerSdt?: string
}>()

const emit = defineEmits<{
  (e: 'update:show', val: boolean): void
  (e: 'refresh'): void
}>()

const { bool: loading, setTrue: startLoading, setFalse: endLoading } = useBoolean(false)
const tinhThanhPhoOptions = ref<any[]>([])
const phuongOptions = ref<any[]>([])
const addressList = ref<CustomerAddress[]>([])
const totalItems = ref(0)
const currentPage = ref(1)
const pageSize = ref(5)


const settingDefaultId = ref<string | null>(null)

const formDiaChiRef = ref<FormInst | null>(null)

async function loadTinhThanhPho() {
  const res = await fetchTinhThanhPho()
  tinhThanhPhoOptions.value = res.map((p: any) => ({
    label: p.name,
    value: String(p.code),
  }))
}

async function loadPhuong(maTinh: string) {
  const res = await fetchPhuongXaQuanHuyen(maTinh)
  phuongOptions.value = res.map((p: any) => ({
    label: p.name,
    value: String(p.code),
  }))
}

const defaultFormModel = () => ({
  diaChiChiTiet: '',
  diaChiMacDinh: false,
  maTinhThanh: null as string | null,
  maPhuongXa: null as string | null,
})

const formModel = reactive(defaultFormModel())
const phuongLoading = ref(false)

const rulesDiaChi: FormRules = {
  maTinhThanh: [{ required: true, message: 'Vui lòng chọn tỉnh/thành', trigger: 'change' }],
  maPhuongXa: [{ required: true, message: 'Vui lòng chọn phường/xã', trigger: 'change' }],
  diaChiChiTiet: [
    { required: true, message: 'Vui lòng nhập địa chỉ chi tiết', trigger: ['blur', 'input'] },
    {
      validator: (_: unknown, value: string) => {
        if (!value) return true
        const invalidChars = /[#@!$%^&*(){}\[\]<>?|\\=+"'`~;]/
        if (invalidChars.test(value)) return new Error('Địa chỉ không được chứa ký tự đặc biệt')
        if (value.trim().length <= 2) return new Error('Địa chỉ phải có hơn 2 ký tự')
        if (value.trim().length >= 70) return new Error('Địa chỉ không được vượt quá 70 ký tự')
        return true
      },
      trigger: ['blur', 'input'],
    },
  ],
}

watch(
  () => props.show,
  (val) => {
    if (val) {
      Object.assign(formModel, defaultFormModel())
      phuongOptions.value = []
      fetchDiaChiCustomers(1)
    }
  }
)

watch(
  () => formModel.maTinhThanh,
  async (newTinh, oldTinh) => {
    if (!newTinh) return
    if (oldTinh && newTinh !== oldTinh) formModel.maPhuongXa = null
    await loadPhuong(String(newTinh))
  }
)


async function handleSetMacDinh(row: CustomerAddress) {
  async function handleSetMacDinh(row: CustomerAddress) {
  if (row.diaChiMacDinh) return
  if (!row.id) return


  if (row.trangThai === 1) {
    window.$message.warning('Không thể đặt mặc định vì địa chỉ này đang ngưng hoạt động')
    return
  }

  settingDefaultId.value = row.id
  try {
    await setDiaChiMacDinh(row.id)
    window.$message.success('Đặt địa chỉ mặc định thành công')
    await fetchDiaChiCustomers(currentPage.value)
  } catch {
    window.$message.error('Đặt địa chỉ mặc định thất bại')
  } finally {
    settingDefaultId.value = null
  }
}
  if (row.diaChiMacDinh) return
  if (!row.id) return
  settingDefaultId.value = row.id
  try {
    await setDiaChiMacDinh(row.id)
    window.$message.success('Đặt địa chỉ mặc định thành công')
    await fetchDiaChiCustomers(currentPage.value)
  } catch {
    window.$message.error('Đặt địa chỉ mặc định thất bại')
  } finally {
    settingDefaultId.value = null
  }
}

const addressColumns: DataTableColumns<CustomerAddress> = [
  {
    title: 'STT',
    key: 'stt',
    align: 'center',
    width: 50,
    render: (_, i) => i + 1,
  },
  {
    title: 'Địa chỉ',
    key: 'fullAddress',
    align: 'left',
    render: (row) => `${row.diaChiChiTiet}, ${row.phuongXa}, ${row.tinhThanh}`,
  },
  {
    title: 'Mặc định',
    key: 'diaChiMacDinh',
    align: 'center',
    width: 90,
    render: (row) => {
      const isMacDinh = row.diaChiMacDinh
      const isLoading = settingDefaultId.value === row.id
      const isInactive = row.trangThai === 1

      if (isMacDinh) {
        return h(
          NTooltip,
          {
            trigger: 'hover',
            themeOverrides: { color: '#A88148', textColor: '#fff' },
          },
          {
            default: () => 'Địa chỉ mặc định hiện tại',
            trigger: () =>
              h(NIcon, { size: 22, color: '#f5b301', style: { filter: 'drop-shadow(0 0 3px #f5b30188)' } }, { default: () => h(Star) }),
          }
        )
      }

      if (isInactive) {
        return h(
          NTooltip,
          {
            trigger: 'hover',
            themeOverrides: { color: '#A88148', textColor: '#fff' },
          },
          {
            default: () => 'Địa chỉ ngưng hoạt động, không thể đặt mặc định',
            trigger: () =>
              h(NIcon, { size: 22, color: '#e5e7eb', style: { cursor: 'not-allowed' } }, { default: () => h(StarOutline) }),
          }
        )
      }

      return h(
        NPopconfirm,
        {
          positiveText: 'Xác nhận',
          negativeText: 'Hủy',
          positiveButtonProps: {
            style: 'background-color:#A88148;color:#fff;border:none;',
          },
          negativeButtonProps: {
            style: 'border:1.5px solid #A88148;color:#A88148;background:#fff;',
          },
          onPositiveClick: async () => {
            await handleSetMacDinh(row)
          },
        },
        {
          default: () => 'Đặt địa chỉ này làm mặc định?',
          trigger: () =>
            h(
              NTooltip,
              {
                trigger: 'hover',
                themeOverrides: { color: '#A88148', textColor: '#fff' },
              },
              {
                default: () => 'Nhấn để đặt làm mặc định',
                trigger: () =>
                  h(
                    'div',
                    {
                      style: {
                        display: 'inline-flex',
                        alignItems: 'center',
                        justifyContent: 'center',
                        cursor: 'pointer',
                        opacity: isLoading ? '0.4' : '1',
                        transition: 'opacity 0.2s, transform 0.15s',
                        transform: isLoading ? 'scale(0.85)' : 'scale(1)',
                        pointerEvents: isLoading ? 'none' : 'auto',
                      },
                    },
                    [h(NIcon, { size: 22, color: '#d1d5db' }, { default: () => h(StarOutline) })]
                  ),
              }
            ),
        }
      )
    },
  },
  {
    title: 'Trạng thái',
    key: 'trangThai',
    align: 'center',
    width: 110,
    render: (row: any) => {
      const map: Record<string, { label: string; type: 'success' | 'error' }> = {
        '0': { label: 'Hoạt động', type: 'success' },
        '1': { label: 'Ngưng hoạt động', type: 'error' },
      }
      const s = map[String(row.trangThai)] || { label: '-', type: 'success' }
      return h(NTag, { type: s.type, size: 'medium', round: true }, { default: () => s.label })
    },
  },
]

async function fetchDiaChiCustomers(page = 1) {
  startLoading()
  try {
    const params: any = { page, size: pageSize.value }
    const res = await getDetailCustomers(props.customerId!, params)
    addressList.value = res.diaChiList?.content || []
    totalItems.value = res.diaChiList?.totalElements || 0
    currentPage.value = (res.diaChiList?.number || 0) + 1
    pageSize.value = res.diaChiList?.size || 5
  } catch {
    window.$message.error('Không thể tải danh sách địa chỉ')
    addressList.value = []
  } finally {
    endLoading()
  }
}

function changePage(page: number) {
  currentPage.value = page
  fetchDiaChiCustomers(page)
}

async function save() {
  try {
    await formDiaChiRef.value?.validate()
  } catch {
    return
  }
  try {
    const tinh = tinhThanhPhoOptions.value.find((t) => t.value === formModel.maTinhThanh)
    const phuong = phuongOptions.value.find((p) => p.value === formModel.maPhuongXa)
    await addDiaChiKhachHang({
      ...formModel,
      tinhThanh: tinh?.label || '',
      phuongXa: phuong?.label || '',
      khachHangId: props.customerId,
    } as any)
    window.$message.success('Thêm địa chỉ thành công')
    await fetchDiaChiCustomers(1)
    Object.assign(formModel, defaultFormModel())
    phuongOptions.value = []
  } catch {
    window.$message.error('Thêm địa chỉ thất bại')
  }
}

function close() {
  emit('update:show', false)
  emit('refresh')
}

function removeVietnamese(str: string) {
  return str.normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase()
}
function filterVN(pattern: string, option: any) {
  return removeVietnamese(option.label).includes(removeVietnamese(pattern))
}

onMounted(() => {
  loadTinhThanhPho()
})
</script>

<template>
  <n-modal
    :show="show"
    @update:show="close"
    preset="card"
    style="width:1100px;max-width:98vw;"
    :bordered="false"
    :closable="true"
    :mask-closable="false"
    content-style="padding:0;"
  >
    <template #header>
      <div style="display:flex;align-items:center;gap:10px;">

        <div>
          <div style="font-size:18px;font-weight:700;">Địa chỉ khách hàng</div>
          <div style="font-size:14px;color:#94a3b8;margin-top:2px;">
            <span v-if="customerName">{{ customerName }}</span>
            <span v-if="customerName && customerSdt"> - </span>
            <span v-if="customerSdt">{{ customerSdt }}</span>
            <span v-if="!customerName && !customerSdt">Thêm nhanh địa chỉ mới</span>
          </div>
        </div>
      </div>
    </template>

    <!-- Body 2 cột -->
    <div class="address-grid" style="display:grid;grid-template-columns:55% 45%;min-height:460px;">
      <!-- Cột trái: Bảng danh sách -->
      <div class="address-left-col" style="border-right:2px solid #e5e7eb;padding:24px;background:#fafafa;">
        <div style="font-size:15px;font-weight:700;color:#374151;display:flex;align-items:center;gap:8px;padding-bottom:12px;margin-bottom:16px;border-bottom:1px solid #e5e7eb;">
          Danh sách địa chỉ hiện có
          <span style="font-size:12px;font-weight:400;color:#94a3b8;margin-left:4px;">
            — Nhấn ☆ để đặt làm mặc định
          </span>
        </div>

        <div v-if="addressList.length === 0" style="text-align:center;padding:48px 20px;color:#cbd5e1;">
          <div style="font-size:13px;">Chưa có địa chỉ nào</div>
        </div>

        <n-data-table
          v-else
          :columns="addressColumns"
          :data="addressList"
          :loading="loading"
          size="small"
          :bordered="true"
          striped
        />

        <!-- Phân trang 3 cột -->
        <div class="flex items-center justify-between w-full" style="margin-top:12px;">
          <span style="font-size:13px;color:#6b7280;">Tổng {{ totalItems }} địa chỉ</span>
          <NPagination
            v-model:page="currentPage"
            :page-count="Math.ceil(totalItems / pageSize)"
            :page-size="pageSize"
            :page-slot="7"
            :show-size-picker="false"
            @update:page="changePage"
          />
          <NSelect
            v-model:value="pageSize"
            :options="[
              { label: '5 / trang', value: 5 },
              { label: '10 / trang', value: 10 },
              { label: '20 / trang', value: 20 },
              { label: '50 / trang', value: 50 },
            ]"
            size="small"
            style="width:110px;"
            @update:value="(size: number) => { pageSize = size; fetchDiaChiCustomers(1) }"
          />
        </div>
      </div>


      <div class="shift-guard-mutate" style="padding:24px;background:#fff;display:flex;flex-direction:column;">
        <div style="font-size:15px;font-weight:700;color:#374151;display:flex;align-items:center;gap:8px;padding-bottom:12px;margin-bottom:16px;border-bottom:1px solid #e5e7eb;">
          <n-icon size="16"><AddThree /></n-icon>
          Thêm nhanh địa chỉ
        </div>

        <div style="flex:1;overflow-y:auto;">
          <n-form ref="formDiaChiRef" :model="formModel" :rules="rulesDiaChi" label-placement="top">
            <n-grid :cols="2" :x-gap="16" :y-gap="12">
              <n-gi>
                <n-form-item label="Tỉnh / Thành phố" path="maTinhThanh">
                  <n-select
                    v-model:value="formModel.maTinhThanh"
                    :options="tinhThanhPhoOptions"
                    filterable
                    :filter="filterVN"
                    placeholder="Chọn tỉnh / thành phố"
                  />
                </n-form-item>
              </n-gi>
              <n-gi>
                <n-form-item label="Phường / Xã" path="maPhuongXa">
                  <n-select
                    v-model:value="formModel.maPhuongXa"
                    :options="phuongOptions"
                    filterable
                    :filter="filterVN"
                    :loading="phuongLoading"
                    :disabled="!formModel.maTinhThanh"
                    placeholder="Chọn phường / xã"
                  />
                </n-form-item>
              </n-gi>
              <n-gi :span="2">
                <n-form-item label="Địa chỉ chi tiết" path="diaChiChiTiet">
                  <n-input v-model:value="formModel.diaChiChiTiet" placeholder="Nhập số nhà, ngõ, ..." />
                </n-form-item>
              </n-gi>
              <n-gi :span="2">
                <div style="display:flex;align-items:center;gap:8px;">
                  <n-switch v-model:value="formModel.diaChiMacDinh" size="small"
                  :rail-style="({ checked }) => checked ? { backgroundColor: '#A88148' } : {}" />
                  <span style="font-size:13px;color:#374151;">Đặt làm địa chỉ mặc định</span>
                </div>
              </n-gi>
            </n-grid>
          </n-form>
        </div>

        <!-- Footer nút -->
        <div style="display:flex;justify-content:flex-end;gap:8px;margin-top:16px;padding-top:14px;border-top:1px solid #f1f5f9;">
          <NButton size="small" style="border:1px solid #A88148;color:#A88148;background:#fff;" @click="close">
            Hủy
          </NButton>
          <NButton size="small" style="background-color:#A88148;color:#fff;border:none;" :loading="loading" @click="save">
            Thêm nhanh
          </NButton>
        </div>
      </div>
    </div>
  </n-modal>
</template>

<style scoped>
:deep(.n-data-table-th) {
  background: #f8fafc !important;
  font-weight: 600;
  font-size: 13px;
}
:deep(.n-data-table-td) {
  font-size: 13px;
}
:deep(.n-select .n-base-selection) {
  font-size: 13px;
}
</style>

<style>
/* Khi không có ca làm, ẩn form thêm nhanh và chỉ hiện 1 cột */
body.is-read-only .address-grid {
  grid-template-columns: 1fr !important;
}
body.is-read-only .address-left-col {
  border-right: none !important;
}
</style>
