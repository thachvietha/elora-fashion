package udpm.hn.server.core.admin.hoadon.dto.response;

import java.math.BigDecimal;

public interface SanPhamHoaDonChiTietResponse {
    Long getOrderNumber();

    String getMaSanPham();

    String getTenSanPham();

    String getTenMauSac();

    String getTenKichCo();

    Integer getSoLuong();

    BigDecimal getDonGia();

    BigDecimal getThanhTien();
    BigDecimal getMaxDonGia();
}
