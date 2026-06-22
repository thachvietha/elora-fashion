package udpm.hn.server.core.customer.dto.request;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class CustomerCheckoutRequest {
    private String hoVaTen;
    private String soDienThoai;
    private String email;
    private String ghiChu;

    private String tinhThanh;
    private String tinhThanhCode;
    private String quanHuyen;
    private String quanHuyenCode;
    private String phuongXa;
    private String phuongXaCode;
    private String diaChiChiTiet;

    private String paymentMethod; // "COD" or "VNPAY"
    private String phieuGiamGiaId; // optional voucher UUID
    private BigDecimal phiVanChuyen;
    private List<Item> items;

    @Getter
    @Setter
    public static class Item {
        private String productDetailId;
        private Long quantity;
    }
}
