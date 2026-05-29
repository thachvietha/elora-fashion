package udpm.hn.server.core.admin.tayao.service;

import udpm.hn.server.core.admin.tayao.dto.request.AddTayAoRequest;
import udpm.hn.server.core.admin.tayao.dto.request.SearchTayAoRequest;
import udpm.hn.server.core.common.base.ResponseObject;

public interface TayAoService {

  ResponseObject<?> getAllTayAo(SearchTayAoRequest request);

  ResponseObject<?> getDetailTayAo(String id);

  ResponseObject<?> addTayAo(AddTayAoRequest request);

  ResponseObject<?> updateTayAo(String id, AddTayAoRequest request);

  ResponseObject<?> changeStatusTayAo(String id);
}
