import { getVariantStock, type VariantStockResponse } from '@/service/api/customer/giohang'
import { useCartStore, type CartItem } from '@/store/customer/useCart'

type MucThem = Omit<CartItem, 'soLuong'>

function dinhDangTien(v: number) {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(v)
}

/**
 * Đối chiếu giá với server ngay trước khi bỏ vào giỏ.
 *
 * <p>Trang chi tiết sản phẩm chỉ tải giá một lần lúc mở, khách để đó vài phút rồi mới bấm thêm thì
 * giá trên màn hình có thể đã cũ. Hàm này hỏi lại server, nếu giá vẫn thế thì thêm luôn, nếu đã đổi
 * thì hỏi khách có đồng ý thêm theo giá mới không — khách nhìn giá nào cũng biết trước, không bị
 * bất ngờ khi mở giỏ hàng.
 *
 * <p>Server không trả lời được thì vẫn cho thêm bằng dữ liệu đang có; bước xem trước và bước tạo
 * đơn ở màn thanh toán đều tính lại giá nên tiền không thể sai.
 *
 * @returns dữ liệu mới nhất của biến thể (null nếu không hỏi được) và việc đã thêm hay chưa
 */
export async function themVaoGioSauKhiDoiChieu(
  muc: MucThem,
  soLuong = 1
): Promise<{ daThem: boolean; moiNhat: VariantStockResponse | null }> {
  const cartStore = useCartStore()

  let moiNhat: VariantStockResponse | null = null
  try {
    moiNhat = await getVariantStock(muc.variantId)
  } catch {
    cartStore.addToCart(muc, soLuong)
    return { daThem: true, moiNhat: null }
  }

  const giaDangHien = Number(muc.giaSauGiam ?? muc.giaBan)
  const giaMoi = Number(moiNhat.giaBanSauGiam ?? moiNhat.giaBan)

  const mucMoi: MucThem = {
    ...muc,
    giaBan: moiNhat.giaBan,
    giaSauGiam: moiNhat.giaBanSauGiam ?? null,
    giaBanKhiThem: moiNhat.giaBan,
    giaSauGiamKhiThem: moiNhat.giaBanSauGiam ?? null,
    stock: moiNhat.soLuong,
  }

  if (moiNhat.soLuong <= 0) {
    window.$message?.error('Sản phẩm này vừa hết hàng')
    return { daThem: false, moiNhat }
  }

  if (giaMoi === giaDangHien) {
    cartStore.addToCart(mucMoi, soLuong)
    return { daThem: true, moiNhat }
  }

  const tang = giaMoi > giaDangHien
  if (!window.$dialog) {
    cartStore.addToCart(mucMoi, soLuong)
    return { daThem: true, moiNhat }
  }

  const daThem = await new Promise<boolean>((resolve) => {
    let daTraLoi = false
    const traLoi = (dongY: boolean) => {
      if (daTraLoi) return true
      daTraLoi = true
      if (dongY) cartStore.addToCart(mucMoi, soLuong)
      resolve(dongY)
      return true
    }
    window.$dialog!.warning({
      title: tang ? 'Giá sản phẩm đã tăng' : 'Giá sản phẩm đã giảm',
      content: `${muc.productName} (${muc.mauSac} - ${muc.kichCo}) hiện có giá `
        + `${dinhDangTien(giaMoi)}, không còn là ${dinhDangTien(giaDangHien)} như đang hiển thị.\n\n`
        + 'Bạn có muốn thêm vào giỏ theo giá mới không?',
      positiveText: 'Thêm theo giá mới',
      negativeText: 'Không thêm',
      positiveButtonProps: { color: '#A98248' },
      onPositiveClick: () => traLoi(true),
      onNegativeClick: () => traLoi(false),
      onClose: () => traLoi(false),
      onMaskClick: () => traLoi(false),
    })
  })

  return { daThem, moiNhat }
}

/**
 * Thêm nhiều sản phẩm vào giỏ theo giá hiện tại — dùng cho nút "Mua lại" đơn cũ.
 *
 * <p>Đơn cũ lưu \`donGia\` tại thời điểm đặt, có thể đã lỗi thời hàng tháng. Lấy giá đó bỏ thẳng vào
 * giỏ là sai. Ở đây hỏi lại server từng biến thể rồi thêm theo giá mới nhất, bỏ qua thứ đã hết hàng.
 *
 * <p>Không hỏi từng sản phẩm một như khi thêm lẻ vì mua lại thường có nhiều dòng, mở liên tiếp
 * mấy hộp thoại sẽ rất khó chịu; giá đổi thì cứ lấy giá mới, giỏ hàng tự hiện ra là đủ.
 *
 * @returns số dòng đã thêm và tên những sản phẩm đã hết hàng
 */
export async function themNhieuVaoGioTheoGiaMoi(
  dsMuc: { muc: MucThem; soLuong: number }[]
): Promise<{ daThem: number; hetHang: string[] }> {
  const cartStore = useCartStore()

  const dsMoiNhat = await Promise.all(
    dsMuc.map(({ muc }) => getVariantStock(muc.variantId).catch(() => null))
  )

  let daThem = 0
  const hetHang: string[] = []

  dsMuc.forEach(({ muc, soLuong }, i) => {
    const moiNhat = dsMoiNhat[i]
    if (!moiNhat) {
      cartStore.addToCart(muc, soLuong, true)
      daThem++
      return
    }
    if (moiNhat.soLuong <= 0) {
      hetHang.push(muc.productName)
      return
    }
    cartStore.addToCart(
      {
        ...muc,
        giaBan: moiNhat.giaBan,
        giaSauGiam: moiNhat.giaBanSauGiam ?? null,
        giaBanKhiThem: moiNhat.giaBan,
        giaSauGiamKhiThem: moiNhat.giaBanSauGiam ?? null,
        stock: moiNhat.soLuong,
      },
      soLuong,
      true
    )
    daThem++
  })

  return { daThem, hetHang }
}

/** Câu thông báo gộp sau khi mua lại một đơn cũ. */
export function baoKetQuaMuaLai(kq: { daThem: number; hetHang: string[] }) {
  if (kq.daThem > 0) {
    window.$message?.success(`Đã thêm ${kq.daThem} sản phẩm vào giỏ hàng`)
  }
  if (kq.hetHang.length > 0) {
    window.$message?.warning(`Đã hết hàng, không thêm được: ${kq.hetHang.join(', ')}`)
  }
  if (kq.daThem === 0 && kq.hetHang.length === 0) {
    window.$message?.warning('Không thêm được sản phẩm nào vào giỏ hàng')
  }
}
