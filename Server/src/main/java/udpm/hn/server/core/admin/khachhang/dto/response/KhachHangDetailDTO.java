package udpm.hn.server.core.admin.khachhang.dto.response;

import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import udpm.hn.server.infrastructure.constant.EntityGioiTinh;
import udpm.hn.server.infrastructure.constant.EntityStatus;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class KhachHangDetailDTO {
  String id;
  String hoVaTen;

  String soDienThoai;

  LocalDate ngaySinh;

  EntityGioiTinh gioiTinh;

  String email;

  EntityStatus trangThai;

  String anhKhachHang;

  Page<ADDiaChiKhachHangResponse> diaChiList;
}
