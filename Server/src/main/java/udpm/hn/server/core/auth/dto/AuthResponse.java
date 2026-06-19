package udpm.hn.server.core.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AuthResponse {
  private String token;
  private String email;
  private String role;
  private String refreshToken;
  private Boolean firstLogin;
}
