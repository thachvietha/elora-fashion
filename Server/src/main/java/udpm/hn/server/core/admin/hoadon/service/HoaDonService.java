package udpm.hn.server.core.admin.hoadon.service;

import udpm.hn.server.core.admin.hoadon.dto.request.SanPhamHoaDonChiTietRequest;
import udpm.hn.server.core.admin.hoadon.dto.request.SearchHoaDonRequest;
import udpm.hn.server.core.admin.hoadon.dto.request.SearchHoaDonXuatExcelRequest;
import udpm.hn.server.core.admin.hoadon.dto.request.SearchLichSuHoaDonRequest;
import udpm.hn.server.core.admin.khachhang.dto.request.ADSearchKhachHangExportExcelRequest;
import udpm.hn.server.core.common.base.ResponseObject;

public interface HoaDonService {
    ResponseObject<?> getAllHoaDon(SearchHoaDonRequest request);

    ResponseObject<byte[]> xuatExcelHoaDon(SearchHoaDonXuatExcelRequest request);

    ResponseObject<?> getHoaDonDetail(String id);

    ResponseObject<?> getLichSuThanhToanHoaDonDetail(String id);

    ResponseObject<?> getHoaDonSanPham(String id, SanPhamHoaDonChiTietRequest request);

    ResponseObject<?> getLichSuThaoTacHoaDon(String id, SearchLichSuHoaDonRequest request);
    ResponseObject<?> getAllMauSacCombobox();
    ResponseObject<?> getAllKichCoCombobox();
    ResponseObject<?> inHoaDon(String id);


}
