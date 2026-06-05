package udpm.hn.server.core.admin.banhang.service;

import udpm.hn.server.core.admin.banhang.dto.request.AddDiaChiKhachHangBanHangRequest;
import udpm.hn.server.core.admin.banhang.dto.request.SearchKhachHangBanHangRequest;
import udpm.hn.server.core.admin.banhang.dto.request.ThemKhachHangBanHangRequest;
import udpm.hn.server.core.admin.khachhang.dto.request.ADAddAndUpdateDiaChiKhachHangRequest;
import udpm.hn.server.core.common.base.ResponseObject;

public interface KhachHangService {
    ResponseObject<?>getAllKhachHangBanHang(SearchKhachHangBanHangRequest request);
    ResponseObject<?>themKhachHang(ThemKhachHangBanHangRequest request);
    ResponseObject<?> addDiaChiKhachHangBanHang(String khachHangId,AddDiaChiKhachHangBanHangRequest request);
}
