package udpm.hn.server.core.admin.hoatiet.dto.request;

import lombok.Getter;
import lombok.Setter;
import udpm.hn.server.core.common.base.PageableRequest;

@Getter
@Setter
public class SearchHoaTietRequest extends PageableRequest {

  private String tenHoaTiet;

  private String ngayTaoTu;

  private String ngayTaoDen;

  private Integer trangThai;
}
