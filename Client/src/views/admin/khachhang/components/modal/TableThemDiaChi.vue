<script setup lang="ts">
import { h, onMounted, reactive, ref, watch, computed } from 'vue'
import { LocalTwo, AddThree } from '@icon-park/vue-next'
import { Star, StarOutline } from '@vicons/ionicons5'
import { NIcon, NTag } from 'naive-ui'

import type { DataTableColumns, FormInst, FormRules } from 'naive-ui'
import { useBoolean } from '@/hooks'
import {
  addKhachHang,
  fetchTinhThanhPho,
  fetchPhuongXaQuanHuyen,
  getAllDiaChiCustomers,
  addDiaChiKhachHang,
  DiaChiResponse,
  updateDiaChiKhachHang,
  changeStatusDiaChiKhachHang,
  updateKhachHang,
  getDetailCustomers,
  LichSuKhachHangResponse,
  getAllLichSuCustomers,
  uploadImage,
} from '@/service/api/admin/khachhang'

// ========== INTERFACE ==========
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

// ========== PROPS & EMITS ==========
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

// ========== STATE ==========
const { bool: loading, setTrue: startLoading, setFalse: endLoading } = useBoolean(false)
const tinhThanhPhoOptions = ref<any[]>([])
const phuongOptions = ref<any[]>([])
const addressList = ref<CustomerAddress[]>([])
const totalItems = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

// ========== FORM ==========
const formDiaChiRef = ref<FormInst | null>(null)
// ✅ Mới
async function loadTinhThanhPho() {
  const res = await fetchTinhThanhPho()
  tinhThanhPhoOptions.value = res.map((p: any) => ({
    label: p.name, // ✅
    value: String(p.code), // ✅
  }))
}

async function loadPhuong(maTinh: string) {
  const res = await fetchPhuongXaQuanHuyen(maTinh)
  phuongOptions.value = res.map((p: any) => ({
    label: p.name, // ✅
    value: String(p.code), // ✅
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

// ========== WATCH MỞ MODAL ==========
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

    if (oldTinh && newTinh !== oldTinh) {
      formModel.maPhuongXa = null
    }

    await loadPhuong(String(newTinh))
  }
)
// ========== COLUMNS ==========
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
    render: (row) =>
      h('div', { style: 'display:flex;align-items:center;gap:6px;' }, [
        h(LocalTwo, { theme: 'filled', size: 16, fill: '#1BB664' }),
        h('span', `${row.diaChiChiTiet}, ${row.phuongXa}, ${row.tinhThanh}`),
      ]),
  },
  {
    title: 'Mặc định',
    key: 'diaChiMacDinh',
    align: 'center',
    width: 85,
    render: (row) =>
      h(
        NIcon,
        { size: 20, color: row.diaChiMacDinh ? '#f5b301' : '#ccc' },
        { default: () => h(row.diaChiMacDinh ? Star : StarOutline) }
      ),
  },
  {
    title: 'Trạng thái',
    key: 'trangThai',
    align: 'center',
    width: 110,
    render: (row: any) => {
      const map: Record<string, { label: string; type: 'success' | 'error' }> = {
        '0': { label: 'Hoạt động', type: 'success' },
        '1': { label: 'Ngưng', type: 'error' },
      }
      const s = map[String(row.trangThai)] || { label: '-', type: 'success' }
      return h(NTag, { type: s.type, size: 'small' }, { default: () => s.label })
    },
  },
]

// ========== FETCH ĐỊA CHỈ ==========
async function fetchDiaChiCustomers(page = 1) {
  startLoading()
  try {
    const params: any = { page, size: pageSize.value }
    const res = await getDetailCustomers(props.customerId, params)

    addressList.value = res.diaChiList?.content || []
    totalItems.value = res.diaChiList?.totalElements || 0
    currentPage.value = (res.diaChiList?.number || 0) + 1
    pageSize.value = res.diaChiList?.size || 10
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

// ========== SAVE ==========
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
    })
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

