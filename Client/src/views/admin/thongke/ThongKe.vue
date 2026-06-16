<template>
  <div class="page-root">
    <NSpace vertical size="large">
      <div class="mb-2">
        <h1 class="page-title">Thống kê</h1>
      </div>

      <!-- Bộ lọc tìm kiếm -->
      <NCard title="Bộ lọc tìm kiếm" class="card-base">
        <!-- Dòng shortcut pills -->
        <div class="shortcut-row-wrapper">
          <div class="filter-group-inline">
            <span class="filter-inline-label">Khoảng thời gian</span>
            <div class="shortcut-row">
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

        <!-- Hàng các trường lọc -->
        <div class="filter-fields-row">
          <div class="filter-field-item">
            <label class="field-label">Từ ngày</label>
            <NDatePicker
              v-model:value="filterFrom"
              type="date"
              format="dd-MM-yyyy"
              placeholder="dd-MM-yyyy"
              clearable
              @update:value="onDateChange"
            />
          </div>

          <div class="filter-field-item">
            <label class="field-label">Đến ngày</label>
            <NDatePicker
              v-model:value="filterTo"
              type="date"
              format="dd-MM-yyyy"
              placeholder="dd-MM-yyyy"
              clearable
              @update:value="onDateChange"
            />
          </div>

          <div class="filter-field-item">
            <label class="field-label">Loại biểu đồ</label>
            <div class="chart-type-toggle">
              <button
                class="toggle-btn"
                :class="{ active: chartType === 'line' }"
                @click="switchChart('line')"
              >
                Biểu đồ đường
              </button>
              <button
                class="toggle-btn"
                :class="{ active: chartType === 'bar' }"
                @click="switchChart('bar')"
              >
                Biểu đồ cột
              </button>
            </div>
          </div>

          <div class="filter-field-item actions">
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

      <!-- Loading skeleton -->
      <NSpin :show="loading">
        <!-- Nội dung chính -->
        <NCard class="card-base">
          <div class="mb-5">
            <h2 class="section-title">Tổng quan doanh thu</h2>
            <p class="section-sub">Số liệu theo khoảng thời gian đã chọn</p>
          </div>

          <!-- 4 card tổng quan -->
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
              <div class="card-top-label">Doanh thu thực tế</div>
              <div class="card-top-val val-blue">{{ formatCurrency(summary.doanhThuThucTe) }}</div>
            </div>
            <div class="card-top">
              <div class="card-top-label">Doanh thu dự kiến</div>
              <div class="card-top-val val-amber">{{ formatCurrency(summary.doanhThuDuKien) }}</div>
            </div>
          </div>

          <!-- 4 card kỳ cố định -->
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

          <!-- Hàng biểu đồ chính -->
          <div class="grid-2 mb-3">
            <div class="inner-card">
              <div class="chart-title">
                <span>Biểu đồ doanh thu</span>
              </div>
              <div class="chart-box" style="height:240px">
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
                <div v-for="item in orderStatus" :key="item.label" class="legend-item">
                  <span class="legend-dot" :style="{ backgroundColor: item.color }"></span>
                  <span class="legend-text">{{ item.label }}</span>
                  <span class="legend-percent" :style="{ color: item.color }">{{ item.pct }}%</span>
                </div>
              </div>
            </div>
          </div>

          <!-- Hàng dưới -->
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
                      <th class="col-name">Sản phẩm</th>
                      <th class="col-qty">Số lượng</th>
                      <th class="col-bar"></th>
                      <th class="col-rev">Doanh thu</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-if="topProducts.length === 0">
                      <td colspan="5" style="text-align:center; color:#9ca3af; padding: 24px 0;">
                        Không có dữ liệu
                      </td>
                    </tr>
                    <tr v-for="(item, idx) in topProducts" :key="item.sku" class="tbl-row">
                      <td><span class="rank-badge" :class="rankClass(idx)">{{ idx + 1 }}</span></td>
                      <td>
                        <div class="product-name">{{ item.ten }}</div>
                        <div class="product-sku">{{ item.sku }}</div>
                      </td>
                      <td class="td-right">{{ item.soLuong }}</td>
                      <td class="td-bar">
                        <span class="bar-bg">
                          <span class="bar-fill" :style="{ width: barWidth(item.soLuong) + '%' }"></span>
                        </span>
                      </td>
                      <td class="td-right td-rev">{{ item.doanhThuFormatted }}</td>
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
import dayjs from 'dayjs'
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
import { thongKeService, toISODate, TRANG_THAI_MAP }
from '@/service/api/admin/thongke'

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

