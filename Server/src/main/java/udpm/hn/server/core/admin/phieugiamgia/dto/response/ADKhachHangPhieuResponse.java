package udpm.hn.server.core.admin.phieugiamgia.dto.response;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ADKhachHangPhieuResponse {
  private String id;
  private String maKhachHang;
  private String hoVaTen;
  private String soDienThoai;
  private String email;
  private String ngaySinh;
  private Long ngayMuaGanNhat;
  private Long soDon;
  private BigDecimal soTienDaTieu;
}
