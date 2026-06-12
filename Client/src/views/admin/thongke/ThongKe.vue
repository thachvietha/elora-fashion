<template>
  <div class="p-6 bg-white min-h-screen">
    <div class="max-w-7xl mx-auto">

      <!-- HEADER & FILTER -->
      <div class="flex flex-col md:flex-row md:items-center md:justify-between mb-8">
        <h1 class="text-2xl font-bold text flex items-center gap-2">
          Thống Kê
        </h1>
        <div class="mt-4 md:mt-0 flex flex-wrap items-center gap-3">
          <div class="inline-flex rounded-lg shadow-sm bg-gray-50 p-1">
            <button
              v-for="period in periods"
              :key="period.value"
              @click="setPeriod(period.value)"
              :class="[
                'px-4 py-1.5 text-xs font-medium rounded-md transition',
                activePeriod === period.value
                  ? 'bg-[#A88148] text-white shadow-sm'
                  : 'text-gray-600 hover:text-[#A88148] hover:bg-white/60'
              ]"
            >
              {{ period.label }}
            </button>
          </div>

          <div class="flex items-center gap-2 bg-white px-3 py-1.5 border border-gray-200 rounded-lg text-sm shadow-sm">
            <input v-model="dateRange.start" type="date" class="outline-none text-gray-700 bg-transparent text-xs">
            <span class="text-gray-400 text-xs">—</span>
            <input v-model="dateRange.end" type="date" class="outline-none text-gray-700 bg-transparent text-xs">
          </div>

          <button
            @click="loadAllData"
            class="bg-[#A88148] hover:bg-[#8f6a3a] text-white px-5 py-2 rounded-lg text-sm font-medium transition flex items-center gap-2"
          >
            <Filter class="w-4 h-4" /> Lọc dữ liệu
          </button>
        </div>
      </div>

      <!-- 4 SUMMARY CARDS -->
      <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
        <div
          v-for="item in summaryCards"
          :key="item.tieuDe"
          class="group bg-white rounded-2xl border border-gray-100 shadow-md hover:shadow-lg transition-all duration-300 hover:-translate-y-1"
        >
          <div class="p-5">
            <div class="flex justify-between items-start mb-3">
              <span class="text-xs font-bold uppercase tracking-wider text-gray-400">{{ item.tieuDe }}</span>
              <span class="p-2 bg-amber-50 rounded-xl text-[#A88148] group-hover:scale-105 transition">
                <Calendar class="w-4 h-4" />
              </span>
            </div>
            <div class="text-2xl font-bold text-[#A88148] mb-1">{{ item.doanhThu }}</div>
            <div class="text-xs text-gray-500 mb-4">
              Sản phẩm: <span class="font-semibold text-gray-700">{{ item.tongSanPham }}</span> ·
              Đơn hàng: <span class="font-semibold text-gray-700">{{ item.tongDonHang }}</span>
            </div>
            <div class="grid grid-cols-3 gap-1.5 text-center text-[10px] font-semibold">
              <div class="bg-emerald-50 text-emerald-700 py-1.5 rounded-lg flex items-center justify-center gap-0.5">
                <CheckCircle class="w-3 h-3" /> H.Thành: {{ item.donHoanThanh }}
              </div>
              <div class="bg-rose-50 text-rose-600 py-1.5 rounded-lg flex items-center justify-center gap-0.5">
                <XCircle class="w-3 h-3" /> Hủy: {{ item.donHuy }}
              </div>
              <div class="bg-amber-50 text-amber-700 py-1.5 rounded-lg flex items-center justify-center gap-0.5">
                <Clock class="w-3 h-3" /> Xử lý: {{ item.donDangXuLy }}
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- CHARTS ROW -->
      <div class="grid grid-cols-1 lg:grid-cols-3 gap-6 mb-8">

        <!-- Revenue Line Chart -->
        <div class="bg-white rounded-2xl border border-gray-100 shadow-md p-5 lg:col-span-2">
          <div class="flex justify-between items-center mb-4">
            <h3 class="text-sm font-bold text-[#A88148] uppercase tracking-wide flex items-center gap-1">
              <TrendingUp class="w-4 h-4" /> Biểu đồ doanh thu
            </h3>
          </div>
          <div class="relative h-64">
            <canvas ref="revenueCanvas"></canvas>
          </div>
        </div>

        <!-- Order Status Doughnut -->
        <div class="bg-white rounded-2xl border border-gray-100 shadow-md p-5 flex flex-col">
          <h3 class="text-sm font-bold text-[#A88148] uppercase tracking-wide mb-4">
            Trạng thái đơn hàng
          </h3>

          <!-- Doughnut -->
          <div class="relative h-44 flex items-center justify-center">
            <canvas ref="statusCanvas"></canvas>
            <!-- Tổng đơn ở giữa -->
            <div class="absolute inset-0 flex flex-col items-center justify-center pointer-events-none">
              <span class="text-2xl font-bold text-[#A88148]">{{ totalOrders }}</span>
              <span class="text-[10px] text-gray-400 font-medium">đơn hàng</span>
            </div>
          </div>

          <!-- Legend động -->
          <div class="flex flex-col gap-1.5 mt-4 overflow-y-auto max-h-44 pr-1">
            <div
              v-for="(count, label) in orderStatus.trangThai"
              :key="label"
              class="flex items-center justify-between text-xs px-1 py-0.5 rounded hover:bg-gray-50"
            >
              <div class="flex items-center gap-2">
                <span
                  class="w-2.5 h-2.5 rounded-full shrink-0"
                  :style="{ backgroundColor: STATUS_COLORS[label] ?? '#A88148' }"
                ></span>
                <span class="text-gray-600">{{ label }}</span>
              </div>
              <div class="flex items-center gap-1 ml-2">
                <span class="font-semibold text-gray-800">{{ count }}</span>
                <span class="text-gray-400">
                  ({{ totalOrders > 0 ? ((count / totalOrders) * 100).toFixed(0) : 0 }}%)
                </span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Top Products & Size Distribution -->
      <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">

        <!-- Top Products -->
        <div class="bg-white rounded-2xl border border-gray-100 shadow-md p-5">
          <h3 class="text-sm font-bold text-[#A88148] uppercase tracking-wide mb-4 flex items-center gap-1">
            <Package class="w-4 h-4" /> Top sản phẩm bán chạy
          </h3>
          <div class="overflow-x-auto">
            <table class="w-full text-left text-xs text-gray-600">
              <thead class="bg-gray-50 text-gray-500 uppercase text-[10px] font-bold">
                <tr>
                  <th class="p-3 rounded-l-lg">Sản phẩm</th>
                  <th class="p-3 text-center">Đã bán</th>
                  <th class="p-3 text-right rounded-r-lg">Doanh thu</th>
                </tr>
              </thead>
              <tbody class="divide-y divide-gray-100">
                <tr v-if="topProducts.length === 0">
                  <td colspan="3" class="p-6 text-center text-gray-400">Chưa có dữ liệu</td>
                </tr>
                <tr
                  v-for="(product, idx) in topProducts"
                  :key="idx"
                  class="hover:bg-gray-50 transition"
                >
                  <td class="p-3 font-medium text-gray-800">
                    <div class="flex items-center gap-3">
                      <div class="w-8 h-8 bg-amber-50 rounded-lg flex items-center justify-center text-[#A88148] text-xs font-bold shadow-inner shrink-0">
                        {{ idx + 1 }}
                      </div>
                      {{ product.tenSanPham }}
                    </div>
                  </td>
                  <td class="p-3 text-center font-bold text-gray-800">{{ product.daBan }}</td>
                  <td class="p-3 text-right font-bold text-[#A88148]">{{ product.tongDoanhThu }}</td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>

        <!-- Size Distribution -->
        <div class="bg-white rounded-2xl border border-gray-100 shadow-md p-5">
          <h3 class="text-sm font-bold text-[#A88148] uppercase tracking-wide mb-4">
            Tỉ lệ bán theo kích cỡ
          </h3>
          <div class="relative h-56">
            <canvas ref="sizeCanvas"></canvas>
          </div>
        </div>
      </div>

    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { Chart, registerables } from 'chart.js'
