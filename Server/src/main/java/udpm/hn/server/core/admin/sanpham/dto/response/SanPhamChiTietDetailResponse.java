package udpm.hn.server.core.admin.sanpham.dto.response;

import java.math.BigDecimal;

public interface SanPhamChiTietDetailResponse {

  String getId();

  String getMaSanPhamChiTiet();

  String getSanPhamId();

  String getMaSanPham();

  String getTenSanPham();

  String getThuongHieuId();

  String getTenThuongHieu();

  String getChatLieuId();

  String getTenChatLieu();

  String getCoAoId();

  String getTenCoAo();

  String getTayAoId();

  String getTenTayAo();

  String getXuatXuId();

  String getTenXuatXu();

  String getMauSacId();

  String getTenMauSac();

  String getKichCoId();

  String getTenKichCo();

  BigDecimal getGiaBan();

  Long getSoLuong();

  String getMoTa();

  String getAnhSanPham();

  String getQrCode();

  Integer getTrangThai();
}
