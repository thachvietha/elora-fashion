package udpm.hn.server.core.customer.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GioHangValidateResponse {
    private boolean valid;
    private String message;
    private List<GioHangItemValidated> items;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class GioHangItemValidated {
        private String variantId;
        private boolean valid;
        private String message;
        private Long soLuongConLai;
        private BigDecimal giaBan;
        private BigDecimal giaBanSauGiam;
    }
}
