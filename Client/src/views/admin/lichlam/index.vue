<script setup lang="ts">
import { computed, onMounted, ref, watch, h } from 'vue'
import { NButton, NTag, NTooltip, NSpace, NDatePicker, NCard, NDataTable, NUpload } from 'naive-ui'
import { getAllCaLam } from '@/service/api/admin/calam'
import type { CaLamResponse } from '@/service/api/admin/calam'
import { getLichLam, copyPreviousWeek, copyPreviousMonth } from '@/service/api/admin/lichlam'
import type { LichLamResponse, NhanVienInfo } from '@/service/api/admin/lichlam'
import {
  Left,
  Right,
  Copy,
  Refresh,
  FileExcel,
  Plus,
  Calendar,
  Table,
  List,
  EditTwo,
  Download,
  Upload,
} from '@icon-park/vue-next'
import dayjs from 'dayjs'
import 'dayjs/locale/vi'
import { utils, writeFile } from 'xlsx'
import AssignmentModal from './components/AssignmentModal.vue'
import { useAuthStore } from '@/store'

dayjs.locale('vi')

// Helper: Calculate Monday of the week of a given date
function getMonday(d: dayjs.Dayjs) {
  const day = d.day()
  const diff = day === 0 ? -6 : 1 - day
  return d.add(diff, 'day').startOf('day')
}

const authStore = useAuthStore()
const isAdmin = computed(() => authStore.userRole === 'ADMIN')

// Core states
const currentDate = ref(dayjs().format('YYYY-MM-DD'))
const weekStartDate = ref(getMonday(dayjs()).format('YYYY-MM-DD'))
const weekEndDate = ref(getMonday(dayjs()).add(6, 'day').format('YYYY-MM-DD'))
const datePickerValue = ref<any>([
  getMonday(dayjs()).valueOf(),
  getMonday(dayjs()).add(6, 'day').valueOf()
])
const activeShifts = ref<CaLamResponse[]>([])
const schedules = ref<LichLamResponse[]>([])
const viewMode = ref<'grid' | 'list'>('grid')
const timeScope = ref<'day' | 'week' | 'month'>('week')
const isLoading = ref(false)

// Assignment modal state
const showAssignmentModal = ref(false)
const selectedCellDate = ref<string | null>(null)
const selectedCellShift = ref<CaLamResponse | null>(null)
const selectedCellEmployees = ref<NhanVienInfo[]>([])
const selectedCellDescription = ref('')

// Reactively calculate calendar days based on current view scope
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
    // month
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
    const start = weekStartDate.value
    const end = weekEndDate.value
    return `Tuần từ: ${dayjs(start).format('DD-MM-YYYY')} đến ${dayjs(end).format('DD-MM-YYYY')}`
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

// Navigation actions
function handlePrev() {
  if (timeScope.value === 'day') {
    currentDate.value = dayjs(currentDate.value).subtract(1, 'day').format('YYYY-MM-DD')
    datePickerValue.value = dayjs(currentDate.value).valueOf()
  } else if (timeScope.value === 'week') {
    const start = dayjs(weekStartDate.value)
    const end = dayjs(weekEndDate.value)
    const diff = end.diff(start, 'day') + 1

    weekStartDate.value = start.subtract(diff, 'day').format('YYYY-MM-DD')
    weekEndDate.value = end.subtract(diff, 'day').format('YYYY-MM-DD')
    datePickerValue.value = [
      dayjs(weekStartDate.value).valueOf(),
      dayjs(weekEndDate.value).valueOf()
    ]
  } else {
    currentDate.value = dayjs(currentDate.value).subtract(1, 'month').format('YYYY-MM-DD')
    datePickerValue.value = dayjs(currentDate.value).startOf('month').valueOf()
  }
}

