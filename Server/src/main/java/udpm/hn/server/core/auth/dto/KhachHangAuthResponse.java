package udpm.hn.server.core.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class KhachHangAuthResponse {
  private String token;
  private String refreshToken;
  private String taiKhoan;
  private String hoVaTen;

  public KhachHangAuthResponse(String token, String taiKhoan, String hoVaTen) {
    this.token = token;
    this.refreshToken = null;
    this.taiKhoan = taiKhoan;
    this.hoVaTen = hoVaTen;
  }
}
