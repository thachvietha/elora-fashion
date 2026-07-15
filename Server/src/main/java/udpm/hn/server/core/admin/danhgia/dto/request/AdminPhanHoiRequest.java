package udpm.hn.server.core.admin.danhgia.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminPhanHoiRequest {

  @NotBlank(message = "Nội dung phản hồi không được để trống")
  private String phanHoiAdmin;
}
