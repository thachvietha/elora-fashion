<script setup lang="tsx">
import { reactive, ref, watch, onMounted, h } from 'vue'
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
  useDialog,
  useMessage,
} from 'naive-ui'
import { EyeOutline, QrCodeOutline, PrintOutline, CloseOutline } from '@vicons/ionicons5'
import dayjs from 'dayjs'
import { getAllHoaDon, exportHoaDon, inHoaDonAPI, hienThiSoLuongTrangThai } from '@/service/api/admin/hoadon'
import QrScannerModal from './components/QrScannerModal.vue'
import { useGiaoCaStore } from '@/store'

const dialog = useDialog()
const message = useMessage()
const router = useRouter()
const giaoCaStore = useGiaoCaStore()
const canEdit = computed(() => giaoCaStore.hasActiveShift)

const loading = ref(false)
const qrScannerRef = ref<InstanceType<typeof QrScannerModal> | null>(null)

const model = reactive({
  maHoaDon: '',
  ngayBatDau: dayjs().startOf('day').valueOf() as number | null,
  ngayKetThuc: dayjs().endOf('day').valueOf() as number | null,
  loaiDon: null as string | null,
})

const disabledStartDate = (ts: number) => {
  if (model.ngayKetThuc) {
    return ts > model.ngayKetThuc
  }
  return false
}

const disabledEndDate = (ts: number) => {
  if (model.ngayBatDau) {
    return ts < dayjs(model.ngayBatDau).startOf('day').valueOf()
  }
  return false
}

function handleResetSearch() {
  model.maHoaDon = ''
  model.ngayBatDau = null
  model.ngayKetThuc = null
  model.loaiDon = null
  activeTab.value = ''
  fetchData(1)
}

