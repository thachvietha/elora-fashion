package udpm.hn.server.core.customer.dto.response;

import java.math.BigDecimal;

public interface CustomerDonHangSanPhamResponse {
  String getHoaDonChiTietId();

  String getSanPhamChiTietId();

  String getTenSanPham();

  String getTenMauSac();

  String getTenKichCo();

  Long getSoLuong();

  Long getSoLuongTonKho();

  BigDecimal getDonGia();

  BigDecimal getThanhTien();

  String getAnhSanPham();

  String getSanPhamId();
}
