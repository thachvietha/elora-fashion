package udpm.hn.server.core.admin.khachhang.dto.request;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import udpm.hn.server.core.common.base.PageableRequest;

@AllArgsConstructor
@Getter
@Setter
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ADSearchKhachHangRequest extends PageableRequest {
  String hoVaTenSdtEmail;
  String gioiTinh;
  String status;
  String ngaySinh;
}
