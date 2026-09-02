<script setup lang="ts">
import { ref, onMounted, nextTick, computed, watch } from 'vue'
import { marked } from 'marked'
import { CartOutline, ChatboxEllipsesOutline, CheckmarkDoneOutline, CloseOutline, FlashOutline, PeopleOutline, SendOutline, StarOutline } from '@vicons/ionicons5'
import { useCustomerAuthStore } from '@/store/customerAuth'
import { useAppStore } from '@/store'
import {
  taoPhienChat,
  getPhienChatByKhachHang,
  getMessagesByPhienChat,
  getPhienChatDetail,
  sendMessage,
  useChatSocket,
  getPhienChatAiByKhachHang,
  chuyenSangNhanVien,
  ketThucPhienChat,
  danhGiaPhienChat,
  boQuaDanhGiaPhienChat,
  type TinNhanResponse
} from '@/api/nhantin.api'
import { useCartStore } from '@/store/customer/useCart'
import { useRouter } from 'vue-router'
import { getChiTietSanPham, type CustomerSanPhamDetailResponse } from '@/service/api/customer/sanpham'

const isOpen = ref(false)
const customerStore = useCustomerAuthStore()
const appStore = useAppStore()
const cartStore = useCartStore()
const router = useRouter()
const primaryColor = computed(() => appStore.primaryColor || '#A88148')

// ===================== PRODUCT ACTION =====================

interface CachedProduct {
  id: string
  name: string
  image: string
  price: number
  salePrice: number | null
  minPrice: number
  maxPrice: number
  variantId: string
  maSanPhamChiTiet: string
  mauSac: string
  kichCo: string
  stock: number
  maSanPhamId: string
  loading: boolean
}

// Cache sản phẩm theo ID để tránh fetch lại
const productCache = ref<Record<string, CachedProduct>>({})
const actionLoadingId = ref<string | null>(null)

/**
 * Trích xuất danh sách product ID từ nội dung markdown của AI.
 * Pattern: /customer/products/{id}
 */
function extractProductIds(content: string): string[] {
  const regex = /\/customer\/products\/([a-zA-Z0-9_-]+)/g
  const ids = new Set<string>()
  let match
  while ((match = regex.exec(content)) !== null) {
    ids.add(match[1])
  }
  return Array.from(ids)
}

/**
 * Fetch và cache thông tin sản phẩm.
 */
async function ensureProductCached(productId: string) {
  if (productCache.value[productId]) return
  // Đặt placeholder loading
  productCache.value[productId] = {
    id: productId, name: '', image: '', price: 0, salePrice: null, minPrice: 0, maxPrice: 0,
    variantId: '', maSanPhamChiTiet: '', mauSac: '', kichCo: '', stock: 0,
    maSanPhamId: productId, loading: true
  }
  try {
    const detail = await getChiTietSanPham(productId)
    if (!detail) return
    const variant = detail.bienTheList?.find(v => v.soLuong > 0) || detail.bienTheList?.[0]
    let img = variant?.listHinhAnh?.[0] || detail.listHinhAnh?.[0] || ''
    if (img && !img.startsWith('http://') && !img.startsWith('https://')) {
      const baseUrl = import.meta.env.VITE_BASE_URL_SERVER || 'http://localhost:8386'
      img = `${baseUrl.replace(/\/+$/, '')}/${img.replace(/^\/+/, '')}`
    }

    let minP = 0
    let maxP = 0
    if (detail.bienTheList && detail.bienTheList.length > 0) {
      const prices = detail.bienTheList.map(v => v.giaBanSauGiam !== null && v.giaBanSauGiam !== undefined ? v.giaBanSauGiam : v.giaBan)
      minP = Math.min(...prices)
      maxP = Math.max(...prices)
    }

    productCache.value[productId] = {
      id: productId,
      name: detail.tenSanPham,
      image: img,
      price: variant?.giaBan ?? 0,
      salePrice: variant?.giaBanSauGiam ?? null,
      minPrice: minP,
      maxPrice: maxP,
      variantId: variant?.id ?? '',
      maSanPhamChiTiet: variant?.maSanPhamChiTiet ?? '',
      mauSac: variant?.tenMauSac ?? '',
      kichCo: variant?.tenKichCo ?? '',
      stock: variant?.soLuong ?? 0,
      maSanPhamId: detail.id,
      loading: false
    }
  } catch {
    delete productCache.value[productId]
  }
}

/**
 * Được gọi khi tin nhắn AI được render — fetch product info nếu cần.
 */
function loadProductsForMessage(content: string) {
  const ids = extractProductIds(content)
  ids.forEach(id => ensureProductCached(id))
}

// ===================== VARIANT SELECTOR MODAL & SIZE DETECT =====================
const showVariantModal = ref(false)
const modalProductDetail = ref<CustomerSanPhamDetailResponse | null>(null)
const selectedMauSacId = ref<string>('')
const selectedKichCoId = ref<string>('')
const selectQuantity = ref<number>(1)

function detectRequestedSizeFromChat(msgs: TinNhanResponse[]): string | null {
  const customerMsgs = msgs.filter(m => m.loaiNguoiGui === 'KHACH_HANG')
  for (let i = customerMsgs.length - 1; i >= 0; i--) {
    const text = customerMsgs[i].noiDung.toLowerCase()

    // Pattern 1: size L, cỡ L, sz L, size XL, sz 2XL
    const matchPrefix = text.match(/(?:size|cỡ|sz)\s*([a-z0-9]+)/i)
    if (matchPrefix && matchPrefix[1]) {
      const val = matchPrefix[1].toUpperCase()
      if (['XS', 'S', 'M', 'L', 'XL', 'XXL', '2XL', '3XL', '4XL'].includes(val)) {
        return val
      }
    }

    // Pattern 2: standalone size words
    const matchStandalone = text.match(/\b(xs|s|m|l|xl|xxl|2xl|3xl|4xl)\b/i)
    if (matchStandalone && matchStandalone[1]) {
      const val = matchStandalone[1].toUpperCase()
      if (['XS', 'S', 'M', 'L', 'XL', 'XXL', '2XL', '3XL', '4XL'].includes(val)) {
        return val
      }
    }
  }
  return null
}

/**
 * Map từ khoá màu (normalize) → tên màu chuẩn để so sánh với tenMauSac từ API.
 * Hỗ trợ tiếng Việt có dấu, không dấu, và tiếng Anh.
 */
const COLOR_KEYWORD_MAP: Record<string, string[]> = {
  trang: ['trắng', 'trang', 'white', 'kem', 'cream'],
  den: ['đen', 'den', 'black'],
  do: ['đỏ', 'do', 'red', 'đô'],
  xanh: ['xanh', 'blue', 'green', 'navy', 'mint', 'teal'],
  vang: ['vàng', 'vang', 'yellow', 'gold'],
  hong: ['hồng', 'hong', 'pink', 'rose'],
  cam: ['cam', 'orange'],
  tim: ['tím', 'tim', 'purple', 'violet'],
  nau: ['nâu', 'nau', 'brown', 'chocolate'],
  xam: ['xám', 'xam', 'gray', 'grey'],
  be: ['be', 'beige', 'kem'],
}

function normalizeColorText(text: string): string {
  return text
    .toLowerCase()
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .replace(/đ/g, 'd')
    .trim()
}

