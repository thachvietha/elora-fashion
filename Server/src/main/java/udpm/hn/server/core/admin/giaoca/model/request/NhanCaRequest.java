package udpm.hn.server.core.admin.giaoca.model.request;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter
@Setter
public class NhanCaRequest {
    private BigDecimal tienMat;
    private BigDecimal tienChuyenKhoan;
    private BigDecimal tongTien;

}
