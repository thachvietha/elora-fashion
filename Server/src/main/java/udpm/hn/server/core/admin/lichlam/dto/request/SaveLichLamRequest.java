package udpm.hn.server.core.admin.lichlam.dto.request;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SaveLichLamRequest {
  private String ngayLamViec; // yyyy-MM-dd
  private String caLamId;
  private List<String> nhanVienIds;
  private String moTa;
}
