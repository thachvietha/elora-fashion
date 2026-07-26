package udpm.hn.server.core.admin.thongbao.dto;

import java.math.BigDecimal;

public interface ThongBaoResponse {
  String getId();

  String getMaHoaDon();

  String getHoVaTenKhachHang();

  BigDecimal getTongTien();

  Long getNgayTao();

  Boolean getDaXem();
}
