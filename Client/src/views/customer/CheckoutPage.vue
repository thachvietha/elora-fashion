<script setup lang="ts">
import { ref, h, reactive, onMounted, onBeforeUnmount, computed, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useCartStore, dongIdCuaMuc } from '@/store/customer/useCart'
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
  NSpin,
  NModal,
  NCheckbox
} from 'naive-ui'
import type { FormRules } from 'naive-ui'
import {
  fetchTinhThanhPho,
  fetchPhuongXaQuanHuyen
} from '@/service/api/admin/khachhang'
import { TINH_THANH_MAC_DINH } from '@/constants/tinh-thanh'
import {
  submitCheckout,
  previewCheckout,
  getCheckoutVouchers,
  getShippingFee
} from '@/service/api/customer/checkout'
import type { VoucherResponse, CheckoutPreviewResponse } from '@/service/api/customer/checkout'
import { getChiTietSanPham } from '@/service/api/customer/sanpham'
import { getCheckoutData, getCheckoutDataPublic, taoLaiUrlThanhToan, taoLaiUrlThanhToanPublic } from '@/service/api/customer/donhang'
import { luuVe } from '@/service/api/customer/traCuuVe'
import {
  getCustomerAddresses,
  createCustomerAddress,
  setCustomerDefaultAddress,
  deleteCustomerAddress
} from '@/service/api/customer/diachi'
import {
  ArrowBackOutline,
  ShieldCheckmarkOutline,
  AlertCircleOutline,
  LocationOutline,
  AddOutline,
} from '@vicons/ionicons5'

const router = useRouter()
const route = useRoute()
const cartStore = useCartStore()
const authStore = useCustomerAuthStore()

// Buy Now mode — item passed via route state, không lưu vào giỏ hàng
// Bọc reactive để khi kiểm tra lại đơn trước khi đặt, giá/tồn kho mới cập nhật được lên màn hình
const buyNowItem = window.history.state?.buyNow
  ? reactive(window.history.state.buyNow)
  : null

// Retry payment mode — order ID from query
const retryOrderId = route.query.retryOrderId as string | undefined

// Ảnh chụp giỏ tại thời điểm đơn được tạo xong. Đơn VNPay tạo xong thì giỏ bị xoá ngay,
// nhưng trang này vẫn mở sau lưng popup — không đóng băng thì khối tóm tắt trống trơn.
const anhChupSauDat = ref<any[] | null>(null)

const checkoutItems = computed(() =>
  anhChupSauDat.value
    ?? (buyNowItem ? [buyNowItem] : retryOrderId ? retryItems.value : cartStore.selectedItems)
)
const retryItems = ref<any[]>([])
const retryCheckoutData = ref<any>(null)
const isRetryMode = computed(() => !!retryOrderId && !!retryCheckoutData.value)

// variantId → quantity trước khi bị tự động điều chỉnh do vượt tồn kho hiện tại
const qtyAdjustedFrom = ref<Map<string, number>>(new Map())

// VNPay QR modal
const showVNPayModal = ref(false)
const vnpayModalData = ref({ paymentUrl: '', orderCode: '', totalAmount: 0, orderId: '' })

// VNPay popup window small (giữ nguyên trang checkout phía sau)
const vnpayPopup = ref<Window | null>(null)
const vnpayResultSeen = ref(false)
let vnpayPollTimer: ReturnType<typeof setInterval> | null = null

function stopVNPayPolling() {
  if (vnpayPollTimer) {
    clearInterval(vnpayPollTimer)
    vnpayPollTimer = null
  }
}

function openVNPayPopup() {
  if (formModel.value.paymentMethod !== 'VNPAY') return
  stopVNPayPolling()
  vnpayResultSeen.value = false
  const w = 560
  const h = 800
  const left = Math.max(0, Math.round((window.screen.width - w) / 2))
  const top = Math.max(0, Math.round((window.screen.height - h) / 2))
  const popup = window.open(
    '',
    '_blank',
    `width=${w},height=${h},left=${left},top=${top},resizable=yes,scrollbars=yes`
  )
  vnpayPopup.value = popup
}

function startVNPayPolling(popup: Window) {
  stopVNPayPolling()
  const startedAt = Date.now()
  vnpayPollTimer = setInterval(() => {
    // Đã quay về trang kết quả → coi như xong, thôi theo dõi
    if (vnpayResultSeen.value) {
      stopVNPayPolling()
      return
    }
    // Popup bị đóng khi chưa thanh toán xong. Khách đã đăng nhập thì về lịch sử đơn hàng;
    // khách vãng lai không vào được trang đó nên đưa về giỏ hàng — nơi có sẵn banner
    // "đơn đang chờ thanh toán" dẫn tiếp vào đơn.
    if (popup.closed) {
      stopVNPayPolling()
      vnpayPopup.value = null
      if (authStore.isLogin) {
        window.$message?.info(
          'Thanh toán chưa hoàn tất. Đơn hàng đang chờ bạn thanh toán lại trong danh sách đơn hàng.'
        )
        router.push('/customer/donhang')
      } else {
        window.$message?.info(
          'Thanh toán chưa hoàn tất. Đơn hàng đang chờ bạn thanh toán lại, xem ở giỏ hàng.'
        )
        router.push('/customer/cart')
      }
      return
    }
    // Popup đã về trang kết quả (thanh toán xong) → đóng popup, hiển thị kết quả ở màn chính
    try {
      const href = popup.location.href || ''
      if (href.includes('/customer/checkout/result')) {
        vnpayResultSeen.value = true
        stopVNPayPolling()
        try {
          popup.close()
        } catch {
          // ignore
        }
        vnpayPopup.value = null
        window.location.href = href
      }
    } catch {
      // Cross-origin (cổng VNPay) — chưa đọc được, bỏ qua
    }
    // Giới hạn theo dõi tối đa để tránh leak
    if (Date.now() - startedAt > 10 * 60 * 1000) {
      stopVNPayPolling()
    }
  }, 500)
}

function navigateVNPay(url: string) {
  const popup = vnpayPopup.value
  if (popup && !popup.closed) {
    popup.location.href = url
    popup.focus()
    startVNPayPolling(popup)
  } else {
    // Popup bị chặn/đóng → fallback chuyển thẳng
    window.location.href = url
  }
}

onBeforeUnmount(() => stopVNPayPolling())

/**
 * Danh sách hiển thị ở khối tóm tắt: gộp các dòng cùng một biến thể.
 *
 * Giỏ hàng tách dòng theo giá lúc thêm, nhưng ở màn này mọi dòng đều tính theo giá hiện tại và
 * buildItemsGuiServer() cũng gộp trước khi gửi — đơn tạo ra chỉ có MỘT dòng cho mỗi biến thể.
 * Tóm tắt phải phản ánh đúng đơn sắp đặt, không hiện hai dòng giống hệt nhau.
 */
const sanPhamTomTat = computed(() => {
  const gop = new Map<string, any>()
  for (const item of checkoutItems.value as any[]) {
    const dongId = dongIdCuaMuc(item)
    const daDieuChinh = qtyAdjustedFrom.value.has(dongId)
    const soLuongGoc = qtyAdjustedFrom.value.get(dongId) ?? item.soLuong

    const daCo = gop.get(item.variantId)
    if (daCo) {
      daCo.soLuong += item.soLuong
      daCo.soLuongTruocDieuChinh += soLuongGoc
      daCo.daDieuChinh = daCo.daDieuChinh || daDieuChinh
    } else {
      gop.set(item.variantId, {
        ...item,
        soLuongTruocDieuChinh: soLuongGoc,
        daDieuChinh,
      })
    }
  }
  return [...gop.values()]
})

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
// Bật khi không tải được danh sách phường/xã và cũng không có cache: cho khách gõ tay
const phuongNhapTay = ref(false)
/** Phí ship cố định dùng khi không gọi được API GHTK (mất mạng, API lỗi). */
const PHI_SHIP_MAC_DINH = 35000
// true khi phí đang hiển thị là mức cố định chứ không phải do GHTK trả về,
// dùng để ẩn nhãn "(GHTK)" ở phần tóm tắt đơn cho khỏi gây hiểu nhầm
const phiShipCoDinh = ref(false)
const ADDRESS_CACHE_PREFIX = 'elora_address_options'