const handleExport = () => {
  message.info('Đang xuất báo cáo Excel (chức năng demo)')
}

// ==================== Dữ liệu tổng quan ====================
const summary = reactive({
  tongDon:         0,
  tongDoanhThu:    0,
  doanhThuThucTe:  0,
  doanhThuDuKien:  0
})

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

const revenueLabels = ref([])
const revenueValues = ref([])

const orderStatus = ref([])

// topProducts giữ cả doanhThu (number) và doanhThuFormatted (string hiển thị)
const topProducts = ref([])
const sizeData    = ref([])

// ==================== Helper functions ====================
const maxSoLuong   = computed(() => Math.max(...topProducts.value.map(p => p.soLuong), 1))
const formatCurrency = (val) => (val || 0).toLocaleString('vi-VN') + ' đ'
const barWidth     = (val) => Math.round((val / maxSoLuong.value) * 100)
const rankClass    = (idx) => {
  if (idx === 0) return 'rank-1'
  if (idx === 1) return 'rank-2'
  if (idx === 2) return 'rank-3'
  return 'rank-n'
}

// ==================== Gọi API thật ====================
async function refreshData() {
  if (!filterFrom.value || !filterTo.value) return

  const tuNgay  = toISODate(filterFrom.value)
  const denNgay = toISODate(filterTo.value)

  loading.value = true
  try {
    // Gọi song song 5 API
    const [tongQuan, doanhThu, trangThai, topSP, kichCo] = await Promise.all([
      thongKeService.getTongQuan(tuNgay, denNgay),
      thongKeService.getDoanhThuTheoNgay(tuNgay, denNgay),
      thongKeService.getTrangThaiDon(tuNgay, denNgay),
      thongKeService.getTopSanPham(tuNgay, denNgay),
      thongKeService.getKichCo(tuNgay, denNgay),
    ])

    // 1. Tổng quan 4 chỉ số
    summary.tongDon        = tongQuan.tongDon
    summary.tongDoanhThu   = tongQuan.tongDoanhThu
    summary.doanhThuThucTe = tongQuan.doanhThuThucTe
    summary.doanhThuDuKien = tongQuan.doanhThuDuKien

    // 2. Các kỳ cố định (hôm nay / tuần / tháng / năm)
    period.homNay   = { doanhThu: tongQuan.homNayDoanhThu,   donHang: tongQuan.homNayDon   }
    period.tuanNay  = { doanhThu: tongQuan.tuanNayDoanhThu,  donHang: tongQuan.tuanNayDon  }
    period.thangNay = { doanhThu: tongQuan.thangNayDoanhThu, donHang: tongQuan.thangNayDon }
    period.namNay   = { doanhThu: tongQuan.namNayDoanhThu,   donHang: tongQuan.namNayDon   }

    // 3. Doanh thu theo ngày
    revenueLabels.value = doanhThu.labels
    revenueValues.value = doanhThu.values

    // 4. Trạng thái đơn → map enum BE sang label + màu
    orderStatus.value = trangThai.map(item => ({
      label: TRANG_THAI_MAP[item.trangThai]?.label ?? item.trangThai,
      color: TRANG_THAI_MAP[item.trangThai]?.color ?? '#9ca3af',
      count: item.count,
      pct:   item.pct,
    }))

    // 5. Top sản phẩm — doanhThu là số (long VNĐ), format riêng để hiển thị
    topProducts.value = topSP.map(p => ({
      ten:              p.ten,
      sku:              p.sku,
      soLuong:          p.soLuong,
      doanhThu:         p.doanhThu,
      doanhThuFormatted: p.doanhThu.toLocaleString('vi-VN') + ' đ',
    }))

    // 6. Kích cỡ
    sizeData.value = kichCo.map((k, i) => ({
      size:  k.size,
      pct:   k.pct,
      color: SIZE_COLORS[i % SIZE_COLORS.length],
    }))

  } catch (err) {
    message.error('Không thể tải dữ liệu thống kê. Vui lòng thử lại!')
    console.error('[ThongKe] refreshData error:', err)
  } finally {
    loading.value = false
  }

  // Vẽ lại biểu đồ sau khi data cập nhật xong
  await nextTick()
  buildRevenueChart()
  buildStatusChart()
  buildSizeChart()
}

