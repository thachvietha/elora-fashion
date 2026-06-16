<template>
  <div class="thong-ke">

    <!-- Bộ lọc -->
    <div class="topbar">
      <div class="topbar-left">
        <span class="topbar-label">Khoảng thời gian thống kê (tiêu đô &amp; tổng quan)</span>
        <input type="date" class="filter-input" v-model="filterFrom" />
        <span class="sep">-</span>
        <input type="date" class="filter-input" v-model="filterTo" />
        <span class="topbar-label" style="margin-left: 10px;">Loại biểu đồ</span>
        <div class="chart-toggle">
          <button
            class="toggle-btn"
            :class="{ active: chartType === 'line' }"
            @click="switchChart('line')"
          >
            <i class="ti ti-chart-line"></i> Đường
          </button>
          <button
            class="toggle-btn"
            :class="{ active: chartType === 'bar' }"
            @click="switchChart('bar')"
          >
            <i class="ti ti-chart-bar"></i> Cột
          </button>
        </div>
      </div>
      <div class="topbar-right">
        <button class="btn-reset" @click="resetFilter">Đặt lại bộ lọc</button>
        <button class="btn-export"><i class="ti ti-download"></i> Xuất báo cáo</button>
      </div>
    </div>

    <!-- Row 1: 4 card tổng quan -->
    <div class="row1">
      <div class="card-top">
        <div class="card-top-label">Tổng số đơn hàng</div>
        <div class="card-top-val val-white">{{ summary.tongDon }}</div>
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

    <!-- Row 2: 4 card kỳ -->
    <div class="row2">
      <div class="card-period">
        <div class="period-top">
          <div class="period-icon icon-blue"><i class="ti ti-calendar"></i></div>
          <div class="period-val">{{ formatCurrency(period.homNay.doanhThu) }}</div>
        </div>
        <div class="period-label">Hôm nay</div>
        <div class="period-sub">Đơn hàng: {{ period.homNay.donHang }}</div>
      </div>
      <div class="card-period">
        <div class="period-top">
          <div class="period-icon icon-purple"><i class="ti ti-calendar-week"></i></div>
          <div class="period-val">{{ formatCurrency(period.tuanNay.doanhThu) }}</div>
        </div>
        <div class="period-label">Tuần này</div>
        <div class="period-sub">Đơn hàng: {{ period.tuanNay.donHang }}</div>
      </div>
      <div class="card-period">
        <div class="period-top">
          <div class="period-icon icon-teal"><i class="ti ti-calendar-stats"></i></div>
          <div class="period-val">{{ formatCurrency(period.thangNay.doanhThu) }}</div>
        </div>
        <div class="period-label">Tháng này</div>
        <div class="period-sub">Đơn hàng: {{ period.thangNay.donHang }}</div>
      </div>
      <div class="card-period">
        <div class="period-top">
          <div class="period-icon icon-amber"><i class="ti ti-calendar-time"></i></div>
          <div class="period-val">{{ formatCurrency(period.namNay.doanhThu) }}</div>
        </div>
        <div class="period-label">Năm nay</div>
        <div class="period-sub">Đơn hàng: {{ period.namNay.donHang }}</div>
      </div>
    </div>

    <!-- Charts row -->
    <div class="charts-row">
      <!-- Biểu đồ doanh thu -->
      <div class="chart-card">
        <div class="chart-title">
          <span class="chart-title-bar"></span>Biểu đồ doanh thu
        </div>
        <div class="chart-wrap" style="height: 240px;">
          <canvas ref="revenueCanvas"></canvas>
        </div>
      </div>

      <!-- Biểu đồ tròn trạng thái -->
      <div class="chart-card">
        <div class="chart-title">
          <span class="chart-title-bar"></span>Phân bố trạng thái đơn hàng
        </div>
        <div class="chart-wrap" style="height: 180px;">
          <canvas ref="statusCanvas"></canvas>
        </div>
        <div class="donut-legend">
          <div class="dl-item" v-for="item in orderStatus" :key="item.label">
            <span class="dl-dot" :style="{ background: item.color }"></span>
            {{ item.label }}
            <span class="dl-val">{{ item.pct }}% · {{ item.count }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- Bottom row -->
    <div class="bottom-row">
      <!-- Top sản phẩm -->
      <div class="chart-card">
        <div class="chart-title">
          <span class="chart-title-bar"></span>Top sản phẩm bán chạy
        </div>
        <table class="tbl">
          <thead>
            <tr>
              <th style="width: 28px;">#</th>
              <th>Sản phẩm</th>
              <th style="width: 80px; text-align: right;">Số lượng</th>
              <th style="width: 80px; text-align: right;">Doanh thu</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="(item, idx) in topProducts" :key="item.sku">
              <td>
                <span class="rank-badge" :class="rankClass(idx)">{{ idx + 1 }}</span>
              </td>
              <td>
                <div class="product-name">{{ item.ten }}</div>
                <div class="product-sku">{{ item.sku }}</div>
              </td>
              <td style="text-align: right;">
                {{ item.soLuong }}
                <span class="bar-wrap">
                  <span class="bar-fill" :style="{ width: barWidth(item.soLuong) + '%' }"></span>
                </span>
              </td>
              <td style="text-align: right; font-weight: 500; color: #633806;">
                {{ item.doanhThu }}
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- Tỉ lệ kích cỡ -->
      <div class="chart-card">
        <div class="chart-title">
          <span class="chart-title-bar"></span>Tỉ lệ bán theo kích cỡ
        </div>
        <div class="chart-wrap" style="height: 170px;">
          <canvas ref="sizeCanvas"></canvas>
        </div>
        <div class="size-bars">
          <div class="size-row" v-for="item in sizeData" :key="item.size">
            <span class="size-name">{{ item.size }}</span>
            <div class="size-track">
              <div class="size-bar" :style="{ width: (item.pct / maxSizePct * 100) + '%', background: item.color }"></div>
            </div>
            <span class="size-pct">{{ item.pct }}%</span>
          </div>
        </div>
      </div>
    </div>

  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick, watch } from 'vue'
