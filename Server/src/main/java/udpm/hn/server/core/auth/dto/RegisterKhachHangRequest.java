package udpm.hn.server.core.auth.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterKhachHangRequest {
  private String hoVaTen;
  private String taiKhoan;
  private String email;
  private String soDienThoai;
  private String password;
}
