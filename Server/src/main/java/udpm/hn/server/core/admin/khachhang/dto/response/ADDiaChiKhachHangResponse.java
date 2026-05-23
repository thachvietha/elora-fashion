package udpm.hn.server.core.admin.khachhang.dto.response;

import udpm.hn.server.core.common.base.IsIdentify;

public interface ADDiaChiKhachHangResponse extends IsIdentify {
  Integer getOrderNumber();

  String getDiaChiChiTiet();

  Boolean getDiaChiMacDinh();

  String getMaTinhThanh();

  String getTinhThanh();

  String getMaPhuongXa();

  String getPhuongXa();

  Integer getTrangThai();
}
