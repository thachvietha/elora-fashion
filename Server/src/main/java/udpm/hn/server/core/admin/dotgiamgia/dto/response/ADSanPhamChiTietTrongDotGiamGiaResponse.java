package udpm.hn.server.core.admin.dotgiamgia.dto.response;

import java.math.BigDecimal;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ADSanPhamChiTietTrongDotGiamGiaResponse {
  String id;
  String idSanPham;
  String hinhAnh;
  String maSanPhamChiTiet;
  String tenSanPham;
  String mauSac;
  String kichCo;
  BigDecimal giaBan;
  String thuongHieu;
  String idMauSac;
  String idKichCo;
}
