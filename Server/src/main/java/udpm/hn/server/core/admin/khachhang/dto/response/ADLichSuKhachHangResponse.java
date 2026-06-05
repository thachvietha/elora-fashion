package udpm.hn.server.core.admin.khachhang.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import udpm.hn.server.core.common.base.IsIdentify;

public interface ADLichSuKhachHangResponse extends IsIdentify {

  Integer getOrderNumber();

  String getLoaiHoaDon();

  String getMaHoaDon();

  BigDecimal getTongTienTruocGiam();

  BigDecimal getSoTienGiamGia();

  BigDecimal getThanhTien();

  LocalDateTime getNgayXuatHoaDon();

  String getTrangThaiHoaDon();
}
