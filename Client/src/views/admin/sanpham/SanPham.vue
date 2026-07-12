<script setup lang="tsx">
import { onMounted, reactive, ref, watch } from 'vue'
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
  hienThiSoLuongTrangThaiSanPham,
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
})

// Tabs for status filter
const activeTab = ref<number | null>(null)
const tabs = [
  { label: 'Tất cả', value: null },
  { label: 'Kinh doanh', value: 0 },
  { label: 'Ngừng kinh doanh', value: 1 },
]

const statusCounts = ref({
  soLuongKinhDoanh: 0,
  soLuongNgungKinhDoanh: 0,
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
  if (activeTab.value !== null) params.trangThai = activeTab.value
  return params
}

async function fetchData(page = 1) {
  loading.value = true
  try {
    const res = await getAllSanPham(buildQueryParams(page))
    tableData.value = res.items
    totalItems.value = res.totalItems
    currentPage.value = res.currentPage
    fetchStatusCounts()
  } catch (error: any) {
    tableData.value = []
    window.$message.error(error.message || 'Không thể tải danh sách sản phẩm')
  } finally {
    loading.value = false
  }
}

async function fetchStatusCounts() {
  try {
    const params = {
      keyword: filters.keyword.trim() || undefined,
      chatLieuId: filters.chatLieuId || undefined,
      thuongHieuId: filters.thuongHieuId || undefined,
      xuatXuId: filters.xuatXuId || undefined,
    }
    const res = await hienThiSoLuongTrangThaiSanPham(params)
    if (res) {
      statusCounts.value = res
    }
  } catch (error) {
    console.error('Lỗi lấy số lượng trạng thái:', error)
  }
}

const getStatusCount = (value: number | null) => {
  if (!statusCounts.value) return 0
  if (value === null) return (statusCounts.value.soLuongKinhDoanh || 0) + (statusCounts.value.soLuongNgungKinhDoanh || 0)
  if (value === 0) return statusCounts.value.soLuongKinhDoanh || 0
  if (value === 1) return statusCounts.value.soLuongNgungKinhDoanh || 0
  return 0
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
  () => [filters.keyword, filters.chatLieuId, filters.thuongHieuId, filters.xuatXuId, activeTab.value],
  () => {
    fetchData(1)
  }
)

function resetFilters() {
  filters.keyword = ''
  filters.chatLieuId = null
  filters.thuongHieuId = null
  filters.xuatXuId = null
  activeTab.value = null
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
  const currentStatusText = row.trangThai === 0 ? 'Ngừng kinh doanh' : 'Kinh doanh'
  window.$dialog?.warning({
    title: 'Xác nhận thay đổi trạng thái',
    content: `Bạn có chắc chắn muốn đổi trạng thái sản phẩm "${row.tenSanPham}" sang "${currentStatusText}"?`,
    positiveText: 'Xác nhận',
    negativeText: 'Hủy',
    onPositiveClick: async () => {
      try {
        const res = await changeStatusSanPham(row.id)
        window.$message.success(res.message || 'Đổi trạng thái sản phẩm thành công')
        fetchData(currentPage.value)
      } catch (error: any) {
        window.$message.error(error.message || 'Không thể đổi trạng thái sản phẩm')
      }
    },
  })
}


function handleAddDetail() {
  router.push('/san-pham/them-chi-tiet')
}

function handleViewAllVariants() {
  router.push('/san-pham/bien-the')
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
    render: (row: SanPhamResponse) => row.orderNumber,
  },
  {
    title: 'Mã sản phẩm',
    key: 'maSanPham',
    align: 'center',
    width: 160,
    render: (row: SanPhamResponse) => (
      <span class="font-semibold text-slate-700">{row.maSanPham}</span>
    ),
  },
  {
    title: 'Tên sản phẩm',
    key: 'tenSanPham',
    align: 'center',
    minWidth: 220,
    render: (row: SanPhamResponse) => row.tenSanPham,
  },
  {
    title: 'Thương hiệu',
    key: 'tenThuongHieu',
    align: 'center',
    width: 160,
    render: (row: SanPhamResponse) => row.tenThuongHieu || '-',
  },
  {
    title: 'Chất liệu',
    key: 'tenChatLieu',
    align: 'center',
    width: 140,
    render: (row: SanPhamResponse) => row.tenChatLieu || '-',
  },
  {
    title: 'Xuất xứ',
    key: 'tenXuatXu',
    align: 'center',
    width: 140,
    render: (row: SanPhamResponse) => row.tenXuatXu || '-',
  },
  {
    title: 'Số lượng tồn',
    key: 'soLuongTon',
    align: 'center',
    width: 140,
    render: (row: SanPhamResponse) => (
      <span class="font-semibold text">{row.soLuongTon || 0}</span>
    ),
  },
  {
    title: 'Khoảng giá',
    key: 'khoangGia',
    align: 'center',
    width: 200,
    render: (row: SanPhamResponse) => {
      if (!row.minGiaBan && !row.maxGiaBan) return <span class="text-gray-400">-</span>
      const fmt = (v: number) => v.toLocaleString('vi-VN') + '₫'
      if (row.minGiaBan === row.maxGiaBan)
        return <span class="font-semibold text-slate-700">{fmt(row.minGiaBan!)}</span>
      return (
        <span class="font-semibold text-slate-700">
          {fmt(row.minGiaBan!)} – {fmt(row.maxGiaBan!)}
        </span>
      )
    },
  },
  {
    title: 'Trạng thái',
    key: 'trangThai',
    align: 'center',
    width: 160,
    render: (row: SanPhamResponse) => (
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
    title: 'Hành động',
    key: 'actions',
    align: 'center',
    width: 180,
    render: (row: SanPhamResponse) => (
      <NSpace justify="center" align="center" size="small">
        <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
          {{
            trigger: () => (
              <NButton
                size="medium"
                style="background:#f5ecd9;padding:6px 10px;border:none;border-radius:8px;"
                onClick={() => handleViewDetail(row)}
              >
                <NIcon component={View} size="18" color="#A88148" />
              </NButton>
            ),
            default: () => 'Xem chi tiết',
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

onMounted(() => {
  loadDropdownData()
  fetchData(1)
})
</script>

<template>
  <div class="flex flex-col p-4 bg-gray-50">
    <NSpace vertical size="large">
      <!-- Top Actions -->
      <div class="mb-2">
        <h1 class="text-2xl font-bold text-gray-800 tracking-tight m-0">
          Quản lý sản phẩm 
        </h1>
      </div>

      <!-- Filter Card -->
      <NCard title="Bộ lọc tìm kiếm" class="shadow-sm border-none rounded-xl mb-4">
        <NForm :model="filters" label-placement="top" :show-feedback="false">
          <NGrid :cols="24" :x-gap="12" :y-gap="12">
            <NFormItemGi :span="6" label="Từ khóa">
              <NInput v-model:value="filters.keyword" clearable placeholder="Tìm theo mã / tên sản phẩm..." />
            </NFormItemGi>

            <NFormItemGi :span="6" label="Chất liệu">
              <NSelect
                v-model:value="filters.chatLieuId"
                :options="chatLieuOptions"
                clearable
                placeholder="Tất cả chất liệu"
              />
            </NFormItemGi>

            <NFormItemGi :span="5" label="Thương hiệu">
              <NSelect
                v-model:value="filters.thuongHieuId"
                :options="thuongHieuOptions"
                clearable
                placeholder="Tất cả thương hiệu"
              />
            </NFormItemGi>

            <NFormItemGi :span="6" label="Xuất xứ">
              <NSelect
                v-model:value="filters.xuatXuId"
                :options="xuatXuOptions"
                clearable
                placeholder="Tất cả xuất xứ"
              />
            </NFormItemGi>

            <NFormItemGi :span="1" label=" ">
              <div style="display: flex; justify-content: flex-end; width: 100%;">
                <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
                  <template #trigger>
                    <NButton
                      color="#A88148"
                      style="padding: 0 14px; border-radius: 4px; width: 100%; height: 34px;"
                      @click="resetFilters">
                      <template #icon>
                        <NIcon><Reset /></NIcon>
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

      <!-- Table Card -->
      <NCard class="shadow-sm border-none rounded-xl">
        <div class="mb-6 flex items-start gap-3 flex-col">
          <div class="flex items-center gap-2 w-full">
            <div class="w-8 h-8 rounded-lg bg-orange-50 flex items-center justify-center text-[#A88148]">
              <icon-park-outline-file-editing />
            </div>
            <div>
              <h2 class="text-base font-bold text-gray-800 m-0">
                Danh sách sản phẩm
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
            <span>Tải Excel</span>
          </NTooltip>
              <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
            <template #trigger>
              <NButton
                color="#A88148"
                ghost
                style="border-radius: 6px; font-weight: 600; padding: 0 18px; font-size: 15px; height: 34px;">
                <template #icon>
                  <NIcon><DocumentImport /></NIcon>
                </template>
              </NButton>
            </template>
            <span>Nhập Excel</span>
          </NTooltip>
              <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
            <template #trigger>
              <NButton
                color="#A88148"
                style="border-radius: 6px; font-weight: 600; padding: 0 20px; font-size: 15px; height: 34px;"
                @click="handleAddDetail">
                <template #icon>
                  <NIcon><Add /></NIcon>
                </template>
              </NButton>
            </template>
            <span>Thêm chi tiết sản phẩm</span>
          </NTooltip>
              <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
            <template #trigger>
              <NButton
                color="#A88148"
                ghost
                style="border-radius: 6px; font-weight: 600; padding: 0 18px; font-size: 15px; height: 34px;"
                @click="handleViewAllVariants">
                <template #icon>
                  <NIcon><View /></NIcon>
                </template>
              </NButton>
            </template>
            <span>Xem toàn bộ biến thể</span>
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
              <span v-if="getStatusCount(tab.value) > 0"
                class="absolute -top-1.5 -right-1.5 flex items-center justify-center min-w-[18px] h-[18px] px-1 text-[10px] font-bold text-white bg-[#A88148] rounded-full shadow-sm z-10">
                {{ getStatusCount(tab.value) }}
              </span>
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
            <span class="text-sm text-gray-500">Tổng {{ totalItems }} sản phẩm</span>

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

.filter-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 14px;
  margin-bottom: 0;
}

@media (max-width: 1400px) {
  .filter-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 720px) {
  .filter-grid {
    grid-template-columns: 1fr;
  }
}
</style>
