package udpm.hn.server.core.admin.sanpham.service;

import udpm.hn.server.entity.SanPhamChiTiet;

import java.math.BigDecimal;

public interface UpdateGiaSanPhamChiTietService {
     void updateGiaThuocDotGiamGia(BigDecimal gia, SanPhamChiTiet sanPhamChiTiet);


}
