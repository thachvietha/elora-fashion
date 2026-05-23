package udpm.hn.server.infrastructure.constant;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import lombok.Getter;

@Getter
public enum Role {
  ADMIN,
  STAFF,
  CUSTOMER;

  public static List<String> getAllRoles() {
    return Arrays.stream(Role.values()).map(Enum::name).collect(Collectors.toList());
  }

  public static String getAllRolesString() {
    return Arrays.stream(Role.values()).map(Enum::name).collect(Collectors.joining(", "));
  }
}
