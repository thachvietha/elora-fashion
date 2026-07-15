package udpm.hn.server.core.admin.hoadon.dto.response;

import java.math.BigDecimal;
import udpm.hn.server.core.common.base.IsIdentify;

public interface HoaDonResponse extends IsIdentify {

  Integer getOrderNumber();

  String getMaHoaDon();

  String getHoVaTen();

  String getHoVaTenKhachHang();

  String getSoDienThoaiKhachHang();

  String getLoaiHoaDon();

  BigDecimal getTongTienSauGiam();

  String getTrangThaiHoaDon();

  Long getNgayTao();

  String getTrangThaiThanhToan();
}
