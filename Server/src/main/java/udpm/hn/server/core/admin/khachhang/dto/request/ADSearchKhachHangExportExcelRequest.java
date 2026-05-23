package udpm.hn.server.core.admin.khachhang.dto.request;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@AllArgsConstructor
@Getter
@Setter
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ADSearchKhachHangExportExcelRequest {
  String hoVaTenSdtEmail;
  String gioiTinh;
  String status;
  String ngaySinh;
}
