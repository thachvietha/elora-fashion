package udpm.hn.server.core.admin.giaoca.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ForceCloseRequest {

  @NotBlank(message = "giaoCaId không được để trống")
  private String giaoCaId;

  @NotBlank(message = "Lý do kết ca bắt buộc không được để trống")
  @Size(max = 255, message = "Lý do không được vượt quá 255 ký tự")
  private String lyDo;
}
