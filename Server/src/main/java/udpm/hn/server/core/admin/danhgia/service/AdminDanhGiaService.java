package udpm.hn.server.core.admin.danhgia.service;

import udpm.hn.server.core.admin.danhgia.dto.request.AdminPhanHoiRequest;
import udpm.hn.server.core.admin.danhgia.dto.request.AdminSearchDanhGiaRequest;
import udpm.hn.server.core.admin.danhgia.dto.request.AdminSuaTrangThaiRequest;
import udpm.hn.server.core.common.base.ResponseObject;

public interface AdminDanhGiaService {

  ResponseObject<?> getAllDanhGia(AdminSearchDanhGiaRequest request);

  ResponseObject<?> getDanhGiaDetail(String id);

  ResponseObject<?> suaTrangThai(String id, AdminSuaTrangThaiRequest request);

  ResponseObject<?> phanHoi(String id, AdminPhanHoiRequest request);

  ResponseObject<?> xoaDanhGia(String id);

  ResponseObject<?> getThongKeTheoTrangThai();

  ResponseObject<?> getDanhGiaAi(String keyword, Integer soSao, int page, int size);
}