async function handleExport() {


  try {
    const params = {

      maHoaDon: model.maHoaDon.trim() || undefined,
      ngayBatDau: model.ngayBatDau ? dayjs(model.ngayBatDau).startOf('day').valueOf() : undefined,
      ngayKetThuc: model.ngayKetThuc ? dayjs(model.ngayKetThuc).endOf('day').valueOf() : undefined,
      loaiHoaDon: model.loaiDon || undefined,
      trangThaiHoaDon: activeTab.value === 'DA_HOAN_PHI' ? undefined : (activeTab.value || undefined),
      daHoanPhi: activeTab.value === 'DA_HOAN_PHI' ? 'DA_HOAN_PHI' : undefined,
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
  const pageSize = ref(5)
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
        trangThaiHoaDon: activeTab.value === 'DA_HOAN_PHI' ? undefined : (activeTab.value || undefined),
        daHoanPhi: activeTab.value === 'DA_HOAN_PHI' ? 'DA_HOAN_PHI' : undefined,
      }
      const res = await getAllHoaDon(params)
      listData.value = res.items
      totalItems.value = res.totalItems
      fetchStatusCounts()
    } catch (error: any) {
      console.error(error)
      window.$message?.error(error.message || 'Không thể tải danh sách hóa đơn')
    } finally {
      loading.value = false
    }
  }

  const statusCounts = ref({
    soLuongChoXacNhan: 0,
    soLuongChoNhapHang: 0,
    soLuongDaXacNhan: 0,
    soLuongChoGiaoHang: 0,
    soLuongDangGiaoHang: 0,
    soLuongDaGiaoHang: 0,
    soLuongDaHoanThanh: 0,
    soLuongDaHuy: 0,
    soLuongDaHoanPhi: 0
  })

  async function fetchStatusCounts() {
    try {
      const params = {
        maHoaDon: model.maHoaDon.trim() || undefined,
        ngayBatDau: model.ngayBatDau ? dayjs(model.ngayBatDau).startOf('day').valueOf() : undefined,
        ngayKetThuc: model.ngayKetThuc ? dayjs(model.ngayKetThuc).endOf('day').valueOf() : undefined,
        loaiHoaDon: model.loaiDon || undefined,
      }
      const res = await hienThiSoLuongTrangThai(params)
      if (res) {
        statusCounts.value = res
      }
    } catch (error) {
      console.error('Lỗi lấy số lượng trạng thái:', error)
    }
  }

  const getStatusCount = (value: string) => {
    if (!statusCounts.value) return null
    switch (value) {
      case 'CHO_XAC_NHAN': return statusCounts.value.soLuongChoXacNhan || 0
      case 'CHO_NHAP_HANG': return statusCounts.value.soLuongChoNhapHang || 0
      case 'DA_XAC_NHAN': return statusCounts.value.soLuongDaXacNhan || 0
      case 'CHO_GIAO_HANG': return statusCounts.value.soLuongChoGiaoHang || 0
      case 'DANG_GIAO_HANG': return statusCounts.value.soLuongDangGiaoHang || 0
      case 'GAP_SU_CO': return statusCounts.value.soLuongGapSuCo || 0
      case 'DA_GIAO_HANG': return statusCounts.value.soLuongDaGiaoHang || 0
      case 'DA_HOAN_THANH': return statusCounts.value.soLuongDaHoanThanh || 0
      case 'DA_HUY': return statusCounts.value.soLuongDaHuy || 0
      case 'DA_HOAN_PHI': return statusCounts.value.soLuongDaHoanPhi || 0
      default: return null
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
    { label: 'Chờ nhập hàng', value: 'CHO_NHAP_HANG' },
    { label: 'Đã xác nhận', value: 'DA_XAC_NHAN' },
    { label: 'Chờ giao hàng', value: 'CHO_GIAO_HANG' },
    { label: 'Đang giao hàng', value: 'DANG_GIAO_HANG' },
    { label: 'Gặp sự cố', value: 'GAP_SU_CO' },
    { label: 'Đã giao hàng', value: 'DA_GIAO_HANG' },
    { label: 'Đã hoàn thành', value: 'DA_HOAN_THANH' },
    { label: 'Đã hủy', value: 'DA_HUY' },
    { label: 'Đã hoàn tiền', value: 'DA_HOAN_PHI' },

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

  function handleInHoaDon(hoaDonId: string) {
    dialog.warning({
      title: 'Xác nhận in hóa đơn',
      content: 'Bạn có chắc chắn muốn in hóa đơn này không?',
      positiveText: 'In hóa đơn',
      negativeText: 'Hủy',
      positiveButtonProps: { color: '#A88148' },
      onPositiveClick: () => {
        const loadingMsg = message.loading('Đang xuất hóa đơn...', { duration: 0 })

        inHoaDonAPI(hoaDonId)
          .then((res) => {
            const blob = new Blob([res.data], { type: 'application/pdf' })
            const url = window.URL.createObjectURL(blob)
            const link = document.createElement('a')
            link.href = url
            link.setAttribute('download', `hoa-don-${hoaDonId}.pdf`)
            document.body.appendChild(link)
            link.click()
            link.remove()
            window.URL.revokeObjectURL(url)
            message.success('Xuất hóa đơn thành công')
          })
          .catch((error: any) => {
            message.error(error.message || 'Lỗi khi in hóa đơn')
          })
          .finally(() => {
            loadingMsg.destroy()
          })
      }
    })
  }

  function handleHuyHoaDon(row: any) {
    dialog.error({
      title: 'Xác nhận hủy hóa đơn',
      content: `Bạn có chắc chắn muốn hủy hóa đơn ${row.maHoaDon} không?`,
      positiveText: 'Hủy hóa đơn',
      negativeText: 'Quay lại',
      positiveButtonProps: { color: '#A88148' },
      onPositiveClick: () => {
        const loadingMsg = message.loading('Đang xử lý hủy hóa đơn...', { duration: 0 })
        
        // Giả lập thay đổi trạng thái hóa đơn tại client
        setTimeout(() => {
          row.trangThaiHoaDon = 'DA_HUY'
          message.success(`Hủy hóa đơn ${row.maHoaDon} thành công`)
          loadingMsg.destroy()
        }, 500)
      }
    })
  }

  const columns = [
    {
      title: 'STT',
      key: 'stt',
  
      align: 'center',
      titleAlign: 'center',
      render: (row: any) => row.orderNumber,
    },
    {
      title: 'Mã hóa đơn',
      key: 'maHoaDon',

      align: 'center',
      titleAlign: 'center',
      render: (row: any) => row.maHoaDon,
    },
    {
      title: 'Tên nhân viên',
      key: 'hoVaTen',

      align: 'center',
      titleAlign: 'center',
      render: (row: any) =>row.hoVaTen || 'Hệ thống',
    },
    {
      title: 'Tên khách hàng',
      key: 'hoVaTenKhachHang',

      align: 'center',
      titleAlign: 'center',
      render: (row: any) => row.hoVaTenKhachHang || 'Khách vãng lai' ,
    },
    {
      title: 'SĐT khách hàng',
      key: 'soDienThoaiKhachHang',

      align: 'center',
      titleAlign: 'center',
      render: (row: any) => row.soDienThoaiKhachHang || 'Không xác định',
    },
    {
      title: 'Tổng tiền',
      key: 'tongTienSauGiam',

      align: 'center',
      titleAlign: 'center',
      render: (row: any) => (
 
          new Intl.NumberFormat('vi-VN').format(row.tongTienSauGiam || 0) + 'đ'

      ),
    },
    {
      title: 'Loại đơn',
      key: 'loaiHoaDon',
   
      align: 'center',
      titleAlign: 'center',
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

      align: 'center',
      titleAlign: 'center',
      render: (row: any) => (
   
          row.ngayTao ? dayjs(row.ngayTao).format('HH:mm:ss DD/MM/YYYY') : ''
    
      ),
    },
    {
      title: 'Trạng thái hóa đơn',
      key: 'trangThaiHoaDon',
  
      align: 'center',
      titleAlign: 'center',
      render: (row: any) => {
        let styles = {}
        let text = ''
        switch (row.trangThaiHoaDon) {

          case 'CHO_NHAP_HANG':
            styles = { backgroundColor: '#fef3c7', color: '#d97706', border: 'none' }
            text = 'Chờ nhập hàng'
            break
          case 'CHO_XAC_NHAN':
            styles = { backgroundColor: '#fef3c7', color: '#d97706', border: 'none' }
            text = 'Chờ xác nhận'
            break
          case 'DA_XAC_NHAN':
            styles = { backgroundColor: '#e0e7ff', color: '#4f46e5', border: 'none' }
            text = 'Đã xác nhận'
            break
          case 'CHO_GIAO_HANG':
            styles = { backgroundColor: '#fed7aa', color: '#ea580c', border: 'none' }
            text = 'Chờ giao hàng'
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
          case 'GAP_SU_CO':
            styles = { backgroundColor: '#fef3c7', color: '#b45309', border: 'none' }
            text = 'Gặp sự cố'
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
      title: 'Trạng thái thanh toán',
      key: 'trangThaiThanhToan',
      align: 'center',
      titleAlign: 'center',
      render: (row: any) => {
        let styles = {}
        let text = ''
        switch (row.trangThaiThanhToan) {
          case 'PENDING':
            styles = { backgroundColor: '#fef3c7', color: '#d97706', border: 'none' }
            text = 'Chưa thanh toán'
            break
          case 'SUCCESS':
            styles = { backgroundColor: '#dcfce7', color: '#16a34a', border: 'none' }
            text = 'Đã thanh toán'
            break
          default:
            styles = { backgroundColor: '#f3f4f6', color: '#374151', border: 'none' }
            text = 'Chưa thanh toán'
        }
        return (
          <NTag round size="small" class="px-3" style={styles}>
            {text}
          </NTag>
        )
      },
    },
    {
      title: 'Hành động',
      key: 'actions',

      align: 'center',
      titleAlign: 'center',
      render: (row: any) => (
        <NSpace justify="center" align="center" size="small">
          <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
            {{
              trigger: () => (
                <NButton
                  size="medium"
                  style="background:#f5ecd9;padding:6px 10px;border:none;border-radius:8px;"
                  onClick={() => router.push(`/hoa-don/${row.id}`)}
                >
                  <NIcon component={EyeOutline} size="18" color="#A88148" />
                </NButton>
              ),
              default: () => 'Xem chi tiết'
            }}
          </NTooltip>

          {canEdit.value && (
            <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
              {{
                trigger: () => (
                  <NButton
                    class="shift-guard-mutate"
                    size="medium"
                    style="background:#f5ecd9;padding:6px 10px;border:none;border-radius:8px;"
                    onClick={() => handleInHoaDon(row.id)}
                  >
                    <NIcon component={PrintOutline} size="18" color="#A88148" />
                  </NButton>
                ),
                default: () => 'In hóa đơn'
              }}
            </NTooltip>
          )}

        
        </NSpace>
      ),
    },
  ]
</script>

<template>
  <div class="flex flex-col p-4 bg-gray-50">
    <NSpace vertical size="large">
      <!-- Top Actions -->
      <div class="mb-2">
        <h1 class="text-2xl font-bold text-gray-800 tracking-tight m-0">
          Quản lý hóa đơn
        </h1>
      </div>

      <!-- Filter Card -->
      <NCard title="Bộ lọc tìm kiếm" class="shadow-sm border-none rounded-xl mb-4">
        <NForm :model="model" label-placement="top" :show-feedback="false" >
          <NGrid :cols="24" :x-gap="12" :y-gap="12">
            <NFormItemGi :span="6" label="Mã hóa đơn" path="maHoaDon">
              <NInput v-model:value="model.maHoaDon" placeholder="Nhập mã hóa đơn" clearable  />
            </NFormItemGi>

            <NFormItemGi :span="6" label="Ngày bắt đầu">
              <NDatePicker v-model:value="model.ngayBatDau" style="width: 100%" type="date" format="dd-MM-yyyy"
                placeholder="dd-MM-yyyy" clearable :is-date-disabled="disabledStartDate" />
            </NFormItemGi>

            <NFormItemGi :span="6" label="Ngày kết thúc">
              <NDatePicker v-model:value="model.ngayKetThuc" style="width: 100%" type="date" format="dd-MM-yyyy"
                placeholder="dd-MM-yyyy" clearable :is-date-disabled="disabledEndDate" />
            </NFormItemGi>

            <NFormItemGi :span="5" label="Loại đơn" path="loaiDon">
              <NSelect v-model:value="model.loaiDon" placeholder="Tất cả" clearable  :options="[
                { label: 'Tại quầy', value: 'TAI_QUAY' },

                { label: 'Giao hàng', value: 'GIAO_HANG' },
                { label: 'Trực tuyến', value: 'TRUC_TUYEN' },
              ]" />
            </NFormItemGi>

            <NFormItemGi :span="1" label=" ">
              <div style="display: flex; justify-content: flex-end; width: 100%;">
                <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
                  <template #trigger>
                    <NButton
                      color="#A88148"
                      style="padding: 0 14px; border-radius: 4px; width: 100%; height: 34px;"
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
            <div class="w-8 h-8 rounded-lg bg-orange-50 flex items-center justify-center text-[#A88148]">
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
              <!-- Quét QR -->
              <NTooltip v-if="canEdit" trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
                <template #trigger>
                  <NButton 
                    class="shift-guard-mutate"
                    color="#A88148"
                    ghost
                    style="border-radius: 6px; font-weight: 600; padding: 0 18px; font-size: 15px; height: 34px;"
                    @click="qrScannerRef?.openModal()">
                    <template #icon>
                      <NIcon><QrCodeOutline /></NIcon>
                    </template>
                  </NButton>
                </template>
                <span>Quét mã QR hóa đơn</span>
              </NTooltip>

              <!-- Xuất Excel -->
              <NTooltip v-if="canEdit" trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
                <template #trigger>
                  <NButton
                    class="shift-guard-mutate"
                    color="#A88148"
                    style="border-radius: 6px; font-weight: 600; padding: 0 20px; font-size: 15px; height: 34px;"
                    @click="handleExport">
                    <template #icon>
                      <icon-park-outline-excel style="color: white; font-size: 18px;" />
                    </template>
                  </NButton>
                </template>
                <span>Xuất Excel</span>
              </NTooltip>
            </div>
          </div>

          <div class="flex flex-wrap items-center w-full gap-3 mt-2">
            <!-- Tabs -->
            <button v-for="tab in tabs" :key="tab.value"
              class="px-5 py-1.5 rounded-full text-[13px] font-medium transition-all duration-200 border cursor-pointer relative"
              :class="activeTab === tab.value ? 'bg-[#A88148] text-white border-[#A88148] shadow-md' : 'bg-white text-gray-500 border-gray-200 hover:border-gray-300'"
              @click="activeTab = tab.value">
              {{ tab.label }}
              <span v-if="getStatusCount(tab.value) !== null && getStatusCount(tab.value)! > 0"
                class="absolute -top-1.5 -right-1.5 flex items-center justify-center min-w-[18px] h-[18px] px-1 text-[10px] font-bold text-white bg-[#A88148] rounded-full shadow-sm z-10">
                {{ getStatusCount(tab.value) }}
              </span>
            </button>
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
  
          />

          <div class="flex items-center justify-between w-full">
            <!-- Trái: tổng số -->
            <span class="text-sm text-gray-500">Tổng {{ totalItems }} hóa đơn</span>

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

    <!-- QR Scanner Modal -->
    <QrScannerModal ref="qrScannerRef" />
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
