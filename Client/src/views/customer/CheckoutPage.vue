<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useCartStore } from '@/store/customer/useCart'
import { useCustomerAuthStore } from '@/store/customerAuth'
import CustomerLayout from '@/components/customer/CustomerLayout.vue'
import CustomerVNPayModal from './CustomerVNPayModal.vue'
import {
  NButton,
  NForm,
  NFormItem,
  NInput,
  NSelect,
  NRadioGroup,
  NRadio,
  NSpace,
  NCard,
  NIcon,
  NGrid,
  NGi,
  NSpin
} from 'naive-ui'
import {
  fetchTinhThanhPho,
  fetchPhuongXaQuanHuyen
} from '@/service/api/admin/khachhang'
import {
  submitCheckout,
  getCheckoutVouchers,
  getShippingFee
} from '@/service/api/customer/checkout'
import type { VoucherResponse } from '@/service/api/customer/checkout'
import { getChiTietSanPham } from '@/service/api/customer/sanpham'
import { ArrowBackOutline, ShieldCheckmarkOutline, AlertCircleOutline } from '@vicons/ionicons5'

const router = useRouter()
const cartStore = useCartStore()
const authStore = useCustomerAuthStore()

// Buy Now mode — item passed via route state, không lưu vào giỏ hàng
const buyNowItem = window.history.state?.buyNow ?? null

const checkoutItems = computed(() =>
  buyNowItem ? [buyNowItem] : cartStore.items
)

// Giá thay đổi kể từ lúc thêm vào giỏ
const priceChangedIds = ref<Set<string>>(new Set())

// VNPay QR modal
const showVNPayModal = ref(false)
const vnpayModalData = ref({ paymentUrl: '', orderCode: '', totalAmount: 0, orderId: '' })

const priceChangedItems = computed(() =>
  checkoutItems.value.filter((item: any) => priceChangedIds.value.has(item.variantId))
)

const checkoutSubtotal = computed(() =>
  checkoutItems.value.reduce((sum: number, item: any) => {
    const price = item.giaSauGiam !== null && item.giaSauGiam !== undefined
      ? item.giaSauGiam : item.giaBan
    return sum + price * item.soLuong
  }, 0)
)

// State
const submitLoading = ref(false)
const listVouchers = ref<VoucherResponse[]>([])
const selectedVoucher = ref<VoucherResponse | null>(null)
const selectedVoucherId = ref<string | null>(null)
const shippingFee = ref(0)
const loadingShipFee = ref(false)

const tinhThanhPhoOptions = ref<any[]>([])
const phuongOptions = ref<any[]>([])

const formRef = ref<any>(null)
const formModel = ref({
  hoVaTen: '',
  soDienThoai: '',
  email: '',
  ghiChu: '',
  maTinhThanh: null as string | null,
  tinhThanh: '',
  maPhuongXa: null as string | null,
  phuongXa: '',
  diaChiChiTiet: '',
  paymentMethod: 'COD' as 'COD' | 'VNPAY',
})

// Rules
const formRules = {
  hoVaTen: [{ required: true, message: 'Vui lòng nhập họ và tên', trigger: 'blur' }],
  soDienThoai: [
    { required: true, message: 'Vui lòng nhập số điện thoại', trigger: 'blur' },
    { pattern: /^(0[3|5|7|8|9])+([0-9]{8})\b$/, message: 'Số điện thoại không hợp lệ', trigger: 'blur' }
  ],
  email: [
    { required: true, message: 'Vui lòng nhập email', trigger: 'blur' },
    { type: 'email', message: 'Email không hợp lệ', trigger: 'blur' }
  ],
  maTinhThanh: [{ required: true, message: 'Vui lòng chọn Tỉnh/Thành phố', trigger: 'change' }],
  maPhuongXa: [{ required: true, message: 'Vui lòng chọn Quận/Huyện/Xã', trigger: 'change' }],
  diaChiChiTiet: [{ required: true, message: 'Vui lòng nhập địa chỉ chi tiết', trigger: 'blur' }]
}

