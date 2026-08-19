<script setup lang="ts">
import { computed, onMounted, ref, watch, h } from 'vue'
import {
  NButton,
  NTag,
  NTooltip,
  NSpace,
  NDatePicker,
  NCard,
  NDataTable,
  NUpload,
  NInput,
  NModal,
  NPagination,
  NSelect,
} from 'naive-ui'
import { getAllCaLam, quickCreateDemoCaLam } from '@/service/api/admin/calam'
import type { CaLamResponse } from '@/service/api/admin/calam'
import { getAllNhanVien } from '@/service/api/admin/nhanvien'
import {
  getLichLam,
  copyPreviousWeek,
  copyPreviousMonth,
  downloadTemplateLichLam,
  importLichLam,
} from '@/service/api/admin/lichlam'
import type { LichLamResponse, NhanVienInfo } from '@/service/api/admin/lichlam'
import {
  Copy,
  Refresh,
  Plus,
  Table,
  List,
  EditTwo,
  Download,
  Upload,
} from '@icon-park/vue-next'
import dayjs from 'dayjs'
import 'dayjs/locale/vi'
import AssignmentModal from './components/AssignmentModal.vue'
import { useAuthStore, useGiaoCaStore } from '@/store'

dayjs.locale('vi')

const giaoCaStore = useGiaoCaStore()
const isQuickCreating = ref(false)

function getMonday(d: dayjs.Dayjs) {
  const day = d.day()
  const diff = day === 0 ? -6 : 1 - day
  return d.add(diff, 'day').startOf('day')
}

const authStore = useAuthStore()
const isAdmin = computed(() => authStore.userRole === 'ADMIN')

const currentDate = ref(dayjs().format('YYYY-MM-DD'))
const weekStartDate = ref(getMonday(dayjs()).format('YYYY-MM-DD'))
const weekEndDate = ref(getMonday(dayjs()).add(6, 'day').format('YYYY-MM-DD'))
const datePickerValue = ref<any>([
  getMonday(dayjs()).valueOf(),
  getMonday(dayjs()).add(6, 'day').valueOf(),
])
const datePickerShow = ref(false)
const activeShifts = ref<CaLamResponse[]>([])
const schedules = ref<LichLamResponse[]>([])
// Mặc định vào màn xếp lịch hiện dạng "Lịch biểu" (grid) thay vì "Danh sách" (list).
const viewMode = ref<'grid' | 'list'>('grid')
const timeScope = ref<'day' | 'week' | 'month'>('week')
const isLoading = ref(false)
const searchQuery = ref('')
const currentPage = ref(1)
const pageSize = ref(5)

const showAssignmentModal = ref(false)
const selectedCellDate = ref<string | null>(null)
const selectedCellShift = ref<CaLamResponse | null>(null)
const selectedCellEmployees = ref<NhanVienInfo[]>([])
const selectedCellDescription = ref('')

const weekDays = computed(() => {
  if (timeScope.value === 'day') {
    const day = dayjs(currentDate.value)
    return [
      {
        dateStr: day.format('YYYY-MM-DD'),
        dayLabel: day.format('dddd'),
        dateLabel: day.format('DD-MM'),
        isToday: day.format('YYYY-MM-DD') === dayjs().format('YYYY-MM-DD'),
      },
    ]
  } else if (timeScope.value === 'week') {
    const start = dayjs(weekStartDate.value)
    const end = dayjs(weekEndDate.value)
    const diffDays = end.diff(start, 'day') + 1
    const daysToShow = Math.min(Math.max(diffDays, 1), 31)
    return Array.from({ length: daysToShow }, (_, i) => {
      const day = start.add(i, 'day')
      const dayOfWeek = day.day()
      return {
        dateStr: day.format('YYYY-MM-DD'),
        dayLabel: dayOfWeek === 0 ? 'CN' : `Thứ ${dayOfWeek + 1}`,
        dateLabel: day.format('DD-MM'),
        isToday: day.format('YYYY-MM-DD') === dayjs().format('YYYY-MM-DD'),
      }
    })
  } else {
    const start = dayjs(currentDate.value).startOf('month')
    const daysInMonth = start.daysInMonth()
    return Array.from({ length: daysInMonth }, (_, i) => {
      const day = start.add(i, 'day')
      const dayOfWeek = day.day()
      return {
        dateStr: day.format('YYYY-MM-DD'),
        dayLabel: dayOfWeek === 0 ? 'CN' : `T${dayOfWeek + 1}`,
        dateLabel: day.format('DD-MM'),
        isToday: day.format('YYYY-MM-DD') === dayjs().format('YYYY-MM-DD'),
      }
    })
  }
})

