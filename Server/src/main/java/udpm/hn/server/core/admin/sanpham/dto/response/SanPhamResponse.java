package udpm.hn.server.core.admin.sanpham.dto.response;

import java.math.BigDecimal;

public interface SanPhamResponse {

  Integer getOrderNumber();

  String getId();

  String getMaSanPham();

  String getTenSanPham();

  String getThuongHieuId();

  String getTenThuongHieu();

  String getChatLieuId();

  String getTenChatLieu();

  String getXuatXuId();

  String getTenXuatXu();

  Long getSoLuongTon();

  BigDecimal getGiaTriGiamGia();

  String getTenDotGiamGia();

  Integer getTrangThai();
}
