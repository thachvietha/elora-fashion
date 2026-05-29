package udpm.hn.server.core.admin.kichco.dto.request;

import lombok.Getter;
import lombok.Setter;
import udpm.hn.server.core.common.base.PageableRequest;

@Getter
@Setter
public class SearchKichCoRequest extends PageableRequest {

  private String tenKichCo;

  private String ngayTaoTu;

  private String ngayTaoDen;

  private Integer trangThai;
}
