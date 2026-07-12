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
  const currentStatusText = row.trangThai === 0 ? 'Ngừng hoạt động' : 'Hoạt động'
  window.$dialog?.warning({
    title: 'Xác nhận thay đổi trạng thái',
    content: `Bạn có chắc chắn muốn đổi trạng thái tay áo "${row.tenTayAo}" sang "${currentStatusText}"?`,
    positiveText: 'Xác nhận',
    negativeText: 'Hủy',
    onPositiveClick: async () => {
      try {
        const res = await changeStatusTayAo(row.id)
        window.$message.success(res.message || 'Đổi trạng thái tay áo thành công')
        fetchData(currentPage.value)
      } catch (error: any) {
        window.$message.error(error.message || 'Không thể đổi trạng thái tay áo')
      }
    },
  })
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
  <div class="flex flex-col p-4 bg-gray-50">
    <NSpace vertical size="large">
      <!-- Top Actions -->
      <div class="mb-2">
        <h1 class="text-2xl font-bold text-gray-800 tracking-tight m-0">
          Quản lý sản phẩm / Tay áo
        </h1>
      </div>

      <!-- Filter Card -->
      <NCard title="Bộ lọc tìm kiếm" class="shadow-sm border-none rounded-xl mb-4">
        
        <NForm label-placement="top" :show-feedback="false">
          <div class="grid grid-cols-1 md:grid-cols-[1fr_1fr_auto] gap-4 mb-4 items-start">
            <NFormItem label="Tên tay áo">
              <NInput v-model:value="filters.tenTayAo" clearable placeholder="Tìm kiếm tay áo..." />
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
                Danh sách tay áo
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
            <span class="text-sm text-gray-500">Tổng {{ totalItems }} tay áo</span>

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
      title="Thêm mới tay áo"
      :style="{ width: '380px', maxWidth: 'calc(100vw - 32px)' }"
    >
      <NForm ref="formRef" :model="createForm" :rules="rules" label-placement="top">
        <NFormItem label="Tên tay áo" path="tenTayAo">
          <NInput v-model:value="createForm.tenTayAo" placeholder="Nhập tên tay áo" />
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
      title="Cập nhật tay áo"
      :style="{ width: '380px', maxWidth: 'calc(100vw - 32px)' }"
    >
      <NForm ref="formRef" :model="updateForm" :rules="rules" label-placement="top">
        <NFormItem label="Tên tay áo" path="tenTayAo">
          <NInput
            v-model:value="updateForm.tenTayAo"
            :loading="updateLoading"
            placeholder="Nhập tên tay áo"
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