function detectRequestedColorFromChat(msgs: TinNhanResponse[]): string | null {
  const customerMsgs = msgs.filter(m => m.loaiNguoiGui === 'KHACH_HANG')
  for (let i = customerMsgs.length - 1; i >= 0; i--) {
    const rawText = customerMsgs[i].noiDung
    const text = normalizeColorText(rawText)

    // Pattern: "màu trắng", "mau den", "color white"
    const matchMau = text.match(/(?:mau|màu|color)\s+([a-z]+)/i)
    if (matchMau && matchMau[1]) {
      const keyword = matchMau[1]
      for (const [key, aliases] of Object.entries(COLOR_KEYWORD_MAP)) {
        if (aliases.some(a => normalizeColorText(a) === keyword || keyword.includes(normalizeColorText(a)))) {
          return key
        }
      }
    }

    // Pattern: standalone colour keyword nếu không có prefix "màu"
    for (const [key, aliases] of Object.entries(COLOR_KEYWORD_MAP)) {
      if (aliases.some(a => {
        const norm = normalizeColorText(a)
        return norm.length >= 3 && text.includes(norm)
      })) {
        return key
      }
    }
  }
  return null
}

function variantMatchesColor(variantColorName: string, requestedColorKey: string): boolean {
  const aliases = COLOR_KEYWORD_MAP[requestedColorKey] || []
  const normalizedVariant = normalizeColorText(variantColorName)
  return aliases.some(a => normalizedVariant.includes(normalizeColorText(a)) || normalizeColorText(a).includes(normalizedVariant))
}

const availableMauSacList = computed(() => {
  if (!modalProductDetail.value?.bienTheList) return []
  const map = new Map<string, { id: string; ten: string; hex: string }>()
  modalProductDetail.value.bienTheList.forEach(v => {
    if (!map.has(v.mauSacId)) {
      map.set(v.mauSacId, { id: v.mauSacId, ten: v.tenMauSac, hex: v.maMauHex })
    }
  })
  return Array.from(map.values())
})

const availableKichCoListForColor = computed(() => {
  if (!modalProductDetail.value?.bienTheList || !selectedMauSacId.value) return []
  return modalProductDetail.value.bienTheList
    .filter(v => v.mauSacId === selectedMauSacId.value)
    .map(v => ({
      id: v.kichCoId,
      ten: v.tenKichCo,
      soLuong: v.soLuong,
      variant: v
    }))
})

const selectedVariantObj = computed(() => {
  if (!modalProductDetail.value?.bienTheList) return null
  return modalProductDetail.value.bienTheList.find(
    v => v.mauSacId === selectedMauSacId.value && v.kichCoId === selectedKichCoId.value
  ) || null
})

function openVariantModal(
  detail: CustomerSanPhamDetailResponse,
  preselectedSize?: string | null,
  preselectedColorKey?: string | null,
) {
  modalProductDetail.value = detail
  selectQuantity.value = 1

  const colors = availableMauSacList.value
  let targetColorId = colors[0]?.id || ''

  // Ưu tiên pre-select màu theo yêu cầu từ chat
  if (preselectedColorKey) {
    const matchingColorVar = detail.bienTheList?.find(v => variantMatchesColor(v.tenMauSac || '', preselectedColorKey))
    if (matchingColorVar) {
      targetColorId = matchingColorVar.mauSacId
    }
  } else if (preselectedSize) {
    const matchingVar = detail.bienTheList?.find(v => {
      const szName = (v.tenKichCo || '').toUpperCase()
      return (szName === preselectedSize || szName === `SIZE ${preselectedSize}` || szName.split(/\\s+/).includes(preselectedSize))
    })
    if (matchingVar) {
      targetColorId = matchingVar.mauSacId
    }
  }

  selectedMauSacId.value = targetColorId

  const sizes = availableKichCoListForColor.value
  let targetSizeId = sizes.find(s => s.soLuong > 0)?.id || sizes[0]?.id || ''

  if (preselectedSize) {
    const matchingSizeObj = sizes.find(s => {
      const szName = (s.ten || '').toUpperCase()
      return (szName === preselectedSize || szName === `SIZE ${preselectedSize}` || szName.split(/\\s+/).includes(preselectedSize))
    })
    if (matchingSizeObj) {
      targetSizeId = matchingSizeObj.id
    }
  }

  selectedKichCoId.value = targetSizeId
  showVariantModal.value = true
}

function handleConfirmAddFromModal() {
  const v = selectedVariantObj.value
  const detail = modalProductDetail.value
  if (!v || !detail) return
  if (v.soLuong <= 0) {
    window.$message?.warning('Sản phẩm với kích cỡ và màu sắc này đã hết hàng')
    return
  }
  if (selectQuantity.value > v.soLuong) {
    window.$message?.warning(`Số lượng tồn kho chỉ còn ${v.soLuong}`)
    return
  }

  let img = v.listHinhAnh?.[0] || detail.listHinhAnh?.[0] || ''
  if (img && !img.startsWith('http://') && !img.startsWith('https://')) {
    const baseUrl = import.meta.env.VITE_BASE_URL_SERVER || 'http://localhost:8386'
    img = `${baseUrl.replace(/\/+$/, '')}/${img.replace(/^\/+/, '')}`
  }

  cartStore.addToCart({
    variantId: v.id,
    sanPhamId: detail.id,
    productName: detail.tenSanPham,
    maSanPhamChiTiet: v.maSanPhamChiTiet,
    mauSac: v.tenMauSac,
    kichCo: v.tenKichCo,
    giaBan: v.giaBan,
    giaSauGiam: v.giaBanSauGiam,
    giaBanKhiThem: v.giaBan,
    giaSauGiamKhiThem: v.giaBanSauGiam,
    image: img || 'https://placehold.co/120x150',
    stock: v.soLuong,
  }, selectQuantity.value, true)

  window.$message?.success(`Đã thêm ${detail.tenSanPham} (${v.tenKichCo} - ${v.tenMauSac}) vào giỏ hàng!`)
  showVariantModal.value = false
}

async function handleAddToCartFromChat(productId: string) {
  if (actionLoadingId.value) return
  actionLoadingId.value = productId
  try {
    const detail = await getChiTietSanPham(productId)
    if (!detail || !detail.bienTheList || detail.bienTheList.length === 0) {
      window.$message?.error('Không thể lấy thông tin sản phẩm')
      return
    }

    const requestedSize = detectRequestedSizeFromChat(visibleMessages.value)
    const requestedColorKey = detectRequestedColorFromChat(visibleMessages.value)

    // Lọc theo size + màu (nếu có)
    if (requestedSize || requestedColorKey) {
      let matchingVariants = detail.bienTheList.filter(v => {
        if (v.soLuong <= 0) return false
        const szMatch = requestedSize
          ? (() => {
              const szName = (v.tenKichCo || '').toUpperCase()
              return szName === requestedSize || szName === `SIZE ${requestedSize}` || szName.split(/\\s+/).includes(requestedSize)
            })()
          : true
        const colorMatch = requestedColorKey
          ? variantMatchesColor(v.tenMauSac || '', requestedColorKey)
          : true
        return szMatch && colorMatch
      })

      // Nếu lọc cả hai không có kết quả, thử chỉ lọc theo size (fallback)
      if (matchingVariants.length === 0 && requestedSize && requestedColorKey) {
        matchingVariants = detail.bienTheList.filter(v => {
          if (v.soLuong <= 0) return false
          const szName = (v.tenKichCo || '').toUpperCase()
          return szName === requestedSize || szName === `SIZE ${requestedSize}` || szName.split(/\\s+/).includes(requestedSize)
        })
      }

      if (matchingVariants.length > 0) {
        const targetVariant = matchingVariants[0]

        let img = targetVariant.listHinhAnh?.[0] || detail.listHinhAnh?.[0] || ''
        if (img && !img.startsWith('http://') && !img.startsWith('https://')) {
          const baseUrl = import.meta.env.VITE_BASE_URL_SERVER || 'http://localhost:8386'
          img = `${baseUrl.replace(/\/+$/, '')}/${img.replace(/^\/+/, '')}`
        }

        cartStore.addToCart({
          variantId: targetVariant.id,
          sanPhamId: detail.id,
          productName: detail.tenSanPham,
          maSanPhamChiTiet: targetVariant.maSanPhamChiTiet,
          mauSac: targetVariant.tenMauSac,
          kichCo: targetVariant.tenKichCo,
          giaBan: targetVariant.giaBan,
          giaSauGiam: targetVariant.giaBanSauGiam,
          giaBanKhiThem: targetVariant.giaBan,
          giaSauGiamKhiThem: targetVariant.giaBanSauGiam,
          image: img || 'https://placehold.co/120x150',
          stock: targetVariant.soLuong,
        }, 1, true)

        window.$message?.success(`Đã thêm ${detail.tenSanPham} (${targetVariant.tenKichCo} - ${targetVariant.tenMauSac}) vào giỏ hàng!`)
        return
      }
    }

    // Fallback: mở modal cho người dùng tự chọn, pre-select size & màu nếu detect được
    openVariantModal(detail, requestedSize, requestedColorKey)
  } catch (err) {
    console.error('Lỗi khi thêm vào giỏ hàng:', err)
    window.$message?.error('Không thể lấy thông tin sản phẩm')
  } finally {
    actionLoadingId.value = null
  }
}