function getAddressCacheKey(key: string) {
  return `${ADDRESS_CACHE_PREFIX}:${key}`
}

function readCachedOptions(key: string) {
  try {
    const raw = localStorage.getItem(getAddressCacheKey(key))
    return raw ? JSON.parse(raw) : []
  } catch {
    return []
  }
}

function writeCachedOptions(key: string, options: any[]) {
  try {
    localStorage.setItem(getAddressCacheKey(key), JSON.stringify(options))
  } catch {
    // Ignore cache failures.
  }
}

function ensureOption(options: any[], option: any) {
  if (!option?.value) return options
  return options.some((item) => item.value === option.value) ? options : [option, ...options]
}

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
const formRules: FormRules = {
  hoVaTen: [{ required: true, message: 'Vui lòng nhập họ và tên', trigger: 'blur' }],
  soDienThoai: [
    { required: true, message: 'Vui lòng nhập số điện thoại', trigger: 'blur' },
    { pattern: /^(0[3|5|7|8|9])[0-9]{8}$/, message: 'Số điện thoại không hợp lệ', trigger: 'blur' }
  ],
  email: [
    { required: true, message: 'Vui lòng nhập email', trigger: 'blur' },
    { type: 'email' as const, message: 'Email không hợp lệ', trigger: 'blur' }
  ],
  maTinhThanh: [{ required: true, message: 'Vui lòng chọn Tỉnh/Thành phố', trigger: 'change' }],
  // Ở chế độ nhập tay (mất mạng) thì không có mã phường/xã, chỉ cần tên là đủ
  maPhuongXa: [
    {
      required: true,
      trigger: 'change',
      validator: (_rule: any, value: string | null) => {
        if (phuongNhapTay.value) return true
        if (!value) return new Error('Vui lòng chọn Quận/Huyện/Xã')
        return true
      },
    },
  ],
  phuongXa: [
    {
      trigger: 'blur',
      validator: (_rule: any, value: string) => {
        if (!phuongNhapTay.value) return true
        if (!value || !value.trim()) return new Error('Vui lòng nhập Phường/Xã')
        return true
      },
    },
  ],
  diaChiChiTiet: [{ required: true, message: 'Vui lòng nhập địa chỉ chi tiết', trigger: 'blur' }]
}

const REGEX_SDT = /^(0[3|5|7|8|9])[0-9]{8}$/
const REGEX_EMAIL = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

/**
 * Phản chiếu đúng formRules ở trên để khoá nút đặt hàng khi thông tin giao hàng chưa hợp lệ.
 * Trước đây form chỉ được validate bên trong handleCheckout(), tức là sau khi popup VNPay đã mở,
 * nên khách nhập sai số điện thoại vẫn thấy popup trắng bật lên.
 */
const thongTinGiaoHangHopLe = computed(() => {
  const f = formModel.value
  if (!f.hoVaTen.trim()) return false
  if (!REGEX_SDT.test(f.soDienThoai.trim())) return false
  if (!REGEX_EMAIL.test(f.email.trim())) return false
  if (!f.maTinhThanh) return false
  if (phuongNhapTay.value ? !f.phuongXa.trim() : !f.maPhuongXa) return false
  if (!f.diaChiChiTiet.trim()) return false
  return true
})

// Lifecycle
onMounted(async () => {
  // Retry mode (from CheckoutResultPage or direct URL)
  if (retryOrderId) {
    try {
      const data = await (authStore.isLogin ? getCheckoutData(retryOrderId) : getCheckoutDataPublic(retryOrderId))
      retryCheckoutData.value = data
      retryItems.value = (data.items || []).map((sp: any) => ({
        variantId: sp.sanPhamChiTietId,
        sanPhamId: sp.sanPhamChiTietId,
        productName: sp.tenSanPham,
        maSanPhamChiTiet: '',
        mauSac: sp.tenMauSac,
        kichCo: sp.tenKichCo,
        giaBan: sp.donGia,
        giaSauGiam: null,
        giaBanKhiThem: sp.donGia,
        giaSauGiamKhiThem: null,
        soLuong: sp.soLuong,
        image: sp.anhSanPham ?? '',
        stock: sp.soLuongTonKho ?? 999,
      }))
      formModel.value.hoVaTen = data.hoVaTen
      formModel.value.soDienThoai = data.soDienThoai
      formModel.value.email = data.email
      formModel.value.ghiChu = data.ghiChu ?? ''
      if (data.diaChi) {
        const parts = data.diaChi.split(',').map((s: string) => s.trim())
        if (parts.length >= 3) {
          formModel.value.tinhThanh = parts[parts.length - 1]
          formModel.value.phuongXa = parts.length >= 4 ? parts[parts.length - 3] : parts[parts.length - 2]
          formModel.value.diaChiChiTiet = parts.slice(0, parts.length - (parts.length >= 4 ? 3 : 2)).join(', ')
        } else {
          formModel.value.diaChiChiTiet = data.diaChi
        }
      } else {
        formModel.value.diaChiChiTiet = ''
      }
      formModel.value.paymentMethod = 'VNPAY'
      shippingFee.value = data.phiVanChuyen ?? 0
      if (data.phieuGiamGiaId) selectedVoucherId.value = data.phieuGiamGiaId
    } catch (e: any) {
      window.$message?.error(e.message || 'Không thể tải dữ liệu đơn hàng')
      router.push('/customer/donhang')
      return
    }
    
    await loadTinhThanhPho()
    if (formModel.value.tinhThanh) {
      const p = removeVietnamese(formModel.value.tinhThanh)
      const foundTinh = tinhThanhPhoOptions.value.find((t: any) => p.includes(removeVietnamese(t.label)) || removeVietnamese(t.label).includes(p))
      if (foundTinh) {
        // Prevent watcher from resetting phuongXa by marking as selecting
        isSelectingSavedAddress.value = true
        formModel.value.maTinhThanh = foundTinh.value
        await loadPhuong(foundTinh.value)
        if (formModel.value.phuongXa) {
          const px = removeVietnamese(formModel.value.phuongXa)
          const foundPhuong = phuongOptions.value.find((p: any) => px.includes(removeVietnamese(p.label)) || removeVietnamese(p.label).includes(px))
          if (foundPhuong) {
            formModel.value.maPhuongXa = foundPhuong.value
          }
        }
        isSelectingSavedAddress.value = false
      }
    }

    await loadVouchers()
    if (retryCheckoutData.value?.phieuGiamGiaId && retryCheckoutData.value?.maPhieuGiamGia) {
      const vId = retryCheckoutData.value.phieuGiamGiaId
      if (!listVouchers.value.some(v => v.id === vId)) {
        listVouchers.value.push({
          id: vId,
          maPhieuGiamGia: retryCheckoutData.value.maPhieuGiamGia,
          tenPhieuGiamGia: retryCheckoutData.value.maPhieuGiamGia,
          loaiGiamGia: 'TIEM',
          giaTriGiam: 0,
          giaTriGiamToiThieu: 0,
          giamToiDa: 0,
          soLuong: 1
        } as any)
      }
      handleVoucherChange(vId)
    }

    return
  }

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
            cartItem.stock = fresh.soLuong
            // Số lượng đang có trong giỏ đã vượt tồn kho hiện tại → tự điều chỉnh xuống
            if (cartItem.soLuong > fresh.soLuong) {
              qtyAdjustedFrom.value = new Map(qtyAdjustedFrom.value).set(dongIdCuaMuc(cartItem), cartItem.soLuong)
              cartItem.soLuong = Math.max(1, fresh.soLuong)
            }
            // Đồng bộ giá mới nhất từ server
            cartItem.giaBan = fresh.giaBan
            cartItem.giaSauGiam = fresh.giaBanSauGiam
          })
      } catch (_) { /* skip */ }
    }))
  }

  await loadTinhThanhPho()
  await loadVouchers()
  if (authStore.isLogin) {
    await loadSavedAddresses()
  }
})

