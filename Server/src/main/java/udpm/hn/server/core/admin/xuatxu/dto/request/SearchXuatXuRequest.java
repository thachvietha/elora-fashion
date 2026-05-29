package udpm.hn.server.core.admin.xuatxu.dto.request;

import lombok.Getter;
import lombok.Setter;
import udpm.hn.server.core.common.base.PageableRequest;

@Getter
@Setter
public class SearchXuatXuRequest extends PageableRequest {

  private String tenXuatXu;

  private String ngayTaoTu;

  private String ngayTaoDen;

  private Integer trangThai;
}
