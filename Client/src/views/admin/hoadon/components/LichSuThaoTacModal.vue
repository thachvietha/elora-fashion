<script setup lang="tsx">
import { ref, watch } from 'vue'
import {
  NModal,
  NForm,
  NFormItemGi,
  NInput,
  NPagination,
  NSelect,
  NSpace,
  NTooltip,
  NGrid,
  NButton,
  NDataTable,
} from 'naive-ui'
import { getLichSuHoaDon } from '@/service/api/admin/hoadon'
import type { 
  LichSuThacTacToanHoaDonResponse,
  SearchLichSuHoaDonRequest
} from '@/service/api/admin/hoadon'

const props = defineProps<{
  hoaDonId: string
}>()

const PRIMARY = '#A88148'

const showModal = ref(false)
const lichSuLoading = ref(false)
const lichSuData = ref<LichSuThacTacToanHoaDonResponse[]>([])
const lichSuTotalItems = ref(0)

const lichSuParams = ref<SearchLichSuHoaDonRequest>({
  page: 1,
  size: 5,
  maOrTen: '',
  hanhDong: ''
})

const formatStepTime = (val: string | undefined): string => {
  if (!val) return ''
  const d = new Date(val)
  if (isNaN(d.getTime())) return ''

  // Lấy chuỗi giờ dạng HH:mm:ss
  const timeStr = d.toLocaleTimeString('vi-VN', { 
    hour: '2-digit', 
    minute: '2-digit', 
    second: '2-digit', 
    hour12: false // Đảm bảo hiển thị dạng 24h (HH) thay vì SA/CH
  })

  // Lấy chuỗi ngày dạng dd/MM/yyyy
  const dateStr = d.toLocaleDateString('vi-VN', { 
    day: '2-digit', 
    month: '2-digit', 
    year: 'numeric' 
  })

  return `${timeStr} ${dateStr}`
}
const fetchLichSu = async () => {
  if (!props.hoaDonId) return
  lichSuLoading.value = true
  try {
    const res = await getLichSuHoaDon(
      {
        page: lichSuParams.value.page,
        size: lichSuParams.value.size,
        maOrTen: lichSuParams.value.maOrTen?.trim() || undefined,
        hanhDong: lichSuParams.value.hanhDong?.trim() || undefined
      },
      props.hoaDonId
    )
    lichSuData.value = res.items
    lichSuTotalItems.value = res.totalItems
  } catch (error) {
    console.error('Lỗi tải lịch sử thao tác:', error)
  } finally {
    lichSuLoading.value = false
  }
}

// Watch params to auto filter
let timeout: any = null
watch(
  () => [lichSuParams.value.maOrTen, lichSuParams.value.hanhDong, lichSuParams.value.page, lichSuParams.value.size],
  (newValues, oldValues) => {
    // Nếu filter text đổi -> reset page về 1
    if (newValues[0] !== oldValues[0] || newValues[1] !== oldValues[1]) {
      lichSuParams.value.page = 1
    }
    
    // Debounce search
    clearTimeout(timeout)
    timeout = setTimeout(() => {
      fetchLichSu()
    }, 500)
  },
  { deep: true }
)

const handleResetLichSu = () => {
  lichSuParams.value.maOrTen = ''
  lichSuParams.value.hanhDong = ''
  lichSuParams.value.page = 1
}

const openModal = () => {
  handleResetLichSu()
  fetchLichSu()
  showModal.value = true
}

defineExpose({
  openModal
})

const lichSuColumns = [
  { title: 'STT', key: 'stt', width: 60, align: 'center', render: (row: any) => row.orderNumber },
  { title: 'Người thao tác', key: 'nguoiTao', width: 150 },
  { title: 'Hành động', key: 'hanhDong', width: 150, render: (row: any) => <span class="font-medium" style={{ color: PRIMARY }}>{row.hanhDong}</span> },
    { title: 'Ghi chú', key: 'ghiChu', render: (row: any) =>   row.ghiChu},
  { title: 'Thời gian', key: 'thoiGianHanhDong', width: 160, align: 'center', render: (row: any) => <span class="text-gray-500">{formatStepTime(row.thoiGianHanhDong as string)}</span> }
]
</script>

<template>
  <NModal v-model:show="showModal" class="custom-card" preset="card" title="Lịch sử thao tác đơn hàng" style="width: 800px" :bordered="false" size="huge">
    <NSpace vertical size="large">
      <!-- Bộ lọc -->
      <NForm :model="lichSuParams" label-placement="top" :show-feedback="false">
        <NGrid :cols="24" :x-gap="11" :y-gap="12">
          <NFormItemGi :span="11" label="Tên người thao tác" path="maOrTen">
            <NInput v-model:value="lichSuParams.maOrTen" placeholder="Nhập tên người thao tác" clearable />
          </NFormItemGi>
          <NFormItemGi :span="11" label="Hành động" path="hanhDong">
            <NInput v-model:value="lichSuParams.hanhDong" placeholder="Nhập hành động" clearable />
          </NFormItemGi>
          <NFormItemGi :span="2" label=" ">
            <div style="display: flex; justify-content: flex-end; width: 100%;">
              <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
                <template #trigger>
                  <NButton
                    color="#A88148"
                    style="padding: 0 14px; border-radius: 4px; width: 100%; height: 34px;"
                    @click="handleResetLichSu">
                    <template #icon>
                      <icon-park-outline-refresh style="color: white;" />
                    </template>
                  </NButton>
                </template>
                <span>Làm mới bộ lọc</span>
              </NTooltip>
            </div>
          </NFormItemGi>
        </NGrid>
      </NForm>

      <!-- Bảng dữ liệu -->
      <NDataTable 
        :columns="lichSuColumns" 
        :data="lichSuData" 
        :loading="lichSuLoading" 
        bordered 
        striped 
        size="small" 
        :max-height="400"
      />

      <div class="flex items-center justify-between w-full mt-2">
        <!-- Trái: tổng số -->
        <span class="text-sm text-gray-500">Tổng {{ lichSuTotalItems }} mục</span>

        <!-- Giữa: số trang -->
        <NPagination
          v-model:page="lichSuParams.page"
          :page-count="Math.ceil(lichSuTotalItems / (lichSuParams.size || 5))"
          :page-size="lichSuParams.size"
          :page-slot="7"
          :show-size-picker="false"
        />

        <!-- Phải: chọn số phần tử / trang -->
        <NSelect
          v-model:value="lichSuParams.size"
          :options="[
            { label: '5 / trang', value: 5 },
            { label: '10 / trang', value: 10 },
            { label: '20 / trang', value: 20 },
          ]"
          size="small"
          style="width: 120px;"
        />
      </div>
    </NSpace>
  </NModal>
</template>

<style scoped>
:deep(.n-data-table-th) {
  @apply bg-gray-50 font-semibold text-gray-600 text-[13px] py-3;
}
:deep(.n-data-table-td) {
  @apply py-4 text-[13px] text-gray-600;
}
</style>
