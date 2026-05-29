package udpm.hn.server.core.admin.mausac.dto.request;

import lombok.Getter;
import lombok.Setter;
import udpm.hn.server.core.common.base.PageableRequest;

@Getter
@Setter
public class SearchMauSacRequest extends PageableRequest {

  private String tenMauSac;

  private String ngayTaoTu;

  private String ngayTaoDen;

  private Integer trangThai;
}
