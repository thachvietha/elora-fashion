package udpm.hn.server.core.admin.xuatxu.service;

import udpm.hn.server.core.admin.xuatxu.dto.request.AddXuatXuRequest;
import udpm.hn.server.core.admin.xuatxu.dto.request.SearchXuatXuRequest;
import udpm.hn.server.core.common.base.ResponseObject;

public interface XuatXuService {

  ResponseObject<?> getAllXuatXu(SearchXuatXuRequest request);

  ResponseObject<?> getDetailXuatXu(String id);

  ResponseObject<?> addXuatXu(AddXuatXuRequest request);

  ResponseObject<?> updateXuatXu(String id, AddXuatXuRequest request);

  ResponseObject<?> changeStatusXuatXu(String id);

  ResponseObject<byte[]> exportExcelXuatXu(SearchXuatXuRequest request);
}
