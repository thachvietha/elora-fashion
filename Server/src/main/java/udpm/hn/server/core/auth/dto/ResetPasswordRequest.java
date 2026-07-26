package udpm.hn.server.core.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResetPasswordRequest {
  private String email;
  private String otp;

  @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
  private String newPassword;

  @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
  private String confirmPassword;
}