function goToProduct(productId: string) {
  router.push(`/customer/products/${productId}`)
  isOpen.value = false
}

function formatPrice(price: number) {
  return price.toLocaleString('vi-VN') + 'đ'
}

function handleImageError(productId: string) {
  if (productCache.value[productId]) {
    productCache.value[productId].image = ''
  }
}

function displayProductPrice(p?: CachedProduct) {
  if (!p || p.loading) return ''
  if (p.minPrice && p.maxPrice && p.minPrice !== p.maxPrice) {
    return `${formatPrice(p.minPrice)} - ${formatPrice(p.maxPrice)}`
  }
  if (p.salePrice && p.salePrice < p.price) {
    return formatPrice(p.salePrice)
  }
  return formatPrice(p.price || p.minPrice || 0)
}

interface MessageParts {
  intro: string
  productIds: string[]
  outro: string
}

const messagePartsMap = new Map<string, MessageParts>()

function isProductLine(line: string): boolean {
  const t = line.trim()
  if (!t) return false
  if (/\b\/customer\/products\/[a-zA-Z0-9_-]+/.test(t)) return true
  if (/!\[[^\]]*\]\([^)]*\)/.test(t)) return true
  if (/^[*-]?\s*(Tên|Mã SP|Giá|Số lượng|Ưu đãi|Link chi tiết)\s*:/i.test(t)) return true
  if (/^\s*(Giá gốc|Giá bán|Giá sau giảm|Giá|Số lượng|Ưu đãi|Mã biến thể|Mã SP|Mã sản phẩm|Số lượng còn lại|Đã bán|Link chi tiết)\s*:/i.test(t)) return true
  if (/^[*-]\s+.*\(Mã SP:\s*[^)]+\)/i.test(t)) return true
  return false
}

function getMessageParts(content: string): MessageParts {
  if (!content) return { intro: '', productIds: [], outro: '' }
  if (messagePartsMap.has(content)) {
    return messagePartsMap.get(content)!
  }

  const productIds = extractProductIds(content)
  if (productIds.length === 0) {
    const res = { intro: content, productIds: [], outro: '' }
    messagePartsMap.set(content, res)
    return res
  }

  const lines = content.split('\n')
  let firstIdx = -1
  let lastIdx = -1

  lines.forEach((line, idx) => {
    if (isProductLine(line)) {
      if (firstIdx === -1) firstIdx = idx
      lastIdx = idx
    }
  })

  if (firstIdx === -1) {
    const res = { intro: content, productIds, outro: '' }
    messagePartsMap.set(content, res)
    return res
  }

  const introLines = lines.slice(0, firstIdx).filter(l => !isProductLine(l))
  const outroLines = lines.slice(lastIdx + 1).filter(l => !isProductLine(l))

  const intro = introLines.join('\n').trim()
  const outro = outroLines.join('\n').trim()

  const res = { intro, productIds, outro }
  messagePartsMap.set(content, res)
  return res
}

// Chat state
const phienChatId = ref<string | null>(null)
const conversationMode = ref<'AI' | 'NHAN_VIEN'>('AI')
const staffName = ref<string | null>(null)
const staffAvatar = ref<string | null>(null)
const isStaffConnected = ref(false)
const archivedMessages = ref<TinNhanResponse[]>([])
const messages = ref<TinNhanResponse[]>([])
const inputMessage = ref('')
const isCreatingSession = ref(false)
const isTransferringToStaff = ref(false)
const isRating = ref(false)
const isRatingSubmitted = ref(false)
const showSuggestions = ref(true)
const ratingData = ref({ diemDanhGia: 5, nhanXet: '' })
const socketPhienChatId = ref<string | null>(null)
const messagesEndRef = ref<HTMLElement | null>(null)

const SKIPPED_SESSIONS_KEY = 'elora_skipped_rating_sessions'

function getSkippedSessions(): string[] {
  try {
    const data = localStorage.getItem(SKIPPED_SESSIONS_KEY)
    return data ? JSON.parse(data) : []
  } catch (e) {
    return []
  }
}

function saveSkippedSession(sessionId: string) {
  if (!sessionId) return
  const list = getSkippedSessions()
  if (!list.includes(sessionId)) {
    list.push(sessionId)
    localStorage.setItem(SKIPPED_SESSIONS_KEY, JSON.stringify(list))
  }
}

function isSessionSkipped(sessionId: string): boolean {
  if (!sessionId) return false
  return getSkippedSessions().includes(sessionId)
}
const STAFF_HANDOFF_HINTS = [
  'ket noi voi nhan vien',
  'chuyen cuoc tro chuyen',
  'nhan vien ho tro'
]

const normalizeMessageText = (text?: string) => {
  return (text || '')
    .toLowerCase()
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .replace(/đ/g, 'd')
    .replace(/\s+/g, ' ')
    .trim()
}

const visibleMessages = computed(() => [...archivedMessages.value, ...messages.value])

const shouldShowStaffHandoff = computed(() => {
  if (conversationMode.value === 'NHAN_VIEN') return true
  return visibleMessages.value.some((msg) => {
    if (msg.loaiNguoiGui === 'KHACH_HANG') return false
    const content = normalizeMessageText(msg.noiDung)
    return STAFF_HANDOFF_HINTS.some((hint) => content.includes(hint))
  })
})

const hasCustomerMessage = computed(() =>
  messages.value.some((msg) => msg.loaiNguoiGui === 'KHACH_HANG')
)

// Socket setup
const { changePhienChat } = useChatSocket(socketPhienChatId, (msg) => {
  if (!messages.value.some((m) => m.id === msg.id)) {
    messages.value.push(msg)
    if (
      msg.nguoiGuiId === 'SYSTEM'
      || (msg.loaiNguoiGui === 'NHAN_VIEN' && msg.noiDung?.toLowerCase().includes('chuyển'))
    ) {
      conversationMode.value = 'NHAN_VIEN'
    }
    scrollToBottom()
  }
}, (statusMsg) => {
  if (statusMsg.type === 'AGENT_SUPPORTING') {
    conversationMode.value = 'NHAN_VIEN'
    isStaffConnected.value = true
    staffName.value = statusMsg.nhanVienName || null
    staffAvatar.value = statusMsg.nhanVienAvatar || null
  } else if (statusMsg.type === 'SESSION_ENDED' || statusMsg.type === 'SESSION_EXPIRED') {
    console.log('Nhận được sự kiện kết thúc phiên chat từ Backend:', statusMsg.type)
    if (customerStore.isLogin && statusMsg.canRate !== false && hasCustomerMessage.value) {
      isRating.value = true
    } else {
      clearCurrentSession()
      isOpen.value = false
    }
  }
})

