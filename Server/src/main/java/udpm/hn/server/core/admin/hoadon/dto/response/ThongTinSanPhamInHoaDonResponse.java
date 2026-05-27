package udpm.hn.server.core.admin.hoadon.dto.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ThongTinSanPhamInHoaDonResponse {
    Long stt;
    String tenSanPham;
    Long soLuong;
    BigDecimal donGia;
    BigDecimal ThanhTien;
    String tenMauSac;
    String tenKichCo;
}
