package udpm.hn.server.core.admin.calam.dto.request;

import java.time.LocalTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class AddAndUpdateCaLamRequest {
  private String tenCaLam;
  private LocalTime thoiGianBatDau;
  private LocalTime thoiGianKetThuc;
  private String maMau;
}
