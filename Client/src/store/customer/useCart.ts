import { defineStore } from 'pinia'

export interface CartItem {
  variantId: string
  sanPhamId: string        // parent product id — used for price refresh
  productName: string
  maSanPhamChiTiet: string
  mauSac: string
  kichCo: string
  giaBan: number           // current price (updated on refresh)
  giaSauGiam: number | null
  // Ảnh chụp giá tại thời điểm thêm vào giỏ, dùng để cảnh báo khi giá đổi.
  // giaBanKhiThem = giá niêm yết, giaSauGiamKhiThem = giá sau đợt giảm giá (null nếu không có đợt).
  // So sánh cảnh báo phải lấy cùng tầng: (giaSauGiamKhiThem ?? giaBanKhiThem) với (giaSauGiam ?? giaBan).
  giaBanKhiThem: number
  giaSauGiamKhiThem: number | null
  soLuong: number
  image: string
  stock: number
}

export const useCartStore = defineStore('customer-cart', {
  state: () => ({
    items: [] as CartItem[],
    selectedCheckoutIds: [] as string[],
  }),
  getters: {
    totalItemsCount(state) {
      return state.items.length
    },
    selectedItems(state) {
      if (state.selectedCheckoutIds.length === 0) return state.items
      return state.items.filter(i => state.selectedCheckoutIds.includes(i.variantId))
    },
    totalPriceBeforeDiscount(state) {
      return state.items.reduce((total, item) => total + item.giaBan * item.soLuong, 0)
    },
    totalPriceAfterDiscount(state) {
      return state.items.reduce((total, item) => {
        const finalPrice = item.giaSauGiam !== null && item.giaSauGiam !== undefined ? item.giaSauGiam : item.giaBan
        return total + finalPrice * item.soLuong
      }, 0)
    },
    totalDiscountAmount(): number {
      return this.totalPriceBeforeDiscount - this.totalPriceAfterDiscount
    }
  },
  actions: {
    addToCart(item: Omit<CartItem, 'soLuong'>, quantity = 1, silent = false) {
      const existing = this.items.find(x => x.variantId === item.variantId)
      if (existing) {
        const newQty = existing.soLuong + quantity
        if (newQty > item.stock) {
          existing.soLuong = item.stock
          if (!silent) window.$message?.warning('Số lượng trong giỏ hàng đã đạt giới hạn tồn kho')
        } else {
          existing.soLuong = newQty
          if (!silent) window.$message?.success('Đã cập nhật số lượng trong giỏ hàng')
        }
      } else {
        if (quantity > item.stock) {
          quantity = item.stock
        }
        this.items.push({
          ...item,
          soLuong: quantity,
          giaBanKhiThem: item.giaBanKhiThem ?? item.giaBan,
          giaSauGiamKhiThem: item.giaSauGiamKhiThem !== undefined ? item.giaSauGiamKhiThem : item.giaSauGiam,
        })
        if (!silent) window.$message?.success('Thêm sản phẩm vào giỏ hàng thành công')
      }
    },
    updateQuantity(variantId: string, quantity: number) {
      const item = this.items.find(x => x.variantId === variantId)
      if (item) {
        if (quantity <= 0) {
          this.removeItem(variantId)
        } else if (quantity > item.stock) {
          item.soLuong = item.stock
          window.$message?.warning(`Sản phẩm này chỉ còn ${item.stock} cái trong kho`)
        } else {
          item.soLuong = quantity
        }
      }
    },
    removeItem(variantId: string) {
      this.items = this.items.filter(x => x.variantId !== variantId)
      window.$message?.success('Đã xoá sản phẩm khỏi giỏ hàng')
    },
    clearCart() {
      this.items = []
    }
  },
  persist: true
})

// Đồng bộ giỏ hàng giữa các tab: pinia-plugin-persistedstate chỉ ghi vào
// localStorage, nó không tự đồng bộ ngược lại các tab khác đang mở. Lắng
// nghe sự kiện `storage` (chỉ bắn ở các tab KHÁC, không bắn ở tab vừa ghi)
// để nạp lại state mới nhất mỗi khi tab khác thay đổi giỏ hàng.
if (typeof window !== 'undefined') {
  window.addEventListener('storage', (event) => {
    if (event.key !== 'customer-cart' || !event.newValue) return
    try {
      const parsed = JSON.parse(event.newValue)
      const store = useCartStore()
      store.$patch({
        items: parsed.items ?? [],
        selectedCheckoutIds: parsed.selectedCheckoutIds ?? [],
      })
    } catch (_) {
      // Dữ liệu từ tab khác không hợp lệ — bỏ qua
    }
  })
}

/**
 * Hai mốc giá của một dòng giỏ hàng: giá khách thực trả lúc thêm vào giỏ và giá thực trả bây giờ.
 *
 * <p>Cả hai đều lấy cùng một tầng (đã tính đợt giảm giá) nên so được trực tiếp với nhau. Trả về
 * null khi số tiền thực trả không đổi — ví dụ chỉ giá niêm yết đổi còn giá sau giảm giữ nguyên,
 * lúc đó không có gì đáng để cảnh báo.
 */
export function thayDoiGia(item: {
  giaBan: number
  giaSauGiam: number | null
  giaBanKhiThem?: number
  giaSauGiamKhiThem?: number | null
}): { giaCu: number; giaMoi: number } | null {
  const giaCu = item.giaSauGiamKhiThem ?? item.giaBanKhiThem ?? item.giaBan
  const giaMoi = item.giaSauGiam ?? item.giaBan
  return giaCu === giaMoi ? null : { giaCu, giaMoi }
}
