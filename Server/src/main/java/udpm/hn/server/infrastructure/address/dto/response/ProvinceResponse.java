package udpm.hn.server.infrastructure.address.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ProvinceResponse {
  @JsonProperty("code") // ✅ thay province_code → code (số nguyên)
  private Integer code;

  @JsonProperty("name")
  private String name;

  @JsonProperty("division_type")
  private String divisionType;
}
