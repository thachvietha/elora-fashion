<script setup lang="tsx">
import { reactive, ref, watch, onMounted } from 'vue'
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
import dayjs from 'dayjs'
import { getAllHoaDon, exportHoaDon } from '@/service/api/admin/hoadon'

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
  activeTab.value = ''
}

async function handleExport() {


  try {
    const params = {

      maHoaDon: model.maHoaDon.trim() || undefined,
      ngayBatDau: model.ngayBatDau ? dayjs(model.ngayBatDau).startOf('day').valueOf() : undefined,
      ngayKetThuc: model.ngayKetThuc ? dayjs(model.ngayKetThuc).endOf('day').valueOf() : undefined,
      loaiHoaDon: model.loaiDon || undefined,
      trangThaiHoaDon: activeTab.value || undefined,
    }
    const res = await exportHoaDon(params)
    const blob = new Blob([res.data], {
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
    })

    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = 'Danh_sach_hoa_don.xlsx'
    link.click()
    window.URL.revokeObjectURL(url)
    window.$message.success('Tải file excel hóa đơn thành công')
  } catch (error: any) {
    console.error(error)

    const messageError =
      error?.response?.data?.message || error?.message || 'Tải file excel hóa đơn thất bại'

    window.$message.error(messageError)
  }
}
  const currentPage = ref(1)
  const pageSize = ref(10)
  const totalItems = ref(0)

  async function fetchData(page: number = 1) {
    loading.value = true
    currentPage.value = page
    try {
      const params = {
        page: currentPage.value,
        size: pageSize.value,
        maHoaDon: model.maHoaDon.trim() || undefined,
        ngayBatDau: model.ngayBatDau ? dayjs(model.ngayBatDau).startOf('day').valueOf() : undefined,
        ngayKetThuc: model.ngayKetThuc ? dayjs(model.ngayKetThuc).endOf('day').valueOf() : undefined,
        loaiHoaDon: model.loaiDon || undefined,
        trangThaiHoaDon: activeTab.value || undefined,
      }
      const res = await getAllHoaDon(params)
      listData.value = res.items
      totalItems.value = res.totalItems
    } catch (error: any) {
      console.error(error)
      window.$message?.error(error.message || 'Không thể tải danh sách hóa đơn')
    } finally {
      loading.value = false
    }
  }

  function changePage(page: number) {
    fetchData(page)
  }

  // Tabs corresponding to EntityTrangThaiHoaDon
  const activeTab = ref('')
  const tabs = [
    { label: 'Tất cả', value: '' },
    { label: 'Chờ xác nhận', value: 'CHO_XAC_NHAN' },
    { label: 'Đã xác nhận', value: 'DA_XAC_NHAN' },
    { label: 'Đang giao hàng', value: 'DANG_GIAO_HANG' },
    { label: 'Đã giao hàng', value: 'DA_GIAO_HANG' },
    { label: 'Đã hoàn thành', value: 'DA_HOAN_THANH' },
    { label: 'Đã hủy', value: 'DA_HUY' },
    { label: 'Yêu cầu hủy', value: 'YEU_CAU_HUY' },
    { label: 'Đã hoàn tiền', value: 'DA_HOAN_TIEN' },
  ]

  // Automatic search when filter model or activeTab changes
  watch(
    () => [model.maHoaDon, model.ngayBatDau, model.ngayKetThuc, model.loaiDon, activeTab.value],
    () => {
      fetchData(1)
    }
  )

  onMounted(() => {
    fetchData(1)
  })

  // Table Data & Columns
  const listData = ref<any[]>([])

  const columns = [
    {
      title: 'STT',
      key: 'stt',
      width: 60,
      align: 'center',
      render: (row: any) => row.orderNumber,
    },
    {
      title: 'Mã hóa đơn',
      key: 'maHoaDon',
      width: 130,
      align: 'center',
      render: (row: any) => <span class="font-medium text-gray-700">{row.maHoaDon}</span>,
    },
    {
      title: 'Tên nhân viên',
      key: 'hoVaTen',
      width: 180,
      render: (row: any) => <span>{row.hoVaTen || 'Hệ thống'}</span>,
    },
    {
      title: 'Tên khách hàng',
      key: 'hoVaTenKhachHang',
      width: 180,
      render: (row: any) => <span class="font-medium text-gray-700">{row.hoVaTenKhachHang || 'Khách lẻ'}</span>,
    },
    {
      title: 'SĐT khách hàng',
      key: 'soDienThoaiKhachHang',
      width: 140,
      align: 'center',
      render: (row: any) => <span class="text-gray-500">{row.soDienThoaiKhachHang || '-'}</span>,
    },
    {
      title: 'Tổng tiền',
      key: 'tongTienSauGiam',
      width: 140,
      align: 'right',
      render: (row: any) => (
        <span class="font-medium text-gray-700">
          {new Intl.NumberFormat('vi-VN').format(row.tongTienSauGiam || 0)}đ
        </span>
      ),
    },
    {
      title: 'Loại đơn',
      key: 'loaiHoaDon',
      width: 130,
      align: 'center',
      render: (row: any) => {
        let styleObj = {}
        let text = ''
        if (row.loaiHoaDon === 'TAI_QUAY') {
          styleObj = { backgroundColor: '#f1f5f9', color: '#475569', border: 'none' }
          text = 'Tại quầy'
        } else if (row.loaiHoaDon === 'TRUC_TUYEN') {
          styleObj = { backgroundColor: '#f3e8ff', color: '#7c3aed', border: 'none' }
          text = 'Trực tuyến'
        } else if (row.loaiHoaDon === 'GIAO_HANG') {
          styleObj = { backgroundColor: '#e0e7ff', color: '#4f46e5', border: 'none' }
          text = 'Giao hàng'
        }
        return (
          <NTag round size="small" class="px-3" style={styleObj}>
            {text || row.loaiHoaDon}
          </NTag>
        )
      },
    },
    {
      title: 'Ngày tạo',
      key: 'ngayTao',
      width: 150,
      align: 'center',
      render: (row: any) => (
        <span class="text-gray-500">
          {row.ngayTao ? dayjs(row.ngayTao).format('DD-MM-YYYY HH:mm') : ''}
        </span>
      ),
    },
    {
      title: 'Trạng thái',
      key: 'trangThaiHoaDon',
      width: 150,
      align: 'center',
      render: (row: any) => {
        let styles = {}
        let text = ''
        switch (row.trangThaiHoaDon) {

          case 'CHO_XAC_NHAN':
            styles = { backgroundColor: '#fef3c7', color: '#d97706', border: 'none' }
            text = 'Chờ xác nhận'
            break
          case 'DA_XAC_NHAN':
            styles = { backgroundColor: '#e0e7ff', color: '#4f46e5', border: 'none' }
            text = 'Đã xác nhận'
            break
          case 'DANG_GIAO_HANG':
            styles = { backgroundColor: '#e0f2fe', color: '#0284c7', border: 'none' }
            text = 'Đang giao hàng'
            break
          case 'DA_GIAO_HANG':
            styles = { backgroundColor: '#dcfce7', color: '#16a34a', border: 'none' }
            text = 'Đã giao hàng'
            break
          case 'DA_HOAN_THANH':
            styles = { backgroundColor: '#ccfbf1', color: '#0d9488', border: 'none' }
            text = 'Đã hoàn thành'
            break
          case 'DA_HUY':
            styles = { backgroundColor: '#fee2e2', color: '#dc2626', border: 'none' }
            text = 'Đã hủy'
            break
          case 'YEU_CAU_HUY':
            styles = { backgroundColor: '#ffedd5', color: '#ea580c', border: 'none' }
            text = 'Yêu cầu hủy'
            break
          case 'DA_HOAN_TIEN':
            styles = { backgroundColor: '#f3e8ff', color: '#7c3aed', border: 'none' }
            text = 'Đã hoàn tiền'
            break
          default:
            styles = { backgroundColor: '#f3f4f6', color: '#374151', border: 'none' }
            text = row.trangThaiHoaDon || ''
        }
        return (
          <NTag round size="small" class="px-4" style={styles}>
            {text}
          </NTag>
        )
      },
    },
    {
      title: 'Hành động',
      key: 'actions',
      width: 100,
      align: 'center',
      render: (row: any) => (
        <NButton
          size="small"
          circle
          tertiary
          onClick={() => router.push({ path: '/hoa-don/chi-tiet', query: { id: row.id } })}
        >
          <NIcon component={EyeOutline} />
        </NButton>
      ),
    },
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
        <NForm :model="model" label-placement="top" :show-feedback="false" size="large">
          <NGrid :cols="24" :x-gap="12" :y-gap="12">
            <NFormItemGi :span="6" label="Mã hóa đơn" path="maHoaDon">
              <NInput v-model:value="model.maHoaDon" placeholder="Nhập mã hóa đơn" clearable size="large" />
            </NFormItemGi>

            <NFormItemGi :span="6" label="Ngày bắt đầu">
              <NDatePicker v-model:value="model.ngayBatDau" style="width: 100%" type="date" format="dd-MM-yyyy"
                placeholder="dd-MM-yyyy" clearable size="large" />
            </NFormItemGi>

            <NFormItemGi :span="6" label="Ngày kết thúc">
              <NDatePicker v-model:value="model.ngayKetThuc" style="width: 100%" type="date" format="dd-MM-yyyy"
                placeholder="dd-MM-yyyy" clearable size="large" />
            </NFormItemGi>

            <NFormItemGi :span="5" label="Loại đơn" path="loaiDon">
              <NSelect v-model:value="model.loaiDon" placeholder="Tất cả" clearable size="large" :options="[
                { label: 'Tại quầy', value: 'TAI_QUAY' },

                { label: 'Giao hàng', value: 'GIAO_HANG' },
                { label: 'Trực tuyến', value: 'TRUC_TUYEN' },
              ]" />
            </NFormItemGi>

            <NFormItemGi :span="1" label=" ">
              <div style="display: flex; justify-content: flex-end; width: 100%;">
                <NTooltip trigger="hover">
                  <template #trigger>
                    <NButton size="large"
                      style="background-color: #A98248; border: 1px solid #A98248;  padding: 0 14px; border-radius: 4px; width: 100%;"
                      @click="handleResetSearch">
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
                  <NButton size="large"
                    style="background-color: #A98248; border: none; color: white; border-radius: 6px; font-weight: 600; padding: 0 20px; font-size: 15px; height: 42px;"
                    @click="handleExport">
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
            <button v-for="tab in tabs" :key="tab.value"
              class="px-5 py-1.5 rounded-full text-[13px] font-medium transition-all duration-200 border cursor-pointer"
              :class="activeTab === tab.value ? 'bg-[#A98248] text-white border-[#A98248] shadow-md' : 'bg-white text-gray-500 border-gray-200 hover:border-gray-300'"
              @click="activeTab = tab.value">
              {{ tab.label }}
            </button>

            <!-- Export Excel Button moved here -->
          </div>
        </div>

        <NSpace vertical size="large">
          <NDataTable :columns="columns" :data="listData" :loading="loading" bordered striped size="small"
            class="custom-table" :scroll-x="1250" />

          <NPagination v-model:page="currentPage" :page-count="Math.ceil(totalItems / pageSize)" :page-size="pageSize"
            show-size-picker :page-sizes="[10, 20, 30, 50]" @update:page="changePage" @update:page-size="
              (size: number) => {
                pageSize = size
                fetchData(1)
              }
            ">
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