const weekRangeLabel = computed(() => {
  if (weekDays.value.length === 0) return ''
  if (timeScope.value === 'day') {
    return `Ngày: ${dayjs(currentDate.value).format('DD-MM-YYYY')}`
  } else if (timeScope.value === 'week') {
    return `Tuần từ: ${dayjs(weekStartDate.value).format('DD-MM-YYYY')} đến ${dayjs(weekEndDate.value).format('DD-MM-YYYY')}`
  } else {
    return `Tháng: ${dayjs(currentDate.value).format('M-YYYY')}`
  }
})

const tableMinWidth = computed(() => {
  if (timeScope.value === 'day') return '100%'
  const columnWidth = 180
  const firstColumnWidth = 160
  return `${firstColumnWidth + weekDays.value.length * columnWidth}px`
})

function handleGoThisWeek() {
  timeScope.value = 'week'
  const monday = getMonday(dayjs())
  const sunday = monday.add(6, 'day')
  weekStartDate.value = monday.format('YYYY-MM-DD')
  weekEndDate.value = sunday.format('YYYY-MM-DD')
  datePickerValue.value = [monday.valueOf(), sunday.valueOf()]
}

function handleGoThisMonth() {
  timeScope.value = 'month'
  currentDate.value = dayjs().format('YYYY-MM-DD')
  datePickerValue.value = dayjs().startOf('month').valueOf()
}

function handleDatePickerChange(val: any) {
  if (!val) return
  if (timeScope.value === 'day') {
    currentDate.value = dayjs(val).format('YYYY-MM-DD')
    datePickerShow.value = false
  } else if (timeScope.value === 'week') {
    if (Array.isArray(val) && val.length === 2) {
      weekStartDate.value = dayjs(val[0]).format('YYYY-MM-DD')
      weekEndDate.value = dayjs(val[1]).format('YYYY-MM-DD')
      datePickerShow.value = false
    }
  } else if (timeScope.value === 'month') {
    const monthStr = dayjs(val).format('YYYY-MM')
    currentDate.value = `${monthStr}-01`
    datePickerShow.value = false
  }
}

async function fetchData() {
  if (weekDays.value.length === 0) return
  isLoading.value = true
  try {
    const shiftsRes = await getAllCaLam({ page: 1, size: 100, trangThai: 0 } as any)
    activeShifts.value = (shiftsRes.items || []).slice().sort((a, b) =>
      (a.thoiGianBatDau || '').localeCompare(b.thoiGianBatDau || '')
    )
    const startStr = weekDays.value[0].dateStr
    const endStr = weekDays.value[weekDays.value.length - 1].dateStr
    const schedulesRes = await getLichLam(startStr, endStr)
    schedules.value = schedulesRes
  } catch (error: any) {
    window.$message.error(error.message || 'Lỗi khi tải dữ liệu lịch làm việc')
  } finally {
    isLoading.value = false
  }
}

watch([currentDate, timeScope, weekStartDate, weekEndDate], () => {
  fetchData()
})

onMounted(() => {
  fetchData()
})

/**
 * Nút "Làm mới": đưa toàn bộ bộ lọc về trạng thái ban đầu
 * (xóa ô tìm kiếm, đưa khoảng thời gian về tuần hiện tại) rồi tải lại dữ liệu.
 * Gọi fetchData() trực tiếp ở cuối vì nếu các giá trị reset trùng với giá trị
 * hiện tại (đã sẵn ở tuần này), watch sẽ không bắn nên không thể trông chờ vào watch.
 */
function handleReset() {
  searchQuery.value = ''
  currentPage.value = 1
  timeScope.value = 'week'
  const monday = getMonday(dayjs())
  const sunday = monday.add(6, 'day')
  weekStartDate.value = monday.format('YYYY-MM-DD')
  weekEndDate.value = sunday.format('YYYY-MM-DD')
  currentDate.value = dayjs().format('YYYY-MM-DD')
  datePickerValue.value = [monday.valueOf(), sunday.valueOf()]
  fetchData()
}

function getAssignmentsForCell(dateStr: string, caLamId: string): NhanVienInfo[] {
  const match = schedules.value.find(
    (s) => s.ngayLamViec === dateStr && s.caLamId === caLamId
  )
  let nvList = match?.nhanViens || []
  if (!isAdmin.value && authStore.userInfo?.id) {
    nvList = nvList.filter((nv) => String(nv.id) === String(authStore.userInfo?.id))
  }
  return nvList
}

