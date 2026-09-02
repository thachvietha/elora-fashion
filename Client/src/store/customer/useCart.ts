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

/**
 * Khoá định danh một DÒNG trong giỏ, không phải một biến thể.
 *
 * <p>Giống cách bán tại quầy khoá theo (hoá đơn, biến thể, đơn giá): thêm cùng biến thể ở hai mức
 * giá khác nhau sẽ thành hai dòng riêng, thêm ở cùng mức giá thì gộp số lượng. Khoá tính từ giá
 * lúc thêm — giá trị này không đổi sau khi thêm nên dòng giữ nguyên định danh kể cả khi giá hiện
 * tại được làm mới.
 */
export function dongIdCuaMuc(item: {
  variantId: string
  giaBan: number
  giaBanKhiThem?: number
  giaSauGiamKhiThem?: number | null
}): string {
  const giaLucThem = item.giaSauGiamKhiThem ?? item.giaBanKhiThem ?? item.giaBan
  return item.variantId + '::' + giaLucThem
}

/**
 * Đơn giá thực tính của một dòng giỏ hàng = GIÁ HIỆN TẠI trên server.
 *
 * <p>Không dùng giá lúc thêm vào giỏ: khi đặt hàng, server luôn tính lại theo giá hiện tại và bỏ
 * qua mọi giá do trình duyệt gửi lên. Nếu giỏ hiển thị giá cũ thì đó là con số khách không bao giờ
 * phải trả. Việc giá đã đổi được nói riêng bằng dòng cảnh báo "Giá đã tăng/giảm X → Y", như vậy đủ
 * để khách biết mà số tiền vẫn khớp với màn thanh toán.
 */
export function donGiaDong(item: { giaBan: number; giaSauGiam: number | null }): number {
  return item.giaSauGiam ?? item.giaBan
}

/** Giá niêm yết hiện tại, dùng cho số gạch ngang cạnh giá bán. */
export function giaNiemYetDong(item: { giaBan: number }): number {
  return item.giaBan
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
      return state.items.filter(i => state.selectedCheckoutIds.includes(dongIdCuaMuc(i)))
    },
    totalPriceBeforeDiscount(state) {
      return state.items.reduce((total, item) => total + giaNiemYetDong(item) * item.soLuong, 0)
    },
    totalPriceAfterDiscount(state) {
      return state.items.reduce((total, item) => total + donGiaDong(item) * item.soLuong, 0)
    },
    totalDiscountAmount(): number {
      return this.totalPriceBeforeDiscount - this.totalPriceAfterDiscount
    }
  },
  actions: {
    addToCart(item: Omit<CartItem, 'soLuong'>, quantity = 1, silent = false) {
      const muc = {
        ...item,
        giaBanKhiThem: item.giaBanKhiThem ?? item.giaBan,
        giaSauGiamKhiThem:
          item.giaSauGiamKhiThem !== undefined ? item.giaSauGiamKhiThem : item.giaSauGiam,
      }
      const dongId = dongIdCuaMuc(muc)

      // Tồn kho là của cả biến thể nên phải cộng dồn mọi dòng đang trỏ tới nó,
      // nếu không khách tách thành nhiều dòng là vượt được tồn kho.
      const daCoTrongGio = this.items
        .filter(x => x.variantId === item.variantId)
        .reduce((tong, x) => tong + x.soLuong, 0)
      const conThemDuoc = item.stock - daCoTrongGio
      if (conThemDuoc <= 0) {
        if (!silent) window.$message?.warning('Số lượng trong giỏ hàng đã đạt giới hạn tồn kho')
        return
      }
      const soLuongThem = Math.min(quantity, conThemDuoc)
      const chamTran = soLuongThem < quantity

      const existing = this.items.find(x => dongIdCuaMuc(x) === dongId)
      if (existing) {
        existing.soLuong += soLuongThem
        if (!silent) {
          if (chamTran) window.$message?.warning('Số lượng trong giỏ hàng đã đạt giới hạn tồn kho')
          else window.$message?.success('Đã cập nhật số lượng trong giỏ hàng')
        }
      } else {
        this.items.push({ ...muc, soLuong: soLuongThem })
        if (!silent) {
          if (chamTran) window.$message?.warning('Số lượng trong giỏ hàng đã đạt giới hạn tồn kho')
          else window.$message?.success('Thêm sản phẩm vào giỏ hàng thành công')
        }
      }
    },
    updateQuantity(dongId: string, quantity: number) {
      const item = this.items.find(x => dongIdCuaMuc(x) === dongId)
      if (!item) return
      if (quantity <= 0) {
        this.removeItem(dongId)
        return
      }
      // Trần là tồn kho trừ đi phần các dòng khác của cùng biến thể đang chiếm
      const cacDongKhac = this.items
        .filter(x => x.variantId === item.variantId && dongIdCuaMuc(x) !== dongId)
        .reduce((tong, x) => tong + x.soLuong, 0)
      const toiDa = item.stock - cacDongKhac
      if (quantity > toiDa) {
        item.soLuong = Math.max(1, toiDa)
        window.$message?.warning(`Sản phẩm này chỉ còn ${toiDa} cái có thể đặt thêm`)
      } else {
        item.soLuong = quantity
      }
    },
    removeItem(dongId: string) {
      this.items = this.items.filter(x => dongIdCuaMuc(x) !== dongId)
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
