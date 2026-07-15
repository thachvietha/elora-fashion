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
}
