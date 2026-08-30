package udpm.hn.server.core.customer.service;

import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.customer.dto.request.SearchSanPhamFilterRequest;

public interface CustomerSanPhamService {
  ResponseObject<?> getAllSanPham(SearchSanPhamFilterRequest request);

  ResponseObject<?> getFilterOptions();

  ResponseObject<?> getSanPhamDetail(String id);

  ResponseObject<?> getSanPhamBanChay(int limit);

  ResponseObject<?> getActiveDotGiamGia();

  ResponseObject<?> getAllSanPhamChiTietForAi(java.math.BigDecimal maxGia, int limit);
}
