package udpm.hn.server.core.admin.sanpham.service;

import java.math.BigDecimal;
import udpm.hn.server.entity.SanPhamChiTiet;

public interface UpdateGiaSanPhamChiTietService {
  void updateGiaThuocDotGiamGia(BigDecimal gia, SanPhamChiTiet sanPhamChiTiet);
}
