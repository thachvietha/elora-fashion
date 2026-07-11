package udpm.hn.server.infrastructure.address.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ProvinceWithWardsResponse {
  @JsonProperty("code")
  private Integer code;

  @JsonProperty("name")
  private String name;

  @JsonProperty("wards")
  private List<WardResponse> wards; // ✅ extract mảng wards
}
