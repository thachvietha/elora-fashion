package udpm.hn.server.core.admin.hoadon.dto.response;

import java.time.LocalDateTime;
import udpm.hn.server.infrastructure.constant.EntityLoaiNguoiThucHien;

public interface LichSuTrangThaiHoaDonResponse {

  String getHanhDong();

  LocalDateTime getThoiGianHanhDong();

  String getTenNguoiThucHien();

  EntityLoaiNguoiThucHien getLoaiNguoiThucHien();
}
