package udpm.hn.server.core.customer.dto.response;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DanhGiaResponse {
  private String id;
  private String tenKhachHang; // đã mask: "Nguy***ng"
  private Integer soSao;
  private String noiDung;
  private List<String> anhUrls;
  private String phanHoiAdmin;
  private Long ngayPhanHoi;
  private Long ngayTao;
  private Boolean laOfMine; // true nếu đang xem đúng chủ review
}
