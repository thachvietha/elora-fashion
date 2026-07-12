package udpm.hn.server.core.admin.hoadon.dto.request;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SearchHoaDonXuatExcelRequest {

  String maHoaDon;
  Long ngayBatDau;
  Long ngayKetThuc;
  String loaiHoaDon;
  String trangThaiHoaDon;
  String daHoanPhi;
}
