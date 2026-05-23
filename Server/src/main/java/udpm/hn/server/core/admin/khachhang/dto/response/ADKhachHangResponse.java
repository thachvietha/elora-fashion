package udpm.hn.server.core.admin.khachhang.dto.response;

import java.time.LocalDate;
import udpm.hn.server.core.common.base.IsIdentify;

public interface ADKhachHangResponse extends IsIdentify {
  Integer getOrderNumber();

  String getMaKhachHang();

  String getHoVaTen();

  LocalDate getNgaySinh();

  String getGioiTinh();

  String getAnhKhachHang();

  String getSoDienThoai();

  String getEmail();

  Integer getTrangThai();

  String getDiaChiId();

  String getDiaChiChiTiet();

  Boolean getDiaChiMacDinh();

  String getMaTinhThanh();

  String getTinhThanh();

  String getMaPhuongXa();

  String getPhuongXa();
}
