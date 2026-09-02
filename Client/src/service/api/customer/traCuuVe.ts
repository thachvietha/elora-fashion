/**
 * Vé tra cứu đơn hàng của khách vãng lai.
 *
 * Khách không đăng nhập nên không có token đăng nhập. Vé là bằng chứng đã vượt qua bước nhập mã
 * đơn + số điện thoại, do server ký và cấp; mọi lời gọi tới `/api/v1/public/hoa-don/{id}/...` đều
 * phải kèm nó, nếu không server trả 403.
 *
 * Lưu ở `sessionStorage` — mất khi đóng tab, đúng với tính chất một phiên tra cứu ngắn.
 */

const KHOA_VE = 'tra_cuu_ve'

/** Lưu theo từng đơn: vé của đơn A không dùng được cho đơn B nên phải tra đúng đơn. */
type BanDoVe = Record<string, string>

function docTatCa(): BanDoVe {
  try {
    const raw = sessionStorage.getItem(KHOA_VE)
    return raw ? (JSON.parse(raw) as BanDoVe) : {}
  } catch {
    return {}
  }
}

export function luuVe(hoaDonId: string, ve: string | null | undefined) {
  if (!hoaDonId || !ve) return
  try {
    const banDo = docTatCa()
    banDo[hoaDonId] = ve
    sessionStorage.setItem(KHOA_VE, JSON.stringify(banDo))
  } catch {
    // Chế độ ẩn danh hoặc hết dung lượng — bỏ qua, lần gọi sau sẽ nhận 403 và yêu cầu tra cứu lại
  }
}

export function layVe(hoaDonId: string): string {
  return docTatCa()[hoaDonId] ?? ''
}

/** Header gắn kèm mọi request public theo id hoá đơn. */
export function headerVe(hoaDonId: string): Record<string, string> {
  const ve = layVe(hoaDonId)
  return ve ? { 'X-Tra-Cuu-Token': ve } : {}
}

export function xoaVe(hoaDonId: string) {
  try {
    const banDo = docTatCa()
    delete banDo[hoaDonId]
    sessionStorage.setItem(KHOA_VE, JSON.stringify(banDo))
  } catch {
    // Không xoá được cũng không sao, vé tự hết hạn sau 30 phút
  }
}
