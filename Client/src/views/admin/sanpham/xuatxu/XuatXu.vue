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
  addXuatXu,
  changeStatusXuatXu,
  exportXuatXu,
  getAllXuatXu,
  getDetailXuatXu,
  updateXuatXu,
  type XuatXuResponse,
} from '@/service/api/admin/xuatxu'
import { createAttributeNameRules } from '@/utils/product-validation'

const loading = ref(false)
const tableData = ref<XuatXuResponse[]>([])
const totalItems = ref(0)
const currentPage = ref(1)
const pageSize = ref(5)

const filters = reactive({
  tenXuatXu: '',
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
const createForm = reactive({ tenXuatXu: '' })
const updateForm = reactive({ id: '', tenXuatXu: '' })

const rules: FormRules = {
  tenXuatXu: createAttributeNameRules('Tên xuất xứ'),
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
  if (filters.tenXuatXu.trim()) params.tenXuatXu = filters.tenXuatXu.trim()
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
    const res = await getAllXuatXu(buildQueryParams(page))
    tableData.value = res.items
    totalItems.value = res.totalItems
    currentPage.value = res.currentPage
  } catch (error: any) {
    tableData.value = []
    window.$message.error(error.message || 'Không thể tải danh sách xuất xứ')
  } finally {
    loading.value = false
  }
}

watch(() => [filters.tenXuatXu, filters.ngayTaoRange, activeTab.value], () => fetchData(1), { deep: true })

function resetFilters() {
  filters.tenXuatXu = ''
  filters.ngayTaoRange = null
  activeTab.value = ''
  fetchData(1)
}

function openCreateModal() {
  createForm.tenXuatXu = ''
  createVisible.value = true
}

async function handleCreate() {
  await formRef.value?.validate()
  try {
    const res = await addXuatXu({ tenXuatXu: createForm.tenXuatXu.trim() })
    window.$message.success(res.message || 'Tạo xuất xứ thành công')
    createVisible.value = false
    fetchData(1)
  } catch (error: any) {
    window.$message.error(error.message || 'Không thể tạo xuất xứ')
  }
}

async function openUpdate(row: XuatXuResponse) {
  updateVisible.value = true
  updateLoading.value = true
  updateForm.id = row.id
  updateForm.tenXuatXu = row.tenXuatXu
  try {
    const detail = await getDetailXuatXu(row.id)
    updateForm.id = detail.id
    updateForm.tenXuatXu = detail.tenXuatXu
  } catch (error: any) {
    window.$message.error(error.message || 'Không thể tải thông tin xuất xứ')
    updateVisible.value = false
  } finally {
    updateLoading.value = false
  }
}

async function handleUpdate() {
  await formRef.value?.validate()
  try {
    const res = await updateXuatXu(updateForm.id, { tenXuatXu: updateForm.tenXuatXu.trim() })
    window.$message.success(res.message || 'Cập nhật xuất xứ thành công')
    updateVisible.value = false
    fetchData(currentPage.value)
  } catch (error: any) {
    window.$message.error(error.message || 'Không thể cập nhật xuất xứ')
  }
}

function buildExportParams() {
  return buildQueryParams()
}



async function handleChangeStatus(row: XuatXuResponse) {
  const currentStatusText = row.trangThai === 0 ? 'Ngừng hoạt động' : 'Hoạt động'
  window.$dialog?.warning({
    title: 'Xác nhận thay đổi trạng thái',
    content: `Bạn có chắc chắn muốn đổi trạng thái xuất xứ "${row.tenXuatXu}" sang "${currentStatusText}"?`,
    positiveText: 'Xác nhận',
    negativeText: 'Hủy',
    onPositiveClick: async () => {
      try {
        const res = await changeStatusXuatXu(row.id)
        window.$message.success(res.message || 'Đổi trạng thái xuất xứ thành công')
        fetchData(currentPage.value)
      } catch (error: any) {
        window.$message.error(error.message || 'Không thể đổi trạng thái xuất xứ')
      }
    },
  })
}


const columns = [
  { title: 'STT', key: 'orderNumber', align: 'center', titleAlign: 'center', width: 80, render: (row: XuatXuResponse) => row.orderNumber },
  {
    title: 'Mã xuất xứ',
    key: 'maXuatXu',
    align: 'center',
    titleAlign: 'center',
    width: 150,
    render: (row: XuatXuResponse) => <span class="font-semibold text-slate-700">{row.maXuatXu}</span>,
  },
  { title: 'Tên xuất xứ', key: 'tenXuatXu', align: 'center', titleAlign: 'center', minWidth: 220, render: (row: XuatXuResponse) => row.tenXuatXu },
  {
    title: 'Trạng thái',
    key: 'trangThai',
    align: 'center',
    titleAlign: 'center',
    width: 160,
    render: (row: XuatXuResponse) => (
      <NTag type={row.trangThai === 0 ? 'success' : 'default'} round bordered={false}>
        {statusLabel(row.trangThai)}
      </NTag>
    ),
  },
  { title: 'Ngày tạo', key: 'ngayTao', align: 'center', titleAlign: 'center', width: 160, render: (row: XuatXuResponse) => formatDate(row.ngayTao) },
  {
    title: 'Hành động',
    key: 'actions',
    align: 'center',
    titleAlign: 'center',
    width: 180,
    render: (row: XuatXuResponse) => (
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
            default: () => 'Cập nhật xuất xứ'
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
  <div class="flex flex-col p-4 bg-gray-50">
    <NSpace vertical size="large">
      <div class="mb-2">
        <h1 class="text-2xl font-bold text-gray-800 tracking-tight m-0">Quản lý sản phẩm / Xuất xứ</h1>
      </div>

      <NCard title="Bộ lọc tìm kiếm" class="shadow-sm border-none rounded-xl mb-4">
        <NForm label-placement="top" :show-feedback="false">
          <div class="grid grid-cols-1 md:grid-cols-[1fr_1fr_auto] gap-4 mb-4 items-start">
            <NFormItem label="Tên xuất xứ">
              <NInput v-model:value="filters.tenXuatXu" clearable placeholder="Tìm kiếm xuất xứ..." />
            </NFormItem>
            <NFormItem label="Ngày tạo">
              <NDatePicker
                v-model:value="filters.ngayTaoRange"
                type="daterange"
                clearable
                format="dd/MM/yyyy"
                start-placeholder="Ngày tạo từ"
                end-placeholder="Ngày tạo đến"
                style="width: 100%"
              />
            </NFormItem>
            <NFormItem label=" ">
              <div style="display: flex; justify-content: flex-end; width: 100%;">
                <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
                  <template #trigger>
                    <NButton
                      color="#A88148"
                      style="padding: 0 14px; border-radius: 4px; height: 34px; width: 100%;"
                      @click="resetFilters">
                      <template #icon>
                        <NIcon color="white"><Reset /></NIcon>
                      </template>
                    </NButton>
                  </template>
                  <span>Làm mới bộ lọc</span>
                </NTooltip>
              </div>
            </NFormItem>
          </div>
        </NForm>
      </NCard>

      <NCard class="shadow-sm border-none rounded-xl">
        <div class="mb-6 flex items-start gap-3 flex-col">
          <div class="flex items-center gap-2 w-full">
            <div class="w-8 h-8 rounded-lg bg-orange-50 flex items-center justify-center text-[#A88148]">
              <icon-park-outline-file-editing />
            </div>
            <div>
              <h2 class="text-base font-bold text-gray-800 m-0">Danh sách xuất xứ</h2>
              <p class="text-xs text-gray-500 m-0">Lọc nhanh theo trạng thái</p>
            </div>
            <div class="ml-auto flex items-center gap-2">
              <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
                <template #trigger>
                  <NButton color="#A88148" style="border-radius: 6px; font-weight: 600; padding: 0 20px; font-size: 15px; height: 34px;" @click="openCreateModal">
                    <template #icon><NIcon><Add /></NIcon></template>
                  </NButton>
                </template>
                <span>Tạo mới</span>
              </NTooltip>
            </div>
          </div>
          <div class="flex flex-wrap items-center w-full gap-3 mt-2">
            <button v-for="tab in tabs" :key="tab.value !== null ? String(tab.value) : 'all'" class="px-5 py-1.5 rounded-full text-[13px] font-medium transition-all duration-200 border cursor-pointer relative" :class="activeTab === tab.value ? 'bg-[#A88148] text-white border-[#A88148] shadow-md' : 'bg-white text-gray-500 border-gray-200 hover:border-gray-300'" @click="activeTab = tab.value">
              {{ tab.label }}
            </button>
          </div>
        </div>

        <NSpace vertical size="large">
          <NDataTable :columns="columns" :data="tableData" :loading="loading" bordered striped size="small" :single-line="false" remote />
          <div class="flex items-center justify-between w-full">
            <span class="text-sm text-gray-500">Tổng {{ totalItems }} xuất xứ</span>
            <NPagination v-model:page="currentPage" :page-count="Math.ceil(totalItems / pageSize)" :page-size="pageSize" :page-slot="7" :show-size-picker="false" @update:page="fetchData" />
            <NSelect v-model:value="pageSize" :options="[{label:'5 / trang',value:5},{label:'10 / trang',value:10},{label:'20 / trang',value:20},{label:'30 / trang',value:30},{label:'50 / trang',value:50}]" size="small" style="width: 120px;" @update:value="(size: number) => { pageSize = size; fetchData(1) }" />
          </div>
        </NSpace>
      </NCard>
    </NSpace>

    <NModal v-model:show="createVisible" preset="card" title="Thêm mới xuất xứ" :style="{ width: '380px', maxWidth: 'calc(100vw - 32px)' }">
      <NForm ref="formRef" :model="createForm" :rules="rules" label-placement="top">
        <NFormItem label="Tên xuất xứ" path="tenXuatXu">
          <NInput v-model:value="createForm.tenXuatXu" placeholder="Nhập tên xuất xứ" />
        </NFormItem>
      </NForm>
      <template #footer>
        <NSpace justify="end">
          <NButton @click="createVisible = false">Đóng</NButton>
          <NButton type="primary" @click="handleCreate">Thêm mới</NButton>
        </NSpace>
      </template>
    </NModal>

    <NModal v-model:show="updateVisible" preset="card" title="Cập nhật xuất xứ" :style="{ width: '380px', maxWidth: 'calc(100vw - 32px)' }">
      <NForm ref="formRef" :model="updateForm" :rules="rules" label-placement="top">
        <NFormItem label="Tên xuất xứ" path="tenXuatXu">
          <NInput v-model:value="updateForm.tenXuatXu" :loading="updateLoading" placeholder="Nhập tên xuất xứ" clearable />
        </NFormItem>
      </NForm>
      <template #footer>
        <NSpace justify="end">
          <NButton @click="updateVisible = false">Đóng</NButton>
          <NButton type="primary" :loading="updateLoading" @click="handleUpdate">Cập nhật</NButton>
        </NSpace>
      </template>
    </NModal>
  </div>
</template>

<style scoped>
:deep(.n-card-header__main) { font-size: 16px; font-weight: 600; }
:deep(.n-form-item-label) { font-size: 15px; }
:deep(.n-data-table-th), :deep(.n-data-table-td) { border-right: 1px solid #e5e7eb; font-size: 14px; }
:deep(.n-data-table th:last-child), :deep(.n-data-table td:last-child) { border-right: none; }
:deep(.n-data-table-th__title) { font-size: 14px; font-weight: 600; }
:deep(.n-tag) { font-size: 13px; }
:deep(.n-pagination) { font-size: 14px; }
:deep(.n-base-select-option__content) { font-size: 14px; }
:deep(.n-switch.n-switch--active .n-switch__rail) { background-color: #a98248; }
</style>
