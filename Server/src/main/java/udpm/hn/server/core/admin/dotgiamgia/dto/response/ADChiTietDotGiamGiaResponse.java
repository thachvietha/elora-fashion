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
public class ADChiTietDotGiamGiaResponse {
  String id;
  String sanPhamChiTietId;
  String maSanPhamChiTiet;
  Long soLuongApDung;
  BigDecimal giaTriGiamRieng;
  BigDecimal soTienDoiDaGiamRieng;
  BigDecimal giaTrcGiamGia;
  BigDecimal giaSauGiam;
  String ghiChu;
}
