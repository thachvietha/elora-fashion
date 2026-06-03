package udpm.hn.server.core.admin.banhang.dto.response;

import udpm.hn.server.core.common.base.IsIdentify;

public interface ADDiaChiKhachHangBanHangResponse extends IsIdentify {

  String getDiaChiChiTiet();

  Boolean getDiaChiMacDinh();

  String getMaTinhThanh();

  String getTinhThanh();

  String getMaPhuongXa();

  String getPhuongXa();

}