function getDescriptionForCell(dateStr: string, caLamId: string): string {
  const match = schedules.value.find(
    (s) => s.ngayLamViec === dateStr && s.caLamId === caLamId
  )
  return match?.moTa || ''
}

function openAssignment(dateStr: string, shift: CaLamResponse) {
  selectedCellDate.value = dateStr
  selectedCellShift.value = shift
  selectedCellEmployees.value = getAssignmentsForCell(dateStr, shift.id)
  selectedCellDescription.value = getDescriptionForCell(dateStr, shift.id)
  showAssignmentModal.value = true
}

async function handleCopyPreviousWeek() {
  isLoading.value = true
  try {
    const mondayStr = weekDays.value[0].dateStr
    await copyPreviousWeek(mondayStr)
    window.$message.success('Sao chép lịch làm việc tuần trước thành công!')
    await fetchData()
  } catch (error: any) {
    window.$message.error(error.message || 'Sao chép thất bại')
  } finally {
    isLoading.value = false
  }
}

async function handleCopyPreviousMonth() {
  isLoading.value = true
  try {
    const monthStartStr = dayjs(currentDate.value).startOf('month').format('YYYY-MM-DD')
    await copyPreviousMonth(monthStartStr)
    window.$message.success('Sao chép lịch làm việc tháng trước thành công!')
    await fetchData()
  } catch (error: any) {
    window.$message.error(error.message || 'Sao chép thất bại')
  } finally {
    isLoading.value = false
  }
}

async function handleDownloadTemplate() {
  try {
    await downloadTemplateLichLam()
    window.$message.success('Tải template thành công!')
  } catch (error: any) {
    window.$message.error(error.message || 'Tải template thất bại')
  }
}

async function handleImportExcel(data: any) {
  const file: File = data.file.file
  isLoading.value = true
  try {
    await importLichLam(file)
    window.$message.success('Import lịch làm việc thành công!')
    await fetchData()
  } catch (error: any) {
    window.$message.error(error.message || 'Import thất bại')
  } finally {
    isLoading.value = false
  }
  return false
}

function getAvatarBgColor(name: string): string {
  if (!name) return '#64748b'
  let hash = 0
  for (let i = 0; i < name.length; i++) {
    hash = name.charCodeAt(i) + ((hash << 5) - hash)
  }
  const colors = [
    '#3b82f6', '#10b981', '#6366f1', '#8b5cf6',
    '#ec4899', '#f59e0b', '#ef4444', '#14b8a6',
  ]
  return colors[Math.abs(hash) % colors.length]
}

const listData = computed(() => {
  const data: any[] = []
  schedules.value.forEach((s) => {
    let nvList = s.nhanViens || []
    if (!isAdmin.value && authStore.userInfo?.id) {
      nvList = nvList.filter((nv: any) => String(nv.id) === String(authStore.userInfo?.id))
      if (nvList.length === 0) return
    }
    data.push({
      id: s.id,
      ngayLamViec: s.ngayLamViec,
      caLamId: s.caLamId,
      tenCaLam: s.tenCaLam,
      thoiGian: `${s.thoiGianBatDau} - ${s.thoiGianKetThuc}`,
      maMau: s.maMau,
      nhanViens: nvList,
      moTa: s.moTa || '-',
    })
  })
  return data.sort((a, b) => dayjs(a.ngayLamViec).unix() - dayjs(b.ngayLamViec).unix())
})

const filteredListData = computed(() => {
  if (!searchQuery.value.trim()) return listData.value
  const query = searchQuery.value.trim().toLowerCase()
  return listData.value.filter((item) =>
    item.nhanViens.some((nv: NhanVienInfo) =>
      nv.hoVaTen.toLowerCase().includes(query) || nv.maNhanVien.toLowerCase().includes(query)
    )
  )
})

const totalItems = computed(() => filteredListData.value.length)

const pagedListData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredListData.value.slice(start, start + pageSize.value)
})

watch([searchQuery, filteredListData], () => {
  currentPage.value = 1
})

function changePage(page: number) {
  currentPage.value = page
}

function findShiftById(caLamId: string): CaLamResponse | null {
  return activeShifts.value.find((s) => s.id === caLamId) || null
}

