package udpm.hn.server.core.admin.banhang.dto.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import udpm.hn.server.core.common.base.PageableObject;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class KhachHangInfoDTO {
  String id;
  String hoVaTenKhachHang;
  String soDienThoaiKhachHang;
  String emailKhachHang;
  String idKhachHang;
String ghiChu;

  PageableObject<ADDiaChiKhachHangBanHangResponse> diaChiList;
}
