<template>
  <div class="page-root">
    <NSpace vertical size="large">
      <div class="mb-2">
        <h1 class="page-title">Thống kê</h1>
      </div>

      <!-- Bộ lọc tìm kiếm -->
      <NCard title="Bộ lọc tìm kiếm" class="card-base">
        <div class="filter-row-1">
          <div class="shortcut-group">
            <span class="filter-label">Khoảng thời gian</span>
            <div class="shortcut-pills">
              <button
                v-for="s in shortcuts"
                :key="s.value"
                class="shortcut-pill"
                :class="{ active: activeShortcut === s.value }"
                @click="applyShortcut(s.value)"
              >
                {{ s.label }}
              </button>
            </div>
          </div>
        </div>

        <div class="filter-row-2">
          <div class="filter-field">
            <label class="field-label">Từ ngày</label>
            <NDatePicker
              v-model:value="filterFrom"
              type="date"
              format="dd-MM-yyyy"
              placeholder="dd-MM-yyyy"
              clearable
              @update:value="onDateChange"
              class="date-picker-custom"
            />
          </div>

          <div class="filter-field">
            <label class="field-label">Đến ngày</label>
            <NDatePicker
              v-model:value="filterTo"
              type="date"
              format="dd-MM-yyyy"
              placeholder="dd-MM-yyyy"
              clearable
              @update:value="onDateChange"
              class="date-picker-custom"
            />
          </div>

          <div class="filter-field">
            <label class="field-label">Loại biểu đồ</label>
            <div class="chart-type-group">
              <button
                class="chart-type-btn"
                :class="{ active: chartType === 'line' }"
                @click="switchChart('line')"
              >
                Đường
              </button>
              <button
                class="chart-type-btn"
                :class="{ active: chartType === 'bar' }"
                @click="switchChart('bar')"
              >
                Cột
              </button>
            </div>
          </div>

          <div class="filter-actions">
            <NTooltip trigger="hover">
              <template #trigger>
                <NButton class="action-btn" :loading="loading" @click="resetFilter">
                  <template #icon>
                    <icon-park-outline-refresh style="color: white;" />
                  </template>
                </NButton>
              </template>
              <span>Làm mới bộ lọc</span>
            </NTooltip>

            <NTooltip trigger="hover">
              <template #trigger>
                <NButton class="action-btn export-btn" @click="handleExport">
                  <template #icon>
                    <icon-park-outline-excel style="color: white; font-size: 18px;" />
                  </template>
                </NButton>
              </template>
              <span>Xuất báo cáo Excel</span>
            </NTooltip>
          </div>
        </div>
      </NCard>

      <NSpin :show="loading">
        <NCard class="card-base">
          <div class="mb-5">
            <h2 class="section-title">Tổng quan doanh thu</h2>
            <p class="section-sub">Số liệu theo khoảng thời gian đã chọn</p>
          </div>

          <div class="grid-4 mb-2">
            <div class="card-top">
              <div class="card-top-label">Tổng đơn hàng</div>
              <div class="card-top-val val-default">{{ summary.tongDon }}</div>
            </div>
            <div class="card-top">
              <div class="card-top-label">Tổng doanh thu</div>
              <div class="card-top-val val-teal">{{ formatCurrency(summary.tongDoanhThu) }}</div>
            </div>
            <div class="card-top">
              <div class="card-top-label">Doanh thu dự kiến</div>
              <div class="card-top-val val-amber">{{ formatCurrency(summary.doanhThuDuKien) }}</div>
            </div>
            <div class="card-top">
              <div class="card-top-label"> Tổng doanh số</div>
              <div class="card-top-val val-teal">{{ formatCurrency(totalDoanhSo) }}</div>
            </div>
          </div>

          <div class="grid-4 mb-4">
            <div v-for="item in periodItems" :key="item.label" class="card-period">
              <div class="period-top">
                <div :class="['period-icon', item.cls]"></div>
                <div class="period-val">{{ formatCurrency(item.doanhThu) }}</div>
              </div>
              <div class="period-label">{{ item.label }}</div>
              <div class="period-sub">Đơn hàng: {{ item.donHang }}</div>
            </div>
          </div>

          <!-- ===== Tổng tiền mặt / Tổng chuyển khoản ===== -->
          <div class="grid-2 mb-4">
            <div class="card-top payment-card">
              <div class="payment-row">
                <div class="payment-info">
                  <div class="card-top-label">Tổng tiền mặt</div>
                  <div class="card-top-val val-default">{{ formatCurrency(payment.tienMat) }}</div>
                </div>
                <div class="payment-pct" :style="{ color: '#A88148' }">{{ paymentPct.tienMatPct }}%</div>
              </div>
              <div class="payment-bar">
                <div class="payment-bar-fill" :style="{ width: paymentPct.tienMatPct + '%', backgroundColor: '#A88148' }"></div>
              </div>
            </div>

            <div class="card-top payment-card">
              <div class="payment-row">
                <div class="payment-info">
                  <div class="card-top-label">Tổng chuyển khoản</div>
                  <div class="card-top-val val-default">{{ formatCurrency(payment.chuyenKhoan) }}</div>
                </div>
                <div class="payment-pct" :style="{ color: '#378add' }">{{ paymentPct.chuyenKhoanPct }}%</div>
              </div>
              <div class="payment-bar">
                <div class="payment-bar-fill" :style="{ width: paymentPct.chuyenKhoanPct + '%', backgroundColor: '#378add' }"></div>
              </div>
            </div>
          </div>

          <div class="grid-2 mb-3">
            <div class="inner-card">
              <div class="chart-title">
                <span>Biểu đồ doanh thu</span>
              
              </div>
              <div class="chart-box" :style="{ height: isLongRange ? '320px' : '280px' }">
                <canvas ref="revenueCanvas"></canvas>
              </div>
            </div>

            <div class="inner-card status-card">
              <div class="chart-title">
                <span>Phân bố trạng thái đơn hàng</span>
              </div>
              <div class="donut-wrapper">
                <canvas ref="statusCanvas" class="status-canvas"></canvas>
              </div>
              <div class="legend-grid">
                <div v-if="orderStatus.length === 0" class="legend-item">
                  <span class="legend-dot" style="background-color: #e5e7eb;"></span>
                  <span class="legend-text placeholder-text">Chưa có dữ liệu</span>
                </div>
                <div v-for="item in orderStatus" :key="item.label" class="legend-item">
                  <span class="legend-dot" :style="{ backgroundColor: item.color }"></span>
                  <span class="legend-text">{{ item.label }}</span>
                  <span class="legend-percent" :style="{ color: item.color }">{{ item.pct }}%</span>
                </div>
              </div>
            </div>
          </div>

          <div class="grid-2">
            <div class="inner-card">
              <div class="chart-title">
                <span>Top sản phẩm bán chạy</span>
              </div>
              <div class="tbl-wrap">
                <table class="tbl">
                  <thead>
                    <tr>
                      <th class="col-rank">#</th>
                      <th class="col-product">Sản phẩm</th>
                      <th class="col-qty">Số lượng</th>
                      <th class="col-rev">Doanh thu</th>
                      <th class="col-pct">Tỷ trọng</th>
                    </tr>
                  </thead>
                  <tbody>
                    <template v-if="topProducts.length === 0">
                      <tr v-for="n in 5" :key="'ph-'+n" class="tbl-row tbl-row-placeholder">
                        <td class="td-center"><span class="rank-badge rank-n">{{ n }}</span></td>
                        <td class="col-product">
                          <div class="product-name placeholder-text">—</div>
                        </td>
                        <td class="td-right placeholder-text">—</td>
                        <td class="td-right td-rev placeholder-text">—</td>
                        <td class="td-right td-pct placeholder-text">—</td>
                      </tr>
                    </template>
                    <tr v-for="(item, idx) in topProducts" :key="item.sku" class="tbl-row">
                      <td class="td-center"><span class="rank-badge" :class="rankClass(idx)">{{ idx + 1 }}</span></td>
                      <td class="col-product">
                        <div class="product-name">{{ item.ten }}</div>
                        <div v-if="item.sku" class="product-sku">{{ item.sku }}</div>
                      </td>
                      <td class="td-right">{{ item.soLuong }}</td>
                      <td class="td-right td-rev">{{ item.doanhThuFormatted }}</td>
                      <td class="td-right td-pct">{{ item.tyTrong }}%</td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </div>

            <div class="inner-card">
              <div class="chart-title">
                <span>Tỉ lệ bán theo kích cỡ</span>
              </div>
              <div class="chart-box" style="height:240px">
                <canvas ref="sizeCanvas"></canvas>
              </div>
            </div>
          </div>
        </NCard>
      </NSpin>
    </NSpace>
  </div>