// Address Book State
const showAddressModal = ref(false)
const savedAddresses = ref<any[]>([])
const selectedAddressId = ref<string | null>(null)
const loadingAddresses = ref(false)
const isSelectingSavedAddress = ref(false)

const saveToAddressBook = ref(false)

// New address inside modal state
const showNewAddressForm = ref(false)
const newAddressFormRef = ref<any>(null)
const newAddressModel = ref({
  maTinhThanh: null as string | null,
  tinhThanh: '',
  maPhuongXa: null as string | null,
  phuongXa: '',
  diaChiChiTiet: '',
  diaChiMacDinh: false
})
const newAddressPhuongOptions = ref<any[]>([])

const newAddressRules: FormRules = {
  maTinhThanh: [{ required: true, message: 'Vui lòng chọn Tỉnh/Thành phố', trigger: 'change' }],
  maPhuongXa: [{ required: true, message: 'Vui lòng chọn Quận/Huyện/Xã', trigger: 'change' }],
  diaChiChiTiet: [{ required: true, message: 'Vui lòng nhập địa chỉ chi tiết', trigger: 'blur' }]
}

// Watchers for new address modal form
watch(
  () => newAddressModel.value.maTinhThanh,
  async (newVal) => {
    if (!newVal) return
    newAddressModel.value.maPhuongXa = null
    newAddressModel.value.phuongXa = ''
    const selectedTinh = tinhThanhPhoOptions.value.find(t => t.value === newVal)
    if (selectedTinh) {
      newAddressModel.value.tinhThanh = selectedTinh.label
    }
    await loadNewAddressPhuong(newVal)
  }
)

watch(
  () => newAddressModel.value.maPhuongXa,
  (newVal) => {
    if (!newVal) return
    const selectedPhuong = newAddressPhuongOptions.value.find(p => p.value === newVal)
    if (selectedPhuong) {
      newAddressModel.value.phuongXa = selectedPhuong.label
    }
  }
)

async function loadSavedAddresses() {
  if (!authStore.isLogin) return
  loadingAddresses.value = true
  try {
    const list = await getCustomerAddresses()
    savedAddresses.value = list
    // Tìm địa chỉ mặc định và điền vào form
    const defaultAddr = list.find((a: any) => a.diaChiMacDinh)
    if (defaultAddr) {
      selectedAddressId.value = defaultAddr.id
      await selectAddress(defaultAddr)
    }
  } catch (err: any) {
    console.error('Không thể tải địa chỉ:', err)
  } finally {
    loadingAddresses.value = false
  }
}

async function selectAddress(addr: any) {
  isSelectingSavedAddress.value = true
  const maTinhThanh = String(addr.maTinhThanh)
  const maPhuongXa = String(addr.maPhuongXa)
  const selectedPhuongOption = {
    label: addr.phuongXa,
    value: maPhuongXa
  }

  try {
    formModel.value.maTinhThanh = maTinhThanh
    formModel.value.tinhThanh = addr.tinhThanh
    phuongOptions.value = ensureOption(phuongOptions.value, selectedPhuongOption)
    formModel.value.maPhuongXa = maPhuongXa
    formModel.value.phuongXa = addr.phuongXa
    formModel.value.diaChiChiTiet = addr.diaChiChiTiet

    loadPhuong(maTinhThanh, selectedPhuongOption).catch((error) => {
      console.error('Không thể tải lại danh sách phường xã:', error)
    })

    // Tính lại phí ship ngay lập tức
    await calculateShippingFee(addr.tinhThanh, addr.phuongXa)
  } catch (error) {
    console.error('Lỗi khi chọn địa chỉ:', error)
  } finally {
    isSelectingSavedAddress.value = false
  }
}

function handleSelectAddress(addr: any) {
  selectedAddressId.value = addr.id
  selectAddress(addr)
  showAddressModal.value = false
  window.$message?.success('Đã áp dụng địa chỉ giao hàng!')
}

async function handleSetDefaultAddress(id: string) {
  loadingAddresses.value = true
  try {
    await setCustomerDefaultAddress(id)
    window.$message?.success('Đã đặt làm địa chỉ mặc định!')
    await loadSavedAddresses()
  } catch (err: any) {
    window.$message?.error(err.message || 'Lỗi đặt địa chỉ mặc định')
  } finally {
    loadingAddresses.value = false
  }
}

async function handleDeleteAddress(id: string) {
  loadingAddresses.value = true
  try {
    await deleteCustomerAddress(id)
    window.$message?.success('Đã xóa địa chỉ!')
    if (selectedAddressId.value === id) {
      selectedAddressId.value = null
    }
    await loadSavedAddresses()
  } catch (err: any) {
    window.$message?.error(err.message || 'Lỗi xóa địa chỉ')
  } finally {
    loadingAddresses.value = false
  }
}

async function handleCreateAddress() {
  try {
    await newAddressFormRef.value?.validate()
  } catch (err) {
    return
  }

  loadingAddresses.value = true
  try {
    await createCustomerAddress({
      maTinhThanh: newAddressModel.value.maTinhThanh!,
      tinhThanh: newAddressModel.value.tinhThanh,
      maPhuongXa: newAddressModel.value.maPhuongXa!,
      phuongXa: newAddressModel.value.phuongXa,
      diaChiChiTiet: newAddressModel.value.diaChiChiTiet,
      diaChiMacDinh: newAddressModel.value.diaChiMacDinh
    })
    window.$message?.success('Thêm địa chỉ thành công!')
    showNewAddressForm.value = false
    // reset form
    newAddressModel.value = {
      maTinhThanh: null,
      tinhThanh: '',
      maPhuongXa: null,
      phuongXa: '',
      diaChiChiTiet: '',
      diaChiMacDinh: false
    }
    await loadSavedAddresses()
  } catch (err: any) {
    window.$message?.error(err.message || 'Lỗi thêm địa chỉ')
  } finally {
    loadingAddresses.value = false
  }
}

// Load data
async function loadTinhThanhPho() {
  try {
    const res = await fetchTinhThanhPho()
    const options = res.map((p: any) => ({
      label: p.name,
      value: String(p.code),
    }))
    tinhThanhPhoOptions.value = options
    writeCachedOptions('tinh-thanh-pho', options)
  } catch (error: any) {
    const cachedOptions = readCachedOptions('tinh-thanh-pho')
    if (cachedOptions.length) {
      tinhThanhPhoOptions.value = cachedOptions
      window.$message?.warning('Đang dùng dữ liệu tỉnh thành đã lưu do mất kết nối')
    } else {
      // Chưa có cache (lần đầu vào mà đã mất mạng) → dùng danh sách cố định trong code
      tinhThanhPhoOptions.value = [...TINH_THANH_MAC_DINH]
      window.$message?.warning('Mất kết nối, đang dùng danh sách tỉnh thành mặc định')
    }
  }
}

