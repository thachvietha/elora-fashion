package udpm.hn.server.infrastructure.fee.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ShipmentFeeRequest {

  private String address;

  @NotBlank(message = "district là bắt buộc")
  private String district;

  @NotBlank(message = "province là bắt buộc")
  private String province;
}