const scrollToBottom = async () => {
  await nextTick()
  if (messagesEndRef.value) {
    messagesEndRef.value.scrollIntoView({ behavior: 'smooth' })
  }
}

const loadSession = async () => {
  let loadedClosedSession = false
  if (customerStore.isLogin && customerStore.userInfo?.id) {
    try {
      const res: any = await getPhienChatAiByKhachHang(customerStore.userInfo.id)
      const finalData = res?.data?.data || res?.data || res
      if (finalData?.id) {
        phienChatId.value = finalData.id
        conversationMode.value = finalData.loaiPhienChat || 'AI'
        
        // Nếu load lên phiên chat đã đóng (chưa đánh giá), hiện form đánh giá
        const closedStatuses = ['KET_THUC_DO_QUA_HAN', 'HE_THONG_KET_THUC']
        loadedClosedSession = Boolean(finalData.trangThaiPhienChat && closedStatuses.includes(finalData.trangThaiPhienChat))
      }
    } catch (error) {
      console.error('Không tải được phiên chat AI', error)
    }

    if (!phienChatId.value) {
      try {
        const res: any = await getPhienChatByKhachHang(customerStore.userInfo.id)
        const finalData = res?.data?.data || res?.data || res
        if (finalData?.id) {
          phienChatId.value = finalData.id
          conversationMode.value = finalData.loaiPhienChat || 'NHAN_VIEN'
          staffName.value = finalData.tenNhanVien || null
          staffAvatar.value = finalData.anhNhanVien || null
          isStaffConnected.value = finalData.trangThaiPhienChat === 'NHAN_VIEN_DANG_HO_TRO'
        }
      } catch (error) {
        console.error('Không tải được phiên chat nhân viên', error)
      }
    }

  } else {
    phienChatId.value = localStorage.getItem('guest_phienChatId') || localStorage.getItem('guest_phienChatAiId')
    localStorage.removeItem('guest_phienChatAiId')
    if (phienChatId.value) {
      try {
        const res: any = await getPhienChatDetail(phienChatId.value)
        const finalData = res?.data?.data || res?.data || res
        conversationMode.value = finalData?.loaiPhienChat || 'AI'
        staffName.value = finalData?.tenNhanVien || null
        staffAvatar.value = finalData?.anhNhanVien || null
        isStaffConnected.value = finalData?.trangThaiPhienChat === 'NHAN_VIEN_DANG_HO_TRO'
      } catch (error) {
        console.error('Không tải được chi tiết phiên chat', error)
      }
    }
  }

  await loadMessages()
  if (loadedClosedSession) {
    if (hasCustomerMessage.value && phienChatId.value && !isSessionSkipped(phienChatId.value)) {
      isRating.value = true
    } else {
      clearCurrentSession()
      return
    }
  }
  changePhienChat(phienChatId.value)
}

const loadMessages = async () => {
  if (!phienChatId.value) {
    messages.value = []
    return
  }
  try {
    const res: any = await getMessagesByPhienChat(phienChatId.value)
    const finalData = res?.data?.data || res?.data || res
    if (Array.isArray(finalData)) {
      messages.value = finalData
      scrollToBottom()
    }
  } catch (error) {
    console.error('Không tải được tin nhắn', error)
    // Nếu đang ở chế độ đánh giá thì KHÔNG xóa phienChatId
    // vì cần giữ lại để gọi API gửi đánh giá
    if (!isRating.value) {
      phienChatId.value = null
      localStorage.removeItem('guest_phienChatId')
      localStorage.removeItem('guest_phienChatAiId')
      messages.value = []
    }
  }
}

const clearCurrentSession = () => {
  phienChatId.value = null
  localStorage.removeItem('guest_phienChatId')
  localStorage.removeItem('guest_phienChatAiId')
  archivedMessages.value = []
  messages.value = []
  conversationMode.value = 'AI'
  isStaffConnected.value = false
  staffName.value = null
  staffAvatar.value = null
  changePhienChat(null)
}

const startChat = async (options: { loadMessages?: boolean } = {}) => {
  if (phienChatId.value) return phienChatId.value
  isCreatingSession.value = true
  try {
    const payload = customerStore.isLogin && customerStore.userInfo
      ? {
          khachHangId: customerStore.userInfo.id,
          tenKhachHang: customerStore.userInfo.hoVaTen,
          anhKhachHang: customerStore.userInfo.anhKhachHang || '',
          loaiPhienChat: 'AI'
        }
      : {
          tenKhachHang: 'Khách vãng lai',
          anhKhachHang: '',
          loaiPhienChat: 'AI'
        }
    const res: any = await taoPhienChat(payload)
    const finalData = res?.data?.data || res?.data || res
    if (finalData?.id) {
      phienChatId.value = finalData.id
      conversationMode.value = finalData.loaiPhienChat || 'AI'
      if (!customerStore.isLogin) {
        localStorage.setItem('guest_phienChatId', finalData.id)
      }
      changePhienChat(finalData.id)
      if (options.loadMessages !== false) {
        await loadMessages()
      } else {
        await scrollToBottom()
      }
      return finalData.id
    }
  } catch (error) {
    console.error('Lỗi tạo phiên chat', error)
  } finally {
    isCreatingSession.value = false
  }
  return null
}

const handleTransferToStaff = async () => {
  if (isTransferringToStaff.value || conversationMode.value === 'NHAN_VIEN') return
  let activeSessionId = phienChatId.value
  if (!activeSessionId) {
    activeSessionId = await startChat()
  }
  if (!activeSessionId) return

  isTransferringToStaff.value = true
  try {
    const res: any = await chuyenSangNhanVien(activeSessionId)
    const finalData = res?.data?.data || res?.data || res
    if (finalData?.success !== false) {
      conversationMode.value = 'NHAN_VIEN'
      isStaffConnected.value = false
      await loadMessages()
    }
  } catch (error) {
    console.error('Lỗi chuyển sang nhân viên', error)
  } finally {
    isTransferringToStaff.value = false
  }
}

const handleReturnToAi = async () => {
  if (conversationMode.value === 'AI' || isCreatingSession.value) return
  const previousSessionId = phienChatId.value
  const previousMessages = visibleMessages.value
  const previousStaffName = staffName.value
  const previousStaffAvatar = staffAvatar.value

  phienChatId.value = null
  localStorage.removeItem('guest_phienChatId')
  localStorage.removeItem('guest_phienChatAiId')
  archivedMessages.value = previousMessages
  messages.value = []
  conversationMode.value = 'AI'
  isStaffConnected.value = false
  staffName.value = null
  staffAvatar.value = null
  changePhienChat(null)
  const newSessionId = await startChat({ loadMessages: false })
  if (!newSessionId) {
    phienChatId.value = previousSessionId
    archivedMessages.value = []
    messages.value = previousMessages
    conversationMode.value = 'NHAN_VIEN'
    staffName.value = previousStaffName
    staffAvatar.value = previousStaffAvatar
    changePhienChat(previousSessionId)
  }
  await scrollToBottom()
}