import {
  TrendingUp, Package, Filter, Calendar,
  CheckCircle, XCircle, Clock
} from 'lucide-vue-next'
import {
  thongKeApi,
  type SummaryCardDTO,
  type RevenueChartDTO,
  type OrderStatusDTO,
  type TopProductDTO,
  type SizeDistributionDTO
} from '@/service/api/admin/thongke'

Chart.register(...registerables)

// Canvas refs
const revenueCanvas = ref<HTMLCanvasElement | null>(null)
const statusCanvas  = ref<HTMLCanvasElement | null>(null)
const sizeCanvas    = ref<HTMLCanvasElement | null>(null)

// Chart instances
let revenueChartInstance: Chart | null = null
let statusChartInstance:  Chart | null = null
let sizeChartInstance:    Chart | null = null

// Data
const summaryCards    = ref<SummaryCardDTO[]>([])
const topProducts     = ref<TopProductDTO[]>([])
const orderStatus     = ref<OrderStatusDTO>({ trangThai: {} })
const sizeDistribution = ref<SizeDistributionDTO>({ kichCo: [], soLuong: [] })

// Tổng đơn để tính %
const totalOrders = computed(() =>
  Object.values(orderStatus.value.trangThai).reduce((a, b) => a + b, 0)
)

// Màu cho từng trạng thái
const STATUS_COLORS: Record<string, string> = {
  'Chờ xác nhận':   '#F59E0B',
  'Đã xác nhận':    '#3B82F6',
  'Chờ giao hàng':  '#8B5CF6',
  'Đang giao hàng': '#06B6D4',
  'Đã giao hàng':   '#10B981',
  'Hoàn thành':     '#4E6E58',
  'Đã hủy':         '#EF4444',
}

