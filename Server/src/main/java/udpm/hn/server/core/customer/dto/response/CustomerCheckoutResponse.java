package udpm.hn.server.core.customer.dto.response;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CustomerCheckoutResponse {
  private String orderId;
  private String orderCode;
  private String paymentUrl;
  private BigDecimal totalAmount;

  /**
   * Vé tra cứu, chỉ cấp cho đơn của khách vãng lai (null nếu khách đã đăng nhập).
   *
   * <p>Sau khi đặt hàng, khách còn phải quay lại đơn ở vài chỗ không đi qua trang tra cứu: banner
   * "đơn chờ thanh toán" ở giỏ hàng, màn kết quả thanh toán, và luồng thanh toán lại. Cấp vé ngay
   * tại đây để những chỗ đó có bằng chứng hợp lệ mà không bắt khách nhập lại mã đơn.
   */
  private String traCuuToken;
}
