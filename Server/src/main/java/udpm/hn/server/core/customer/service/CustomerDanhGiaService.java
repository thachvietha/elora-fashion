package udpm.hn.server.core.customer.service;

import org.springframework.data.domain.Pageable;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.customer.dto.request.GuiDanhGiaRequest;
import udpm.hn.server.core.customer.dto.request.SuaDanhGiaRequest;

public interface CustomerDanhGiaService {

  // Customer APIs (yêu cầu JWT)
  ResponseObject<?> guiDanhGia(GuiDanhGiaRequest request, String khachHangId);

  ResponseObject<?> suaDanhGia(String danhGiaId, SuaDanhGiaRequest request, String khachHangId);

  ResponseObject<?> xoaDanhGia(String danhGiaId, String khachHangId);

  ResponseObject<?> kiemTraDanhGia(String sanPhamId, String khachHangId, String hoaDonId);

  ResponseObject<?> kiemTraDanhGiaAnonymous(String sanPhamId);

  // Public APIs (không cần auth)
  ResponseObject<?> getDanhSachDanhGia(
      String sanPhamId, Integer soSao, Pageable pageable, String khachHangId);

  ResponseObject<?> getThongKeDanhGia(String sanPhamId);
}
