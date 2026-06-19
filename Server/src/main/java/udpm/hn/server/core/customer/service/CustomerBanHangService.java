package udpm.hn.server.core.customer.service;

import udpm.hn.server.core.admin.banhang.dto.request.SearchSanPhamBanHangRequest;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.customer.dto.request.SearchSanPhamBanHangOnlineRequest;

public interface CustomerBanHangService {
    ResponseObject<?> getAllSanPham(SearchSanPhamBanHangOnlineRequest request);
}