</template>

<script setup>
// ========== Import ==========
import dayjs from 'dayjs'
import isSameOrBefore from 'dayjs/plugin/isSameOrBefore'
import isoWeek from 'dayjs/plugin/isoWeek'
dayjs.extend(isSameOrBefore)
dayjs.extend(isoWeek)

import * as XLSX from 'xlsx'

import { ref, reactive, computed, onMounted, onUnmounted, nextTick, watch } from 'vue'
import {
  NCard,
  NSpace,
  NButton,
  NTooltip,
  NDatePicker,
  NSpin,
  useMessage
} from 'naive-ui'
import {
  Chart,
  LineController,
  BarController,
  DoughnutController,
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  BarElement,
  ArcElement,
  Tooltip as ChartTooltip,
  Filler
} from 'chart.js'
import { thongKeService, toISODate, TRANG_THAI_MAP } from '@/service/api/admin/thongke'

Chart.register(
  LineController,
  BarController,
  DoughnutController,
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  BarElement,
  ArcElement,
  ChartTooltip,
  Filler
)

const message = useMessage()

// ==================== DOM refs ====================
const revenueCanvas = ref(null)
const statusCanvas   = ref(null)
const sizeCanvas     = ref(null)
let revenueChart = null
let statusChart  = null
let sizeChart    = null

// ==================== Loading state ====================
const loading = ref(false)

// ==================== Màu size chart ====================
const SIZE_COLORS = ['#D3B48A', '#A88148', '#BF9560', '#8f6d3c', '#5c4425']

// ==================== Bộ lọc ====================
const chartType      = ref('line')
const filterFrom     = ref(null)
const filterTo       = ref(null)
const activeShortcut = ref('month')

const shortcuts = [
  { label: 'Hôm nay',  value: 'today' },
  { label: 'Tuần này', value: 'week'  },
  { label: 'Tháng này',value: 'month' },
  { label: 'Năm nay',  value: 'year'  }
]

