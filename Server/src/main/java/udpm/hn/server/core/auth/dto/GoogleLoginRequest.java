package udpm.hn.server.core.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GoogleLoginRequest {

  private String idToken; // Google ID token from frontend
  private String email;
  private String name;
  private String picture;
  private String googleId;
}
