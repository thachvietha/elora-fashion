<script setup lang="tsx">
import { onMounted, reactive, ref, watch } from 'vue'
import dayjs from 'dayjs'
import type { FormInst, FormRules } from 'naive-ui'
import {
  NButton,
  NCard,
  NDataTable,
  NDatePicker,
  NForm,
  NFormItem,
  NIcon,
  NInput,
  NModal,
  NPagination,
  NSelect,
  NSpace,
  NSwitch,
  NTag,
  NTooltip,
} from 'naive-ui'
import { Add, Edit, Reset } from '@vicons/carbon'
import {
  addTayAo,
  changeStatusTayAo,
  getAllTayAo,
  getDetailTayAo,
  updateTayAo,
  type TayAoResponse,
} from '@/service/api/admin/tayao'
import { createAttributeNameRules } from '@/utils/product-validation'

const loading = ref(false)
const tableData = ref<TayAoResponse[]>([])
const totalItems = ref(0)
const currentPage = ref(1)
const pageSize = ref(5)
const filters = reactive({
  tenTayAo: '',
  ngayTaoRange: null as [number, number] | null,
})

const activeTab = ref<number | ''>('')
const tabs = [
  { label: 'Tất cả', value: '' as const },
  { label: 'Hoạt động', value: 0 },
  { label: 'Ngừng hoạt động', value: 1 },
]
const createVisible = ref(false)
const updateVisible = ref(false)
const updateLoading = ref(false)
const formRef = ref<FormInst | null>(null)
const createForm = reactive({ tenTayAo: '' })
const updateForm = reactive({ id: '', tenTayAo: '' })

const rules: FormRules = {
  tenTayAo: createAttributeNameRules('Tên tay áo'),
}

function statusLabel(status: number) {
  return status === 0 ? 'Hoạt động' : 'Ngừng hoạt động'
}

function formatDate(value?: number) {
  return value ? dayjs(value).format('DD/MM/YYYY') : '-'
}

function buildQueryParams(page?: number) {
  const params: any = {}
  if (page) {
    params.page = page
    params.size = pageSize.value
  }
  if (filters.tenTayAo.trim()) params.tenTayAo = filters.tenTayAo.trim()
  if (activeTab.value !== '') params.trangThai = activeTab.value
  if (filters.ngayTaoRange) {
    params.ngayTaoTu = dayjs(filters.ngayTaoRange[0]).format('YYYY-MM-DD')
    params.ngayTaoDen = dayjs(filters.ngayTaoRange[1]).format('YYYY-MM-DD')
  }
  return params
}

async function fetchData(page = 1) {
  loading.value = true
  try {
    const res = await getAllTayAo(buildQueryParams(page))
    tableData.value = res.items
    totalItems.value = res.totalItems
    currentPage.value = res.currentPage
  } catch (error: any) {
    tableData.value = []
    window.$message.error(error.message || 'Không thể tải danh sách tay áo')
  } finally {
    loading.value = false
  }
}

watch(() => [filters.tenTayAo, filters.ngayTaoRange, activeTab.value], () => fetchData(1), { deep: true })

function resetFilters() {
  filters.tenTayAo = ''
  filters.ngayTaoRange = null
  activeTab.value = ''
  fetchData(1)
}

function openCreateModal() {
  createForm.tenTayAo = ''
  createVisible.value = true
}

async function handleCreate() {
  await formRef.value?.validate()
  try {
    const res = await addTayAo({ tenTayAo: createForm.tenTayAo.trim() })
    window.$message.success(res.message || 'Tạo tay áo thành công')
    createVisible.value = false
    fetchData(1)
  } catch (error: any) {
    window.$message.error(error.message || 'Không thể tạo tay áo')
  }
}

async function openUpdate(row: TayAoResponse) {
  updateVisible.value = true
  updateLoading.value = true
  updateForm.id = row.id
  updateForm.tenTayAo = row.tenTayAo
  try {
    const detail = await getDetailTayAo(row.id)
    updateForm.id = detail.id
    updateForm.tenTayAo = detail.tenTayAo
  } catch (error: any) {
    window.$message.error(error.message || 'Không thể tải thông tin tay áo')
    updateVisible.value = false
  } finally {
    updateLoading.value = false
  }
}

async function handleUpdate() {
  await formRef.value?.validate()
  try {
    const res = await updateTayAo(updateForm.id, { tenTayAo: updateForm.tenTayAo.trim() })
    window.$message.success(res.message || 'Cập nhật tay áo thành công')
    updateVisible.value = false
    fetchData(currentPage.value)
  } catch (error: any) {
    window.$message.error(error.message || 'Không thể cập nhật tay áo')
  }
}

