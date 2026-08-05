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
  giaBanKhiThem: number    // price snapshot at time of add-to-cart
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
