package udpm.hn.server.core.admin.calam.dto.request;

import java.time.LocalTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import udpm.hn.server.core.common.base.PageableRequest;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class SearchCaLamRequest extends PageableRequest {
  private String maOrTen;
  private Integer trangThai;
  private LocalTime tuGio;
  private LocalTime denGio;
}
