<script setup lang="ts">
import { h, onMounted, reactive, ref, watch, computed } from 'vue'
import type { DataTableColumns, FormInst } from 'naive-ui'
import { useBoolean } from '@/hooks'
import {
  NAvatar, NSwitch, NButton, NInput, NInputNumber, NPopconfirm,
  NSelect, NSpace, NTag, NTooltip, NIcon, NCard, NForm,
  NFormItemGi, NGrid, NGi, NRadio, NRadioGroup, NDatePicker, NPagination,
} from 'naive-ui'
import PageSave from './components/page/PageSave.vue'
import {
  changeStatusKhachHang, addKhachHang, updateKhachHang, getAllCustomers,
  exportKhachHang, importKhachHang, downloadTemplateKhachHang,
  addDiaChiKhachHang, updateDiaChiKhachHang, changeStatusDiaChiKhachHang, getDetailCustomers,
} from '@/service/api/admin/khachhang'
import type { KhachHangResponse } from '@/service/api/admin/khachhang'
import dayjs from 'dayjs'
import { useRouter } from 'vue-router'
import {
  EmailBlock, PhoneCall, LocalTwo, EditTwo, ViewGridCard,
  PreviewOpen, Excel, Upload, Download, Local,
} from '@icon-park/vue-next'
import { LocateOutline } from '@vicons/ionicons5'
import TableThemDiaChi from './components/modal/TableThemDiaChi.vue'

const { bool: loading, setTrue: startLoading, setFalse: endLoading } = useBoolean(false)
const { bool: visible, setTrue: openModal, setFalse: closeModal } = useBoolean(false)
const route = useRoute()
const modalType = ref<'add' | 'edit'>('add')
const modalData = ref<{ id: string } | null>(null)
const router = useRouter()
const initialModel = { hoVaTenSdtEmail: '', gioiTinh: null, status: null, ngaySinh: null }
const modalRef = ref()
const showAddressModal = ref(false)
const selectedCustomer = ref<KhachHangResponse | null>(null)
const addressModalList = ref<any[]>([])
const addressModalLoading = ref(false)
const tinhThanhPhoOptions = ref<{ label: string; value: string }[]>([])
const importing = ref(false)
const exporting = ref(false)
const downloadingTemplate = ref(false)
const fileInput = ref<HTMLInputElement | null>(null)
const model = reactive({ ...initialModel })
const formRef = ref<FormInst | null>(null)
const statusOptions = [
  { label: 'Hoạt động', value: 0 },
  { label: 'Ngưng hoạt động', value: 1 },
]
const id = route.params.id as string | undefined
const isEdit = computed(() => !!id)
const gioiTinhToOptions = [
  { label: 'Nam', value: 'NAM' },
  { label: 'Nữ', value: 'NU' },
]
const listData = ref<KhachHangResponse[]>([])
const totalItems = ref(0)
const currentPage = ref(1)
const pageSize = ref(5)
const errorMessage = ref('')
const totalItemsDiaChi = ref(0)
const currentPageDiaChi = ref(1)
const pageSizeDiaChi = ref(10)

async function fetchCustomers(page = 1) {
  startLoading()
  errorMessage.value = ''
  try {
    const params: any = { page, size: pageSize.value }
    if (model.hoVaTenSdtEmail) params.hoVaTenSdtEmail = model.hoVaTenSdtEmail
    if (model.status !== null) params.status = model.status
    if (model.gioiTinh !== null) params.gioiTinh = model.gioiTinh
    if (model.ngaySinh) params.ngaySinh = dayjs(model.ngaySinh).format('YYYY-MM-DD')
    const res = await getAllCustomers(params)
    if (res.items.length === 0 && page === 1)
      errorMessage.value = 'Không có khách hàng phù hợp với tiêu chí lọc'
    listData.value = res.items
    totalItems.value = res.totalItems
    currentPage.value = res.currentPage
  } catch (error: any) {
    errorMessage.value = error.message || 'Không thể tải danh sách khách hàng'
    window.$message.error(errorMessage.value)
    listData.value = []
  } finally {
    endLoading()
  }
}

watch(model, () => { fetchCustomers(1) }, { deep: true })

function handleEditTable(row: KhachHangResponse) { router.push(`/tai-khoan/khach-hang/update/${row.id}`) }
function handleAddTable() { router.push('/tai-khoan/khach-hang/save') }

