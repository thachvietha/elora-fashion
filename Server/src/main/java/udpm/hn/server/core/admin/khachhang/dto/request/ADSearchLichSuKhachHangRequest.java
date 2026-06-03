package udpm.hn.server.core.admin.khachhang.dto.request;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import udpm.hn.server.core.common.base.PageableRequest;

@AllArgsConstructor
@Getter
@Setter
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ADSearchLichSuKhachHangRequest extends PageableRequest {
  String loaiHoaDon;
  String trangThaiHoaDon;
  BigDecimal tongCong;
  LocalDateTime ngayXuatFrom;
  LocalDateTime ngayXuatTo;
}
