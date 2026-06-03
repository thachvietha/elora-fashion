package udpm.hn.server.infrastructure.vnpay.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentRequest {
  private long amount; // Số tiền (VND, không có phần thập phân)
  private String orderInfo; // Thông tin đơn hàng
  private String orderType; // Loại đơn hàng (other, billpayment, fashion...)
  private String txnRef; // Mã đơn hàng (unique)
  private String bankCode; // Mã ngân hàng (để trống = hiện danh sách)
  private String language; // vn hoặc en
}
