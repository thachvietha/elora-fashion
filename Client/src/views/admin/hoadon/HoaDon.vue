<script setup lang="tsx">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  NButton,
  NCard,
  NDataTable,
  NDatePicker,
  NForm,
  NFormItemGi,
  NGrid,
  NIcon,
  NInput,
  NPagination,
  NSelect,
  NSpace,
  NTag,
  NTooltip,
} from 'naive-ui'
import { EyeOutline } from '@vicons/ionicons5'

const router = useRouter()

const loading = ref(false)

const model = reactive({
  maHoaDon: '',
  ngayBatDau: null as number | null,
  ngayKetThuc: null as number | null,
  loaiDon: null as string | null,
})

function handleResetSearch() {
  model.maHoaDon = ''
  model.ngayBatDau = null
  model.ngayKetThuc = null
  model.loaiDon = null
  fetchData(1)
}

function handleExport() {
  console.warn('Export to Excel')
}

const currentPage = ref(1)
const pageSize = ref(10)
const totalItems = ref(4)

function fetchData(page: number) {
  loading.value = true
  currentPage.value = page
  setTimeout(() => {
    loading.value = false
  }, 500)
}

function changePage(page: number) {
  fetchData(page)
}

// Tabs
const activeTab = ref('Tất cả')
const tabs = [
  'Tất cả',
  'Chưa xác nhận',
  'Đã xác nhận',
  'Chờ giao',
  'Đang giao',
  'Đã hoàn thành',
  'Đã hủy',
  'Yêu cầu hủy',
  'Cần hoàn phí',
]

// Table Data & Columns
const listData = ref([
  {
    stt: 1,
    maHoaDon: 'HD00006',
    tenNhanVien: 'Việt Hà',
    tenKhachHang: 'Khách lẻ',
    ngayTao: '2026-04-29',
    tongTien: 4700000,
    loaiDon: 'Tại quầy',
    sdt: '0000000000',
    trangThai: 'Đã hoàn thành',
  },
  {
    stt: 2,
    maHoaDon: 'HD00001',
    tenNhanVien: 'Trần Hà Bán Hàng',
    tenKhachHang: 'Khách lẻ',
    ngayTao: '2026-04-29',
    tongTien: 2200000,
    loaiDon: 'Tại quầy',
    sdt: '0909999999',
    trangThai: 'Đã hoàn thành',
  },
  {
    stt: 3,
    maHoaDon: 'HD00003',
    tenNhanVien: 'RTT Kio',
    tenKhachHang: 'Nguyễn Văn A',
    ngayTao: '2026-04-29',
    tongTien: 2300000,
    loaiDon: 'Trực tuyến',
    sdt: '0911111111',
    trangThai: 'Đã hoàn thành',
  },
  {
    stt: 4,
    maHoaDon: 'HD00002',
    tenNhanVien: 'TTT Bán Hàng',
    tenKhachHang: 'Nguyễn Văn A',
    ngayTao: '2026-04-29',
    tongTien: 2100000,
    loaiDon: 'Giao hàng',
    sdt: '0911111111',
    trangThai: 'Đang giao',
  },
])

const columns = [
  { title: 'STT', key: 'stt', width: 60, align: 'center', render: (_, index) => index + 1 },
  { title: 'Mã hóa đơn', key: 'maHoaDon', width: 130, align: 'center', render: (row: any) => <span class="font-medium text-gray-700">{row.maHoaDon}</span> },
  { title: 'Tên nhân viên', key: 'tenNhanVien', width: 180 },
  { title: 'Tên khách hàng', key: 'tenKhachHang', width: 180, render: (row: any) => <span class="font-medium text-gray-700">{row.tenKhachHang}</span> },
  { title: 'SĐT khách hàng', key: 'sdt', width: 140, align: 'center', render: (row: any) => <span class="text-gray-500">{row.sdt}</span> },
  { title: 'Tổng tiền', key: 'tongTien', width: 140, align: 'right', render: (row: any) => (
    <span class="font-medium text-gray-700">
      {new Intl.NumberFormat('vi-VN').format(row.tongTien)}
      đ
    </span>
  ) },
  { title: 'Loại đơn', key: 'loaiDon', width: 130, align: 'center', render: (row: any) => {
    let styleObj = {}
    if (row.loaiDon === 'Tại quầy') {
      styleObj = { backgroundColor: '#f1f5f9', color: '#475569', border: 'none' }
    }
    else if (row.loaiDon === 'Trực tuyến' || row.loaiDon === 'Online') {
      styleObj = { backgroundColor: '#f3e8ff', color: '#7c3aed', border: 'none' }
    }
    else if (row.loaiDon === 'Giao hàng') {
      styleObj = { backgroundColor: '#e0e7ff', color: '#4f46e5', border: 'none' }
    }
    return (
      <NTag round size="small" class="px-3" style={styleObj}>
        {row.loaiDon}
      </NTag>
    )
  } },
  { title: 'Ngày tạo', key: 'ngayTao', width: 130, align: 'center', render: (row: any) => <span class="text-gray-500">{row.ngayTao}</span> },
  { title: 'Trạng thái', key: 'trangThai', width: 150, align: 'center', render: (row: any) => {
    let styles = {}
    if (row.trangThai === 'Đã hoàn thành') {
      styles = { backgroundColor: '#dcfce7', color: '#22c55e', border: 'none' }
    }
    else if (row.trangThai === 'Đang giao') {
      styles = { backgroundColor: '#e0f2fe', color: '#0ea5e9', border: 'none' }
    }
    else if (row.trangThai === 'Chưa xác nhận') {
      styles = { backgroundColor: '#fef3c7', color: '#f59e0b', border: 'none' }
    }
    return (
      <NTag round size="small" class="px-4" style={styles}>
        {row.trangThai}
      </NTag>
    )
  } },
  { title: 'Hành động', key: 'actions', width: 100, align: 'center', render: () => (
    <NButton size="small" circle tertiary onClick={() => router.push({ path: '/hoa-don/chi-tiet' })}>
      <NIcon component={EyeOutline} />
    </NButton>
  ) },
]
</script>

