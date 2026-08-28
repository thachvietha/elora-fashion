package udpm.hn.server.core.auth.dto;

import java.time.LocalDate;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import udpm.hn.server.infrastructure.constant.AuthProvider;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class KhachHangProfileResponse {
  private String id;
  private String hoVaTen;
  private String email;
  private String soDienThoai;
  private LocalDate ngaySinh;
  private String diaChi;
  private List<KhachHangDiaChiProfileResponse> diaChiList;
  private String anhKhachHang;
  private AuthProvider provider;
}
