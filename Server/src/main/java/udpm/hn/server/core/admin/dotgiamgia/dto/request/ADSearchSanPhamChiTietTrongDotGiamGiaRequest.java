package udpm.hn.server.core.admin.dotgiamgia.dto.request;

import lombok.Getter;
import lombok.Setter;
import udpm.hn.server.core.common.base.PageableRequest;
import java.util.List;

@Getter
@Setter
public class ADSearchSanPhamChiTietTrongDotGiamGiaRequest extends PageableRequest {
    private List<String> idSanPham;
    private String keyword;
    private String idMauSac;
    private String idKichCo;
}
