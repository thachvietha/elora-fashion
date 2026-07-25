package udpm.hn.server.core.admin.nhanvien.service;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.web.multipart.MultipartFile;
import udpm.hn.server.core.admin.nhanvien.dto.request.ADSearchNhanVienExportExcelRequest;
import udpm.hn.server.core.admin.nhanvien.dto.request.ADSearchNhanVienRequest;
import udpm.hn.server.core.admin.nhanvien.dto.request.AddAndUpdateNhanVienRequest;
import udpm.hn.server.core.common.base.ResponseObject;

public interface ADNhanVienService {
  ResponseObject<?> getAllNhanVien(ADSearchNhanVienRequest request);

  ResponseObject<?> addNhanVien(AddAndUpdateNhanVienRequest request);

  ResponseObject<?> updateNhanVien(AddAndUpdateNhanVienRequest request, String id);

  ResponseObject<?> changeStatusNhanVien(String id, String currentAdminEmail);

  ResponseObject<?> getDataVaiTroCombobox();

  ResponseObject<?> detailNhanVien(String id);

  ResponseObject<byte[]> xuatExcelNhanVien(ADSearchNhanVienExportExcelRequest request);

  ByteArrayResource dowloadTemplateNhanVien();

  void importNhanVien(MultipartFile file);
}
