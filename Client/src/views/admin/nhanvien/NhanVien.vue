<script setup lang="ts">
import { h, onMounted, reactive, ref, watch } from 'vue'
import type { DataTableColumns, FormInst } from 'naive-ui'
import { useBoolean } from '@/hooks'
import {
  NButton, NInput, NPopconfirm, NSelect, NSpace, NTag,
  NTooltip, NAvatar, NSwitch, NCard, NFormItemGi, NPagination,
  NForm, NGrid, NRadio, NRadioGroup, NDatePicker, NDataTable,
} from 'naive-ui'
import {
  changeStatusNhanVien, getAllNhanVien,
  exportNhanVien, downloadTemplateNhanVien, importNhanVien,
} from '@/service/api/admin/nhanvien'
import type { NhanVienResponse } from '@/service/api/admin/nhanvien'
import dayjs from 'dayjs'
import {
  EmailBlock, PhoneCall, EditTwo, Excel, Download, Upload,
} from '@icon-park/vue-next'
import { useRouter } from 'vue-router'

const router = useRouter()
const fileInput = ref<HTMLInputElement | null>(null)
const { bool: loading, setTrue: startLoading, setFalse: endLoading } = useBoolean(false)

const gioiTinhToOptions = [{ label: 'Nam', value: 'NAM' }, { label: 'Nữ', value: 'NU' }]
const statusOptions = [{ label: 'Hoạt động', value: 0 }, { label: 'Ngưng hoạt động', value: 1 }]
const initialModel = { hoVaTenSdtEmail: '', gioiTinh: null, ngaySinh: null, status: null }

const importing = ref(false)
const exporting = ref(false)
const downloadingTemplate = ref(false)
const model = reactive({ ...initialModel })
const formRef = ref<FormInst | null>(null)
const listData = ref<NhanVienResponse[]>([])
const totalItems = ref(0)
const currentPage = ref(1)
const pageSize = ref(5)

async function fetchNhanVien(page = 1) {
  startLoading()
  currentPage.value = page
  try {
    const params: any = { page, size: pageSize.value }
    if (model.hoVaTenSdtEmail) params.hoVaTenSdtEmail = model.hoVaTenSdtEmail
    if (model.status !== null) params.status = model.status
    if (model.gioiTinh !== null) params.gioiTinh = model.gioiTinh
    if (model.ngaySinh) params.ngaySinh = dayjs(model.ngaySinh).format('YYYY-MM-DD')
    const res = await getAllNhanVien(params)
    listData.value = res.items
    totalItems.value = res.totalItems
  } catch (error: any) {
    window.$message.error(error.message || 'Không thể tải danh sách nhân viên')
    listData.value = []
  } finally { endLoading() }
}

watch(model, () => { fetchNhanVien(1) }, { deep: true })

function handleEditTable(row: NhanVienResponse) { router.push(`/tai-khoan/nhan-vien/update/${row.id}`) }
function handleAddTable() { router.push('/tai-khoan/nhan-vien/save') }

async function handleChangeStatusNhanVien(id: string) {
  try {
    const res = await changeStatusNhanVien(id)
    window.$message.success(res?.message || 'Thay đổi trạng thái thành công!')
    fetchNhanVien(currentPage.value)
  } catch (error: any) {
    window.$message.error(error.message || 'Đã xảy ra lỗi!')
  } finally { window.$loadingBar.finish() }
}

function handleResetSearch() { Object.assign(model, initialModel); fetchNhanVien(1) }
function changePage(page: number) { fetchNhanVien(page) }

const btnStyle = 'background:#f5ecd9;padding:6px 10px;border:none;border-radius:8px;'

