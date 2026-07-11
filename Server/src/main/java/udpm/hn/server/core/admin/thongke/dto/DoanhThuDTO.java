package udpm.hn.server.core.admin.thongke.dto;

import java.util.List;
import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DoanhThuDTO {
  private List<String> labels;
  private List<Long> values;
}