// Lifecycle
onMounted(async () => {
  if (checkoutItems.value.length === 0) {
    window.$message?.warning('Giỏ hàng của bạn đang trống!')
    router.push('/customer/cart')
    return
  }

  // Pre-fill form với thông tin tài khoản đang đăng nhập
  if (authStore.isLogin) {
    const info = authStore.userInfo
    if (info) {
      if (info.hoVaTen) formModel.value.hoVaTen = info.hoVaTen
      if (info.soDienThoai) formModel.value.soDienThoai = info.soDienThoai
      if (info.email) formModel.value.email = info.email
    }
  }

  // Refresh giá từ API để phát hiện thay đổi giá so với lúc thêm giỏ
  if (!buyNowItem) {
    const sanPhamIds = [...new Set(
      cartStore.items.filter((i: any) => i.sanPhamId).map((i: any) => i.sanPhamId)
    )]
    await Promise.allSettled(sanPhamIds.map(async (pid: any) => {
      try {
        const detail = await getChiTietSanPham(pid)
        cartStore.items
          .filter((i: any) => i.sanPhamId === pid)
          .forEach((cartItem: any) => {
            const fresh = detail.bienTheList?.find((v: any) => v.id === cartItem.variantId)
            if (!fresh) return
            const snapshotGia = cartItem.giaBanKhiThem ?? cartItem.giaBan
            const snapshotSauGiam = cartItem.giaSauGiamKhiThem !== undefined
              ? cartItem.giaSauGiamKhiThem : cartItem.giaSauGiam
            const changed = fresh.giaBan !== snapshotGia || fresh.giaBanSauGiam !== snapshotSauGiam
            if (changed) {
              priceChangedIds.value = new Set([...priceChangedIds.value, cartItem.variantId])
              cartItem.giaBan = fresh.giaBan
              cartItem.giaSauGiam = fresh.giaBanSauGiam
            }
          })
      } catch (_) { /* skip */ }
    }))
  }

  await loadTinhThanhPho()
  await loadVouchers()
})

// Load data
async function loadTinhThanhPho() {
  try {
    const res = await fetchTinhThanhPho()
    tinhThanhPhoOptions.value = res.map((p: any) => ({
      label: p.name,
      value: String(p.code),
    }))
  } catch (error: any) {
    window.$message?.error(error.message || 'Không thể tải tỉnh thành')
  }
}

async function loadPhuong(maTinh: string) {
  try {
    const res = await fetchPhuongXaQuanHuyen(maTinh)
    phuongOptions.value = res.map((p: any) => ({
      label: p.name,
      value: String(p.code),
    }))
  } catch (error: any) {
    window.$message?.error(error.message || 'Không thể tải phường xã')
  }
}

async function loadVouchers() {
  try {
    const data = await getCheckoutVouchers()
    listVouchers.value = data.filter(v => checkoutSubtotal.value >= v.giaTriGiamToiThieu)
    const best = getBestVoucher(listVouchers.value)
    if (best && !selectedVoucherId.value) {
      applyVoucher(best)
    }
  } catch (error) {
    console.error('Lỗi tải voucher', error)
  }
}

// Watchers
watch(
  () => formModel.value.maTinhThanh,
  async (newVal, oldVal) => {
    if (!newVal) return
    if (oldVal && newVal !== oldVal) {
      formModel.value.maPhuongXa = null
      formModel.value.phuongXa = ''
      shippingFee.value = 0
    }
    const selectedTinh = tinhThanhPhoOptions.value.find(t => t.value === newVal)
    if (selectedTinh) {
      formModel.value.tinhThanh = selectedTinh.label
    }
    await loadPhuong(newVal)
  }
)

watch(
  () => formModel.value.maPhuongXa,
  async (newVal) => {
    if (!newVal) {
      shippingFee.value = 0
      return
    }
    const selectedPhuong = phuongOptions.value.find(p => p.value === newVal)
    if (selectedPhuong) {
      formModel.value.phuongXa = selectedPhuong.label
      await calculateShippingFee(formModel.value.tinhThanh, selectedPhuong.label)
    }
  }
)