// ========== HELPERS ==========
function removeVietnamese(str: string) {
  return str
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .toLowerCase()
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
    style="width: 1100px; max-width: 98vw"
    :bordered="false"
    :closable="true"
    :mask-closable="false"
    content-style="padding: 0;"
  >
    <!-- ===== HEADER ===== -->
    <template #header>
      <div style="display: flex; align-items: center; gap: 10px">
        <n-icon size="20" color="#e53e3e">
          <LocalTwo theme="filled" />
        </n-icon>
        <div>
          <div style="font-size: 20px; font-weight: 700">Sổ địa chỉ khách hàng</div>
          <div style="font-size: 16px; color: #94a3b8; margin-top: 2px">
            <span v-if="customerName">{{ customerName }}</span>
            <span v-if="customerName && customerSdt"> - </span>
            <span v-if="customerSdt">{{ customerSdt }}</span>
            <span v-if="!customerName && !customerSdt">Thêm nhanh địa chỉ mới</span>
          </div>
        </div>
      </div>
    </template>

    <!-- ===== BODY: 2 CỘT ===== -->
    <div style="display: grid; grid-template-columns: 55% 45%; min-height: 460px">
      <!-- ===== CỘT TRÁI: Bảng danh sách ===== -->
      <div style="border-right: 2px solid #e5e7eb; padding: 24px; background: #fafafa">
        <div
          style="
            font-size: 17px;
            font-weight: 700;
            color: #374151;
            display: flex;
            align-items: center;
            gap: 8px;
            padding-bottom: 12px;
            margin-bottom: 16px;
            border-bottom: 1px solid #e5e7eb;
          "
        >
          <n-icon size="16" color="#1BB664">
            <LocalTwo theme="multi-color" />
          </n-icon>
          Danh sách địa chỉ hiện có
        </div>

        <div
          v-if="addressList.length === 0"
          style="text-align: center; padding: 48px 20px; color: #cbd5e1"
        >
          <n-icon size="44" style="display: block; margin: 0 auto 10px">
            <LocalTwo theme="outline" />
          </n-icon>
          <div style="font-size: 13px">Chưa có địa chỉ nào</div>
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

        <n-pagination
          v-model:page="currentPage"
          style="margin-top: 10px"
          :page-count="Math.ceil(totalItems / pageSize)"
          :page-size="pageSize"
          show-size-picker
          :page-sizes="[10, 20, 30, 50]"
          @update:page="changePage"
          @update:page-size="
            (size: number) => {
              pageSize = size
              fetchDiaChiCustomers(1)
            }
          "
        >
          <template #prefix>Tổng {{ totalItems }} địa chỉ</template>
        </n-pagination>
      </div>

      <!-- ===== CỘT PHẢI: Form thêm nhanh ===== -->
      <div style="padding: 24px; background: #fff; display: flex; flex-direction: column">
        <div
          style="
            font-size: 17px;
            font-weight: 700;
            color: #374151;
            display: flex;
            align-items: center;
            gap: 8px;
            padding-bottom: 12px;
            margin-bottom: 16px;
            border-bottom: 1px solid #e5e7eb;
          "
        >
          <n-icon size="16">
            <AddThree />
          </n-icon>
          Thêm nhanh địa chỉ
        </div>

        <!-- FORM -->
        <div style="flex: 1; overflow-y: auto">
          <n-form ref="formDiaChiRef" :model="formModel" :rules="rulesDiaChi" label-placement="top">
            <n-grid :cols="2" :x-gap="16" :y-gap="12">
              <n-gi>
                <n-form-item label="Tỉnh / Thành phố" path="maTinhThanh">
                  <n-select
                    v-model:value="formModel.maTinhThanh"
                    :options="tinhThanhPhoOptions"
                    filterable
                    :filter="filterVN"
                    placeholder="Chọn hoặc tìm kiếm Tỉnh / Thành phố"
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
                    placeholder="Chọn hoặc tìm kiếm Phường / Xã"
                  />
                </n-form-item>
              </n-gi>

              <n-gi :span="2">
                <n-form-item label="Địa chỉ chi tiết" path="diaChiChiTiet">
                  <n-input
                    v-model:value="formModel.diaChiChiTiet"
                    placeholder="Nhập địa chỉ chi tiết, VD: Số nhà, ngõ, ..."
                  />
                </n-form-item>
              </n-gi>

              <n-gi :span="2">
                <div style="display: flex; align-items: center; gap: 8px">
                  <n-switch v-model:value="formModel.diaChiMacDinh" size="small" />
                  <span style="font-size: 13px; color: #374151">Đặt làm địa chỉ mặc định</span>
                </div>
              </n-gi>
            </n-grid>
          </n-form>
        </div>

        <!-- FOOTER BUTTONS -->
        <div
          style="
            display: flex;
            justify-content: flex-end;
            gap: 8px;
            margin-top: 16px;
            padding-top: 14px;
            border-top: 1px solid #f1f5f9;
          "
        >
          <n-button size="small" @click="close">Hủy</n-button>
          <n-button size="small" type="primary" :loading="loading" @click="save">
            Thêm nhanh
          </n-button>
        </div>
      </div>
    </div>
  </n-modal>
</template>

<style scoped>
:deep(.n-select .n-base-selection) {
  font-size: 13px;
}

:deep(.n-data-table-th) {
  background: #f8fafc !important;
  font-weight: 600;
}
</style>
