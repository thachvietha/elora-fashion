package udpm.hn.server.core.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

import udpm.hn.server.infrastructure.constant.EntityGioiTinh;

@Getter
@Setter
public class UpdateNhanVienProfileRequest {
  private String hoVaTen;

  @NotBlank(message = "Số điện thoại không được để trống")
  @Pattern(regexp = "^0[35789][0-9]{8}$", message = "Số điện thoại không hợp lệ")
  private String soDienThoai;
  private String anhNhanVien;
  private EntityGioiTinh gioiTinh;
  private LocalDate ngaySinh;
  private String diaChi;
}