const handleSendMessage = async () => {
  if (!inputMessage.value.trim() || isCreatingSession.value) return
  
  const noiDung = inputMessage.value.trim()
  inputMessage.value = ''

  let activeSessionId = phienChatId.value
  if (!activeSessionId) {
    activeSessionId = await startChat()
  }
  
  if (!activeSessionId) return
  
  const payload = {
    phienChatId: activeSessionId,
    nguoiGuiId: customerStore.userInfo?.id || 'GUEST',
    noiDung: noiDung
  }
  
  sendMessage(payload).then(() => {
    loadMessages() 
  }).catch((e) => {
    console.error(e)
    clearCurrentSession()
  })
}

const selectFaq = (tag: string) => {
  inputMessage.value = tag
  handleSendMessage()
}

const handleEndChat = async () => {
  if (confirm('Bạn có chắc muốn kết thúc trò chuyện?')) {
    try {
      if (phienChatId.value) {
        const res: any = await ketThucPhienChat(phienChatId.value)
        const responseData = res?.data?.data || res?.data
        const canRate = responseData?.canRate !== false && hasCustomerMessage.value

        if (customerStore.isLogin && canRate) {
          isRating.value = true
        } else {
          clearCurrentSession()
          isOpen.value = false
        }
      }
    } catch (e) {
      console.error('Lỗi khi kết thúc trò chuyện:', e)
    }
  }
}

const submitRating = async () => {
  if (!phienChatId.value) return
  if (!hasCustomerMessage.value) {
    clearCurrentSession()
    isRating.value = false
    isOpen.value = false
    return
  }
  try {
    await danhGiaPhienChat({
      phienChatId: phienChatId.value,
      diemDanhGia: ratingData.value.diemDanhGia,
      nhanXet: ratingData.value.nhanXet
    })
    isRatingSubmitted.value = true
    // Tự động reset sau 3 giây - đảm bảo không bao giờ hiện lại form đánh giá
    setTimeout(() => {
      clearCurrentSession()
      isRating.value = false
      isRatingSubmitted.value = false
      ratingData.value = { diemDanhGia: 5, nhanXet: '' }
      startChat()
    }, 3000)
  } catch (e: any) {
    const status = e?.response?.status || e?.status
    const message = e?.response?.data?.message || ''
    if (status === 400 && message.includes('đã đánh giá')) {
      // Đã đánh giá rồi => bỏ qua form, tạo phiên mới
      isRating.value = false
      isRatingSubmitted.value = false
      clearCurrentSession()
      startChat()
    } else {
      console.error('[submitRating] Lỗi khi gửi đánh giá:', e)
    }
  }
}

const skipRating = async () => {
  if (phienChatId.value) {
    saveSkippedSession(phienChatId.value)
    try {
      await boQuaDanhGiaPhienChat(phienChatId.value)
    } catch (e) {
      console.error('Lỗi khi ghi nhận bỏ qua đánh giá:', e)
    }
  }
  clearCurrentSession()
  isRating.value = false
  isRatingSubmitted.value = false
  ratingData.value = { diemDanhGia: 5, nhanXet: '' }
  startChat()
}

onMounted(() => {
  loadSession()
})

watch(() => customerStore.isLogin, (newVal, oldVal) => {
  if (newVal !== oldVal) {
    clearCurrentSession()
    if (!newVal) {
      isOpen.value = false // Đóng chat khi đăng xuất
    }
    loadSession()
  }
})

// Tự động load cache sản phẩm khi có tin nhắn AI mới
watch(visibleMessages, (msgs) => {
  msgs.forEach(msg => {
    if (msg.loaiNguoiGui !== 'KHACH_HANG') {
      loadProductsForMessage(msg.noiDung)
    }
  })
}, { deep: false })
</script>

