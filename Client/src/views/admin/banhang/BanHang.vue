<script setup lang="ts">
import { ref, onMounted, computed, watch, h, resolveComponent } from 'vue'
import { useMessage, useDialog, NButton, NIcon, NSelect, NPagination, NInputNumber, NDataTable, NImage, NText, NTooltip, NScrollbar } from 'naive-ui'
import {
  getAllHoaDonCho, taoHoaDonCho, xoaHoaDonCho,
  getSanPhamGioHang, themSanPhamGioHang,
  tangGiamSoLuongSanPhamGioHang, xoaSanPhamGioHang,
  defaultKhachHangLai, chonKhachHang, getGoiYPgg, getAllPTTT
} from '@/service/api/admin/banhang'
import type { DanhSachHoaDonChoResponse, DanhSachSanPhamGioHangResponse, PhieuGiamGiaBanHangResponse, PhuongThucThanhToanResponse } from '@/service/api/admin/banhang'
import SelectCustomerModal from './modal/SelectCustomerModal.vue'
import AddCustomerModal from './modal/AddCustomerModal.vue'
import SelectProductModal from './modal/SelectProductModal.vue'
import { tinhPhiVanChuyen } from '@/service/api/admin/phivanchuyen'
import { DeleteOutlined, MinusOutlined, PlusOutlined } from '@vicons/antd'

const message = useMessage()
const dialog = useDialog()

const PRIMARY = '#A88148'
const fmt = (v: number) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(v || 0)

const isDelivery = ref(false)
const hoaDonChoList = ref<DanhSachHoaDonChoResponse[]>([])
const loading = ref(false)
const activeHoaDonId = ref<string | null>(null)
const showAddCustomer = ref(false)
const showSelectCustomer = ref(false)
const showSelectProduct = ref(false)

const gioHangList = ref<DanhSachSanPhamGioHangResponse[]>([])

const ptttList = ref<PhuongThucThanhToanResponse[]>([])
const recipientInfo = ref<{
  hoVaTenKhachHang?: string;
  soDienThoaiKhachHang?: string;
  diaChiKhachHang?: string;
  emailKhachHang?: string;
} | null>(null)

// Phân trang giỏ hàng
const gioHangPage = ref(1)
const gioHangSize = ref(5)
const gioHangTotal = ref(0)

// Checkbox multi-delete
const selectedIds = ref<string[]>([])

// Cột N-Data-Table
const columns = computed(() => [
  {
    type: 'selection',
    disabled(row: DanhSachSanPhamGioHangResponse) {
      return false
    }
  },
  {
    title: 'STT',
    key: 'stt',
    align: 'center',
    render: (_: any, index: number) => {
      return (gioHangPage.value - 1) * gioHangSize.value + index + 1
    }
  },
  {
    title: 'Ảnh',
    key: 'anh',
    align: 'center',
    render: (row: DanhSachSanPhamGioHangResponse) => {
      return h(NImage, { src: row.duongDanAnh, width: 36, height: 36, objectFit: 'cover', class: 'rounded' })
    }
  },
  {
    title: 'Sản phẩm',
    key: 'sanPham',
    render: (row: DanhSachSanPhamGioHangResponse) => {
      return h('div', { class: 'text-left' }, [
        h('div', { class: 'font-bold text-gray-700' }, row.tenSanPham),
        h('div', { class: 'text-xs text-gray-400' }, `${row.tenMauSac} - ${row.tenKichCo}`)
      ])
    }
  },
  {
    title: 'Số lượng',
    key: 'soLuong',
    align: 'center',
    render: (row: DanhSachSanPhamGioHangResponse) => {
      return h('div', { class: 'flex items-center justify-center gap-1' }, [
        h(NButton, { 
          size: 'tiny', 
          circle: true, 
          tertiary: true, 
          disabled: row.soLuong <= 1, 
          onClick: () => handleTangGiam(row, false) 
        }, { icon: () => h(NIcon, null, { default: () => h(MinusOutlined) }) }),
        h(NInputNumber, {
          value: getEditVal(row),
          min: 1,
          showButton: false,
          size: 'small',
          style: { width: '56px', textAlign: 'center' },
          'onUpdate:value': (v: number | null) => onInputSoLuong(row, v),
          onBlur: () => handleEditSoLuong(row, getEditVal(row))
        }),
        h(NButton, { 
          size: 'tiny', 
          circle: true, 
          tertiary: true, 
          onClick: () => handleTangGiam(row, true) 
        }, { icon: () => h(NIcon, null, { default: () => h(PlusOutlined) }) })
      ])
    }
  },
  {
    title: 'Đơn giá',
    key: 'donGia',
    align: 'center',
    render: (row: DanhSachSanPhamGioHangResponse) => fmt(row.donGia)
  },
  {
    title: 'Thành tiền',
    key: 'thanhTien',
    align: 'center',
    render: (row: DanhSachSanPhamGioHangResponse) => h(NText, { style: `color:${PRIMARY}; font-weight:bold;` }, { default: () => fmt(row.thanhTien) })
  },
  {
    title: 'Thao tác',
    key: 'actions',
    align: 'center',
    render: (row: DanhSachSanPhamGioHangResponse) => {
      return h(NTooltip, { trigger: 'hover' }, {
        trigger: () => h(NButton, { text: true, type: 'error', size: 'small', onClick: () => handleXoaMotSanPham(row) }, { default: () => h(resolveComponent('icon-park-outline-delete'), { style: { fontSize: '18px' } }) }),
        default: () => 'Xóa sản phẩm'
      })
    }
  }
])