// ==================== Vẽ biểu đồ ====================
const buildRevenueChart = () => {
  if (revenueChart) revenueChart.destroy()
  if (!revenueCanvas.value || !revenueLabels.value.length) return
  revenueChart = new Chart(revenueCanvas.value, {
    type: chartType.value,
    data: {
      labels: revenueLabels.value,
      datasets: [{
        label: 'Doanh thu (₫)',
        data: revenueValues.value,
        borderColor: '#A88148',
        backgroundColor: chartType.value === 'line'
          ? 'rgba(168,129,72,0.12)'
          : 'rgba(168,129,72,0.75)',
        fill: chartType.value === 'line',
        tension: 0.4,
        pointBackgroundColor: '#A88148',
        pointRadius: 4,
        borderWidth: 2
      }]
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      plugins: {
        legend: { display: false },
        tooltip: {
          callbacks: {
            label: (ctx) => ' ' + ctx.parsed.y.toLocaleString('vi-VN') + ' ₫'
          }
        }
      },
      scales: {
        x: {
          grid: { color: 'rgba(0,0,0,0.04)' },
          ticks: { color: '#888', font: { size: 12 } }
        },
        y: {
          grid: { color: 'rgba(0,0,0,0.04)' },
          ticks: {
            color: '#888',
            font: { size: 12 },
            callback: (v) => v.toLocaleString('vi-VN')
          }
        }
      }
    }
  })
}

