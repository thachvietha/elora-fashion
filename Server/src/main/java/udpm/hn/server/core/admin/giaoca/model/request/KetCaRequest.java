package udpm.hn.server.core.admin.giaoca.model.request;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter
@Setter
public class KetCaRequest {
    private BigDecimal tienMatThucTe;
    private BigDecimal tienChuyenKhoanThucTe;

    private String ghiChu;
}
