<script setup lang="tsx">
import type { DataTableColumns } from 'naive-ui'
import { useBoolean } from '@/hooks'
import { NButton, NTag, NTooltip, NSpace, NSwitch, NCard, NForm, NGrid, NFormItemGi, NInput, NSelect, NDatePicker, NDataTable, NIcon } from 'naive-ui'
import { useRouter } from 'vue-router'
import { ref, reactive, onMounted, watch } from 'vue'
import { searchPhieuGiamGia, changeStatusPhieuGiamGia } from '@/service/api/admin/phieugiamgia'
import dayjs from 'dayjs'
import * as XLSX from 'xlsx'

// ================== INTERFACE ==================
interface PhieuGiamGia {
  id: string
  maPhieuGiamGia: string
  tenPhieuGiamGia: string
  loaiGiamGia: 'PHAN_TRAM' | 'TIEM'
  doiTuongApDung: 'TAT_CA' | 'CA_NHAN'
  giaTriGiam: number
  giamToiDa: number
  giaTriGiamToiThieu: number
  soLuong: number
  soLuongSuDung: number
  thoiGianBatDau: string | null
  thoiGianKetThuc: string | null
  trangThaiPhieuGiamGia: 'CHUA_KICH_HOAT' | 'DANG_AP_DUNG' | 'HET_HAN' | 'HET_LUOT'
  entityStatus: 'ACTIVE' | 'INACTIVE'
  moTa: string
}

const router = useRouter()
const { bool: loading, setTrue: startLoading, setFalse: endLoading } = useBoolean(false)

// ================== FORMAT TIME ==================
const formatDateTime = (time: string | number | null) => {
  if (!time) return '---'
  return dayjs(time, 'YYYY-MM-DD HH:mm:ss').format('DD/MM/YYYY HH:mm:ss')
}

const formatDateForApi = (time: number | null) => {
  if (!time) return null
  return dayjs(time).format('YYYY-MM-DD HH:mm:ss')
}

// ================== MODEL ==================
const initialModel = {
  searchText: '',
  loaiGiamGia: null as 'PHAN_TRAM' | 'TIEM' | null,
  doiTuongApDung: null as 'TAT_CA' | 'CA_NHAN' | null,
  trangThaiPhieuGiamGia: null as string | null,
  thoiGian: null as [number, number] | null,
}

const model = ref({ ...initialModel })
const listData = ref<PhieuGiamGia[]>([])

// ================== PAGINATION ==================
const pagination = reactive({
  page: 1,
  pageSize: 5,
  itemCount: 0,
  showSizePicker: true,
  pageSizes: [5, 10, 20, 50, 100],
  onChange: (page: number) => {
    pagination.page = page
    fetchData()
  },
  onUpdatePageSize: (pageSize: number) => {
    pagination.pageSize = pageSize
    pagination.page = 1
    fetchData()
  },
})

// ================== API ==================
const fetchData = async () => {
  startLoading()
  try {
    const payload = {
      keyword: model.value.searchText || null,
      loaiGiamGia: model.value.loaiGiamGia || null,
      doiTuongApDung: model.value.doiTuongApDung || null,
      trangThaiPhieuGiamGia: model.value.trangThaiPhieuGiamGia || null,
      thoiGianBatDau: model.value.thoiGian ? formatDateForApi(model.value.thoiGian[0]) : null,
      thoiGianKetThuc: model.value.thoiGian ? formatDateForApi(model.value.thoiGian[1]) : null,
      page: pagination.page,
      size: pagination.pageSize,
    }
    const res = await searchPhieuGiamGia(payload)
    
    // Check if the response matches ResponseObject -> PageableObject structure
    const isResponseObject = res.data && res.data.data && typeof res.data.data.data !== 'undefined'
    
    const items = isResponseObject ? res.data.data.data : (res.data.content ?? res.data)
    
    listData.value = items.map((item: any) => ({
      id: item.id,
      maPhieuGiamGia: item.maPhieuGiamGia,
      tenPhieuGiamGia: item.tenPhieuGiamGia,
      loaiGiamGia: item.loaiGiamGia,
      doiTuongApDung: item.doiTuongApDung ?? 'TAT_CA',
      giaTriGiam: Number(item.giaTriGiam ?? 0),
      giamToiDa: Number(item.giamToiDa ?? 0),
      giaTriGiamToiThieu: Number(item.giaTriGiamToiThieu ?? 0),
      soLuong: Number(item.soLuong ?? 0),
      soLuongSuDung: Number(item.soLuongSuDung ?? 0),
      thoiGianBatDau: item.thoiGianBatDau,
      thoiGianKetThuc: item.thoiGianKetThuc,
      trangThaiPhieuGiamGia: item.trangThaiPhieuGiamGia,
      entityStatus: item.entityStatus,
      moTa: item.moTa ?? '',
    }))
    
    pagination.itemCount = isResponseObject ? res.data.data.totalElements : (res.data.totalElements ?? listData.value.length)
  } finally {
    endLoading()
  }
}

