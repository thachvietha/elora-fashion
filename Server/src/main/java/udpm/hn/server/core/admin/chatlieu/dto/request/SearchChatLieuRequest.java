package udpm.hn.server.core.admin.chatlieu.dto.request;

import lombok.Getter;
import lombok.Setter;
import udpm.hn.server.core.common.base.PageableRequest;

@Getter
@Setter
public class SearchChatLieuRequest extends PageableRequest {

  private String tenChatLieu;

  private String ngayTaoTu;

  private String ngayTaoDen;

  private Integer trangThai;
}
