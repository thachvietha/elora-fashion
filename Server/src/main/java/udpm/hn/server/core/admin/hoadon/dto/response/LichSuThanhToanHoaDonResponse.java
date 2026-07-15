package udpm.hn.server.core.admin.hoadon.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import udpm.hn.server.infrastructure.constant.EntityHinhThucThucTe;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiThanhToan;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LichSuThanhToanHoaDonResponse {
  String id;
  String maGiaoDich;
  BigDecimal soTien;
  LocalDateTime thoiGianThanhToan;
  EntityTrangThaiThanhToan trangThaiThanhToan;
  String ghiChu;
  String tenPhuongThuc;
  String anhDaiDien;
  EntityHinhThucThucTe hinhThucThucTe;
}