const phieuGiamGiaData = ref<PhieuGiamGiaBanHangResponse | null>(null)

async function fetchGoiYPgg(id: string) {
  try {
    const res = await getGoiYPgg(id)
    phieuGiamGiaData.value = res.data
  } catch (error: any) {
    console.error(error)
  }
}

// Tổng tiền
const activeHoaDon = computed(() => hoaDonChoList.value.find(hd => hd.id === activeHoaDonId.value) || null)

const tongTienHang = computed(() => {
  return activeHoaDon.value?.tongTienTruocGiam || 0
})

const tienGiam = computed(() => {
  const pgg = phieuGiamGiaData.value?.phieuGiamGiaThichHopResponse
  if (!pgg) return 0
  if (pgg.loaiGiamGia === 'PHAN_TRAM') {
    let giam = (tongTienHang.value * pgg.giaTriGiam) / 100
    if (pgg.giamToiDa && giam > pgg.giamToiDa) giam = pgg.giamToiDa
    return giam
  } else {
    return pgg.giaTriGiam
  }
})

const phiVanChuyen = ref<number | null>(null)
const tongThanhToan = computed(() => {
  const sum = tongTienHang.value - tienGiam.value
  return sum > 0 ? sum : 0
})

watch(activeHoaDonId, async (newId) => {
  selectedIds.value = []
  gioHangPage.value = 1
  if (newId) await fetchGioHang(newId)
  else gioHangList.value = []
})

async function fetchGioHang(id: string) {
  try {
    const res = await getSanPhamGioHang(id, { page: gioHangPage.value, size: gioHangSize.value })
    gioHangList.value = res.items
    gioHangTotal.value = res.totalItems
    editingSoLuong.value = {}
    await fetchGoiYPgg(id)
    await fetchHoaDonCho()
  } catch (error: any) {
    message.error(error.message || 'Lỗi khi tải giỏ hàng')
  }
}

// Tăng / giảm số lượng
async function handleTangGiam(item: DanhSachSanPhamGioHangResponse, addOrSub: boolean) {
  if (!addOrSub && item.soLuong <= 1) return
  if (addOrSub && item.soLuong >= item.soLuongKho) {
    message.warning(`Chỉ còn ${item.soLuongKho} sản phẩm trong kho`)
    return
  }
  try {
    const res = await tangGiamSoLuongSanPhamGioHang(
      { soLuong: 1, isManualEdit: false, addOrSub },
      item.id
    )
    item.soLuongKho = res.soLuongKho
    await fetchGioHang(activeHoaDonId.value!)
  } catch (error: any) {
    message.error(error.message || 'Lỗi khi cập nhật số lượng')
  }
}

// Map lưu giá trị đang edit tạm theo item.id
const editingSoLuong = ref<Record<string, number>>({})

function getEditVal(item: DanhSachSanPhamGioHangResponse): number {
  return editingSoLuong.value[item.id] ?? item.soLuong
}

function onInputSoLuong(item: DanhSachSanPhamGioHangResponse, v: number | null) {
  if (v === null) return
  editingSoLuong.value[item.id] = v
}

