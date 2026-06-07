<script setup lang="ts">
import { ref, reactive, h, onMounted, watch } from 'vue'
import {
  NCard, NDataTable, NInput, NDatePicker, NButton,
  NIcon, NSpace, NTag, NText, useMessage, NForm, NGrid, NFormItemGi, NPagination, NSelect, NTooltip
} from 'naive-ui'
import { SearchOutlined, ReloadOutlined, ClockCircleOutlined, LogoutOutlined, LoginOutlined } from '@vicons/antd'
import { getLichSuHoatDong } from '@/service/api/admin/giaoca'
import dayjs from 'dayjs'

const message = useMessage()

// Pagination
const currentPage = ref(1)
const pageSize = ref(10)
const totalItems = ref(0)

function changePage(page: number) {
  // eslint-disable-next-line ts/no-use-before-define
  fetchData(page)
}

// Search Params
const model = reactive({
  keyword: '',
  dateRange: null as [number, number] | null
})

const data = ref<any[]>([])
const loading = ref(false)

const formatMoney = (amount: number) => {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(amount || 0)
}

const formatDate = (dateString: string | null) => {
  if (!dateString) return ''
  return dayjs(dateString).format('HH:mm DD/MM/YYYY')
}

// Columns definition matching HoaDon template
const columns = [
  {
    title: 'STT',
    key: 'index',
    width: 60,
    align: 'center',
    render: (_: any, index: number) => {
      return (currentPage.value - 1) * pageSize.value + index + 1
    }
  },
  {
    title: 'Nhân viên / Ca làm việc',
    key: 'nhanVien',
    render: (row: any) => {
      return h('div', { class: 'flex flex-col' }, [
        h(NText, { strong: true }, { default: () => `${row.tenNhanVien || 'Không rõ'} (${row.maNhanVien || 'N/A'})` }),
        h(NText, { depth: 3, size: 'small' }, { default: () => row.thoiGianCaLam || 'N/A' })
      ])
    }
  },
  {
    title: 'Vào ca',
    key: 'thoiGianVaoCa',
    render: (row: any) => {
      const vaoCa = formatDate(row.thoiGianVaoCa)
      const lateStr = row.soPhutDiMuon > 0 ? `Đi muộn ${row.soPhutDiMuon} phút` : ''

      return h('div', { class: 'flex flex-col' }, [
        h('div', { class: 'flex items-center text-[#52c41a] mb-1' }, [
          h(NIcon, { style: 'margin-right: 4px' }, { default: () => h(LoginOutlined) }),
          h('span', null, vaoCa || 'Chưa vào ca')
        ]),
        lateStr ? h(NTag, { type: 'error', size: 'small', bordered: false }, { default: () => lateStr }) : null
      ])
    }
  },
  {
    title: 'Ra ca',
    key: 'thoiGianRaCa',
    render: (row: any) => {
      const raCa = formatDate(row.thoiGianRaCa)
      const earlyStr = row.soPhutRaSom > 0 ? `Ra sớm ${row.soPhutRaSom} phút` : ''

      return h('div', { class: 'flex flex-col' }, [
        h('div', { class: 'flex items-center text-[#faad14] mb-1' }, [
          h(NIcon, { style: 'margin-right: 4px' }, { default: () => h(LogoutOutlined) }),
          h('span', null, raCa || 'Chưa kết ca')
        ]),
        earlyStr ? h(NTag, { type: 'warning', size: 'small', bordered: false }, { default: () => earlyStr }) : null
      ])
    }
  },
  {
    title: 'Doanh thu ca',
    key: 'doanhThu',
    render: (row: any) => {
      return h('div', { class: 'flex flex-col items-end' }, [
        h(NText, { strong: true, class: 'text-lg mb-1' }, { default: () => formatMoney(row.tongDoanhThu) }),
        h(NText, { depth: 3, size: 'small', class: 'text-[#52c41a]' }, { default: () => `Tiền mặt: ${formatMoney(row.tienMat)}` }),
        h(NText, { depth: 3, size: 'small', class: 'text-[#1890ff]' }, { default: () => `Chuyển khoản: ${formatMoney(row.tienChuyenKhoan)}` })
      ])
    }
  },
  {
    title: 'Trạng thái',
    key: 'trangThai',
    align: 'center',
    render: (row: any) => {
      let type = 'default'
      let label = row.trangThai
      if (row.trangThai === 'DA_KET_CA') {
        type = 'success'
        label = 'Đã kết ca'
      } else if (row.trangThai === 'DANG_LAM') {
        type = 'info'
        label = 'Đang làm'
      }
      return h(NTag, { type: type as any, round: true }, { default: () => label })
    }
  },
  {
    title: 'Ghi chú',
    key: 'ghiChu',
    render: (row: any) => {
      return h(NText, { depth: 3, italic: true }, { default: () => row.ghiChu || 'Không có' })
    }
  }
]

const fetchData = async (page = 1) => {
  loading.value = true
  currentPage.value = page
  try {
    const params: any = {
      page: currentPage.value,
      size: pageSize.value,
      keyword: model.keyword || null
    }

    if (model.dateRange) {
      params.tuNgay = model.dateRange[0]
      params.denNgay = model.dateRange[1]
    }

    const res: any = await getLichSuHoatDong(params)
    if (res.data) {
      data.value = res.data.content || []
      totalItems.value = res.data.totalElements || 0
    }
  } catch (error) {
    message.error('Lỗi tải dữ liệu lịch sử hoạt động')
  } finally {
    loading.value = false
  }
}

const handleResetSearch = () => {
  model.keyword = ''
  model.dateRange = null
  fetchData(1)
}

watch(
  () => [model.keyword, model.dateRange],
  () => {
    fetchData(1)
  }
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
        <h1 class="text-2xl font-bold text-gray-800 tracking-tight m-0">Lịch sử hoạt động</h1>
      </div>

      <!-- Filter Card -->
      <NCard title="Bộ lọc tìm kiếm" class="shadow-sm border-none rounded-xl mb-4">
        <NForm :model="model" label-placement="top" :show-feedback="false">
          <NGrid :cols="24" :x-gap="12" :y-gap="12">
            <NFormItemGi :span="13" label="Từ khóa tìm kiếm">
              <NInput
                v-model:value="model.keyword"
                placeholder="Nhập tên nhân viên, tên ca..."
                clearable
              >
                <template #prefix>
                  <NIcon><SearchOutlined /></NIcon>
                </template>
              </NInput>
            </NFormItemGi>

            <NFormItemGi :span="10" label="Lọc theo thời gian">
              <NDatePicker
                v-model:value="model.dateRange"
                type="daterange"
                clearable
                style="width: 100%"
                start-placeholder="Từ ngày"
                end-placeholder="Đến ngày"
              />
            </NFormItemGi>

            <NFormItemGi :span="1" label=" ">
              <div style="display: flex; justify-content: flex-start; width: 100%;">
                <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
                  <template #trigger>
                    <NButton
                      color="#A88148"
                      style="padding: 0 14px; border-radius: 4px; width: 100%; height: 34px;"
                      @click="handleResetSearch">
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
</style>
