<template>
  <div class="p-6 bg-white min-h-screen">
    <div class="max-w-7xl mx-auto">
      
      <!-- HEADER & BỘ LỌC TOÀN CỤC -->
      <div class="flex flex-col md:flex-row md:items-center md:justify-between mb-8">
        <div>
          <h1 class="text-2xl font-bold text-[#5C4033] flex items-center gap-2">
            <TrendingUp class="w-6 h-6 text-[#A07855]" /> 
            Hệ Thống Thống Kê Doanh Thu
          </h1>
          <p class="text-sm text-gray-500 mt-1">Báo cáo dự án tốt nghiệp - Cửa hàng áo sơ mi nam/nữ</p>
        </div>
        
        <!-- Bộ lọc thời gian -->
        <div class="mt-4 md:mt-0 flex flex-wrap items-center gap-3">
          <div class="inline-flex rounded-lg shadow-sm bg-gray-50 p-1">
            <button class="px-3 py-1.5 text-xs font-medium rounded-md bg-[#5C4033] text-white shadow-sm transition">Hôm nay</button>
            <button class="px-3 py-1.5 text-xs font-medium rounded-md text-gray-600 hover:text-[#5C4033] hover:bg-white/60 transition">Tuần này</button>
            <button class="px-3 py-1.5 text-xs font-medium rounded-md text-gray-600 hover:text-[#5C4033] hover:bg-white/60 transition">Tháng này</button>
            <button class="px-3 py-1.5 text-xs font-medium rounded-md text-gray-600 hover:text-[#5C4033] hover:bg-white/60 transition">Năm nay</button>
          </div>
          <div class="flex items-center gap-2 bg-white px-3 py-1.5 border border-gray-200 rounded-lg text-sm shadow-sm">
            <input type="date" value="2026-04-01" class="outline-none text-gray-700 bg-transparent text-xs">
            <span class="text-gray-400 text-xs">—</span>
            <input type="date" value="2026-04-29" class="outline-none text-gray-700 bg-transparent text-xs">
          </div>
          <button class="bg-[#5C4033] hover:bg-[#4a3329] text-white px-4 py-1.5 rounded-lg text-xs font-medium transition shadow-sm flex items-center gap-1">
            <Filter class="w-3.5 h-3.5" /> Lọc dữ liệu
          </button>
        </div>
      </div>

      <!-- 4 CARDS THỐNG KÊ TỔNG QUAN -->
      <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
        <div v-for="item in summaryCards" :key="item.title" 
             class="group bg-white rounded-2xl border border-gray-100 shadow-md hover:shadow-lg transition-all duration-300 hover:-translate-y-1">
          <div class="p-5">
            <div class="flex justify-between items-start mb-3">
              <span class="text-xs font-bold uppercase tracking-wider text-gray-400">{{ item.title }}</span>
              <span class="p-2 bg-amber-50 rounded-xl text-[#A07855] group-hover:scale-105 transition">
                <component :is="item.icon" class="w-4 h-4" />
              </span>
            </div>
            <div class="text-2xl font-bold text-[#5C4033] mb-1">{{ item.revenue }}</div>
            <div class="text-xs text-gray-500 mb-4">
              Sản phẩm: <span class="font-semibold text-gray-700">{{ item.products }}</span> · 
              Đơn hàng: <span class="font-semibold text-gray-700">{{ item.orders }}</span>
            </div>
            <div class="grid grid-cols-3 gap-1.5 text-center text-[10px] font-semibold">
              <div class="bg-emerald-50 text-emerald-700 py-1.5 rounded-lg flex items-center justify-center gap-0.5">
                <CheckCircle class="w-3 h-3" /> H.Thành: {{ item.success }}
              </div>
              <div class="bg-rose-50 text-rose-600 py-1.5 rounded-lg flex items-center justify-center gap-0.5">
                <XCircle class="w-3 h-3" /> Hủy: {{ item.cancel }}
              </div>
              <div class="bg-amber-50 text-amber-700 py-1.5 rounded-lg flex items-center justify-center gap-0.5">
                <Clock class="w-3 h-3" /> Xử lý: {{ item.pending }}
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- KHU VỰC BIỂU ĐỒ -->
      <div class="grid grid-cols-1 lg:grid-cols-3 gap-6 mb-8">
        <!-- Biểu đồ đường Doanh thu -->
        <div class="bg-white rounded-2xl border border-gray-100 shadow-md p-5 lg:col-span-2 transition hover:shadow-lg">
          <div class="flex justify-between items-center mb-4">
            <h3 class="text-sm font-bold text-[#5C4033] uppercase tracking-wide flex items-center gap-1">
              <TrendingUp class="w-4 h-4 text-[#A07855]" /> Biểu đồ doanh thu
            </h3>
            <select class="text-xs bg-gray-50 border border-gray-200 p-1.5 rounded-lg outline-none text-gray-600 focus:ring-1 focus:ring-[#A07855]">
              <option>Theo Quý (Q2/2026)</option>
              <option>Theo Tháng</option>
            </select>
          </div>
          <div class="relative h-64">
            <canvas ref="revenueCanvas"></canvas>
          </div>
        </div>

        <!-- Biểu đồ hình tròn trạng thái đơn hàng -->
        <div class="bg-white rounded-2xl border border-gray-100 shadow-md p-5 transition hover:shadow-lg">
          <h3 class="text-sm font-bold text-[#5C4033] uppercase tracking-wide mb-4 flex items-center gap-1">
            <div class="w-3 h-3 rounded-full bg-[#4E6E58]"></div> Phân bổ trạng thái đơn
          </h3>
          <div class="relative h-56 flex items-center justify-center">
            <canvas ref="statusCanvas"></canvas>
          </div>
          <div class="flex justify-center gap-4 mt-4 text-xs">
            <div class="flex items-center gap-1"><span class="w-3 h-3 rounded-full bg-[#4E6E58]"></span> Hoàn thành</div>
            <div class="flex items-center gap-1"><span class="w-3 h-3 rounded-full bg-[#D9A05B]"></span> Đang xử lý</div>
            <div class="flex items-center gap-1"><span class="w-3 h-3 rounded-full bg-[#A64B4B]"></span> Đã hủy</div>
          </div>
        </div>
      </div>

      <!-- BIỂU ĐỒ SIZE & TOP SẢN PHẨM BÁN CHẠY -->
      <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <!-- Bảng xếp hạng sản phẩm -->
        <div class="bg-white rounded-2xl border border-gray-100 shadow-md p-5 transition hover:shadow-lg">
          <h3 class="text-sm font-bold text-[#5C4033] uppercase tracking-wide mb-4 flex items-center gap-1">
            <Package class="w-4 h-4 text-[#A07855]" /> Top áo sơ mi bán chạy
          </h3>
          <div class="overflow-x-auto">
            <table class="w-full text-left text-xs text-gray-600">
              <thead class="bg-gray-50 text-gray-500 uppercase text-[10px] font-bold rounded-lg">
                <tr>
                  <th class="p-3 rounded-l-lg">Sản phẩm</th>
                  <th class="p-3 text-center">Đã bán</th>
                  <th class="p-3 text-right rounded-r-lg">Doanh thu</th>
                </tr>
              </thead>
              <tbody class="divide-y divide-gray-100">
                <tr v-for="(shirt, idx) in topProducts" :key="shirt.name" class="hover:bg-gray-50 transition">
                  <td class="p-3 font-medium text-gray-800 flex items-center gap-3">
                    <div class="w-8 h-8 bg-amber-50 rounded-lg flex items-center justify-center text-[#A07855] text-xs font-bold shadow-inner">
                      {{ idx+1 }}
                    </div>
                    {{ shirt.name }}
                  </td>
                  <td class="p-3 text-center font-bold text-gray-800">{{ shirt.sold }}</td>
                  <td class="p-3 text-right font-bold text-[#5C4033]">{{ shirt.total }}</td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>

        <!-- Biểu đồ cột phân tích Kích cỡ (Size) -->
        <div class="bg-white rounded-2xl border border-gray-100 shadow-md p-5 transition hover:shadow-lg">
          <h3 class="text-sm font-bold text-[#5C4033] uppercase tracking-wide mb-4 flex items-center gap-1">
            <div class="w-3 h-3 rounded-full bg-[#A07855]"></div> Tỉ lệ bán theo Kích Cỡ (Size)
          </h3>
          <div class="relative h-56">
            <canvas ref="sizeCanvas"></canvas>
          </div>
        </div>
      </div>

    </div>
  </div>
