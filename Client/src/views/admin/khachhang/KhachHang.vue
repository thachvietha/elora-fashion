<script setup lang="ts">
import { h, onMounted, reactive, ref, watch, computed } from 'vue'
import type { DataTableColumns, FormInst } from 'naive-ui'
import { useBoolean } from '@/hooks'
import {
  NAvatar,
  NSwitch,
  NButton,
  NInput,
  NInputNumber,
  NPopconfirm,
  NSelect,
  NSpace,
  NTag,
  NTooltip,
  NIcon,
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
import PageSave from './components/page/PageSave.vue'
import {
  changeStatusKhachHang,
  addKhachHang,
  updateKhachHang,
  getAllCustomers,
  exportKhachHang,
  importKhachHang,
  downloadTemplateKhachHang,
  addDiaChiKhachHang,
  updateDiaChiKhachHang,
  changeStatusDiaChiKhachHang,
  getDetailCustomers,
} from '@/service/api/admin/khachhang'
import type { KhachHangResponse } from '@/service/api/admin/khachhang'
import dayjs from 'dayjs'
import { useRouter } from 'vue-router'
import {
  EmailBlock,
  PhoneCall,
  LocalTwo,
  EditTwo,
  ViewGridCard,
  PreviewOpen,
  Excel,
  Upload,
  Download,
  Local,
} from '@icon-park/vue-next'
import { LocateOutline } from '@vicons/ionicons5'
import TableThemDiaChi from './components/modal/TableThemDiaChi.vue'

const { bool: loading, setTrue: startLoading, setFalse: endLoading } = useBoolean(false)
const { bool: visible, setTrue: openModal, setFalse: closeModal } = useBoolean(false)
const route = useRoute()
const modalType = ref<'add' | 'edit'>('add')
const modalData = ref<{ id: string } | null>(null)
const router = useRouter()
const initialModel = {
  hoVaTenSdtEmail: '',
  gioiTinh: null,
  status: null,
  ngaySinh: null,
}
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
const pageSize = ref(10)
const errorMessage = ref('')
const totalItemsDiaChi = ref(0)
const currentPageDiaChi = ref(1)
const pageSizeDiaChi = ref(10)

async function fetchCustomers(page = 1) {
  startLoading()
  errorMessage.value = ''
  try {
    const params: any = {
      page,
      size: pageSize.value,
    }

    if (model.hoVaTenSdtEmail) params.hoVaTenSdtEmail = model.hoVaTenSdtEmail
    if (model.status !== null) {
      params.status = model.status
    }
    if (model.gioiTinh !== null) {
      params.gioiTinh = model.gioiTinh
    }
    if (model.ngaySinh) params.ngaySinh = dayjs(model.ngaySinh).format('YYYY-MM-DD')
    const res = await getAllCustomers(params)
    console.log('Danh sách khách hàng đã lọc:', res)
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

// --- Watch tự động lọc ---
watch(
  model,
  () => {
    fetchCustomers(1)
  },
  { deep: true }
)

function handleEditTable(row: KhachHangResponse) {
  router.push(`/tai-khoan/khach-hang/update/${row.id}`)
}

function handleAddTable() {
  router.push('/tai-khoan/khach-hang/save')
}

async function handleChangeStatusCustomer(id: string) {
  try {
    const res = await changeStatusKhachHang(id)
    window.$message.success(res?.message || 'Thay đổi trạng thái khách hàng thành công!')
    fetchCustomers(currentPage.value)
  } catch (error: any) {
    const errorMessage = error.message || 'Đã xảy ra lỗi khi thay đổi trạng thái khách hàng!'

    // Hiển thị thông báo lỗi chi tiết hơn

    window.$message.error(errorMessage)

    console.error('Lỗi khi thay đổi trạng thái khách hàng:', error)
  } finally {
    // Ẩn loading
    window.$loadingBar.finish()
  }
}

function handleResetSearch() {
  Object.assign(model, {
    ...initialModel,
    ngaySinhRange: null,
  })

  fetchCustomers(1)
}

function changePage(page: number) {
  fetchCustomers(page)
}
const handleViewDetail = (row: KhachHangResponse) => {
  router.push(`/tai-khoan/khach-hang/${row.id}`)
}

async function handleXemDiaChi(row: KhachHangResponse) {
  selectedCustomer.value = row
  addressModalList.value = []
  showAddressModal.value = true
  try {
    const res = await getDetailCustomers(row.id)
    console.log(res)
    addressModalList.value = res.diaChiList?.content || []
    console.log('as', addressModalList.value)
    totalItemsDiaChi.value = res.diaChiList?.totalElements || 0
    currentPageDiaChi.value = (res.diaChiList?.number || 0) + 1
    pageSizeDiaChi.value = res.diaChiList?.size || 10
  } catch {
    window.$message.error('Không thể tải danh sách địa chỉ')
  }
}

const columns: DataTableColumns<KhachHangResponse> = [
  {
    title: 'STT',
    width: '50px',
    align: 'center',
    key: 'orderNumber',
    render: (row) => row.orderNumber,
  },
  {
    title: 'Ảnh',
    align: 'center',
    key: 'anh',
    width: 100,
    render: (row) => {
      return row.anhKhachHang
        ? h(NAvatar, {
            size: 80,
            round: true,
            src: row.anhKhachHang,
          })
        : h(
            NAvatar,
            {
              size: 80,
              round: true,
            },
            { default: () => row.hoVaTen?.charAt(0) || '?' }
          )
    },
  },

  {
    title: 'Họ và tên',
    align: 'center',
    key: 'hoVaTen',
    render: (row) => row.hoVaTen || '-',
  },
  {
    title: 'Giới tính',
    align: 'center',
    key: 'gioiTinh',
    render: (row) => (row.gioiTinh === 'NAM' ? 'Nam' : row.gioiTinh === 'NU' ? 'Nữ' : 'Khác'),
  },
  {
    title: 'Ngày sinh',
    align: 'center',
    key: 'ngaySinh',
    render: (row) => {
      if (!row.ngaySinh) return '-'

      return dayjs(row.ngaySinh).format('DD-MM-YYYY')
    },
  },
  {
    title: 'Liên hệ',
    key: 'contact',
    align: 'center',

    cellProps: () => ({
      style: {
        paddingLeft: '8px 0px',
      },
    }),

    render: (row) => {
      const items: any[] = []

      const createRow = (icon: any, text: string, color: string) =>
        h(
          'div',
          {
            style: {
              display: 'flex',
              alignItems: 'center',
              gap: '8px',
            },
          },
          [
            h(icon, {
              size: 18,
              theme: 'filled',
              fill: color,
            }),
            h('span', text),
          ]
        )

      if (row.soDienThoai) {
        items.push(createRow(PhoneCall, row.soDienThoai, '#d03050'))
      }

      if (row.email) {
        items.push(createRow(EmailBlock, row.email, '#2080f0'))
      }

      return items.length
        ? h(
            'div',
            {
              style: {
                display: 'flex',
                flexDirection: 'column',
                gap: '6px',
              },
            },
            items
          )
        : '-'
    },
  },

  {
    title: 'Địa chỉ',
    align: 'center',
    key: 'diaChi',
    render: (row) => {
      const text = [row.diaChiChiTiet, row.phuongXa, row.tinhThanh].filter(Boolean).join(', ')

      if (!text) return '-'

      return h(
        'div',
        {
          style: {
            display: 'inline-flex',
            alignItems: 'center',
            gap: '8px',
          },
        },
        [
          h(LocalTwo, {
            size: 18,
            theme: 'filled',
            fill: '#52c41a',
          }),
          h('span', text),
        ]
      )
    },
  },

  {
    title: 'Trạng thái',
    align: 'center',
    key: 'status',
    width: 200,
    render: (row) => {
      const statusMap: Record<string, { label: string; type: 'success' | 'error' }> = {
        '0': { label: 'Hoạt động', type: 'success' },
        '1': { label: 'Ngưng hoạt động', type: 'error' },
      }

      const status = statusMap[row.trangThai] || { label: '-', type: 'info' }
      return h(NTag, { type: status.type }, { default: () => status.label })
    },
  },
  {
    title: 'Thao tác',
    align: 'center',
    width: 180,
    key: 'actions',
    render: (row: KhachHangResponse) => {
      return h(
        'div',
        {
          style: `
          display:flex;
          align-items:center;
          justify-content:center;
          gap:20px;
        `,
        },
        [
          // ===== NÚT DETAIL =====
          h(
            NTooltip,
            {
              trigger: 'hover',
              themeOverrides: {
                color: '#1BB664',
                textColor: '#fff',
              },
            },
            {
              default: () => 'Xem chi tiết',
              trigger: () =>
                h(
                  NButton,
                  {
                    size: 'medium',
                    style: `
                    background:#BFDDCF;
                    padding:8px 14px;
                    border:none;
                  `,
                    onClick: (e: MouseEvent) => {
                      e.stopPropagation()
                      handleViewDetail(row)
                    },
                  },
                  () =>
                    h(PreviewOpen, {
                      theme: 'outline',
                      size: 22,
                      fill: '#1BB664',
                    })
                ),
            }
          ),

          // ===== NÚT XEM ĐỊA CHỈ =====
          h(
            NTooltip,
            {
              trigger: 'hover',
              themeOverrides: {
                color: '#1BB664',
                textColor: '#fff',
              },
            },
            {
              default: () => 'Xem địa chỉ',
              trigger: () =>
                h(
                  NButton,
                  {
                    size: 'medium',
                    style: `
                    background:#BFDDCF;
                    padding:8px 14px;
                    border:none;
                  `,
                    onClick: (e: MouseEvent) => {
                      e.stopPropagation()
                      handleXemDiaChi(row)
                    },
                  },
                  () =>
                    h(Local, {
                      theme: 'outline',
                      size: 22,
                      fill: '#1BB664',
                    })
                ),
            }
          ),

          // ===== NÚT SỬA =====
          h(
            NTooltip,
            {
              trigger: 'hover',
              themeOverrides: {
                color: '#1BB664',
                textColor: '#fff',
              },
            },
            {
              default: () => 'Sửa khách hàng',
              trigger: () =>
                h(
                  NButton,
                  {
                    size: 'medium',
                    style: `
                    background:#BFDDCF;
                    padding:8px 14px;
                    border:none;
                  `,
                    onClick: (e: MouseEvent) => {
                      e.stopPropagation()
                      handleEditTable(row)
                    },
                  },
                  () =>
                    h(EditTwo, {
                      theme: 'outline',
                      size: 22,
                      fill: '#1BB664',
                    })
                ),
            }
          ),

          // ===== SWITCH TRẠNG THÁI =====
          h(
            NTooltip,
            {
              trigger: 'hover',
              themeOverrides: {
                color: '#f59e0b',
                textColor: '#fff',
              },
            },
            {
              default: () => 'Thay đổi trạng thái khách hàng',
              trigger: () =>
                h(
                  NPopconfirm,
                  {
                    positiveText: 'Xác nhận',
                    negativeText: 'Hủy',
                    onPositiveClick: async () => {
                      await handleChangeStatusCustomer(row.id)
                    },
                  },
                  {
                    default: () => 'Bạn có chắc muốn đổi trạng thái?',
                    trigger: () =>
                      h(NSwitch, {
                        size: 'medium',
                        value: row.trangThai === 0,
                        style: { transform: 'scale(1.1)' },
                      }),
                  }
                ),
            }
          ),
        ]
      )
    },
  },
]

const handleExport = async () => {
  exporting.value = true
  try {
    const params: any = {}

    if (model.hoVaTenSdtEmail) params.hoVaTenSdtEmail = model.hoVaTenSdtEmail
    if (model.status !== null) {
      params.status = model.status
    }
    if (model.gioiTinh !== null) {
      params.gioiTinh = model.gioiTinh
    }
    if (model.ngaySinh) params.ngaySinh = dayjs(model.ngaySinh).format('YYYY-MM-DD')
    const res = await exportKhachHang(params)

    const blob = new Blob([res.data], {
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
    })

    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = 'Danh_sach_khach_hang.xlsx'
    link.click()
    window.URL.revokeObjectURL(url)
    window.$message.success('Tải file excel khách hàng thành công')
  } catch (error: any) {
    console.error(error)

    const messageError =
      error?.response?.data?.message || error?.message || 'Tải file excel khách hàng thất bại'

    window.$message.error(messageError)
  } finally {
    exporting.value = false
  }
}
const handleImportClick = () => {
  fileInput.value?.click()
}

const handleImportFile = async (event: Event) => {
  const target = event.target as HTMLInputElement
  const file = target.files?.[0]
  if (!file) return

  importing.value = true

  try {
    await importKhachHang(file)
    window.$message.success('Import khách hàng thành công')
    fetchCustomers(1) // reload lại bảng
  } catch (error: any) {
    window.$message.error(error?.message || 'Import thất bại')
  } finally {
    importing.value = false
    target.value = ''
  }
}
const handleDownloadTemplate = async () => {
  downloadingTemplate.value = true
  try {
    await downloadTemplateKhachHang()
    window.$message.success('Tải template import khách hàng thành công')
  } catch (error: any) {
    window.$message.error(error?.message || 'Tải template thất bại')
  } finally {
    downloadingTemplate.value = false
  }
}

onMounted(() => {
  fetchCustomers()
})
</script>

<template>
  <div>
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
    <input
      ref="fileInput"
      type="file"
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
          :show-feedback="false"
          size="large"
        >
          <n-grid :cols="24" :x-gap="12" :y-gap="12">
            <n-form-item-gi :span="7" label="Họ và tên, sdt, email " path="hoVaTenSdtEmail">
              <NInput
                v-model:value="model.hoVaTenSdtEmail"
                placeholder="Nhập họ và tên, sdt, email "
                clearable
              />
            </n-form-item-gi>

            <n-form-item-gi :span="2" label="Giới tính">
              <n-radio-group v-model:value="model.gioiTinh">
                <n-radio v-for="item in gioiTinhToOptions" :key="item.value" :value="item.value">
                  {{ item.label }}
                </n-radio>
              </n-radio-group>
            </n-form-item-gi>
            <n-form-item-gi :span="8" label="Ngày sinh">
              <n-date-picker
                v-model:value="model.ngaySinh"
                style="width: 100%"
                type="date"
                format="dd-MM-yyyy"
                placeholder="dd-MM-yyyy"
                clearable
                :default-calendar-start-time="new Date(2000, 0, 1).getTime()"
              />
            </n-form-item-gi>

            <n-form-item-gi :span="5" label="Trạng thái" path="status">
              <n-radio-group v-model:value="model.status">
                <n-space>
                  <n-radio v-for="item in statusOptions" :key="item.value" :value="item.value">
                    {{ item.label }}
                  </n-radio>
                </n-space>
              </n-radio-group>
            </n-form-item-gi>

            <n-gi :span="2" style="display: flex; justify-content: flex-end; align-items: flex-end">
              <n-tooltip trigger="hover">
                <template #trigger>
                  <n-button @click="handleResetSearch" style="width: 100%">
                    <template #icon>
                      <icon-park-outline-refresh style="color: #1bb664" />
                    </template>
                  </n-button>
                </template>
                <span>Làm mới bộ lọc</span>
              </n-tooltip>
            </n-gi>
          </n-grid>
        </n-form>
      </n-card>

      <!-- Bảng danh sách -->
      <n-card title="Danh sách khách hàng" class="mb-4">
        <template #header-extra>
          <NSpace>
            <NTooltip
              trigger="hover"
              :delay="200"
              :theme-overrides="{
                color: '#1E2A44',
                textColor: '#fff',
              }"
            >
              <template #trigger>
                <NButton ghost color="#1E2A44" :loading="importing" @click="handleImportClick">
                  <template #icon>
                    <Upload theme="multi-color" size="20" />
                  </template>
                </NButton>
              </template>
              <span>Import Excel khách hàng</span>
            </NTooltip>

            <NTooltip
              trigger="hover"
              :delay="200"
              :theme-overrides="{
                color: '#1E2A44',
                textColor: '#fff',
              }"
            >
              <template #trigger>
                <NButton
                  ghost
                  color="#1E2A44"
                  :loading="downloadingTemplate"
                  @click="handleDownloadTemplate"
                >
                  <template #icon>
                    <Download theme="multi-color" size="20" />
                  </template>
                </NButton>
              </template>
              <span>Tải template import khách hàng</span>
            </NTooltip>
            <!-- NÚT XUẤT EXCEL -->
            <NTooltip
              trigger="hover"
              :delay="200"
              :theme-overrides="{
                color: '#1E2A44',
                textColor: '#fff',
              }"
            >
              <template #trigger>
                <NButton ghost color="#1E2A44" @click="handleExport">
                  <template #icon>
                    <Excel theme="multi-color" size="20" />
                  </template>
                </NButton>
              </template>
              <span>Xuất Excel</span>
            </NTooltip>
            <NTooltip
              trigger="hover"
              :delay="200"
              :theme-overrides="{
                color: '#1BB664',
                textColor: '#fff',
              }"
            >
              <template #trigger>
                <NButton type="primary" @click="handleAddTable">
                  <template #icon>
                    <icon-park-outline-plus />
                  </template>
                </NButton>
              </template>
              <span>Thêm khách hàng mới</span>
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
                fetchCustomers(1)
              }
            "
          >
            <template #prefix> Tổng {{ totalItems }} khách hàng </template>
          </n-pagination>

          <!-- <PageSave v-model:visible="visible" :type="modalType" :modal-data="modalData"
          @refresh="fetchCustomers(currentPage)" /> -->
        </NSpace>
      </n-card>
    </NSpace>
  </div>
</template>

<style scoped>
/* Tăng font size cho toàn bộ trang khách hàng */
:deep(.n-card-header__main) {
  font-size: 18px;
  font-weight: 600;
}

:deep(.n-form-item-label) {
  font-size: 17px;
}

:deep(.n-data-table-th),
:deep(.n-data-table-td) {
  border-right: 1px solid #e5e7eb;
  font-size: 17px;
}

:deep(.n-data-table th:last-child),
:deep(.n-data-table td:last-child) {
  border-right: none;
}

:deep(.n-data-table-th__title) {
  font-size: 17px;
  font-weight: 600;
}

:deep(.n-tag) {
  font-size: 17px;
}

:deep(.n-pagination) {
  font-size: 17px;
}

:deep(.n-base-select-option__content) {
  font-size: 17px;
}

:deep(.n-alert) {
  font-size: 17px;
}

/* Icon và text trong expand row - đã được set inline */

/* Popconfirm text */
:deep(.n-popconfirm__body) {
  font-size: 17px;
}

:deep(.n-popconfirm__action) .n-button__content {
  font-size: 17px;
}
</style>