import {
  Chart,
  LineController, BarController, DoughnutController,
  CategoryScale, LinearScale, PointElement, LineElement, BarElement, ArcElement,
  Tooltip, Filler
} from 'chart.js'

Chart.register(
  LineController, BarController, DoughnutController,
  CategoryScale, LinearScale, PointElement, LineElement, BarElement, ArcElement,
  Tooltip, Filler
)

// ─── Refs ────────────────────────────────────────────────
const revenueCanvas = ref(null)
const statusCanvas  = ref(null)
const sizeCanvas    = ref(null)
let revenueChart = null
let statusChart  = null
let sizeChart    = null

const chartType  = ref('line')
const filterFrom = ref('2026-04-01')
const filterTo   = ref('2026-04-29')

// ─── Dữ liệu mock (thay bằng API call thực) ─────────────
const summary = reactive({
  tongDon:       20,
  tongDoanhThu:  2347000,
  doanhThuThucTe: 1087500,
  doanhThuDuKien: 1259500,
})

const period = reactive({
  homNay: { doanhThu: 704500, donHang: 6 },
  tuanNay: { doanhThu: 704500, donHang: 6 },
  thangNay: { doanhThu: 2347000, donHang: 20 },
  namNay: { doanhThu: 2347000, donHang: 20 },
})

const revenueLabels = ['T1','T2','T3','T4','T5','T6']
const revenueValues = [78, 95, 88, 105, 98, 112]

const orderStatus = ref([
  { label: 'Chờ xác nhận', pct: 12, count: 221,  color: '#378ADD' },
  { label: 'Đang giao',    pct: 18, count: 333,  color: '#1D9E75' },
  { label: 'Hoàn thành',  pct: 62, count: 1145, color: '#EF9F27' },
  { label: 'Đã hủy',      pct: 8,  count: 148,  color: '#E24B4A' },
])