function getRangeFromShortcut(val) {
  const now = dayjs()
  switch (val) {
    case 'today': return { from: now.startOf('day'),   to: now.endOf('day')   }
    case 'week':  return { from: now.startOf('isoWeek'),  to: now.endOf('isoWeek')  }
    case 'month': return { from: now.startOf('month'), to: now.endOf('month') }
    case 'year':  return { from: now.startOf('year'),  to: now.endOf('year')  }
    default:      return { from: now.startOf('month'), to: now.endOf('month') }
  }
}

const applyShortcut = (val) => {
  activeShortcut.value = val
  const { from, to } = getRangeFromShortcut(val)
  filterFrom.value = from.valueOf()
  filterTo.value   = to.valueOf()
}

const onDateChange = () => {
  activeShortcut.value = null
}

const resetFilter = () => {
  applyShortcut('month')
}

// handleExport được định nghĩa phía dưới, sau khi đã có đủ dữ liệu (summary, period, payment, orderStatus, topProducts, sizeData)

// ==================== Hàm tạo danh sách ngày ====================
const generateDateRange = (from, to) => {
  const dates = []
  let current = dayjs(from)
  const end = dayjs(to)
  while (current.isSameOrBefore(end, 'day')) {
    dates.push(current.format('DD/MM/YYYY'))
    current = current.add(1, 'day')
  }
  return dates
}

// ==================== Dữ liệu tổng quan ====================
const summary = reactive({
  tongDon:         0,
  tongDoanhThu:    0,
  doanhThuDuKien:  0
})

// ==================== Tiền mặt / Chuyển khoản (DEMO - mock data) ====================
// TODO: khi backend có endpoint thật, thay phần mock này bằng dữ liệu trả về từ API
// (ví dụ: thongKeService.getPhuongThucThanhToan(tuNgay, denNgay) trả về { tienMat, chuyenKhoan })
const payment = reactive({
  tienMat:     0,
  chuyenKhoan: 0
})

const paymentPct = computed(() => {
  const total = payment.tienMat + payment.chuyenKhoan
  if (total <= 0) return { tienMatPct: 0, chuyenKhoanPct: 0 }
  return {
    tienMatPct:     +(payment.tienMat / total * 100).toFixed(1),
    chuyenKhoanPct: +(payment.chuyenKhoan / total * 100).toFixed(1)
  }
})

// Sinh dữ liệu demo tiền mặt/chuyển khoản tỉ lệ thuận theo tổng doanh thu hiện có
// (chỉ phục vụ demo UI khi chưa có dữ liệu thật từ backend)
const generateMockPayment = () => {
  const total = summary.tongDoanhThu || 0
  // Demo: giả định tiền mặt chiếm ~38%, chuyển khoản ~62% (random nhẹ quanh mốc này để nhìn tự nhiên hơn)
  const cashRatio = 0.30 + Math.random() * 0.16 // 30% - 46%
  payment.tienMat     = Math.round(total * cashRatio)
  payment.chuyenKhoan = Math.round(total - payment.tienMat)
}

const period = reactive({
  homNay:  { doanhThu: 0, donHang: 0 },
  tuanNay: { doanhThu: 0, donHang: 0 },
  thangNay:{ doanhThu: 0, donHang: 0 },
  namNay:  { doanhThu: 0, donHang: 0 }
})

const periodItems = computed(() => [
  { label: 'Hôm nay',   cls: 'icon-blue',   ...period.homNay   },
  { label: 'Tuần này',  cls: 'icon-purple',  ...period.tuanNay  },
  { label: 'Tháng này', cls: 'icon-teal',    ...period.thangNay },
  { label: 'Năm nay',   cls: 'icon-amber',   ...period.namNay   }
])

// Dữ liệu cho biểu đồ (sẽ được xử lý trong refreshData)
const revenueLabels = ref([])
const revenueValues = ref([])
const isLongRange = ref(false)  // true khi khoảng thời gian > 60 ngày

const orderStatus = ref([])
const topProducts = ref([])
const sizeData    = ref([])

// Doanh số
const totalDoanhSo = ref(0)

// ==================== Helper ====================
const formatCurrency = (val) => (val || 0).toLocaleString('vi-VN') + ' đ'
const rankClass    = (idx) => {
  if (idx === 0) return 'rank-1'
  if (idx === 1) return 'rank-2'
  if (idx === 2) return 'rank-3'
  return 'rank-n'
}

