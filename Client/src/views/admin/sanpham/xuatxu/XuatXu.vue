<script setup lang="ts">
import { h, onMounted, reactive, ref, watch } from 'vue'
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
  NRadio,
  NRadioGroup,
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

const loading = ref(false)
const tableData = ref<XuatXuResponse[]>([])
const totalItems = ref(0)
const currentPage = ref(1)
const pageSize = ref(5)

const filters = reactive({
  tenXuatXu: '',
  ngayTaoRange: null as [number, number] | null,
  trangThai: null as number | null,
})

const createVisible = ref(false)
const updateVisible = ref(false)
const updateLoading = ref(false)
const formRef = ref<FormInst | null>(null)
const createForm = reactive({ tenXuatXu: '' })
const updateForm = reactive({ id: '', tenXuatXu: '' })

const rules: FormRules = {
  tenXuatXu: [
    { required: true, message: 'Vui lòng nhập tên xuất xứ', trigger: ['blur', 'input'] },
    { min: 2, max: 100, message: 'Tên xuất xứ phải từ 2 đến 100 ký tự', trigger: ['blur', 'input'] },
  ],
}

function statusLabel(status: number) {
  return status === 0 ? 'Hoạt động' : 'Ngừng hoạt động'
}

function formatDate(value?: number) {
  return value ? dayjs(value).format('DD/MM/YYYY') : '-'
}