<template>
  <div class="chat-widget-container">
    <!-- Nút mở chat -->
    <n-button 
      v-if="!isOpen" 
      circle 
      type="primary" 
      size="large" 
      class="chat-toggle-btn"
      @click="isOpen = true"
    >
      <template #icon>
        <n-icon><ChatboxEllipsesOutline /></n-icon>
      </template>
    </n-button>

    <!-- Khung chat -->
    <div v-else class="chat-window">
      <!-- Header -->
      <div class="chat-header bg-primary">
        <div class="header-info">
          <n-avatar round :size="32" :src="conversationMode === 'NHAN_VIEN' && staffAvatar ? staffAvatar : undefined" style="background-color: rgba(255,255,255,0.2)">
            <n-icon v-if="conversationMode === 'AI'"><FlashOutline /></n-icon>
            <n-icon v-else-if="!staffAvatar"><PeopleOutline /></n-icon>
          </n-avatar>
          <div class="header-text">
            <div class="title">{{ conversationMode === 'NHAN_VIEN' && staffName ? staffName : 'Hỗ trợ Khách hàng' }}</div>
            <div class="subtitle">
              <span class="dot" :style="{ backgroundColor: conversationMode === 'AI' ? '#a7f3d0' : '#4ade80' }"></span>
              {{ conversationMode === 'AI' ? 'Trợ lý AI trực tuyến' : isStaffConnected ? 'Nhân viên đang hỗ trợ' : 'Đang chờ nhân viên hỗ trợ' }}
            </div>
          </div>
        </div>
        <div class="header-actions" style="display: flex; gap: 4px">
          <n-button text style="color: white; font-size: 24px" @click="isOpen = false">
            <template #icon><n-icon><CloseOutline /></n-icon></template>
          </n-button>
        </div>
      </div>

      <!-- Chat Body -->
      <div class="chat-body">
        <div v-if="isCreatingSession" class="loading-state">
          Đang kết nối...
        </div>
        
        <div v-else-if="isRating" class="rating-container">
          <div class="rating-card">
            <template v-if="!isRatingSubmitted">
              <div class="rating-icon-wrapper">
                <n-icon size="28" color="#A88148"><StarOutline /></n-icon>
              </div>
              <div class="rating-header">
                <h3 class="rating-title">Đánh giá phiên chat</h3>
                <p class="rating-desc">Bạn cảm thấy trải nghiệm trò chuyện vừa rồi như thế nào?</p>
              </div>
              <div class="rating-stars">
                <n-rate v-model:value="ratingData.diemDanhGia" size="large" />
              </div>
              <div class="rating-input">
                <n-input
                  v-model:value="ratingData.nhanXet"
                  type="textarea"
                  placeholder="Nhập nhận xét của bạn (không bắt buộc)..."
                  :rows="3"
                  class="custom-rating-textarea"
                />
              </div>
              <div class="rating-actions">
                <n-button class="btn-skip" @click="skipRating">
                  Bỏ qua
                </n-button>
                <n-button class="btn-submit" @click="submitRating">
                  Gửi đánh giá
                </n-button>
              </div>
            </template>
            <template v-else>
              <div class="rating-success">
                <div class="success-icon-badge">
                  <n-icon size="36" color="#16a34a"><CheckmarkDoneOutline /></n-icon>
                </div>
                <h3 class="rating-title mt-3">Cảm ơn bạn!</h3>
                <p class="rating-desc">Đánh giá của bạn giúp chúng tôi nâng cao chất lượng dịch vụ.</p>
                <div class="loading-subtext">Đang tạo phiên chat mới...</div>
              </div>
            </template>
          </div>
        </div>

        <template v-else>
          <!-- Welcome Message if empty -->
          <div v-if="visibleMessages.length === 0" class="welcome-box">
            <n-avatar round :size="48" :style="{ backgroundColor: conversationMode === 'AI' ? primaryColor + '15' : '#fffbeb', color: conversationMode === 'AI' ? primaryColor : '#d97706' }">
              <n-icon v-if="conversationMode === 'AI'"><FlashOutline /></n-icon>
              <n-icon v-else><PeopleOutline /></n-icon>
            </n-avatar>
            <div class="welcome-title">
              {{ conversationMode === 'AI' ? 'Trợ lý AI Elora Fashion' : 'Trò chuyện với Nhân viên' }}
            </div>
            <div class="welcome-subtitle">
              {{ conversationMode === 'AI' ? 'Tôi có thể tư vấn sản phẩm, tìm kiếm size, kiểm tra đổi trả... Hãy hỏi tôi nhé!' : 'Chào bạn! Phiên chat đã được chuyển tới nhân viên tư vấn.' }}
            </div>
          </div>

          <!-- Messages list -->
          <div v-else class="messages-list">
            <div 
              v-for="msg in visibleMessages" 
              :key="msg.id" 
              class="message-wrapper"
              :class="{ 'mine': msg.loaiNguoiGui === 'KHACH_HANG', 'theirs': msg.loaiNguoiGui !== 'KHACH_HANG' }"
            >
              <div class="message-bubble" :class="msg.loaiNguoiGui === 'KHACH_HANG' ? 'mine' : 'theirs'">
                <template v-if="msg.loaiNguoiGui !== 'KHACH_HANG'">
                  <!-- Intro Text -->
                  <div
                    v-if="getMessageParts(msg.noiDung).intro"
                    class="markdown-body intro-body"
                    v-html="marked.parse(getMessageParts(msg.noiDung).intro)"
                  ></div>

                  <!-- Mini Product Cards (Ảnh + Tên + Giá + Nút Giỏ hàng/Mua ngay) -->
                  <template v-if="getMessageParts(msg.noiDung).productIds.length > 0">
                    <div class="chat-product-cards">
                      <div
                        v-for="productId in getMessageParts(msg.noiDung).productIds"
                        :key="productId"
                        class="chat-product-card"
                      >
                        <!-- Ảnh nhỏ bên trái: click → trang sản phẩm -->
                        <div class="card-thumb" @click="goToProduct(productId)">
                          <img
                            v-if="productCache[productId] && !productCache[productId].loading && productCache[productId].image"
                            :src="productCache[productId].image"
                            :alt="productCache[productId].name"
                            @error="handleImageError(productId)"
                          />
                          <div v-else class="card-thumb-placeholder">
                            <n-icon size="20" :color="primaryColor"><CartOutline /></n-icon>
                          </div>
                          <div class="card-thumb-overlay">Xem</div>
                        </div>
                        <!-- Thông tin + Giá + Nút ngay bên dưới -->
                        <div class="card-info">
                          <div class="card-name">
                            {{ productCache[productId]?.loading ? 'Đang tải...' : (productCache[productId]?.name || 'Sản phẩm') }}
                          </div>
                          <div class="card-price" v-if="productCache[productId] && !productCache[productId].loading">
                            <span class="price-main">{{ displayProductPrice(productCache[productId]) }}</span>
                          </div>
                          <div class="card-btns">
                            <button
                              class="card-btn cart-btn"
                              :disabled="actionLoadingId === productId || productCache[productId]?.loading"
                              @click="handleAddToCartFromChat(productId)"
                            >
                              <n-icon size="13"><CartOutline /></n-icon>
                              Thêm vào giỏ hàng
                            </button>
                          </div>
                        </div>
                      </div>
                    </div>
                  </template>

                  <!-- Outro Text -->
                  <div
                    v-if="getMessageParts(msg.noiDung).outro"
                    class="markdown-body outro-body"
                    v-html="marked.parse(getMessageParts(msg.noiDung).outro)"
                  ></div>
                </template>
                <template v-else>
                  {{ msg.noiDung }}
                </template>
              </div>
            </div>
            
            <div v-if="shouldShowStaffHandoff" class="handoff-panel">
              <button
                v-if="conversationMode === 'NHAN_VIEN'"
                class="handoff-button auto-button"
                type="button"
                :disabled="isCreatingSession"
                @click="handleReturnToAi"
              >
                <n-icon><FlashOutline /></n-icon>
                Hỗ trợ tự động
              </button>
              <button
                class="handoff-button staff-button"
                :class="{ active: conversationMode === 'NHAN_VIEN' }"
                type="button"
                :disabled="conversationMode === 'NHAN_VIEN' || isTransferringToStaff"
                @click="handleTransferToStaff"
              >
                <n-icon><PeopleOutline /></n-icon>
                {{ isTransferringToStaff ? 'Đang kết nối...' : conversationMode === 'NHAN_VIEN' ? (isStaffConnected ? 'Nhân viên đang hỗ trợ' : 'Đang chờ nhân viên') : 'Gặp nhân viên' }}
              </button>
            </div>
            
            <div ref="messagesEndRef"></div>
          </div>
        </template>
      </div>

      <div class="faq-section" v-if="!isRating">
        <div class="faq-header">
          <span class="faq-title">CÂU HỎI THƯỜNG GẶP</span>
          <button
            type="button"
            class="faq-toggle"
            :aria-expanded="showSuggestions"
            @click="showSuggestions = !showSuggestions"
          >
            {{ showSuggestions ? 'Ẩn ▲' : 'Hiện ▼' }}
          </button>
        </div>
        <div v-show="showSuggestions" class="faq-tags">
          <span class="faq-tag" @click="selectFaq('Tư vấn chọn kích cỡ')">Tư vấn chọn kích cỡ (Size)</span>
          <span class="faq-tag" @click="selectFaq('Sản phẩm Hot bán chạy')">Sản phẩm Hot bán chạy</span>
          <span class="faq-tag" @click="selectFaq('Phương thức thanh toán')">Phương thức thanh toán</span>
          <span class="faq-tag" @click="handleTransferToStaff">Gặp nhân viên</span>
        </div>
      </div>

      <!-- Footer input -->
      <div class="chat-footer" v-if="!isRating">
        <n-input
          v-model:value="inputMessage"
          placeholder="Nhập câu hỏi của bạn..."
          @keyup.enter="handleSendMessage"
          :disabled="isCreatingSession"
        >
          <template #suffix>
            <n-button text type="primary" @click="handleSendMessage" :disabled="!inputMessage.trim() || isCreatingSession">
              <template #icon><n-icon><SendOutline /></n-icon></template>
            </n-button>
          </template>
        </n-input>
        <div class="powered-by">
          Powered by <span class="brand">Elora Fashion</span>
        </div>
      </div>
    </div>

    <!-- Modal chọn Size & Màu sắc -->
    <n-modal
      v-model:show="showVariantModal"
      preset="card"
      title="Chọn kích cỡ & màu sắc"
      style="width: 380px; max-width: 92vw; border-radius: 16px;"
    >
      <div v-if="modalProductDetail" style="display: flex; flex-direction: column; gap: 14px">
        <!-- Thông tin sản phẩm -->
        <div style="display: flex; gap: 12px; padding-bottom: 12px; border-bottom: 1px solid #f3f4f6">
          <img
            :src="selectedVariantObj?.listHinhAnh?.[0] || modalProductDetail.listHinhAnh?.[0] || 'https://placehold.co/120x150'"
            :alt="modalProductDetail.tenSanPham"
            style="width: 60px; height: 76px; object-fit: cover; border-radius: 8px; border: 1px solid #e5e7eb"
          />
          <div style="flex: 1; display: flex; flex-direction: column; justify-content: center">
            <div style="font-weight: 600; font-size: 14px; color: #1f2937; line-height: 1.3">
              {{ modalProductDetail.tenSanPham }}
            </div>
            <div style="font-weight: 700; font-size: 15px; color: #b45309; margin-top: 4px">
              {{ (selectedVariantObj?.giaBanSauGiam || selectedVariantObj?.giaBan || 0).toLocaleString('vi-VN') }}đ
            </div>
            <div style="font-size: 12px; color: #6b7280; margin-top: 2px">
              Kho: <span :style="{ color: selectedVariantObj && selectedVariantObj.soLuong > 0 ? '#16a34a' : '#dc2626', fontWeight: 600 }">{{ selectedVariantObj?.soLuong ?? 0 }}</span> sản phẩm
            </div>
          </div>
        </div>

        <!-- Chọn Màu sắc -->
        <div>
          <div style="font-size: 12px; font-weight: 600; color: #374151; margin-bottom: 6px">MÀU SẮC:</div>
          <div style="display: flex; flex-wrap: wrap; gap: 6px">
            <button
              v-for="color in availableMauSacList"
              :key="color.id"
              type="button"
              :style="{
                padding: '5px 12px',
                fontSize: '12px',
                fontWeight: 500,
                borderRadius: '8px',
                cursor: 'pointer',
                border: selectedMauSacId === color.id ? '1.5px solid #A88148' : '1px solid #e5e7eb',
                backgroundColor: selectedMauSacId === color.id ? '#fdf8f0' : '#ffffff',
                color: selectedMauSacId === color.id ? '#854d0e' : '#374151'
              }"
              @click="selectedMauSacId = color.id; selectedKichCoId = availableKichCoListForColor.find(s => s.soLuong > 0)?.id || availableKichCoListForColor[0]?.id || ''"
            >
              {{ color.ten }}
            </button>
          </div>
        </div>

        <!-- Chọn Kích cỡ -->
        <div>
          <div style="font-size: 12px; font-weight: 600; color: #374151; margin-bottom: 6px">KÍCH CỠ (SIZE):</div>
          <div style="display: flex; flex-wrap: wrap; gap: 6px">
            <button
              v-for="sz in availableKichCoListForColor"
              :key="sz.id"
              type="button"
              :disabled="sz.soLuong <= 0"
              :style="{
                padding: '5px 14px',
                fontSize: '12px',
                fontWeight: 600,
                borderRadius: '8px',
                cursor: sz.soLuong <= 0 ? 'not-allowed' : 'pointer',
                border: selectedKichCoId === sz.id ? '1.5px solid #A88148' : '1px solid #e5e7eb',
                backgroundColor: selectedKichCoId === sz.id ? '#A88148' : sz.soLuong <= 0 ? '#f9fafb' : '#ffffff',
                color: selectedKichCoId === sz.id ? '#ffffff' : sz.soLuong <= 0 ? '#9ca3af' : '#374151',
                textDecoration: sz.soLuong <= 0 ? 'line-through' : 'none',
                opacity: sz.soLuong <= 0 ? 0.5 : 1
              }"
              @click="selectedKichCoId = sz.id"
            >
              {{ sz.ten }}
            </button>
          </div>
        </div>

        <!-- Chọn Số lượng -->
        <div style="display: flex; align-items: center; justify-content: space-between; margin-top: 4px">
          <div style="font-size: 12px; font-weight: 600; color: #374151">SỐ LƯỢNG:</div>
          <div style="display: flex; align-items: center; border: 1px solid #e5e7eb; border-radius: 8px; overflow: hidden">
            <button
              type="button"
              style="width: 32px; height: 32px; border: none; background: #f9fafb; font-weight: 700; cursor: pointer"
              :disabled="selectQuantity <= 1"
              @click="selectQuantity > 1 && selectQuantity--"
            >-</button>
            <span style="width: 36px; text-align: center; font-size: 13px; font-weight: 600">{{ selectQuantity }}</span>
            <button
              type="button"
              style="width: 32px; height: 32px; border: none; background: #f9fafb; font-weight: 700; cursor: pointer"
              :disabled="!selectedVariantObj || selectQuantity >= selectedVariantObj.soLuong"
              @click="selectedVariantObj && selectQuantity < selectedVariantObj.soLuong && selectQuantity++"
            >+</button>
          </div>
        </div>

        <!-- Footer Buttons -->
        <div style="display: flex; justify-content: flex-end; gap: 8px; margin-top: 8px; padding-top: 10px; border-top: 1px solid #f3f4f6">
          <n-button size="small" @click="showVariantModal = false">
            Hủy
          </n-button>
          <n-button
            size="small"
            type="primary"
            :disabled="!selectedVariantObj || selectedVariantObj.soLuong <= 0"
            @click="handleConfirmAddFromModal"
          >
            Thêm vào giỏ hàng
          </n-button>
        </div>
      </div>
    </n-modal>
  </div>