function handleNext() {
  if (timeScope.value === 'day') {
    currentDate.value = dayjs(currentDate.value).add(1, 'day').format('YYYY-MM-DD')
    datePickerValue.value = dayjs(currentDate.value).valueOf()
  } else if (timeScope.value === 'week') {
    const start = dayjs(weekStartDate.value)
    const end = dayjs(weekEndDate.value)
    const diff = end.diff(start, 'day') + 1

    weekStartDate.value = start.add(diff, 'day').format('YYYY-MM-DD')
    weekEndDate.value = end.add(diff, 'day').format('YYYY-MM-DD')
    datePickerValue.value = [
      dayjs(weekStartDate.value).valueOf(),
      dayjs(weekEndDate.value).valueOf()
    ]
  } else {
    currentDate.value = dayjs(currentDate.value).add(1, 'month').format('YYYY-MM-DD')
    datePickerValue.value = dayjs(currentDate.value).startOf('month').valueOf()
  }
}

function handleGoToday() {
  timeScope.value = 'day'
  currentDate.value = dayjs().format('YYYY-MM-DD')
  datePickerValue.value = dayjs().valueOf()
}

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
  } else if (timeScope.value === 'week') {
    if (Array.isArray(val) && val.length === 2) {
      weekStartDate.value = dayjs(val[0]).format('YYYY-MM-DD')
      weekEndDate.value = dayjs(val[1]).format('YYYY-MM-DD')
    }
  } else if (timeScope.value === 'month') {
    currentDate.value = dayjs(val).startOf('month').format('YYYY-MM-DD')
  }
}

// Watch datePickerValue changes
watch(datePickerValue, (val) => {
  if (val) {
    if (Array.isArray(val)) {
      if (val.length === 2) {
        weekStartDate.value = dayjs(val[0]).format('YYYY-MM-DD')
        weekEndDate.value = dayjs(val[1]).format('YYYY-MM-DD')
      }
    } else {
      currentDate.value = dayjs(val).format('YYYY-MM-DD')
    }
  }
})

