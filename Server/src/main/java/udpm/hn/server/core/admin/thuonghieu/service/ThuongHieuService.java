package udpm.hn.server.core.admin.thuonghieu.service;

import udpm.hn.server.core.admin.thuonghieu.dto.request.AddThuongHieuRequest;
import udpm.hn.server.core.admin.thuonghieu.dto.request.SearchThuongHieuRequest;
import udpm.hn.server.core.common.base.ResponseObject;

public interface ThuongHieuService {

  ResponseObject<?> getAllThuongHieu(SearchThuongHieuRequest request);

  ResponseObject<?> getDetailThuongHieu(String id);

  ResponseObject<?> addThuongHieu(AddThuongHieuRequest request);

  ResponseObject<?> updateThuongHieu(String id, AddThuongHieuRequest request);

  ResponseObject<?> changeStatusThuongHieu(String id);

  ResponseObject<byte[]> exportExcelThuongHieu(SearchThuongHieuRequest request);
}
