package udpm.hn.server.core.admin.hoadon.dto.response;

import java.time.LocalDateTime;
import udpm.hn.server.core.common.base.IsIdentify;

public interface LichSuThaoTacHoaDonResponse extends IsIdentify {
  Long getOrderNumber();

  String getNguoiTao();

  String getHanhDong();

  String getGhiChu();

  LocalDateTime getThoiGianHanhDong();
}
