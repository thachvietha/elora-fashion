package udpm.hn.server.core.admin.khachhang.service;

import udpm.hn.server.core.admin.khachhang.dto.request.ADAddAndUpdateDiaChiKhachHangRequest;
import udpm.hn.server.core.admin.khachhang.dto.request.ADSearchDiaChiKhachHangRequest;
import udpm.hn.server.core.common.base.ResponseObject;

public interface ADDiaChiService {
  ResponseObject<?> getAllDiaChiKhachHang(ADSearchDiaChiKhachHangRequest request);

  ResponseObject<?> addDiaChiKhachHang(ADAddAndUpdateDiaChiKhachHangRequest request);

  ResponseObject<?> changeStatusDiaChiKhachHang(String id);

  ResponseObject<?> updateDiaChiKhachHang(ADAddAndUpdateDiaChiKhachHangRequest request, String id);

  ResponseObject<?> setDiaChiMacDinh(String id);
}
