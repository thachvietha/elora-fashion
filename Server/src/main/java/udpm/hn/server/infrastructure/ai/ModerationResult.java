package udpm.hn.server.infrastructure.ai;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ModerationResult {
  private String label; // "OK" | "BAD" | "SPAM"
  private String reason; // Lý do (trống nếu OK)

  public static ModerationResult ok() {
    return new ModerationResult("OK", "");
  }

  public static ModerationResult bad(String reason) {
    return new ModerationResult("BAD", reason);
  }

  public static ModerationResult spam(String reason) {
    return new ModerationResult("SPAM", reason);
  }

  public boolean isOk() {
    return "OK".equals(label);
  }

  public boolean isBad() {
    return "BAD".equals(label);
  }

  public boolean isSpam() {
    return "SPAM".equals(label);
  }
}
