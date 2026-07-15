package udpm.hn.server.core.admin.hoadon.dto.response;

import udpm.hn.server.infrastructure.constant.EntityLoaiNguoiThucHien;
import java.time.LocalDateTime;

public interface LichSuTrangThaiHoaDonResponse {

    String getHanhDong();

    LocalDateTime getThoiGianHanhDong();

    String getTenNguoiThucHien();

    EntityLoaiNguoiThucHien getLoaiNguoiThucHien();

}
