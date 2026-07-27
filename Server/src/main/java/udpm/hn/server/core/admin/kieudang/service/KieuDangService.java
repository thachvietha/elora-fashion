package udpm.hn.server.core.admin.kieudang.service;

import udpm.hn.server.core.admin.kieudang.dto.request.AddKieuDangRequest;
import udpm.hn.server.core.admin.kieudang.dto.request.SearchKieuDangRequest;
import udpm.hn.server.core.common.base.ResponseObject;

public interface KieuDangService {
    ResponseObject<?> getAllKieuDang(SearchKieuDangRequest request);

    ResponseObject<?> getDetailKieuDang(String id);

    ResponseObject<?> addKieuDang(AddKieuDangRequest request);

    ResponseObject<?> updateKieuDang(String id, AddKieuDangRequest request);

    ResponseObject<?> changeStatusKieuDang(String id);
}