const columns: DataTableColumns<NhanVienResponse> = [
  {
    title: 'STT', width: 55, align: 'center', key: 'orderNumber',
    render: (row) => row.orderNumber,
  },
  {
    title: 'Ảnh', align: 'center', key: 'avatar', width: 45,
    render: (row) =>
      row.anhNhanVien
        ? h(NAvatar, { size: 42, round: true, src: row.anhNhanVien })
        : h(NAvatar, { size: 42, round: true }, { default: () => row.hoVaTen?.charAt(0) || '?' }),
  },
  {
    title: 'Mã NV', align: 'center', key: 'maNhanVien', width: 80,
    render: (row) => (row as any).maNhanVien || '-',
  },
  {
    title: 'Họ và tên', align: 'center', key: 'hoVaTen', width: 145,
    render: (row) => row.hoVaTen || '-',
  },
  {
    title: 'Vai trò', align: 'center', key: 'tenVaiTro', width: 85,
    render: (row) => row.tenVaiTro || '-',
  },
  {
    title: 'Giới tính', align: 'center', key: 'gioiTinh', width: 70,
    render: (row) => row.gioiTinh === 'NAM' ? 'Nam' : row.gioiTinh === 'NU' ? 'Nữ' : 'Khác',
  },
  {
    title: 'Ngày sinh', align: 'center', key: 'ngaySinh', width: 85,
    render: (row) => row.ngaySinh ? dayjs(row.ngaySinh).format('DD-MM-YYYY') : '-',
  },
  {
    title: 'Liên hệ', key: 'contact', align: 'center', width: 180,
    render: (row) => {
      const makeItem = (icon: any, text: string, color: string) =>
        h('div', { style: 'display:flex;align-items:center;gap:4px;white-space:nowrap;' }, [
          h(icon, { size: 15, theme: 'filled', fill: color }),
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
    title: 'Địa chỉ', align: 'center', key: 'diaChi', width: 195,
    render: (row: any) => {
      let text = ''
      if (row.diaChi) {
        try {
          const d = JSON.parse(row.diaChi)
          text = `${d.detail}, ${d.ward?.name}, ${d.province?.name}`
        } catch { text = row.diaChi }
      }
      return text || '-'
    },
  },
  {
    title: 'Trạng thái', align: 'center', key: 'status', width: 90, fixed: 'right',
    render: (row) => {
      const map: Record<number, { label: string; type: 'success' | 'error' }> = {
        0: { label: 'Hoạt động', type: 'success' },
        1: { label: 'Ngưng HĐ', type: 'error' },
      }
      const s = map[row.trangThai] || { label: '-', type: 'error' as any }
      return h(NTag, { type: s.type, size: 'small', round: true }, { default: () => s.label })
    },
  },
  {
    title: 'Thao tác', align: 'center', width: 100, fixed: 'right', key: 'actions',
    render: (row) =>
      h(NSpace, { justify: 'center', align: 'center', size: 'small' }, () => [

        h(NTooltip, { trigger: 'hover', style: '--n-color: #A88148; background-color: #A88148; color: white;' }, {
          default: () => 'Sửa nhân viên',
          trigger: () => h(NButton, { size: 'medium', style: btnStyle, class: 'shift-guard-mutate',
            onClick: (e: MouseEvent) => { e.stopPropagation(); handleEditTable(row) },
          }, () => h(EditTwo, { theme: 'outline', size: 18, fill: '#A88148' })),
        }),

        h(NTooltip, { trigger: 'hover', style: '--n-color: #A88148; background-color: #A88148; color: white;' }, {
          default: () => 'Thay đổi trạng thái',
          trigger: () => h(NPopconfirm, {
            positiveText: 'Xác nhận', negativeText: 'Hủy',
            positiveButtonProps: { style: 'background-color:#A88148;color:#fff;border:none;' },
            negativeButtonProps: { style: 'border:1.5px solid #A88148;color:#A88148;background:#fff;' },
            onPositiveClick: async () => { await handleChangeStatusNhanVien(row.id) },
          }, {
            default: () => 'Bạn có chắc muốn đổi trạng thái?',
            trigger: () => h(NSwitch, { class: 'shift-guard-mutate', size: 'medium', value: row.trangThai === 0, themeOverrides: { railColorActive: '#A88148' } }),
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
    const res = await exportNhanVien(params)
    const blob = new Blob([res.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url; link.download = 'Danh_sach_nhan_vien.xlsx'; link.click()
    window.URL.revokeObjectURL(url)
    window.$message.success('Tải file excel nhân viên thành công')
  } catch (error: any) {
    window.$message.error(error?.response?.data?.message || error?.message || 'Tải file excel thất bại')
  } finally { exporting.value = false }
}
const handleDownloadTemplate = async () => {
  downloadingTemplate.value = true
  try { await downloadTemplateNhanVien(); window.$message.success('Tải template thành công') }
  catch (error: any) { window.$message.error(error?.message || 'Tải template thất bại') }
  finally { downloadingTemplate.value = false }
}
const handleImportClick = () => { fileInput.value?.click() }
const handleImportFile = async (event: Event) => {
  const target = event.target as HTMLInputElement
  const file = target.files?.[0]; if (!file) return
  importing.value = true
  try { await importNhanVien(file); window.$message.success('Import nhân viên thành công'); fetchNhanVien(1) }
  catch (error: any) { window.$message.error(error?.message || 'Import thất bại') }
  finally { importing.value = false; target.value = '' }
}

onMounted(() => { fetchNhanVien() })
</script>

<template>
  <div class="flex flex-col p-4 bg-gray-50">
    <input type="file" ref="fileInput" accept=".xlsx,.xls" style="display:none" @change="handleImportFile" />

    <NSpace vertical size="large">
      <div class="mb-2">
        <h1 class="text-2xl font-bold text-gray-800 tracking-tight m-0">Quản lý nhân viên</h1>
      </div>

      <!-- Filter Card -->
      <NCard title="Bộ lọc tìm kiếm" class="shadow-sm border-none rounded-xl mb-4">
        <NForm :model="model" label-placement="top" :show-feedback="false">
          <NGrid :cols="24" :x-gap="12" :y-gap="12">
            <NFormItemGi :span="7" label="Họ và tên, sđt, email" path="ten">
              <NInput v-model:value="model.hoVaTenSdtEmail" placeholder="Nhập họ và tên, sdt, email" clearable />
            </NFormItemGi>

            <NFormItemGi :span="4" label="Giới tính">
              <NRadioGroup v-model:value="model.gioiTinh">
                <NSpace>
                  <NRadio
                    v-for="item in gioiTinhToOptions"
                    :key="String(item.value)"
                    :value="item.value"
                    :theme-overrides="{ radioColorActive: '#A88148', dotColorActive: '#A88148' }"
                  >{{ item.label }}</NRadio>
                </NSpace>
              </NRadioGroup>
            </NFormItemGi>

            <NFormItemGi :span="6" label="Ngày sinh">
              <NDatePicker
                v-model:value="model.ngaySinh"
                type="date"
                style="width: 100%"
                format="dd-MM-yyyy"
                value-format="yyyy-MM-dd"
                placeholder="dd-MM-yyyy"
                clearable
                :default-calendar-start-time="new Date(2000, 0, 1).getTime()"
              />
            </NFormItemGi>

            <NFormItemGi :span="5" label="Trạng thái" path="status">
              <NRadioGroup v-model:value="model.status">
                <NSpace>
                  <NRadio
                    v-for="item in statusOptions"
                    :key="String(item.value)"
                    :value="item.value"
                    :theme-overrides="{ radioColorActive: '#A88148', dotColorActive: '#A88148' }"
                  >{{ item.label }}</NRadio>
                </NSpace>
              </NRadioGroup>
            </NFormItemGi>

            <NFormItemGi :span="1" label=" ">
              <div style="display: flex; justify-content: flex-end; width: 100%;">
                <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
                  <template #trigger>
                    <NButton
                      color="#A88148"
                      style="padding: 0 14px; border-radius: 4px; width: 100%; height: 34px;"
                      @click="handleResetSearch"
                    >
                      <template #icon>
                        <icon-park-outline-refresh style="color: white;" />
                      </template>
                    </NButton>
                  </template>
                  <span>Làm mới bộ lọc</span>
                </NTooltip>
              </div>
            </NFormItemGi>
          </NGrid>
        </NForm>
      </NCard>

      <!-- Table Card -->
      <NCard class="shadow-sm border-none rounded-xl">
        <div class="mb-4 flex items-center gap-2 w-full">
          <div class="w-8 h-8 rounded-lg bg-orange-50 flex items-center justify-center text-[#A88148]">
            <icon-park-outline-people />
          </div>
          <div>
            <h2 class="text-base font-bold text-gray-800 m-0">Danh sách nhân viên</h2>
            <p class="text-xs text-gray-500 m-0">Quản lý tài khoản nhân viên</p>
          </div>

          <div class="ml-auto flex items-center gap-2">
            <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
              <template #trigger>
                <NButton
                  class="shift-guard-mutate"
                  color="#A88148"
                  :loading="importing"
                  style="border-radius: 6px; font-weight: 600; padding: 0 18px; font-size: 15px; height: 34px;"
                  @click="handleImportClick"
                >
                  <template #icon><Upload theme="multi-color" size="18" /></template>
                </NButton>
              </template>
              <span>Import Excel nhân viên</span>
            </NTooltip>

            <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
              <template #trigger>
                <NButton
                  class="shift-guard-mutate"
                  color="#A88148"
                  :loading="downloadingTemplate"
                  style="border-radius: 6px; font-weight: 600; padding: 0 18px; font-size: 15px; height: 34px;"
                  @click="handleDownloadTemplate"
                >
                  <template #icon><Download theme="multi-color" size="18" /></template>
                </NButton>
              </template>
              <span>Tải template import</span>
            </NTooltip>

            <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
              <template #trigger>
                <NButton
                  class="shift-guard-mutate"
                  color="#A88148"
                  :loading="exporting"
                  style="border-radius: 6px; font-weight: 600; padding: 0 18px; font-size: 15px; height: 34px;"
                  @click="handleExport"
                >
                  <template #icon>
                    <icon-park-outline-excel style="color: white; font-size: 18px;" />
                  </template>
                </NButton>
              </template>
              <span>Xuất Excel</span>
            </NTooltip>

            <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
              <template #trigger>
                <NButton
                  class="shift-guard-mutate"
                  color="#A88148"
                  style="border-radius: 6px; font-weight: 600; padding: 0 18px; font-size: 15px; height: 34px;"
                  @click="handleAddTable"
                >
                  <template #icon>
                    <icon-park-outline-plus style="color: white;" />
                  </template>
                </NButton>
              </template>
              <span>Thêm nhân viên mới</span>
            </NTooltip>
          </div>
        </div>

        <NSpace vertical size="large">
          <NDataTable
            :columns="columns"
            :data="listData"
            :loading="loading"
            bordered
            striped
            size="small"
            :scroll-x="1200"
          />

          <div class="flex items-center justify-between w-full">
            <span class="text-sm text-gray-500">Tổng {{ totalItems }} nhân viên</span>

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
                { label: '30 / trang', value: 30 },
                { label: '50 / trang', value: 50 },
              ]"
              size="small"
              style="width: 120px;"
              @update:value="(size: number) => { pageSize = size; fetchNhanVien(1) }"
            />
          </div>
        </NSpace>
      </NCard>
    </NSpace>
  </div>
</template>

<style scoped>
:deep(.n-card-header__main) {
  font-size: 16px;
  font-weight: 600;
}

:deep(.n-form-item-label) {
  font-size: 15px;
}

:deep(.n-data-table-th),
:deep(.n-data-table-td) {
  border-right: 1px solid #e5e7eb;
  font-size: 14px;
}

:deep(.n-data-table th:last-child),
:deep(.n-data-table td:last-child) {
  border-right: none;
}

:deep(.n-data-table-th__title) {
  font-size: 14px;
  font-weight: 600;
}

:deep(.n-tag) {
  font-size: 13px;
}

:deep(.n-pagination) {
  font-size: 14px;
}

:deep(.n-base-select-option__content) {
  font-size: 14px;
}
</style>
