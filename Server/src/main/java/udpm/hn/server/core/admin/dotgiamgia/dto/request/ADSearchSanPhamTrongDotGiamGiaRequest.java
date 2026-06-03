package udpm.hn.server.core.admin.dotgiamgia.dto.request;

import lombok.Getter;
import lombok.Setter;
import udpm.hn.server.core.common.base.PageableRequest;

@Getter
@Setter
public class ADSearchSanPhamTrongDotGiamGiaRequest extends PageableRequest {
    private String keyword;
}
