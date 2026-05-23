package udpm.hn.server.infrastructure.constant;

import lombok.Getter;

@Getter
public enum TypeProblemLeetcode {
  EASY("Easy"),
  MEDIUM("Medium"),
  HARD("Hard"),
  ;

  private final String value;

  TypeProblemLeetcode(String value) {
    this.value = value;
  }
}
