package udpm.hn.server.core.customer.dto.request;

import lombok.Getter;
import lombok.Setter;

/**
 * Tra cứu đơn của khách vãng lai bằng mã đơn.
 *
 * <p>Khớp CHÍNH XÁC, trả về đúng một đơn. Trước đây so bằng {@code LIKE '%term%'} và còn chấp nhận
 * cả số điện thoại, nên gõ "HD" là liệt kê được đơn của mọi khách.
 *
 * <p>Mã đơn do {@code Helper.randomMaALLEntity} sinh bằng SecureRandom, 9 ký tự từ bộ 36 → khoảng
 * 10^14 tổ hợp, không dò được. Các thao tác sau đó (xem, huỷ, sửa) còn phải kèm vé tra cứu.
 */
@Getter
@Setter
public class TraCuuDonHangRequest {
  private String maHoaDon;
}