const buildStatusChart = () => {
  if (statusChart) statusChart.destroy()
  if (!statusCanvas.value || !orderStatus.value.length) return
  statusChart = new Chart(statusCanvas.value, {
    type: 'doughnut',
    data: {
      labels: orderStatus.value.map(s => s.label),
      datasets: [{
        data: orderStatus.value.map(s => s.pct),
        backgroundColor: orderStatus.value.map(s => s.color),
        borderWidth: 0,
        hoverOffset: 8
      }]
    },
    options: {
      responsive: true,
      maintainAspectRatio: true,
      cutout: '65%',
      plugins: {
        legend: { display: false },
        tooltip: {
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

const buildSizeChart = () => {
  if (sizeChart) sizeChart.destroy()
  if (!sizeCanvas.value || !sizeData.value.length) return
  sizeChart = new Chart(sizeCanvas.value, {
    type: 'bar',
    data: {
      labels: sizeData.value.map(s => s.size),
      datasets: [{
        data: sizeData.value.map(s => s.pct),
        backgroundColor: sizeData.value.map(s => s.color),
        borderRadius: 4,
        borderSkipped: false
      }]
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      plugins: {
        legend: { display: false },
        tooltip: { callbacks: { label: ctx => ' ' + ctx.parsed.y + '%' } }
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

// ==================== Ẩn nút scroll-to-top trên trang này ====================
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
  // Destroy charts để tránh memory leak
  revenueChart?.destroy()
  statusChart?.destroy()
  sizeChart?.destroy()
  showScrollToTopButton()
})
</script>

<style scoped>
/* ===== Base styles ===== */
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

/* ===== Shortcut pills ===== */
.shortcut-row-wrapper {
  margin-bottom: 16px;
}

.filter-group-inline {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.filter-inline-label {
  font-size: 14px;
  font-weight: 500;
  color: #374151;
}

.shortcut-row {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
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

/* ===== Filter fields row ===== */
.filter-fields-row {
  display: flex;
  flex-wrap: wrap;
  align-items: flex-end;
  gap: 20px;
  margin-top: 8px;
}

.filter-field-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
  min-width: 160px;
}

.field-label {
  font-size: 13px;
  font-weight: 500;
  color: #4b5563;
}

.filter-field-item :deep(.n-date-picker) {
  width: 100%;
  min-width: 180px;
}

/* Chart toggle */
.chart-type-toggle {
  display: flex;
  gap: 6px;
  background: #f3f4f6;
  padding: 4px;
  border-radius: 40px;
}

.toggle-btn {
  padding: 6px 20px;
  font-size: 13px;
  font-weight: 500;
  border-radius: 30px;
  border: none;
  background: transparent;
  color: #4b5563;
  cursor: pointer;
  transition: all 0.2s ease;
}

.toggle-btn:hover {
  background: #e5e7eb;
  color: #1f2937;
}

.toggle-btn.active {
  background: #a88148;
  color: white;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
}

/* Action buttons */
.filter-field-item.actions {
  display: flex;
  flex-direction: row;
  gap: 12px;
  align-items: flex-end;
  margin-left: auto;
}

.action-btn {
  background-color: #a88148;
  padding: 0 14px;
  border-radius: 8px;
  height: 34px;
  font-weight: 600;
  border: none;
  color: white;
  transition: background-color 0.2s ease;
}

.action-btn:hover {
  background-color: #8f6d3c !important;
  color: white !important;
}

.export-btn {
  padding: 0 20px;
}

/* Grid layouts */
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

/* Cards */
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
}

.card-top-val {
  font-size: 20px;
  font-weight: 600;
}

.val-default { color: #111827; }
.val-teal    { color: #1d9e75; }
.val-blue    { color: #378add; }
.val-amber   { color: #ba7517; }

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
}

.period-label {
  font-size: 13px;
  font-weight: 500;
  color: #374151;
}

.period-sub {
  font-size: 12px;
  color: #6b7280;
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

.legend-text    { color: #374151; }
.legend-percent { font-weight: 700; }

/* Table */
.tbl-wrap { overflow-x: auto; }
.tbl      { width: 100%; border-collapse: collapse; font-size: 13px; }
.tbl th   { text-align: left; font-size: 12px; font-weight: 600; color: #6b7280; padding: 0 6px 10px; border-bottom: 1px solid #f0f2f5; }
.tbl td   { padding: 10px 6px; border-bottom: 1px solid #f0f2f5; color: #374151; vertical-align: middle; font-size: 13px; }
.tbl tr:last-child td { border-bottom: none; }
.tbl-row:hover td     { background: #fff; }

.col-rank { width: 28px; }
.col-qty  { width: 40px; text-align: right; }
.col-bar  { width: 80px; }
.col-rev  { width: 56px; text-align: right; }

.td-right { text-align: right; white-space: nowrap; }
.td-rev   { font-weight: 500; color: #633806; }

.product-name { font-size: 13px; font-weight: 500; color: #111827; }
.product-sku  { font-size: 11px; color: #9ca3af; margin-top: 2px; }

.rank-badge {
  width: 24px; height: 24px; border-radius: 50%;
  display: inline-flex; align-items: center; justify-content: center;
  font-size: 11px; font-weight: 700;
}
.rank-1 { background: #fac775; color: #633806; }
.rank-2 { background: #d3d1c7; color: #2c2c2a; }
.rank-3 { background: #f0997b; color: #712b13; }
.rank-n { background: #f3f4f6; color: #6b7280; }

.bar-bg {
  display: block; width: 100%; height: 6px;
  background: #e5e7eb; border-radius: 4px; overflow: hidden;
}
.bar-fill {
  display: block; height: 100%;
  background: #a88148; border-radius: 4px;
}

/* Responsive */
@media (max-width: 960px) {
  .grid-4 { grid-template-columns: repeat(2, minmax(0, 1fr)); }
}
@media (max-width: 720px) {
  .grid-2          { grid-template-columns: minmax(0, 1fr); }
  .filter-fields-row { flex-direction: column; align-items: stretch; }
  .filter-field-item.actions { margin-left: 0; justify-content: flex-start; }
}
@media (max-width: 540px) {
  .grid-4    { grid-template-columns: minmax(0, 1fr); }
  .page-root { padding: 12px; }
}

:deep(.n-card-header__main) { font-size: 16px; font-weight: 600; }
:deep(.n-form-item-label)   { font-size: 14px; }
</style>