async function fetchData(page = 1) {
  loading.value = true
  try {
    const params: any = {
      page,
      size: pageSize.value,
    }

    if (filters.tenXuatXu.trim()) params.tenXuatXu = filters.tenXuatXu.trim()
    if (filters.trangThai !== null) params.trangThai = filters.trangThai
    if (filters.ngayTaoRange) {
      params.ngayTaoTu = dayjs(filters.ngayTaoRange[0]).format('YYYY-MM-DD')
      params.ngayTaoDen = dayjs(filters.ngayTaoRange[1]).format('YYYY-MM-DD')
    }

    const res = await getAllXuatXu(params)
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

watch(
  filters,
  () => {
    fetchData(1)
  },
  { deep: true }
)

function resetFilters() {
  filters.tenXuatXu = ''
  filters.ngayTaoRange = null
  filters.trangThai = null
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
  const params: any = {}
  if (filters.tenXuatXu.trim()) params.tenXuatXu = filters.tenXuatXu.trim()
  if (filters.trangThai !== null) params.trangThai = filters.trangThai
  if (filters.ngayTaoRange) {
    params.ngayTaoTu = dayjs(filters.ngayTaoRange[0]).format('YYYY-MM-DD')
    params.ngayTaoDen = dayjs(filters.ngayTaoRange[1]).format('YYYY-MM-DD')
  }
  return params
}

async function handleExportExcel() {
  try {
    const res = await exportXuatXu(buildExportParams())
    const blob = new Blob([res.data])
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `danh_sach_xuat_xu_${dayjs().format('YYYYMMDD_HHmmss')}.xlsx`
    document.body.appendChild(link)
    link.click()
    link.remove()
    window.URL.revokeObjectURL(url)
    window.$message.success('Xuất Excel thành công')
  } catch (error: any) {
    window.$message.error(error.message || 'Không thể xuất Excel')
  }
}

async function handleChangeStatus(row: XuatXuResponse) {
  try {
    const res = await changeStatusXuatXu(row.id)
    window.$message.success(res.message || 'Đổi trạng thái xuất xứ thành công')
    fetchData(currentPage.value)
  } catch (error: any) {
    window.$message.error(error.message || 'Không thể đổi trạng thái xuất xứ')
  }
}

const columns: DataTableColumns<XuatXuResponse> = [
  {
    title: 'STT',
    key: 'orderNumber',
    align: 'center',
    width: 80,
  },
  {
    title: 'Mã xuất xứ',
    key: 'maXuatXu',
    align: 'center',
    width: 150,
    render: (row) => h('span', { class: 'font-semibold text-slate-700' }, row.maXuatXu),
  },
  {
    title: 'Tên xuất xứ',
    key: 'tenXuatXu',
    align: 'center',
    minWidth: 220,
  },
  {
    title: 'Trạng thái',
    key: 'trangThai',
    align: 'center',
    width: 160,
    render: (row) =>
      h(
        NTag,
        { type: row.trangThai === 0 ? 'success' : 'default', round: true, bordered: false },
        { default: () => statusLabel(row.trangThai) }
      ),
  },
  {
    title: 'Ngày tạo',
    key: 'ngayTao',
    align: 'center',
    width: 160,
    render: (row) => formatDate(row.ngayTao),
  },
  {
    title: 'Hành động',
    key: 'actions',
    align: 'center',
    width: 180,
    render: (row) =>
      h(NSpace, { justify: 'center', align: 'center', size: 12 }, () => [
        h(
          NTooltip,
          {},
        {
          trigger: () =>
              h(
                NButton,
                { quaternary: true, circle: true, size: 'small', onClick: () => openUpdate(row) },
                { icon: () => h(NIcon, null, { default: () => h(Edit) }) }
              ),
            default: () => 'Cập nhật xuất xứ',
          }
        ),
        h(NSwitch, {
          size: 'small',
          value: row.trangThai === 0,
          rubberBand: false,
          onUpdateValue: () => handleChangeStatus(row),
        }),
      ]),
  },
]

onMounted(() => fetchData(1))
</script>

<template>
  <div class="xuat-xu-page">
    <div class="page-header">
      <h1>Quản lý sản phẩm / Xuất xứ</h1>
    </div>

    <NCard class="filter-card" :bordered="false">
      <div class="filter-title">Bộ lọc tìm kiếm</div>
      <div class="filter-grid">
        <NInput v-model:value="filters.tenXuatXu" clearable placeholder="Tìm kiếm xuất xứ..." />
        <NDatePicker
          v-model:value="filters.ngayTaoRange"
          type="daterange"
          clearable
          format="dd/MM/yyyy"
          start-placeholder="Ngày tạo từ"
          end-placeholder="Ngày tạo đến"
        />
        <NRadioGroup v-model:value="filters.trangThai" class="status-radio">
          <NSpace>
            <NRadio :value="null">Tất cả</NRadio>
            <NRadio :value="0">Hoạt động</NRadio>
            <NRadio :value="1">Ngừng hoạt động</NRadio>
          </NSpace>
        </NRadioGroup>
        <NSpace justify="end" class="filter-actions">
          <NButton strong secondary @click="resetFilters">
            <template #icon>
              <NIcon><Reset /></NIcon>
            </template>
            Đặt lại
          </NButton>
          <NButton class="gold-button" @click="openCreateModal">
            <template #icon>
              <NIcon><Add /></NIcon>
            </template>
            Tạo mới
          </NButton>
          <NButton class="gold-button-secondary" @click="handleExportExcel">
            Xuất Excel
          </NButton>
        </NSpace>
      </div>
    </NCard>

    <NCard class="table-card" :bordered="false" content-style="padding: 0">
      <NDataTable
        :columns="columns"
        :data="tableData"
        :loading="loading"
        :bordered="false"
        :single-line="false"
        remote
      />
      <div class="table-footer">
        <div class="page-size">
          Hiển thị <span class="page-size-value">{{ pageSize }}</span> kết quả / trang
        </div>
        <NPagination
          v-model:page="currentPage"
          :page-size="pageSize"
          :item-count="totalItems"
          @update:page="fetchData"
        />
      </div>
    </NCard>

    <NModal
      v-model:show="createVisible"
      preset="card"
      title="Thêm mới xuất xứ"
      :style="{ width: '360px', maxWidth: 'calc(100vw - 32px)' }"
    >
      <NForm ref="formRef" :model="createForm" :rules="rules" label-placement="top">
        <NFormItem label="Tên xuất xứ" path="tenXuatXu">
          <NInput v-model:value="createForm.tenXuatXu" placeholder="Nhập tên xuất xứ (VD: Việt Nam...)" />
        </NFormItem>
      </NForm>
      <template #footer>
        <NSpace justify="end">
          <NButton @click="createVisible = false">Đóng</NButton>
          <NButton class="gold-button" @click="handleCreate">Thêm mới</NButton>
        </NSpace>
      </template>
    </NModal>

    <NModal
      v-model:show="updateVisible"
      preset="card"
      title="Cập nhật xuất xứ"
      :style="{ width: '360px', maxWidth: 'calc(100vw - 32px)' }"
    >
      <NForm ref="formRef" :model="updateForm" :rules="rules" label-placement="top">
        <NFormItem label="Tên xuất xứ" path="tenXuatXu">
          <NInput
            v-model:value="updateForm.tenXuatXu"
            :loading="updateLoading"
            placeholder="Nhập tên xuất xứ"
            clearable
          />
        </NFormItem>
      </NForm>
      <template #footer>
        <NSpace justify="end">
          <NButton @click="updateVisible = false">Đóng</NButton>
          <NButton class="gold-button" :loading="updateLoading" @click="handleUpdate">Cập nhật</NButton>
        </NSpace>
      </template>
    </NModal>
  </div>
</template>

<style scoped>
.xuat-xu-page {
  min-height: 100%;
  padding: 24px;
  background: #f4f6f9;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 18px;
}

.page-header h1 {
  margin: 0;
  color: #111827;
  font-size: 22px;
  font-weight: 800;
}

.filter-card,
.table-card {
  border-radius: 8px;
  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.06);
}

.filter-card {
  margin-bottom: 16px;
}

.filter-title {
  margin-bottom: 14px;
  color: #111827;
  font-size: 15px;
  font-weight: 700;
}

.filter-grid {
  display: grid;
  grid-template-columns: minmax(220px, 1.1fr) minmax(260px, 1.2fr) minmax(280px, auto) auto;
  gap: 14px;
  align-items: center;
}

.status-radio {
  white-space: nowrap;
}

.filter-actions {
  min-width: 190px;
}

.table-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 18px;
  border-top: 1px solid #eef2f7;
}

