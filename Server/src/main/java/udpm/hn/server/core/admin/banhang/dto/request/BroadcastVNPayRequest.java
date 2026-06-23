package udpm.hn.server.core.admin.banhang.dto.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BroadcastVNPayRequest {
    private Long amount;
    private String orderCode;
    private String paymentUrl;
    private String action; // "SHOW" or "CLOSE" or "SUCCESS"
    
    // Thêm các thông tin chi tiết
    private String customerName;
    private String customerPhone;
    private String customerAddress;
    private String customerEmail;
    private String deliveryType; // "Tại quầy" or "Giao hàng"
    private Long shippingFee;
    private String discountVoucher;
    private String discountDescription;
    private Long discountAmount;
    private Long totalBeforeDiscount;
    private Long totalAfterDiscount;
}