async function handleEditSoLuong(item: DanhSachSanPhamGioHangResponse, newVal: number) {
  if (!newVal || newVal < 1) {
    editingSoLuong.value[item.id] = item.soLuong
    return
  }
  if (newVal === item.soLuong) return
  if (newVal > item.soLuongKho) {
    message.warning(`Chỉ còn ${item.soLuongKho} sản phẩm trong kho`)
    // Revert về giá trị cũ
    editingSoLuong.value[item.id] = item.soLuong
    return
  }
  try {
    const res = await tangGiamSoLuongSanPhamGioHang(
      { soLuong: newVal, isManualEdit: true, addOrSub: true },
      item.id
    )
    item.soLuongKho = res.soLuongKho
    delete editingSoLuong.value[item.id]
    await fetchGioHang(activeHoaDonId.value!)
  } catch (error: any) {
    message.error(error.message || 'Lỗi khi cập nhật số lượng')
    editingSoLuong.value[item.id] = item.soLuong
  }
}

// Xóa 1 sản phẩm
function handleXoaMotSanPham(item: DanhSachSanPhamGioHangResponse) {
  dialog.warning({
    title: 'Xác nhận xóa',
    content: `Xóa "${item.tenSanPham}" khỏi giỏ hàng?`,
    positiveText: 'Xóa',
    negativeText: 'Hủy',
    onPositiveClick: async () => {
      try {
        await xoaSanPhamGioHang([item.id])
        message.success('Đã xóa sản phẩm')
        selectedIds.value = selectedIds.value.filter(i => i !== item.id)
        await fetchGioHang(activeHoaDonId.value!)
      } catch (error: any) {
        message.error(error.message || 'Lỗi khi xóa sản phẩm')
      }
    }
  })
}

// Xóa nhiều sản phẩm
function handleXoaNhieu() {
  if (selectedIds.value.length === 0) return
  dialog.warning({
    title: 'Xác nhận xóa',
    content: `Xóa ${selectedIds.value.length} sản phẩm đã chọn?`,
    positiveText: 'Xóa',
    negativeText: 'Hủy',
    onPositiveClick: async () => {
      try {
        await xoaSanPhamGioHang(selectedIds.value)
        message.success(`Đã xóa ${selectedIds.value.length} sản phẩm`)
        selectedIds.value = []
        await fetchGioHang(activeHoaDonId.value!)
      } catch (error: any) {
        message.error(error.message || 'Lỗi khi xóa sản phẩm')
      }
    }
  })
}

const customerName = ref('Khách vãng lai')
const customerPhone = ref('Không rõ')
const customerId = ref<string | null>(null)

function handleCustomerCreated(customer: any) {
  customerName.value = customer.tenKhachHang
  customerPhone.value = customer.soDienThoai
  customerId.value = customer.id
}

async function handleProductSelected(product: any) {
  if (!activeHoaDonId.value) {
    message.warning('Vui lòng chọn hoặc tạo hóa đơn trước')
    return
  }
  try {
    await themSanPhamGioHang({ sanPhamChiTietId: product.id, soLuong: 1 }, activeHoaDonId.value)
    message.success(`Đã thêm sản phẩm: ${product.tenSanPham}`)
    await fetchGioHang(activeHoaDonId.value)
  } catch (error: any) {
    message.error(error.message || 'Lỗi khi thêm sản phẩm vào giỏ hàng')
  }
}

async function calculateShippingFee(addressString: string) {
  try {
    const parts = addressString.split(',').map(s => s.trim());
    let province = '';
    let district = '';
    let address = '';
    if (parts.length >= 3) {
      province = parts[parts.length - 1];
      district = parts[parts.length - 2];
      address = parts.slice(0, parts.length - 2).join(', ');
    } else if (parts.length === 2) {
      province = parts[1];
      district = parts[0];
      address = parts[0];
    } else {
      province = addressString;
      district = addressString;
      address = addressString;
    }
    
    const feeRes = await tinhPhiVanChuyen({ province, district, address });
    if (feeRes.data && feeRes.data.fee) {
      phiVanChuyen.value = feeRes.data.fee.fee;
    }
  } catch (e: any) {
    message.warning('Không thể tự động tính phí vận chuyển: ' + e.message);
    phiVanChuyen.value = 0;
  }
}

async function handleCustomerSelected(customer: any) {
  if (!activeHoaDonId.value) {
    message.warning('Vui lòng chọn hoặc tạo hóa đơn trước')
    return
  }
  try {
    const res = await chonKhachHang(activeHoaDonId.value, { khachHangId: customer.id, loaiHoaDon: isDelivery.value ? 'GIAO_HANG' : 'TAI_QUAY' })
    if (res.data) {
      recipientInfo.value = res.data
      if (isDelivery.value && res.data.diaChiKhachHang) {
        calculateShippingFee(res.data.diaChiKhachHang);
      }
    }
    customerName.value = customer.hoVaTen
    customerPhone.value = customer.soDienThoai
    customerId.value = customer.id
    message.success('Đã chọn khách hàng thành công')
  } catch (error: any) {
    message.error(error.message || 'Lỗi khi chọn khách hàng')
  }
}