</template>

<script setup>
import { onMounted, onUnmounted, ref, shallowRef } from 'vue'
import { Chart, registerables } from 'chart.js'
import { 
  Calendar, 
  Filter, 
  TrendingUp, 
  Package, 
  XCircle, 
  CheckCircle, 
  Clock 
} from 'lucide-vue-next'

// Kích hoạt Chart.js
Chart.register(...registerables)

// Template refs
const revenueCanvas = ref(null)
const statusCanvas = ref(null)
const sizeCanvas = ref(null)

// Chart instances
let revenueChartInstance = null
let statusChartInstance = null
let sizeChartInstance = null

// Dữ liệu thẻ tổng quan (mock)
const summaryCards = ref([
  { title: 'Hôm nay', revenue: '21.000.000 ₫', products: 6, orders: 7, success: 5, cancel: 0, pending: 2, icon: shallowRef(Calendar) },
  { title: 'Tuần này', revenue: '124.500.000 ₫', products: 42, orders: 89, success: 64, cancel: 8, pending: 17, icon: shallowRef(Calendar) },
  { title: 'Tháng này', revenue: '423.800.000 ₫', products: 142, orders: 312, success: 248, cancel: 22, pending: 42, icon: shallowRef(Calendar) },
  { title: 'Năm nay', revenue: '2.450.000.000 ₫', products: 610, orders: 1840, success: 1450, cancel: 110, pending: 280, icon: shallowRef(Calendar) }
])

