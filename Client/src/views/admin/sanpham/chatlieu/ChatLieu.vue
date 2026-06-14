<script setup lang="tsx">
import { onMounted, reactive, ref, watch } from 'vue'
import dayjs from 'dayjs'
import type { DataTableColumns, FormInst, FormRules } from 'naive-ui'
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
import { Add, Edit, Reset, DocumentExport } from '@vicons/carbon'
import {
  addChatLieu,
  changeStatusChatLieu,
  exportChatLieu,
  getAllChatLieu,
  getDetailChatLieu,
  updateChatLieu,
  type ChatLieuResponse,
} from '@/service/api/admin/chatlieu'
import { createAttributeNameRules, normalizeProductName } from '@/utils/product-validation'

const loading = ref(false)
const tableData = ref<ChatLieuResponse[]>([])
const totalItems = ref(0)
const currentPage = ref(1)
const pageSize = ref(5)

const filters = reactive({
  tenChatLieu: '',
  ngayTaoRange: null as [number, number] | null,
})

// Tabs for status filter
const activeTab = ref<number | null>(null)
const tabs = [
  { label: 'Tất cả', value: null },
  { label: 'Hoạt động', value: 0 },
  { label: 'Ngừng hoạt động', value: 1 },
]

const createVisible = ref(false)
const updateVisible = ref(false)
const updateLoading = ref(false)
const formRef = ref<FormInst | null>(null)
const createForm = reactive({ tenChatLieu: '' })
const updateForm = reactive({ id: '', tenChatLieu: '' })

const rules: FormRules = {
  tenChatLieu: createAttributeNameRules('Tên chất liệu'),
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
  if (filters.tenChatLieu.trim()) params.tenChatLieu = filters.tenChatLieu.trim()
  if (activeTab.value !== null) params.trangThai = activeTab.value
  if (filters.ngayTaoRange) {
    params.ngayTaoTu = dayjs(filters.ngayTaoRange[0]).format('YYYY-MM-DD')
    params.ngayTaoDen = dayjs(filters.ngayTaoRange[1]).format('YYYY-MM-DD')
  }
  return params
}

async function fetchData(page = 1) {
  loading.value = true
  try {
    const res = await getAllChatLieu(buildQueryParams(page))
    tableData.value = res.items
    totalItems.value = res.totalItems
    currentPage.value = res.currentPage
  } catch (error: any) {
    tableData.value = []
    window.$message.error(error.message || 'Không thể tải danh sách chất liệu')
  } finally {
    loading.value = false
  }
}

watch(
  () => [filters.tenChatLieu, filters.ngayTaoRange, activeTab.value],
  () => {
    fetchData(1)
  }
)

function resetFilters() {
  filters.tenChatLieu = ''
  filters.ngayTaoRange = null
  activeTab.value = null
  fetchData(1)
}

function openCreateModal() {
  createForm.tenChatLieu = ''
  createVisible.value = true
}

async function handleCreate() {
  createForm.tenChatLieu = normalizeProductName(createForm.tenChatLieu)
  await formRef.value?.validate()
  try {
    const res = await addChatLieu({ tenChatLieu: createForm.tenChatLieu })
    window.$message.success(res.message || 'Tạo chất liệu thành công')
    createVisible.value = false
    fetchData(1)
  } catch (error: any) {
    window.$message.error(error.message || 'Không thể tạo chất liệu')
  }
}

async function openUpdate(row: ChatLieuResponse) {
  updateVisible.value = true
  updateLoading.value = true
  updateForm.id = row.id
  updateForm.tenChatLieu = row.tenChatLieu
  try {
    const detail = await getDetailChatLieu(row.id)
    updateForm.id = detail.id
    updateForm.tenChatLieu = detail.tenChatLieu
  } catch (error: any) {
    window.$message.error(error.message || 'Không thể tải thông tin chất liệu')
    updateVisible.value = false
  } finally {
    updateLoading.value = false
  }
}

async function handleUpdate() {
  updateForm.tenChatLieu = normalizeProductName(updateForm.tenChatLieu)
  await formRef.value?.validate()
  try {
    const res = await updateChatLieu(updateForm.id, { tenChatLieu: updateForm.tenChatLieu })
    window.$message.success(res.message || 'Cập nhật chất liệu thành công')
    updateVisible.value = false
    fetchData(currentPage.value)
  } catch (error: any) {
    window.$message.error(error.message || 'Không thể cập nhật chất liệu')
  }
}

async function handleExportExcel() {
  try {
    const res = await exportChatLieu(buildQueryParams())
    const blob = new Blob([res.data])
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `danh_sach_chat_lieu_${dayjs().format('YYYYMMDD_HHmmss')}.xlsx`
    document.body.appendChild(link)
    link.click()
    link.remove()
    window.URL.revokeObjectURL(url)
    window.$message.success('Xuất Excel thành công')
  } catch (error: any) {
    window.$message.error(error.message || 'Không thể xuất Excel')
  }
}

