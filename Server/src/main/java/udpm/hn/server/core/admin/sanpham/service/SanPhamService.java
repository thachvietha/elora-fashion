package udpm.hn.server.core.admin.sanpham.service;

import udpm.hn.server.core.admin.sanpham.dto.request.AddSanPhamChiTietRequest;
import udpm.hn.server.core.admin.sanpham.dto.request.AddSanPhamRequest;
import udpm.hn.server.core.admin.sanpham.dto.request.SearchSanPhamChiTietRequest;
import udpm.hn.server.core.admin.sanpham.dto.request.SearchSanPhamRequest;
import udpm.hn.server.core.admin.sanpham.dto.request.UpdateSanPhamChiTietRequest;
import udpm.hn.server.core.common.base.ResponseObject;

public interface SanPhamService {

  ResponseObject<?> getAllSanPham(SearchSanPhamRequest request);

  ResponseObject<?> getSoLuongTrangThai(SearchSanPhamRequest request);

  ResponseObject<?> addSanPham(AddSanPhamRequest request);

  ResponseObject<?> updateSanPhamVaBienThe(String id, AddSanPhamRequest request);

  ResponseObject<?> changeStatusSanPham(String id);

  ResponseObject<byte[]> exportExcelSanPham(SearchSanPhamRequest request);

  ResponseObject<?> getSanPhamDetail(String id);

  ResponseObject<?> getSanPhamByTen(String tenSanPham);

  ResponseObject<?> getSanPhamCungThuocTinh(AddSanPhamRequest request);

  ResponseObject<?> getAllSanPhamChiTiet(SearchSanPhamChiTietRequest request);

  ResponseObject<?> addSanPhamChiTiet(AddSanPhamChiTietRequest request);

  ResponseObject<?> getSanPhamChiTietDetail(String id);

  ResponseObject<?> updateSanPhamChiTiet(String id, UpdateSanPhamChiTietRequest request);

  ResponseObject<?> deleteSanPhamChiTiet(String id);

  ResponseObject<?> changeStatusSanPhamChiTiet(String id);

  ResponseObject<?> getToanBoSanPhamChiTiet(SearchSanPhamChiTietRequest request);

  ResponseObject<?> getSoLuongTrangThaiBienThe(SearchSanPhamChiTietRequest request);

  ResponseObject<?> getSoLuongTrangThaiToanBoBienThe(SearchSanPhamChiTietRequest request);

  ResponseObject<?> getMaxGiaBanBySanPhamId(String sanPhamId);

  ResponseObject<?> getMaxGiaBan();
}
