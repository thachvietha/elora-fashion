package udpm.hn.server.core.customer.dto.response;

import java.math.BigDecimal;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ThongKeDanhGiaResponse {
  private BigDecimal diemTrungBinh; // e.g. 4.30
  private Integer soLuongDanhGia; // e.g. 28
  private Map<Integer, Long> phanBo; // { 5: 18, 4: 6, 3: 3, 2: 1, 1: 0 }
}