async function loadPhuong(maTinh: string, fallbackOption?: any) {
  try {
    const res = await fetchPhuongXaQuanHuyen(maTinh)
    let options = res.map((p: any) => ({
      label: p.name,
      value: String(p.code),
    }))
    if (fallbackOption) {
      options = ensureOption(options, fallbackOption)
    }
    phuongOptions.value = options
    writeCachedOptions(`phuong:${maTinh}`, options)
    return true
  } catch (error: any) {
    let cachedOptions = readCachedOptions(`phuong:${maTinh}`)
    if (fallbackOption) {
      cachedOptions = ensureOption(cachedOptions, fallbackOption)
    }
    phuongOptions.value = cachedOptions
    if (!cachedOptions.length) {
      // Không tải được mà cũng không có cache → cho khách tự gõ tên phường/xã
      // để vẫn đặt được hàng thay vì kẹt ở dropdown rỗng.
      // Mất mạng thì cũng không gọi được GHTK nên dùng luôn phí ship cố định.
      phuongNhapTay.value = true
      shippingFee.value = PHI_SHIP_MAC_DINH
      phiShipCoDinh.value = true
      window.$message?.warning('Mất kết nối, vui lòng nhập tay Phường/Xã')
    } else {
      window.$message?.warning('Đang dùng dữ liệu quận/huyện/xã đã lưu do mất kết nối')
    }
    return false
  }
}

async function loadNewAddressPhuong(maTinh: string) {
  try {
    const res = await fetchPhuongXaQuanHuyen(maTinh)
    const options = res.map((p: any) => ({
      label: p.name,
      value: String(p.code),
    }))
    newAddressPhuongOptions.value = options
    writeCachedOptions(`phuong:${maTinh}`, options)
  } catch (error: any) {
    const cachedOptions = readCachedOptions(`phuong:${maTinh}`)
    newAddressPhuongOptions.value = cachedOptions
    if (!cachedOptions.length) {
      window.$message?.error(error.message || 'Không thể tải phường xã')
    } else {
      window.$message?.warning('Đang dùng dữ liệu quận/huyện/xã đã lưu do mất kết nối')
    }
  }
}

async function loadVouchers() {
  try {
    const data = await getCheckoutVouchers()
    listVouchers.value = data.filter(v => checkoutSubtotal.value >= v.giaTriGiamToiThieu)
  } catch (error) {
    console.error('Lỗi tải voucher', error)
  }
}

