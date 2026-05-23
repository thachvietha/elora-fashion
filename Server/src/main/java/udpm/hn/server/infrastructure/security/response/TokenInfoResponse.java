package udpm.hn.server.infrastructure.security.response;

import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class TokenInfoResponse {

  private String userId;

  private String userCode;

  private String username;

  private String fullName;

  private String pictureUrl;

  private String host;

  private List<String> rolesCode;

  private List<String> rolesName;

  private String email;

  private String roleSwitch;

  private String roleScreen;
}
