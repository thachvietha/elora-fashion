<script setup lang="ts">
import { h, onMounted, reactive, ref, watch } from 'vue'
import type { DataTableColumns } from 'naive-ui'
import { useBoolean } from '@/hooks'
import {
  NButton,
  NCard,
  NDataTable,
  NForm,
  NFormItemGi,
  NGrid,
  NInput,
  NPagination,
  NPopconfirm,
  NSelect,
  NSpace,
  NSwitch,
  NTag,
  NTooltip,
} from 'naive-ui'
import { changeStatusCaLam, getAllCaLam } from '@/service/api/admin/calam'
import type { CaLamResponse } from '@/service/api/admin/calam'
import { EditTwo } from '@icon-park/vue-next'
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
const pageSize = ref(5)
const errorMessage = ref('')

// Modal state
const showModal = ref(false)
const modalType = ref<'add' | 'edit'>('add')
const modalData = ref<CaLamResponse | null>(null)

const statusOptions = [
  { label: 'Hoạt động', value: 0 },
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
    if (model.maOrTen)
      params.maOrTen = model.maOrTen
    if (model.trangThai !== null)
      params.trangThai = model.trangThai

    const res = await getAllCaLam(params)
    if (res.items.length === 0 && page === 1)
      errorMessage.value = 'Không có ca làm phù hợp với tiêu chí lọc'

    listData.value = res.items
    totalItems.value = res.totalItems
    currentPage.value = res.currentPage
  }
  catch (error: any) {
    errorMessage.value = error.message || 'Không thể tải danh sách ca làm'
    window.$message?.error(errorMessage.value)
    listData.value = []
  }
  finally {
    endLoading()
  }
}

watch(
  model,
  () => {
    fetchCaLam(1)
  },
  { deep: true },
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
    window.$message?.success(res?.message || 'Thay đổi trạng thái thành công!')
    fetchCaLam(currentPage.value)
  }
  catch (error: any) {
    window.$message?.error(error.message || 'Đã xảy ra lỗi khi thay đổi trạng thái!')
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
    width: 80,
    align: 'center',
    titleAlign: 'center',
    key: 'orderNumber',
    render: row => row.orderNumber,
  },
  {
    title: 'Mã ca làm',
    width: 150,
    align: 'center',
    titleAlign: 'center',
    key: 'maCaLam',
    render: row => row.maCaLam || '-',
  },
  {
    title: 'Tên ca làm',
    align: 'center',
    titleAlign: 'center',
    key: 'tenCaLam',
    render: row =>
      row.maMau
        ? h(
          NTag,
          {
            color: { color: `${row.maMau}22`, textColor: row.maMau },
            bordered: false,
            style: 'padding: 4px 12px; border-radius: 6px; font-weight: 600;',
          },
          { default: () => row.tenCaLam || '-' },
        )
        : row.tenCaLam || '-',
  },
  {
    title: 'Thời gian',
    align: 'center',
    titleAlign: 'center',
    key: 'thoiGian',
    render: row => (row.thoiGianBatDau != null && row.thoiGianKetThuc != null ? `${row.thoiGianBatDau.substring(0, 5)} - ${row.thoiGianKetThuc.substring(0, 5)}` : '-'),
  },
  {
    title: 'Trạng thái',
    align: 'center',
    titleAlign: 'center',
    key: 'trangThai',
    render: (row) => {
      const statusMap: Record<string, { label: string, style: any }> = {
        0: { label: 'Hoạt động', style: { backgroundColor: '#dcfce7', color: '#16a34a', border: 'none' } },
        1: { label: 'Ngưng hoạt động', style: { backgroundColor: '#fee2e2', color: '#dc2626', border: 'none' } },
      }
      const status = statusMap[String(row.trangThai)] || { label: '-', style: { backgroundColor: '#f3f4f6', color: '#374151', border: 'none' } }
      return h(NTag, { round: true, size: 'small', class: 'px-3', style: status.style }, { default: () => status.label })
    },
  },
  {
    title: 'Hành động',
    align: 'center',
    titleAlign: 'center',
    width: 160,
    key: 'actions',
    render: (row: CaLamResponse) =>
      h(NSpace, { justify: 'center', align: 'center', size: 'small' }, [
        // Nút sửa
        h(
          NTooltip,
          { trigger: 'hover', style: '--n-color: #A88148; background-color: #A88148; color: white;' },
          {
            default: () => 'Sửa ca làm',
            trigger: () =>
              h(
                NButton,
                {
                  class: 'shift-guard-mutate',
                  size: 'medium',
                  style: 'background:#f5ecd9;padding:6px 10px;border:none;border-radius:8px;',
                  onClick: (e: MouseEvent) => {
                    e.stopPropagation()
                    handleEdit(row)
                  },
                },
                () => h(EditTwo, { theme: 'outline', size: 18, fill: '#A88148' }),
              ),
          },
        ),

        // Switch trạng thái
        h(
          NTooltip,
          { trigger: 'hover', style: '--n-color: #f59e0b; background-color: #f59e0b; color: white;' },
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
                      class: 'shift-guard-mutate',
                      size: 'medium',
                      value: row.trangThai === 0,
                      themeOverrides: { railColorActive: '#A88148' },
                    }),
                },
              ),
          },
        ),
      ]),
  },
]

