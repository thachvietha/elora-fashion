package udpm.hn.server.core.admin.calam.dto.response;

import udpm.hn.server.core.common.base.IsIdentify;

import java.time.LocalTime;

public interface CaLamResponse extends IsIdentify {
    Integer getOrderNumber();
    String getMaCaLam();
    String getTenCaLam();
    LocalTime getThoiGianBatDau();
    LocalTime getThoiGianKetThuc();
    String getMaMau();
    Integer getTrangThai();
}
