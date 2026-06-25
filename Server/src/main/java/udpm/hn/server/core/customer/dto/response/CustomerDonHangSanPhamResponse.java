package udpm.hn.server.core.customer.dto.response;

import java.math.BigDecimal;

public interface CustomerDonHangSanPhamResponse {
    String getTenSanPham();
    String getTenMauSac();
    String getTenKichCo();
    Long getSoLuong();
    BigDecimal getDonGia();
    BigDecimal getThanhTien();
    String getAnhSanPham();
}
