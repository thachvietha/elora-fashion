package udpm.hn.server.infrastructure.config.global;

import java.util.HashMap;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Component;

@Setter
@Getter
@Component
public class GlobalVariables {

  private Map<String, Object> globalVariable = new HashMap<>();

  public void setGlobalVariables(String key, Object value) {
    globalVariable.put(key, value);
  }

  public Object getGlobalVariable(String key) {
    return globalVariable.get(key);
  }
}
