package udpm.hn.server.core.auth.dto;

import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateProfileRequest {
  private String hoVaTen;
  private String soDienThoai;
  private LocalDate ngaySinh;
  private String diaChi;
}