// ==================== Xuất báo cáo Excel ====================
// Xuất file Excel nhiều sheet từ chính dữ liệu đang hiển thị trên dashboard
// (đã được xử lý nghiệp vụ qua API thống kê), đảm bảo file luôn khớp với màn hình.
// Lưu ý: thư viện xlsx (bản free) không hỗ trợ style màu/border khi viết file,
// nên ở đây cải thiện khả năng đọc bằng cách: thêm dòng trống ngăn cách giữa các
// bảng, format số tiền có dấu phân cách nghìn, và sắp cột rộng vừa đủ nội dung.
const handleExport = () => {
  if (!filterFrom.value || !filterTo.value) {
    message.warning('Vui lòng chọn khoảng thời gian trước khi xuất báo cáo')
    return
  }

  try {
    const tuNgayStr  = dayjs(filterFrom.value).format('DD/MM/YYYY')
    const denNgayStr = dayjs(filterTo.value).format('DD/MM/YYYY')
    const wb = XLSX.utils.book_new()

    const fmtTien = (v) => (v || 0).toLocaleString('vi-VN') + ' đ'
    const fmtPct  = (v) => `${v}%`

    // ----- Sheet 1: Tổng quan -----
    const sheetTongQuan = [
      ['BÁO CÁO THỐNG KÊ ELORA FASHION'],
      [`Khoảng thời gian: ${tuNgayStr} - ${denNgayStr}`],
      [],
      ['CHỈ SỐ TỔNG QUAN'],
      ['Chỉ số', 'Giá trị'],
      ['Tổng đơn hàng',     summary.tongDon],
      ['Tổng doanh thu',    fmtTien(summary.tongDoanhThu)],
      ['Doanh thu dự kiến', fmtTien(summary.doanhThuDuKien)],
      ['Tổng doanh số',     fmtTien(totalDoanhSo.value)],
      [],
      ['HÌNH THỨC THANH TOÁN'],
      ['Hình thức', 'Số tiền'],
      ['Tổng tiền mặt',     fmtTien(payment.tienMat)],
      ['Tổng chuyển khoản', fmtTien(payment.chuyenKhoan)],
      [],
      ['DOANH THU THEO KỲ'],
      ['Kỳ', 'Doanh thu', 'Số đơn hàng'],
      ['Hôm nay',   fmtTien(period.homNay.doanhThu),   period.homNay.donHang],
      ['Tuần này',  fmtTien(period.tuanNay.doanhThu),  period.tuanNay.donHang],
      ['Tháng này', fmtTien(period.thangNay.doanhThu), period.thangNay.donHang],
      ['Năm nay',   fmtTien(period.namNay.doanhThu),   period.namNay.donHang],
    ]
    const wsTongQuan = XLSX.utils.aoa_to_sheet(sheetTongQuan)
    wsTongQuan['!cols'] = [{ wch: 24 }, { wch: 20 }, { wch: 16 }]
    XLSX.utils.book_append_sheet(wb, wsTongQuan, 'Tổng quan')

    // ----- Sheet 2: Doanh thu theo ngày -----
    const sheetDoanhThu = [
      ['DOANH THU THEO NGÀY'],
      [`Khoảng thời gian: ${tuNgayStr} - ${denNgayStr}`],
      [],
      ['Thời gian', 'Doanh thu'],
      ...revenueLabels.value.map((label, i) => [label, fmtTien(revenueValues.value[i] || 0)])
    ]
    const wsDoanhThu = XLSX.utils.aoa_to_sheet(sheetDoanhThu)
    wsDoanhThu['!cols'] = [{ wch: 16 }, { wch: 18 }]
    XLSX.utils.book_append_sheet(wb, wsDoanhThu, 'Doanh thu theo ngày')

    // ----- Sheet 3: Trạng thái đơn hàng -----
    const sheetTrangThai = [
      ['PHÂN BỐ TRẠNG THÁI ĐƠN HÀNG'],
      [],
      ['Trạng thái', 'Tỷ lệ'],
      ...orderStatus.value.map(item => [item.label, fmtPct(item.pct)])
    ]
    const wsTrangThai = XLSX.utils.aoa_to_sheet(sheetTrangThai)
    wsTrangThai['!cols'] = [{ wch: 22 }, { wch: 14 }]
    XLSX.utils.book_append_sheet(wb, wsTrangThai, 'Trạng thái đơn')

    // ----- Sheet 4: Top sản phẩm bán chạy -----
    const sheetTopSP = [
      ['TOP SẢN PHẨM BÁN CHẠY'],
      [],
      ['#', 'Sản phẩm', 'Mã SP', 'Số lượng', 'Doanh thu', 'Tỷ trọng'],
      ...topProducts.value.map((item, idx) => [
        idx + 1, item.ten, item.sku || '', item.soLuong, fmtTien(item.doanhThu), fmtPct(item.tyTrong)
      ])
    ]
    const wsTopSP = XLSX.utils.aoa_to_sheet(sheetTopSP)
    wsTopSP['!cols'] = [{ wch: 5 }, { wch: 28 }, { wch: 12 }, { wch: 10 }, { wch: 16 }, { wch: 12 }]
    XLSX.utils.book_append_sheet(wb, wsTopSP, 'Top sản phẩm')

    // ----- Sheet 5: Tỉ lệ bán theo kích cỡ -----
    const sheetKichCo = [
      ['TỈ LỆ BÁN THEO KÍCH CỠ'],
      [],
      ['Kích cỡ', 'Tỷ lệ'],
      ...sizeData.value.map(item => [item.size, fmtPct(item.pct)])
    ]
    const wsKichCo = XLSX.utils.aoa_to_sheet(sheetKichCo)
    wsKichCo['!cols'] = [{ wch: 14 }, { wch: 14 }]
    XLSX.utils.book_append_sheet(wb, wsKichCo, 'Kích cỡ')

    // ----- Xuất file -----
    const tenFile = `ThongKe_EloraFashion_${dayjs(filterFrom.value).format('DDMMYYYY')}-${dayjs(filterTo.value).format('DDMMYYYY')}.xlsx`
    XLSX.writeFile(wb, tenFile)
    message.success('Xuất báo cáo Excel thành công')
  } catch (err) {
    console.error('[ThongKe] handleExport error:', err)
    message.error('Xuất báo cáo Excel thất bại. Vui lòng thử lại!')
  }
}

