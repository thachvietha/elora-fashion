<script setup lang="ts">
import { h, onMounted, reactive, ref, watch } from 'vue'
import type { DataTableColumns } from 'naive-ui'
import { useBoolean } from '@/hooks'
import {
  NButton,
  NInput,
  NPopconfirm,
  NSelect,
  NSpace,
  NTag,
  NTooltip,
  NSwitch,
  NIcon,
} from 'naive-ui'
import { getAllCaLam, changeStatusCaLam } from '@/service/api/admin/calam'
import type { CaLamResponse } from '@/service/api/admin/calam'
import { EditTwo } from '@icon-park/vue-next'
import ModalCauHinh from './components/TableModal.vue'

const { bool: loading, setTrue: startLoading, setFalse: endLoading } = useBoolean(false)

const PRIMARY = '#A88148'

const initialModel = {
  maOrTen: '',
  trangThai: null as number | null,
}

const model = reactive({ ...initialModel })

const listData = ref<CaLamResponse[]>([])
const totalItems = ref(0)
const currentPage = ref(1)
const pageSize = ref(5)

// Modal state
const showModal = ref(false)
const modalType = ref<'add' | 'edit'>('add')
const modalData = ref<CaLamResponse | null>(null)

const statusOptions = [
  { label: 'Tất cả', value: null },
  { label: 'Hoạt động', value: 0 },
  { label: 'Ngưng hoạt động', value: 1 },
]

async function fetchCaLam(page = 1) {
  startLoading()
  try {
    const params: any = { page, size: pageSize.value }
    if (model.maOrTen) params.maOrTen = model.maOrTen
    if (model.trangThai !== null) params.trangThai = model.trangThai
    const res = await getAllCaLam(params)
    listData.value = res.items
    totalItems.value = res.totalItems
    currentPage.value = res.currentPage
  } catch (error: any) {
    window.$message.error(error.message || 'Không thể tải danh sách ca làm')
    listData.value = []
  } finally {
    endLoading()
  }
}

watch(model, () => fetchCaLam(1), { deep: true })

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

const columns: DataTableColumns<CaLamResponse> = [
  {
    title: 'STT',
    width: 70,
    align: 'center',
    titleAlign: 'center',
    key: 'orderNumber',
    render: (row) => row.orderNumber,
  },
  {
    title: 'Mã ca làm',
    width: 160,
    align: 'center',
    titleAlign: 'center',
    key: 'maCaLam',
    render: (row) => h('span', { class: 'font-medium text-gray-700' }, row.maCaLam || '-'),
  },
  {
    title: 'Tên ca làm',
    align: 'center',
    titleAlign: 'center',
    key: 'tenCaLam',
    render: (row) =>
      row.maMau
        ? h(
            NTag,
            {
              color: { color: row.maMau, textColor: '#fff' },
              bordered: false,
              style: 'padding: 4px 14px; border-radius: 6px; font-size: 13px; font-weight: 500;',
            },
            { default: () => row.tenCaLam || '-' }
          )
        : h('span', { class: 'font-medium text-gray-700' }, row.tenCaLam || '-'),
  },
  {
    title: 'Thời gian',
    align: 'center',
    titleAlign: 'center',
    key: 'thoiGian',
    render: (row) =>
      h(
        'span',
        { class: 'text-gray-500' },
        row.thoiGianBatDau != null && row.thoiGianKetThuc != null
          ? `${row.thoiGianBatDau} - ${row.thoiGianKetThuc}`
          : '-'
      ),
  },
  {
    title: 'Trạng thái',
    align: 'center',
    titleAlign: 'center',
    key: 'trangThai',
    render: (row) => {
      const isActive = row.trangThai === 0
      return h(
        NTag,
        {
          round: true,
          size: 'small',
          style: isActive
            ? 'background:#dcfce7; color:#16a34a; border:none; padding: 0 12px;'
            : 'background:#fee2e2; color:#dc2626; border:none; padding: 0 12px;',
        },
        { default: () => (isActive ? 'Hoạt động' : 'Ngưng hoạt động') }
      )
    },
  },
  {
    title: 'Thao tác',
    align: 'center',
    titleAlign: 'center',
    width: 140,
    key: 'actions',
    render: (row: CaLamResponse) =>
      h(NSpace, { justify: 'center', align: 'center', size: 'small' }, () => [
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
                  size: 'medium',
                  style: 'background:#f5ecd9; padding:6px 10px; border:none; border-radius:8px;',
                  onClick: (e: MouseEvent) => { e.stopPropagation(); handleEdit(row) },
                },
                { default: () => h(NIcon, null, () => h(EditTwo, { theme: 'outline', size: 18, fill: PRIMARY })) }
              ),
          }
        ),
        // Switch trạng thái
        h(
          NTooltip,
          { trigger: 'hover', style: '--n-color: #A88148; background-color: #A88148; color: white;' },
          {
            default: () => 'Thay đổi trạng thái',
            trigger: () =>
              h(
                NPopconfirm,
                {
                  positiveText: 'Xác nhận',
                  negativeText: 'Hủy',
                  onPositiveClick: async () => { await handleChangeStatus(row.id) },
                },
                {
                  default: () => 'Bạn có chắc muốn đổi trạng thái?',
                  trigger: () =>
                    h(NSwitch, {
                      size: 'small',
                      value: row.trangThai === 0,
                    }),
                }
              ),
          }
        ),
      ]),
  },
]

