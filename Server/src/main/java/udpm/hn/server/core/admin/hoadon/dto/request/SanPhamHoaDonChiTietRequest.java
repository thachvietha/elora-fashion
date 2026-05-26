package udpm.hn.server.core.admin.hoadon.dto.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import udpm.hn.server.core.common.base.PageableRequest;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class SanPhamHoaDonChiTietRequest extends PageableRequest {
    private String tenSanPham;
    private String mauSacId;
    private String kichCoId;
}