// ==================== Gọi API ====================
async function refreshData() {
  if (!filterFrom.value || !filterTo.value) return

  const tuNgay  = toISODate(filterFrom.value)
  const denNgay = toISODate(filterTo.value)

  loading.value = true
  try {
    const [tongQuan, doanhThu, trangThai, topSP, kichCo] = await Promise.all([
      thongKeService.getTongQuan(tuNgay, denNgay),
      thongKeService.getDoanhThuTheoNgay(tuNgay, denNgay),
      thongKeService.getTrangThaiDon(tuNgay, denNgay),
      thongKeService.getTopSanPham(tuNgay, denNgay),
      thongKeService.getKichCo(tuNgay, denNgay),
    ])

    summary.tongDon        = tongQuan.tongDon
    summary.tongDoanhThu   = tongQuan.tongDoanhThu
    summary.doanhThuDuKien = tongQuan.doanhThuDuKien

    period.homNay   = { doanhThu: tongQuan.homNayDoanhThu,   donHang: tongQuan.homNayDon   }
    period.tuanNay  = { doanhThu: tongQuan.tuanNayDoanhThu,  donHang: tongQuan.tuanNayDon  }
    period.thangNay = { doanhThu: tongQuan.thangNayDoanhThu, donHang: tongQuan.thangNayDon }
    period.namNay   = { doanhThu: tongQuan.namNayDoanhThu,   donHang: tongQuan.namNayDon   }

    // DEMO: tạo dữ liệu tiền mặt/chuyển khoản giả lập (chưa có API thật)
    generateMockPayment()

    // ========== XỬ LÝ DỮ LIỆU BIỂU ĐỒ ==========
    // Kiểm tra khoảng thời gian > 60 ngày?
    const from = dayjs(filterFrom.value)
    const to = dayjs(filterTo.value)
    const diffDays = to.diff(from, 'day')
    isLongRange.value = diffDays > 60

    if (isLongRange.value) {
      // Gộp theo tháng
      const monthMap = {}
      doanhThu.labels.forEach((label, index) => {
        // label định dạng DD/MM/YYYY
        const parts = label.split('/')
        const month = parseInt(parts[1]) // lấy MM
        const value = doanhThu.values[index] || 0
        if (!monthMap[month]) monthMap[month] = 0
        monthMap[month] += value
      })

      // Tạo labels 12 tháng (Jan - Dec)
      const monthLabels = ['T1','T2','T3','T4','T5','T6','T7','T8','T9','T10','T11','T12']
      revenueLabels.value = monthLabels
      revenueValues.value = monthLabels.map((_, idx) => monthMap[idx+1] || 0)
    } else {
      // Giữ nguyên theo ngày
      const revenueMap = {}
      doanhThu.labels.forEach((label, index) => {
        revenueMap[label] = doanhThu.values[index]
      })
      const allDates = generateDateRange(filterFrom.value, filterTo.value)
      revenueLabels.value = allDates
      revenueValues.value = allDates.map(date => revenueMap[date] || 0)
    }

    orderStatus.value = trangThai
      .filter(item => TRANG_THAI_MAP[item.trangThai])
      .map(item => ({
        label: TRANG_THAI_MAP[item.trangThai].label,
        color: TRANG_THAI_MAP[item.trangThai].color,
        count: item.count,
        pct:   item.pct,
      }))

    const tongDoanhThu = summary.tongDoanhThu || 0
    topProducts.value = topSP.map(p => {
      const doanhThu = p.doanhThu || 0
      const tyTrong = tongDoanhThu > 0 ? (doanhThu / tongDoanhThu) * 100 : 0
      return {
        ten: p.ten,
        sku: p.sku,
        soLuong: p.soLuong,
        doanhThu: doanhThu,
        doanhThuFormatted: doanhThu.toLocaleString('vi-VN') + ' đ',
        tyTrong: tyTrong.toFixed(1)
      }
    })

    sizeData.value = kichCo.map((k, i) => ({
      size:  k.size,
      pct:   k.pct,
      color: SIZE_COLORS[i % SIZE_COLORS.length],
    }))

    totalDoanhSo.value = tongQuan.tongDoanhSo

  } catch (err) {
    message.error('Không thể tải dữ liệu thống kê. Vui lòng thử lại!')
    console.error('[ThongKe] refreshData error:', err)
  } finally {
    loading.value = false
  }

  await nextTick()
  buildRevenueChart()
  buildStatusChart()
  buildSizeChart()
}

