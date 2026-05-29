package udpm.hn.server.core.admin.banhang.dto.response;

import udpm.hn.server.core.common.base.IsIdentify;

public interface KhachHangBanHangResponse extends IsIdentify {
    Long getOrderNumber();

String getHoVaTen();
    String getSoDienThoai();
    String getEmail();
    String getDiaChiId();
    String getDiaChiChiTiet();
    String getMaTinhThanh();
    String getTinhThanh();
    String getMaPhuongXa();
    String getPhuongXa();
    Boolean getDiaChiMacDinh();



}