async function handleChangeStatusCustomer(id: string) {
  try {
    const res = await changeStatusKhachHang(id)
    window.$message.success(res?.message || 'Thay đổi trạng thái khách hàng thành công!')
    fetchCustomers(currentPage.value)
  } catch (error: any) {
    window.$message.error(error.message || 'Đã xảy ra lỗi!')
  } finally { window.$loadingBar.finish() }
}

function handleResetSearch() {
  Object.assign(model, { ...initialModel, ngaySinhRange: null })
  fetchCustomers(1)
}
function changePage(page: number) { fetchCustomers(page) }
const handleViewDetail = (row: KhachHangResponse) => { router.push(`/tai-khoan/khach-hang/${row.id}`) }

async function handleXemDiaChi(row: KhachHangResponse) {
  selectedCustomer.value = row
  addressModalList.value = []
  showAddressModal.value = true
  try {
    const res = await getDetailCustomers(row.id)
    addressModalList.value = res.diaChiList?.content || []
    totalItemsDiaChi.value = res.diaChiList?.totalElements || 0
    currentPageDiaChi.value = (res.diaChiList?.number || 0) + 1
    pageSizeDiaChi.value = res.diaChiList?.size || 10
  } catch { window.$message.error('Không thể tải danh sách địa chỉ') }
}

const btnStyle = 'background:#f5ecd9;padding:6px 10px;border:none;border-radius:8px;'
const tipOv = { color: '#A88148', textColor: '#fff' }

