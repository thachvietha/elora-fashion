package udpm.hn.server.core.admin.coao.service;

import udpm.hn.server.core.admin.coao.dto.request.AddCoAoRequest;
import udpm.hn.server.core.admin.coao.dto.request.SearchCoAoRequest;
import udpm.hn.server.core.common.base.ResponseObject;

public interface CoAoService {

  ResponseObject<?> getAllCoAo(SearchCoAoRequest request);

  ResponseObject<?> getDetailCoAo(String id);

  ResponseObject<?> addCoAo(AddCoAoRequest request);

  ResponseObject<?> updateCoAo(String id, AddCoAoRequest request);

  ResponseObject<?> changeStatusCoAo(String id);
}
