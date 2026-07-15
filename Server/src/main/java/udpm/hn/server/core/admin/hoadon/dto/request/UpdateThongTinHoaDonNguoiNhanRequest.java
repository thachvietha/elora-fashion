package udpm.hn.server.core.admin.hoadon.dto.request;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UpdateThongTinHoaDonNguoiNhanRequest {

  String hoVaTenKhachHang;

  String soDienThoaiKhachHang;

  String emailKhachHang;
  String ghiChu;
  String diaChiKhachHang;

  String diaChiId;
  
  java.math.BigDecimal phiVanChuyen;
}
