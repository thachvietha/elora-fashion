package udpm.hn.server.core.admin.khachhang.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class KhachHangSimpleResponse {
  private String id;
  private String tenKhachHang;
  private String soDienThoai;
}