const listColumns = computed<any>(() => [
  {
    title: 'STT',
    key: 'stt',
    align: 'center',
    width: 50,
    render: (_row: any, index: number) => index + 1,
  },
  {
    title: 'Ngày làm việc',
    key: 'ngayLamViec',
    align: 'center',
    width: 170,
    render: (row: any) => dayjs(row.ngayLamViec).format('dddd (DD/MM/YYYY)'),
  },
  {
    title: 'Ca làm',
    key: 'tenCaLam',
    align: 'center',
    width: 100,
    render: (row: any) =>
      h(NTag, { color: { color: row.maMau, textColor: '#fff' }, bordered: false,
        style: 'padding: 4px 10px; border-radius: 4px; font-weight: 500;' },
        { default: () => row.tenCaLam }),
  },
  {
    title: 'Thời gian',
    key: 'thoiGian',
    align: 'center',
    width: 150,
  },
  {
    title: 'Nhân viên làm việc',
    key: 'nhanViens',
    minWidth: 220,
    render: (row: any) => {
      if (!row.nhanViens || row.nhanViens.length === 0) return '-'
      return h(NSpace, { size: 'small' }, {
        default: () => row.nhanViens.map((nv: NhanVienInfo) =>
          h(NTag, { type: 'info', bordered: false },
            { default: () => `${nv.hoVaTen} (${nv.maNhanVien})` })
        ),
      })
    },
  },
  {
    title: 'Mô tả / Ghi chú',
    key: 'moTa',
    minWidth: 160,
  },
  {
    title: 'Thao tác',
    key: 'actions',
    align: 'center',
    width: 90,
    render: (row: any) => {
      const shiftObj = findShiftById(row.caLamId)
      return h(NTooltip, { trigger: 'hover' }, {
        default: () => (isAdmin.value ? 'Sửa lịch làm việc' : 'Xem chi tiết'),
        trigger: () => h(NButton, {
          class: 'shift-guard-mutate',
          size: 'medium',
          style: 'background:#A88148;padding:6px 10px;border:none;border-radius:8px;',
          onClick: () => { if (shiftObj) openAssignment(row.ngayLamViec, shiftObj) },
        }, () => h(EditTwo, { theme: 'outline', size: 18, fill: '#fff' })),
      })
    },
  },
])

const showDemoModal = ref(false)
const selectedNhanVienIds = ref<string[]>([])
const nhanVienOptions = ref<{ label: string; value: string }[]>([])

async function loadNhanVienOptions() {
  try {
    const res = await getAllNhanVien({ page: 1, size: 200 })
    nhanVienOptions.value = (res.items || []).map(nv => ({
      label: `${nv.hoVaTen} (${nv.maNhanVien})`,
      value: nv.id,
    }))
  } catch (e) {
    console.error('Không tải được danh sách nhân viên', e)
  }
}

function handleQuickCreateDemo() {
  selectedNhanVienIds.value = []
  loadNhanVienOptions()
  showDemoModal.value = true
}

async function confirmQuickCreateDemo() {
  isQuickCreating.value = true
  try {
    const payload = selectedNhanVienIds.value.length > 0 ? { nhanVienIds: selectedNhanVienIds.value } : undefined
    const res = await quickCreateDemoCaLam(payload)
    window.$message?.success(res?.message || 'Đã tự động tạo ca làm phù hợp và phân ca cho nhân viên!')
    showDemoModal.value = false
    await fetchData()
    await giaoCaStore.fetchShift()
  } catch (error: any) {
    window.$message?.error(error.message || 'Tạo ca làm demo thất bại')
  } finally {
    isQuickCreating.value = false
  }
}
</script>

