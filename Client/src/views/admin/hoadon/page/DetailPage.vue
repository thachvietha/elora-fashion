<script setup lang="tsx">
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  NCard,
  NGrid,
  NGridItem,
  NIcon,
  NButton,
  NDivider,
  NDataTable,
} from 'naive-ui'
import { ArrowBackOutline, HourglassOutline, FlagOutline, LocationOutline, CubeOutline, TimeOutline } from '@vicons/ionicons5'
import { getHoaDonById, getLichSuThanhToanHoaDonById, getSanPhamHoaDon } from '@/service/api/admin/hoadon'
import type { HoaDonDetailResponse, LichSuThanhToanHoaDonResponse, SanPhamHoaDonChiTietResponse } from '@/service/api/admin/hoadon'

const router = useRouter()
const route = useRoute()
const hoaDonId = route.params.id as string

const hoaDonDetail = ref<HoaDonDetailResponse | null>(null)
const lichSuThanhToan = ref<LichSuThanhToanHoaDonResponse[]>([])
const sanPhamHoaDon = ref<SanPhamHoaDonChiTietResponse[]>([])

const formatCurrency = (val: number) =>
  new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val || 0)

const fetchDetail = async () => {
  try {
    const [detail, lichSu, sanPham] = await Promise.all([
      getHoaDonById(hoaDonId),
      getLichSuThanhToanHoaDonById(hoaDonId),
      getSanPhamHoaDon({ page: 1, limit: 1000 }, hoaDonId)
    ])
    
    hoaDonDetail.value = detail
    lichSuThanhToan.value = lichSu
    sanPhamHoaDon.value = sanPham.items
  } catch (error) {
    console.error('Lỗi khi tải chi tiết hóa đơn:', error)
  }
}

onMounted(() => {
  if (hoaDonId) {
    fetchDetail()
  }
})

const goBack = () => {
  router.push('/hoa-don')
}

const productColumns = [
  { title: 'STT', key: 'stt', width: 60, align: 'center', render: (_: any, index: number) => index + 1 },
  { title: 'Mã sản phẩm', key: 'maSanPham', width: 140, render: (row: any) => <span class="font-bold">{row.maSanPham}</span> },
  { title: 'Tên sản phẩm', key: 'tenSanPham', width: 250, render: (row: any) => <span class="font-bold text-gray-800">{row.tenSanPham}</span> },
  { title: 'Kích cỡ', key: 'tenKichCo', width: 100, align: 'center' },
  { title: 'Màu sắc', key: 'tenMauSac', width: 100, align: 'center' },
  { title: 'Số lượng', key: 'soLuong', width: 100, align: 'center' },
  { title: 'Đơn giá', key: 'giaBan', width: 140, align: 'right', render: (row: any) => formatCurrency(row.giaBan) },
  { title: 'Thành tiền', key: 'thanhTien', width: 150, align: 'right', render: (row: any) => <span class="text-red-500 font-medium">{formatCurrency(row.thanhTien)}</span> },
]

const getTrangThaiText = (status: string) => {
  const map: Record<string, string> = {
    'TAO_MOI': 'Tạo mới',
    'CHO_XAC_NHAN': 'Chờ xác nhận',
    'DA_XAC_NHAN': 'Đã xác nhận',
    'DANG_GIAO_HANG': 'Đang giao hàng',
    'DA_GIAO_HANG': 'Đã giao hàng',
    'DA_HOAN_THANH': 'Đã hoàn thành',
    'DA_HUY': 'Đã hủy',
    'YEU_CAU_HUY': 'Yêu cầu hủy',
    'DA_HOAN_TIEN': 'Đã hoàn tiền'
  }
  return map[status] || status
}

</script>

