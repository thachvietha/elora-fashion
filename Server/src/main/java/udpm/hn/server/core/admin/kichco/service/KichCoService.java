package udpm.hn.server.core.admin.kichco.service;

import udpm.hn.server.core.admin.kichco.dto.request.AddKichCoRequest;
import udpm.hn.server.core.admin.kichco.dto.request.SearchKichCoRequest;
import udpm.hn.server.core.common.base.ResponseObject;

public interface KichCoService {

  ResponseObject<?> getAllKichCo(SearchKichCoRequest request);

  ResponseObject<?> getDetailKichCo(String id);

  ResponseObject<?> addKichCo(AddKichCoRequest request);

  ResponseObject<?> updateKichCo(String id, AddKichCoRequest request);

  ResponseObject<?> changeStatusKichCo(String id);

  ResponseObject<byte[]> exportExcelKichCo(SearchKichCoRequest request);
}
