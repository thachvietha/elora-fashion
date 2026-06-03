<script setup lang="ts">
import { h, onMounted, reactive, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import dayjs from 'dayjs'
import type { DataTableColumns } from 'naive-ui'
import {
  NButton,
  NCard,
  NDataTable,
  NIcon,
  NInput,
  NPagination,
  NRadio,
  NRadioGroup,
  NSelect,
  NSpace,
  NSwitch,
  NTag,
  NTooltip,
} from 'naive-ui'
import { Add, Reset, View, DocumentExport, DocumentImport } from '@vicons/carbon'
import {
  changeStatusSanPham,
  exportSanPham,
  getAllSanPham,
  type SanPhamResponse,
} from '@/service/api/admin/sanpham'
import { getAllChatLieu } from '@/service/api/admin/chatlieu'
import { getAllThuongHieu } from '@/service/api/admin/thuonghieu'
import { getAllXuatXu } from '@/service/api/admin/xuatxu'

const router = useRouter()
const loading = ref(false)
const tableData = ref<SanPhamResponse[]>([])
const totalItems = ref(0)
const currentPage = ref(1)
const pageSize = ref(5)

const chatLieuOptions = ref<Array<{ label: string; value: string }>>([])
const thuongHieuOptions = ref<Array<{ label: string; value: string }>>([])
const xuatXuOptions = ref<Array<{ label: string; value: string }>>([])

const filters = reactive({
  keyword: '',
  chatLieuId: null as string | null,
  thuongHieuId: null as string | null,
  xuatXuId: null as string | null,
  trangThai: null as number | null,
})

function statusLabel(status: number) {
  return status === 0 ? 'Kinh doanh' : 'Ngừng kinh doanh'
}

function buildQueryParams(page?: number) {
  const params: any = {}
  if (page) {
    params.page = page
    params.size = pageSize.value
  }
  if (filters.keyword.trim()) params.keyword = filters.keyword.trim()
  if (filters.chatLieuId) params.chatLieuId = filters.chatLieuId
  if (filters.thuongHieuId) params.thuongHieuId = filters.thuongHieuId
  if (filters.xuatXuId) params.xuatXuId = filters.xuatXuId
  if (filters.trangThai !== null) params.trangThai = filters.trangThai
  return params
}

async function fetchData(page = 1) {
  loading.value = true
  try {
    const res = await getAllSanPham(buildQueryParams(page))
    tableData.value = res.items
    totalItems.value = res.totalItems
    currentPage.value = res.currentPage
  } catch (error: any) {
    tableData.value = []
    window.$message.error(error.message || 'Không thể tải danh sách sản phẩm')
  } finally {
    loading.value = false
  }
}

async function loadDropdownData() {
  try {
    const [chatLieuRes, thuongHieuRes, xuatXuRes] = await Promise.all([
      getAllChatLieu({ page: 1, size: 1000, trangThai: 0 }),
      getAllThuongHieu({ page: 1, size: 1000, trangThai: 0 }),
      getAllXuatXu({ page: 1, size: 1000, trangThai: 0 }),
    ])
    chatLieuOptions.value = chatLieuRes.items.map((item: any) => ({
      label: item.tenChatLieu,
      value: item.id,
    }))
    thuongHieuOptions.value = thuongHieuRes.items.map((item: any) => ({
      label: item.tenThuongHieu,
      value: item.id,
    }))
    xuatXuOptions.value = xuatXuRes.items.map((item: any) => ({
      label: item.tenXuatXu,
      value: item.id,
    }))
  } catch (error: any) {
    window.$message.error('Không thể tải dữ liệu bộ lọc')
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
  filters.keyword = ''
  filters.chatLieuId = null
  filters.thuongHieuId = null
  filters.xuatXuId = null
  filters.trangThai = null
  fetchData(1)
}

async function handleExportExcel() {
  try {
    const res = await exportSanPham(buildQueryParams())
    const blob = new Blob([res.data])
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `danh_sach_san_pham_${dayjs().format('YYYYMMDD_HHmmss')}.xlsx`
    document.body.appendChild(link)
    link.click()
    link.remove()
    window.URL.revokeObjectURL(url)
    window.$message.success('Xuất Excel thành công')
  } catch (error: any) {
    window.$message.error(error.message || 'Không thể xuất Excel')
  }
}

async function handleChangeStatus(row: SanPhamResponse) {
  try {
    const res = await changeStatusSanPham(row.id)
    window.$message.success(res.message || 'Đổi trạng thái sản phẩm thành công')
    fetchData(currentPage.value)
  } catch (error: any) {
    window.$message.error(error.message || 'Không thể đổi trạng thái sản phẩm')
  }
}

function handleAddDetail() {
  router.push('/san-pham/them-chi-tiet')
}

function handleViewAllVariants() {
  router.push('/san-pham-chi-tiet')
}

function handleViewVariants(row: SanPhamResponse) {
  window.$message.info(`Xem toàn bộ biến thể của sản phẩm: ${row.tenSanPham}`)
}

function handleViewDetail(row: SanPhamResponse) {
  router.push(`/san-pham/${row.id}/chi-tiet`)
}

const columns: DataTableColumns<SanPhamResponse> = [
  {
    title: 'STT',
    key: 'orderNumber',
    align: 'center',
    width: 80,
  },
  {
    title: 'Mã sản phẩm',
    key: 'maSanPham',
    align: 'center',
    width: 160,
    render: (row) => h('span', { class: 'font-semibold text-slate-700' }, row.maSanPham),
  },
  {
    title: 'Tên sản phẩm',
    key: 'tenSanPham',
    align: 'center',
    minWidth: 220,
  },
  {
    title: 'Thương hiệu',
    key: 'tenThuongHieu',
    align: 'center',
    width: 160,
    render: (row) => row.tenThuongHieu || '-',
  },
  {
    title: 'Chất liệu',
    key: 'tenChatLieu',
    align: 'center',
    width: 140,
    render: (row) => row.tenChatLieu || '-',
  },
  {
    title: 'Xuất xứ',
    key: 'tenXuatXu',
    align: 'center',
    width: 140,
    render: (row) => row.tenXuatXu || '-',
  },
  {
    title: 'Số lượng tồn',
    key: 'soLuongTon',
    align: 'center',
    width: 140,
    render: (row) => h('span', { class: 'font-semibold text-blue-600' }, row.soLuongTon || 0),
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
                { quaternary: true, circle: true, size: 'small', onClick: () => handleViewDetail(row) },
                { icon: () => h(NIcon, null, { default: () => h(View) }) }
              ),
            default: () => 'Xem chi tiết',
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

onMounted(() => {
  loadDropdownData()
  fetchData(1)
})
</script>

<template>
  <div class="san-pham-page">
    <div class="page-header">
      <h1>Quản lý sản phẩm / Danh sách sản phẩm</h1>
    </div>

    <NCard class="filter-card" :bordered="false">
      <div class="filter-title">Bộ lọc tìm kiếm</div>
      <div class="filter-grid">
        <NInput v-model:value="filters.keyword" clearable placeholder="Tìm theo mã / tên sản phẩm..." />
        <NSelect
          v-model:value="filters.chatLieuId"
          :options="chatLieuOptions"
          clearable
          placeholder="Tất cả chất liệu"
        />
        <NSelect
          v-model:value="filters.thuongHieuId"
          :options="thuongHieuOptions"
          clearable
          placeholder="Tất cả thương hiệu"
        />
        <NSelect
          v-model:value="filters.xuatXuId"
          :options="xuatXuOptions"
          clearable
          placeholder="Tất cả xuất xứ"
        />
      </div>
      <div class="filter-row-2">
        <NRadioGroup v-model:value="filters.trangThai" class="status-radio">
          <NSpace>
            <NRadio :value="null">Tất cả</NRadio>
            <NRadio :value="0">Kinh doanh</NRadio>
            <NRadio :value="1">Ngừng kinh doanh</NRadio>
          </NSpace>
        </NRadioGroup>
        <NSpace justify="end" class="filter-actions">
          <NTooltip>
            <template #trigger>
              <NButton strong secondary @click="resetFilters">
                <template #icon>
                  <NIcon><Reset /></NIcon>
                </template>
              </NButton>
            </template>
            Đặt lại bộ lọc
          </NTooltip>
          <NTooltip>
            <template #trigger>
              <NButton class="gold-button-secondary" @click="handleExportExcel">
                <template #icon>
                  <NIcon><DocumentExport /></NIcon>
                </template>
              </NButton>
            </template>
            Tải Excel
          </NTooltip>
          <NTooltip>
            <template #trigger>
              <NButton class="gold-button-secondary">
                <template #icon>
                  <NIcon><DocumentImport /></NIcon>
                </template>
              </NButton>
            </template>
            Nhập Excel
          </NTooltip>
          <NTooltip>
            <template #trigger>
              <NButton class="gold-button" @click="handleAddDetail">
                <template #icon>
                  <NIcon><Add /></NIcon>
                </template>
              </NButton>
            </template>
            Thêm chi tiết sản phẩm
          </NTooltip>
          <NTooltip>
            <template #trigger>
              <NButton class="gold-button-secondary" @click="handleViewAllVariants">
                <template #icon>
                  <NIcon><View /></NIcon>
                </template>
              </NButton>
            </template>
            Xem toàn bộ biến thể
          </NTooltip>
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
  </div>
</template>

<style scoped>
.san-pham-page {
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
  grid-template-columns: repeat(4, 1fr);
  gap: 14px;
  margin-bottom: 14px;
}

.filter-row-2 {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
}

.status-radio {
  white-space: nowrap;
}

.filter-actions {
  flex: 1;
  justify-content: flex-end;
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

@media (max-width: 1400px) {
  .filter-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 720px) {
  .san-pham-page {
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

  .filter-row-2 {
    flex-direction: column;
    align-items: flex-start;
  }

  .table-footer {
    align-items: flex-start;
    flex-direction: column;
    gap: 12px;
  }
}
</style>
