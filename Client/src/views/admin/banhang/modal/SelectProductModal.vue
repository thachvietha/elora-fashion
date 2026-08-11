<script setup lang="ts">
import { ref, watch, h, onMounted } from 'vue'
import { getSanPhamChonGioHang } from '@/service/api/admin/banhang'
import { getAllMauSacCombobox, getAllKichCoCombobox } from '@/service/api/admin/hoadon'
import { getMaxGiaBan } from '@/service/api/admin/sanpham'
import type { SanPhamChonGioHangResponse } from '@/service/api/admin/banhang'
import type { DataCombobox } from '@/typings/api/api.common'
import { 
  useMessage, NButton, NForm, NGrid, NFormItemGi, 
  NInput, NSelect, NSlider, NTooltip, NIcon, NPagination
} from 'naive-ui'
import { FilterOutline } from '@vicons/ionicons5'

const props = defineProps<{
  show: boolean
}>()

const emit = defineEmits<{
  'update:show': [value: boolean]
  'selected': [product: SanPhamChonGioHangResponse]
}>()

const message = useMessage()
const loading = ref(false)
const products = ref<SanPhamChonGioHangResponse[]>([])

const filterParams = ref({
  tenOrMa: '',
  mauSacId: null as string | null,
  kichCoId: null as string | null,
  donGiaRange: [0, 10000000] as [number, number],
})
const mauSacOptions = ref<DataCombobox>([])
const kichCoOptions = ref<DataCombobox>([])
const maxDonGia = ref(10000000)
const isFirstLoad = ref(true)

const sanPhamPage = ref(1)
const sanPhamSize = ref(5)
const sanPhamTotalItems = ref(0)

const columns = [
  {
    title: 'STT',
    key: 'orderNumber',
    width: 60,
    align: 'center'
  },
  {
    title: 'Mã SPCT',
    key: 'maSanPhamChiTiet',
    align: 'center'
  },
  {
    title: 'Ảnh SP',
    key: 'duongDanAnh',
    align: 'center',
    render(row: any) {
      const imgNode = row.duongDanAnh 
        ? h('img', { src: row.duongDanAnh, class: 'w-10 h-10 object-cover rounded' })
        : h('div', { class: 'w-10 h-10 bg-gray-200 rounded' });

      if (row.giaTriGiamGia) {
        const badgeNode = h('div', {
          class: 'absolute -top-2 -right-2 bg-red-500 text-white text-[10px] font-bold px-1 rounded',
          style: 'line-height: 1.2; z-index: 1;'
        }, `-${row.giaTriGiamGia}%`);
        
        return h('div', { class: 'relative inline-block w-10 h-10' }, [imgNode, badgeNode]);
      }
      return h('div', { class: 'relative inline-block w-10 h-10' }, [imgNode]);
    }
  },
  {
    title: 'Tên sản phẩm',
    key: 'tenSanPham',
    align: 'center'
  },
  {
    title: 'Màu sắc',
    key: 'tenMauSac',
    align: 'center'
  },
  {
    title: 'Kích cỡ',
    key: 'tenKichCo',
    align: 'center'
  },
  {
    title: 'Số lượng tồn ',
    key: 'soLuong',
    align: 'center'
  },
  {
    title: 'Đơn giá',
    key: 'giaBan',
    align: 'center',
    render(row: any) {
      const formatPrice = (price: number) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(price);
      
      if (row.giaBanSauGiam !== null && row.giaBanSauGiam !== undefined) {
        return h('div', { class: 'flex items-center justify-center gap-2' }, [
          h('span', { class: 'text-gray-400 line-through text-xs' }, formatPrice(row.giaBan)),
          h('span', { class: 'text-red-500 font-medium' }, formatPrice(row.giaBanSauGiam))
        ]);
      }
      
      return formatPrice(row.giaBan || 0)
    }
  },
  {
    title: 'Thao tác',
    key: 'actions',
    align: 'center',
    render(row: SanPhamChonGioHangResponse) {
      return h(NButton, {
        size: 'small',
        style: 'background-color: #A88148; border: none; color: white; border-radius: 4px; padding: 0 12px;',
        onClick: () => handleSelect(row)
      }, { default: () => 'Chọn' })
    }
  }
]

const handleResetFilter = () => {
  filterParams.value.tenOrMa = ''
  filterParams.value.mauSacId = null
  filterParams.value.kichCoId = null
  filterParams.value.donGiaRange = [0, maxDonGia.value]
}

const fetchOptions = async () => {
  try {
    const [res1, res2, max] = await Promise.all([
      getAllMauSacCombobox(),
      getAllKichCoCombobox(),
      getMaxGiaBan()
    ])
    mauSacOptions.value = res1
    kichCoOptions.value = res2
    if (max > 0) {
      maxDonGia.value = max
      if (isFirstLoad.value) {
        isProgrammatic = true
        filterParams.value.donGiaRange = [0, max]
        setTimeout(() => { isProgrammatic = false }, 100)
      }
    }
  } catch (error) {
    console.error('Lỗi khi tải combobox:', error)
  }
}