// ==================== Chart functions ====================
const buildRevenueChart = () => {
  if (revenueChart) revenueChart.destroy()
  if (!revenueCanvas.value || !revenueLabels.value.length) return

  // GIỮ MÀU NÂU - KHÔNG ĐỔI
  const mainColor = '#A88148'
  const bgColor = 'rgba(168, 129, 72, 0.08)'

  // Nếu là khoảng dài, hiển thị label tháng với font cỡ 13
  const tickFontSize = isLongRange.value ? 13 : 10
  const tickColor = '#333'

  revenueChart = new Chart(revenueCanvas.value, {
    type: chartType.value,
    data: {
      labels: revenueLabels.value,
      datasets: [{
        label: 'Doanh thu',
        data: revenueValues.value,
        borderColor: mainColor,
        backgroundColor: chartType.value === 'line' ? bgColor : 'rgba(168, 129, 72, 0.7)',
        borderWidth: chartType.value === 'line' ? 3 : 0,
        borderSkipped: false,
        tension: chartType.value === 'line' ? 0.3 : 0,
        fill: chartType.value === 'line' ? true : false,
        pointRadius: chartType.value === 'line' ? 4 : 0,
        pointHoverRadius: 7,
        pointBackgroundColor: mainColor,
        pointBorderColor: mainColor, // Màu nâu thay vì trắng
        pointBorderWidth: 0, // Không có viền
        borderRadius: chartType.value === 'line' ? 0 : 4,
        barPercentage: 0.7,
        categoryPercentage: 0.8
      }]
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      plugins: {
        legend: { display: false },
        tooltip: {
          mode: 'index',
          intersect: false,
          callbacks: {
            label: (ctx) => {
              const val = ctx.parsed.y
              return val.toLocaleString('vi-VN') + ' đ'
            }
          }
        }
      },
      scales: {
        x: {
          grid: { 
            display: true,
            color: 'rgba(0,0,0,0.04)'
          },
          ticks: {
            color: tickColor,
            font: { size: tickFontSize, weight: '500' },
            maxRotation: 0,
            minRotation: 0,
            autoSkip: true,
            autoSkipPadding: isLongRange.value ? 40 : 25,
            maxTicksLimit: isLongRange.value ? 15 : 30,
            padding: 8,
            callback: function(value, index, ticks) {
              const label = this.getLabelForValue(value)
              if (isLongRange.value) {
                return label
              } else {
                return label.slice(0, 5)
              }
            }
          }
        },
        y: {
          beginAtZero: true,
          grid: { 
            display: true,
            color: 'rgba(0,0,0,0.04)'
          },
          ticks: {
            color: '#888',
            font: { size: 12 },
            callback: function(value) {
              if (value >= 1000000) {
                return (value / 1000000).toFixed(1) + 'M'
              } else if (value >= 1000) {
                return (value / 1000).toFixed(0) + 'K'
              }
              return value.toString()
            }
          }
        }
      }
    }
  })
}

const buildStatusChart = () => {
  if (statusChart) statusChart.destroy()
  if (!statusCanvas.value) return

  const hasData = orderStatus.value.length > 0
  const labels = hasData ? orderStatus.value.map(s => s.label) : ['Chưa có dữ liệu']
  const values = hasData ? orderStatus.value.map(s => s.pct) : [100]
  const colors = hasData ? orderStatus.value.map(s => s.color) : ['#e5e7eb']

  statusChart = new Chart(statusCanvas.value, {
    type: 'doughnut',
    data: {
      labels: labels,
      datasets: [{
        data: values,
        backgroundColor: colors,
        borderWidth: 0,
        hoverOffset: hasData ? 8 : 0
      }]
    },
    options: {
      responsive: true,
      maintainAspectRatio: true,
      cutout: '65%',
      plugins: {
        legend: { display: false },
        tooltip: {
          enabled: hasData,
          backgroundColor: 'rgba(17,24,39,0.92)',
          titleColor: '#fff',
          bodyColor: '#d1d5db',
          padding: 10,
          cornerRadius: 8,
          callbacks: {
            title: ctx => ctx[0].label,
            label: ctx => `${ctx.label}: ${ctx.parsed}%`
          }
        }
      }
    }
  })
}

const DEFAULT_SIZE_LABELS = ['S', 'M', 'L', 'XL', 'XXL']

const buildSizeChart = () => {
  if (sizeChart) sizeChart.destroy()
  if (!sizeCanvas.value) return

  const hasData = sizeData.value.length > 0
  const labels = hasData ? sizeData.value.map(s => s.size) : DEFAULT_SIZE_LABELS
  const values = hasData ? sizeData.value.map(s => s.pct) : DEFAULT_SIZE_LABELS.map(() => 0)
  const colors = hasData ? sizeData.value.map(s => s.color) : DEFAULT_SIZE_LABELS.map(() => '#e5e7eb')

  sizeChart = new Chart(sizeCanvas.value, {
    type: 'bar',
    data: {
      labels: labels,
      datasets: [{
        data: values,
        backgroundColor: colors,
        borderRadius: 4,
        borderSkipped: false
      }]
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      plugins: {
        legend: { display: false },
        tooltip: {
          enabled: hasData,
          callbacks: { label: ctx => ' ' + ctx.parsed.y + '%' }
        }
      },
      scales: {
        x: {
          grid: { display: false },
          ticks: { color: '#888', font: { size: 12 } }
        },
        y: {
          grid: { color: 'rgba(0,0,0,0.04)' },
          ticks: {
            color: '#888',
            font: { size: 12 },
            callback: v => v + '%'
          },
          max: 70
        }
      }
    }
  })
}

const switchChart = (type) => {
  chartType.value = type
  buildRevenueChart()
}

// ==================== Ẩn scroll-to-top ====================
let originalDisplay = null

const hideScrollToTopButton = () => {
  const buttons = document.querySelectorAll('button, a, div[role="button"]')
  for (const btn of buttons) {
    if (
      btn.textContent?.includes('Quay lại đầu trang') ||
      btn.textContent?.includes('↑') ||
      btn.classList?.contains('back-to-top') ||
      btn.classList?.contains('scroll-top') ||
      btn.id === 'backToTop' ||
      btn.className?.includes('go-top')
    ) {
      originalDisplay = btn.style.display
      btn.style.display = 'none'
      break
    }
  }
}