const columns: DataTableColumns<KhachHangResponse> = [
  {
    title: 'STT', width: 45, align: 'center', key: 'orderNumber',
    render: (row) => row.orderNumber,
  },
  {
    title: 'Ảnh', align: 'center', key: 'anh', width: 65,
    render: (row) =>
      row.anhKhachHang
        ? h(NAvatar, { size: 42, round: true, src: row.anhKhachHang })
        : h(NAvatar, { size: 42, round: true }, { default: () => row.hoVaTen?.charAt(0) || '?' }),
  },
  {
    title: 'Mã KH', align: 'center', key: 'maKhachHang', width: 70,
    render: (row) => h('span', { style: 'white-space:nowrap;' }, row.maKhachHang || '-'),
  },
  {
    title: 'Họ và tên', align: 'center', key: 'hoVaTen', width: 140,
    // Không ellipsis — tên dài tự wrap
    render: (row) => h('span', { class: 'cell-wrap-text' }, row.hoVaTen || '-'),
  },
  {
    title: 'Giới tính', align: 'center', key: 'gioiTinh', width: 70,
    render: (row) => h('span', { style: 'white-space:nowrap;' },
      row.gioiTinh === 'NAM' ? 'Nam' : row.gioiTinh === 'NU' ? 'Nữ' : 'Khác'),
  },
  {
    title: 'Ngày sinh', align: 'center', key: 'ngaySinh', width: 95,
    render: (row) => h('span', { style: 'white-space:nowrap;' },
      row.ngaySinh ? dayjs(row.ngaySinh).format('DD-MM-YYYY') : '-'),
  },
  {
    title: 'Liên hệ', key: 'contact', align: 'center', width: 180,
    render: (row) => {
      const makeItem = (icon: any, text: string, color: string) =>
        h('div', { style: 'display:flex;align-items:center;gap:4px;white-space:nowrap;' }, [
          h(icon, { size: 14, theme: 'filled', fill: color }),
          h('span', { style: 'font-size:13px;' }, text),
        ])
      const items: any[] = []
      if (row.soDienThoai) items.push(makeItem(PhoneCall, row.soDienThoai, '#d03050'))
      if (row.email) items.push(makeItem(EmailBlock, row.email, '#2080f0'))
      return items.length
        ? h('div', { style: 'display:flex;flex-direction:column;gap:3px;align-items:flex-start;' }, items)
        : '-'
    },
  },
  {
    title: 'Địa chỉ', align: 'center', key: 'diaChi', width: 210,
    render: (row) => {
      const text = [row.diaChiChiTiet, row.phuongXa, row.tinhThanh].filter(Boolean).join(', ')
      return h('span', { class: 'cell-wrap-text' }, text || '-')
    },
  },
  {

    title: 'Trạng thái', align: 'center', key: 'status', width: 80, fixed: 'right',
    render: (row) => {
      const map: Record<string, { label: string; type: 'success' | 'error' }> = {
        '0': { label: 'Hoạt động', type: 'success' },
        '1': { label: 'Ngưng HĐ', type: 'error' },
      }
      const s = map[String(row.trangThai)] || { label: '-', type: 'info' as any }
      return h(NTag, { type: s.type, size: 'medium' ,round: true}, { default: () => s.label })
    },
  },
  {
    title: 'Thao tác', align: 'center', width: 175, fixed: 'right', key: 'actions',
    render: (row: KhachHangResponse) =>
      h('div', { style: 'display:flex;align-items:center;justify-content:center;gap:10px;flex-wrap:nowrap;' }, [

        h(NTooltip, { trigger: 'hover', themeOverrides: tipOv }, {
          default: () => 'Xem chi tiết',
          trigger: () => h(NButton, { size: 'medium', style: btnStyle,
            onClick: (e: MouseEvent) => { e.stopPropagation(); handleViewDetail(row) },
          }, () => h(PreviewOpen, { theme: 'outline', size: 18, fill: '#A88148' })),
        }),

        h(NTooltip, { trigger: 'hover', themeOverrides: tipOv }, {
          default: () => 'Xem địa chỉ',
          trigger: () => h(NButton, { size: 'medium', style: btnStyle,
            onClick: (e: MouseEvent) => { e.stopPropagation(); handleXemDiaChi(row) },
          }, () => h(Local, { theme: 'outline', size: 18, fill: '#A88148' })),
        }),

        h(NTooltip, { trigger: 'hover', themeOverrides: tipOv }, {
          default: () => 'Sửa khách hàng',
          trigger: () => h(NButton, { size: 'medium', style: btnStyle,
            onClick: (e: MouseEvent) => { e.stopPropagation(); handleEditTable(row) },
          }, () => h(EditTwo, { theme: 'outline', size: 18, fill: '#A88148' })),
        }),

        h(NTooltip, { trigger: 'hover', themeOverrides: tipOv }, {
          default: () => 'Thay đổi trạng thái',
          trigger: () => h(NPopconfirm, {
            positiveText: 'Xác nhận', negativeText: 'Hủy',
            positiveButtonProps: { style: 'background-color:#A88148;color:#fff;border:none;' },
            negativeButtonProps: { style: 'border:1.5px solid #A88148;color:#A88148;background:#fff;' },
            onPositiveClick: async () => { await handleChangeStatusCustomer(row.id) },
          }, {
            default: () => 'Bạn có chắc muốn đổi trạng thái?',
            trigger: () => h(NSwitch, { size: 'medium', value: row.trangThai === 0 ,
              themeOverrides: {
    railColorActive: '#A88148',
  }
            }),
            
          }),
        }),

      ]),
  },
]

