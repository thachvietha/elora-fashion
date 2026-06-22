package udpm.hn.server.core.admin.hoadon.dto.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import udpm.hn.server.infrastructure.constant.EntityHinhThucThucTe;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LichSuThanhToanHoaDonResponse {
    String maGiaoDich;
    BigDecimal soTien;
    LocalDateTime thoiGianThanhToan;
    String ghiChu;
String tenPhuongThuc;
String anhDaiDien;
EntityHinhThucThucTe hinhThucThucTe;
}