// Watchers
watch(
  () => formModel.value.maTinhThanh,
  async (newVal, oldVal) => {
    if (!newVal) return
    if (isSelectingSavedAddress.value) return
    if (oldVal && newVal !== oldVal) {
      formModel.value.maPhuongXa = null
      formModel.value.phuongXa = ''
      shippingFee.value = 0
    }
    // Đổi tỉnh thì thử gọi API lại từ đầu, chỉ bật nhập tay nếu lần này cũng thất bại
    phuongNhapTay.value = false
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
      if (!isSelectingSavedAddress.value) {
        shippingFee.value = 0
      }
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
    phiShipCoDinh.value = false
  } catch (error: any) {
    console.error('Lỗi tính phí ship', error)
    shippingFee.value = PHI_SHIP_MAC_DINH
    phiShipCoDinh.value = true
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

// ============================================================
// KIỂM TRA LẠI ĐƠN HÀNG NGAY TRƯỚC KHI ĐẶT
// Admin có thể đổi giá / đợt giảm giá / tồn kho / phiếu giảm giá trong lúc khách
// đang đứng ở màn thanh toán. Trước khi đặt, hỏi lại server bằng đúng logic mà
// checkout() dùng để tính tiền, rồi đối chiếu với những gì khách đang nhìn thấy.
// ============================================================

/**
 * Phần thông tin đơn hàng dùng chung cho cả kiểm tra trước khi đặt lẫn lúc đặt thật,
 * để hai lần gọi server luôn mô tả cùng một đơn hàng.
 */
/**
 * Giỏ có thể chứa nhiều dòng của cùng một biến thể (thêm ở các mức giá khác nhau). Server tính
 * tiền theo giá hiện tại nên hai dòng đó luôn ra cùng đơn giá; gộp lại trước khi gửi để server
 * kiểm tra tồn kho trên tổng số lượng thật, thay vì kiểm từng dòng rồi cho vượt kho.
 */
function buildItemsGuiServer() {
  const gop = new Map<string, number>()
  for (const item of checkoutItems.value as any[]) {
    gop.set(item.variantId, (gop.get(item.variantId) ?? 0) + item.soLuong)
  }
  return [...gop].map(([productDetailId, quantity]) => ({ productDetailId, quantity }))
}

function buildCheckoutRequest() {
  return {
    hoVaTen: formModel.value.hoVaTen,
    soDienThoai: formModel.value.soDienThoai,
    email: formModel.value.email,
    ghiChu: formModel.value.ghiChu,
    tinhThanh: formModel.value.tinhThanh,
    tinhThanhCode: formModel.value.maTinhThanh || '',
    quanHuyen: formModel.value.phuongXa, // tên quận/huyện
    quanHuyenCode: formModel.value.maPhuongXa || '',
    phuongXa: '',
    phuongXaCode: formModel.value.maPhuongXa || '',
    diaChiChiTiet: formModel.value.diaChiChiTiet,
    paymentMethod: formModel.value.paymentMethod,
    phieuGiamGiaId: selectedVoucherId.value,
    phiVanChuyen: shippingFee.value,
  }
}

/** Chênh lệch giữa dữ liệu khách đang thấy và dữ liệu thật trên server. */
interface ThayDoi {
  nhan: string
  cu: string
  moi: string
  /** Câu giải thích vì sao số tiền đổi, chỉ dùng cho các thay đổi về tiền. */
  ghiChu?: string
}

/** Số liệu tổng của đơn sau khi server tính lại, để đối chiếu với số khách đang thấy. */
interface TomTatDon {
  tongTienHang: number
  giamGia: number
  phiVanChuyen: number
  tongCu: number
  tongMoi: number
}

/** % đợt giảm giá của một dòng trong tóm tắt (0 = không giảm, không hiện badge). */
function phanTramGiamTomTat(item: any): number {
  const goc = Number(item.giaBan)
  const sau = Number(item.giaSauGiam)
  if (!goc || item.giaSauGiam === null || item.giaSauGiam === undefined || sau >= goc) return 0
  return Math.round((1 - sau / goc) * 100)
}

function donGiaDangHienThi(item: any) {
  return item.giaSauGiam !== null && item.giaSauGiam !== undefined ? item.giaSauGiam : item.giaBan
}

/** Gọi API preview và liệt kê những gì đã thay đổi so với màn hình hiện tại. */
async function kiemTraThayDoi(): Promise<{
  preview: CheckoutPreviewResponse
  thayDoiList: ThayDoi[]
  voucherBiBo: string | null
  tomTat: TomTatDon
} | null> {
  const preview = await previewCheckout({
    ...buildCheckoutRequest(),
    items: buildItemsGuiServer()
  })

  const thayDoiList: ThayDoi[] = []

  // 1. Giá từng sản phẩm — nói rõ đợt giảm giá nào làm giá đổi
  for (const item of checkoutItems.value as any[]) {
    const line = preview.items.find(i => i.productDetailId === item.variantId)
    if (!line) continue
    const giaCu = donGiaDangHienThi(item)
    if (Number(line.donGia) === Number(giaCu)) continue

    const dsDot = line.dotGiamGiaDangApDung || []
    const truocDoDangGiam = item.giaSauGiam !== null && item.giaSauGiam !== undefined
    let ghiChu: string
    if (dsDot.length === 1) {
      ghiChu = `Đang áp dụng đợt giảm giá "${dsDot[0]}"`
    } else if (dsDot.length > 1) {
      ghiChu =
        `Sản phẩm thuộc ${dsDot.length} đợt giảm giá ` +
        `(${dsDot.map(ten => `"${ten}"`).join(', ')}), ` +
        'đơn giá lấy trung bình cộng giá sau giảm của các đợt'
    } else if (truocDoDangGiam) {
      ghiChu = 'Đợt giảm giá áp cho sản phẩm này đã kết thúc, giá quay về giá gốc'
    } else {
      ghiChu = 'Giá bán của sản phẩm vừa được cập nhật'
    }

    thayDoiList.push({
      nhan: `Giá "${item.productName}"`,
      cu: formatPrice(giaCu),
      moi: formatPrice(line.donGia),
      ghiChu
    })
  }

  // 2. Phiếu giảm giá
  let voucherBiBo: string | null = null
  if (selectedVoucherId.value) {
    if (!preview.voucherHopLe) {
      voucherBiBo = preview.voucherLyDo || 'Phiếu giảm giá không còn hiệu lực'
      thayDoiList.push({
        nhan: `Phiếu giảm giá "${selectedVoucher.value?.maPhieuGiamGia ?? ''}"`,
        cu: formatPrice(discountAmount.value),
        moi: `không áp dụng được (${voucherBiBo})`
      })
    } else if (Number(preview.tienGiamVoucher) !== Number(discountAmount.value)) {
      const maPhieu = preview.maPhieuGiamGia || selectedVoucher.value?.maPhieuGiamGia || ''
      const cachTinh = preview.moTaGiamGia ? ` (${preview.moTaGiamGia})` : ''
      thayDoiList.push({
        nhan: maPhieu ? `Tiền giảm từ phiếu "${maPhieu}"` : 'Tiền giảm từ phiếu giảm giá',
        cu: formatPrice(discountAmount.value),
        moi: formatPrice(preview.tienGiamVoucher),
        ghiChu: `Phiếu${cachTinh} được tính lại theo tổng tiền hàng mới`
      })
    }
  }

  // 3. Số liệu tổng của đơn sau khi tính lại, hiển thị ở khối tóm tắt cuối hộp thoại
  const tomTat: TomTatDon = {
    tongTienHang: Number(preview.tongTienTruocGiam),
    giamGia: Number(preview.tienGiamVoucher),
    phiVanChuyen: shippingFee.value,
    tongCu: finalAmount.value,
    tongMoi: Number(preview.tongTienSauGiam) + shippingFee.value
  }

  return { preview, thayDoiList, voucherBiBo, tomTat }
}

/** Cập nhật màn hình theo số liệu thật của server sau khi khách xem xong cảnh báo. */
async function apDungDuLieuMoi(preview: CheckoutPreviewResponse, voucherBiBo: string | null) {
  for (const item of checkoutItems.value as any[]) {
    const line = preview.items.find(i => i.productDetailId === item.variantId)
    if (!line) continue
    item.giaBan = line.giaBanGoc
    item.giaSauGiam = Number(line.donGia) < Number(line.giaBanGoc) ? line.donGia : null
    item.stock = line.soLuongTonKho
  }

  if (voucherBiBo) {
    selectedVoucherId.value = null
    selectedVoucher.value = null
    await loadVouchers()
    return
  }

  // Phiếu vẫn dùng được nhưng bản thân giá trị của phiếu có thể vừa bị admin sửa. Tiền giảm
  // hiển thị được tính lại từ đối tượng phiếu đang giữ ở client, nên phải nạp lại phiếu thì
  // màn hình mới khớp với số tiền server vừa báo.
  if (!selectedVoucherId.value) return
  try {
    const dsPhieuMoi = await getCheckoutVouchers()
    const phieuMoi = dsPhieuMoi.find(v => v.id === selectedVoucherId.value)
    if (phieuMoi) selectedVoucher.value = phieuMoi
    listVouchers.value = dsPhieuMoi.filter(v => checkoutSubtotal.value >= v.giaTriGiamToiThieu)
  } catch {
    // Không tải lại được thì giữ nguyên phiếu đang chọn, lần bấm đặt hàng sau vẫn kiểm tra tiếp
  }
}

/** Một dòng của khối tóm tắt tiền ở cuối hộp thoại. */
function dongTomTat(nhan: string, giaTri: string, noiBat = false) {
  return h('div', { style: 'display:flex;justify-content:space-between;gap:16px;' }, [
    h('span', { style: noiBat ? 'color:#333;font-weight:600;' : 'color:#777;' }, nhan),
    h(
      'span',
      { style: noiBat ? 'color:#A98248;font-weight:700;font-size:15px;' : 'color:#333;' },
      giaTri
    )
  ])
}

/** Một thay đổi, trình bày dạng thẻ so sánh giá trị cũ / giá trị mới. */
function theThayDoi(td: ThayDoi) {
  return h(
    'div',
    {
      style:
        'border:1px solid #ede8e0;border-radius:8px;padding:10px 12px;background:#fdfcfa;'
    },
    [
      h('div', { style: 'font-weight:600;color:#333;margin-bottom:8px;' }, td.nhan),
      h('div', { style: 'display:flex;align-items:flex-end;gap:10px;' }, [
        h('div', { style: 'flex:1;min-width:0;' }, [
          h('div', { style: 'font-size:12px;color:#999;margin-bottom:2px;' }, 'Giá trị cũ'),
          h('s', { style: 'color:#999;word-break:break-word;' }, td.cu)
        ]),
        h('span', { style: 'color:#c9bfae;padding-bottom:2px;' }, '→'),
        h('div', { style: 'flex:1;min-width:0;' }, [
          h('div', { style: 'font-size:12px;color:#999;margin-bottom:2px;' }, 'Giá trị mới'),
          h('strong', { style: 'color:#A98248;word-break:break-word;' }, td.moi)
        ])
      ]),
      td.ghiChu
        ? h(
            'div',
            { style: 'margin-top:8px;font-size:12px;color:#8a8a8a;line-height:1.5;' },
            td.ghiChu
          )
        : null
    ]
  )
}

function renderDanhSachThayDoi(thayDoiList: ThayDoi[], tomTat: TomTatDon) {
  const tongDaDoi = tomTat.tongMoi !== tomTat.tongCu
  return () =>
    h('div', { style: 'display:flex;flex-direction:column;gap:14px;' }, [
      h(
        'div',
        { style: 'color:#555;' },
        'Một số thông tin đã được cập nhật kể từ lúc bạn mở trang thanh toán:'
      ),

      h(
        'div',
        { style: 'display:flex;flex-direction:column;gap:10px;' },
        thayDoiList.map(theThayDoi)
      ),

      h(
        'div',
        {
          style:
            'border-top:1px dashed #e5e0d6;padding-top:12px;display:flex;flex-direction:column;gap:8px;'
        },
        [
          dongTomTat('Tổng tiền hàng:', formatPrice(tomTat.tongTienHang)),
          tomTat.giamGia > 0 ? dongTomTat('Giảm giá:', '-' + formatPrice(tomTat.giamGia)) : null,
          tomTat.phiVanChuyen > 0
            ? dongTomTat('Phí vận chuyển:', formatPrice(tomTat.phiVanChuyen))
            : null,
          h('div', { style: 'display:flex;justify-content:space-between;gap:16px;' }, [
            h('span', { style: 'color:#333;font-weight:600;' }, 'Tổng thanh toán:'),
            h('span', { style: 'display:flex;align-items:baseline;gap:8px;' }, [
              tongDaDoi
                ? h('s', { style: 'color:#aaa;font-size:13px;' }, formatPrice(tomTat.tongCu))
                : null,
              h(
                'strong',
                { style: 'color:#A98248;font-weight:700;font-size:16px;' },
                formatPrice(tomTat.tongMoi)
              )
            ])
          ])
        ]
      ),

      h('div', { style: 'color:#555;' }, 'Bạn có muốn tiếp tục đặt hàng với thông tin mới không?')
    ])
}

// Checkout Submit
const thucHienDat = async () => {
  // Validate trước rồi mới mở popup, tránh mở ra một cửa sổ trắng rồi mới báo lỗi
  try {
    await formRef.value?.validate()
  } catch {
    window.$message?.error('Vui lòng điền đầy đủ và đúng các thông tin giao hàng bắt buộc!')
    return
  }
  openVNPayPopup()
  await handleCheckout()
}

/**
 * Đối chiếu đơn với dữ liệu mới nhất trên server. Trả về true khi mọi thứ khớp và có thể đi tiếp;
 * false khi đã tự xử lý (báo lỗi chặn đơn, hoặc mở hộp thoại liệt kê thay đổi cho khách quyết định).
 */
async function kiemTraTruocKhiDat(): Promise<boolean> {
  let ketQua: Awaited<ReturnType<typeof kiemTraThayDoi>> = null
  submitLoading.value = true
  try {
    ketQua = await kiemTraThayDoi()
  } catch (e: any) {
    window.$message?.error(e.message || 'Không thể kiểm tra lại đơn hàng, vui lòng thử lại')
    return false
  } finally {
    submitLoading.value = false
  }
  if (!ketQua) return false

  // Có vấn đề chặn đơn (hết hàng / ngừng kinh doanh) → không thể đặt, chỉ báo lỗi
  if (ketQua.preview.loiChanDon) {
    await apDungDuLieuMoi(ketQua.preview, null)
    window.$dialog?.error({
      title: 'Không thể đặt hàng',
      content: ketQua.preview.loiChanDon,
      positiveText: 'Đã hiểu',
    })
    return false
  }

  // Có thay đổi → cảnh báo rõ cái gì đổi thành gì, để khách tự quyết định
  if (ketQua.thayDoiList.length > 0) {
    const { preview, thayDoiList, voucherBiBo, tomTat } = ketQua
    window.$dialog?.warning({
      title: 'Thông tin đơn hàng vừa thay đổi',
      style: { width: '520px', maxWidth: 'calc(100vw - 32px)' },
      content: renderDanhSachThayDoi(thayDoiList, tomTat),
      positiveText: 'Tiếp tục đặt hàng',
      negativeText: 'Xem lại đơn',
      positiveButtonProps: { color: '#A98248' },
      onPositiveClick: async () => {
        await apDungDuLieuMoi(preview, voucherBiBo)
        // Cho khách xác nhận lại trên đúng số tiền mới trước khi đặt
        moHopThoaiXacNhan()
      },
      onNegativeClick: () => {
        // Cập nhật màn hình theo giá mới để khách xem lại trước khi quyết định
        void apDungDuLieuMoi(preview, voucherBiBo)
      },
    })
    return false
  }

  return true
}

/** Bước xác nhận cuối, vẫn kiểm tra lại lần nữa ngay tại thời điểm khách bấm Đặt hàng. */
function moHopThoaiXacNhan() {
  const method = formModel.value.paymentMethod === 'VNPAY' ? 'VNPay (chuyển khoản)' : 'COD (tiền mặt)'
  window.$dialog?.info({
    title: 'Xác nhận đặt hàng',
    content: `Phương thức thanh toán: ${method}
Tổng thanh toán: ${formatPrice(finalAmount.value)}`,
    positiveText: 'Đặt hàng',
    negativeText: 'Hủy',
    positiveButtonProps: { color: '#A98248' },
    onPositiveClick: async () => {
      const conKhop = await kiemTraTruocKhiDat()
      if (!conKhop) return
      await thucHienDat()
    },
  })
}

async function confirmCheckout() {
  if (isRetryMode.value) {
    window.$dialog?.info({
      title: 'Thanh toán lại đơn hàng',
      content: `Đơn hàng ${retryCheckoutData.value?.maHoaDon}
Tổng thanh toán: ${formatPrice(finalAmount.value)}`,
      positiveText: 'Thanh toán',
      negativeText: 'Hủy',
      positiveButtonProps: { color: '#A98248' },
      onPositiveClick: thucHienDat,
    })
    return
  }

  // Đối chiếu với dữ liệu mới nhất trên server trước khi cho đặt
  const conKhop = await kiemTraTruocKhiDat()
  if (!conKhop) return

  moHopThoaiXacNhan()
}

async function handleCheckout() {
  if (isRetryMode.value) {
    submitLoading.value = true
    try {
      const reqData = buildCheckoutRequest()
      const data = await (authStore.isLogin ? taoLaiUrlThanhToan(retryOrderId!, reqData) : taoLaiUrlThanhToanPublic(retryOrderId!, reqData))
      localStorage.setItem('payment_timeout', JSON.stringify({
        orderCode: retryOrderId!,
        maHoaDon: retryCheckoutData.value?.maHoaDon || retryOrderId!,
        deadline: Date.now() + 5 * 60 * 1000
      }))
      navigateVNPay(data.paymentUrl)
    } catch (e: any) {
      window.$message?.error(e.message || 'Không thể tạo URL thanh toán')
    } finally {
      submitLoading.value = false
    }
    return
  }

  const outOfStockItem = checkoutItems.value.find((item: any) => item.stock <= 0)
  if (outOfStockItem) {
    window.$message?.error(`Sản phẩm "${outOfStockItem.productName}" đã hết hàng, vui lòng quay lại giỏ hàng để xóa sản phẩm này trước khi đặt hàng`)
    return
  }

  try {
    await formRef.value?.validate()
  } catch (err) {
    window.$message?.error('Vui lòng điền đầy đủ các thông tin giao hàng bắt buộc!')
    return
  }

  submitLoading.value = true
  try {
    if (authStore.isLogin && saveToAddressBook.value) {
      try {
        const duplicate = savedAddresses.value.find(
          (a: any) =>
            a.maTinhThanh === formModel.value.maTinhThanh &&
            a.maPhuongXa === formModel.value.maPhuongXa &&
            a.diaChiChiTiet.trim().toLowerCase() === formModel.value.diaChiChiTiet.trim().toLowerCase()
        )
        if (!duplicate) {
          await createCustomerAddress({
            maTinhThanh: formModel.value.maTinhThanh!,
            tinhThanh: formModel.value.tinhThanh,
            maPhuongXa: formModel.value.maPhuongXa!,
            phuongXa: formModel.value.phuongXa,
            diaChiChiTiet: formModel.value.diaChiChiTiet,
            diaChiMacDinh: savedAddresses.value.length === 0
          })
          await loadSavedAddresses()
        }
      } catch (err: any) {
        console.warn('Lưu địa chỉ tự động thất bại:', err.message)
      }
    }

    const reqData = {
      ...buildCheckoutRequest(),
      items: buildItemsGuiServer()
    }

    const response = await submitCheckout(reqData)
    if (formModel.value.paymentMethod === 'VNPAY' && response.paymentUrl) {
      window.$message?.info('Đã tạo đơn hàng. Đang chuyển đến cổng thanh toán VNPay...')
    } else {
      window.$message?.success('Đặt đơn hàng thành công!')
    }

    // Lưu pending checkout cho guest. Kèm vé để banner ở giỏ hàng vẫn dùng được sau khi
    // khách đóng rồi mở lại trình duyệt (vé ở sessionStorage sẽ mất, ở đây thì không).
    localStorage.setItem('pending_checkout', JSON.stringify({
      id: response.orderId,
      maHoaDon: response.orderCode,
      traCuuToken: response.traCuuToken,
    }))

    // Khách vãng lai: giữ vé để còn quay lại đơn ở giỏ hàng, màn kết quả và luồng thanh toán lại
    // mà không phải nhập lại mã đơn. Khách đã đăng nhập thì server không cấp vé (null).
    luuVe(response.orderId, response.traCuuToken)

    // Đóng băng tóm tắt trước khi xoá giỏ, để màn hình sau lưng popup VNPay còn nguyên
    anhChupSauDat.value = checkoutItems.value.map((i: any) => ({ ...i }))

    // Chỉ xoá giỏ hàng nếu không phải buy-now mode
    if (!buyNowItem) cartStore.clearCart()

    if (formModel.value.paymentMethod === 'VNPAY' && response.paymentUrl) {
      localStorage.setItem('payment_timeout', JSON.stringify({
        orderCode: response.orderId,
        maHoaDon: response.orderCode,
        deadline: Date.now() + 5 * 60 * 1000
      }))
      navigateVNPay(response.paymentUrl)
    } else {
      // Redirect to COD success page
      router.push({
        path: '/customer/checkout/result',
        query: {
          code: '00',
          txnRef: response.orderId,
          maHoaDon: response.orderCode,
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
      txnRef: vnpayModalData.value.orderCode,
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
            <NIcon>
              <ArrowBackOutline />
            </NIcon>
          </template>
          Quay lại Giỏ hàng
        </NButton>
      </div>

      <NSpin :show="submitLoading">
        <div class="checkout-layout">
          <!-- Left: Shipping info form -->
          <div class="checkout-left-form">
            <NCard title="THÔNG TIN GIAO HÀNG" class="premium-card">
              <template #header-extra v-if="authStore.isLogin">
                <NButton size="small" type="warning" secondary @click="showAddressModal = true">
                  <template #icon>
                    <NIcon>
                      <LocationOutline />
                    </NIcon>
                  </template>
                  Chọn địa chỉ đã lưu
                </NButton>
              </template>
              <NForm ref="formRef" :model="formModel" :rules="formRules" label-placement="top">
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
                      <NSelect v-model:value="formModel.maTinhThanh" :options="tinhThanhPhoOptions" filterable
                        :filter="filterVN" placeholder="Chọn Tỉnh/Thành phố" />
                    </NFormItem>
                  </NGi>

                  <NGi>
                    <NFormItem v-if="phuongNhapTay" label="Quận/Huyện/Xã" path="phuongXa">
                      <NInput v-model:value="formModel.phuongXa" :disabled="!formModel.maTinhThanh"
                        placeholder="Nhập tên Phường/Xã" />
                    </NFormItem>
                    <NFormItem v-else label="Quận/Huyện/Xã" path="maPhuongXa">
                      <NSelect v-model:value="formModel.maPhuongXa" :options="phuongOptions" filterable
                        :filter="filterVN" :disabled="!formModel.maTinhThanh" placeholder="Chọn địa bàn chi tiết" />
                    </NFormItem>
                  </NGi>

                  <NGi v-if="phuongNhapTay" :span="2">
                    <div class="offline-address-notice">
                      <NIcon :component="AlertCircleOutline" :size="14" style="flex-shrink:0" />
                      <span>Không tải được danh sách Phường/Xã do mất kết nối. Bạn hãy nhập tay — đơn hàng vẫn đặt được,
                        phí
                        vận chuyển áp dụng mức cố định {{ formatPrice(PHI_SHIP_MAC_DINH) }}.</span>
                    </div>
                  </NGi>

                  <NGi :span="2">
                    <NFormItem label="Số nhà, Tên đường (Địa chỉ cụ thể)" path="diaChiChiTiet">
                      <NInput v-model:value="formModel.diaChiChiTiet" placeholder="Nhập số nhà, số ngõ, tên đường..." />
                    </NFormItem>
                  </NGi>

                  <NGi :span="2" v-if="authStore.isLogin">
                    <NCheckbox v-model:checked="saveToAddressBook" style="margin-bottom: 12px;">
                      Lưu địa chỉ này vào sổ địa chỉ để sử dụng cho lần sau
                    </NCheckbox>
                  </NGi>

                  <NGi :span="2">
                    <NFormItem label="Ghi chú đơn hàng" path="ghiChu">
                      <NInput v-model:value="formModel.ghiChu" type="textarea"
                        placeholder="Ghi chú về thời gian giao hàng hoặc chỉ dẫn khác..." :rows="2" />
                    </NFormItem>
                  </NGi>
                </NGrid>
              </NForm>
            </NCard>

            <!-- Đơn đã tạo thì phương thức thanh toán đã chốt, không cho đổi nữa -->
            <NCard v-if="!isRetryMode" title="PHƯƠNG THỨC THANH TOÁN" class="premium-card payment-method-card">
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
                        <p class="payment-desc">Chuyển hướng trực tiếp sang cổng thanh toán quét QR hoặc Thẻ ngân hàng
                          ATM.
                        </p>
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
              <div class="order-items-list">
                <div v-for="item in sanPhamTomTat" :key="item.variantId" class="summary-item-row">
                  <img :src="item.image || 'https://placehold.co/60x80'" :alt="item.productName" />
                  <div class="item-meta">
                    <div class="item-name">{{ item.productName }}</div>
                    <div class="item-specs">
                      <span>Màu: {{ item.mauSac }}</span>
                      <span>Size: {{ item.kichCo }}</span>
                    </div>
                    <div class="item-unit-price">
                      <span
                        v-if="item.giaSauGiam !== null && item.giaSauGiam !== undefined && item.giaSauGiam !== item.giaBan"
                        class="unit-price-old"
                      >{{ formatPrice(item.giaBan) }}</span>
                      <span class="unit-price-now">{{ formatPrice(donGiaDangHienThi(item)) }}</span>
                      <span v-if="phanTramGiamTomTat(item)" class="unit-discount-badge">-{{ phanTramGiamTomTat(item) }}%</span>
                      <span class="unit-multiply">× {{ item.soLuong }}</span>
                    </div>
                    <div v-if="item.stock <= 0" class="qty-changed-inline out-of-stock">
                      Sản phẩm đã hết hàng, vui lòng quay lại giỏ hàng để xóa
                    </div>
                    <div v-else-if="item.daDieuChinh" class="qty-changed-inline">
                      Kho chỉ còn {{ item.stock }}, đã tự điều chỉnh số lượng từ
                      {{ item.soLuongTruocDieuChinh }} xuống {{ item.soLuong }}
                    </div>
                  </div>
                  <div class="item-total-price">
                    {{ formatPrice(donGiaDangHienThi(item) * item.soLuong) }}
                  </div>
                </div>
              </div>

              <hr class="summary-hr" />

              <!-- Voucher selector — đơn đã tạo thì phiếu giảm giá đã chốt theo đơn -->
              <div v-if="!isRetryMode" class="voucher-select-box">
                <div class="voucher-title">Chọn Phiếu Giảm Giá</div>
                <NSelect v-model:value="selectedVoucherId" :options="listVouchers.map(v => ({
                  label: `${v.maPhieuGiamGia} - Giảm ${v.loaiGiamGia === 'PHAN_TRAM' ? v.giaTriGiam + '%' : formatPrice(v.giaTriGiam)}`,
                  value: v.id
                }))" clearable placeholder="Áp dụng mã giảm giá phù hợp" @update:value="handleVoucherChange" />
                <div v-if="listVouchers.length === 0" class="voucher-empty-info">
                  Chưa có phiếu giảm giá phù hợp với đơn hàng hiện tại.
                </div>

                <div v-if="bestVoucher" class="voucher-best-card">
                  <div>
                    <div class="voucher-best-label">Gợi ý tốt nhất</div>
                    <strong>{{ bestVoucher.maPhieuGiamGia }}</strong>
                    <span> - Giảm {{ formatPrice(calculateVoucherDiscount(bestVoucher)) }}</span>
                  </div>
                  <NButton size="small" class="voucher-apply-btn" :disabled="selectedVoucherId === bestVoucher.id"
                    @click="applyVoucher(bestVoucher)">
                    {{ selectedVoucherId === bestVoucher.id ? 'Đang áp dụng' : 'Áp dụng' }}
                  </NButton>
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
                  <span>Phí vận chuyển{{ phiShipCoDinh ? '' : ' (GHTK)' }}:</span>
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
              <div v-if="isRetryMode" class="retry-notice">
                <NIcon :component="AlertCircleOutline" :size="18" />
                <span>Đơn hàng <strong>{{ retryCheckoutData?.maHoaDon }}</strong> đang chờ thanh toán. Nhấn
                  <strong>Thanh toán
                    lại</strong> để tiếp tục.</span>
              </div>
              <NButton class="btn-place-order" size="large" color="#A98248" @click="confirmCheckout"
                :disabled="checkoutItems.length === 0 || loadingShipFee || !thongTinGiaoHangHopLe || (!isRetryMode && checkoutItems.some((item: any) => item.stock <= 0))"
                :loading="loadingShipFee">
                {{ isRetryMode ? 'THANH TOÁN LẠI' : (loadingShipFee ? 'ĐANG TÍNH PHÍ SHIP...' : 'XÁC NHẬN ĐẶT HÀNG') }}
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

    <CustomerVNPayModal v-model:show="showVNPayModal" :payment-url="vnpayModalData.paymentUrl"
      :order-code="vnpayModalData.orderCode" :total-amount="vnpayModalData.totalAmount"
      @confirm-payment="handleVNPayConfirm" @cancel="handleVNPayCancel" />

    <!-- Address Book Modal -->
    <NModal v-model:show="showAddressModal" preset="card" title="SỔ ĐỊA CHỈ GIAO HÀNG" class="premium-address-modal"
      style="max-width: 600px; border-radius: 12px;">
      <NSpin :show="loadingAddresses">
        <div class="address-book-list">
          <div v-for="addr in savedAddresses" :key="addr.id" class="address-book-item"
            :class="{ active: selectedAddressId === addr.id }">
            <div class="addr-details" @click="handleSelectAddress(addr)">
              <div class="addr-header">
                <NIcon :component="LocationOutline" class="addr-icon" />
                <span class="addr-tag" v-if="addr.diaChiMacDinh">Mặc định</span>
                <span class="addr-active-badge" v-if="selectedAddressId === addr.id">Đang chọn</span>
              </div>
              <div class="addr-line">{{ addr.diaChiChiTiet }}</div>
              <div class="addr-area">{{ addr.phuongXa }}, {{ addr.tinhThanh }}</div>
            </div>
            <div class="addr-actions">
              <NButton v-if="!addr.diaChiMacDinh" size="tiny" type="warning" secondary
                @click.stop="handleSetDefaultAddress(addr.id)">
                Đặt mặc định
              </NButton>
              <NButton size="tiny" type="error" secondary @click.stop="handleDeleteAddress(addr.id)">
                Xóa
              </NButton>
            </div>
          </div>
          <div v-if="savedAddresses.length === 0" class="no-addresses">
            <NIcon :component="AlertCircleOutline" size="24" />
            <p>Bạn chưa lưu địa chỉ nào trong sổ địa chỉ.</p>
          </div>
        </div>

        <div class="add-address-trigger" v-if="!showNewAddressForm">
          <NButton block dashed type="warning" @click="showNewAddressForm = true">
            <template #icon>
              <NIcon>
                <AddOutline />
              </NIcon>
            </template>
            Thêm địa chỉ giao hàng mới
          </NButton>
        </div>

        <!-- New Address Form inside modal -->
        <div v-else class="new-address-form-modal">
          <h4 class="form-modal-title">Thêm địa chỉ mới</h4>
          <NForm ref="newAddressFormRef" :model="newAddressModel" :rules="newAddressRules" label-placement="top">
            <NGrid :cols="2" :x-gap="12" :y-gap="8">
              <NGi>
                <NFormItem label="Tỉnh / Thành phố" path="maTinhThanh">
                  <NSelect v-model:value="newAddressModel.maTinhThanh" :options="tinhThanhPhoOptions" filterable
                    :filter="filterVN" placeholder="Chọn Tỉnh/Thành" />
                </NFormItem>
              </NGi>
              <NGi>
                <NFormItem label="Quận/Huyện/Xã" path="maPhuongXa">
                  <NSelect v-model:value="newAddressModel.maPhuongXa" :options="newAddressPhuongOptions" filterable
                    :filter="filterVN" :disabled="!newAddressModel.maTinhThanh" placeholder="Chọn địa bàn" />
                </NFormItem>
              </NGi>
              <NGi :span="2">
                <NFormItem label="Số nhà, Tên đường (Địa chỉ cụ thể)" path="diaChiChiTiet">
                  <NInput v-model:value="newAddressModel.diaChiChiTiet"
                    placeholder="Ví dụ: Số 12, ngõ 34, đường Cầu Giấy..." />
                </NFormItem>
              </NGi>
              <NGi :span="2">
                <NCheckbox v-model:checked="newAddressModel.diaChiMacDinh">
                  Đặt làm địa chỉ giao hàng mặc định
                </NCheckbox>
              </NGi>
            </NGrid>
          </NForm>
          <div class="form-modal-actions">
            <NButton size="small" @click="showNewAddressForm = false">Hủy bỏ</NButton>
            <NButton size="small" type="warning" @click="handleCreateAddress">Lưu địa chỉ</NButton>
          </div>
        </div>
      </NSpin>
    </NModal>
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
  min-width: 0;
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

.item-unit-price {
  display: flex;
  align-items: baseline;
  flex-wrap: wrap;
  gap: 5px;
  margin-top: 4px;
  font-size: 12px;
  color: #8a8a8a;
}

.unit-price-old {
  text-decoration: line-through;
  color: #b5b5b5;
}

.unit-price-now {
  color: #A98248;
  font-weight: 600;
}

.unit-discount-badge {
  background: #fdeaea;
  color: #d03050;
  font-size: 11px;
  font-weight: 700;
  padding: 1px 5px;
  border-radius: 4px;
}

.item-total-price {
  flex-shrink: 0;
  font-weight: 700;
  color: #1a1a1a;
  font-size: 14px;
  white-space: nowrap;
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
  font-weight: 700;
  letter-spacing: 0.5px;
  height: 48px;
}

.retry-notice {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 16px;
  background: #fff8e1;
  border: 1px solid #ffe58f;
  border-radius: 8px;
  font-size: 13px;
  color: #92610a;
  margin-top: 16px;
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

.offline-address-notice {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 10px 12px;
  background: #fff8e1;
  border-left: 3px solid #f59e0b;
  border-radius: 6px;
  font-size: 13px;
  color: #92400e;
  line-height: 1.5;
}

.qty-changed-inline {
  margin-top: 4px;
  font-size: 12px;
  font-weight: 600;
  color: #92400e;
}

.qty-changed-inline.out-of-stock {
  color: #cf1322;
}

/* Address Book Modal styles */
.address-book-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 20px;
  max-height: 400px;
  overflow-y: auto;
  padding-right: 4px;
}

.address-book-item {
  border: 1px solid #eaeaea;
  border-radius: 8px;
  padding: 14px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  transition: all 0.2s ease;
  background-color: #fff;
}

.address-book-item:hover {
  border-color: #A98248;
  background-color: #fdfaf2;
}

.address-book-item.active {
  border-color: #A98248;
  background-color: #fdfaf2;
  box-shadow: 0 0 0 2px rgba(169, 130, 72, 0.15);
}

.addr-details {
  flex-grow: 1;
}

.addr-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
  font-size: 14px;
  font-weight: 600;
  color: #333;
}

.addr-icon {
  color: #A98248;
  font-size: 16px;
}

.addr-tag {
  background-color: #A98248;
  color: #fff;
  font-size: 10px;
  padding: 2px 6px;
  border-radius: 4px;
  font-weight: 600;
  text-transform: uppercase;
}

.addr-active-badge {
  background-color: #27ae60;
  color: #fff;
  font-size: 10px;
  padding: 2px 6px;
  border-radius: 4px;
  font-weight: 600;
}

.addr-line {
  font-size: 14px;
  font-weight: 500;
  color: #2c3e50;
  margin-bottom: 2px;
}

.addr-area {
  font-size: 12px;
  color: #7f8c8d;
}

.addr-actions {
  display: flex;
  flex-direction: column;
  gap: 6px;
  flex-shrink: 0;
}

.no-addresses {
  text-align: center;
  padding: 40px 20px;
  color: #999;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
}

.add-address-trigger {
  margin-top: 15px;
}

.new-address-form-modal {
  margin-top: 20px;
  border-top: 1px dashed #eaeaea;
  padding-top: 20px;
}

.form-modal-title {
  font-size: 15px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0 0 15px 0;
  border-left: 3px solid #A98248;
  padding-left: 8px;
}

.form-modal-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 15px;
}
</style>
