package udpm.hn.server.core.admin.giaoca.model.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class KetCaRequest {
  @NotNull(message = "Tiền mặt thực tế không được để trống")
  @DecimalMin(value = "0", message = "Tiền mặt thực tế không được âm")
  private BigDecimal tienMatThucTe;

  @NotNull(message = "Tiền chuyển khoản thực tế không được để trống")
  @DecimalMin(value = "0", message = "Tiền chuyển khoản thực tế không được âm")
  private BigDecimal tienChuyenKhoanThucTe;

  @Size(max = 255, message = "Ghi chú không được vượt quá 255 ký tự")
  private String ghiChu;
}
