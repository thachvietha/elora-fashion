package udpm.hn.server.core.admin.banhang.service;

import java.util.List;
import udpm.hn.server.core.admin.banhang.dto.request.AddSanPhamGioHangRequest;
import udpm.hn.server.core.admin.banhang.dto.request.CheckPggAndDggRequest;
import udpm.hn.server.core.admin.banhang.dto.request.ChonKhachHangRequest;
import udpm.hn.server.core.admin.banhang.dto.request.GoiYPggRequest;
import udpm.hn.server.core.admin.banhang.dto.request.SearchChinhSuaThongTinRequest;
import udpm.hn.server.core.admin.banhang.dto.request.SearchSanPhamBanHangRequest;
import udpm.hn.server.core.admin.banhang.dto.request.SearchSanPhamGioHangRequest;
import udpm.hn.server.core.admin.banhang.dto.request.TangGiamSoLuongSanPhamRequest;
import udpm.hn.server.core.admin.banhang.dto.request.ThanhToanHoaDonRequest;
import udpm.hn.server.core.admin.banhang.dto.request.UpdateThongTinNguoiNhanRequest;
import udpm.hn.server.core.common.base.ResponseObject;

public interface BanHangService {
  ResponseObject<?> taoHoaDonCho();

  ResponseObject<?> dahhSachHoaDonCho();

  ResponseObject<?> xoaHoaDonCho(String id);

  ResponseObject<?> chonSanPhamAddGioHang(SearchSanPhamBanHangRequest request);

  ResponseObject<?> themSanPhamVaoGioHang(String id, AddSanPhamGioHangRequest request);

  ResponseObject<?> getSanPhamGioHang(String id, SearchSanPhamGioHangRequest request);

  ResponseObject<?> tangGiamSoLuongSanPham(
      String hoaDonChiTietId, TangGiamSoLuongSanPhamRequest request);

  ResponseObject<?> xoaSanPhamGioHang(List<String> ids);

  ResponseObject<?> defaultKhachVangLai(String hoaDonId);

  ResponseObject<?> chonKhachHang(String hoaDonId, ChonKhachHangRequest request);

  ResponseObject<?> goiYPhieuGiamGia(String hoaDonId, GoiYPggRequest request);

  ResponseObject<?> getAllPTTT();

  ResponseObject<?> getAllTTChinhSuaNguoiNhan(
      String honDonId, SearchChinhSuaThongTinRequest request);

  ResponseObject<?> updateThongTinNguoiNhan(
      String honDonId, UpdateThongTinNguoiNhanRequest request);

  ResponseObject<?> thanhToan(String hoaDonId, ThanhToanHoaDonRequest request);

  ResponseObject<?> checkPgg(String pggId);

  ResponseObject<?> checkDgg(CheckPggAndDggRequest request);

  ResponseObject<?> checkThongTin(String hoaDonId, ThanhToanHoaDonRequest request);

  ResponseObject<?> updateLoaiHoaDon(String hoaDonId, String loaiHoaDon);
}