async function handleChangeStatus(row: TayAoResponse) {
  try {
    const res = await changeStatusTayAo(row.id)
    window.$message.success(res.message || 'Đổi trạng thái tay áo thành công')
    fetchData(currentPage.value)
  } catch (error: any) {
    window.$message.error(error.message || 'Không thể đổi trạng thái tay áo')
  }
}

const columns = [
  { title: 'STT', key: 'orderNumber', align: 'center', titleAlign: 'center', width: 80, render: (row: TayAoResponse) => row.orderNumber },
  {
    title: 'Mã tay áo',
    key: 'maTayAo',
    align: 'center',
    titleAlign: 'center',
    width: 150,
    render: (row: TayAoResponse) => <span class="font-semibold text-slate-700">{row.maTayAo}</span>,
  },
  { title: 'Tên tay áo', key: 'tenTayAo', align: 'center', titleAlign: 'center', minWidth: 220, render: (row: TayAoResponse) => row.tenTayAo },
  {
    title: 'Trạng thái',
    key: 'trangThai',
    align: 'center',
    titleAlign: 'center',
    width: 160,
    render: (row: TayAoResponse) => (
      <NTag type={row.trangThai === 0 ? 'success' : 'default'} round bordered={false}>
        {statusLabel(row.trangThai)}
      </NTag>
    ),
  },
  { title: 'Ngày tạo', key: 'ngayTao', align: 'center', titleAlign: 'center', width: 160, render: (row: TayAoResponse) => formatDate(row.ngayTao) },
  {
    title: 'Hành động',
    key: 'actions',
    align: 'center',
    titleAlign: 'center',
    width: 180,
    render: (row: TayAoResponse) => (
      <NSpace justify="center" align="center" size={12}>
        <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
          {{
            trigger: () => (
              <NButton
                size="medium"
                style="background:#f5ecd9;padding:6px 10px;border:none;border-radius:8px;"
                onClick={() => openUpdate(row)}
              >
                <NIcon component={Edit} size="18" color="#A88148" />
              </NButton>
            ),
            default: () => 'Cập nhật tay áo'
          }}
        </NTooltip>
        <NSwitch
          size="small"
          value={row.trangThai === 0}
          rubberBand={false}
          onUpdateValue={() => handleChangeStatus(row)}
        />
      </NSpace>
    ),
  },
]

onMounted(() => fetchData(1))
</script>

<template>
  <div class="dict-page">
    <div class="page-header">
      <h1>Quản lý sản phẩm / Tay áo</h1>
    </div>
    <NCard class="filter-card" :bordered="false">
      <div class="filter-title">Bộ lọc tìm kiếm</div>

      <div class="filter-grid">
        <NInput v-model:value="filters.tenTayAo" clearable placeholder="Tìm kiếm tay áo..." />
        <NDatePicker v-model:value="filters.ngayTaoRange" type="daterange" clearable format="dd/MM/yyyy" start-placeholder="Ngày tạo từ" end-placeholder="Ngày tạo đến" />
        <NSpace justify="end" class="filter-actions">
          <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
            <template #trigger>
              <NButton color="#A88148" style="padding: 0 14px; border-radius: 4px; height: 34px;" @click="resetFilters">
                <template #icon><NIcon><Reset /></NIcon></template>
              </NButton>
            </template>
            Đặt lại bộ lọc
          </NTooltip>
        </NSpace>
      </div>
    </NCard>
    <NCard class="table-card" :bordered="false" content-style="padding: 0">
      <div class="table-toolbar">
        <div>
          <h2>Danh sách tay áo</h2>
          <p>Lọc nhanh theo trạng thái</p>
        </div>
        <NSpace class="table-actions" align="center">
          <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
            <template #trigger>
              <NButton color="#A88148" style="border-radius: 6px; font-weight: 600; padding: 0 18px; height: 34px;" @click="openCreateModal">
                <template #icon><NIcon><Add /></NIcon></template>
              </NButton>
            </template>
            Tạo mới
          </NTooltip>
        </NSpace>
      </div>
      <div class="flex flex-wrap items-center w-full gap-3 mt-3 px-6 pb-4">
        <button
          v-for="tab in tabs"
          :key="String(tab.value)"
          class="px-5 py-1.5 rounded-full text-[13px] font-medium transition-all duration-200 border cursor-pointer relative"
          :class="activeTab === tab.value ? 'bg-[#A88148] text-white border-[#A88148] shadow-md' : 'bg-white text-gray-500 border-gray-200 hover:border-gray-300'"
          @click="activeTab = tab.value">
          {{ tab.label }}
        </button>
      </div>

      <NDataTable :columns="columns" :data="tableData" :loading="loading" bordered striped size="small" :single-line="false" remote />
      <div class="table-footer">
        <span class="text-sm text-gray-500">Tổng {{ totalItems }} tay áo</span>
        <NPagination v-model:page="currentPage" :page-count="Math.ceil(totalItems / pageSize)" :page-size="pageSize" :page-slot="7" :show-size-picker="false" @update:page="fetchData" />
        <NSelect v-model:value="pageSize" :options="[{label:'5 / trang',value:5},{label:'10 / trang',value:10},{label:'20 / trang',value:20},{label:'30 / trang',value:30},{label:'50 / trang',value:50}]" size="small" style="width: 120px;" @update:value="(size: number) => { pageSize = size; fetchData(1) }" />
      </div>
    </NCard>
    <NModal v-model:show="createVisible" preset="card" title="Thêm mới tay áo" :style="{ width: '360px', maxWidth: 'calc(100vw - 32px)' }">
      <NForm ref="formRef" :model="createForm" :rules="rules" label-placement="top">
        <NFormItem label="Tên tay áo" path="tenTayAo">
          <NInput v-model:value="createForm.tenTayAo" placeholder="Nhập tên tay áo" />
        </NFormItem>
      </NForm>
      <template #footer>
        <NSpace justify="end">
          <NButton @click="createVisible = false">Đóng</NButton>
          <NButton style="background-color: #A88148; border-color: #A88148; color: white;" @click="handleCreate">Thêm mới</NButton>
        </NSpace>
      </template>
    </NModal>
    <NModal v-model:show="updateVisible" preset="card" title="Cập nhật tay áo" :style="{ width: '360px', maxWidth: 'calc(100vw - 32px)' }">
      <NForm ref="formRef" :model="updateForm" :rules="rules" label-placement="top">
        <NFormItem label="Tên tay áo" path="tenTayAo">
          <NInput v-model:value="updateForm.tenTayAo" :loading="updateLoading" placeholder="Nhập tên tay áo" clearable />
        </NFormItem>
      </NForm>
      <template #footer>
        <NSpace justify="end">
          <NButton @click="updateVisible = false">Đóng</NButton>
          <NButton style="background-color: #A88148; border-color: #A88148; color: white;" :loading="updateLoading" @click="handleUpdate">Cập nhật</NButton>
        </NSpace>
      </template>
    </NModal>
  </div>
