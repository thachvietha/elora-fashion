package udpm.hn.server.core.customer.dto.request;

import java.util.Map;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GoiYRequest {

  Map<String, String> answers;

  String imageBase64;

}
