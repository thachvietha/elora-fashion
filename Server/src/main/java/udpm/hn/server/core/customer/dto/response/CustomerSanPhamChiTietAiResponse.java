package udpm.hn.server.core.customer.dto.response;

import java.math.BigDecimal;

public interface CustomerSanPhamChiTietAiResponse {
  String getSanPhamId();
  String getTenSanPham();
  String getMaSanPham();
  String getId();
  String getMaSanPhamChiTiet();
  Long getSoLuong();
  BigDecimal getGiaBan();
  BigDecimal getGiaBanSauGiam();
  BigDecimal getGiaTriGiamGia();
  String getTenMauSac();
  String getTenKichCo();
  String getDuongDanAnh();
}