async function handleChangeStatus(row: ChatLieuResponse) {
  try {
    const res = await changeStatusChatLieu(row.id)
    window.$message.success(res.message || 'Đổi trạng thái chất liệu thành công')
    fetchData(currentPage.value)
  } catch (error: any) {
    window.$message.error(error.message || 'Không thể đổi trạng thái chất liệu')
  }
}

const columns: DataTableColumns<ChatLieuResponse> = [
  {
    title: 'STT',
    key: 'orderNumber',
    align: 'center',
    width: 80,
    render: (row: ChatLieuResponse) => row.orderNumber,
  },
  {
    title: 'Mã chất liệu',
    key: 'maChatLieu',
    align: 'center',
    width: 160,
    render: (row: ChatLieuResponse) => (
      <span class="font-semibold text-slate-700">{row.maChatLieu}</span>
    ),
  },
  {
    title: 'Tên chất liệu',
    key: 'tenChatLieu',
    align: 'center',
    minWidth: 220,
    render: (row: ChatLieuResponse) => row.tenChatLieu,
  },
  {
    title: 'Trạng thái',
    key: 'trangThai',
    align: 'center',
    width: 160,
    render: (row: ChatLieuResponse) => (
      <NTag
        type={row.trangThai === 0 ? 'success' : 'default'}
        round
        bordered={false}
      >
        {statusLabel(row.trangThai)}
      </NTag>
    ),
  },
  {
    title: 'Ngày tạo',
    key: 'ngayTao',
    align: 'center',
    width: 160,
    render: (row: ChatLieuResponse) => formatDate(row.ngayTao),
  },
  {
    title: 'Hành động',
    key: 'actions',
    align: 'center',
    width: 180,
    render: (row: ChatLieuResponse) => (
      <NSpace justify="center" align="center" size="small">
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
            default: () => 'Cập nhật',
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
          Quản lý sản phẩm / Chất liệu
        </h1>
      </div>

      <!-- Filter Card -->
      <NCard title="Bộ lọc tìm kiếm" class="shadow-sm border-none rounded-xl mb-4">
        <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 14px; margin-bottom: 14px">
          <NInput v-model:value="filters.tenChatLieu" clearable placeholder="Tìm kiếm chất liệu..." />
          <NDatePicker
            v-model:value="filters.ngayTaoRange"
            type="daterange"
            clearable
            format="dd/MM/yyyy"
            start-placeholder="Ngày tạo từ"
            end-placeholder="Ngày tạo đến"
            style="width: 100%"
          />
        </div>
        <div style="display: flex; justify-content: flex-end; gap: 8px; margin-top: 14px">
          <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
            <template #trigger>
              <NButton
                color="#A88148"
                ghost
                style="border-radius: 6px; font-weight: 600; padding: 0 18px; font-size: 15px; height: 34px;"
                @click="resetFilters">
                <template #icon>
                  <NIcon><Reset /></NIcon>
                </template>
              </NButton>
            </template>
            <span>Đặt lại bộ lọc</span>
          </NTooltip>
        </div>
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
                Danh sách chất liệu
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
                ghost
                style="border-radius: 6px; font-weight: 600; padding: 0 18px; font-size: 15px; height: 34px;"
                @click="handleExportExcel">
                <template #icon>
                  <NIcon><DocumentExport /></NIcon>
                </template>
              </NButton>
            </template>
            <span>Xuất Excel</span>
          </NTooltip>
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
            <button v-for="tab in tabs" :key="tab.value || 'all'"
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
          />

          <div class="flex items-center justify-between w-full">
            <!-- Trái: tổng số -->
            <span class="text-sm text-gray-500">Tổng {{ totalItems }} chất liệu</span>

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

    <!-- Create Modal -->
    <NModal
      v-model:show="createVisible"
      preset="card"
      title="Thêm mới chất liệu"
      :style="{ width: '360px', maxWidth: 'calc(100vw - 32px)' }"
    >
      <NForm ref="formRef" :model="createForm" :rules="rules" label-placement="top">
        <NFormItem label="Tên chất liệu" path="tenChatLieu">
          <NInput
            v-model:value="createForm.tenChatLieu"
            placeholder="Nhập tên chất liệu"
            @blur="createForm.tenChatLieu = normalizeProductName(createForm.tenChatLieu)"
          />
        </NFormItem>
      </NForm>
      <template #footer>
        <NSpace justify="end">
          <NButton @click="createVisible = false">Đóng</NButton>
          <NButton type="primary" @click="handleCreate">Thêm mới</NButton>
        </NSpace>
      </template>
    </NModal>

    <!-- Update Modal -->
    <NModal
      v-model:show="updateVisible"
      preset="card"
      title="Cập nhật chất liệu"
      :style="{ width: '360px', maxWidth: 'calc(100vw - 32px)' }"
    >
      <NForm ref="formRef" :model="updateForm" :rules="rules" label-placement="top">
        <NFormItem label="Tên chất liệu" path="tenChatLieu">
          <NInput
            v-model:value="updateForm.tenChatLieu"
            :loading="updateLoading"
            placeholder="Nhập tên chất liệu"
            clearable
            @blur="updateForm.tenChatLieu = normalizeProductName(updateForm.tenChatLieu)"
          />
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
  background-color: #A88148;
}
</style>
