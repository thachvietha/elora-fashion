package udpm.hn.server.core.customer.service;

import jakarta.servlet.http.HttpServletRequest;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.customer.dto.request.CustomerSearchDonHangRequest;
import udpm.hn.server.core.customer.dto.request.CustomerSuaSanPhamDonHangRequest;
import udpm.hn.server.core.customer.dto.request.CustomerSuaThongTinGiaoHangRequest;
import udpm.hn.server.core.customer.dto.request.TraCuuDonHangRequest;

public interface CustomerHoaDonService {
  ResponseObject<?> getDonHangList(
      CustomerSearchDonHangRequest request, String email, String khachHangId);

  ResponseObject<?> getDonHangDetail(String id, String email, String khachHangId);

  ResponseObject<?> huyDonHang(String id, String ghiChu, String email, String khachHangId);

  ResponseObject<?> getSoLuongTheoTrangThai(String email, String khachHangId);

  ResponseObject<?> suaThongTinGiaoHang(
      String id, CustomerSuaThongTinGiaoHangRequest req, String email, String khachHangId);

  ResponseObject<?> suaSanPhamDonHang(
      String id, CustomerSuaSanPhamDonHangRequest req, String email, String khachHangId);

  ResponseObject<?> taoLaiUrlThanhToan(
      String id, String email, String khachHangId, HttpServletRequest request);

  ResponseObject<?> traCuuDonHang(TraCuuDonHangRequest request);

  ResponseObject<?> getCheckoutData(String id, String email, String khachHangId);

  ResponseObject<?> getPendingCheckout(String email, String khachHangId);

  ResponseObject<?> getDonHangDetailPublic(String id);

  ResponseObject<?> huyDonHangPublic(String id, String ghiChu);

  ResponseObject<?> taoLaiUrlThanhToanPublic(String id, HttpServletRequest request);

  ResponseObject<?> suaThongTinGiaoHangPublic(String id, CustomerSuaThongTinGiaoHangRequest req);

  ResponseObject<?> suaSanPhamDonHangPublic(String id, CustomerSuaSanPhamDonHangRequest req);

  ResponseObject<?> getPendingCheckoutPublic(String id);

  ResponseObject<?> getCheckoutDataPublic(String id);
}
