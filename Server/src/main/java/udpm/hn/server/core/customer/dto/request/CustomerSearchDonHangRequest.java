package udpm.hn.server.core.customer.dto.request;

import lombok.Getter;
import lombok.Setter;
import udpm.hn.server.core.common.base.PageableRequest;

@Getter
@Setter
public class CustomerSearchDonHangRequest extends PageableRequest {
    private String maHoaDon;
    private String trangThaiHoaDon;
}