async function handleGuestCustomer() {
  if (!activeHoaDonId.value) {
    message.warning('Vui lòng chọn hoặc tạo hóa đơn trước')
    return
  }
  try {
    await defaultKhachHangLai(activeHoaDonId.value)
    customerName.value = 'Khách vãng lai'
    customerPhone.value = 'Không rõ'
    customerId.value = null
    message.success('Đã chọn khách vãng lai')
  } catch (error: any) {
    message.error(error.message || 'Lỗi khi chọn khách vãng lai')
  }
}

watch(isDelivery, async (val) => {
  if (activeHoaDonId.value && customerId.value) {
     try {
       const res = await chonKhachHang(activeHoaDonId.value, { khachHangId: customerId.value, loaiHoaDon: val ? 'GIAO_HANG' : 'TAI_QUAY' })
       if (res.data) {
         recipientInfo.value = res.data
         if (val && res.data.diaChiKhachHang) {
           calculateShippingFee(res.data.diaChiKhachHang);
         }
       }
     } catch (e: any) {
       message.error(e.message || 'Lỗi cập nhật loại hóa đơn')
     }
  }
})

async function fetchHoaDonCho() {
  try {
    loading.value = true
    const res = await getAllHoaDonCho()
    hoaDonChoList.value = res
    if (res.length > 0 && !activeHoaDonId.value) {
      activeHoaDonId.value = res[0].id
    } else if (res.length === 0) {
      activeHoaDonId.value = null
    }
  } catch (error: any) {
    message.error(error.message || 'Lỗi khi tải danh sách hóa đơn chờ')
  } finally {
    loading.value = false
  }
}

async function handleTaoHoaDonMoi() {
  try {
    loading.value = true
    await taoHoaDonCho()
    message.success('Tạo hóa đơn mới thành công')
    await fetchHoaDonCho()
  } catch (error: any) {
    message.error(error.message || 'Lỗi khi tạo hóa đơn mới')
  } finally {
    loading.value = false
  }
}

function selectHoaDon(id: string) {
  activeHoaDonId.value = id
}

function handleXoaHoaDon(hd: DanhSachHoaDonChoResponse) {
  dialog.warning({
    title: 'Xác nhận xóa',
    content: `Bạn có chắc chắn muốn xóa hóa đơn chờ ${hd.maHoaDon}?`,
    positiveText: 'Xóa',
    negativeText: 'Hủy',
    onPositiveClick: async () => {
      try {
        loading.value = true
        await xoaHoaDonCho(hd.id)
        message.success(`Đã xóa hóa đơn ${hd.maHoaDon}`)
        if (activeHoaDonId.value === hd.id) activeHoaDonId.value = null
        await fetchHoaDonCho()
      } catch (error: any) {
        message.error(error.message || 'Lỗi khi xóa hóa đơn')
      } finally {
        loading.value = false
      }
    }
  })
}

async function fetchPTTT() {
  try {
    const res = await getAllPTTT()
    ptttList.value = res.data || []
  } catch (error: any) {
    message.error(error.message || 'Lỗi khi tải phương thức thanh toán')
  }
}

onMounted(() => {
  fetchHoaDonCho()
  fetchPTTT()
})
</script>

