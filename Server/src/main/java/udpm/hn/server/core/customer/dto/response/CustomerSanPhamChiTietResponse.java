package udpm.hn.server.core.customer.dto.response;

import java.math.BigDecimal;

public interface CustomerSanPhamChiTietResponse {
    String getId();
    String getMaSanPhamChiTiet();
    Long getSoLuong();
    BigDecimal getGiaBan();
    BigDecimal getGiaBanSauGiam();
    String getMauSacId();
    String getTenMauSac();
    String getMaMauHex();
    String getKichCoId();
    String getTenKichCo();
}
