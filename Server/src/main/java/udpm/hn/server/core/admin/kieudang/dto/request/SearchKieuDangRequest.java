package udpm.hn.server.core.admin.kieudang.dto.request;

import lombok.Getter;
import lombok.Setter;
import udpm.hn.server.core.common.base.PageableRequest;

@Getter
@Setter
public class SearchKieuDangRequest extends PageableRequest {
    private String tenKieuDang;
    private String trangThai;
    private String ngayTaoTu;
    private String ngayTaoDen;
}