onMounted(() => {
  pageSize.value = 5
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
      <!-- Header -->
      <div class="mb-2">
        <h1 class="text-2xl font-bold text-gray-800 tracking-tight m-0">Quản lý ca làm</h1>
      </div>

      <!-- Bộ lọc -->
      <n-card title="Bộ lọc tìm kiếm" class="shadow-sm border-none rounded-xl mb-4">
        <n-form label-placement="top" :model="model" :show-feedback="false">
          <n-grid :cols="24" :x-gap="12" :y-gap="12">
            <n-form-item-gi :span="16" label="Mã hoặc tên ca làm">
              <NInput
                v-model:value="model.maOrTen"
                placeholder="Nhập mã hoặc tên ca làm"
                clearable
              />
            </n-form-item-gi>

            <n-form-item-gi :span="7" label="Trạng thái">
              <n-radio-group v-model:value="model.trangThai">
                <n-space>
                  <n-radio :value="null">Tất cả</n-radio>
                  <n-radio :value="0">Hoạt động</n-radio>
                  <n-radio :value="1">Ngưng hoạt động</n-radio>
                </n-space>
              </n-radio-group>
            </n-form-item-gi>

            <n-form-item-gi :span="1" label=" ">
              <div style="display: flex; justify-content: flex-end; width: 100%;">
                <n-tooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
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
                </n-tooltip>
              </div>
            </n-form-item-gi>
          </n-grid>
        </n-form>
      </n-card>

      <!-- Bảng danh sách -->
      <n-card class="shadow-sm border-none rounded-xl">
        <div class="mb-4 flex items-center gap-3">
          <div
            class="w-8 h-8 rounded-lg bg-orange-50 flex items-center justify-center"
            :style="`color: ${PRIMARY}`"
          >
            <icon-park-outline-schedule />
          </div>
          <div>
            <h2 class="text-base font-bold text-gray-800 m-0">Danh sách ca làm</h2>
            <p class="text-xs text-gray-500 m-0">Quản lý các ca làm việc</p>
          </div>
          <div class="ml-auto">
            <n-tooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
              <template #trigger>
                <n-button
                  color="#A88148"
                  style="border-radius: 6px; font-weight: 600; padding: 0 20px; font-size: 15px; height: 34px;"
                  @click="handleAdd"
                >
                  <template #icon>
                    <icon-park-outline-plus style="color: white; font-size: 18px;" />
                  </template>
                </n-button>
              </template>
              <span>Thêm ca làm mới</span>
            </n-tooltip>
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
          />

          <!-- Phân trang 3 cột -->
          <div class="flex items-center justify-between w-full">
            <span class="text-sm text-gray-500">Tổng {{ totalItems }} ca làm</span>
            <n-pagination
              v-model:page="currentPage"
              :page-count="Math.ceil(totalItems / pageSize)"
              :page-size="pageSize"
              :page-slot="7"
              :show-size-picker="false"
              @update:page="fetchCaLam"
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
      </n-card>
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
</style>
