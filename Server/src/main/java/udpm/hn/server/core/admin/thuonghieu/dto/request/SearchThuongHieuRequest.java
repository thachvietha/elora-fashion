package udpm.hn.server.core.admin.thuonghieu.dto.request;

import lombok.Getter;
import lombok.Setter;
import udpm.hn.server.core.common.base.PageableRequest;

@Getter
@Setter
public class SearchThuongHieuRequest extends PageableRequest {

  private String tenThuongHieu;

  private String ngayTaoTu;

  private String ngayTaoDen;

  private Integer trangThai;
}
