package udpm.hn.server.core.customer.dto.request;

import lombok.Data;

import java.util.List;

@Data
public class GioHangValidateRequest {
    private List<GioHangItem> items;

    @Data
    public static class GioHangItem {
        private String variantId;
        private Integer quantity;
    }
}
