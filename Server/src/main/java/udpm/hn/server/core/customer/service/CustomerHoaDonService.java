package udpm.hn.server.core.customer.service;

import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.customer.dto.request.CustomerSearchDonHangRequest;

public interface CustomerHoaDonService {
    ResponseObject<?> getDonHangList(CustomerSearchDonHangRequest request, String email, String khachHangId);
    ResponseObject<?> getDonHangDetail(String id, String email, String khachHangId);
    ResponseObject<?> huyDonHang(String id, String ghiChu, String email, String khachHangId);
    ResponseObject<?> getSoLuongTheoTrangThai(String email, String khachHangId);
}