<template>
  <div>
    <AddCustomerModal v-model:show="showAddCustomer" @created="handleCustomerCreated" />
    <SelectCustomerModal v-model:show="showSelectCustomer" @selected="handleCustomerSelected" />
    <SelectProductModal v-model:show="showSelectProduct" @selected="handleProductSelected" />
    <div class="p-4 bg-gray-50/50 min-h-screen">
      <div class="mb-4">
        <h1 class="text-2xl font-bold text-black">Bán hàng tại quầy</h1>
      </div>
    <div class="flex flex-col lg:flex-row gap-4">
      <!-- Cột Trái (70%) -->
      <div class="w-full lg:w-[70%]">
        <n-space vertical size="large">
          <!-- Hóa đơn chờ -->
          <n-card size="small" :segmented="{ content: true, footer: 'soft' }">
            <template #header>
              <n-text class="font-bold text-lg text-black">Hóa đơn chờ</n-text>
            </template>
            <template #header-extra>
              <n-tooltip trigger="hover">
                <template #trigger>
                  <n-button
                    @click="handleTaoHoaDonMoi"
                    :loading="loading"
                    style="background-color: #A88148; border: none; color: white; border-radius: 6px; padding: 0 12px; height: 36px;"
                  >
                    <template #icon>
                      <icon-park-outline-plus style="color: white; font-size: 16px;" />
                    </template>
                  </n-button>
                </template>
                Tạo hóa đơn mới
              </n-tooltip>
            </template>
            <!-- Danh sách hóa đơn chờ -->
            <div class="flex gap-4 overflow-x-auto pb-2 min-h-[90px]">
              <template v-if="hoaDonChoList.length > 0">
                <div
                  v-for="hd in hoaDonChoList"
                  :key="hd.id"
                  @click="selectHoaDon(hd.id)"
                  class="w-[200px] p-3 border rounded-md relative cursor-pointer transition-colors flex-shrink-0"
                  :style="activeHoaDonId === hd.id ? 'border-color: #A88148; background-color: #FDF9F1;' : 'border-color: #e5e7eb; background-color: #ffffff;'"
                >
                  <div class="flex justify-between items-center mb-2">
                    <span class="font-bold text-sm" :style="activeHoaDonId === hd.id ? 'color: #A88148;' : 'color: #374151;'">
                      {{ hd.maHoaDon }}
                    </span>
                    <n-button text type="error" size="tiny" @click.stop="handleXoaHoaDon(hd)">
                      <icon-park-outline-delete />
                    </n-button>
                  </div>
                  <n-tag type="warning" size="small" :bordered="false" class="mb-2">
                    Chờ xử lý
                  </n-tag>
                  <div class="text-xs text-gray-500">{{ hd.soLuongSanPham || 0 }} sản phẩm</div>
                </div>
              </template>
              <template v-else>
                <div class="text-gray-400 text-sm italic w-full text-center py-4">
                  Chưa có hóa đơn chờ nào
                </div>
              </template>
            </div>
          </n-card>

          <!-- Giỏ hàng -->
          <n-card size="small" :segmented="{ content: true, footer: 'soft' }" class="min-h-[500px]">
            <template #header>
              <n-text class="font-bold text-lg text-black">Giỏ hàng</n-text>
            </template>
            <template #header-extra>
              <n-space>
                <!-- Nút xóa nhiều — chỉ hiện khi có item được chọn -->
                <n-tooltip v-if="selectedIds.length > 0" trigger="hover">
                  <template #trigger>
                    <n-button
                      @click="handleXoaNhieu"
                      style="background-color: #fff; border: 1.5px solid #A88148; color: #A88148; border-radius: 6px; padding: 0 12px; height: 36px;"
                    >
                      <template #icon><NIcon><DeleteOutlined /></NIcon></template>
                    </n-button>
                  </template>
                  Xóa {{ selectedIds.length }} sản phẩm đã chọn
                </n-tooltip>
                <n-tooltip trigger="hover">
                  <template #trigger>
                    <n-button
                      @click="showSelectProduct = true"
                      style="background-color: #A88148; border: none; color: white; border-radius: 6px; padding: 0 12px; height: 36px;"
                    >
                      <template #icon><icon-park-outline-shopping-cart /></template>
                    </n-button>
                  </template>
                  Chọn sản phẩm
                </n-tooltip>
                <n-tooltip trigger="hover">
                  <template #trigger>
                    <n-button
                      style="background-color: #fff; border: 1.5px solid #A88148; color: #A88148; border-radius: 6px; padding: 0 12px; height: 36px;"
                    >
                      <template #icon><icon-park-outline-scan-code /></template>
                    </n-button>
                  </template>
                  Quét QR
                </n-tooltip>
              </n-space>
            </template>

            <div v-if="gioHangList.length === 0" class="flex-center h-[350px]">
              <n-empty description="Không có sản phẩm nào trong giỏ hàng" />
            </div>
            <div v-else>
              <n-data-table
                :columns="columns"
                :data="gioHangList"
                :row-key="row => row.id"
                v-model:checked-row-keys="selectedIds"
                :bordered="true"
                :single-line="false"
                striped
                size="small"
              />

              <!-- Phân trang 3 cột -->
              <div class="flex items-center justify-between w-full mt-3 px-1">
                <span class="text-sm text-gray-500">Tổng {{ gioHangTotal }} sản phẩm</span>
                <n-pagination
                  v-model:page="gioHangPage"
                  :page-count="Math.ceil(gioHangTotal / gioHangSize)"
                  :page-size="gioHangSize"
                  :page-slot="5"
                  :show-size-picker="false"
                  @update:page="fetchGioHang(activeHoaDonId!)"
                />
                <n-select
                  v-model:value="gioHangSize"
                  :options="[
                    { label: '5 / trang', value: 5 },
                    { label: '10 / trang', value: 10 },
                    { label: '20 / trang', value: 20 },
                  ]"
                  size="small"
                  style="width: 120px;"
                  @update:value="(s: number) => { gioHangSize = s; gioHangPage = 1; fetchGioHang(activeHoaDonId!) }"
                />
              </div>
            </div>
          </n-card>

          <!-- Thông tin người nhận (hiển thị khi Giao hàng) -->
          <n-card v-if="isDelivery" size="small" :segmented="{ content: true, footer: 'soft' }">
            <template #header>
              <div class="flex justify-between items-center w-full">
                <n-text class="font-bold text-lg text-black">Thông tin người nhận</n-text>
                <n-button text type="info" @click="showSelectCustomer = true">Chỉnh sửa</n-button>
              </div>
            </template>
            <div class="grid grid-cols-1 lg:grid-cols-3 gap-4 bg-gray-50/50 p-4 rounded-md border border-gray-100">
              <div class="flex items-start gap-2">
                <icon-park-outline-user class="text-black mt-1" />
                <div>
                  <span class="text-black text-sm">Họ tên:</span> 
                  <span class="font-medium ml-1 text-sm ">
                    {{ recipientInfo?.hoVaTenKhachHang || 'Chưa cập nhật' }}
                  </span>
                </div>
              </div>
              <div class="flex items-start gap-2">
                <icon-park-outline-phone-telephone class="text-black mt-1" />
                <div>
                  <span class="text-black text-sm">Điện thoại:</span> 
                  <span class="font-medium ml-1 text-sm ">
                    {{ recipientInfo?.soDienThoaiKhachHang || 'Chưa cập nhật' }}
                  </span>
                </div>
              </div>
              <div class="flex items-start gap-2">
                <icon-park-outline-mail class="text-black mt-1" />
                <div>
                  <span class="text-black text-sm">Email:</span> 
                  <span class="font-medium ml-1 text-sm ">
                    {{ recipientInfo?.emailKhachHang || 'Chưa cập nhật' }}
                  </span>
                </div>
              </div>
              <div class="flex items-start gap-2 col-span-1 lg:col-span-3">
                <icon-park-outline-local-two class="text-black mt-1" />
                <div>
                  <span class="text-black text-sm">Địa chỉ:</span> 
                  <div class="font-medium mt-1 text-sm ">
                    {{ recipientInfo?.diaChiKhachHang || 'Chưa có địa chỉ' }}
                  </div>
                </div>
              </div>
            </div>
          </n-card>

        </n-space>
      </div>

      <!-- Cột Phải (30%) -->
      <div class="w-full lg:w-[30%]">
        <n-space vertical size="large">
          <!-- Khách hàng -->
          <n-card size="small" :segmented="{ content: true, footer: 'soft' }">
            <template #header>
              <div class="flex justify-between items-center w-full">
                <n-text class="font-bold text-lg text-black">Khách hàng</n-text>
                <div class="flex gap-2">
                  <n-tooltip trigger="hover">
                    <template #trigger>
                      <n-button 
                        @click="handleGuestCustomer"
                        style="background-color: #fff; border: 1.5px solid #A88148; color: #A88148; border-radius: 6px; padding: 0 8px; height: 32px;"
                      >
                        <template #icon>
                          <icon-park-outline-user />
                        </template>
                      </n-button>
                    </template>
                    Khách vãng lai
                  </n-tooltip>
                  <n-tooltip trigger="hover">
                    <template #trigger>
                      <n-button 
                        @click="showSelectCustomer = true"
                        style="background-color: #fff; border: 1.5px solid #A88148; color: #A88148; border-radius: 6px; padding: 0 8px; height: 32px;"
                      >
                        <template #icon>
                          <icon-park-outline-search />
                        </template>
                      </n-button>
                    </template>
                    Chọn khách hàng
                  </n-tooltip>
                  <n-tooltip trigger="hover">
                    <template #trigger>
                      <n-button 
                        @click="showAddCustomer = true"
                        style="background-color: #A88148; border: none; color: white; border-radius: 6px; padding: 0 8px; height: 32px;"
                      >
                        <template #icon>
                          <icon-park-outline-plus />
                        </template>
                      </n-button>
                    </template>
                    Thêm khách hàng
                  </n-tooltip>
                </div>
              </div>
            </template>
            <n-space vertical>
              <div>
                <div class="text-xs text-gray-500 mb-1">Tên khách hàng</div>
                <n-input v-model:value="customerName" readonly placeholder="Nhập tên khách hàng" />
              </div>
              <div>
                <div class="text-xs text-gray-500 mb-1">Số điện thoại</div>
                <n-input v-model:value="customerPhone" readonly placeholder="Nhập số điện thoại" />
              </div>
            </n-space>
          </n-card>

          <!-- Gợi ý Phiếu giảm giá -->
          <div v-if="phieuGiamGiaData && (phieuGiamGiaData.phieuGiamGiaThichHopResponse || (phieuGiamGiaData.phieuGiamGiaGoiYResponseList && phieuGiamGiaData.phieuGiamGiaGoiYResponseList.length > 0))" class="flex flex-col gap-3">
            
            <!-- Phiếu giảm giá tốt nhất đang áp dụng -->
            <div v-if="phieuGiamGiaData.phieuGiamGiaThichHopResponse" class="border border-orange-300 bg-orange-50 rounded-md p-3 relative overflow-hidden shadow-sm">
              <div class="absolute right-0 top-0 bg-orange-500 text-white text-[10px] px-2 py-1 rounded-bl-md font-bold">
                TỐT NHẤT
              </div>
              <div class="flex items-start gap-3">
                <div class="mt-1">
                  <icon-park-outline-ticket class="text-orange-600 text-2xl" />
                </div>
                <div class="flex-1">
                  <div class="font-bold text-orange-700 mb-1">
                    [{{ phieuGiamGiaData.phieuGiamGiaThichHopResponse.maPhieuGiamGia }}] {{ phieuGiamGiaData.phieuGiamGiaThichHopResponse.tenPhieuGiamGia }}
                  </div>
                  <div class="grid grid-cols-2 gap-x-2 gap-y-1 text-xs text-gray-700">
                    <div><span class="text-gray-500">Loại:</span> {{ phieuGiamGiaData.phieuGiamGiaThichHopResponse.loaiGiamGia === 'PHAN_TRAM' ? 'Phần trăm' : 'Tiền mặt' }}</div>
                    <div><span class="text-gray-500">Giảm:</span> <span class="font-bold text-red-600">{{ phieuGiamGiaData.phieuGiamGiaThichHopResponse.loaiGiamGia === 'PHAN_TRAM' ? phieuGiamGiaData.phieuGiamGiaThichHopResponse.giaTriGiam + '%' : fmt(phieuGiamGiaData.phieuGiamGiaThichHopResponse.giaTriGiam) }}</span></div>
                    <div><span class="text-gray-500">Tối thiểu:</span> {{ fmt(phieuGiamGiaData.phieuGiamGiaThichHopResponse.giaTriGiamToiThieu) }}</div>
                    <div v-if="phieuGiamGiaData.phieuGiamGiaThichHopResponse.loaiGiamGia === 'PHAN_TRAM'"><span class="text-gray-500">Tối đa:</span> {{ phieuGiamGiaData.phieuGiamGiaThichHopResponse.giamToiDa ? fmt(phieuGiamGiaData.phieuGiamGiaThichHopResponse.giamToiDa) : 'Không giới hạn' }}</div>
                    <div :class="phieuGiamGiaData.phieuGiamGiaThichHopResponse.loaiGiamGia === 'PHAN_TRAM' ? 'col-span-2' : ''"><span class="text-gray-500">HSD:</span> {{ phieuGiamGiaData.phieuGiamGiaThichHopResponse.thoiGianKetThuc ? new Date(phieuGiamGiaData.phieuGiamGiaThichHopResponse.thoiGianKetThuc).toLocaleString('vi-VN') : 'Không' }}</div>
                  </div>
                </div>
              </div>
            </div>
            
            <!-- Danh sách gợi ý mua thêm -->
            <div v-if="phieuGiamGiaData.phieuGiamGiaGoiYResponseList && phieuGiamGiaData.phieuGiamGiaGoiYResponseList.length > 0" class="border border-orange-200 bg-orange-50 rounded-md p-3 shadow-sm">
              <div class="font-semibold text-orange-700 text-sm mb-2 flex items-center gap-1">
                <icon-park-outline-shopping-bag />
                Gợi ý mua thêm để nhận ưu đãi
              </div>
              <n-scrollbar style="max-height: 250px;" class="pr-2">
                <div class="flex flex-col gap-2">
                  <div v-for="pgg in phieuGiamGiaData.phieuGiamGiaGoiYResponseList" :key="pgg.id" class="bg-white border border-orange-100 rounded p-2 text-xs relative overflow-hidden transition-all hover:border-orange-300">
                    <div class="font-bold text-orange-600 mb-1">
                      [{{ pgg.maPhieuGiamGia }}] {{ pgg.tenPhieuGiamGia }}
                    </div>
                    <div class="grid grid-cols-2 gap-x-2 gap-y-1 text-gray-600 mb-2">
                      <div><span class="text-gray-400">Loại:</span> {{ pgg.loaiGiamGia === 'PHAN_TRAM' ? 'Phần trăm' : 'Tiền mặt' }}</div>
                      <div><span class="text-gray-400">Giảm:</span> <span class="text-red-500 font-semibold">{{ pgg.loaiGiamGia === 'PHAN_TRAM' ? pgg.giaTriGiam + '%' : fmt(pgg.giaTriGiam) }}</span></div>
                      <div><span class="text-gray-400">Tối thiểu:</span> {{ fmt(pgg.giaTriGiamToiThieu) }}</div>
                      <div v-if="pgg.loaiGiamGia === 'PHAN_TRAM'"><span class="text-gray-400">Tối đa:</span> {{ pgg.giamToiDa ? fmt(pgg.giamToiDa) : 'Không có' }}</div>
                      <div :class="pgg.loaiGiamGia === 'PHAN_TRAM' ? 'col-span-2' : ''"><span class="text-gray-400">HSD:</span> {{ pgg.thoiGianKetThuc ? new Date(pgg.thoiGianKetThuc).toLocaleDateString('vi-VN') : 'Không' }}</div>
                    </div>
                    <div class="bg-orange-100 text-orange-800 p-1.5 rounded text-center border border-orange-200 font-medium">
                      Mua thêm: <span class="font-bold text-red-600">{{ fmt(pgg.goiYMuaThem) }}</span>
                    </div>
                  </div>
                </div>
              </n-scrollbar>
            </div>
          </div>

          <!-- Thông tin đơn hàng -->
          <n-card size="small" :segmented="{ content: true, footer: 'soft' }">
            <template #header>
              <div class="flex justify-between items-center w-full">
                <n-text class="font-bold text-lg text-black">Thông tin đơn hàng</n-text>
                <div class="flex items-center gap-2 text-sm font-normal text-gray-600">
                  <span>{{ isDelivery ? 'Giao hàng' : 'Tại quầy' }}</span>
                  <n-switch v-model:value="isDelivery" size="small" style="--n-rail-color-active: #A88148;" />
                </div>
              </div>
            </template>
            
            <n-space vertical size="large">
              <div class="flex justify-between items-center mt-2">
                <span class="text-gray-500">Tổng tiền hàng:</span>
                <span class="font-bold">{{ fmt(tongTienHang) }}</span>
              </div>
              <div class="flex justify-between items-center">
                <span class="text-gray-500">Giảm giá:</span>
                <span class="font-bold text-green-600">- {{ fmt(tienGiam) }}</span>
              </div>
              <div v-if="isDelivery" class="flex justify-between items-center mt-2">
                <span class="text-gray-500 flex items-center gap-2">
                  Phí vận chuyển:
                  <img
                    src="https://res.cloudinary.com/dkeb5f3nm/image/upload/v1780324701/pezqyuc7yttwgd7p2noj.png"
                    alt="GHN"
                    class="h-5 object-contain"
                    style="max-width: 48px;"
                  />
                </span>
                <span class="font-bold text-gray-800">{{ fmt(phiVanChuyen || 0) }}</span>
              </div>
              
              <div class="border-t border-gray-200 mt-2 pt-2 flex justify-between items-center mb-4">
                <span class="text-gray-600 font-bold">Tổng thanh toán:</span>
                <n-text :style="`color:${PRIMARY}`" class="font-bold text-xl">{{ fmt(tongThanhToan) }}</n-text>
              </div>
              
              <div>
                <div class="text-xs text-gray-500 mb-2">Phương thức thanh toán:</div>
                <n-space>
                  <n-button v-for="pt in ptttList" :key="pt.id" style="border: 1px solid #d1d5db; border-radius: 6px; padding: 0 12px; height: 36px; min-width: 60px;">
                    <template #icon>
                      <n-image v-if="pt.anhDaiDien" :src="pt.anhDaiDien" width="24" height="24" object-fit="contain" preview-disabled />
                      <icon-park-outline-wallet v-else />
                    </template>
                    {{ pt.tenPhuongThuc }}
                  </n-button>
                </n-space>
              </div>

              <div class="mt-6">
                <n-button block size="large" style="background-color: #A88148; border: none; color: white; border-radius: 6px; font-weight: bold; height: 50px; font-size: 16px;">
                  Xác nhận thanh toán
                </n-button>
              </div>
            </n-space>
          </n-card>
        </n-space>
      </div>
    </div>
  </div>
  </div>
</template>

<style scoped>
</style>