package udpm.hn.server.core.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginKhachHangRequest {
  private String taiKhoan;

  @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
  private String password;
}