<template>
  <div class="h-full flex flex-col p-4 bg-gray-50 min-h-screen">
    <NSpace vertical size="large">
      <!-- Top Actions -->
      <div class="mb-2">
        <h1 class="text-2xl font-bold text-gray-800 tracking-tight m-0">
          Quản lý hóa đơn
        </h1>
      </div>

      <!-- Filter Card -->
      <NCard title="Bộ lọc tìm kiếm" class="shadow-sm border-none rounded-xl mb-4">
        <NForm
          :model="model"
          label-placement="top"
          :show-feedback="false"
          size="large"
        >
          <NGrid :cols="24" :x-gap="12" :y-gap="12">
            <NFormItemGi :span="6" label="Mã hóa đơn" path="maHoaDon">
              <NInput
                v-model:value="model.maHoaDon"
                placeholder="Nhập mã hóa đơn"
                clearable
                size="large"
              />
            </NFormItemGi>

            <NFormItemGi :span="6" label="Ngày bắt đầu">
              <NDatePicker
                v-model:value="model.ngayBatDau"
                style="width: 100%"
                type="date"
                format="dd-MM-yyyy"
                placeholder="dd-MM-yyyy"
                clearable
                size="large"
              />
            </NFormItemGi>

            <NFormItemGi :span="6" label="Ngày kết thúc">
              <NDatePicker
                v-model:value="model.ngayKetThuc"
                style="width: 100%"
                type="date"
                format="dd-MM-yyyy"
                placeholder="dd-MM-yyyy"
                clearable
                size="large"
              />
            </NFormItemGi>

            <NFormItemGi :span="5" label="Loại đơn" path="loaiDon">
              <NSelect
                v-model:value="model.loaiDon"
                placeholder="Tất cả"
                clearable
                size="large"
                :options="[
                  { label: 'Tại quầy', value: 'OFFLINE' },
                  { label: 'Online', value: 'ONLINE' },
                  { label: 'Giao hàng', value: 'DELIVERY' },
                ]"
              />
            </NFormItemGi>

            <NFormItemGi :span="1" label=" ">
              <div style="display: flex; justify-content: flex-end; width: 100%;">
                <NTooltip trigger="hover">
                  <template #trigger>
                    <NButton size="large" style="background-color: #A98248; border: 1px solid #A98248;  padding: 0 14px; border-radius: 4px; width: 100%;" @click="handleResetSearch">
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

      <!-- Table Card -->
      <NCard class="shadow-sm border-none rounded-xl">
        <div class="mb-6 flex items-start gap-3 flex-col">
          <div class="flex items-center gap-2 w-full">
            <div class="w-8 h-8 rounded-lg bg-orange-50 flex items-center justify-center text-[#A98248]">
              <icon-park-outline-file-editing />
            </div>
            <div>
              <h2 class="text-base font-bold text-gray-800 m-0">
                Danh sách hóa đơn
              </h2>
              <p class="text-xs text-gray-500 m-0">
                Lọc nhanh theo trạng thái
              </p>
            </div>

            <div class="ml-auto flex items-center gap-2">
              <NTooltip trigger="hover">
                <template #trigger>
                  <NButton size="large" style="background-color: #A98248; border: none; color: white; border-radius: 6px; font-weight: 600; padding: 0 20px; font-size: 15px; height: 42px;" @click="handleExport">
                    <template #icon>
                      <icon-park-outline-excel style="color: white; font-size: 18px;" />
                    </template>
                    Xuất Excel
                  </NButton>
                </template>
                <span>Xuất Excel</span>
              </NTooltip>
            </div>
          </div>

          <div class="flex flex-wrap items-center w-full gap-3 mt-2">
            <!-- Tabs -->
            <button
              v-for="tab in tabs"
              :key="tab"
              class="px-5 py-1.5 rounded-full text-[13px] font-medium transition-all duration-200 border cursor-pointer"
              :class="activeTab === tab ? 'bg-[#A98248] text-white border-[#A98248] shadow-md' : 'bg-white text-gray-500 border-gray-200 hover:border-gray-300'"
              @click="activeTab = tab"
            >
              {{ tab }}
            </button>

            <!-- Export Excel Button moved here -->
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
            class="custom-table"
            :scroll-x="1250"
          />

          <NPagination
            v-model:page="currentPage"
            :page-count="Math.ceil(totalItems / pageSize)"
            :page-size="pageSize"
            show-size-picker
            :page-sizes="[10, 20, 30, 50]"
            @update:page="changePage"
            @update:page-size="
              (size: number) => {
                pageSize = size
                fetchData(1)
              }
            "
          >
            <template #prefix>
              Tổng {{ totalItems }} hóa đơn
            </template>
          </NPagination>
        </NSpace>
      </NCard>
    </NSpace>
  </div>
</template>

<style scoped>
/* :deep(.n-data-table-th) {
  @apply bg-gray-50/50 text-gray-500 font-bold text-[12px] py-4;
}
:deep(.n-data-table-td) {
  @apply py-4 text-[13px];
} */
</style>
