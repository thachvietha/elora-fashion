package udpm.hn.server.core.customer.dto.response;

import java.math.BigDecimal;

public interface CustomerSanPhamChiTietOnlineResponse {
    Long getOrderNumber();
    String getId();
    String getSanPhamId();
    String getMaSanPham();
    String getTenSanPham();
    String getMaSanPhamChiTiet();
    String getDuongDanAnh();
    Long getSoLuong();
    BigDecimal getGiaBan();
    BigDecimal getGiaTriGiamGia();
    BigDecimal getGiaBanSauGiam();
    String getMauSacId();
    String getTenMauSac();
    String getMaMauHex();
    String getKichCoId();
    String getTenKichCo();
}