</template>

<style scoped>
.table-toolbar { display: flex; align-items: center; justify-content: space-between; gap: 16px; padding: 18px 24px 12px; }
.table-toolbar h2 { margin: 0; color: #1f2937; font-size: 16px; font-weight: 700; }
.table-toolbar p { margin: 2px 0 0; color: #64748b; font-size: 12px; }
.table-actions { margin-left: auto; }

.dict-page { min-height: 100%; padding: 24px; background: #f4f6f9; }
.page-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 18px; }
.page-header h1 { margin: 0; color: #111827; font-size: 22px; font-weight: 800; }
.filter-card, .table-card { border-radius: 8px; box-shadow: 0 8px 24px rgba(15, 23, 42, 0.06); }
.filter-card { margin-bottom: 16px; }
.filter-title { margin-bottom: 14px; color: #111827; font-size: 15px; font-weight: 700; }
.filter-grid { display: grid; grid-template-columns: minmax(220px, 1fr) minmax(260px, 1fr) auto; gap: 14px; align-items: center; }
.filter-actions { display: flex; gap: 10px; flex-shrink: 0; }
.table-footer { display: flex; align-items: center; justify-content: space-between; padding: 16px 24px; border-top: 1px solid #e5e7eb; }
:deep(.n-card-header__main) { font-size: 16px; font-weight: 600; }
:deep(.n-form-item-label) { font-size: 15px; }
:deep(.n-data-table-th), :deep(.n-data-table-td) { border-right: 1px solid #e5e7eb; font-size: 14px; }
:deep(.n-data-table th:last-child), :deep(.n-data-table td:last-child) { border-right: none; }
:deep(.n-data-table-th__title) { font-size: 14px; font-weight: 600; }
:deep(.n-tag) { font-size: 13px; }
:deep(.n-pagination) { font-size: 14px; }
:deep(.n-base-select-option__content) { font-size: 14px; }
:deep(.n-switch.n-switch--active .n-switch__rail) { background-color: #a98248; }
@media (max-width: 1100px) { .filter-grid { grid-template-columns: 1fr 1fr; } }
@media (max-width: 720px) { .dict-page { padding: 16px; } .page-header { align-items: flex-start; flex-direction: column; gap: 8px; } .filter-grid { grid-template-columns: 1fr; } .table-footer { align-items: flex-start; flex-direction: column; gap: 12px; } }
</style>
