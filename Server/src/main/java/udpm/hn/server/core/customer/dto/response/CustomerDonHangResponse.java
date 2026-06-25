package udpm.hn.server.core.customer.dto.response;

import udpm.hn.server.core.common.base.IsIdentify;

import java.math.BigDecimal;

public interface CustomerDonHangResponse extends IsIdentify {
    String getMaHoaDon();
    String getHoVaTen();
    String getSoDienThoai();
    BigDecimal getTongTienSauGiam();
    BigDecimal getPhiVanChuyen();
    String getTrangThaiHoaDon();
    Long getNgayTao();
    Long getSoLuongSanPham();
}
