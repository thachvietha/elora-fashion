package udpm.hn.server.core.admin.hoadon.dto.response;

import udpm.hn.server.core.common.base.IsIdentify;

import java.time.LocalDateTime;

public interface LichSuThaoTacHoaDonResponse extends IsIdentify {
    Long getOrderNumber();
    String getNguoiTao();
    String getHanhDong();
    String getGhiChu();
    LocalDateTime getThoiGianHanhDong();
}