// Top sản phẩm
const topProducts = ref([
  { name: 'Sơ mi Oxford cổ nút Premium', sold: 128, total: '44.800.000₫' },
  { name: 'Sơ mi kẻ sọc nhỏ thanh lịch', sold: 96, total: '33.600.000₫' },
  { name: 'Sơ mi linen beige', sold: 72, total: '28.800.000₫' },
  { name: 'Sơ mi trắng cổ điển', sold: 65, total: '22.750.000₫' },
])

onMounted(() => {
  // Biểu đồ doanh thu (line)
  if (revenueCanvas.value) {
    const ctx = revenueCanvas.value.getContext('2d')
    const gradient = ctx.createLinearGradient(0, 0, 0, 250)
    gradient.addColorStop(0, 'rgba(92, 64, 51, 0.2)')
    gradient.addColorStop(1, 'rgba(255, 255, 255, 0)')
    revenueChartInstance = new Chart(ctx, {
      type: 'line',
      data: {
        labels: ['Tháng 1', 'Tháng 2', 'Tháng 3', 'Tháng 4', 'Tháng 5', 'Tháng 6'],
        datasets: [{
          data: [18500000, 22400000, 26700000, 29800000, 31500000, 34200000],
          borderColor: '#5C4033',
          borderWidth: 2.5,
          backgroundColor: gradient,
          fill: true,
          tension: 0.3,
          pointBackgroundColor: '#A07855',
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
          tooltip: { callbacks: { label: (ctx) => `${ctx.raw.toLocaleString('vi-VN')}₫` } }
        },
        scales: {
          y: { 
            grid: { color: '#f0f0f0' }, 
            ticks: { font: { size: 11 }, callback: (val) => `${val/1000000}M` }
          },
          x: { grid: { display: false }, ticks: { font: { size: 11 } } }
        }
      }
    })
  }

  // Biểu đồ trạng thái đơn hàng (doughnut)
  if (statusCanvas.value) {
    statusChartInstance = new Chart(statusCanvas.value, {
      type: 'doughnut',
      data: {
        labels: ['Hoàn thành', 'Đang xử lý', 'Đã hủy'],
        datasets: [{
          data: [1450, 280, 110],
          backgroundColor: ['#4E6E58', '#D9A05B', '#A64B4B'],
          borderWidth: 0,
          hoverOffset: 8
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: { legend: { display: false }, tooltip: { callbacks: { label: (ctx) => `${ctx.label}: ${ctx.raw} đơn` } } },
        cutout: '70%'
      }
    })
  }

  // Biểu đồ size (bar)
  if (sizeCanvas.value) {
    sizeChartInstance = new Chart(sizeCanvas.value, {
      type: 'bar',
      data: {
        labels: ['Size S', 'Size M', 'Size L', 'Size XL', 'Size XXL'],
        datasets: [{
          data: [85, 210, 305, 178, 62],
          backgroundColor: '#A07855',
          borderRadius: 8,
          barPercentage: 0.65,
          categoryPercentage: 0.8
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: { legend: { display: false }, tooltip: { callbacks: { label: (ctx) => `${ctx.raw} sản phẩm` } } },
        scales: {
          y: { grid: { color: '#f0f0f0' }, beginAtZero: true, ticks: { stepSize: 50 } },
          x: { grid: { display: false }, ticks: { font: { size: 11 } } }
        }
      }
    })
  }
})

onUnmounted(() => {
  if (revenueChartInstance) revenueChartInstance.destroy()
  if (statusChartInstance) statusChartInstance.destroy()
  if (sizeChartInstance) sizeChartInstance.destroy()
})
</script>