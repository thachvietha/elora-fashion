package udpm.hn.server.core.admin.kieudang.dto.response;

import udpm.hn.server.core.common.base.IsIdentify;

public interface KieuDangResponse extends IsIdentify {

    Integer getOrderNumber();

    String getMaKieuDang();

    String getTenKieuDang();

    Long getNgayTao();

    Integer getTrangThai();
}