async function fetchData() {
  try {
    loading.value = true
    const res = await getSanPhamChonGioHang({
      page: sanPhamPage.value,
      size: sanPhamSize.value,
      tenOrMa: filterParams.value.tenOrMa.trim() || undefined,
      mauSacId: filterParams.value.mauSacId || undefined,
      kichCoId: filterParams.value.kichCoId || undefined,
      donGiaFrom: filterParams.value.donGiaRange[0] > 0 ? filterParams.value.donGiaRange[0] : undefined,
      donGiaTo: filterParams.value.donGiaRange[1] < maxDonGia.value ? filterParams.value.donGiaRange[1] : undefined,
    })
    products.value = res.items
    sanPhamTotalItems.value = res.totalItems
    isFirstLoad.value = false
  } catch (error: any) {
    message.error(error.message || 'Lỗi khi tải danh sách sản phẩm')
  } finally {
    loading.value = false
  }
}

function handlePageChange(page: number) {
  sanPhamPage.value = page
  fetchData()
}

function handlePageSizeChange(size: number) {
  sanPhamSize.value = size
  sanPhamPage.value = 1
  fetchData()
}

function handleSelect(product: SanPhamChonGioHangResponse) {
  emit('selected', product)
  closeModal()
}

function closeModal() {
  emit('update:show', false)
}

let timeout: any = null
let isProgrammatic = false

watch(
  () => [filterParams.value.tenOrMa, filterParams.value.mauSacId, filterParams.value.kichCoId, filterParams.value.donGiaRange],
  () => {
    if (isProgrammatic) return
    sanPhamPage.value = 1
    clearTimeout(timeout)
    timeout = setTimeout(() => {
      fetchData()
    }, 500)
  },
  { deep: true }
)

watch(
  () => props.show,
  (newVal) => {
    if (newVal) {
      isProgrammatic = true
      isFirstLoad.value = true
      sanPhamPage.value = 1
      filterParams.value.tenOrMa = ''
      filterParams.value.mauSacId = null
      filterParams.value.kichCoId = null
      filterParams.value.donGiaRange = [0, maxDonGia.value]
      
      fetchData()
      setTimeout(() => { isProgrammatic = false }, 100)
    }
  }
)

onMounted(() => {
  fetchOptions()
})
</script>

<template>
  <n-modal
    :show="show"
    @update:show="$emit('update:show', $event)"
    preset="card"
    title="Chọn sản phẩm"
    class="w-full max-w-5xl"
    size="huge"
    :bordered="false"
  >
    <div class="flex flex-col gap-4">
      <div class="bg-gray-50 p-4 rounded-lg mb-2 border border-gray-100 shadow-sm">
        <NForm :model="filterParams" label-placement="top" :show-feedback="false">
          <NGrid :cols="24" :x-gap="16" :y-gap="16">
            <NFormItemGi :span="6" label="Tên hoặc mã sản phẩm">
              <NInput v-model:value="filterParams.tenOrMa" placeholder="Nhập tên hoặc mã sản phẩm" clearable />
            </NFormItemGi>
            <NFormItemGi :span="5" label="Màu sắc">
              <NSelect v-model:value="filterParams.mauSacId" :options="mauSacOptions" placeholder="Chọn màu sắc" clearable />
            </NFormItemGi>
            <NFormItemGi :span="5" label="Kích cỡ">
              <NSelect v-model:value="filterParams.kichCoId" :options="kichCoOptions" placeholder="Chọn kích cỡ" clearable />
            </NFormItemGi>
            <NFormItemGi :span="6" :label="`Đơn giá: ${new Intl.NumberFormat('vi-VN').format(filterParams.donGiaRange[0])}đ — ${new Intl.NumberFormat('vi-VN').format(filterParams.donGiaRange[1])}đ`">
              <NSlider
                v-model:value="filterParams.donGiaRange"
                range
                :min="0"
                :max="maxDonGia"
                :step="1000"
                :format-tooltip="(v: number) => new Intl.NumberFormat('vi-VN').format(v) + 'đ'"
                :style="`--n-fill-color: #A88148; --n-handle-color: #A88148; --n-indicator-color: #A88148; --n-indicator-text-color: #ffffff;`"
              />
            </NFormItemGi>
            <NFormItemGi :span="2" label=" ">
              <div style="display: flex; justify-content: flex-end; width: 100%;">
                <NTooltip trigger="hover" style="--n-color: #A88148; background-color: #A88148; color: white;">
                  <template #trigger>
                    <NButton
                      color="#A88148"
                      style="padding: 0 14px; border-radius: 4px; width: 100%; height: 34px;"
                      @click="handleResetFilter">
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
      </div>

      <n-data-table
        :columns="columns"
        :data="products"
        :loading="loading"
        :bordered="true"
        size="small"
        class="product-table mb-4"
      />

      <div class="flex items-center justify-between w-full pb-4">
        <!-- Trái: tổng số -->
        <span class="text-sm text-gray-500">Tổng {{ sanPhamTotalItems }} sản phẩm</span>

        <!-- Giữa: số trang -->
        <NPagination
          v-model:page="sanPhamPage"
          :page-count="Math.ceil(sanPhamTotalItems / sanPhamSize)"
          :page-size="sanPhamSize"
          :page-slot="7"
          :show-size-picker="false"
          @update:page="handlePageChange"
        />

        <!-- Phải: chọn số phần tử / trang -->
        <NSelect
          v-model:value="sanPhamSize"
          :options="[
            { label: '5 / trang', value: 5 },
            { label: '10 / trang', value: 10 },
            { label: '20 / trang', value: 20 },
            { label: '30 / trang', value: 30 }
          ]"
          size="small"
          style="width: 120px;"
          @update:value="handlePageSizeChange"
        />
      </div>
    </div>
  </n-modal>
</template>