// Fetch shifts and schedules
async function fetchData() {
  if (weekDays.value.length === 0) return
  isLoading.value = true
  try {
    // 1. Fetch active shifts (trangThai = 0)
    const shiftsRes = await getAllCaLam({ page: 1, size: 100, trangThai: 0 } as any)
    activeShifts.value = (shiftsRes.items || []).slice().sort((a, b) =>
      (a.thoiGianBatDau || '').localeCompare(b.thoiGianBatDau || '')
    )

    // 2. Fetch schedules for the current scope range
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

// Watch changes to trigger refetch
watch([currentDate, timeScope, weekStartDate, weekEndDate], () => {
  fetchData()
})

onMounted(() => {
  fetchData()
})

// Helper functions for cell values
function getAssignmentsForCell(dateStr: string, caLamId: string): NhanVienInfo[] {
  const match = schedules.value.find(
    (s) => s.ngayLamViec === dateStr && s.caLamId === caLamId
  )
  let nvList = match?.nhanViens || []
  if (!isAdmin.value && authStore.userInfo?.id) {
    nvList = nvList.filter(nv => String(nv.id) === String(authStore.userInfo?.id))
  }
  return nvList
}

function getDescriptionForCell(dateStr: string, caLamId: string): string {
  const match = schedules.value.find(
    (s) => s.ngayLamViec === dateStr && s.caLamId === caLamId
  )
  return match?.moTa || ''
}

// Cell clicking to open assign modal
function openAssignment(dateStr: string, shift: CaLamResponse) {
  selectedCellDate.value = dateStr
  selectedCellShift.value = shift
  selectedCellEmployees.value = getAssignmentsForCell(dateStr, shift.id)
  selectedCellDescription.value = getDescriptionForCell(dateStr, shift.id)
  showAssignmentModal.value = true
}

// Copy Previous Week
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

// Color hash for avatars
function getAvatarBgColor(name: string): string {
  if (!name) return '#64748b'
  let hash = 0
  for (let i = 0; i < name.length; i++) {
    hash = name.charCodeAt(i) + ((hash << 5) - hash)
  }
  const colors = [
    '#3b82f6', // blue
    '#10b981', // green
    '#6366f1', // indigo
    '#8b5cf6', // purple
    '#ec4899', // pink
    '#f59e0b', // amber
    '#ef4444', // red
    '#14b8a6', // teal
  ]
  const index = Math.abs(hash) % colors.length
  return colors[index]
}

// Excel Export
function handleExportExcel() {
  if (activeShifts.value.length === 0) {
    window.$message.warning('Không có ca làm việc nào để xuất Excel!')
    return
  }

  // Define column headers
  const headers = ['CA / NGÀY', ...weekDays.value.map(day => `${day.dayLabel} (${day.dateLabel})`)]

  // Construct rows
  const rows = activeShifts.value.map((shift) => {
    const row: Record<string, string> = {}
    row['CA / NGÀY'] = `${shift.tenCaLam} (${shift.thoiGianBatDau} - ${shift.thoiGianKetThuc})`

    weekDays.value.forEach((day) => {
      const cellEmployees = getAssignmentsForCell(day.dateStr, shift.id)
      row[`${day.dayLabel} (${day.dateLabel})`] = cellEmployees
        .map((nv) => `${nv.hoVaTen} (${nv.maNhanVien})`)
        .join(', ')
    })

    return row
  })

  // Create worksheet and workbook
  const worksheet = utils.json_to_sheet(rows, { header: headers })
  const workbook = utils.book_new()
  utils.book_append_sheet(workbook, worksheet, 'Lịch làm việc')

  // Autofit columns width
  const max_widths = headers.map((h) => ({ wch: Math.max(h.length + 5, 22) }))
  worksheet['!cols'] = max_widths

  // Export file
  const startOfWeekStr = weekDays.value[0].dateStr
  const endOfWeekStr = weekDays.value[weekDays.value.length - 1].dateStr
  const fileName = `Lich_Xep_Ca_Nhan_Vien_${timeScope.value}_${startOfWeekStr}_den_${endOfWeekStr}.xlsx`
  writeFile(workbook, fileName)
  window.$message.success('Xuất file lịch làm việc thành công!')
}

// Template and Import
function handleDownloadTemplate() {
  handleExportExcel()
}

function handleImportExcel(data: any) {
  window.$message.success('Đang xử lý import file: ' + data.file.name)
  return false
}

// Data structures for List View
const listData = computed(() => {
  const data: any[] = []
  schedules.value.forEach((s) => {
    let nvList = s.nhanViens || []
    if (!isAdmin.value && authStore.userInfo?.id) {
      nvList = nvList.filter((nv: any) => String(nv.id) === String(authStore.userInfo?.id))
      if (nvList.length === 0) return // Bỏ qua ca nếu nhân viên không được phân công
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

// Find CaLam object corresponding to caLamId
function findShiftById(caLamId: string): CaLamResponse | null {
  return activeShifts.value.find((s) => s.id === caLamId) || null
}

const listColumns = computed<any>(() => [
  {
    title: 'Ngày làm việc',
    key: 'ngayLamViec',
    align: 'center',
    width: '180px',
    render: (row: any) => {
      const day = dayjs(row.ngayLamViec)
      return day.format('dddd (DD/MM/YYYY)')
    },
  },
  {
    title: 'Ca làm',
    key: 'tenCaLam',
    align: 'center',
    width: '180px',
    render: (row: any) => {
      return h(
        NTag,
        {
          color: { color: row.maMau, textColor: '#fff' },
          bordered: false,
          style: 'padding: 4px 10px; border-radius: 4px; font-weight: 500;',
        },
        { default: () => row.tenCaLam }
      )
    },
  },
  {
    title: 'Thời gian',
    key: 'thoiGian',
    align: 'center',
    width: '180px',
  },
  {
    title: 'Nhân viên làm việc',
    key: 'nhanViens',
    render: (row: any) => {
      if (!row.nhanViens || row.nhanViens.length === 0) return '-'
      return h(
        NSpace,
        { size: 'small' },
        {
          default: () =>
            row.nhanViens.map((nv: NhanVienInfo) =>
              h(
                NTag,
                { type: 'info', bordered: false },
                { default: () => `${nv.hoVaTen} (${nv.maNhanVien})` }
              )
            ),
        }
      )
    },
  },
  {
    title: 'Mô tả / Ghi chú',
    key: 'moTa',
  },
  {
    title: 'Thao tác',
    key: 'actions',
    align: 'center',
    width: '100px',
    render: (row: any) => {
      const shiftObj = findShiftById(row.caLamId)
      return h(
        NTooltip,
        { trigger: 'hover', style: '--n-color: #A88148; background-color: #A88148; color: white;' },
        {
          default: () => isAdmin.value ? 'Sửa lịch làm việc' : 'Xem chi tiết',
          trigger: () => h(
              NButton,
              {
                class: isAdmin.value ? 'shift-guard-mutate' : undefined,
                size: 'medium',
                style: 'background:#f5ecd9;padding:6px 10px;border:none;border-radius:8px;',
                onClick: () => {
                  if (shiftObj) openAssignment(row.ngayLamViec, shiftObj)
                },
              },
              () => h(EditTwo, { theme: 'outline', size: 18, fill: '#A88148' })
            ),
        }
      )
    },
  },
])
</script>

<template>
  <div class="flex flex-col p-4 bg-gray-50">
    <!-- Assignment Modal Component -->
    <AssignmentModal
      v-model:visible="showAssignmentModal"
      :date="selectedCellDate"
      :shift="selectedCellShift"
      :assigned-employees="selectedCellEmployees"
      :description="selectedCellDescription"
      @refresh="fetchData"
    />

    <!-- Header Section -->
    <NCard class="shadow-sm border-none rounded-xl mb-4" :content-style="{ padding: '20px 24px' }">
      <div class="flex justify-between items-center">
        <div class="header-left">
          <h1 class="text-2xl font-bold text-gray-800 tracking-tight m-0">Xếp lịch nhân viên</h1>
          <p class="text-sm text-gray-500 m-0 mt-1">Quản lý và phân chia ca làm việc cho nhân viên</p>
        </div>

        <div class="header-right flex items-center gap-4">
          <!-- Action Button Group -->
          <n-space align="center">
            <template v-if="isAdmin">
              <n-tooltip v-if="timeScope === 'week'" trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
                <template #trigger>
                  <n-button
                    color="#A88148"
                    style="border-radius: 6px;"
                    @click="handleCopyPreviousWeek"
                  >
                    <template #icon>
                      <Copy />
                    </template>
                  </n-button>
                </template>
                Sao chép tuần trước
              </n-tooltip>

            <n-tooltip v-if="timeScope === 'month'" trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
              <template #trigger>
                <n-button
                  color="#A88148"
                  style="border-radius: 6px;"
                  @click="handleCopyPreviousMonth"
                >
                  <template #icon>
                    <Copy />
                  </template>
                </n-button>
              </template>
              Sao chép tháng trước
            </n-tooltip>

            <n-tooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
              <template #trigger>
                <n-button color="#A88148" style="border-radius: 6px;" ghost @click="handleDownloadTemplate">
                  <template #icon>
                    <Download />
                  </template>
                </n-button>
              </template>
              Tải Template
            </n-tooltip>

              <n-upload action="" :show-file-list="false" @before-upload="handleImportExcel">
                <n-tooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
                  <template #trigger>
                    <n-button color="#A88148" style="border-radius: 6px;">
                      <template #icon>
                        <Upload />
                      </template>
                    </n-button>
                  </template>
                  Import Excel
                </n-tooltip>
              </n-upload>
            </template>

            <!-- View Toggle Tabs moved here -->
            <div class="view-tabs ml-2">
              <button
                class="tab-btn"
                :class="{ active: viewMode === 'grid' }"
                @click="viewMode = 'grid'"
              >
                <Table class="mr-2" size="18" />
                Lịch biểu
              </button>
              <button
                class="tab-btn"
                :class="{ active: viewMode === 'list' }"
                @click="viewMode = 'list'"
              >
                <List class="mr-2" size="18" />
                Danh sách
              </button>
            </div>
          </n-space>
        </div>
      </div>
    </NCard>

    <!-- Date Control Toolbar -->
    <NCard class="shadow-sm border-none rounded-xl mb-4" :content-style="{ padding: '14px 24px' }">
      <div class="flex justify-between items-center flex-wrap gap-3">
        <div class="flex items-center gap-2">
          <div class="text-[15px] font-semibold text-[#A88148] bg-orange-50 px-4 py-2 rounded-lg whitespace-nowrap border border-[#f5ecd9]">
            {{ weekRangeLabel }}
          </div>
        </div>

        <div class="flex items-center flex-wrap gap-3">
          <!-- Date Picker with Nav Arrows -->
          <div class="flex items-center gap-1.5">
            <NButton @click="handlePrev" circle color="#f1f5f9" text-color="#64748b" style="border: 1px solid #e2e8f0;">
              <template #icon>
                <Left />
              </template>
            </NButton>
            <NDatePicker
              v-model:value="datePickerValue"
              :type="timeScope === 'week' ? 'daterange' : 'month'"
              :placeholder="timeScope === 'week' ? 'Chọn khoảng ngày' : 'Chọn tháng'"
              :format="timeScope === 'week' ? 'dd-MM-yyyy' : 'MM-yyyy'"
              input-readonly
              :style="{ width: timeScope === 'week' ? '240px' : '140px' }"
              @update:value="handleDatePickerChange"
            />
            <NButton @click="handleNext" circle color="#f1f5f9" text-color="#64748b" style="border: 1px solid #e2e8f0;">
              <template #icon>
                <Right />
              </template>
            </NButton>
          </div>

          <!-- Scope toggles -->
          <div class="flex items-center bg-gray-100 p-1 rounded-lg border border-gray-200 gap-0.5">
            <button
              class="px-3 py-1 text-sm font-medium rounded-md transition-all whitespace-nowrap border-none cursor-pointer"
              :class="timeScope === 'week' ? 'bg-[#A88148] text-white shadow-sm' : 'bg-transparent text-gray-500 hover:text-gray-700'"
              @click="handleGoThisWeek"
            >
              Tuần này
            </button>
            <button
              class="px-3 py-1 text-sm font-medium rounded-md transition-all whitespace-nowrap border-none cursor-pointer"
              :class="timeScope === 'month' ? 'bg-[#A88148] text-white shadow-sm' : 'bg-transparent text-gray-500 hover:text-gray-700'"
              @click="handleGoThisMonth"
            >
              Tháng này
            </button>
          </div>

          <!-- Refresh button -->
          <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
            <template #trigger>
              <NButton @click="fetchData" color="#A88148" ghost style="border-radius: 6px;">
                <template #icon>
                  <Refresh />
                </template>
              </NButton>
            </template>
            Làm mới dữ liệu
          </NTooltip>
        </div>
      </div>
    </NCard>

    <!-- Main Content Area -->
    <NCard class="shadow-sm border-none rounded-xl" :content-style="{ padding: '16px' }">
      <n-spin :show="isLoading">
        <!-- 1. GRID VIEW -->
        <div v-if="viewMode === 'grid'" class="grid-container border border-gray-100 rounded-xl overflow-hidden">
          <div class="table-responsive">
            <table class="schedule-table" :style="{ minWidth: tableMinWidth }">
              <colgroup>
                <col style="width: 160px; min-width: 160px; max-width: 160px;" />
                <col v-for="day in weekDays" :key="day.dateStr" />
              </colgroup>
              <thead>
                <tr>
                  <th class="header-cell corner-cell">
                    <div class="corner-cell-content">CA / NGÀY</div>
                  </th>
                  <th
                    v-for="day in weekDays"
                    :key="day.dateStr"
                    class="header-cell"
                    :class="{ 'is-today': day.isToday }"
                  >
                    <div class="day-label">{{ day.dayLabel }}</div>
                    <div class="date-label">{{ day.dateLabel }}</div>
                  </th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="shift in activeShifts" :key="shift.id">
                  <td
                    class="shift-cell"
                  >
                    <div class="shift-cell-content">
                      <div
                        class="shift-name-badge"
                        :style="shift.maMau ? { backgroundColor: shift.maMau + '22', color: shift.maMau, borderRadius: '6px', padding: '2px 10px', display: 'inline-block', fontWeight: 700, fontSize: '15px' } : {}"
                      >{{ shift.tenCaLam }}</div>
                      <div class="shift-time">
                        {{ shift.thoiGianBatDau.substring(0, 5) }} -
                        {{ shift.thoiGianKetThuc.substring(0, 5) }}
                      </div>
                    </div>
                  </td>
                  <td
                    v-for="day in weekDays"
                    :key="day.dateStr"
                    class="cell-clickable"
                    @click="openAssignment(day.dateStr, shift)"
                  >
                    <div class="cell-content">
                      <!-- Check if anyone assigned -->
                      <template
                        v-if="getAssignmentsForCell(day.dateStr, shift.id).length > 0"
                      >
                        <div
                          v-for="nv in getAssignmentsForCell(day.dateStr, shift.id)"
                          :key="nv.id"
                          class="employee-card"
                          :style="shift.maMau ? { backgroundColor: shift.maMau + '18', borderLeftColor: shift.maMau } : {}"
                          :title="`${nv.hoVaTen} (${nv.maNhanVien})`"
                        >
                          <div
                            class="employee-avatar"
                            :style="{ backgroundColor: shift.maMau || getAvatarBgColor(nv.hoVaTen) }"
                          >
                            <img v-if="nv.anhNhanVien" :src="nv.anhNhanVien" style="width: 100%; height: 100%; border-radius: 50%; object-fit: cover;" />
                            <span v-else>{{ nv.hoVaTen.charAt(0).toUpperCase() }}</span>
                          </div>
                          <div class="employee-info">
                            <div class="employee-name">{{ nv.hoVaTen }}</div>
                            <div class="employee-code">{{ nv.maNhanVien }}</div>
                          </div>
                        </div>
                      </template>

                      <!-- Empty state hover indicator -->
                      <div v-if="isAdmin" class="empty-cell-hint">
                        <Plus size="16" class="mr-1" />
                        <span>Phân ca</span>
                      </div>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>

        <!-- 2. LIST VIEW -->
        <div v-else class="list-container">
          <NDataTable
            :columns="listColumns"
            :data="listData"
            bordered
            striped
            size="small"
          />
        </div>
      </n-spin>
    </NCard>
  </div>
</template>

<style scoped>
/* View tabs */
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
}

.tab-btn.active {
  background-color: #fff;
  color: #A88148;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

/* Table styling */
.grid-container {
  background-color: #fff;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.05), 0 2px 4px -1px rgba(0, 0, 0, 0.03);
}

.table-responsive {
  width: 100%;
  overflow-x: auto;
  scrollbar-width: thin;
  scrollbar-color: #cbd5e1 transparent;
}

.table-responsive::-webkit-scrollbar {
  height: 6px;
}

.table-responsive::-webkit-scrollbar-track {
  background: #f1f5f9;
  border-radius: 3px;
}

.table-responsive::-webkit-scrollbar-thumb {
  background-color: #cbd5e1;
  border-radius: 3px;
}

.table-responsive::-webkit-scrollbar-thumb:hover {
  background-color: #94a3b8;
}

.table-responsive::-webkit-scrollbar-button {
  display: none;
  width: 0;
  height: 0;
}

.schedule-table {
  width: 100%;
  border-collapse: collapse;
  table-layout: fixed;
}

.schedule-table th:not(.corner-cell),
.schedule-table td:not(.shift-cell) {
  width: 180px;
  min-width: 180px;
}

.schedule-table th,
.schedule-table td {
  border: 1px solid #e2e8f0;
  padding: 8px;
  vertical-align: middle;
}

.header-cell {
  background-color: #f8fafc;
  color: #475569;
  text-align: center;
  font-weight: 600;
  position: relative;
}

.header-cell.is-today {
  background-color: #fff8ed;
  border-bottom: 3px solid #C8A46A;
}

.header-cell.is-today .day-label,
.header-cell.is-today .date-label {
  color: #C8A46A;
}

.corner-cell {
  width: 160px;
  min-width: 160px;
  max-width: 160px;
  font-size: 14px;
  vertical-align: middle;
  position: sticky;
  left: 0;
  z-index: 10;
  background-color: #f8fafc;
  box-shadow: 2px 0 5px -2px rgba(0, 0, 0, 0.15);
}

.corner-cell-content {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
  min-height: 40px;
}

.day-label {
  font-size: 15px;
  margin-bottom: 2px;
}

.date-label {
  font-size: 13px;
  color: #94a3b8;
}

.shift-cell {
  width: 160px;
  min-width: 160px;
  max-width: 160px;
  background-color: #f8fafc;
  text-align: center;
  vertical-align: middle;
  position: sticky;
  left: 0;
  z-index: 5;
  box-shadow: 2px 0 5px -2px rgba(0, 0, 0, 0.15);
}

.shift-cell-content {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  height: 100%;
  min-height: 80px;
}

.shift-name {
  font-weight: 700;
  font-size: 16px;
  color: #0f172a;
}

.shift-time {
  font-size: 12px;
  color: #0d9488;
  margin-top: 4px;
  font-weight: 500;
}

/* Clickable cells */
.cell-clickable {
  cursor: pointer;
  background-color: #fff;
  transition: background-color 0.2s ease;
  position: relative;
  min-height: 100px;
}

.cell-clickable:hover {
  background-color: #f8fafc;
}

.cell-content {
  display: flex;
  flex-direction: column;
  gap: 8px;
  height: 100%;
  min-height: 80px;
  justify-content: center;
  align-items: stretch;
}

/* Employee card design */
.employee-card {
  display: flex;
  align-items: center;
  gap: 8px;
  background-color: #fff8ed;
  border-left: 4px solid #C8A46A;
  border-radius: 6px;
  padding: 6px 10px;
  transition: all 0.2s ease;
  width: 100%;
  box-sizing: border-box;
}

.employee-card:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
}

.employee-avatar {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  border-radius: 50%;
  color: #fff;
  font-weight: 700;
  font-size: 13px;
  flex-shrink: 0;
}

.employee-info {
  display: flex;
  flex-direction: column;
  overflow: hidden;
  text-align: left;
}

.employee-name {
  font-weight: 600;
  font-size: 13px;
  color: #1e293b;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.employee-code {
  font-size: 11px;
  color: #64748b;
  margin-top: 1px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* Empty cell hover */
.empty-cell-hint {
  display: flex;
  align-items: center;
  justify-content: center;
  color: #94a3b8;
  font-size: 14px;
  height: 100%;
  padding: 8px;
  opacity: 0;
  transition: opacity 0.2s ease;
}

.cell-clickable:hover .empty-cell-hint {
  opacity: 1;
}

/* List view styling override */
:deep(.n-data-table-th),
:deep(.n-data-table-td) {
  font-size: 16px;
}
</style>
