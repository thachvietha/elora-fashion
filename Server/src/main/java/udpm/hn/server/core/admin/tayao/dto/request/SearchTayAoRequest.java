package udpm.hn.server.core.admin.tayao.dto.request;

import lombok.Getter;
import lombok.Setter;
import udpm.hn.server.core.common.base.PageableRequest;

@Getter
@Setter
public class SearchTayAoRequest extends PageableRequest {

  private String tenTayAo;

  private String ngayTaoTu;

  private String ngayTaoDen;

  private Integer trangThai;
}
