package udpm.hn.server.core.admin.sanpham.dto.response;

import java.math.BigDecimal;

public interface SanPhamChiTietResponse {

  Integer getOrderNumber();

  String getId();

  String getMaSanPhamChiTiet();

  String getSanPhamId();

  String getMaSanPham();

  String getTenSanPham();

  String getMauSacId();

  String getTenMauSac();

  String getKichCoId();

  String getTenKichCo();

  Long getSoLuong();

  BigDecimal getGiaBan();

  String getAnhSanPham();

  String getQrCode();

  Integer getTrangThai();

  // Thông tin đợt giảm giá
  BigDecimal getGiaTriGiamGia();

  BigDecimal getGiaSauGiam();

  String getTenDotGiamGia();
}
