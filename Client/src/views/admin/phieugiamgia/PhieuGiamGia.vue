<script setup lang="tsx">
import type { DataTableColumns } from 'naive-ui'
import { useBoolean } from '@/hooks'
import { NButton, NTag, NTooltip, NSpace, NSwitch } from 'naive-ui'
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
  thoiGian: null as [number, number] | null,
}

const model = ref({ ...initialModel })
const listData = ref<PhieuGiamGia[]>([])

// ================== PAGINATION ==================
const pagination = reactive({
  page: 1,
  pageSize: 10,
  itemCount: 0,
  showSizePicker: true,
  pageSizes: [10, 20, 50, 100],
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
      thoiGianBatDau: model.value.thoiGian ? formatDateForApi(model.value.thoiGian[0]) : null,
      thoiGianKetThuc: model.value.thoiGian ? formatDateForApi(model.value.thoiGian[1]) : null,
      page: pagination.page - 1,
      size: pagination.pageSize,
    }
    const res = await searchPhieuGiamGia(payload)
    const data = res.data.content ?? res.data
    listData.value = data.map((item: any) => ({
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
    pagination.itemCount = res.data.totalElements ?? listData.value.length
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
  try {
    await changeStatusPhieuGiamGia(row.id, newStatus)
    window.$message.success('Cập nhật trạng thái thành công')
    fetchData()
  } catch {
    window.$message.error('Cập nhật trạng thái thất bại')
  }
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
      return <NTag type={type}>{label}</NTag>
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
      return <NTag type={type}>{label}</NTag>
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
        <div style="font-size:12px;color:#888">Đã dùng: {row.soLuongSuDung}</div>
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
        <div style="text-align:center">
          <div>Từ: {formatDateTime(row.thoiGianBatDau)}</div>
          <div>Đến: {formatDateTime(row.thoiGianKetThuc)}</div>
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
          <NTag type={s.type} bordered={false}>
            {s.label}
          </NTag>
        )
      }

      if (row.entityStatus === 'INACTIVE') {
        return (
          <NTag type="error" bordered={false}>
            Không hoạt động
          </NTag>
        )
      }

      const s = trangThaiDongMap[row.trangThaiPhieuGiamGia]
      return (
        <NTag type={s?.type || 'default'} bordered={false}>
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
      const isExpired =
        row.trangThaiPhieuGiamGia === 'HET_HAN' || row.trangThaiPhieuGiamGia === 'HET_LUOT'

      return (
        <NSpace justify="center">
          {!isExpired ? (
            <NTooltip trigger="hover">
              {{
                trigger: () => (
                  <NButton size="small" color="#b08d57" onClick={() => handleEdit(row.id)}>
                    <icon-park-outline-edit />
                  </NButton>
                ),
                default: () => 'Chỉnh sửa',
              }}
            </NTooltip>
          ) : (
            <NTooltip trigger="hover">
              {{
                trigger: () => (
                  <NButton size="small" color="#b08d57" disabled>
                    <icon-park-outline-edit />
                  </NButton>
                ),
                default: () => 'Phiếu đã hết hạn/hết lượt, không thể chỉnh sửa',
              }}
            </NTooltip>
          )}
          <NTooltip trigger="hover">
            {{
              trigger: () => (
                <NSwitch
                  size="small"
                  value={isExpired ? false : row.entityStatus === 'ACTIVE'}
                  disabled={isExpired}
                  onUpdateValue={() => handleToggleStatus(row)}
                />
              ),
              default: () =>
                isExpired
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
  <div class="p-4 custom-font">
    <n-card title="Bộ lọc tìm kiếm" class="mb-4">
      <n-form label-placement="top">
        <n-grid :cols="24" :x-gap="16" :y-gap="8">
          <n-grid-item :span="7">
            <n-input
              v-model:value="model.searchText"
              placeholder="Tên hoặc mã phiếu giảm giá"
              clearable
            />
          </n-grid-item>
          <n-grid-item :span="4">
            <n-select
              v-model:value="model.loaiGiamGia"
              placeholder="Kiểu giảm"
              :options="[
                { label: 'Phần trăm', value: 'PHAN_TRAM' },
                { label: 'Tiền mặt', value: 'TIEM' },
              ]"
              clearable
            />
          </n-grid-item>
          <n-grid-item :span="4">
            <n-select
              v-model:value="model.doiTuongApDung"
              placeholder="Đối tượng"
              :options="[
                { label: 'Công khai', value: 'TAT_CA' },
                { label: 'Cá nhân', value: 'CA_NHAN' },
              ]"
              clearable
            />
          </n-grid-item>
          <n-grid-item :span="7">
            <n-date-picker
              v-model:value="model.thoiGian"
              type="datetimerange"
              clearable
              style="width: 100%"
              format="dd/MM/yyyy HH:mm:ss"
              :actions="null"
            />
          </n-grid-item>
          <n-grid-item :span="2">
            <NTooltip trigger="hover">
              <template #trigger>
                <n-button @click="handleReset">
                  <icon-park-outline-refresh />
                </n-button>
              </template>
              Làm mới bộ lọc
            </NTooltip>
          </n-grid-item>
        </n-grid>
      </n-form>
    </n-card>

    <n-card title="Danh sách phiếu giảm giá">
      <template #header-extra>
        <n-space>
          <NTooltip trigger="hover">
            <template #trigger>
              <NButton color="#b08d57" @click="handleAdd">
                <template #icon><icon-park-outline-plus /></template>
                Thêm mới
              </NButton>
            </template>
            Thêm mới phiếu giảm giá
          </NTooltip>
          <NTooltip trigger="hover">
            <template #trigger>
              <NButton color="#b08d57" ghost @click="handleExport">
                <template #icon><icon-park-outline-excel /></template>
                Xuất Excel
              </NButton>
            </template>
            Xuất dữ liệu ra Excel
          </NTooltip>
        </n-space>
      </template>

      <n-data-table
        :columns="columns"
        :data="listData"
        :loading="loading"
        :pagination="pagination"
        :scroll-x="1420"
        :single-line="false"
        class="custom-table"
      />
    </n-card>
  </div>
</template>

<style scoped>
.custom-font {
  font-size: 17px;
}
:deep(.n-card-header__main) {
  font-size: 18px;
  font-weight: 600;
}
:deep(.n-data-table .n-data-table-th) {
  font-size: 16px;
  font-weight: 600;
}
:deep(.n-data-table .n-data-table-td) {
  font-size: 16px;
}
:deep(.n-form-item-label) {
  font-size: 16px;
  font-weight: 500;
}
:deep(.n-tag) {
  font-size: 14px;
}
</style>