const handleExport = async () => {
  exporting.value = true
  try {
    const params: any = {}
    if (model.hoVaTenSdtEmail) params.hoVaTenSdtEmail = model.hoVaTenSdtEmail
    if (model.status !== null) params.status = model.status
    if (model.gioiTinh !== null) params.gioiTinh = model.gioiTinh
    if (model.ngaySinh) params.ngaySinh = dayjs(model.ngaySinh).format('YYYY-MM-DD')
    const res = await exportKhachHang(params)
    const blob = new Blob([res.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url; link.download = 'Danh_sach_khach_hang.xlsx'; link.click()
    window.URL.revokeObjectURL(url)
    window.$message.success('Tải file excel khách hàng thành công')
  } catch (error: any) {
    window.$message.error(error?.response?.data?.message || error?.message || 'Tải file excel thất bại')
  } finally { exporting.value = false }
}
const handleImportClick = () => { fileInput.value?.click() }
const handleImportFile = async (event: Event) => {
  const target = event.target as HTMLInputElement
  const file = target.files?.[0]; if (!file) return
  importing.value = true
  try {
    await importKhachHang(file)
    window.$message.success('Import khách hàng thành công')
    fetchCustomers(1)
  } catch (error: any) { window.$message.error(error?.message || 'Import thất bại') }
  finally { importing.value = false; target.value = '' }
}
const handleDownloadTemplate = async () => {
  downloadingTemplate.value = true
  try {
    await downloadTemplateKhachHang()
    window.$message.success('Tải template import khách hàng thành công')
  } catch (error: any) { window.$message.error(error?.message || 'Tải template thất bại') }
  finally { downloadingTemplate.value = false }
}

onMounted(() => { fetchCustomers() })
</script>

<template>
  <div class="flex flex-col p-4 bg-gray-50">
    <TableThemDiaChi
      ref="modalRef"
      v-model:show="showAddressModal"
      :address-list="addressModalList"
      :customer-id="selectedCustomer?.id"
      :customer-name="selectedCustomer?.hoVaTen"
      :customer-sdt="selectedCustomer?.soDienThoai"
      :total-items="totalItemsDiaChi"
      :page-size="pageSizeDiaChi"
      :current-page="currentPageDiaChi"
      @refresh="fetchCustomers"
    />
    <input ref="fileInput" type="file" accept=".xlsx,.xls" style="display:none" @change="handleImportFile" />

    <NSpace vertical size="large">
      <div class="mb-2">
        <h1 class="text-2xl font-bold text-gray-800 tracking-tight m-0">Quản lý khách hàng</h1>
      </div>

      <NCard title="Bộ lọc tìm kiếm" class="shadow-sm border-none rounded-xl mb-4">
        <n-form ref="formRef" :model="model" label-placement="top" :show-feedback="false" size="large">
          <n-grid :cols="24" :x-gap="12" :y-gap="12">
            <n-form-item-gi :span="7" label="Họ và tên, sdt, email" path="hoVaTenSdtEmail">
              <NInput v-model:value="model.hoVaTenSdtEmail" placeholder="Nhập họ và tên, sdt, email" clearable size="large" />
            </n-form-item-gi>
            <n-form-item-gi :span="4" label="Giới tính">
              <n-radio-group v-model:value="model.gioiTinh">
                <n-space>
                  <n-radio v-for="item in gioiTinhToOptions" :key="item.value" :value="item.value" :theme-overrides="{ radioColorActive: '#A88148', dotColorActive: '#A88148' }">{{ item.label }}</n-radio>
                </n-space>
              </n-radio-group>
            </n-form-item-gi>
            <n-form-item-gi :span="6" label="Ngày sinh">
              <n-date-picker v-model:value="model.ngaySinh" style="width:100%" type="date"
                format="dd-MM-yyyy" placeholder="dd-MM-yyyy" clearable size="large"
                :default-calendar-start-time="new Date(2000,0,1).getTime()" />
            </n-form-item-gi>
            <n-form-item-gi :span="5" label="Trạng thái" path="status">
              <n-radio-group v-model:value="model.status">
                <n-space>
                  <n-radio v-for="item in statusOptions" :key="item.value" :value="item.value" :theme-overrides="{ radioColorActive: '#A88148', dotColorActive: '#A88148' }">{{ item.label }}</n-radio>
                </n-space>
              </n-radio-group>
            </n-form-item-gi>
            <NFormItemGi :span="1" label=" ">
              <div style="display:flex;justify-content:flex-end;width:100%;">
                <NTooltip trigger="hover">
                  <template #trigger>
                    <NButton size="large"
                      style="background-color:#A88148;border:1px solid #A88148;padding:0 14px;border-radius:4px;width:100%;"
                      @click="handleResetSearch">
                      <template #icon><icon-park-outline-refresh style="color:white;" /></template>
                    </NButton>
                  </template>
                  <span>Làm mới bộ lọc</span>
                </NTooltip>
              </div>
            </NFormItemGi>
          </n-grid>
        </n-form>
      </NCard>

      <NCard class="shadow-sm border-none rounded-xl">
        <div class="mb-4 flex items-center gap-2 w-full">
          <div class="w-8 h-8 rounded-lg bg-orange-50 flex items-center justify-center text-[#A88148]">
            <icon-park-outline-user />
          </div>
          <div>
            <h2 class="text-base font-bold text-gray-800 m-0">Danh sách khách hàng</h2>
            <p class="text-xs text-gray-500 m-0">Quản lý tài khoản khách hàng</p>
          </div>
          <div class="ml-auto flex items-center gap-2">
            <NTooltip trigger="hover">
              <template #trigger>
                <NButton size="large" :loading="importing"
                  style="background-color:#A88148;border:none;color:white;border-radius:6px;font-weight:600;padding:0 18px;height:42px;"
                  @click="handleImportClick">
                  <template #icon><Upload theme="multi-color" size="18" /></template>
                </NButton>
              </template>
              <span>Import Excel khách hàng</span>
            </NTooltip>
            <NTooltip trigger="hover">
              <template #trigger>
                <NButton size="large" :loading="downloadingTemplate"
                  style="background-color:#A88148;border:none;color:white;border-radius:6px;font-weight:600;padding:0 18px;height:42px;"
                  @click="handleDownloadTemplate">
                  <template #icon><Download theme="multi-color" size="18" /></template>
                </NButton>
              </template>
              <span>Tải template import</span>
            </NTooltip>
            <NTooltip trigger="hover">
              <template #trigger>
                <NButton size="large" :loading="exporting"
                  style="background-color:#A88148;border:none;color:white;border-radius:6px;font-weight:600;padding:0 18px;height:42px;"
                  @click="handleExport">
                  <template #icon><Excel theme="outline" size="18" fill="#ffffff" /></template>
                </NButton>
              </template>
              <span>Xuất Excel</span>
            </NTooltip>
            <NTooltip trigger="hover">
              <template #trigger>
                <NButton size="large"
                  style="background-color:#A88148;border:none;color:white;border-radius:6px;font-weight:600;padding:0 18px;height:42px;"
                  @click="handleAddTable">
                  <template #icon><icon-park-outline-plus style="color:white;" /></template>
                </NButton>
              </template>
              <span>Thêm khách hàng mới</span>
            </NTooltip>
          </div>
        </div>

        <NSpace vertical size="large">
          <n-data-table
            :columns="columns"
            :data="listData"
            :loading="loading"
            bordered
            striped
            size="small"
            :scroll-x="1260"
          />
          <div class="flex items-center justify-between w-full">
            <span class="text-sm text-gray-500">Tổng {{ totalItems }} khách hàng</span>
            <NPagination v-model:page="currentPage" :page-count="Math.ceil(totalItems/pageSize)"
              :page-size="pageSize" :page-slot="7" :show-size-picker="false" @update:page="changePage" />
            <NSelect v-model:value="pageSize"
              :options="[{label:'5 / trang',value:5},{label:'10 / trang',value:10},{label:'20 / trang',value:20},{label:'30 / trang',value:30},{label:'50 / trang',value:50}]"
              size="small" style="width:120px;"
              @update:value="(size:number)=>{pageSize=size;fetchCustomers(1)}" />
          </div>
        </NSpace>
      </NCard>
    </NSpace>
  </div>
</template>

<style scoped>
:deep(.n-card-header__main) { font-size: 16px; font-weight: 600; }
:deep(.n-form-item-label) { font-size: 15px; }

:deep(.n-data-table-td) {
  vertical-align: middle !important;
  padding: 10px 8px !important;
  font-size: 14px;
  line-height: 1.4;
  border-right: 1px solid #e5e7eb;
  white-space: nowrap;
  overflow: hidden;
}
:deep(.n-data-table-th) {
  vertical-align: middle !important;
  padding: 10px 8px !important;
  font-size: 14px;
  font-weight: 600;
  background-color: #f8f9fa;
  border-right: 1px solid #e5e7eb;
  white-space: nowrap;
}
:deep(.n-data-table th:last-child),
:deep(.n-data-table td:last-child) { border-right: none; }
:deep(.n-data-table-th__title) { font-size: 14px; font-weight: 600; }

/* Cột địa chỉ & họ tên: wrap khi dài */
:deep(.cell-wrap-text) {
  white-space: normal !important;
  word-break: break-word;
  line-height: 1.5;
  display: block;
  text-align: center;
}
:deep(.n-data-table-td:has(.cell-wrap-text)) {
  white-space: normal !important;
  overflow: visible !important;
}

:deep(.n-data-table-td.n-data-table-td--fixed-right) {
  overflow: visible !important;
}

:deep(.n-tag) { font-size: 13px; }
:deep(.n-pagination) { font-size: 14px; }
:deep(.n-base-select-option__content) { font-size: 14px; }
:deep(.n-data-table-tr:hover .n-data-table-td) { background-color: #f3f4f6 !important; }


</style>
