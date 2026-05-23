package udpm.hn.server.core.admin.nhanvien.dto.response;

import java.time.LocalDate;
import udpm.hn.server.core.common.base.IsIdentify;

public interface ADNhanVienResponse extends IsIdentify {
  Integer getOrderNumber();

  String getMaNhanVien();

  String getHoVaTen();

  String getCccd();

  LocalDate getNgaySinh();

  String getGioiTinh();

  String getSoDienThoai();

  String getEmail();

  String getDiaChi();

  String getAnhNhanVien();

  Integer getTrangThai();

  String getTenVaiTro();
}
