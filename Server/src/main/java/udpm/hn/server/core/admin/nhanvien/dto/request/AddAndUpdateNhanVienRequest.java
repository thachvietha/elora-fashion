package udpm.hn.server.core.admin.nhanvien.dto.request;

import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.format.annotation.DateTimeFormat;
import udpm.hn.server.infrastructure.constant.EntityGioiTinh;

@AllArgsConstructor
@Getter
@Setter
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AddAndUpdateNhanVienRequest {
  //    id: string
  //    hoVaTen: string
  //    soDienThoai: string
  //    email: string
  //    cccd: string
  //    ngaySinh: string
  //    gioiTinh:string
  //    anhNhanVien: string
  //    diaChi:string
  //    vaiTroId: string
  //    removeAvatar: boolean

  String id;
  String hoVaTen;
  String soDienThoai;
  String email;
  String cccd;

  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
  LocalDate ngaySinh;

  EntityGioiTinh gioiTinh;
  //    MultipartFile  anhNhanVien;
  String anhNhanVien;
  String diaChi;
  String vaiTroId;
  Boolean removeAvatar;
}
