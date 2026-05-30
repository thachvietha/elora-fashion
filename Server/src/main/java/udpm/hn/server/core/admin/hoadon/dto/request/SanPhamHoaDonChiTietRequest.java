package udpm.hn.server.core.admin.hoadon.dto.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import udpm.hn.server.core.common.base.PageableRequest;

import java.math.BigDecimal;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class SanPhamHoaDonChiTietRequest extends PageableRequest {
    private String tenOrMa;
    private String mauSacId;
    private String kichCoId;
    private BigDecimal donGiaFrom;
    private BigDecimal donGiaTo;
}