<template>
  <div class="flex flex-col p-4 bg-gray-50 page-root">
    <AssignmentModal
      v-model:visible="showAssignmentModal"
      :date="selectedCellDate"
      :shift="selectedCellShift"
      :assigned-employees="selectedCellEmployees"
      :description="selectedCellDescription"
      @refresh="fetchData"
    />

    <NModal
      v-model:show="showDemoModal"
      preset="card"
      title="Tạo Ca Làm & Phân Ca Demo"
      style="width: 520px; border-radius: 12px;"
    >
      <div class="space-y-4">
        <div class="p-3 bg-amber-50 rounded-lg border border-amber-200">
          <div class="text-xs text-amber-700 font-semibold mb-1">THỜI GIAN BẮT ĐẦU CA</div>
          <div class="text-sm font-bold text-amber-900">Giờ hiện tại (Bắt đầu ngay lập tức để có thể Nhận Ca)</div>
        </div>
        <div>
          <label class="block text-xs font-semibold text-gray-600 mb-1.5">CHỌN NHÂN VIÊN VÀO CA</label>
          <NSelect
            v-model:value="selectedNhanVienIds"
            multiple
            clearable
            filterable
            :options="nhanVienOptions"
            placeholder="Chọn nhân viên (Để trống sẽ gán toàn bộ nhân viên)"
          />
          <p class="text-xs text-gray-400 mt-1">Để trống nếu muốn gán toàn bộ nhân viên vào ca này.</p>
        </div>
      </div>
      <template #footer>
        <div class="flex justify-end gap-2">
          <NButton @click="showDemoModal = false">Hủy</NButton>
          <NButton type="primary" color="#A88148" :loading="isQuickCreating" @click="confirmQuickCreateDemo">
            Tạo ca & Phân ca ngay
          </NButton>
        </div>
      </template>
    </NModal>

    <!-- Header -->
    <NCard class="shadow-sm border-none rounded-xl mb-4" :content-style="{ padding: '20px 24px' }">
      <div class="flex justify-between items-center flex-wrap gap-3 header-row">
        <div class="header-left">
          <h1 class="text-2xl font-bold text-gray-800 tracking-tight m-0">Xếp lịch nhân viên</h1>
          <p class="text-sm text-gray-500 m-0 mt-1">Quản lý và phân chia ca làm việc cho nhân viên</p>
        </div>
        <div class="header-right flex items-center gap-4 flex-wrap">
          <n-space align="center" wrap>
            <template v-if="isAdmin">
              <n-tooltip v-if="timeScope === 'week'" trigger="hover"
                style="--n-color: #A88148; background-color: #A88148; color: white;">
                <template #trigger>
                  <n-button class="shift-guard-mutate"
                    style="background:#A88148;padding:6px 10px;border:none;border-radius:8px;"
                    @click="handleCopyPreviousWeek">
                    <template #icon><Copy theme="outline" fill="#fff" size="18" /></template>
                  </n-button>
                </template>
                Sao chép tuần trước
              </n-tooltip>

              <n-tooltip v-if="timeScope === 'month'" trigger="hover"
                style="--n-color: #A88148; background-color: #A88148; color: white;">
                <template #trigger>
                  <n-button class="shift-guard-mutate"
                    style="background:#A88148;padding:6px 10px;border:none;border-radius:8px;"
                    @click="handleCopyPreviousMonth">
                    <template #icon><Copy theme="outline" fill="#fff" size="18" /></template>
                  </n-button>
                </template>
                Sao chép tháng trước
              </n-tooltip>

              <n-tooltip trigger="hover"
                style="--n-color: #A88148; background-color: #A88148; color: white;">
                <template #trigger>
                  <n-button class="shift-guard-mutate"
                    style="background:#A88148;padding:6px 10px;border:none;border-radius:8px;"
                    @click="handleDownloadTemplate">
                    <template #icon><Download theme="outline" fill="#fff" size="18" /></template>
                  </n-button>
                </template>
                Tải template
              </n-tooltip>

              <n-upload action="" :show-file-list="false" @before-upload="handleImportExcel">
                <n-tooltip trigger="hover"
                  style="--n-color: #A88148; background-color: #A88148; color: white;">
                  <template #trigger>
                    <n-button class="shift-guard-mutate"
                      style="background:#A88148;padding:6px 10px;border:none;border-radius:8px;">
                      <template #icon><Upload theme="outline" fill="#fff" size="18" /></template>
                    </n-button>
                  </template>
                  Import excel
                </n-tooltip>
              </n-upload>

              <n-tooltip trigger="hover">
                <template #trigger>
                  <n-button
                    type="primary"
                    secondary
                    style="border-radius: 8px; font-weight: 600; padding: 6px 14px;"
                    :loading="isQuickCreating"
                    @click="handleQuickCreateDemo"
                  >
                    <template #icon><Plus theme="outline" size="18" /></template>
                    Tạo ca & Phân ca demo
                  </n-button>
                </template>
                Tự động tạo ca làm phù hợp với giờ hiện tại và gán nhân viên để nhận ca ngay
              </n-tooltip>
            </template>

            <div class="view-tabs ml-2">
              <button class="tab-btn" :class="{ active: viewMode === 'grid' }" @click="viewMode = 'grid'">
                <Table class="mr-2" size="18" /> Lịch biểu
              </button>
              <button class="tab-btn" :class="{ active: viewMode === 'list' }" @click="viewMode = 'list'">
                <List class="mr-2" size="18" /> Danh sách
              </button>
            </div>
          </n-space>
        </div>
      </div>
    </NCard>

    <!-- Toolbar -->
    <NCard class="shadow-sm border-none rounded-xl mb-4" :content-style="{ padding: '14px 24px' }">
      <div class="flex items-center justify-between flex-wrap gap-3 toolbar-row">
        <div class="text-[15px] font-semibold text-[#A88148] bg-orange-50 px-4 py-2 rounded-lg whitespace-nowrap border border-[#f5ecd9]">
          {{ weekRangeLabel }}
        </div>
        <div class="flex items-center gap-3 flex-wrap toolbar-controls">
          <NInput v-if="viewMode === 'list'" v-model:value="searchQuery"
            placeholder="Tìm theo tên, mã nhân viên" clearable style="width: 220px;" />

          <NDatePicker
            v-model:value="datePickerValue"
            v-model:show="datePickerShow"
            :type="timeScope === 'week' ? 'daterange' : 'month'"
            :placeholder="timeScope === 'week' ? 'Chọn khoảng ngày' : 'Chọn tháng'"
            :format="timeScope === 'week' ? 'dd-MM-yyyy' : 'MM-yyyy'"
            :actions="[]"
            close-on-select
            update-value-on-close="false"
            input-readonly
            :style="{ width: timeScope === 'week' ? '220px' : '140px' }"
            @update:value="handleDatePickerChange"
          />

          <div class="flex items-center bg-gray-100 p-1 rounded-lg border border-gray-200 gap-0.5">
            <button class="px-3 py-1 text-sm font-medium rounded-md transition-all whitespace-nowrap border-none cursor-pointer"
              :class="timeScope === 'week' ? 'bg-[#A88148] text-white shadow-sm' : 'bg-transparent text-gray-500 hover:text-gray-700'"
              @click="handleGoThisWeek">
              Tuần này
            </button>
            <button class="px-3 py-1 text-sm font-medium rounded-md transition-all whitespace-nowrap border-none cursor-pointer"
              :class="timeScope === 'month' ? 'bg-[#A88148] text-white shadow-sm' : 'bg-transparent text-gray-500 hover:text-gray-700'"
              @click="handleGoThisMonth">
              Tháng này
            </button>
          </div>

          <!-- Nút Làm mới: KHÔNG dùng NTooltip wrapper, dùng title thuần -->
          <button
            class="refresh-btn"
            title="Làm mới"
            @click="handleReset"
          >
            <Refresh theme="outline" fill="#fff" size="18" />
          </button>
        </div>
      </div>
    </NCard>

    <!-- Main Content -->
    <NCard class="shadow-sm border-none rounded-xl" :content-style="{ padding: '16px' }">
      <n-spin :show="isLoading">
        <!-- GRID VIEW -->
        <div v-if="viewMode === 'grid'" class="grid-container border border-gray-100 rounded-xl overflow-hidden">
          <div class="table-responsive">
            <table class="schedule-table" :style="{ minWidth: tableMinWidth }">
              <colgroup>
                <col style="width: 160px; min-width: 160px; max-width: 160px" />
                <col v-for="day in weekDays" :key="day.dateStr" style="width: 180px; min-width: 180px" />
              </colgroup>
              <thead>
                <tr>
                  <th class="header-cell corner-cell">
                    <div class="corner-cell-content">CA / NGÀY</div>
                  </th>
                  <th v-for="day in weekDays" :key="day.dateStr"
                    class="header-cell" :class="{ 'is-today': day.isToday }">
                    <div class="day-label">{{ day.dayLabel }}</div>
                    <div class="date-label">{{ day.dateLabel }}</div>
                  </th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="shift in activeShifts" :key="shift.id">
                  <td class="shift-cell">
                    <div class="shift-cell-content">
                      <div class="shift-name-badge"
                        :style="shift.maMau ? {
                          backgroundColor: shift.maMau + '22', color: shift.maMau,
                          borderRadius: '6px', padding: '2px 10px',
                          display: 'inline-block', fontWeight: 700, fontSize: '15px',
                        } : {}">
                        {{ shift.tenCaLam }}
                      </div>
                      <div class="shift-time">
                        {{ shift.thoiGianBatDau.substring(0, 5) }} - {{ shift.thoiGianKetThuc.substring(0, 5) }}
                      </div>
                    </div>
                  </td>
                  <td v-for="day in weekDays" :key="day.dateStr"
                    class="cell-clickable" @click="openAssignment(day.dateStr, shift)">
                    <div class="cell-content">
                      <template v-if="getAssignmentsForCell(day.dateStr, shift.id).length > 0">
                        <div v-for="nv in getAssignmentsForCell(day.dateStr, shift.id)" :key="nv.id"
                          class="employee-card"
                          :style="shift.maMau ? { backgroundColor: shift.maMau + '18', borderLeftColor: shift.maMau } : {}"
                          :title="`${nv.hoVaTen} (${nv.maNhanVien})`">
                          <div class="employee-avatar"
                            :style="{ backgroundColor: shift.maMau || getAvatarBgColor(nv.hoVaTen) }">
                            <img v-if="nv.anhNhanVien" :src="nv.anhNhanVien"
                              style="width:100%;height:100%;border-radius:50%;object-fit:cover" />
                            <span v-else>{{ nv.hoVaTen.charAt(0).toUpperCase() }}</span>
                          </div>
                          <div class="employee-info">
                            <div class="employee-name">{{ nv.hoVaTen }}</div>
                            <div class="employee-code">{{ nv.maNhanVien }}</div>
                          </div>
                        </div>
                      </template>
                      <div v-if="isAdmin" class="empty-cell-hint">
                        <Plus size="16" class="mr-1" /><span>Phân ca</span>
                      </div>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>

        <!-- LIST VIEW -->
        <div v-else class="list-container">
          <NSpace vertical size="large">
            <NDataTable
              :columns="listColumns"
              :data="pagedListData"
              bordered striped size="small"
              :row-key="(row: any) => row.id"
              :scroll-x="900"
              class="list-table"
            />

            <div class="flex items-center justify-between w-full px-1">
              <span class="text-sm text-gray-500">Tổng {{ totalItems }} lịch làm</span>

              <NPagination
                :page="currentPage"
                :page-count="Math.max(Math.ceil(totalItems / pageSize), 1)"
                :page-size="pageSize"
                :page-slot="7"
                :show-size-picker="false"
                @update:page="changePage"
              />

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
                @update:value="(size: number) => { pageSize = size; currentPage = 1 }"
              />
            </div>
          </NSpace>
        </div>
      </n-spin>
    </NCard>
  </div>
