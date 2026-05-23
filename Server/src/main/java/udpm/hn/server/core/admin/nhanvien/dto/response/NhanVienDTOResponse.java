package udpm.hn.server.core.admin.nhanvien.dto.response;

import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;
import org.springframework.format.annotation.DateTimeFormat;
import udpm.hn.server.infrastructure.constant.EntityGioiTinh;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class NhanVienDTOResponse {
  String id;
  String hoVaTen;
  String soDienThoai;
  String email;
  String cccd;

  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
  LocalDate ngaySinh;

  EntityGioiTinh gioiTinh;
  String anhNhanVien;
  String diaChi;
  String vaiTroId;
}
