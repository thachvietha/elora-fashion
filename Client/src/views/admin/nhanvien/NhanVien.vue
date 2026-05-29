<script setup lang="ts">
import { h, onMounted, reactive, ref, watch } from 'vue'
import type { DataTableColumns, FormInst } from 'naive-ui'
import { useBoolean } from '@/hooks'
import {
  NButton,
  NInput,
  NInputNumber,
  NPopconfirm,
  NSelect,
  NSpace,
  NTag,
  NTooltip,
  NIcon,
  NAvatar,
  NSwitch,
} from 'naive-ui'
import {
  Tag as TagIcon,
  Identification,
  Home,
  Building,
  Category,
  Currency,
  UserMultiple,
  ChartLineData,
  Hotel,
  GroupPresentation,
  Row,
  Reset,
  Phone,
  Email,
  Location,
  Add,
} from '@vicons/carbon'

import {
  changeStatusNhanVien,
  addNhanVien,
  updateNhanVien,
  getAllNhanVien,
  fetchLoaiKhachHang,
  fetchTinhThanhPho,
  exportNhanVien,
  downloadTemplateNhanVien,
  importNhanVien,
} from '@/service/api/admin/nhanvien'
import type { NhanVienResponse } from '@/service/api/admin/nhanvien'
import CccdScanner from '@/components/custom/CccdScanner.vue'
import dayjs from 'dayjs'
import {
  EmailBlock,
  PhoneCall,
  LocalTwo,
  EditTwo,
  ViewGridCard,
  PreviewOpen,
  Excel,
  Download,
  Upload,
} from '@icon-park/vue-next'
import { useRouter } from 'vue-router'

const router = useRouter()

const fileInput = ref<HTMLInputElement | null>(null)

const { bool: loading, setTrue: startLoading, setFalse: endLoading } = useBoolean(false)
const { bool: visible, setTrue: openModal, setFalse: closeModal } = useBoolean(false)

const modalType = ref<'add' | 'edit'>('add')
const modalData = ref<{ id: string } | null>(null)

const gioiTinhToOptions = [
  { label: 'Nam', value: 'NAM' },
  { label: 'Nữ', value: 'NU' },
]
const statusOptions = [
  { label: 'Hoạt động', value: 0 },
  { label: 'Ngưng hoạt động', value: 1 },
]

const initialModel = {
  hoVaTenSdtEmail: '',
  gioiTinh: null,   
  ngaySinh: null,
  status: null,   
}

const importing = ref(false)
const model = reactive({ ...initialModel })
const formRef = ref<FormInst | null>(null)

const listData = ref<NhanVienResponse[]>([])
const totalItems = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const errorMessage = ref('')

const exporting = ref(false)
const downloadingTemplate = ref(false)

async function fetchNhanVien(page = 1) {
  startLoading()
  errorMessage.value = ''
  try {
    const params: any = {
      page,
      size: pageSize.value,
    }

    if (model.hoVaTenSdtEmail) params.hoVaTenSdtEmail = model.hoVaTenSdtEmail
    if (model.status !== null) params.status = model.status
    if (model.gioiTinh !== null) params.gioiTinh = model.gioiTinh
    if (model.ngaySinh) params.ngaySinh = dayjs(model.ngaySinh).format('YYYY-MM-DD')

    const res = await getAllNhanVien(params)

    if (res.items.length === 0 && page === 1)
      errorMessage.value = 'Không có nhân viên phù hợp với tiêu chí lọc'

    listData.value = res.items
    totalItems.value = res.totalItems
    currentPage.value = res.currentPage
  } catch (error: any) {
    errorMessage.value = error.message || 'Không thể tải danh sách nhân viên'
    window.$message.error(errorMessage.value)
    listData.value = []
  } finally {
    endLoading()
  }
}

watch(model, () => { fetchNhanVien(1) }, { deep: true })

function handleEditTable(row: NhanVienResponse) {
  router.push(`/tai-khoan/nhan-vien/update/${row.id}`)
}

function handleAddTable() {
  router.push('/tai-khoan/nhan-vien/save')
}