// Calculate shipping fee
async function calculateShippingFee(tinh: string, phuong: string) {
  loadingShipFee.value = true
  try {
    const fee = await getShippingFee({ province: tinh, district: phuong })
    shippingFee.value = fee
  } catch (error: any) {
    console.error('Lỗi tính phí ship', error)
    shippingFee.value = 35000 // Fallback fee if GHTK fails
  } finally {
    loadingShipFee.value = false
  }
}

function calculateVoucherDiscount(voucher: VoucherResponse | null) {
  if (!voucher) return 0
  const subtotal = checkoutSubtotal.value
  if (subtotal < voucher.giaTriGiamToiThieu) return 0
  if (voucher.loaiGiamGia === 'PHAN_TRAM') {
    const calc = (subtotal * voucher.giaTriGiam) / 100
    const cap = voucher.giamToiDa
    return Math.min(cap && cap > 0 ? cap : calc, calc, subtotal)
  }
  return Math.min(voucher.giaTriGiam, subtotal)
}

function getBestVoucher(vouchers: VoucherResponse[]) {
  return [...vouchers]
    .sort((a, b) => calculateVoucherDiscount(b) - calculateVoucherDiscount(a))
    .find(v => calculateVoucherDiscount(v) > 0) || null
}

const suggestedVouchers = computed(() => {
  return [...listVouchers.value]
    .sort((a, b) => calculateVoucherDiscount(b) - calculateVoucherDiscount(a))
    .slice(0, 3)
})

const bestVoucher = computed(() => getBestVoucher(listVouchers.value))

// Discount Calculation
const discountAmount = computed(() => calculateVoucherDiscount(selectedVoucher.value))

// Final Payment Amount
const finalAmount = computed(() => {
  return Math.max(0, checkoutSubtotal.value - discountAmount.value) + shippingFee.value
})

function applyVoucher(voucher: VoucherResponse) {
  selectedVoucherId.value = voucher.id
  selectedVoucher.value = voucher
}

function handleVoucherChange(val: string | null) {
  if (!val) {
    selectedVoucher.value = null
    selectedVoucherId.value = null
    return
  }
  const v = listVouchers.value.find(x => x.id === val)
  if (v) {
    applyVoucher(v)
  }
}

// Helpers
function formatPrice(val: number) {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val)
}

function removeVietnamese(str: string) {
  return str.normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase()
}

function filterVN(pattern: string, option: any) {
  return removeVietnamese(option.label).includes(removeVietnamese(pattern))
}

// Checkout Submit
async function handleCheckout() {
  try {
    await formRef.value?.validate()
  } catch (err) {
    window.$message?.error('Vui lòng điền đầy đủ các thông tin giao hàng bắt buộc!')
    return
  }

  submitLoading.value = true
  try {
    const reqData = {
      hoVaTen: formModel.value.hoVaTen,
      soDienThoai: formModel.value.soDienThoai,
      email: formModel.value.email,
      ghiChu: formModel.value.ghiChu,
      tinhThanh: formModel.value.tinhThanh,
      tinhThanhCode: formModel.value.maTinhThanh || '',
      quanHuyen: formModel.value.phuongXa, // mapped directly
      quanHuyenCode: formModel.value.maPhuongXa || '',
      phuongXa: formModel.value.phuongXa,
      phuongXaCode: formModel.value.maPhuongXa || '',
      diaChiChiTiet: formModel.value.diaChiChiTiet,
      paymentMethod: formModel.value.paymentMethod,
      phieuGiamGiaId: selectedVoucherId.value,
      phiVanChuyen: shippingFee.value,
      items: checkoutItems.value.map((item: any) => ({
        productDetailId: item.variantId,
        quantity: item.soLuong
      }))
    }

    const response = await submitCheckout(reqData)
    window.$message?.success('Đặt đơn hàng thành công!')

    // Chỉ xoá giỏ hàng nếu không phải buy-now mode
    if (!buyNowItem) cartStore.clearCart()

    if (formModel.value.paymentMethod === 'VNPAY' && response.paymentUrl) {
      // Hiện QR modal thay vì redirect (tránh lỗi "website chưa phê duyệt")
      vnpayModalData.value = {
        paymentUrl: response.paymentUrl,
        orderCode: response.orderCode,
        totalAmount: response.totalAmount,
        orderId: response.orderId
      }
      showVNPayModal.value = true
    } else {
      // Redirect to COD success page
      router.push({
        path: '/customer/checkout/result',
        query: {
          code: '00',
          txnRef: response.orderId,
          amount: String(response.totalAmount),
          isValid: 'true'
        }
      })
    }
  } catch (error: any) {
    window.$message?.error(error.message || 'Đặt hàng thất bại. Vui lòng thử lại!')
  } finally {
    submitLoading.value = false
  }
}

