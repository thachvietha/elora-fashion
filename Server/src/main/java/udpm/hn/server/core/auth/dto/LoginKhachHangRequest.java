package udpm.hn.server.core.auth.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginKhachHangRequest {
  private String taiKhoan;
  private String password;
}