</template>

<style scoped>
.chat-widget-container {
  position: fixed;
  bottom: 24px;
  right: 24px;
  z-index: 9999;
}

.chat-toggle-btn {
  width: 56px;
  height: 56px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
  transition: transform 0.3s ease;
}

.chat-toggle-btn:hover {
  transform: scale(1.08);
}

.chat-window {
  width: 380px;
  height: 580px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 12px 32px rgba(0,0,0,0.15);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  border: 1px solid rgba(0,0,0,0.06);
}

.bg-primary {
  background-color: v-bind('primaryColor');
}

.chat-header {
  padding: 16px;
  color: white;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-text .title {
  font-weight: 600;
  font-size: 15px;
}

.header-text .subtitle {
  font-size: 12px;
  opacity: 0.9;
  display: flex;
  align-items: center;
  gap: 4px;
}

.dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  display: inline-block;
}

.chat-body {
  flex: 1;
  padding: 16px;
  overflow-y: auto;
  background-color: #f9fafb;
  display: flex;
  flex-direction: column;
}

.welcome-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  padding: 32px 16px;
  margin-top: auto;
  margin-bottom: auto;
  gap: 12px;
}

.welcome-title {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
}

.welcome-subtitle {
  font-size: 13px;
  color: #6b7280;
  line-height: 1.6;
  max-width: 280px;
}

.message-bubble {
  padding: 10px 14px;
  border-radius: 12px;
  font-size: 14px;
  line-height: 1.5;
  max-width: 85%;
  word-wrap: break-word;
}

.message-wrapper {
  display: flex;
  margin-bottom: 12px;
}

.message-wrapper.mine {
  justify-content: flex-end;
}

.message-wrapper.theirs {
  justify-content: flex-start;
}

.message-bubble.mine {
  background-color: v-bind('primaryColor');
  color: white;
  border-bottom-right-radius: 4px;
}

.message-bubble.theirs {
  background-color: white;
  color: #374151;
  border: 1px solid #e5e7eb;
  border-bottom-left-radius: 4px;
}

.handoff-panel {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin: 16px 0 8px;
  padding: 0 20px;
}

.handoff-button {
  width: 100%;
  height: 34px;
  border-radius: 8px;
  border: 1px solid #e5e7eb;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  background: white;
  transition: all 0.2s ease;
}

.handoff-button:disabled {
  cursor: not-allowed;
  opacity: 0.7;
}

.handoff-button.auto-button {
  color: #059669;
  border-color: #a7f3d0;
}

.handoff-button.auto-button.active {
  color: white;
  background: #10b981;
  border-color: #10b981;
}

.handoff-button.auto-button:not(:disabled):hover {
  color: white;
  background: #10b981;
  border-color: #10b981;
}

.handoff-button.staff-button {
  color: #b7791f;
  border-color: #e5c07b;
}

.handoff-button.staff-button.active {
  color: white;
  background: v-bind('primaryColor');
  border-color: v-bind('primaryColor');
}

.handoff-button.staff-button:not(:disabled):hover {
  color: white;
  background: v-bind('primaryColor');
  border-color: v-bind('primaryColor');
}