function handleVNPayConfirm() {
  router.push({
    path: '/customer/checkout/result',
    query: {
      code: '00',
      txnRef: vnpayModalData.value.orderId,
      amount: String(vnpayModalData.value.totalAmount),
      isValid: 'true'
    }
  })
}

function handleVNPayCancel() {
  // Đơn đã tạo rồi, nhưng VNPAY chưa xác nhận — giữ nguyên để user tự kiểm tra
  window.$message?.info('Bạn có thể kiểm tra trạng thái đơn hàng trong lịch sử mua hàng.')
}
</script>

<template>
  <CustomerLayout>
    <div class="checkout-container">
      <div class="checkout-header-nav">
        <NButton text @click="router.push('/customer/cart')">
          <template #icon>
            <NIcon><ArrowBackOutline /></NIcon>
          </template>
          Quay lại Giỏ hàng
        </NButton>
      </div>

      <NSpin :show="submitLoading">
        <div class="checkout-layout">
          <!-- Left: Shipping info form -->
          <div class="checkout-left-form">
            <NCard title="THÔNG TIN GIAO HÀNG" class="premium-card">
              <NForm
                ref="formRef"
                :model="formModel"
                :rules="formRules"
                label-placement="top"
              >
                <NGrid :cols="2" :x-gap="16" :y-gap="12">
                  <NGi :span="2">
                    <NFormItem label="Họ và Tên khách nhận" path="hoVaTen">
                      <NInput v-model:value="formModel.hoVaTen" placeholder="Nhập tên người nhận hàng..." />
                    </NFormItem>
                  </NGi>

                  <NGi>
                    <NFormItem label="Số điện thoại nhận hàng" path="soDienThoai">
                      <NInput v-model:value="formModel.soDienThoai" placeholder="Nhập số điện thoại nhận..." />
                    </NFormItem>
                  </NGi>

                  <NGi>
                    <NFormItem label="Địa chỉ Email" path="email">
                      <NInput v-model:value="formModel.email" placeholder="Nhập địa chỉ Email..." />
                    </NFormItem>
                  </NGi>

                  <NGi>
                    <NFormItem label="Tỉnh / Thành phố" path="maTinhThanh">
                      <NSelect
                        v-model:value="formModel.maTinhThanh"
                        :options="tinhThanhPhoOptions"
                        filterable
                        :filter="filterVN"
                        placeholder="Chọn Tỉnh/Thành phố"
                      />
                    </NFormItem>
                  </NGi>

                  <NGi>
                    <NFormItem label="Quận/Huyện/Xã" path="maPhuongXa">
                      <NSelect
                        v-model:value="formModel.maPhuongXa"
                        :options="phuongOptions"
                        filterable
                        :filter="filterVN"
                        :disabled="!formModel.maTinhThanh"
                        placeholder="Chọn địa bàn chi tiết"
                      />
                    </NFormItem>
                  </NGi>

                  <NGi :span="2">
                    <NFormItem label="Số nhà, Tên đường (Địa chỉ cụ thể)" path="diaChiChiTiet">
                      <NInput v-model:value="formModel.diaChiChiTiet" placeholder="Nhập số nhà, số ngõ, tên đường..." />
                    </NFormItem>
                  </NGi>

                  <NGi :span="2">
                    <NFormItem label="Ghi chú đơn hàng" path="ghiChu">
                      <NInput
                        v-model:value="formModel.ghiChu"
                        type="textarea"
                        placeholder="Ghi chú về thời gian giao hàng hoặc chỉ dẫn khác..."
                        :rows="2"
                      />
                    </NFormItem>
                  </NGi>
                </NGrid>
              </NForm>
            </NCard>

            <NCard title="PHƯƠNG THỨC THANH TOÁN" class="premium-card payment-method-card">
              <NRadioGroup v-model:value="formModel.paymentMethod" name="paymentMethod">
                <NSpace vertical :size="16">
                  <div class="payment-option-item" :class="{ active: formModel.paymentMethod === 'COD' }">
                    <NRadio value="COD">
                      <div class="payment-option-details">
                        <span class="payment-title">Thanh toán khi nhận hàng (COD)</span>
                        <p class="payment-desc">Thanh toán bằng tiền mặt trực tiếp cho shipper khi nhận được hàng.</p>
                      </div>
                    </NRadio>
                  </div>

                  <div class="payment-option-item" :class="{ active: formModel.paymentMethod === 'VNPAY' }">
                    <NRadio value="VNPAY">
                      <div class="payment-option-details">
                        <span class="payment-title">Thanh toán qua cổng VNPay</span>
                        <p class="payment-desc">Chuyển hướng trực tiếp sang cổng thanh toán quét QR hoặc Thẻ ngân hàng ATM.</p>
                      </div>
                    </NRadio>
                  </div>
                </NSpace>
              </NRadioGroup>
            </NCard>
          </div>

          <!-- Right: Order items summary & Totals -->
          <div class="checkout-right-summary">
            <NCard title="TÓM TẮT ĐƠN HÀNG" class="premium-card summary-sticky-card">
              <!-- Banner cảnh báo giá thay đổi -->
              <div v-if="priceChangedItems.length > 0" class="price-changed-banner">
                <NIcon :component="AlertCircleOutline" size="16" />
                <span>
                  Giá của <strong>{{ priceChangedItems.length }} sản phẩm</strong>
                  đã thay đổi kể từ khi bạn thêm vào giỏ hàng.
                </span>
              </div>

              <div class="order-items-list">
                <div v-for="item in checkoutItems" :key="item.variantId" class="summary-item-row">
                  <img :src="item.image || 'https://placehold.co/60x80'" :alt="item.productName" />
                  <div class="item-meta">
                    <div class="item-name">{{ item.productName }}</div>
                    <div class="item-specs">
                      <span>Màu: {{ item.mauSac }}</span>
                      <span>Size: {{ item.kichCo }}</span>
                      <span>SL: {{ item.soLuong }}</span>
                    </div>
                    <div v-if="priceChangedIds.has(item.variantId)" class="price-changed-inline">
                      <s>{{ formatPrice(item.giaBanKhiThem ?? item.giaBan) }}</s>
                      <span>→ {{ formatPrice(item.giaSauGiam !== null ? item.giaSauGiam : item.giaBan) }}</span>
                    </div>
                  </div>
                  <div class="item-total-price">
                    {{ formatPrice((item.giaSauGiam !== null ? item.giaSauGiam : item.giaBan) * item.soLuong) }}
                  </div>
                </div>
              </div>

              <hr class="summary-hr" />

              <!-- Voucher selector -->
              <div class="voucher-select-box">
                <div class="voucher-title">Chọn Phiếu Giảm Giá</div>
                <NSelect
                  v-model:value="selectedVoucherId"
                  :options="listVouchers.map(v => ({
                    label: `${v.maPhieuGiamGia} - Giảm ${v.loaiGiamGia === 'PHAN_TRAM' ? v.giaTriGiam + '%' : formatPrice(v.giaTriGiam)}`,
                    value: v.id
                  }))"
                  clearable
                  placeholder="Áp dụng mã giảm giá phù hợp"
                  @update:value="handleVoucherChange"
                />
                <div v-if="listVouchers.length === 0" class="voucher-empty-info">
                  Chưa có phiếu giảm giá phù hợp với đơn hàng hiện tại.
                </div>

                <div v-if="bestVoucher" class="voucher-best-card">
                  <div>
                    <div class="voucher-best-label">Gợi ý tốt nhất</div>
                    <strong>{{ bestVoucher.maPhieuGiamGia }}</strong>
                    <span> - Giảm {{ formatPrice(calculateVoucherDiscount(bestVoucher)) }}</span>
                  </div>
                  <NButton
                    size="small"
                    class="voucher-apply-btn"
                    :disabled="selectedVoucherId === bestVoucher.id"
                    @click="applyVoucher(bestVoucher)"
                  >
                    {{ selectedVoucherId === bestVoucher.id ? 'Đang áp dụng' : 'Áp dụng' }}
                  </NButton>
                </div>

                <div v-if="suggestedVouchers.length > 1" class="voucher-suggestion-list">
                  <button
                    v-for="voucher in suggestedVouchers"
                    :key="voucher.id"
                    type="button"
                    class="voucher-suggestion-item"
                    :class="{ active: selectedVoucherId === voucher.id }"
                    @click="applyVoucher(voucher)"
                  >
                    <span>{{ voucher.maPhieuGiamGia }}</span>
                    <strong>-{{ formatPrice(calculateVoucherDiscount(voucher)) }}</strong>
                  </button>
                </div>

                <div v-if="selectedVoucher" class="voucher-applied-info">
                  {{ selectedVoucher.tenPhieuGiamGia }}
                  <span v-if="selectedVoucher.giamToiDa"> (Tối đa {{ formatPrice(selectedVoucher.giamToiDa) }})</span>
                </div>
              </div>

              <hr class="summary-hr" />

              <!-- Calculation rows -->
              <div class="calc-box">
                <div class="calc-row">
                  <span>Tiền hàng tạm tính:</span>
                  <span>{{ formatPrice(checkoutSubtotal) }}</span>
                </div>

                <div v-if="discountAmount > 0" class="calc-row discount-applied">
                  <span>Giảm giá từ voucher:</span>
                  <span>-{{ formatPrice(discountAmount) }}</span>
                </div>

                <div class="calc-row">
                  <span>Phí vận chuyển (GHTK):</span>
                  <span v-if="loadingShipFee" class="loading-ship-txt">Đang tính phí...</span>
                  <span v-else>{{ formatPrice(shippingFee) }}</span>
                </div>

                <hr class="summary-hr" />

                <div class="calc-row total-payment-row">
                  <span>Tổng cộng thanh toán:</span>
                  <span class="total-pay-val">{{ formatPrice(finalAmount) }}</span>
                </div>
              </div>

              <!-- Checkout Submit Button -->
              <NButton
                class="btn-place-order"
                size="large"
                @click="handleCheckout"
                :disabled="checkoutItems.length === 0"
              >
                XÁC NHẬN ĐẶT HÀNG
              </NButton>

              <div class="security-badge-footer">
                <NIcon :component="ShieldCheckmarkOutline" />
                <span>Cam kết bảo mật thông tin & Hàng chính hãng 100%</span>
              </div>
            </NCard>
          </div>
        </div>
      </NSpin>
    </div>

    <CustomerVNPayModal
      v-model:show="showVNPayModal"
      :payment-url="vnpayModalData.paymentUrl"
      :order-code="vnpayModalData.orderCode"
      :total-amount="vnpayModalData.totalAmount"
      @confirm-payment="handleVNPayConfirm"
      @cancel="handleVNPayCancel"
    />
  </CustomerLayout>