</template>

<style scoped>
.page-root {
  width: 100%;
  min-width: 0;
  box-sizing: border-box;
}
.header-row,
.toolbar-row {
  min-width: 0;
}
.toolbar-controls {
  min-width: 0;
}
.view-tabs {
  display: flex;
  background-color: #f1f5f9;
  padding: 3px;
  border-radius: 8px;
  border: 1px solid #e2e8f0;
}
.tab-btn {
  display: flex;
  align-items: center;
  background: none;
  border: none;
  padding: 4px 12px;
  font-size: 14px;
  font-weight: 500;
  color: #64748b;
  cursor: pointer;
  border-radius: 6px;
  transition: all 0.2s ease;
  white-space: nowrap;
}
.tab-btn.active {
  background-color: #fff;
  color: #a88148;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}
.refresh-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: #A88148;
  border: none;
  border-radius: 8px;
  padding: 6px 10px;
  height: 34px;
  width: 38px;
  cursor: pointer;
  transition: background 0.2s ease, box-shadow 0.2s ease;
  flex-shrink: 0;
}
.refresh-btn:hover {
  background: #8a6a38;
  box-shadow: 0 2px 6px rgba(0,0,0,0.18);
}
.refresh-btn:active {
  transform: scale(0.94);
  background: #7a5e30;
}
.grid-container {
  background-color: #fff;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 4px 6px -1px rgba(0,0,0,0.05), 0 2px 4px -1px rgba(0,0,0,0.03);
  width: 100%;
  min-width: 0;
  box-sizing: border-box;
}
.table-responsive {
  width: 100%;
  max-width: 100%;
  overflow-x: auto;
  scrollbar-width: thin;
  scrollbar-color: #cbd5e1 transparent;
}
.table-responsive::-webkit-scrollbar { height: 6px; }
.table-responsive::-webkit-scrollbar-track { background: #f1f5f9; border-radius: 3px; }
.table-responsive::-webkit-scrollbar-thumb { background-color: #cbd5e1; border-radius: 3px; }
.table-responsive::-webkit-scrollbar-thumb:hover { background-color: #94a3b8; }
.table-responsive::-webkit-scrollbar-button { display: none; }
.schedule-table {
  border-collapse: collapse;
  table-layout: fixed;
}
.schedule-table th, .schedule-table td {
  border: 1px solid #e2e8f0;
  padding: 8px;
  vertical-align: middle;
  word-break: break-word;
}
.header-cell {
  background-color: #f8fafc;
  color: #475569;
  text-align: center;
  font-weight: 600;
  position: relative;
}
.header-cell.is-today { background-color: #fff8ed; border-bottom: 3px solid #c8a46a; }
.header-cell.is-today .day-label,
.header-cell.is-today .date-label { color: #c8a46a; }
.corner-cell {
  width: 160px; min-width: 160px; max-width: 160px;
  font-size: 14px; vertical-align: middle;
  position: sticky; left: 0; z-index: 10;
  background-color: #f8fafc;
  box-shadow: 2px 0 5px -2px rgba(0,0,0,0.15);
}
.corner-cell-content { display: flex; justify-content: center; align-items: center; height: 100%; min-height: 40px; }
.day-label { font-size: 15px; margin-bottom: 2px; }
.date-label { font-size: 13px; color: #94a3b8; }
.shift-cell {
  width: 160px; min-width: 160px; max-width: 160px;
  background-color: #f8fafc; text-align: center; vertical-align: middle;
  position: sticky; left: 0; z-index: 5;
  box-shadow: 2px 0 5px -2px rgba(0,0,0,0.15);
}
.shift-cell-content {
  display: flex; flex-direction: column;
  justify-content: center; align-items: center;
  height: 100%; min-height: 80px;
}
.shift-time { font-size: 12px; color: #0d9488; margin-top: 4px; font-weight: 500; }
.cell-clickable {
  cursor: pointer; background-color: #fff;
  transition: background-color 0.2s ease;
  position: relative; min-height: 100px;
}
.cell-clickable:hover { background-color: #f8fafc; }
.cell-content {
  display: flex; flex-direction: column; gap: 8px;
  height: 100%; min-height: 80px;
  justify-content: center; align-items: stretch;
}
.employee-card {
  display: flex; align-items: center; gap: 8px;
  background-color: #fff8ed; border-left: 4px solid #c8a46a;
  border-radius: 6px; padding: 6px 10px;
  transition: all 0.2s ease; width: 100%; box-sizing: border-box;
  min-width: 0;
}
.employee-card:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 6px -1px rgba(0,0,0,0.1), 0 2px 4px -1px rgba(0,0,0,0.06);
}
.employee-avatar {
  display: flex; align-items: center; justify-content: center;
  width: 28px; height: 28px; border-radius: 50%;
  color: #fff; font-weight: 700; font-size: 13px; flex-shrink: 0;
}
.employee-info { display: flex; flex-direction: column; overflow: hidden; text-align: left; min-width: 0; }
.employee-name { font-weight: 600; font-size: 13px; color: #1e293b; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.employee-code { font-size: 11px; color: #64748b; margin-top: 1px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.empty-cell-hint {
  display: flex; align-items: center; justify-content: center;
  color: #94a3b8; font-size: 14px; height: 100%; padding: 8px;
  opacity: 0; transition: opacity 0.2s ease;
}
.cell-clickable:hover .empty-cell-hint { opacity: 1; }
.list-container {
  background-color: #fff;
  border-radius: 12px;
  padding: 8px 0;
  width: 100%;
  min-width: 0;
  box-sizing: border-box;
  overflow-x: auto;
}
:deep(.list-table .n-data-table-th),
:deep(.list-table .n-data-table-td) {
  border-right: 1px solid #e5e7eb;
  font-size: 14px;
}
:deep(.list-table .n-data-table-th) {
  background-color: #f8fafc; font-weight: 600; color: #1e293b;
  border-bottom: 2px solid #e2e8f0;
}
:deep(.list-table .n-data-table-td) { color: #334155; border-bottom: 1px solid #f1f5f9; }
:deep(.list-table .n-data-table th:last-child),
:deep(.list-table .n-data-table td:last-child) { border-right: none; }
:deep(.list-table .n-data-table-th__title) { font-size: 14px; font-weight: 600; }
.shift-guard-mutate { transition: all 0.2s ease; }
.shift-guard-mutate:hover { background: #8a6a38 !important; box-shadow: 0 2px 4px rgba(0,0,0,0.15); }
:deep(.n-tooltip) { --n-color: #a88148; --n-text-color: #ffffff; }
:deep(.n-data-table) { border-collapse: collapse; }
:deep(.n-tag) { font-size: 13px; }
:deep(.n-pagination) { font-size: 14px; }
:deep(.n-base-select-option__content) { font-size: 14px; }
</style>