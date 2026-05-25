<script setup lang="tsx">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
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

const router = useRouter()

const goBack = () => {
  router.push('/hoa-don')
}

const formatCurrency = (val: number) =>
  new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val || 0)

const productColumns = [
  { title: 'STT', key: 'stt', width: 60, align: 'center', render: (_, index) => index + 1 },
  { title: 'Mã sản phẩm', key: 'maSanPham', width: 140, render: (row) => <span class="font-bold">{row.maSanPham}</span> },
  { title: 'Tên sản phẩm', key: 'tenSanPham', width: 250, render: (row) => <span class="font-bold text-gray-800">{row.tenSanPham}</span> },
  { title: 'Kích cỡ', key: 'kichCo', width: 100, align: 'center' },
  { title: 'Màu sắc', key: 'mauSac', width: 100, align: 'center' },
  { title: 'Số lượng', key: 'soLuong', width: 100, align: 'center' },
  { title: 'Đơn giá', key: 'donGia', width: 140, align: 'right', render: (row) => formatCurrency(row.donGia) },
  { title: 'Thành tiền', key: 'thanhTien', width: 150, align: 'right', render: (row) => <span class="text-red-500 font-medium">{formatCurrency(row.donGia * row.soLuong)}</span> },
]

const mockProducts = ref([
  {
    maSanPham: 'SP00003',
    tenSanPham: 'Nike Mercurial Vapor 15',
    kichCo: '40.0',
    mauSac: 'Bạc hà',
    soLuong: 2,
    donGia: 2500000,
  }
])

</script>

<template>
  <div class="h-full flex flex-col p-4 bg-gray-50 min-h-screen gap-4">
    <!-- Header -->
    <div class="flex justify-between items-start mb-2">
      <div>
        <h1 class="text-2xl font-bold text-gray-800 tracking-tight m-0">Chi tiết đơn hàng</h1>
        <p class="text-sm text-gray-500 mt-1 mb-0">
          Mã đơn hàng: <span class="font-semibold text-gray-700">HD00006</span> | Ngày tạo: 20:20:12 29/4/2026
        </p>
        <p class="text-xs text-gray-400 mt-1 mb-0">
          Tạo bởi: NV00001 - admin | Cập nhật gần nhất: 20:26:43 29/4/2026 - NV00001 - admin
        </p>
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
          
          <div class="flex items-center justify-between px-16 py-8 relative">
            <!-- Timeline line -->
            <div class="absolute left-24 right-24 h-[2px] bg-gray-200 z-0"></div>
            
            <!-- Step 1 -->
            <div class="relative z-10 flex flex-col items-center gap-3">
              <div class="w-14 h-14 rounded-full bg-[#dc2626] text-white flex items-center justify-center text-2xl shadow-md border-4 border-white">
                <NIcon><HourglassOutline /></NIcon>
              </div>
              <div class="text-center">
                <div class="text-[#dc2626] font-semibold text-sm">Chưa xác nhận</div>
                <div class="text-gray-400 text-xs mt-1">20:20:12 29/4/2026</div>
                <div class="text-gray-400 text-xs">NV00001 - admin</div>
              </div>
            </div>

            <!-- Step 2 -->
            <div class="relative z-10 flex flex-col items-center gap-3">
              <div class="w-14 h-14 rounded-full bg-white text-[#dc2626] flex items-center justify-center text-2xl shadow-sm border-2 border-[#dc2626]">
                <NIcon><FlagOutline /></NIcon>
              </div>
              <div class="text-center">
                <div class="text-[#dc2626] font-semibold text-sm">Đã hoàn thành</div>
                <div class="text-gray-400 text-xs mt-1">20:26:43 29/4/2026</div>
                <div class="text-gray-400 text-xs">NV00001 - admin</div>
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
          <div class="space-y-4 text-sm mt-6">
            <div class="flex justify-between items-center text-gray-600">
              <span>Tổng tiền hàng</span>
              <span class="font-medium text-gray-800">5.000.000 đ</span>
            </div>
            <div class="flex justify-between items-center text-gray-600">
              <span>Giảm giá</span>
              <span class="font-medium text-green-600">- 300.000 đ</span>
            </div>
            <div class="flex justify-between items-center text-gray-600">
              <span>Phí vận chuyển</span>
              <span class="font-medium text-gray-800">+ 0 đ</span>
            </div>
            <NDivider class="!my-4" />
            <div class="flex justify-between items-center">
              <span class="font-bold text-[#dc2626] text-base uppercase">Tổng tiền</span>
              <span class="font-bold text-[#dc2626] text-lg">4.700.000 đ</span>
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
          <div class="space-y-6 text-[13px] mt-6">
            <div class="flex justify-between items-center">
              <span class="text-gray-500">Tên khách hàng</span>
              <span class="font-semibold text-gray-800">Khách lẻ</span>
            </div>
            <div class="flex justify-between items-center">
              <span class="text-gray-500">Số điện thoại</span>
              <span class="font-medium text-gray-800">0000000000</span>
            </div>
            <div class="flex justify-between items-center">
              <span class="text-gray-500">Email</span>
              <span class="text-gray-400">—</span>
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
          <div class="space-y-6 text-[13px] mt-6">
            <div class="flex justify-between items-center">
              <span class="text-gray-500">Địa chỉ</span>
              <span class="font-medium text-gray-800">Tại quầy</span>
            </div>
            <div class="flex justify-between items-center">
              <span class="text-gray-500">Loại đơn</span>
              <span class="font-medium text-gray-800">Tại quầy</span>
            </div>
            <div class="flex justify-between items-center">
              <span class="text-gray-500">Ghi chú</span>
              <span class="text-gray-400">—</span>
            </div>
          </div>
        </NCard>
      </NGridItem>

      <NGridItem :span="8">
         <NCard class="shadow-sm border-none rounded-xl mb-4 h-[calc(100%-80px)]">
           <div class="flex items-center gap-2 mb-4">
            <icon-park-outline-history class="text-gray-500 text-lg" />
            <h3 class="font-semibold text-gray-700 text-sm m-0">Lịch sử thanh toán</h3>
          </div>
          <div class="mt-4">
            <div class="flex justify-between items-start">
              <span class="text-gray-700 text-sm font-medium">Chuyển khoản</span>
              <div class="text-right">
                <div class="text-[#dc2626] font-bold text-sm">4.700.000 đ</div>
                <div class="text-gray-400 text-xs mt-1">20:26:43 29/4/2026 • NV00001 - admin</div>
              </div>
            </div>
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
        <h3 class="font-semibold text-gray-700 text-sm m-0">Danh sách sản phẩm (1)</h3>
      </div>
      
      <NDataTable
        :columns="productColumns"
        :data="mockProducts"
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
