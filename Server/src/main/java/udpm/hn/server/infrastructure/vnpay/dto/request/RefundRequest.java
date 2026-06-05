package udpm.hn.server.infrastructure.vnpay.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RefundRequest {
  private String txnRef; // Mã đơn hàng gốc
  private long amount; // Số tiền hoàn (VND)
  private String transactionType; // 02 = hoàn toàn phần, 03 = hoàn một phần
  private String transDate; // Ngày tạo giao dịch gốc yyyyMMddHHmmss
  private String user; // Người thực hiện hoàn tiền
  private String orderInfo; // Lý do hoàn tiền
}
