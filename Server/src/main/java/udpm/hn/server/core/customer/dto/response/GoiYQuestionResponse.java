package udpm.hn.server.core.customer.dto.response;

import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GoiYQuestionResponse {

  String key;
  String question;
  List<String> options;
}