const topProducts = ref([
  { ten: 'Sơ mi Oxford trắng', sku: 'SKU-001', soLuong: 248, doanhThu: '31.5tr' },
  { ten: 'Sơ mi flannel xanh', sku: 'SKU-014', soLuong: 196, doanhThu: '27.2tr' },
  { ten: 'Sơ mi kẻ slim fit',  sku: 'SKU-022', soLuong: 172, doanhThu: '21.8tr' },
  { ten: 'Sơ mi linen kem',    sku: 'SKU-007', soLuong: 145, doanhThu: '18.4tr' },
  { ten: 'Sơ mi đen regular',  sku: 'SKU-033', soLuong: 128, doanhThu: '15.9tr' },
])

const sizeData = ref([
  { size: 'S',   pct: 14, color: '#D3B48A' },
  { size: 'M',   pct: 31, color: '#A88148' },
  { size: 'L',   pct: 28, color: '#BF9560' },
  { size: 'XL',  pct: 18, color: '#8f6d3c' },
  { size: 'XXL', pct: 9,  color: '#5c4425' },
])

// ─── Computed ─────────────────────────────────────────────
const maxSizePct = computed(() => Math.max(...sizeData.value.map(s => s.pct)))
const maxSoLuong = computed(() => Math.max(...topProducts.value.map(p => p.soLuong)))

// ─── Helpers ──────────────────────────────────────────────
const formatCurrency = (val) =>
  val.toLocaleString('vi-VN') + ' đ'

const barWidth = (val) =>
  Math.round((val / maxSoLuong.value) * 100)

const rankClass = (idx) => {
  if (idx === 0) return 'rank-1'
  if (idx === 1) return 'rank-2'
  if (idx === 2) return 'rank-3'
  return 'rank-n'
}

const resetFilter = () => {
  filterFrom.value = '2026-04-01'
  filterTo.value   = '2026-04-29'
}

// ─── Charts ───────────────────────────────────────────────
const buildRevenueChart = () => {
  if (revenueChart) revenueChart.destroy()
  revenueChart = new Chart(revenueCanvas.value, {
    type: chartType.value,
    data: {
      labels: revenueLabels,
      datasets: [{
        label: 'Doanh thu (triệu ₫)',
        data: revenueValues,
        borderColor: '#A88148',
        backgroundColor: chartType.value === 'line'
          ? 'rgba(168,129,72,0.12)'
          : 'rgba(168,129,72,0.75)',
        fill: chartType.value === 'line',
        tension: 0.4,
        pointBackgroundColor: '#A88148',
        pointRadius: 4,
        borderWidth: 2,
        borderRadius: chartType.value === 'bar' ? 4 : 0,
      }]
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      plugins: {
        legend: { display: false },
        tooltip: { callbacks: { label: ctx => ' ' + ctx.parsed.y + ' triệu ₫' } }
      },
      scales: {
        x: { grid: { color: 'rgba(0,0,0,0.04)' }, ticks: { color: '#888', font: { size: 12 } } },
        y: {
          grid: { color: 'rgba(0,0,0,0.04)' },
          ticks: { color: '#888', font: { size: 12 }, callback: v => v + 'tr' },
          min: 60
        }
      }
    }
  })
}

const buildStatusChart = () => {
  if (statusChart) statusChart.destroy()
  statusChart = new Chart(statusCanvas.value, {
    type: 'doughnut',
    data: {
      labels: orderStatus.value.map(s => s.label),
      datasets: [{
        data: orderStatus.value.map(s => s.pct),
        backgroundColor: orderStatus.value.map(s => s.color),
        borderWidth: 0,
      }]
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      cutout: '65%',
      plugins: {
        legend: { display: false },
        tooltip: { callbacks: { label: ctx => ' ' + ctx.label + ': ' + ctx.parsed + '%' } }
      }
    }
  })
}