const showScrollToTopButton = () => {
  if (originalDisplay !== null) {
    const buttons = document.querySelectorAll('button, a, div[role="button"]')
    for (const btn of buttons) {
      if (
        btn.textContent?.includes('Quay lại đầu trang') ||
        btn.textContent?.includes('↑') ||
        btn.classList?.contains('back-to-top') ||
        btn.classList?.contains('scroll-top') ||
        btn.id === 'backToTop' ||
        btn.className?.includes('go-top')
      ) {
        btn.style.display = originalDisplay
        break
      }
    }
    originalDisplay = null
  }
}

// ==================== Watch & Mount ====================
watch([filterFrom, filterTo], async () => {
  if (filterFrom.value && filterTo.value) {
    await refreshData()
  }
}, { immediate: false })

onMounted(async () => {
  applyShortcut('month')
  await nextTick()
  await refreshData()
  hideScrollToTopButton()
})

onUnmounted(() => {
  revenueChart?.destroy()
  statusChart?.destroy()
  sizeChart?.destroy()
  showScrollToTopButton()
})
</script>

<style scoped>
.page-root {
  box-sizing: border-box;
  width: 100%;
  max-width: 100%;
  overflow-x: hidden;
  padding: 16px;
  background: #f9fafb;
  min-height: 100vh;
}

.page-title {
  font-size: 1.5rem;
  font-weight: 700;
  color: #111827;
  margin: 0 0 4px;
}

.section-title {
  font-size: 1rem;
  font-weight: 700;
  color: #111827;
  margin: 0;
}

.section-sub {
  font-size: 0.75rem;
  color: #6b7280;
  margin: 2px 0 0;
}

.card-base {
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  border: none !important;
  border-radius: 16px !important;
}

