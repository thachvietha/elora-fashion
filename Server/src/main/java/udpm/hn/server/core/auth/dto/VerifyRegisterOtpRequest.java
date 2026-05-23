package udpm.hn.server.core.auth.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VerifyRegisterOtpRequest {
  private String email;
  private String otp;
}