// ================== ACTIONS ==================
const handleReset = () => {
  model.value = { ...initialModel }
}

const handleExport = () => {
  if (!listData.value.length) {
    window.$message.warning('Không có dữ liệu để xuất')
    return
  }

  const rows = listData.value.map((row, index) => ({
    STT: index + 1,
    'Mã phiếu': row.maPhieuGiamGia,
    'Tên phiếu': row.tenPhieuGiamGia,
    'Loại giảm': row.loaiGiamGia === 'PHAN_TRAM' ? 'Phần trăm' : 'Tiền mặt',
    'Đối tượng': row.doiTuongApDung === 'TAT_CA' ? 'Công khai' : 'Cá nhân',
    'Giá trị giảm':
      row.loaiGiamGia === 'PHAN_TRAM'
        ? `${row.giaTriGiam}%`
        : `${row.giaTriGiam?.toLocaleString()} đ`,
    'Giảm tối đa': row.giamToiDa?.toLocaleString() + ' đ',
    'Đơn tối thiểu': row.giaTriGiamToiThieu?.toLocaleString() + ' đ',
    'Số lượng': row.soLuong === 0 ? 'Vô hạn' : row.soLuong,
    'Đã dùng': row.soLuongSuDung,
    'Ngày bắt đầu': row.thoiGianBatDau
      ? dayjs(row.thoiGianBatDau, 'YYYY-MM-DD HH:mm:ss').format('DD/MM/YYYY HH:mm:ss')
      : '---',
    'Ngày kết thúc': row.thoiGianKetThuc
      ? dayjs(row.thoiGianKetThuc, 'YYYY-MM-DD HH:mm:ss').format('DD/MM/YYYY HH:mm:ss')
      : '---',
    'Trạng thái':
      {
        CHUA_KICH_HOAT: 'Chưa kích hoạt',
        DANG_AP_DUNG: 'Đang áp dụng',
        HET_HAN: 'Hết hạn',
        HET_LUOT: 'Hết lượt',
      }[row.trangThaiPhieuGiamGia] || '',
    'Hoạt động': row.entityStatus === 'ACTIVE' ? 'Hoạt động' : 'Không hoạt động',
    'Mô tả': row.moTa,
  }))

  const ws = XLSX.utils.json_to_sheet(rows)
  const wb = XLSX.utils.book_new()
  XLSX.utils.book_append_sheet(wb, ws, 'Phiếu giảm giá')

  const colWidths = Object.keys(rows[0]).map((key) => ({
    wch:
      Math.max(key.length, ...rows.map((r) => String(r[key as keyof typeof r] ?? '').length)) + 2,
  }))
  ws['!cols'] = colWidths

  XLSX.writeFile(wb, `phieu-giam-gia-${dayjs().format('DD-MM-YYYY')}.xlsx`)
  window.$message.success('Xuất Excel thành công')
}

const handleAdd = () => router.push('/phieu-giam-gia/create')
const handleEdit = (id: string) => router.push(`/phieu-giam-gia/update/${id}`)

const handleToggleStatus = async (row: PhieuGiamGia) => {
  if (row.trangThaiPhieuGiamGia === 'HET_HAN' || row.trangThaiPhieuGiamGia === 'HET_LUOT') {
    window.$message.warning('Không thể thay đổi trạng thái phiếu đã hết hạn hoặc hết lượt')
    return
  }
  const newStatus = row.entityStatus === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE'
  const actionText = newStatus === 'ACTIVE' ? 'kích hoạt' : 'hủy'
  
  window.$dialog?.warning({
    title: 'Xác nhận thay đổi',
    content: `Bạn có chắc muốn ${actionText} phiếu giảm giá này?`,
    positiveText: 'Xác nhận',
    negativeText: 'Đóng',
    onPositiveClick: async () => {
      try {
        await changeStatusPhieuGiamGia(row.id, newStatus)
        window.$message.success('Cập nhật trạng thái thành công')
        fetchData()
      } catch {
        window.$message.error('Cập nhật trạng thái thất bại')
      }
    }
  })
}

