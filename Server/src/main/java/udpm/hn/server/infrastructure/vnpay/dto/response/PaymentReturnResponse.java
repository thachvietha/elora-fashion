package udpm.hn.server.infrastructure.vnpay.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentReturnResponse {
  private String vnpAmount;
  private String vnpBankCode;
  private String vnpBankTranNo;
  private String vnpCardType;
  private String vnpOrderInfo;
  private String vnpPayDate;
  private String vnpResponseCode;
  private String vnpTmnCode;
  private String vnpTransactionNo;
  private String vnpTransactionStatus;
  private String vnpTxnRef;
  private String vnpSecureHash;
  private boolean isValid;
  private String message;
}
