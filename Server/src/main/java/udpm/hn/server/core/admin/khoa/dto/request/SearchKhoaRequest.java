package udpm.hn.server.core.admin.khoa.dto.request;

import lombok.Getter;
import lombok.Setter;
import udpm.hn.server.core.common.base.PageableRequest;

@Getter
@Setter
public class SearchKhoaRequest extends PageableRequest {

  private String tenKhoa;

  private String ngayTaoTu;

  private String ngayTaoDen;

  private Integer trangThai;
}