onMounted(() => {
  fetchCaLam()
})
</script>

<template>
  <div class="flex flex-col p-4 bg-gray-50">
    <ModalCauHinh
      v-model:visible="showModal"
      :type="modalType"
      :modal-data="modalData"
      @refresh="fetchCaLam(currentPage)"
    />

    <NSpace vertical size="large">
      <!-- Top Actions -->
      <div class="mb-2">
        <h1 class="text-2xl font-bold text-gray-800 tracking-tight m-0">
          Quản lý ca làm
        </h1>
      </div>

      <!-- Bộ lọc -->
      <NCard title="Bộ lọc tìm kiếm" class="shadow-sm border-none rounded-xl mb-4">
        <NForm :model="model" label-placement="top" :show-feedback="false" size="large">
          <NGrid :cols="24" :x-gap="17" :y-gap="12">
            <NFormItemGi :span="17" label="Mã hoặc tên ca làm" class="filter-item">
              <NInput v-model:value="model.maOrTen" placeholder="Nhập mã hoặc tên ca làm" clearable size="large" />
            </NFormItemGi>

            <NFormItemGi :span="5" label="Trạng thái" class="filter-item">
              <NSelect
                v-model:value="model.trangThai"
                :options="statusOptions"
                placeholder="Chọn trạng thái"
                clearable
                size="large"
              />
            </NFormItemGi>

            <NFormItemGi :span="2" class="filter-action-item">
              <template #label>
                <span class="filter-hidden-label">Làm mới</span>
              </template>
              <div class="filter-action">
                <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
                  <template #trigger>
                    <NButton
                      color="#A88148"
                      size="large"
                      class="filter-reset-button"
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

      <!-- Bảng danh sách -->
      <NCard class="shadow-sm border-none rounded-xl">
        <div class="mb-6 flex items-start gap-3 flex-col">
          <div class="flex items-center gap-2 w-full">
            <div class="w-8 h-8 rounded-lg bg-orange-50 flex items-center justify-center text-[#A88148]">
              <icon-park-outline-time />
            </div>
            <div>
              <h2 class="text-base font-bold text-gray-800 m-0">
                Danh sách ca làm
              </h2>
              <p class="text-xs text-gray-500 m-0">
                Quản lý thiết lập các ca làm việc
              </p>
            </div>

            <div class="ml-auto flex items-center gap-2">
              <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
                <template #trigger>
                  <NButton
                    class="shift-guard-mutate"
                    color="#A88148"
                    style="border-radius: 6px; font-weight: 600; padding: 0 18px; font-size: 15px; height: 34px;"
                    @click="handleAdd"
                  >
                    <template #icon>
                      <icon-park-outline-plus style="color: white; font-size: 18px;" />
                    </template>
                  </NButton>
                </template>
                <span>Thêm cấu hình mới</span>
              </NTooltip>
            </div>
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
          />

          <div class="flex items-center justify-between w-full">
            <span class="text-sm text-gray-500">Tổng {{ totalItems }} ca làm</span>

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
              @update:value="(size: number) => { pageSize = size; fetchCaLam(1) }"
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

.filter-action {
  display: flex;
  justify-content: flex-end;
  width: 100%;
}

.filter-hidden-label {
  visibility: hidden;
}

.filter-reset-button {
  width: 100%;
  min-width: 82px;
  border-radius: 4px;
  padding: 0 14px;
}

:deep(.filter-item .n-input),
:deep(.filter-item .n-base-selection),
:deep(.filter-action-item .n-button) {
  width: 100%;
}
</style>