const trangThaiDongMap: Record<string, { type: any; label: string }> = {
  CHUA_KICH_HOAT: { type: 'default', label: 'Chưa kích hoạt' },
  DANG_AP_DUNG: { type: 'success', label: 'Đang áp dụng' },
  HET_HAN: { type: 'error', label: 'Hết hạn' },
  HET_LUOT: { type: 'warning', label: 'Hết lượt' },
}

// ================== TABLE ==================
const columns: DataTableColumns<PhieuGiamGia> = [
  {
    title: 'STT',
    key: 'stt',
    align: 'center',
    width: 60,
    render: (_, index) => (pagination.page - 1) * pagination.pageSize + index + 1,
  },
  { title: 'Mã', key: 'maPhieuGiamGia', align: 'center', width: 110 },
  {
    title: 'Tên',
    key: 'tenPhieuGiamGia',
    align: 'center',
    width: 200,
    ellipsis: { tooltip: true },
  },
  {
    title: 'Loại',
    key: 'loaiGiamGia',
    align: 'center',
    width: 120,
    render: (row) => {
      const label = row.loaiGiamGia === 'PHAN_TRAM' ? 'Phần trăm' : 'Tiền mặt'
      const type = row.loaiGiamGia === 'PHAN_TRAM' ? 'info' : 'success'
      return <NTag type={type} round={true}>{label}</NTag>
    },
  },
  {
    title: 'Đối tượng',
    key: 'doiTuongApDung',
    align: 'center',
    width: 120,
    render: (row) => {
      const label = row.doiTuongApDung === 'TAT_CA' ? 'Công khai' : 'Cá nhân'
      const type = row.doiTuongApDung === 'TAT_CA' ? 'success' : 'warning'
      return <NTag type={type} round={true}>{label}</NTag>
    },
  },
  {
    title: 'Số lượng',
    key: 'soLuong',
    align: 'center',
    width: 110,
    render: (row) => (
      <div style="text-align:center">
        <div>{row.soLuong === 0 ? 'Vô hạn' : row.soLuong}</div>
        <div style="color:#888">Đã dùng: {row.soLuongSuDung}</div>
      </div>
    ),
  },
  {
    title: 'Chi tiết ưu đãi',
    key: 'chiTietUuDai',
    align: 'center',
    width: 220,
    render: (row) => (
      <div style="text-align:center">
        {row.loaiGiamGia === 'PHAN_TRAM' ? (
          <>
            <div style="color:#d03050;font-weight:600">Giảm: {row.giaTriGiam}%</div>
            <div>Tối đa: {row.giamToiDa?.toLocaleString()} đ</div>
            <div>Đơn tối thiểu: {row.giaTriGiamToiThieu?.toLocaleString()} đ</div>
          </>
        ) : (
          <>
            <div style="color:#d03050;font-weight:600">
              Giảm: {row.giaTriGiam?.toLocaleString()} đ
            </div>
            <div>Tối đa: {row.giamToiDa?.toLocaleString()} đ</div>
            <div>Đơn tối thiểu: {row.giaTriGiamToiThieu?.toLocaleString()} đ</div>
          </>
        )}
      </div>
    ),
  },
  {
    title: 'Thời gian áp dụng',
    key: 'thoiGianApDung',
    align: 'center',
    width: 220,
    render: (row) => {
      if (!row.thoiGianBatDau || !row.thoiGianKetThuc) return '---'
      return (
        <div style="display:inline-block;text-align:left;">
          <div><span style="display:inline-block;width:35px;color:#888">Từ:</span> {formatDateTime(row.thoiGianBatDau)}</div>
          <div style="margin-top:4px"><span style="display:inline-block;width:35px;color:#888">Đến:</span> {formatDateTime(row.thoiGianKetThuc)}</div>
        </div>
      )
    },
  },
  {
    title: 'Trạng thái',
    key: 'trangThai',
    align: 'center',
    width: 140,
    render: (row) => {
      const isExpiredStatus =
        row.trangThaiPhieuGiamGia === 'HET_HAN' || row.trangThaiPhieuGiamGia === 'HET_LUOT'

      if (isExpiredStatus) {
        const s = trangThaiDongMap[row.trangThaiPhieuGiamGia]
        return (
          <NTag type={s.type} bordered={false} round={true}>
            {s.label}
          </NTag>
        )
      }

      if (row.entityStatus === 'INACTIVE') {
        return (
          <NTag type="error" bordered={false} round={true}>
            Không hoạt động
          </NTag>
        )
      }

      const s = trangThaiDongMap[row.trangThaiPhieuGiamGia]
      return (
        <NTag type={s?.type || 'default'} bordered={false} round={true}>
          {s?.label || 'Không xác định'}
        </NTag>
      )
    },
  },
  {
    title: 'Hành động',
    key: 'actions',
    align: 'center',
    width: 120,
    render: (row) => {
      const isFullyLocked = row.trangThaiPhieuGiamGia === 'HET_LUOT'

      return (
        <NSpace justify="center">
          {!isFullyLocked ? (
            <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
              {{
                trigger: () => (
                  <NButton size="medium" style="background:#f5ecd9;padding:6px 10px;border:none;border-radius:8px;" onClick={() => handleEdit(row.id)}>
                    <icon-park-outline-edit style="color: #A88148; font-size: 18px;" />
                  </NButton>
                ),
                default: () => row.trangThaiPhieuGiamGia === 'HET_HAN' ? 'Gia hạn phiếu' : 'Chỉnh sửa',
              }}
            </NTooltip>
          ) : (
            <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
              {{
                trigger: () => (
                  <NButton size="medium" style="background:#f5ecd9;padding:6px 10px;border:none;border-radius:8px; opacity: 0.6;" disabled>
                    <icon-park-outline-edit style="color: #A88148; font-size: 18px;" />
                  </NButton>
                ),
                default: () => 'Phiếu đã hết lượt, không thể chỉnh sửa',
              }}
            </NTooltip>
          )}
          <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
            {{
              trigger: () => (
                <div style="display: flex; align-items: center; justify-content: center; height: 100%;">
                  <NSwitch
                    size="small"
                    value={(row.trangThaiPhieuGiamGia === 'HET_HAN' || row.trangThaiPhieuGiamGia === 'HET_LUOT') ? false : row.entityStatus === 'ACTIVE'}
                    disabled={row.trangThaiPhieuGiamGia === 'HET_HAN' || row.trangThaiPhieuGiamGia === 'HET_LUOT'}
                    themeOverrides={{ railColorActive: '#A88148' }}
                    onUpdateValue={() => handleToggleStatus(row)}
                  />
                </div>
              ),
              default: () =>
                (row.trangThaiPhieuGiamGia === 'HET_HAN' || row.trangThaiPhieuGiamGia === 'HET_LUOT')
                  ? 'Không thể thay đổi trạng thái'
                  : row.entityStatus === 'ACTIVE'
                    ? 'Đang hoạt động'
                    : 'Không hoạt động',
            }}
          </NTooltip>
        </NSpace>
      )
    },
  },
]