</template>

<style scoped>
.checkout-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 30px 20px 60px 20px;
  font-family: 'Outfit', 'Inter', sans-serif;
}

.checkout-header-nav {
  margin-bottom: 20px;
}

.checkout-layout {
  display: grid;
  grid-template-columns: 1.4fr 1fr;
  gap: 30px;
}

@media (max-width: 900px) {
  .checkout-layout {
    grid-template-columns: 1fr;
  }
}

.premium-card {
  border-radius: 12px;
  border: 1px solid #eaeaea;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.02);
  margin-bottom: 25px;
}

.premium-card :deep(.n-card-header__title) {
  font-weight: 700;
  font-size: 16px;
  letter-spacing: 0.5px;
  color: #1a1a1a;
  border-left: 4px solid #A98248;
  padding-left: 10px;
}

.payment-method-card {
  margin-top: 15px;
}

.payment-option-item {
  border: 1px solid #eaeaea;
  padding: 15px 20px;
  border-radius: 8px;
  transition: all 0.25s ease;
  width: 100%;
}

.payment-option-item.active {
  border-color: #A98248;
  background: #fdfaf2;
}

.payment-option-details {
  display: inline-flex;
  flex-direction: column;
  margin-left: 8px;
}

.payment-title {
  font-weight: 600;
  font-size: 15px;
  color: #1a1a1a;
}

