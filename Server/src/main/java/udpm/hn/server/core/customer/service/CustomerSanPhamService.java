package udpm.hn.server.core.customer.service;

import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.customer.dto.request.SearchSanPhamFilterRequest;

import java.math.BigDecimal;

public interface CustomerSanPhamService {
    ResponseObject<?> getAllSanPham(SearchSanPhamFilterRequest request);
    ResponseObject<?> getFilterOptions();
    ResponseObject<?> getSanPhamDetail(String id);
    ResponseObject<?> getSanPhamBanChay(int limit);
    ResponseObject<?> getSanPhamDangGiamGia(int limit);
    ResponseObject<?> getSanPhamChiTietTheoGia(BigDecimal minGia, BigDecimal maxGia, int limit);
    ResponseObject<?> getActiveDotGiamGia();
}
