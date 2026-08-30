package udpm.hn.server.core.customer.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class KiemTraDanhGiaResponse {
  private Boolean daMua; // đã mua sản phẩm chưa
  private Boolean daDanhGia; // đã đánh giá sản phẩm chưa
  private String danhGiaId; // có thì cho phép sửa
  private String hoaDonId; // để pre-fill form
  private Long ngayHoanThanh; // thời gian hoàn thành (timestamp)
}