.page-size {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #475569;
  font-size: 13px;
}

.page-size-value {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 34px;
  height: 28px;
  border: 1px solid #e5e7eb;
  border-radius: 6px;
  background: #fff;
  color: #111827;
  font-weight: 600;
}

.gold-button {
  background-color: #a98248;
  border-color: #a98248;
  color: #fff;
  font-weight: 600;
}

.gold-button:hover,
.gold-button:focus {
  background-color: #b89158;
  border-color: #b89158;
  color: #fff;
}

.gold-button:active {
  background-color: #92723f;
  border-color: #92723f;
  color: #fff;
}

.gold-button-secondary {
  background-color: #fff;
  border-color: #a98248;
  color: #a98248;
  font-weight: 600;
}

.gold-button-secondary:hover,
.gold-button-secondary:focus {
  background-color: #fff7ed;
  border-color: #b89158;
  color: #b89158;
}

:deep(.n-switch.n-switch--active .n-switch__rail) {
  background-color: #a98248;
}

@media (max-width: 1100px) {
  .filter-grid {
    grid-template-columns: 1fr 1fr;
  }
}

@media (max-width: 720px) {
  .xuat-xu-page {
    padding: 16px;
  }

  .page-header {
    align-items: flex-start;
    flex-direction: column;
    gap: 8px;
  }

  .filter-grid {
    grid-template-columns: 1fr;
  }

  .table-footer {
    align-items: flex-start;
    flex-direction: column;
    gap: 12px;
  }

}
</style>
