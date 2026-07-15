package udpm.hn.server.core.admin.calam.dto.response;

import java.time.LocalTime;
import udpm.hn.server.core.common.base.IsIdentify;

public interface CaLamResponse extends IsIdentify {
  Integer getOrderNumber();

  String getMaCaLam();

  String getTenCaLam();

  LocalTime getThoiGianBatDau();

  LocalTime getThoiGianKetThuc();

  String getMaMau();

  Integer getTrangThai();
}
