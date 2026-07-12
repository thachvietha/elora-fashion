package udpm.hn.server.core.admin.phieugiamgia.service;

import java.util.List;
import org.springframework.data.domain.Page;
import udpm.hn.server.core.admin.phieugiamgia.dto.request.ADAddAndUpdatePhieuGiamGiaRequest;
import udpm.hn.server.core.admin.phieugiamgia.dto.request.ADSearchPhieuGiamGiaRequest;
import udpm.hn.server.core.admin.phieugiamgia.dto.response.ADKhachHangPhieuResponse;
import udpm.hn.server.core.admin.phieugiamgia.dto.response.ADPhieuGiamGiaResponse;
import udpm.hn.server.core.admin.phieugiamgia.dto.response.PhieuGiamGiaDetailDTO;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiPhieuGiamGia;

public interface ADPhieuGiamGiaService {
  List<String> getDanhSachKhachHangId(String phieuId);

  List<ADPhieuGiamGiaResponse> getAll();

  PhieuGiamGiaDetailDTO findById(String id);

  void create(ADAddAndUpdatePhieuGiamGiaRequest request);

  void update(String id, ADAddAndUpdatePhieuGiamGiaRequest request);

  ResponseObject<?> search(ADSearchPhieuGiamGiaRequest request);

  void delete(String id);

  //  thêm đúng method cho switch
  void updateEntityStatus(String id, EntityStatus status);

  // void importExcel(MultipartFile file);
  // I: tìm kiếm KH để chọn khi tạo/sửa phiếu cá nhân
  Page<ADKhachHangPhieuResponse> searchKhachHangForPhieu(String keyword, int page, int size);

  //
  void updateTrangThai(String id, EntityTrangThaiPhieuGiamGia trangThai);
}
