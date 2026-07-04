package udpm.hn.server.core.customer.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CustomerDiaChiRequest {
    private String maTinhThanh;
    private String tinhThanh;
    private String maPhuongXa;
    private String phuongXa;
    private String diaChiChiTiet;
    private Boolean diaChiMacDinh;
}
