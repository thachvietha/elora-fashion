package udpm.hn.server.infrastructure.vnpay.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QueryTransactionRequest {
  private String txnRef; // Mã đơn hàng
  private String transDate; // Ngày tạo đơn yyyyMMddHHmmss
  private String orderInfo; // Mô tả
}
