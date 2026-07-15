package udpm.hn.server.core.admin.danhgia.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminSuaTrangThaiRequest {

  @NotBlank(message = "Trạng thái không được để trống")
  private String trangThai; // "HIEN_THI" | "AN" | "CHO_DUYET"
}
