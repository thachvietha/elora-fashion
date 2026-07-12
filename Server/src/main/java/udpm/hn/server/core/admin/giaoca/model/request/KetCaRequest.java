package udpm.hn.server.core.admin.giaoca.model.request;

import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class KetCaRequest {
  private BigDecimal tienMatThucTe;
  private BigDecimal tienChuyenKhoanThucTe;

  private String ghiChu;
}
