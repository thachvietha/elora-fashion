<script setup lang="ts">
import { h, onMounted, reactive, ref, watch } from 'vue'
import type { DataTableColumns } from 'naive-ui'
import { useBoolean } from '@/hooks'
import {
  NSwitch,
  NButton,
  NInput,
  NInputNumber,
  NPopconfirm,
  NSpace,
  NTag,
  NTooltip,
} from 'naive-ui'
import { getAllCaLam, changeStatusCaLam } from '@/service/api/admin/calam'
import type { CaLamResponse } from '@/service/api/admin/calam'
import { EditTwo, PreviewOpen } from '@icon-park/vue-next'
import ModalCauHinh from './components/TableModal.vue'

const { bool: loading, setTrue: startLoading, setFalse: endLoading } = useBoolean(false)

const initialModel = {
  maOrTen: '',

  trangThai: null as number | null,
}

const model = reactive({ ...initialModel })

const listData = ref<CaLamResponse[]>([])
const totalItems = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const errorMessage = ref('')

// Modal state
const showModal = ref(false)
const modalType = ref<'add' | 'edit'>('add')
const modalData = ref<CaLamResponse | null>(null)

const statusOptions = [
  { label: 'Hoạt động', value: 0},
  { label: 'Ngưng hoạt động', value: 1 },
]

async function fetchCaLam(page = 1) {
  startLoading()
  errorMessage.value = ''
  try {
    const params: any = {
      page,
      size: pageSize.value,
    }
    if (model.maOrTen) params.maOrTen = model.maOrTen
    if (model.trangThai !== null) params.trangThai = model.trangThai

    const res = await getAllCaLam(params)
    if (res.items.length === 0 && page === 1)
      errorMessage.value = 'Không có ca làm phù hợp với tiêu chí lọc'

    listData.value = res.items
    totalItems.value = res.totalItems
    currentPage.value = res.currentPage
  } catch (error: any) {
    errorMessage.value = error.message || 'Không thể tải danh sách ca làm'
    window.$message.error(errorMessage.value)
    listData.value = []
  } finally {
    endLoading()
  }
}

watch(
  model,
  () => {
    fetchCaLam(1)
  },
  { deep: true }
)

function handleAdd() {
  modalType.value = 'add'
  modalData.value = null
  showModal.value = true
}

function handleEdit(row: CaLamResponse) {
  modalType.value = 'edit'
  modalData.value = row
  showModal.value = true
}

async function handleChangeStatus(id: string) {
  try {
    const res = await changeStatusCaLam(id)
    window.$message.success(res?.message || 'Thay đổi trạng thái thành công!')
    fetchCaLam(currentPage.value)
  } catch (error: any) {
    window.$message.error(error.message || 'Đã xảy ra lỗi khi thay đổi trạng thái!')
  }
}

function handleResetSearch() {
  Object.assign(model, { ...initialModel })
  fetchCaLam(1)
}

function changePage(page: number) {
  fetchCaLam(page)
}

const columns: DataTableColumns<CaLamResponse> = [
  {
    title: 'STT',
    width: '100px',
    align: 'center',
    key: 'orderNumber',
    render: (row) => row.orderNumber,
  },
   {
    title: 'Mã ca làm',
        width: '220px',
    align: 'center',
    key: 'maCaLam',
    render: (row) => row.maCaLam || '-',
  },
  {
    title: 'Tên ca làm',
    align: 'center',
    key: 'tenCaLam',
    render: (row) =>
      row.maMau
        ? h(
            NTag,
            {
              color: { color: row.maMau, textColor: '#fff' },
              bordered: false,
              style: 'padding: 6px 14px; border-radius: 6px; font-size: 16px; font-weight: 500; box-shadow: 0 2px 4px rgba(0,0,0,0.1);',
            },
            { default: () => row.tenCaLam || '-' }
          )
        : row.tenCaLam || '-',
  },
  {
    title: 'Thời gian',
    align: 'center',
    key: 'thoiGian',
    render: (row) => (row.thoiGianBatDau != null && row.thoiGianKetThuc != null ? `${row.thoiGianBatDau} - ${row.thoiGianKetThuc}` : '-'),
  },
  {
    title: 'Trạng thái',
    align: 'center',
    key: 'trangThai',
    render: (row) => {
      const statusMap: Record<string, { label: string; type: 'success' | 'error' }> = {
        '0': { label: 'Hoạt động', type: 'success' },
        '1': { label: 'Ngưng hoạt động', type: 'error' },
      }
      const status = statusMap[String(row.trangThai)] || { label: '-', type: 'default' as any }
      return h(NTag, { type: status.type }, { default: () => status.label })
    },
  },
  {
    title: 'Thao tác',
    align: 'center',
    width: 160,
    key: 'actions',
    render: (row: CaLamResponse) =>
      h('div', { style: 'display:flex;align-items:center;justify-content:center;gap:16px;' }, [
        // Nút sửa
        h(
          NTooltip,
          { trigger: 'hover', themeOverrides: { color: '#1BB664', textColor: '#fff' } },
          {
            default: () => 'Sửa ca làm',
            trigger: () =>
              h(
                NButton,
                {
                  size: 'medium',
                  style: 'background:#BFDDCF;padding:8px 14px;border:none;',
                  onClick: (e: MouseEvent) => {
                    e.stopPropagation()
                    handleEdit(row)
                  },
                },
                () => h(EditTwo, { theme: 'outline', size: 22, fill: '#1BB664' })
              ),
          }
        ),

        // Switch trạng thái
        h(
          NTooltip,
          { trigger: 'hover', themeOverrides: { color: '#f59e0b', textColor: '#fff' } },
          {
            default: () => 'Thay đổi trạng thái',
            trigger: () =>
              h(
                NPopconfirm,
                {
                  positiveText: 'Xác nhận',
                  negativeText: 'Hủy',
                  onPositiveClick: async () => {
                    await handleChangeStatus(row.id)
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
      ]),
  },
]

onMounted(() => {
  fetchCaLam()
})
</script>

<template>
  <div>
    <ModalCauHinh
      v-model:visible="showModal"
      :type="modalType"
      :modal-data="modalData"
      @refresh="fetchCaLam(currentPage)"
    />

    <NSpace vertical size="large">
      <!-- Bộ lọc -->
      <n-card title="Bộ lọc tìm kiếm" class="mb-4">
        <n-form label-placement="top" :model="model" :show-feedback="false" size="large">
          <n-grid :cols="24" :x-gap="12" :y-gap="12">
            <n-form-item-gi :span="16" label="Mã hoặc tên ca làm">
              <NInput v-model:value="model.maOrTen" placeholder="Nhập mã hoặc tên ca làm" clearable />
            </n-form-item-gi>

          
       

            <n-form-item-gi :span="5" label="Trạng thái">
              <n-radio-group v-model:value="model.trangThai">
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
      <n-card title="Danh sách ca làm" class="mb-4">
        <template #header-extra>
          <NTooltip
            trigger="hover"
            :delay="200"
            :theme-overrides="{ color: '#1BB664', textColor: '#fff' }"
          >
            <template #trigger>
              <NButton type="primary" @click="handleAdd">
                <template #icon>
                  <icon-park-outline-plus />
                </template>
              </NButton>
            </template>
            <span>Thêm cấu hình mới</span>
          </NTooltip>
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
                fetchCaLam(1)
              }
            "
          >
            <template #prefix>Tổng {{ totalItems }} ca làm</template>
          </n-pagination>
        </NSpace>
      </n-card>
    </NSpace>
  </div>
</template>

<style scoped>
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
:deep(.n-popconfirm__body) {
  font-size: 17px;
}
</style>