// ================== WATCH ==================
watch(
  model,
  () => {
    pagination.page = 1
    fetchData()
  },
  { deep: true }
)
onMounted(fetchData)
</script>

<template>
  <div class="flex flex-col p-4 bg-gray-50">
    <NSpace vertical size="large">
      <div class="mb-2">
        <h1 class="text-2xl font-bold text-gray-800 tracking-tight m-0">Quản lý phiếu giảm giá</h1>
      </div>

      <NCard title="Bộ lọc tìm kiếm" class="shadow-sm border-none rounded-xl mb-4">
        <NForm label-placement="top" :show-feedback="false">
          <NGrid :cols="24" :x-gap="12" :y-gap="12">
            <NFormItemGi :span="5" label="Tên hoặc mã phiếu">
              <NInput v-model:value="model.searchText" placeholder="Nhập tên hoặc mã" clearable />
            </NFormItemGi>

            <NFormItemGi :span="4" label="Kiểu giảm">
              <NSelect
                v-model:value="model.loaiGiamGia"
                placeholder="Tất cả"
                :options="[
                  { label: 'Phần trăm', value: 'PHAN_TRAM' },
                  { label: 'Tiền mặt', value: 'TIEM' },
                ]"
                clearable
              />
            </NFormItemGi>

            <NFormItemGi :span="3" label="Đối tượng">
              <NSelect
                v-model:value="model.doiTuongApDung"
                placeholder="Tất cả"
                :options="[
                  { label: 'Công khai', value: 'TAT_CA' },
                  { label: 'Cá nhân', value: 'CA_NHAN' },
                ]"
                clearable
              />
            </NFormItemGi>

            <NFormItemGi :span="4" label="Trạng thái">
              <NSelect
                v-model:value="model.trangThaiPhieuGiamGia"
                placeholder="Tất cả"
                :options="[
                  { label: 'Chưa kích hoạt', value: 'CHUA_KICH_HOAT' },
                  { label: 'Đang áp dụng', value: 'DANG_AP_DUNG' },
                  { label: 'Hết hạn', value: 'HET_HAN' },
                  { label: 'Hết lượt', value: 'HET_LUOT' },
                ]"
                clearable
              />
            </NFormItemGi>

            <NFormItemGi :span="7" label="Thời gian">
              <NDatePicker
                v-model:value="model.thoiGian"
                type="datetimerange"
                clearable
                style="width: 100%"
                format="dd/MM/yyyy HH:mm:ss"
                :actions="null"
              />
            </NFormItemGi>

            <NFormItemGi :span="1" label=" ">
              <div style="display: flex; justify-content: flex-end; width: 100%;">
                <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
                  <template #trigger>
                    <NButton color="#A88148" style="padding: 0 14px; border-radius: 4px; width: 100%; height: 34px;" @click="handleReset">
                      <template #icon><icon-park-outline-refresh style="color: white;" /></template>
                    </NButton>
                  </template>
                  <span>Làm mới bộ lọc</span>
                </NTooltip>
              </div>
            </NFormItemGi>
          </NGrid>
        </NForm>
      </NCard>

      <NCard class="shadow-sm border-none rounded-xl">
        <div class="mb-6 flex items-start gap-3 flex-col">
          <div class="flex items-center gap-2 w-full">
            <div class="w-8 h-8 rounded-lg bg-orange-50 flex items-center justify-center text-[#A88148]">
              <icon-park-outline-file-editing />
            </div>
            <div>
              <h2 class="text-base font-bold text-gray-800 m-0">Danh sách phiếu giảm giá</h2>
              <p class="text-xs text-gray-500 m-0">Quản lý các phiếu giảm giá</p>
            </div>

            <div class="ml-auto flex items-center gap-2">
              <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
                <template #trigger>
                <NButton class="shift-guard-mutate" color="#A88148" style="border-radius: 6px; font-weight: 600; padding: 0 20px; font-size: 15px; height: 34px;" @click="handleExport">
                    <template #icon><icon-park-outline-excel style="color: white; font-size: 18px;" /></template>
                  </NButton>
                </template>
                <span>Xuất Excel</span>
              </NTooltip>

              <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
                <template #trigger>
                <NButton class="shift-guard-mutate" color="#A88148" style="border-radius: 6px; font-weight: 600; padding: 0 14px; font-size: 15px; height: 34px;" @click="handleAdd">
                    <template #icon><icon-park-outline-plus style="color: white; font-size: 18px;" /></template>
                  </NButton>
                </template>
                <span>Thêm phiếu giảm giá</span>
              </NTooltip>
            </div>
          </div>
        </div>

        <NSpace vertical size="large">
          <NDataTable
            :columns="columns"
            :data="listData"
            :loading="loading"
            :scroll-x="1420"
            bordered
            striped
            size="small"
          />

          <div class="flex items-center justify-between w-full">
            <!-- Trái: tổng số -->
            <span class="text-sm text-gray-500">Tổng {{ pagination.itemCount }} phiếu giảm giá</span>

            <!-- Giữa: số trang -->
            <NPagination
              v-model:page="pagination.page"
              :page-count="Math.ceil(pagination.itemCount / pagination.pageSize)"
              :page-size="pagination.pageSize"
              :page-slot="7"
              :show-size-picker="false"
              @update:page="pagination.onChange"
            />

            <!-- Phải: chọn số phần tử / trang -->
            <NSelect
              v-model:value="pagination.pageSize"
              :options="[
                { label: '5 / trang', value: 5 },
                { label: '10 / trang', value: 10 },
                { label: '20 / trang', value: 20 },
                { label: '30 / trang', value: 30 },
                { label: '50 / trang', value: 50 },
              ]"
              size="small"
              style="width: 120px;"
              @update:value="pagination.onUpdatePageSize"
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
