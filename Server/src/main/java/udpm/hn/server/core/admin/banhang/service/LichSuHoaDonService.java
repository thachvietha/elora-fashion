package udpm.hn.server.core.admin.banhang.service;

import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.entity.HoaDon;

public interface LichSuHoaDonService {
    void luuLichSuHoaDon(HoaDon hoaDon, String hanhDong, String ghiChu);
}
