package udpm.hn.server.core.admin.khachhang.service;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.web.multipart.MultipartFile;
import udpm.hn.server.core.admin.khachhang.dto.request.ADAddAndUpdateKhachHangRequest;
import udpm.hn.server.core.admin.khachhang.dto.request.ADSearchDiaChiKhachHangRequest;
import udpm.hn.server.core.admin.khachhang.dto.request.ADSearchKhachHangExportExcelRequest;
import udpm.hn.server.core.admin.khachhang.dto.request.ADSearchKhachHangRequest;
import udpm.hn.server.core.admin.khachhang.dto.request.ADSearchLichSuKhachHangRequest;
import udpm.hn.server.core.admin.khachhang.dto.response.ADLichSuKhachHangResponse;
import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.core.common.base.ResponseObject;

public interface ADKhachHangService {
  ResponseObject<?> getAllKhachHang(ADSearchKhachHangRequest request);

  ResponseObject<?> addKhachHang(ADAddAndUpdateKhachHangRequest request);

  ResponseObject<?> changeStatusKhachHang(String id);

  ResponseObject<?> updateKhachHang(ADAddAndUpdateKhachHangRequest request, String id);

  ResponseObject<?> detailKhachHang(String id, ADSearchDiaChiKhachHangRequest request);

  ResponseObject<?> getAllLichSuKhachHang(ADSearchLichSuKhachHangRequest request, String id);

  ResponseObject<byte[]> xuatExcelKhachHang(ADSearchKhachHangExportExcelRequest request);

  ByteArrayResource dowloadTemplateKhachHang();

  void importKhachHang(MultipartFile file);

}