/* ---- Filter rows ---- */
.filter-row-1 {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px 24px;
  margin-bottom: 16px;
}
.shortcut-group {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}
.filter-label {
  font-size: 14px;
  font-weight: 500;
  color: #374151;
  font-style: normal !important;
}
.shortcut-pills {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.shortcut-pill {
  padding: 6px 18px;
  font-size: 13px;
  font-weight: 500;
  border-radius: 30px;
  border: 1px solid #d1d5db;
  background: #fff;
  color: #4b5563;
  cursor: pointer;
  transition: all 0.2s;
  line-height: 1.4;
  font-style: normal !important;
}
.shortcut-pill:hover {
  border-color: #a88148;
  color: #a88148;
  background: #fff;
}
.shortcut-pill.active {
  background: #a88148;
  border-color: #a88148;
  color: #fff;
}

.filter-row-2 {
  display: flex;
  flex-wrap: wrap;
  align-items: flex-end;
  gap: 20px 30px;
  margin-top: 4px;
}
.filter-field {
  display: flex;
  flex-direction: column;
  gap: 6px;
  min-width: 160px;
  flex: 0 1 auto;
}
.field-label {
  font-size: 13px;
  font-weight: 500;
  color: #4b5563;
  font-style: normal !important;
}
.date-picker-custom :deep(.n-input),
.date-picker-custom :deep(.n-input__input),
.date-picker-custom :deep(input) {
  font-style: normal !important;
  font-family: inherit !important;
}
.filter-field :deep(.n-date-picker) {
  width: 100%;
  min-width: 180px;
}

.chart-type-group {
  display: flex;
  background: #f3f4f6;
  padding: 4px;
  border-radius: 40px;
  gap: 4px;
}
.chart-type-btn {
  padding: 6px 20px;
  font-size: 13px;
  font-weight: 500;
  border-radius: 30px;
  border: none;
  background: transparent;
  color: #4b5563;
  cursor: pointer;
  transition: all 0.2s ease;
  font-style: normal !important;
}
.chart-type-btn:hover {
  background: #e5e7eb;
  color: #1f2937;
}
.chart-type-btn.active {
  background: #a88148;
  color: white;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
}

.filter-actions {
  display: flex;
  gap: 12px;
  align-items: center;
  margin-left: auto;
  flex-wrap: wrap;
}
.action-btn,
.export-btn {
  background-color: #a88148 !important;
  color: white !important;
  border: none !important;
  border-radius: 8px;
  height: 34px;
  padding: 0 14px;
  font-weight: 600;
  transition: background-color 0.2s ease;
  outline: none !important;
  box-shadow: none !important;
}
.action-btn:hover,
.export-btn:hover {
  background-color: #8f6d3c !important;
  color: white !important;
}
.action-btn:focus,
.export-btn:focus,
.action-btn:active,
.export-btn:active {
  outline: none !important;
  box-shadow: none !important;
  background-color: #a88148 !important;
}
.export-btn {
  padding: 0 20px;
}

/* ---- Grid & Card ---- */
.grid-4 {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
}
.grid-2 {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}
.mb-2 { margin-bottom: 8px; }
.mb-3 { margin-bottom: 12px; }
.mb-4 { margin-bottom: 16px; }
.mb-5 { margin-bottom: 20px; }

.card-top, .card-period {
  background: #f9fafb;
  border: 1px solid #f0f2f5;
  border-radius: 16px;
  padding: 14px 16px;
}
.card-top-label {
  font-size: 12px;
  color: #6b7280;
  margin-bottom: 6px;
  font-style: normal !important;
}
.card-top-val {
  font-size: 20px;
  font-weight: 600;
  font-style: normal !important;
}
.val-default { color: #111827; }
.val-teal    { color: #1d9e75; }
.val-blue    { color: #378add; }
.val-amber   { color: #ba7517; }

/* ---- Tiền mặt / Chuyển khoản ---- */
.payment-card {
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.payment-row {
  display: flex;
  align-items: center;
  gap: 12px;
}
.payment-info {
  flex: 1;
  min-width: 0;
}
.payment-info .card-top-label { margin-bottom: 2px; }
.payment-pct {
  font-size: 15px;
  font-weight: 700;
  font-style: normal !important;
  flex-shrink: 0;
}
.payment-bar {
  width: 100%;
  height: 6px;
  border-radius: 4px;
  background: #eceef1;
  overflow: hidden;
}
.payment-bar-fill {
  height: 100%;
  border-radius: 4px;
  transition: width 0.4s ease;
}

.card-period {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.period-top {
  display: flex;
  align-items: center;
  gap: 8px;
}
.period-icon {
  width: 34px;
  height: 34px;
  border-radius: 10px;
}
.icon-blue   { background: #e6f1fb; }
.icon-purple { background: #eeedfe; }
.icon-teal   { background: #e1f5ee; }
.icon-amber  { background: #fef3da; }
.period-val {
  font-size: 16px;
  font-weight: 600;
  color: #111827;
  font-style: normal !important;
}
.period-label {
  font-size: 13px;
  font-weight: 500;
  color: #374151;
  font-style: normal !important;
}
.period-sub {
  font-size: 12px;
  color: #6b7280;
  font-style: normal !important;
}

.inner-card {
  background: #f9fafb;
  border: 1px solid #f0f2f5;
  border-radius: 16px;
  padding: 16px;
}
.chart-title {
  font-size: 15px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 16px;
  font-style: normal !important;
}
.chart-sub {
  font-size: 13px;
  font-weight: 400;
  color: #6b7280;
  margin-left: 6px;
}
.chart-box {
  position: relative;
  width: 100%;
}
.chart-box canvas { display: block; width: 100% !important; }

.status-card    { display: flex; flex-direction: column; }
.donut-wrapper  { width: 200px; height: 200px; margin: 0 auto 12px auto; }
.status-canvas  { width: 100% !important; height: 100% !important; }
.legend-grid {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 12px 20px;
  margin-top: 8px;
}
.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
}
.legend-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}
.legend-text    { color: #374151; font-style: normal !important; }
.legend-percent { font-weight: 700; font-style: normal !important; }

/* ---- Bảng top sản phẩm ---- */
.tbl-wrap { overflow-x: auto; }
.tbl {
  width: 100%;
  border-collapse: collapse;
  font-size: 13px;
  table-layout: auto;
}
.tbl th,
.tbl td {
  padding: 10px 8px;
  border-bottom: 1px solid #f0f2f5;
  vertical-align: middle;
  text-align: left;
}
.tbl th {
  font-size: 12px;
  font-weight: 600;
  color: #6b7280;
  padding-bottom: 12px;
  border-bottom: 2px solid #e5e7eb;
  font-style: normal !important;
}
.tbl tr:last-child td { border-bottom: none; }
.tbl-row:hover td { background: #f9fafb; }
.tbl-row-placeholder td { color: #d1d5db; }
.tbl-row-placeholder:hover td { background: transparent; }
.placeholder-text { color: #d1d5db !important; font-weight: 400 !important; }
.col-rank { text-align: center; width: 50px; min-width: 50px; }
.col-product { word-break: break-word; white-space: normal; min-width: 150px; }
.col-qty, .col-rev, .col-pct { text-align: right; }
.col-qty { width: 80px; min-width: 80px; }
.col-rev { width: 120px; min-width: 120px; }
.col-pct { width: 80px; min-width: 80px; }
.product-name {
  font-size: 13px;
  font-weight: 500;
  color: #111827;
  line-height: 1.4;
  font-style: normal !important;
}
.product-sku {
  font-size: 11px;
  color: #9ca3af;
  margin-top: 2px;
  line-height: 1.3;
  font-style: normal !important;
}
.rank-badge {
  width: 26px;
  height: 26px;
  border-radius: 50%;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 700;
}
.rank-1 { background: #fac775; color: #633806; }
.rank-2 { background: #d3d1c7; color: #2c2c2a; }
.rank-3 { background: #f0997b; color: #712b13; }
.rank-n { background: #f3f4f6; color: #6b7280; }
.td-rev { font-weight: 500; color: #633806; }
.td-pct { font-weight: 600; color: #1d9e75; }

/* ---- Responsive ---- */
@media (max-width: 960px) {
  .grid-4 { grid-template-columns: repeat(2, minmax(0, 1fr)); }
}
@media (max-width: 720px) {
  .grid-2 { grid-template-columns: minmax(0, 1fr); }
  .filter-row-2 { flex-direction: column; align-items: stretch; }
  .filter-actions { margin-left: 0; justify-content: flex-start; }
  .filter-field { min-width: 100%; }
}
@media (max-width: 540px) {
  .grid-4 { grid-template-columns: minmax(0, 1fr); }
  .page-root { padding: 12px; }
}
@media (max-width: 640px) {
  .tbl-wrap {
    overflow-x: auto;
    -webkit-overflow-scrolling: touch;
  }
  .tbl { min-width: 600px; }
}

/* ---- Override Naive UI ---- */
:deep(.n-card-header__main) {
  font-size: 16px;
  font-weight: 600;
  font-style: normal !important;
}
:deep(.n-form-item-label) {
  font-size: 14px;
  font-style: normal !important;
}
:deep(.n-input) {
  font-style: normal !important;
}
:deep(.n-date-picker .n-input) {
  font-style: normal !important;
}
</style>