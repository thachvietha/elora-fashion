package udpm.hn.server.core.customer.dto.request;

import java.util.List;
import lombok.Data;

@Data
public class GioHangValidateRequest {
  private List<GioHangItem> items;

  @Data
  public static class GioHangItem {
    private String variantId;
    private Integer quantity;
  }
}
