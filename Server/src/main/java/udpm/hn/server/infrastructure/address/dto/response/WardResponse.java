package udpm.hn.server.infrastructure.address.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class WardResponse {
  @JsonProperty("code") // ✅ thay ward_code → code
  private Integer code;

  @JsonProperty("name") // ✅ thay ward_name → name
  private String name;

  @JsonProperty("division_type")
  private String divisionType;

  @JsonProperty("province_code")
  private Integer provinceCode;
}
