package udpm.hn.server.core.admin.mausac.service;

import udpm.hn.server.core.admin.mausac.dto.request.AddMauSacRequest;
import udpm.hn.server.core.admin.mausac.dto.request.SearchMauSacRequest;
import udpm.hn.server.core.common.base.ResponseObject;

public interface MauSacService {

  ResponseObject<?> getAllMauSac(SearchMauSacRequest request);

  ResponseObject<?> getDetailMauSac(String id);

  ResponseObject<?> addMauSac(AddMauSacRequest request);

  ResponseObject<?> updateMauSac(String id, AddMauSacRequest request);

  ResponseObject<?> changeStatusMauSac(String id);
}
