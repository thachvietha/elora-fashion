package udpm.hn.server.core.admin.giaoca.service;

import udpm.hn.server.core.admin.giaoca.model.request.KetCaRequest;
import udpm.hn.server.core.admin.giaoca.model.request.NhanCaRequest;
import udpm.hn.server.core.admin.giaoca.model.response.GiaoCaResponse;
import udpm.hn.server.core.common.base.ResponseObject;

public interface GiaoCaService {

  ResponseObject<GiaoCaResponse> getCurrentGiaoCa(String nhanVienId);

  ResponseObject<GiaoCaResponse> nhanCa(String nhanVienId, NhanCaRequest request);

  ResponseObject<GiaoCaResponse> ketCa(String nhanVienId, KetCaRequest request);

  ResponseObject<?> forceClose(
      udpm.hn.server.core.admin.giaoca.model.request.ForceCloseRequest request);

  udpm.hn.server.core.common.base.PageableObject<
          udpm.hn.server.core.admin.giaoca.model.response.LichSuHoatDongResponse>
      getLichSuHoatDong(
          udpm.hn.server.core.admin.giaoca.model.request.LichSuHoatDongRequest request);

  ResponseObject<?> getChuaXemKetCa(String nhanVienId);

  ResponseObject<?> xacNhanDaXemKetCa(String giaoCaId, String nhanVienId);
}
