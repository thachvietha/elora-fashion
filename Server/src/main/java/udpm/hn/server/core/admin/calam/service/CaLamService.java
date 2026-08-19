
package udpm.hn.server.core.admin.calam.service;

import udpm.hn.server.core.admin.calam.dto.request.AddAndUpdateCaLamRequest;
import udpm.hn.server.core.admin.calam.dto.request.SearchCaLamRequest;
import udpm.hn.server.core.admin.calam.dto.request.QuickCreateDemoRequest;
import udpm.hn.server.core.common.base.ResponseObject;

public interface CaLamService {
  ResponseObject<?> getAllCaLam(SearchCaLamRequest request);

  ResponseObject<?> addCaLam(AddAndUpdateCaLamRequest request);

  ResponseObject<?> updateCaLam(AddAndUpdateCaLamRequest request, String id);

  ResponseObject<?> changeStatusCaLam(String id);

  ResponseObject<?> quickCreateDemoCaLam(QuickCreateDemoRequest request);
}