.chat-footer {
  padding: 12px 16px;
  background: white;
  border-top: 1px solid #f3f4f6;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.powered-by {
  font-size: 11px;
  color: #9ca3af;
  text-align: center;
}

.powered-by .brand {
  color: v-bind('primaryColor');
  font-weight: 600;
}

.faq-section {
  padding: 12px 16px;
  border-top: 1px solid #f3f4f6;
  background-color: white;
}

.faq-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.faq-title {
  font-size: 11px;
  font-weight: 600;
  color: #9ca3af;
  letter-spacing: 0.05em;
}

.faq-toggle {
  padding: 2px 6px;
  border: 0;
  background: transparent;
  color: v-bind('primaryColor');
  font-size: 11px;
  font-weight: 600;
  cursor: pointer;
}

.faq-toggle:hover {
  opacity: 0.75;
}

.faq-tags {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
}

.faq-tag {
  padding: 6px 12px;
  border: 1px solid #e5e7eb;
  border-radius: 16px;
  font-size: 13px;
  color: #4b5563;
  cursor: pointer;
  background-color: #f9fafb;
  transition: all 0.2s ease;
  white-space: nowrap;
  flex-shrink: 0;
}

.faq-tag:hover {
  background-color: #f3f4f6;
  border-color: v-bind('primaryColor');
  color: v-bind('primaryColor');
}

.loading-state {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
  color: #6b7280;
  font-size: 14px;
}

.messages-list {
  display: flex;
  flex-direction: column;
}

.markdown-body :deep(img) {
  max-width: 100%;
  border-radius: 8px;
  margin: 8px 0;
  display: block;
}

.markdown-body :deep(a) {
  color: v-bind('primaryColor');
  text-decoration: underline;
  font-weight: 500;
}

.markdown-body :deep(p) {
  margin: 0 0 8px 0;
}

.markdown-body :deep(p:last-child) {
  margin: 0;
}

.markdown-body :deep(ul), .markdown-body :deep(ol) {
  margin: 4px 0 8px 0;
  padding-left: 20px;
}

.markdown-body :deep(strong) {
  font-weight: 600;
}

/* ===================== Mini Product Cards ===================== */
.chat-product-cards {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-top: 10px;
}

.chat-product-card {
  display: flex;
  align-items: center;
  gap: 10px;
  background: #fff;
  border: 1px solid #f0ede8;
  border-radius: 10px;
  padding: 8px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
  transition: box-shadow 0.2s;
}

.chat-product-card:hover {
  box-shadow: 0 3px 10px rgba(0,0,0,0.10);
}

/* Ảnh nhỏ bên trái */
.card-thumb {
  width: 60px;
  height: 60px;
  flex-shrink: 0;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  position: relative;
  background: #f9f5f0;
  display: flex;
  align-items: center;
  justify-content: center;
}

.card-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
  transition: transform 0.25s ease;
}

.card-thumb:hover img {
  transform: scale(1.08);
}

.card-thumb-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f9f5f0;
}

.card-thumb-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0,0,0,0.32);
  color: white;
  font-size: 11px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.2s;
  border-radius: 8px;
}

.card-thumb:hover .card-thumb-overlay {
  opacity: 1;
}

/* Thông tin bên phải */
.card-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.card-name {
  font-size: 12px;
  font-weight: 600;
  color: #1f2937;
  line-height: 1.3;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.card-price {
  display: flex;
  align-items: center;
  gap: 5px;
}

.price-main {
  font-size: 12px;
  font-weight: 600;
  color: v-bind('primaryColor');
}

.price-sale {
  font-size: 12px;
  font-weight: 700;
  color: v-bind('primaryColor');
}

.price-original {
  font-size: 11px;
  color: #9ca3af;
  text-decoration: line-through;
}

.card-btns {
  display: flex;
  gap: 5px;
  margin-top: 2px;
}

.card-btn {
  flex: 1;
  height: 26px;
  border-radius: 6px;
  border: none;
  font-size: 11px;
  font-weight: 600;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 3px;
  transition: all 0.18s ease;
  padding: 0 6px;
  white-space: nowrap;
}

.card-btn:disabled {
  opacity: 0.55;
  cursor: not-allowed;
}

.card-btn.cart-btn {
  background: white;
  color: v-bind('primaryColor');
  border: 1.5px solid v-bind('primaryColor');
}

.card-btn.cart-btn:not(:disabled):hover {
  background: v-bind('primaryColor');
  color: white;
}

.card-btn.buy-btn {
  background: v-bind('primaryColor');
  color: white;
}

.card-btn.buy-btn:not(:disabled):hover {
  opacity: 0.85;
  transform: translateY(-1px);
}

/* Separator giữa card và text */
.card-text-divider {
  height: 1px;
  background: #f0ede8;
  margin: 8px 0;
  border-radius: 1px;
}

/* markdown-body khi đứng sau card: bỏ margin-top */
.chat-product-cards + .card-text-divider + .markdown-body,
.card-text-divider + .markdown-body {
  margin-top: 0;
}
.rating-container {
  padding: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
  background-color: #f9fafb;
}

.rating-card {
  width: 100%;
  max-width: 360px;
  background: #ffffff;
  border-radius: 16px;
  padding: 24px 20px;
  box-shadow: 0 10px 25px -5px rgba(0, 0, 0, 0.05), 0 8px 10px -6px rgba(0, 0, 0, 0.01);
  border: 1px solid #f3f4f6;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}

.rating-icon-wrapper {
  width: 52px;
  height: 52px;
  border-radius: 50%;
  background: #fdf8f0;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 12px;
}

.rating-header {
  margin-bottom: 16px;
}

.rating-title {
  font-size: 17px;
  font-weight: 700;
  color: #111827;
  margin: 0 0 6px 0;
}

.rating-desc {
  font-size: 13px;
  color: #6b7280;
  line-height: 1.4;
  margin: 0;
}

.rating-stars {
  display: flex;
  justify-content: center;
  margin-bottom: 18px;
}

.rating-stars :deep(.n-rate) {
  gap: 8px;
}

.rating-stars :deep(.n-rate-item) {
  font-size: 30px !important;
}

.rating-input {
  width: 100%;
  margin-bottom: 20px;
}

.custom-rating-textarea :deep(.n-input__border),
.custom-rating-textarea :deep(.n-input__state-border) {
  border-radius: 10px !important;
}

.rating-actions {
  display: flex;
  gap: 10px;
  width: 100%;
}

.btn-skip {
  flex: 1;
  height: 40px !important;
  border-radius: 10px !important;
  background-color: #f3f4f6 !important;
  color: #4b5563 !important;
  font-weight: 600 !important;
  border: none !important;
  transition: all 0.2s ease !important;
}

.btn-skip:hover {
  background-color: #e5e7eb !important;
  color: #1f2937 !important;
}

.btn-submit {
  flex: 1.4;
  height: 40px !important;
  border-radius: 10px !important;
  background-color: #A88148 !important;
  color: #ffffff !important;
  font-weight: 600 !important;
  border: none !important;
  box-shadow: 0 2px 6px rgba(168, 129, 72, 0.3) !important;
  transition: all 0.2s ease !important;
}

.btn-submit:hover {
  background-color: #8c6834 !important;
  box-shadow: 0 4px 10px rgba(168, 129, 72, 0.4) !important;
}

.rating-success {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 12px 0;
}

.success-icon-badge {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background-color: #f0fdf4;
  display: flex;
  align-items: center;
  justify-content: center;
}

.loading-subtext {
  font-size: 12px;
  color: #9ca3af;
  margin-top: 12px;
}
</style>
