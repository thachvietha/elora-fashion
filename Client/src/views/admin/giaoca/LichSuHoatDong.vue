<script setup lang="ts">
import { h, onMounted, reactive, ref, watch } from 'vue'
import {
  NAvatar,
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
  NText,
  NTooltip,
  useMessage,
} from 'naive-ui'
import type { DataTableColumns } from 'naive-ui'
import { ClockCircleOutlined, LoginOutlined, LogoutOutlined, ReloadOutlined, SearchOutlined } from '@vicons/antd'
import { getLichSuHoatDong } from '@/service/api/admin/giaoca'
import type { LichSuHoatDongParams } from '@/service/api/admin/giaoca'
import dayjs from 'dayjs'

const message = useMessage()

// Pagination
const currentPage = ref(1)
const pageSize = ref(10)
const totalItems = ref(0)

function changePage(page: number) {
  fetchData(page)
}

// Search Params
const model = reactive({
  keyword: '',
  dateRange: null as [number, number] | null,
  trangThai: null as string | null,
})

const statusOptions = [
  { label: 'Đang làm', value: 'DANG_LAM' },
  { label: 'Đã kết ca', value: 'DA_KET_CA' },
  { label: 'Không nhận ca', value: 'KHONG_NHAN_CA' },
]

const data = ref<any[]>([])
const loading = ref(false)

function formatMoney(amount: number) {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(amount || 0)
}

function formatDateParts(dateString: string | null) {
  if (!dateString)
    return { time: '', date: '' }
  const date = dayjs(dateString)
  return {
    time: date.format('HH:mm'),
    date: date.format('DD/MM/YYYY'),
  }
}

function getInitial(name?: string) {
  return (name || '?').trim().charAt(0).toUpperCase()
}

