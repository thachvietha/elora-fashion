package udpm.hn.server.core.admin.giaoca.model.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NhanCaRequest {
  @NotNull(message = "Tiền mặt đầu ca không được để trống")
  @DecimalMin(value = "0", message = "Tiền mặt đầu ca không được âm")
  private BigDecimal tienMat;

  @NotNull(message = "Tiền chuyển khoản đầu ca không được để trống")
  @DecimalMin(value = "0", message = "Tiền chuyển khoản đầu ca không được âm")
  private BigDecimal tienChuyenKhoan;

  private BigDecimal tongTien;
}
