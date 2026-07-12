package udpm.hn.server.core.admin.banhang.service;

import udpm.hn.server.entity.ChiTietDotGiamGia;

public interface DotGiamGiaGioHangService {
  void addDotUpdateGiaGioHang(
      String spctId, ChiTietDotGiamGia chiTietDotGiamGia, Boolean trangThai);

  void addDotUpdateGiaOSanPham(String spctId);
}