<template>
  <div class="h-full flex flex-col p-4 bg-gray-50 min-h-screen gap-4">
    <!-- Header -->
    <div class="flex justify-between items-start mb-2">
      <div v-if="hoaDonDetail">
        <h1 class="text-2xl font-bold text-gray-800 tracking-tight m-0">Chi tiết đơn hàng</h1>
        <p class="text-sm text-gray-500 mt-1 mb-0">
          Mã đơn hàng: <span class="font-semibold text-gray-700">{{ hoaDonDetail.maHoaDon }}</span> | Ngày tạo: {{ new Date(hoaDonDetail.ngayTao).toLocaleString('vi-VN') }}
        </p>
        <p class="text-xs text-gray-400 mt-1 mb-0">
          Tạo bởi: {{ hoaDonDetail.nguoiTao }}
        </p>
      </div>
      <div v-else>
        <h1 class="text-2xl font-bold text-gray-800 tracking-tight m-0">Chi tiết đơn hàng</h1>
        <p class="text-sm text-gray-500 mt-1 mb-0">Đang tải dữ liệu...</p>
      </div>
      <NButton secondary type="default" class="bg-gray-500 text-white hover:bg-gray-600 rounded-full font-medium border-none" size="small" @click="goBack">
        <template #icon><NIcon><ArrowBackOutline /></NIcon></template>
        Quay lại danh sách
      </NButton>
    </div>

    <!-- Hàng 1 -->
    <NGrid :cols="24" :x-gap="16" :y-gap="16">
      <NGridItem :span="16">
        <NCard class="shadow-sm border-none rounded-xl h-full">
          <div class="flex items-center gap-2 mb-6">
            <icon-park-outline-delivery class="text-gray-500 text-lg" />
            <h3 class="font-semibold text-gray-700 text-sm m-0">Trạng thái đơn hàng</h3>
          </div>
          
          <div class="flex items-center justify-between px-16 py-8 relative" v-if="hoaDonDetail">
            <!-- Timeline line -->
            <div class="absolute left-24 right-24 h-[2px] bg-gray-200 z-0"></div>
            
            <!-- Step 1 -->
            <div class="relative z-10 flex flex-col items-center gap-3">
              <div class="w-14 h-14 rounded-full bg-[#dc2626] text-white flex items-center justify-center text-2xl shadow-md border-4 border-white">
                <NIcon><HourglassOutline /></NIcon>
              </div>
              <div class="text-center">
                <div class="text-[#dc2626] font-semibold text-sm">Trạng thái hiện tại</div>
                <div class="text-gray-400 text-xs mt-1">{{ getTrangThaiText(hoaDonDetail.trangThaiHoaDon) }}</div>
              </div>
            </div>

            <!-- Step 2 -->
            <div class="relative z-10 flex flex-col items-center gap-3">
              <div class="w-14 h-14 rounded-full bg-white text-[#dc2626] flex items-center justify-center text-2xl shadow-sm border-2 border-[#dc2626]">
                <NIcon><FlagOutline /></NIcon>
              </div>
              <div class="text-center">
                <div class="text-[#dc2626] font-semibold text-sm">Cập nhật cuối</div>
                <div class="text-gray-400 text-xs mt-1">{{ new Date(hoaDonDetail.ngayTao).toLocaleString('vi-VN') }}</div>
              </div>
            </div>
          </div>
          
          <div class="flex justify-end mt-4">
             <NButton type="error" size="small" class="rounded bg-[#dc2626]">
               <template #icon><NIcon><TimeOutline /></NIcon></template>
               Lịch sử thao tác
             </NButton>
          </div>
        </NCard>
      </NGridItem>
      
      <NGridItem :span="8">
        <NCard class="shadow-sm border-none rounded-xl h-full">
           <div class="flex items-center gap-2 mb-4">
            <icon-park-outline-wallet class="text-gray-500 text-lg" />
            <h3 class="font-semibold text-gray-700 text-sm m-0">Tổng kết thanh toán</h3>
          </div>
          <div class="space-y-4 text-sm mt-6" v-if="hoaDonDetail">
            <div class="flex justify-between items-center text-gray-600">
              <span>Tổng tiền hàng</span>
              <span class="font-medium text-gray-800">{{ formatCurrency(hoaDonDetail.tongTienTruocGiam) }}</span>
            </div>
            <div class="flex justify-between items-center text-gray-600">
              <span>Giảm giá</span>
              <span class="font-medium text-green-600">- {{ formatCurrency(hoaDonDetail.tongTienGiamGia) }}</span>
            </div>
            <div class="flex justify-between items-center text-gray-600">
              <span>Phí vận chuyển</span>
              <span class="font-medium text-gray-800">+ {{ formatCurrency(hoaDonDetail.phiVanChuyen) }}</span>
            </div>
            <NDivider class="!my-4" />
            <div class="flex justify-between items-center">
              <span class="font-bold text-[#dc2626] text-base uppercase">Tổng tiền</span>
              <span class="font-bold text-[#dc2626] text-lg">{{ formatCurrency(hoaDonDetail.tongTienSauGiam) }}</span>
            </div>
          </div>
        </NCard>
      </NGridItem>
    </NGrid>

    <!-- Hàng 2 -->
    <NGrid :cols="24" :x-gap="16" :y-gap="16">
      <NGridItem :span="8">
        <NCard class="shadow-sm border-none rounded-xl h-full">
           <div class="flex items-center gap-2 mb-4">
            <icon-park-outline-user class="text-gray-500 text-lg" />
            <h3 class="font-semibold text-gray-700 text-sm m-0">Thông tin khách hàng</h3>
          </div>
          <div class="space-y-6 text-[13px] mt-6" v-if="hoaDonDetail">
            <div class="flex justify-between items-center">
              <span class="text-gray-500">Tên khách hàng</span>
              <span class="font-semibold text-gray-800">{{ hoaDonDetail.hoVaTenKhachHang || 'Khách lẻ' }}</span>
            </div>
            <div class="flex justify-between items-center">
              <span class="text-gray-500">Số điện thoại</span>
              <span class="font-medium text-gray-800">{{ hoaDonDetail.soDienThoaiKhachHang || '—' }}</span>
            </div>
            <div class="flex justify-between items-center">
              <span class="text-gray-500">Email</span>
              <span class="text-gray-400">{{ hoaDonDetail.emailKhachHang || '—' }}</span>
            </div>
          </div>
        </NCard>
      </NGridItem>
      
      <NGridItem :span="8">
        <NCard class="shadow-sm border-none rounded-xl h-full">
           <div class="flex items-center gap-2 mb-4">
            <NIcon class="text-gray-500 text-lg"><LocationOutline /></NIcon>
            <h3 class="font-semibold text-gray-700 text-sm m-0">Thông tin giao hàng</h3>
          </div>
          <div class="space-y-6 text-[13px] mt-6" v-if="hoaDonDetail">
            <div class="flex justify-between items-center">
              <span class="text-gray-500">Địa chỉ</span>
              <span class="font-medium text-gray-800">{{ hoaDonDetail.diaChiKhachHang || 'Tại quầy' }}</span>
            </div>
            <div class="flex justify-between items-center">
              <span class="text-gray-500">Loại đơn</span>
              <span class="font-medium text-gray-800">{{ hoaDonDetail.loaiHoaDon === 'TAI_QUAY' ? 'Tại quầy' : hoaDonDetail.loaiHoaDon === 'GIAO_HANG' ? 'Giao hàng' : 'Trực tuyến' }}</span>
            </div>
            <div class="flex justify-between items-center">
              <span class="text-gray-500">Ghi chú</span>
              <span class="text-gray-400">{{ hoaDonDetail.ghiChu || '—' }}</span>
            </div>
          </div>
        </NCard>
      </NGridItem>

      <NGridItem :span="8">
         <NCard class="shadow-sm border-none rounded-xl mb-4 h-[calc(100%-80px)] overflow-y-auto">
           <div class="flex items-center gap-2 mb-4">
            <icon-park-outline-history class="text-gray-500 text-lg" />
            <h3 class="font-semibold text-gray-700 text-sm m-0">Lịch sử thanh toán</h3>
          </div>
          <div class="mt-4" v-if="lichSuThanhToan.length">
            <div class="flex justify-between items-start mb-4" v-for="(ls, index) in lichSuThanhToan" :key="index">
              <span class="text-gray-700 text-sm font-medium">{{ ls.hinhThucThucTe === 'TIEN_MAT' ? 'Tiền mặt' : ls.hinhThucThucTe === 'CHUYEN_KHOAN' ? 'Chuyển khoản' : (ls.hinhThucThucTe || 'Khác') }}</span>
              <div class="text-right">
                <div class="text-[#dc2626] font-bold text-sm">{{ formatCurrency(ls.soTien) }}</div>
                <div class="text-gray-400 text-xs mt-1">{{ new Date(ls.thoiGianThanhToan).toLocaleString('vi-VN') }}</div>
              </div>
            </div>
          </div>
          <div class="mt-4 text-center text-gray-400 text-sm" v-else>
            Chưa có lịch sử thanh toán
          </div>
        </NCard>
        
        <div class="flex flex-col gap-2">
           <NButton type="info" class="w-full bg-[#3b82f6] text-white rounded font-medium">
             <template #icon><icon-park-outline-printer /></template>
             In hóa đơn
           </NButton>
           <NButton type="warning" class="w-full bg-[#f59e0b] text-white rounded font-medium">
             <template #icon><icon-park-outline-edit /></template>
             Chỉnh sửa đơn hàng
           </NButton>
        </div>
      </NGridItem>
    </NGrid>

    <!-- Hàng 3 -->
    <NCard class="shadow-sm border-none rounded-xl mt-2 flex-1">
       <div class="flex items-center gap-2 mb-4">
        <NIcon class="text-[#3b82f6] text-lg"><CubeOutline /></NIcon>
        <h3 class="font-semibold text-gray-700 text-sm m-0">Danh sách sản phẩm ({{ sanPhamHoaDon.length }})</h3>
      </div>
      
      <NDataTable
        :columns="productColumns"
        :data="sanPhamHoaDon"
        :bordered="true"
        size="small"
        class="product-table"
      />
    </NCard>
  </div>
</template>

<style scoped>
:deep(.n-data-table-th) {
  @apply bg-gray-50 font-semibold text-gray-600 text-[13px] py-3;
}
:deep(.n-data-table-td) {
  @apply py-4 text-[13px] text-gray-600;
}
</style>
