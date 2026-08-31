package udpm.hn.server.core.auth.dto;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import udpm.hn.server.infrastructure.constant.EntityGioiTinh;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NhanVienProfileResponse {
  private String id;
  private String maNhanVien;
  private String hoVaTen;
  private String email;
  private String soDienThoai;
  private String anhNhanVien;
  private EntityGioiTinh gioiTinh;
  private LocalDate ngaySinh;
  private String diaChi;
  private String vaiTro;
  private String role;
}
