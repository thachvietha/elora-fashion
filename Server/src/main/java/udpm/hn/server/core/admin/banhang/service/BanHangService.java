package udpm.hn.server.core.admin.banhang.service;

import udpm.hn.server.core.admin.banhang.dto.request.ThemSanPhamGioHangRequest;
import udpm.hn.server.core.common.base.ResponseObject;

public interface BanHangService {
    ResponseObject<?>taoHoaDonCho();
    ResponseObject<?>dahhSachHoaDonCho();
    ResponseObject<?>xoaHoaDonCho(String id);
    ResponseObject<?>chonSanPhamAddGioHang(ThemSanPhamGioHangRequest request);
}
