package udpm.hn.server.core.admin.banhang.dto.request;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DiaChiDatSanRequest {
  String diaChiChiTiet;

  Boolean diaChiMacDinh;

  String maPhuongXa;

  String maTinhThanh;

  String phuongXa;

  String tinhThanh;
}
