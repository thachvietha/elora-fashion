<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useMessage, useDialog } from 'naive-ui'
import { getAllHoaDonCho, taoHoaDonCho, xoaHoaDonCho } from '@/service/api/admin/banhang'
import type { DanhSachHoaDonChoResponse } from '@/service/api/admin/banhang'
import SelectCustomerModal from './modal/SelectCustomerModal.vue'
import AddCustomerModal from './modal/AddCustomerModal.vue'
import SelectProductModal from './modal/SelectProductModal.vue'

const message = useMessage()
const dialog = useDialog()

const isDelivery = ref(false)
const hoaDonChoList = ref<DanhSachHoaDonChoResponse[]>([])
const loading = ref(false)
const activeHoaDonId = ref<string | null>(null)
const showAddCustomer = ref(false)
const showSelectCustomer = ref(false)
const showSelectProduct = ref(false)

const customerName = ref('Khách vãng lai')
const customerPhone = ref('Không rõ')
const customerId = ref<string | null>(null)

function handleCustomerCreated(customer: any) {
  customerName.value = customer.tenKhachHang
  customerPhone.value = customer.soDienThoai
  customerId.value = customer.id
}

function handleProductSelected(product: any) {
  console.log("Selected product", product);
  message.success(`Đã chọn sản phẩm: ${product.tenSanPham}`);
  // Thêm logic xử lý thêm vào giỏ hàng ở đây
}

function handleCustomerSelected(customer: any) {
  customerName.value = customer.hoVaTen
  customerPhone.value = customer.soDienThoai
  customerId.value = customer.id
}

function handleGuestCustomer() {
  customerName.value = 'Khách vãng lai'
  customerPhone.value = 'Không rõ'
  customerId.value = null
}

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
        if (activeHoaDonId.value === hd.id) {
          activeHoaDonId.value = null
        }
        await fetchHoaDonCho()
      } catch (error: any) {
        message.error(error.message || 'Lỗi khi xóa hóa đơn')
      } finally {
        loading.value = false
      }
    }
  })
}

onMounted(() => {
  fetchHoaDonCho()
})
</script>

<template>
  <div>
    <AddCustomerModal v-model:show="showAddCustomer" @created="handleCustomerCreated" />
    <SelectCustomerModal v-model:show="showSelectCustomer" @selected="handleCustomerSelected" />
    <SelectProductModal v-model:show="showSelectProduct" @selected="handleProductSelected" />
    <div class="p-4 bg-gray-50/50 min-h-screen">
    <div class="flex flex-col lg:flex-row gap-4">
      <!-- Cột Trái (70%) -->
      <div class="w-full lg:w-[70%]">
        <n-space vertical size="large">
          <!-- Hóa đơn chờ -->
          <n-card size="small" :segmented="{ content: true, footer: 'soft' }">
            <template #header>
              <n-text style="color: #A88148" class="font-bold text-lg">Hóa đơn chờ</n-text>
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
                  <div class="text-xs text-gray-500">{{ hd.soluongSanPham || 0 }} sản phẩm</div>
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
              <n-text style="color: #A88148" class="font-bold text-lg">Giỏ hàng</n-text>
            </template>
            <template #header-extra>
              <n-space>
                <n-tooltip trigger="hover">
                  <template #trigger>
                    <n-button
                      @click="showSelectProduct = true"
                      style="background-color: #A88148; border: none; color: white; border-radius: 6px; padding: 0 12px; height: 36px;"
                    >
                      <template #icon>
                        <icon-park-outline-shopping-cart />
                      </template>
                    </n-button>
                  </template>
                  Chọn sản phẩm
                </n-tooltip>
                <n-tooltip trigger="hover">
                  <template #trigger>
                    <n-button
                      style="background-color: #fff; border: 1.5px solid #A88148; color: #A88148; border-radius: 6px; padding: 0 12px; height: 36px;"
                    >
                      <template #icon>
                        <icon-park-outline-scan-code />
                      </template>
                    </n-button>
                  </template>
                  Quét BARCODE
                </n-tooltip>
              </n-space>
            </template>
            <div class="flex-center h-[350px]">
              <n-empty description="Không có sản phẩm nào trong giỏ hàng" />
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
                <n-text style="color: #A88148" class="font-bold text-lg">Khách hàng</n-text>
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

          <!-- Thông tin đơn hàng -->
          <n-card size="small" :segmented="{ content: true, footer: 'soft' }">
            <template #header>
              <div class="flex justify-between items-center w-full">
                <n-text style="color: #A88148" class="font-bold text-lg">Thông tin đơn hàng</n-text>
                <div class="flex items-center gap-2 text-sm font-normal text-gray-600">
                  <span>Giao hàng</span>
                  <n-switch v-model:value="isDelivery" size="small" />
                </div>
              </div>
            </template>
            
            <n-space vertical size="large">
              <div class="flex justify-between items-center mt-2">
                <span class="text-gray-500">Tổng tiền hàng:</span>
                <span class="font-bold">0 đ</span>
              </div>
              
              <div class="flex justify-between items-center mb-4">
                <span class="text-gray-600 font-bold">Tổng thanh toán:</span>
                <n-text style="color: #A88148" class="font-bold text-xl">0 đ</n-text>
              </div>
              
              <div>
                <div class="text-xs text-gray-500 mb-2">Phương thức thanh toán:</div>
                <n-space>
                  <n-tooltip trigger="hover">
                    <template #trigger>
                      <n-button style="border: 1px solid #d1d5db; border-radius: 6px; padding: 0 12px; height: 36px;">
                        <template #icon>
                          <icon-park-outline-wallet />
                        </template>
                      </n-button>
                    </template>
                    Tiền mặt
                  </n-tooltip>
                  <n-tooltip trigger="hover">
                    <template #trigger>
                      <n-button style="border: 1px solid #d1d5db; border-radius: 6px; padding: 0 12px; height: 36px;">
                        <template #icon>
                          <icon-park-outline-bank-card />
                        </template>
                      </n-button>
                    </template>
                    Thanh toán VNPAY
                  </n-tooltip>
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