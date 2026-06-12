package udpm.hn.server.core.admin.khoa.service;

import udpm.hn.server.core.admin.khoa.dto.request.AddKhoaRequest;
import udpm.hn.server.core.admin.khoa.dto.request.SearchKhoaRequest;
import udpm.hn.server.core.common.base.ResponseObject;

public interface KhoaService {

  ResponseObject<?> getAllKhoa(SearchKhoaRequest request);

  ResponseObject<?> getDetailKhoa(String id);

  ResponseObject<?> addKhoa(AddKhoaRequest request);

  ResponseObject<?> updateKhoa(String id, AddKhoaRequest request);

  ResponseObject<?> changeStatusKhoa(String id);

  ResponseObject<byte[]> exportExcelKhoa(SearchKhoaRequest request);
}
