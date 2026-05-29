package udpm.hn.server.core.admin.coao.dto.request;

import lombok.Getter;
import lombok.Setter;
import udpm.hn.server.core.common.base.PageableRequest;

@Getter
@Setter
public class SearchCoAoRequest extends PageableRequest {

  private String tenCoAo;

  private String ngayTaoTu;

  private String ngayTaoDen;

  private Integer trangThai;
}