// Columns definition matching HoaDon template
const columns: DataTableColumns<any> = [
  {
    title: 'STT',
    key: 'index',
    width: 60,
    align: 'center',
    titleAlign: 'center',
    render: (_: any, index: number) => {
      return (currentPage.value - 1) * pageSize.value + index + 1
    },
  },
  {
    title: 'Nhân viên / Ca làm việc',
    key: 'nhanVien',
    minWidth: 200,
    align: 'center',
    titleAlign: 'center',
    render: (row: any) => {
      return h('div', { class: 'history-employee flex justify-center text-center' }, [
        row.anhNhanVien 
          ? h(NAvatar, {
              round: true,
              size: 32,
              src: row.anhNhanVien,
              fallbackSrc: 'https://cdn-icons-png.flaticon.com/512/149/149071.png'
            })
          : h(NAvatar, {
              round: true,
              size: 32,
              style: 'background:#ecfdf5;color:#059669;font-weight:700;',
            }, { default: () => getInitial(row.tenNhanVien) }),
        h('div', { class: 'history-employee__info text-left' }, [
          h('div', { class: 'history-employee__name' }, `${row.tenNhanVien || 'Không rõ'} (${row.maNhanVien || 'N/A'})`),
          h('div', { class: 'history-employee__shift' }, row.thoiGianCaLam || 'N/A'),
        ]),
      ])
    },
  },
  {
    title: 'Vào ca',
    key: 'thoiGianVaoCa',
    minWidth: 140,
    align: 'center',
    titleAlign: 'center',
    render: (row: any) => {
      const vaoCa = formatDateParts(row.thoiGianVaoCa)
      const lateMinutes = Number(row.soPhutDiMuon || 0)

      return h('div', { class: 'history-time', style: 'align-items: center;' }, [
        h('div', { class: 'history-time__line history-time__line--in' }, [
          h(NIcon, { style: 'margin-right: 4px' }, { default: () => h(LoginOutlined) }),
          vaoCa.time
            ? h('span', null, [
                h('strong', null, vaoCa.time),
                h('span', { class: 'history-time__date' }, vaoCa.date),
              ])
            : h('span', null, 'Chưa vào ca'),
        ]),
        lateMinutes > 0
          ? h(NTag, { type: 'error', size: 'small', bordered: false, class: 'history-tag history-tag--late' }, { default: () => `Đi muộn ${lateMinutes} phút` })
          : null,
      ])
    },
  },
  {
    title: 'Xác nhận tiền đầu ca',
    key: 'tienDauCa',
    minWidth: 180,
    align: 'center',
    titleAlign: 'center',
    render: (row: any) => {
      return h('div', { class: 'flex flex-col items-center whitespace-nowrap' }, [
        h(NText, { depth: 3, size: 'small', class: 'text-[#52c41a]' }, { default: () => `Tiền mặt: ${formatMoney(row.tienMatDauCa)}` }),
        h(NText, { depth: 3, size: 'small', class: 'text-[#1890ff]' }, { default: () => `Chuyển khoản: ${formatMoney(row.tienChuyenKhoanDauCa)}` }),
      ])
    },
  },
  {
    title: 'Ra ca',
    key: 'thoiGianRaCa',
    minWidth: 140,
    align: 'center',
    titleAlign: 'center',
    render: (row: any) => {
      const raCa = formatDateParts(row.thoiGianRaCa)
      const earlyMinutes = Number(row.soPhutRaSom || 0)

      return h('div', { class: 'history-time', style: 'align-items: center;' }, [
        h('div', { class: 'history-time__line history-time__line--out' }, [
          h(NIcon, { style: 'margin-right: 4px' }, { default: () => h(LogoutOutlined) }),
          raCa.time
            ? h('span', null, [
                h('strong', null, raCa.time),
                h('span', { class: 'history-time__date' }, raCa.date),
              ])
            : h('span', null, 'Chưa kết ca'),
        ]),
        earlyMinutes > 0
          ? h(NTag, { type: 'warning', size: 'small', bordered: false, class: 'history-tag history-tag--early' }, { default: () => `Ra sớm ${earlyMinutes} phút` })
          : null,
      ])
    },
  },
  {
    title: 'Xác nhận tiền kết ca',
    key: 'tienKetCa',
    minWidth: 180,
    align: 'center',
    titleAlign: 'center',
    render: (row: any) => {
      if (row.trangThai === 'KHONG_NHAN_CA' || row.trangThai === 'DANG_LAM') {
        return h(NText, { depth: 3, italic: true }, { default: () => 'Chưa kết ca' })
      }
      return h('div', { class: 'flex flex-col items-center whitespace-nowrap' }, [
        h(NText, { depth: 3, size: 'small', class: 'text-[#52c41a]' }, { default: () => `Tiền mặt: ${formatMoney(row.tienMatKetCa)}` }),
        h(NText, { depth: 3, size: 'small', class: 'text-[#1890ff]' }, { default: () => `Chuyển khoản: ${formatMoney(row.tienChuyenKhoanKetCa)}` }),
      ])
    },
  },
  {
    title: 'Tiền ca làm',
    key: 'doanhThu',
    minWidth: 180,
    align: 'center',
    titleAlign: 'center',
    render: (row: any) => {
      if (row.trangThai === 'KHONG_NHAN_CA' || row.trangThai === 'DANG_LAM') {
        return h(NText, { depth: 3, italic: true }, { default: () => 'Chưa kết ca' })
      }
      return h('div', { class: 'flex flex-col items-center whitespace-nowrap' }, [
        h(NText, { strong: true, class: 'text-lg mb-1' }, { default: () => `Tổng: ${formatMoney(row.tongDoanhThu)}` }),
        h(NText, { depth: 3, size: 'small', class: 'text-[#52c41a]' }, { default: () => `Tiền mặt: ${formatMoney(row.tienMat)}` }),
        h(NText, { depth: 3, size: 'small', class: 'text-[#1890ff]' }, { default: () => `Chuyển khoản: ${formatMoney(row.tienChuyenKhoan)}` }),
      ])
    },
  },
  {
    title: 'Trạng thái',
    key: 'trangThai',
    minWidth: 120,
    align: 'center',
    titleAlign: 'center',
    render: (row: any) => {
      let type = 'default'
      let label = row.trangThai
      if (row.trangThai === 'DA_KET_CA') {
        type = 'success'
        label = 'Đã kết ca'
      }
      else if (row.trangThai === 'DANG_LAM') {
        type = 'info'
        label = 'Đang làm'
      }
      else if (row.trangThai === 'KHONG_NHAN_CA') {
        type = 'error'
        label = 'Không nhận ca'
      }
      return h(NTag, { type: type as any, round: true }, { default: () => label })
    },
  },
  {
    title: 'Ghi chú',
    key: 'ghiChu',
    minWidth: 150,
    align: 'center',
    titleAlign: 'center',
    render: (row: any) => {
      return h(NText, { depth: 3, italic: true }, { default: () => row.ghiChu || 'Không có' })
    },
  },
]

async function fetchData(page = 1) {
  loading.value = true
  currentPage.value = page
  try {
    const params: LichSuHoatDongParams = {
      page: currentPage.value,
      size: pageSize.value,
      keyword: model.keyword || null,
      trangThai: model.trangThai,
    }

    if (model.dateRange) {
      params.tuNgay = model.dateRange[0]
      params.denNgay = dayjs(model.dateRange[1]).endOf('day').valueOf()
    }

    const res: any = await getLichSuHoatDong(params)
    const payload = res?.data?.data || res?.data || res
    const rows = payload?.content || payload?.data || []
    data.value = rows
    totalItems.value = payload?.totalElements ?? data.value.length
  }
  catch {
    message.error('Lỗi tải dữ liệu lịch sử hoạt động')
  }
  finally {
    loading.value = false
  }
}