// Filter
const activePeriod = ref('month')
const dateRange = ref({ start: '', end: '' })

const periods = [
  { label: 'Hôm nay',   value: 'today' },
  { label: 'Tuần này',  value: 'week'  },
  { label: 'Tháng này', value: 'month' },
  { label: 'Năm nay',   value: 'year'  },
]

const setPeriod = (period: string) => {
  activePeriod.value = period
  dateRange.value = { start: '', end: '' }
  loadAllData()
}

const loadAllData = async () => {
  try {
    const tuNgay = dateRange.value.start || undefined
    const denNgay = dateRange.value.end || undefined
    const ky = activePeriod.value

    summaryCards.value = await thongKeApi.getSummary()

    const revenueData = await thongKeApi.getRevenueChart(tuNgay, denNgay, ky)
    renderRevenueChart(revenueData)

    const statusData = await thongKeApi.getOrderStatus(tuNgay, denNgay, ky)
    orderStatus.value = statusData
    renderStatusChart(statusData)

    topProducts.value = await thongKeApi.getTopProducts(tuNgay, denNgay, ky)

    const sizeData = await thongKeApi.getSizeDistribution(tuNgay, denNgay, ky)
    sizeDistribution.value = sizeData
    renderSizeChart(sizeData)
  } catch (error) {
    console.error('Lỗi tải dữ liệu thống kê:', error)
  }
}

const renderRevenueChart = (data: RevenueChartDTO) => {
  if (revenueChartInstance) revenueChartInstance.destroy()
  if (!revenueCanvas.value) return
  const ctx = revenueCanvas.value.getContext('2d')
  if (!ctx) return

  const gradient = ctx.createLinearGradient(0, 0, 0, 250)
  gradient.addColorStop(0, 'rgba(168, 129, 72, 0.25)')
  gradient.addColorStop(1, 'rgba(255, 255, 255, 0)')

  revenueChartInstance = new Chart(ctx, {
    type: 'line',
    data: {
      labels: data.nhan,
      datasets: [{
        data: data.duLieu,
        borderColor: '#A88148',
        borderWidth: 2.5,
        backgroundColor: gradient,
        fill: true,
        tension: 0.3,
        pointBackgroundColor: '#A88148',
        pointBorderColor: '#fff',
        pointRadius: 3,
        pointHoverRadius: 6
      }]
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      plugins: {
        legend: { display: false },
        tooltip: {
          callbacks: {
            label: (ctx: any) => ` ${Number(ctx.raw).toLocaleString('vi-VN')} ₫`
          }
        }
      },
      scales: {
        y: {
          grid: { color: '#f0f0f0' },
          ticks: {
            font: { size: 11 },
            callback: (val: any) => `${(Number(val) / 1_000_000).toFixed(1)}M`
          }
        },
        x: { grid: { display: false }, ticks: { font: { size: 11 } } }
      }
    }
  })
}

const renderStatusChart = (data: OrderStatusDTO) => {
  if (statusChartInstance) statusChartInstance.destroy()
  if (!statusCanvas.value) return

  const labels = Object.keys(data.trangThai)
  const values = Object.values(data.trangThai)
  const colors = labels.map(l => STATUS_COLORS[l] ?? '#A88148')
  const total  = values.reduce((a, b) => a + b, 0)

  statusChartInstance = new Chart(statusCanvas.value, {
    type: 'doughnut',
    data: {
      labels,
      datasets: [{
        data: values,
        backgroundColor: colors,
        borderWidth: 2,
        borderColor: '#fff',
        hoverOffset: 8
      }]
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      cutout: '68%',
      plugins: {
        legend: { display: false },
        tooltip: {
          callbacks: {
            label: (ctx: any) => {
              const pct = total > 0 ? ((ctx.raw / total) * 100).toFixed(1) : '0'
              return ` ${ctx.label}: ${ctx.raw} đơn (${pct}%)`
            }
          }
        }
      }
    }
  })
}

const renderSizeChart = (data: SizeDistributionDTO) => {
  if (sizeChartInstance) sizeChartInstance.destroy()
  if (!sizeCanvas.value) return

  sizeChartInstance = new Chart(sizeCanvas.value, {
    type: 'bar',
    data: {
      labels: data.kichCo,
      datasets: [{
        data: data.soLuong,
        backgroundColor: '#A88148',
        borderRadius: 8,
        barPercentage: 0.65,
        categoryPercentage: 0.8
      }]
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      plugins: { legend: { display: false } },
      scales: {
        y: {
          grid: { color: '#f0f0f0' },
          beginAtZero: true,
          ticks: { stepSize: 50 }
        },
        x: { grid: { display: false }, ticks: { font: { size: 11 } } }
      }
    }
  })
}

onMounted(() => loadAllData())

onUnmounted(() => {
  revenueChartInstance?.destroy()
  statusChartInstance?.destroy()
  sizeChartInstance?.destroy()
})
</script>