async function handleChangeStatusNhanVien(id: string) {
  try {
    const res = await changeStatusNhanVien(id)
    window.$message.success(res?.message || 'Thay đổi trạng thái nhân viên thành công!')
    fetchNhanVien(currentPage.value)
  } catch (error: any) {
    const msg = error.message || 'Đã xảy ra lỗi khi thay đổi trạng thái nhân viên!'
    window.$message.error(msg)
    console.error('Lỗi khi thay đổi trạng thái nhân viên:', error)
  } finally {
    window.$loadingBar.finish()
  }
}

function handleResetSearch() {
  Object.assign(model, initialModel)
  fetchNhanVien(1)
}

function changePage(page: number) {
  fetchNhanVien(page)
}

const columns: DataTableColumns<NhanVienResponse> = [
  {
    title: 'STT',
    align: 'center',
    key: 'orderNumber',
    width: 50,
    render: (row) => row.orderNumber,
  },
  {
    title: 'Ảnh',
    align: 'center',
    key: 'avatar',
    width: 100,
    render: (row) =>
      row.anhNhanVien
        ? h(NAvatar, { size: 80, round: true, src: row.anhNhanVien })
        : h(NAvatar, { size: 80, round: true }, { default: () => row.hoVaTen?.charAt(0) || '?' }),
  },
  {
    title: 'Họ và tên',
    align: 'center',
    key: 'hoVaTen',
    render: (row) => row.hoVaTen || '-',
  },
  {
    title: 'Vai trò',
    align: 'center',
    key: 'tenVaiTro',
    width: 120,
    render: (row) => row.tenVaiTro || '-',
  },
  {
    title: 'Giới tính',
    align: 'center',
    key: 'gioiTinh',
    width: 110,
    render: (row) => (row.gioiTinh === 'NAM' ? 'Nam' : row.gioiTinh === 'NU' ? 'Nữ' : 'Khác'),
  },
  {
    title: 'Ngày sinh',
    align: 'center',
    key: 'ngaySinh',
    width: 120,
    render: (row) => (row.ngaySinh ? dayjs(row.ngaySinh).format('DD-MM-YYYY') : '-'),
  },
  {
    title: 'Liên hệ',
    key: 'contact',
    align: 'center',
    cellProps: () => ({ style: { paddingLeft: '8px 0px' } }),
    render: (row) => {
      const items: any[] = []
      const createRow = (icon: any, text: string, color: string) =>
        h('div', { style: { display: 'flex', alignItems: 'center', gap: '8px' } }, [
          h(icon, { size: 18, theme: 'filled', fill: color }),
          h('span', text),
        ])
      if (row.soDienThoai) items.push(createRow(PhoneCall, row.soDienThoai, '#d03050'))
      if (row.email) items.push(createRow(EmailBlock, row.email, '#2080f0'))
      return items.length
        ? h('div', { style: { display: 'flex', flexDirection: 'column', gap: '6px' } }, items)
        : '-'
    },
  },
  {
    title: 'Địa chỉ',
    align: 'center',
    key: 'diaChi',
    render: (row: any) => {
      if (!row.diaChi) return ''
      let address = ''
      try {
        const diaChi = JSON.parse(row.diaChi)
        address = `${diaChi.detail}, ${diaChi.ward.name}, ${diaChi.province.name}`
      } catch {
        address = row.diaChi
      }
      return h('div', { style: { display: 'flex', alignItems: 'center', gap: '6px', justifyContent: 'center' } }, [
        h(LocalTwo, { theme: 'outline', size: 18, fill: '#1677ff' }),
        h('span', address),
      ])
    },
  },
  {
    title: 'Trạng thái',
    align: 'center',
    key: 'status',
    width: 190,
    render: (row) => {
      const statusMap: Record<number, { label: string; type: 'success' | 'error' }> = {
        0: { label: 'Hoạt động', type: 'success' },
        1: { label: 'Ngưng hoạt động', type: 'error' },
      }
      const status = statusMap[row.trangThai] || { label: '-', type: 'error' }
      return h(NTag, { type: status.type }, { default: () => status.label })
    },
  },
  {
    title: 'Thao tác',
    align: 'center',
    width: 120,
    key: 'actions',
    render: (row) =>
      h('div', { style: 'display:flex;align-items:center;justify-content:center;gap:20px;' }, [
        h(NTooltip, { trigger: 'hover', themeOverrides: { color: '#A98248', textColor: '#fff' } }, {
          default: () => 'Sửa nhân viên',
          trigger: () =>
            h(NButton, {
              size: 'medium',
              style: 'background:#f5ecd9;padding:8px 14px;border:none;',
              onClick: (e: MouseEvent) => { e.stopPropagation(); handleEditTable(row) },
            }, () => h(EditTwo, { theme: 'outline', size: 22, fill: '#A98248' })),
        }),

        h(NTooltip, { trigger: 'hover', themeOverrides: { color: '#A98248', textColor: '#fff' } }, {
          default: () => 'Thay đổi trạng thái nhân viên',
          trigger: () =>
            h(NPopconfirm, {
              positiveText: 'Xác nhận',
              negativeText: 'Hủy',
              positiveButtonProps: {
                style: 'background-color:#A98248;color:#fff;border:none;'
              },
              negativeButtonProps: {
                style: 'border:1.5px solid #A98248;color:#A98248;background:#fff;'
              },
              onPositiveClick: async () => { await handleChangeStatusNhanVien(row.id) },
            }, {
              default: () => 'Bạn có chắc muốn đổi trạng thái?',
              trigger: () =>
                h(NSwitch, { size: 'medium', value: row.trangThai === 0, style: { transform: 'scale(1.1)' } }),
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
    link.href = url
    link.download = 'Danh_sach_nhan_vien.xlsx'
    link.click()
    window.URL.revokeObjectURL(url)
    window.$message.success('Tải file excel nhân viên thành công')
  } catch (error: any) {
    window.$message.error(error?.response?.data?.message || error?.message || 'Tải file excel nhân viên thất bại')
  } finally {
    exporting.value = false
  }
}

const handleDownloadTemplate = async () => {
  downloadingTemplate.value = true
  try {
    await downloadTemplateNhanVien()
    window.$message.success('Tải template import nhân viên thành công')
  } catch (error: any) {
    window.$message.error(error?.message || 'Tải template thất bại')
  } finally {
    downloadingTemplate.value = false
  }
}

const handleImportClick = () => { fileInput.value?.click() }

const handleImportFile = async (event: Event) => {
  const target = event.target as HTMLInputElement
  const file = target.files?.[0]
  if (!file) return
  importing.value = true
  try {
    await importNhanVien(file)
    window.$message.success('Import nhân viên thành công')
    fetchNhanVien(1)
  } catch (error: any) {
    window.$message.error(error?.message || 'Import thất bại')
  } finally {
    importing.value = false
    target.value = ''
  }
}

onMounted(() => { fetchNhanVien() })
</script>

<template>
  <div>
    <input
      type="file"
      ref="fileInput"
      accept=".xlsx,.xls"
      style="display: none"
      @change="handleImportFile"
    />
    <NSpace vertical size="large">

      <n-card title="Bộ lọc tìm kiếm" class="mb-4">
        <n-form
          ref="formRef"
          :model="model"
          label-placement="top"
          size="large"
          :show-feedback="false"
        >
          <n-grid :cols="24" :x-gap="12" :y-gap="12">
            <n-form-item-gi :span="7" label="Họ và tên, sđt, email" path="ten">
              <NInput
                v-model:value="model.hoVaTenSdtEmail"
                placeholder="Nhập họ và tên, sdt, email"
                clearable
              />
            </n-form-item-gi>

            <n-form-item-gi :span="4" label="Giới tính">
              <n-radio-group v-model:value="model.gioiTinh">
                <n-space>
                  <n-radio
                    v-for="item in gioiTinhToOptions"
                    :key="String(item.value)"
                    :value="item.value"
                  >
                    {{ item.label }}
                  </n-radio>
                </n-space>
              </n-radio-group>
            </n-form-item-gi>

            <n-form-item-gi :span="6" label="Ngày sinh">
              <n-date-picker
                v-model:value="model.ngaySinh"
                type="date"
                style="width: 100%"
                format="dd-MM-yyyy"
                value-format="yyyy-MM-dd"
                placeholder="dd-MM-yyyy"
                clearable
                :default-calendar-start-time="new Date(2000, 0, 1).getTime()"
              />
            </n-form-item-gi>

            <n-form-item-gi :span="5" label="Trạng thái" path="status">
              <n-radio-group v-model:value="model.status">
                <n-space>
                  <n-radio
                    v-for="item in statusOptions"
                    :key="String(item.value)"
                    :value="item.value"
                  >
                    {{ item.label }}
                  </n-radio>
                </n-space>
              </n-radio-group>
            </n-form-item-gi>

            <n-gi :span="2" style="display:flex;justify-content:flex-end;align-items:flex-end;">
              <n-tooltip trigger="hover">
                <template #trigger>
                  <n-button
                    style="width:100%;background-color:#A98248;border:1px solid #A98248;padding:0 14px;border-radius:4px;"
                    @click="handleResetSearch"
                  >
                    <template #icon>
                      <icon-park-outline-refresh style="color:#fff" />
                    </template>
                  </n-button>
                </template>
                <span>Làm mới bộ lọc</span>
              </n-tooltip>
            </n-gi>
          </n-grid>
        </n-form>
      </n-card>

      <n-card title="Danh sách nhân viên" class="mb-4">
        <template #header-extra>
          <NSpace>
            <NTooltip trigger="hover" :delay="200" :theme-overrides="{ color:'#A98248', textColor:'#fff' }">
              <template #trigger>
                <NButton
                  :loading="importing"
                  style="background-color:#A98248;border:none;color:#fff;"
                  @click="handleImportClick"
                >
                  <template #icon>
                    <Upload theme="multi-color" size="20" />
                  </template>
                </NButton>
              </template>
              <span>Import Excel nhân viên</span>
            </NTooltip>

            <NTooltip trigger="hover" :delay="200" :theme-overrides="{ color:'#A98248', textColor:'#fff' }">
              <template #trigger>
                <NButton
                  :loading="downloadingTemplate"
                  style="background-color:#A98248;border:none;color:#fff;"
                  @click="handleDownloadTemplate"
                >
                  <template #icon>
                    <Download theme="multi-color" size="20" />
                  </template>
                </NButton>
              </template>
              <span>Tải template import nhân viên</span>
            </NTooltip>

            <!-- Nút Xuất Excel - Đã chuyển sang màu nâu -->
            <NTooltip trigger="hover" :delay="200" :theme-overrides="{ color:'#A98248', textColor:'#fff' }">
              <template #trigger>
                <NButton
                  :loading="exporting"
                  style="background-color:#A98248;border:none;color:#fff;"
                  @click="handleExport"
                >
                  <template #icon>
                    <Excel theme="multi-color" size="20" />
                  </template>
                </NButton>
              </template>
              <span>Xuất Excel</span>
            </NTooltip>

            <NTooltip trigger="hover" :delay="200" :theme-overrides="{ color:'#A98248', textColor:'#fff' }">
              <template #trigger>
                <NButton
                  style="background-color:#A98248;border:none;color:#fff;font-weight:600;"
                  @click="handleAddTable"
                >
                  <template #icon>
                    <icon-park-outline-plus />
                  </template>
                </NButton>
              </template>
              <span>Thêm nhân viên mới</span>
            </NTooltip>
          </NSpace>
        </template>

        <NSpace vertical size="large">
          <n-data-table
            :columns="columns"
            :data="listData"
            :loading="loading"
            bordered
            striped
            size="small"
            :single-line="false"
          />
          <n-pagination
            v-model:page="currentPage"
            :page-count="Math.ceil(totalItems / pageSize)"
            :page-size="pageSize"
            show-size-picker
            :page-sizes="[10, 20, 30, 50]"
            @update:page="changePage"
            @update:page-size="
              (size: number) => {
                pageSize = size
                fetchNhanVien(1)
              }
            "
          >
            <template #prefix>Tổng {{ totalItems }} nhân viên</template>
          </n-pagination>
        </NSpace>
      </n-card>
    </NSpace>
  </div>
</template>

<style scoped>
:deep(.n-card-header__main) {
  font-size: 16px;
  font-weight: 600;
}
</style>