const buildSizeChart = () => {
  if (sizeChart) sizeChart.destroy()
  sizeChart = new Chart(sizeCanvas.value, {
    type: 'bar',
    data: {
      labels: sizeData.value.map(s => s.size),
      datasets: [{
        data: sizeData.value.map(s => s.pct),
        backgroundColor: sizeData.value.map(s => s.color),
        borderRadius: 4,
        borderSkipped: false,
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
        x: { grid: { display: false }, ticks: { color: '#888', font: { size: 12 } } },
        y: {
          grid: { color: 'rgba(0,0,0,0.04)' },
          ticks: { color: '#888', font: { size: 12 }, callback: v => v + '%' },
          max: 40
        }
      }
    }
  })
}

const switchChart = (type) => {
  chartType.value = type
  buildRevenueChart()
}

onMounted(async () => {
  await nextTick()
  buildRevenueChart()
  buildStatusChart()
  buildSizeChart()
})
</script>

<style scoped>
@import url('https://cdn.jsdelivr.net/npm/@tabler/icons-webfont@latest/dist/tabler-icons.min.css');

.thong-ke {
  padding: 1.25rem 1.5rem;
  font-family: 'Inter', sans-serif;
  background: #f5f5f5;
  min-height: 100vh;
}

/* ── Topbar ── */
.topbar {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 1rem;
}
.topbar-left {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
  flex: 1;
}
.topbar-label {
  font-size: 12px;
  color: #888;
  white-space: nowrap;
}
.filter-input {
  font-size: 13px;
  padding: 5px 10px;
  border: 1px solid #ddd;
  border-radius: 8px;
  background: #fff;
  color: #333;
  outline: none;
}
.sep { color: #888; font-size: 13px; }
.chart-toggle {
  display: flex;
  border: 1px solid #ddd;
  border-radius: 8px;
  overflow: hidden;
}
.toggle-btn {
  font-size: 13px;
  padding: 5px 12px;
  background: #fff;
  color: #888;
  cursor: pointer;
  border: none;
  display: flex;
  align-items: center;
  gap: 5px;
  transition: background 0.2s, color 0.2s;
}
.toggle-btn.active {
  background: #A88148;
  color: #fff;
}
.topbar-right { display: flex; gap: 8px; }
.btn-reset {
  font-size: 13px;
  padding: 6px 14px;
  border: 1px solid #ddd;
  border-radius: 8px;
  background: #fff;
  color: #666;
  cursor: pointer;
}
.btn-reset:hover { background: #f0f0f0; }
.btn-export {
  font-size: 13px;
  padding: 6px 14px;
  border: 1px solid #A88148;
  border-radius: 8px;
  background: #A88148;
  color: #fff;
  cursor: pointer;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 5px;
}
.btn-export:hover { background: #8f6d3c; }

/* ── Row 1 – card tổng quan ── */
.row1 {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 10px;
  margin-bottom: 10px;
}
.card-top {
  background: #fff;
  border: 1px solid #eee;
  border-radius: 12px;
  padding: 16px 18px;
}
.card-top-label {
  font-size: 12px;
  color: #888;
  margin-bottom: 8px;
}
.card-top-val { font-size: 20px; font-weight: 500; }
.val-white { color: #222; }
.val-teal  { color: #1D9E75; }
.val-blue  { color: #378ADD; }
.val-amber { color: #BA7517; }

/* ── Row 2 – card kỳ ── */
.row2 {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 10px;
  margin-bottom: 12px;
}
.card-period {
  background: #fff;
  border: 1px solid #eee;
  border-radius: 12px;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.period-top { display: flex; align-items: center; gap: 10px; }
.period-icon {
  width: 38px;
  height: 38px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  flex-shrink: 0;
}
.icon-blue   { background: #E6F1FB; color: #378ADD; }
.icon-purple { background: #EEEDFE; color: #534AB7; }
.icon-teal   { background: #E1F5EE; color: #1D9E75; }
.icon-amber  { background: #FAEEDA; color: #BA7517; }
.period-val  { font-size: 17px; font-weight: 500; color: #222; }
.period-label { font-size: 13px; font-weight: 500; color: #333; }
.period-sub  { font-size: 11px; color: #999; }

/* ── Charts row ── */
.charts-row {
  display: grid;
  grid-template-columns: 1fr 300px;
  gap: 12px;
  margin-bottom: 12px;
}
.chart-card {
  background: #fff;
  border: 1px solid #eee;
  border-radius: 12px;
  padding: 16px 18px;
}
.chart-title {
  font-size: 14px;
  font-weight: 500;
  color: #222;
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  gap: 8px;
}
.chart-title-bar {
  width: 3px;
  height: 16px;
  background: #A88148;
  border-radius: 2px;
  flex-shrink: 0;
}
.chart-wrap { position: relative; width: 100%; }
.chart-wrap canvas { display: block; }

/* ── Donut legend ── */
.donut-legend { display: flex; flex-direction: column; gap: 8px; margin-top: 12px; }
.dl-item { display: flex; align-items: center; gap: 8px; font-size: 12px; color: #555; }
.dl-dot { width: 10px; height: 10px; border-radius: 50%; flex-shrink: 0; }
.dl-val { margin-left: auto; font-weight: 500; color: #222; }

/* ── Bottom row ── */
.bottom-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

/* ── Table ── */
.tbl { width: 100%; border-collapse: collapse; font-size: 13px; table-layout: fixed; }
.tbl th {
  text-align: left;
  font-size: 11px;
  font-weight: 500;
  color: #999;
  padding: 0 6px 8px;
  border-bottom: 1px solid #f0f0f0;
}
.tbl td {
  padding: 8px 6px;
  border-bottom: 1px solid #f0f0f0;
  color: #333;
  vertical-align: middle;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.tbl tr:last-child td { border-bottom: none; }
.product-name { font-size: 13px; font-weight: 500; color: #222; }
.product-sku  { font-size: 11px; color: #aaa; margin-top: 2px; }
.rank-badge {
  width: 22px;
  height: 22px;
  border-radius: 50%;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 10px;
  font-weight: 500;
}
.rank-1 { background: #FAC775; color: #633806; }
.rank-2 { background: #D3D1C7; color: #2C2C2A; }
.rank-3 { background: #F0997B; color: #712B13; }
.rank-n { background: #f0f0f0; color: #888; }
.bar-wrap {
  display: inline-block;
  width: 50px;
  height: 5px;
  background: #f0f0f0;
  border-radius: 3px;
  overflow: hidden;
  vertical-align: middle;
  margin-left: 6px;
}
.bar-fill { height: 100%; background: #A88148; border-radius: 3px; }

/* ── Size bars ── */
.size-bars { display: flex; flex-direction: column; gap: 10px; margin-top: 10px; }
.size-row  { display: flex; align-items: center; gap: 10px; font-size: 13px; }
.size-name { width: 32px; font-weight: 500; color: #333; }
.size-track { flex: 1; background: #f0f0f0; border-radius: 4px; height: 12px; overflow: hidden; }
.size-bar   { height: 100%; border-radius: 4px; transition: width 0.5s; }
.size-pct   { font-size: 12px; color: #888; min-width: 34px; text-align: right; }

/* ── Responsive ── */
@media (max-width: 900px) {
  .row1, .row2 { grid-template-columns: repeat(2, 1fr); }
  .charts-row  { grid-template-columns: 1fr; }
  .bottom-row  { grid-template-columns: 1fr; }
}
@media (max-width: 520px) {
  .row1, .row2 { grid-template-columns: 1fr; }
}
</style>