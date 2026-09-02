package udpm.hn.server.core.admin.dotgiamgia.service;

import java.util.List;
import udpm.hn.server.core.admin.dotgiamgia.dto.request.ADAddChiTietDotGiamGiaRequest;
import udpm.hn.server.core.admin.dotgiamgia.dto.request.ADCreateDotGiamGiaRequest;
import udpm.hn.server.core.admin.dotgiamgia.dto.request.ADSearchDotGiamGiaRequest;
import udpm.hn.server.core.admin.dotgiamgia.dto.request.ADUpdateDotGiamGiaRequest;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.entity.SanPhamChiTiet;

import udpm.hn.server.core.admin.dotgiamgia.dto.request.ADSearchSanPhamChiTietTrongDotGiamGiaRequest;
import udpm.hn.server.core.admin.dotgiamgia.dto.request.ADSearchSanPhamTrongDotGiamGiaRequest;
import udpm.hn.server.infrastructure.constant.EntityStatus;

public interface ADDotGiamGiaService {

  ResponseObject<?> layTatCa(ADSearchDotGiamGiaRequest request);

  ResponseObject<?> timTheoId(String id);

  ResponseObject<?> taoDotGiamGia(ADCreateDotGiamGiaRequest request);

  ResponseObject<?> capNhatDotGiamGia(String id, ADUpdateDotGiamGiaRequest request);

  ResponseObject<?> xoaMemDotGiamGia(String id);

  ResponseObject<?> thayDoiTrangThai(
      String id, EntityStatus status);

  ResponseObject<?> themChiTietDotGiamGia(
      String dotGiamGiaId, ADAddChiTietDotGiamGiaRequest request);

  ResponseObject<?> xoaMemChiTietDotGiamGia(String chiTietId);

  ResponseObject<?> capNhatChiTietDotGiamGia(
      String chiTietId, ADAddChiTietDotGiamGiaRequest request);

  void xoaMemTatCaDotGiamGiaHetHan();

  void tuDongCapNhatTrangThai();

  List<SanPhamChiTiet> layDanhSachSanPhamChiTiet();

  ResponseObject<?> getDanhSachSanPham(
      ADSearchSanPhamTrongDotGiamGiaRequest
          request);

  ResponseObject<?> getDanhSachSanPhamChiTiet(
      ADSearchSanPhamChiTietTrongDotGiamGiaRequest
          request);

  ResponseObject<?> layDanhSachMauSac();

  ResponseObject<?> layDanhSachKichCo();
}
