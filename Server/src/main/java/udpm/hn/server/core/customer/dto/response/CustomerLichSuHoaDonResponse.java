package udpm.hn.server.core.customer.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CustomerLichSuHoaDonResponse {
    private String hanhDong;
    private String ghiChu;
    private Long thoiGian;          // epoch millis
    private String tenNguoiThucHien;
    private String loaiNguoiThucHien; // KHACH_HANG | NHAN_VIEN | HE_THONG
}
