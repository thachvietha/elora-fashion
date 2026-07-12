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
  NRadio,
  NRadioGroup,
  NSpace,
  NSwitch,
  NTag,
  NTooltip,
} from 'naive-ui'
import { Add, Edit, Reset } from '@vicons/carbon'
import {
  addCoAo,
  changeStatusCoAo,
  getAllCoAo,
  getDetailCoAo,
  updateCoAo,
  type CoAoResponse,
} from '@/service/api/admin/coao'
import { createAttributeNameRules } from '@/utils/product-validation'

const loading = ref(false)
const tableData = ref<CoAoResponse[]>([])
const totalItems = ref(0)
const currentPage = ref(1)
const pageSize = ref(5)
const filters = reactive({
  tenCoAo: '',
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
const createForm = reactive({ tenCoAo: '' })
const updateForm = reactive({ id: '', tenCoAo: '' })

const rules: FormRules = {
  tenCoAo: createAttributeNameRules('Tên cổ áo'),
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
  if (filters.tenCoAo.trim()) params.tenCoAo = filters.tenCoAo.trim()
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
    const res = await getAllCoAo(buildQueryParams(page))
    tableData.value = res.items
    totalItems.value = res.totalItems
    currentPage.value = res.currentPage
  } catch (error: any) {
    tableData.value = []
    window.$message.error(error.message || 'Không thể tải danh sách cổ áo')
  } finally {
    loading.value = false
  }
}

watch(() => [filters.tenCoAo, filters.ngayTaoRange, activeTab.value], () => fetchData(1), { deep: true })

function resetFilters() {
  filters.tenCoAo = ''
  filters.ngayTaoRange = null
  activeTab.value = ''
  fetchData(1)
}

function openCreateModal() {
  createForm.tenCoAo = ''
  createVisible.value = true
}

async function handleCreate() {
  await formRef.value?.validate()
  try {
    const res = await addCoAo({ tenCoAo: createForm.tenCoAo.trim() })
    window.$message.success(res.message || 'Tạo cổ áo thành công')
    createVisible.value = false
    fetchData(1)
  } catch (error: any) {
    window.$message.error(error.message || 'Không thể tạo cổ áo')
  }
}

async function openUpdate(row: CoAoResponse) {
  updateVisible.value = true
  updateLoading.value = true
  updateForm.id = row.id
  updateForm.tenCoAo = row.tenCoAo
  try {
    const detail = await getDetailCoAo(row.id)
    updateForm.id = detail.id
    updateForm.tenCoAo = detail.tenCoAo
  } catch (error: any) {
    window.$message.error(error.message || 'Không thể tải thông tin cổ áo')
    updateVisible.value = false
  } finally {
    updateLoading.value = false
  }
}

async function handleUpdate() {
  await formRef.value?.validate()
  try {
    const res = await updateCoAo(updateForm.id, { tenCoAo: updateForm.tenCoAo.trim() })
    window.$message.success(res.message || 'Cập nhật cổ áo thành công')
    updateVisible.value = false
    fetchData(currentPage.value)
  } catch (error: any) {
    window.$message.error(error.message || 'Không thể cập nhật cổ áo')
  }
}

async function handleChangeStatus(row: CoAoResponse) {
  const currentStatusText = row.trangThai === 0 ? 'Ngừng hoạt động' : 'Hoạt động'
  window.$dialog?.warning({
    title: 'Xác nhận thay đổi trạng thái',
    content: `Bạn có chắc chắn muốn đổi trạng thái cổ áo "${row.tenCoAo}" sang "${currentStatusText}"?`,
    positiveText: 'Xác nhận',
    negativeText: 'Hủy',
    onPositiveClick: async () => {
      try {
        const res = await changeStatusCoAo(row.id)
        window.$message.success(res.message || 'Đổi trạng thái cổ áo thành công')
        fetchData(currentPage.value)
      } catch (error: any) {
        window.$message.error(error.message || 'Không thể đổi trạng thái cổ áo')
      }
    },
  })
}


const columns = [
  { title: 'STT', key: 'orderNumber', align: 'center', titleAlign: 'center', width: 80, render: (row: CoAoResponse) => row.orderNumber },
  {
    title: 'Mã cổ áo',
    key: 'maCoAo',
    align: 'center',
    titleAlign: 'center',
    width: 150,
    render: (row: CoAoResponse) => <span class="font-semibold text-slate-700">{row.maCoAo}</span>,
  },
  { title: 'Tên cổ áo', key: 'tenCoAo', align: 'center', titleAlign: 'center', minWidth: 220, render: (row: CoAoResponse) => row.tenCoAo },
  {
    title: 'Trạng thái',
    key: 'trangThai',
    align: 'center',
    titleAlign: 'center',
    width: 160,
    render: (row: CoAoResponse) => (
      <NTag type={row.trangThai === 0 ? 'success' : 'default'} round bordered={false}>
        {statusLabel(row.trangThai)}
      </NTag>
    ),
  },
  { title: 'Ngày tạo', key: 'ngayTao', align: 'center', titleAlign: 'center', width: 160, render: (row: CoAoResponse) => formatDate(row.ngayTao) },
  {
    title: 'Hành động',
    key: 'actions',
    align: 'center',
    titleAlign: 'center',
    width: 180,
    render: (row: CoAoResponse) => (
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
            default: () => 'Cập nhật cổ áo'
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
      <!-- Top Actions -->
      <div class="mb-2">
        <h1 class="text-2xl font-bold text-gray-800 tracking-tight m-0">
          Quản lý sản phẩm / Cổ áo
        </h1>
      </div>

      <!-- Filter Card -->
      <NCard title="Bộ lọc tìm kiếm" class="shadow-sm border-none rounded-xl mb-4">
        
        <NForm label-placement="top" :show-feedback="false">
          <div class="grid grid-cols-1 md:grid-cols-[1fr_1fr_auto] gap-4 mb-4 items-start">
            <NFormItem label="Tên cổ áo">
              <NInput v-model:value="filters.tenCoAo" clearable placeholder="Tìm kiếm cổ áo..." />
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

      <!-- Table Card -->
      <NCard class="shadow-sm border-none rounded-xl">
        <div class="mb-6 flex items-start gap-3 flex-col">
          <div class="flex items-center gap-2 w-full">
            <div class="w-8 h-8 rounded-lg bg-orange-50 flex items-center justify-center text-[#A88148]">
              <icon-park-outline-file-editing />
            </div>
            <div>
              <h2 class="text-base font-bold text-gray-800 m-0">
                Danh sách cổ áo
              </h2>
              <p class="text-xs text-gray-500 m-0">
                Lọc nhanh theo trạng thái
              </p>
            </div>

            <div class="ml-auto flex items-center gap-2">
              <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
            <template #trigger>
              <NButton
                color="#A88148"
                style="border-radius: 6px; font-weight: 600; padding: 0 20px; font-size: 15px; height: 34px;"
                @click="openCreateModal">
                <template #icon>
                  <NIcon><Add /></NIcon>
                </template>
              </NButton>
            </template>
            <span>Tạo mới</span>
          </NTooltip>
            </div>
          </div>

          <div class="flex flex-wrap items-center w-full gap-3 mt-2">
            <!-- Tabs -->
            <button v-for="tab in tabs" :key="String(tab.value)"
              class="px-5 py-1.5 rounded-full text-[13px] font-medium transition-all duration-200 border cursor-pointer relative"
              :class="activeTab === tab.value ? 'bg-[#A88148] text-white border-[#A88148] shadow-md' : 'bg-white text-gray-500 border-gray-200 hover:border-gray-300'"
              @click="activeTab = tab.value">
              {{ tab.label }}
            </button>
          </div>
        </div>

        <NSpace vertical size="large">
          <NDataTable
            :columns="columns"
            :data="tableData"
            :loading="loading"
            bordered
            striped
            size="small"
            :single-line="false"
            remote
          />

          <div class="flex items-center justify-between w-full">
            <!-- Trái: tổng số -->
            <span class="text-sm text-gray-500">Tổng {{ totalItems }} cổ áo</span>

            <!-- Giữa: số trang -->
            <NPagination
              v-model:page="currentPage"
              :page-count="Math.ceil(totalItems / pageSize)"
              :page-size="pageSize"
              :page-slot="7"
              :show-size-picker="false"
              @update:page="fetchData"
            />

            <!-- Phải: chọn số phần tử / trang -->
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
              @update:value="(size: number) => { pageSize = size; fetchData(1) }"
            />
          </div>
        </NSpace>
      </NCard>
    </NSpace>

    <NModal
      v-model:show="createVisible"
      preset="card"
      title="Thêm mới cổ áo"
      :style="{ width: '380px', maxWidth: 'calc(100vw - 32px)' }"
    >
      <NForm ref="formRef" :model="createForm" :rules="rules" label-placement="top">
        <NFormItem label="Tên cổ áo" path="tenCoAo">
          <NInput v-model:value="createForm.tenCoAo" placeholder="Nhập tên cổ áo" />
        </NFormItem>
      </NForm>
      <template #footer>
        <NSpace justify="end">
          <NButton @click="createVisible = false">Đóng</NButton>
          <NButton
            type="primary"
            @click="handleCreate">
            Thêm mới
          </NButton>
        </NSpace>
      </template>
    </NModal>

    <NModal
      v-model:show="updateVisible"
      preset="card"
      title="Cập nhật cổ áo"
      :style="{ width: '380px', maxWidth: 'calc(100vw - 32px)' }"
    >
      <NForm ref="formRef" :model="updateForm" :rules="rules" label-placement="top">
        <NFormItem label="Tên cổ áo" path="tenCoAo">
          <NInput
            v-model:value="updateForm.tenCoAo"
            :loading="updateLoading"
            placeholder="Nhập tên cổ áo"
            clearable
          />
        </NFormItem>
      </NForm>
      <template #footer>
        <NSpace justify="end">
          <NButton @click="updateVisible = false">Đóng</NButton>
          <NButton
            type="primary"
            :loading="updateLoading"
            @click="handleUpdate">
            Cập nhật
          </NButton>
        </NSpace>
      </template>
    </NModal>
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

:deep(.n-switch.n-switch--active .n-switch__rail) {
  background-color: #a98248;
}
</style>