function handleResetSearch() {
  model.keyword = ''
  model.dateRange = null
  model.trangThai = null
  fetchData(1)
}

watch(
  () => [model.keyword, model.dateRange, model.trangThai],
  () => {
    fetchData(1)
  },
)

onMounted(() => {
  fetchData(1)
})
</script>

<template>
  <div class="flex flex-col p-4 bg-gray-50">
    <NSpace vertical size="large">
      <!-- Top Actions -->
      <div class="mb-2">
        <h1 class="text-2xl font-bold text-gray-800 tracking-tight m-0">
          Lịch sử hoạt động
        </h1>
      </div>

      <!-- Filter Card -->
      <NCard title="Bộ lọc tìm kiếm" class="shadow-sm border-none rounded-xl mb-4">
        <NForm :model="model" label-placement="top" :show-feedback="false">
          <NGrid :cols="24" :x-gap="12" :y-gap="12">
            <NFormItemGi :span="8" label="Từ khóa tìm kiếm">
              <NInput
                v-model:value="model.keyword"
                placeholder="Nhập tên nhân viên, tên ca..."
                clearable
                style="width: 100%"
              >
                <template #prefix>
                  <NIcon><SearchOutlined /></NIcon>
                </template>
              </NInput>
            </NFormItemGi>

            <NFormItemGi :span="8" label="Thời gian vào ca">
              <NDatePicker
                v-model:value="model.dateRange"
                type="daterange"
                clearable
                style="width: 100%"
                start-placeholder="Từ ngày"
                end-placeholder="Đến ngày"
              />
            </NFormItemGi>

            <NFormItemGi :span="7" label="Trạng thái">
              <NSelect
                v-model:value="model.trangThai"
                :options="statusOptions"
                placeholder="Chọn trạng thái"
                clearable
                style="width: 100%"
              />
            </NFormItemGi>

            <NFormItemGi :span="1" label=" ">
              <div style="display: flex; justify-content: flex-end; width: 100%;">
                <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
                  <template #trigger>
                    <NButton
                      color="#A88148"
                      style="padding: 0 14px; border-radius: 4px; width: 100%; height: 34px;"
                      @click="handleResetSearch"
                    >
                      <template #icon>
                        <NIcon><ReloadOutlined /></NIcon>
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
            <div class="w-8 h-8 rounded-lg bg-blue-50 flex items-center justify-center text-[#1890ff]">
              <ClockCircleOutlined />
            </div>
            <div>
              <h2 class="text-base font-bold text-gray-800 m-0">
                Danh sách hoạt động
              </h2>
              <p class="text-xs text-gray-500 m-0">
                Theo dõi thời gian ra/vào ca
              </p>
            </div>
          </div>
        </div>

        <NSpace vertical size="large">
          <NDataTable
            :columns="columns"
            :data="data"
            :loading="loading"
            bordered
            striped
            size="small"
          />

          <div class="flex items-center justify-between w-full">
            <!-- Trái: tổng số -->
            <span class="text-sm text-gray-500">Tổng {{ totalItems }} bản ghi</span>

            <!-- Giữa: số trang -->
            <NPagination
              v-model:page="currentPage"
              :page-count="Math.ceil(totalItems / pageSize)"
              :page-size="pageSize"
              :page-slot="7"
              :show-size-picker="false"
              @update:page="changePage"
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

:deep(.history-employee) {
  display: flex;
  align-items: center;
  gap: 10px;
}

:deep(.history-employee__info) {
  min-width: 0;
  line-height: 1.35;
}

:deep(.history-employee__name) {
  color: #1f2937;
  font-size: 13px;
  font-weight: 700;
}

:deep(.history-employee__shift) {
  color: #64748b;
  font-size: 12px;
  margin-top: 2px;
}

:deep(.history-time) {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 5px;
  line-height: 1.2;
}

:deep(.history-time__line) {
  display: inline-flex;
  align-items: center;
  font-size: 13px;
  white-space: nowrap;
}

:deep(.history-time__line--in) {
  color: #10b981;
}

:deep(.history-time__line--out) {
  color: #f59e0b;
}

:deep(.history-time__date) {
  color: #64748b;
  margin-left: 8px;
  font-weight: 500;
}

:deep(.history-tag) {
  font-size: 11px;
  line-height: 18px;
}

:deep(.history-tag--late) {
  color: #ef4444;
  background-color: #fee2e2;
}

:deep(.history-tag--early) {
  color: #d97706;
  background-color: #fef3c7;
}
</style>