.payment-desc {
  font-size: 13px;
  color: #777;
  margin: 4px 0 0 0;
}

/* Order items list */
.order-items-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
  max-height: 250px;
  overflow-y: auto;
  padding-right: 5px;
}

.summary-item-row {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 14px;
}

.summary-item-row img {
  width: 50px;
  height: 65px;
  object-fit: cover;
  border-radius: 4px;
  border: 1px solid #f0f0f0;
}

.item-meta {
  flex-grow: 1;
}

.item-name {
  font-weight: 600;
  color: #1a1a1a;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 180px;
}

.item-specs {
  font-size: 12px;
  color: #777;
  display: flex;
  gap: 8px;
  margin-top: 4px;
}

.item-total-price {
  font-weight: 700;
  color: #1a1a1a;
  font-size: 14px;
}

.summary-hr {
  border: 0;
  border-top: 1px solid #eaeaea;
  margin: 20px 0;
}

.voucher-select-box {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.voucher-title {
  font-weight: 600;
  font-size: 14px;
  color: #1a1a1a;
}

.voucher-applied-info {
  font-size: 12px;
  color: #27ae60;
  font-weight: 500;
}

.voucher-empty-info {
  padding: 10px 12px;
  border: 1px dashed #e5d6c0;
  border-radius: 8px;
  background: #fffaf3;
  color: #8a6a3d;
  font-size: 12px;
}

.voucher-best-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 12px;
  border: 1px solid #f0d4a7;
  border-radius: 10px;
  background: #fff8ed;
  color: #6f4f22;
  font-size: 13px;
}

