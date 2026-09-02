package udpm.hn.server.core.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class KhachHangDiaChiProfileResponse {
  private String id;
  private String maTinhThanh;
  private String tinhThanh;
  private String maPhuongXa;
  private String phuongXa;
  private String diaChiChiTiet;
  private Boolean diaChiMacDinh;
}
