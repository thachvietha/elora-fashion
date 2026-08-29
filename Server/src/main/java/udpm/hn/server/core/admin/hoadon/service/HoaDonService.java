package udpm.hn.server.core.admin.hoadon.service;

import udpm.hn.server.core.admin.hoadon.dto.request.ChuyenTrangThaiHoaDonRequest;
import udpm.hn.server.core.admin.hoadon.dto.request.SanPhamHoaDonChiTietRequest;
import udpm.hn.server.core.admin.hoadon.dto.request.SearchHoaDonRequest;
import udpm.hn.server.core.admin.hoadon.dto.request.SearchHoaDonSoLuongRequest;
import udpm.hn.server.core.admin.hoadon.dto.request.SearchHoaDonXuatExcelRequest;
import udpm.hn.server.core.admin.hoadon.dto.request.SearchLichSuHoaDonRequest;
import udpm.hn.server.core.admin.hoadon.dto.request.UpdateThongTinHoaDonNguoiNhanRequest;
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

  ResponseObject<?> chuyenTTTuChoXacNhanSangDaXacNhan(
      String id, ChuyenTrangThaiHoaDonRequest request);

  ResponseObject<?> chuyenTTChoXacNhanSangChoNhapHang(
      String id, ChuyenTrangThaiHoaDonRequest request);


  ResponseObject<?> chuyenTTTuDaXacNhanSangChoGiaoHang(
      String id, ChuyenTrangThaiHoaDonRequest request);

  ResponseObject<?> chuyenTTTuChoGiaoHangSangDangGiaoHang(
      String id, ChuyenTrangThaiHoaDonRequest request);

  ResponseObject<?> chuyenTTSangGapSuCo(
      String id, ChuyenTrangThaiHoaDonRequest request);

  ResponseObject<?> chuyenTTTuDangGiaoHangSangDaGiaoHang(
      String id, ChuyenTrangThaiHoaDonRequest request);

  ResponseObject<?> chuyenTTTuDaGiaoHangSangDaHoanThanh(
      String id, ChuyenTrangThaiHoaDonRequest request);

  ResponseObject<?> chuyenTTChoXacNhanSangHuy(String id, ChuyenTrangThaiHoaDonRequest request);

  ResponseObject<?> hoanTien(String id);

  ResponseObject<?> hienThiSoLuongDon(SearchHoaDonSoLuongRequest request);

  ResponseObject<?> thayDoiThongTinNhanHang1Lan(
      String hoaDonId, UpdateThongTinHoaDonNguoiNhanRequest request);

  ResponseObject<?> muaLai(String id);
}