.voucher-best-label {
  margin-bottom: 2px;
  color: #a98248;
  font-size: 11px;
  font-weight: 700;
  text-transform: uppercase;
}

.voucher-apply-btn {
  background: #a98248;
  color: #fff;
  border: none;
  flex-shrink: 0;
}

.voucher-suggestion-list {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 8px;
}

.voucher-suggestion-item {
  display: flex;
  flex-direction: column;
  gap: 2px;
  padding: 8px;
  border: 1px solid #eee1cf;
  border-radius: 8px;
  background: #fff;
  color: #6f4f22;
  cursor: pointer;
  text-align: left;
}

.voucher-suggestion-item.active,
.voucher-suggestion-item:hover {
  border-color: #a98248;
  background: #fff8ed;
}

.voucher-suggestion-item span {
  font-size: 11px;
  font-weight: 700;
}

.voucher-suggestion-item strong {
  color: #27ae60;
  font-size: 12px;
}

/* Calculations */
.calc-box {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.calc-row {
  display: flex;
  justify-content: space-between;
  font-size: 14px;
  color: #666;
}

.discount-applied {
  color: #27ae60;
  font-weight: 500;
}

.loading-ship-txt {
  font-style: italic;
  color: #999;
}

.total-payment-row {
  font-size: 16px;
  font-weight: 700;
  color: #1a1a1a;
}

.total-pay-val {
  font-size: 20px;
  color: #A98248;
}

.btn-place-order {
  width: 100%;
  margin-top: 25px;
  background-color: #A98248;
  color: #fff;
  border: none;
  font-weight: 700;
  letter-spacing: 0.5px;
  height: 48px;
}

.btn-place-order:hover {
  background-color: #8f6c38;
}

.security-badge-footer {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  font-size: 12px;
  color: #999;
  margin-top: 15px;
}

.summary-sticky-card {
  position: sticky;
  top: 100px;
  height: fit-content;
}

.price-changed-banner {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 12px;
  margin-bottom: 14px;
  background: #fff8e1;
  border-left: 3px solid #f59e0b;
  border-radius: 6px;
  font-size: 13px;
  color: #92400e;
}

.price-changed-inline {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 4px;
  font-size: 12px;
  color: #92400e;
}

.price-changed-inline s {
  color: #aaa;
}

.price-changed-inline span {
  font-weight: 600;
  color: #d97706;
}
</style>
