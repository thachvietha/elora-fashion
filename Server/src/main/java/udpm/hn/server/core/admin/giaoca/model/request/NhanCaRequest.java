package udpm.hn.server.core.admin.giaoca.model.request;

import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NhanCaRequest {
  private BigDecimal tienMat;
  private BigDecimal tienChuyenKhoan;
  private BigDecimal tongTien;
}
