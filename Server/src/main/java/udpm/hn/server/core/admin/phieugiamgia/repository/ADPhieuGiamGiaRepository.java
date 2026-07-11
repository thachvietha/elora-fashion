package udpm.hn.server.core.admin.phieugiamgia.repository;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.PhieuGiamGia;
import udpm.hn.server.infrastructure.constant.*;

@Repository
public interface ADPhieuGiamGiaRepository extends JpaRepository<PhieuGiamGia, String> {

  @Query(
      """
        SELECT p FROM PhieuGiamGia p
        WHERE
        (:keyword IS NULL OR p.maPhieuGiamGia LIKE %:keyword% OR p.tenPhieuGiamGia LIKE %:keyword%)
        AND (:loaiGiamGia IS NULL OR p.loaiGiamGia = :loaiGiamGia)
        AND (:doiTuongApDung IS NULL OR p.doiTuongApDung = :doiTuongApDung)
        AND (:trangThaiPhieuGiamGia IS NULL OR p.trangThaiPhieuGiamGia = :trangThaiPhieuGiamGia)
        AND (:thoiGianBatDau IS NULL OR p.thoiGianBatDau >= :thoiGianBatDau)
        AND (:thoiGianKetThuc IS NULL OR p.thoiGianKetThuc <= :thoiGianKetThuc)
        ORDER BY p.ngayTao DESC
    """)
  Page<PhieuGiamGia> search(
      Pageable pageable,
      @Param("keyword") String keyword,
      @Param("loaiGiamGia") EntityLoaiGiamGia loaiGiamGia,
      @Param("doiTuongApDung") EntityDoiTuongApDung doiTuongApDung,
      @Param("trangThaiPhieuGiamGia") EntityTrangThaiPhieuGiamGia trangThaiPhieuGiamGia,
      @Param("thoiGianBatDau") LocalDateTime thoiGianBatDau,
      @Param("thoiGianKetThuc") LocalDateTime thoiGianKetThuc);

  @Query(
      """
        SELECT p FROM PhieuGiamGia p
        WHERE p.thoiGianBatDau <= :now
        AND p.thoiGianKetThuc > :now
        AND (p.soLuong > 0 OR p.soLuong IS NULL)
        AND p.trangThaiPhieuGiamGia = udpm.hn.server.infrastructure.constant.EntityTrangThaiPhieuGiamGia.CHUA_KICH_HOAT
    """)
  List<PhieuGiamGia> findPhieuCanBatDau(@Param("now") LocalDateTime now);

  @Query(
      """
        SELECT p FROM PhieuGiamGia p
        WHERE p.thoiGianKetThuc < :now
        AND p.trangThaiPhieuGiamGia = udpm.hn.server.infrastructure.constant.EntityTrangThaiPhieuGiamGia.DANG_AP_DUNG
    """)
  List<PhieuGiamGia> findPhieuCanHetHan(@Param("now") LocalDateTime now);

  @Query(
      """
        SELECT p FROM PhieuGiamGia p
        WHERE p.soLuong IS NOT NULL AND p.soLuong <= 0
        AND p.trangThaiPhieuGiamGia = udpm.hn.server.infrastructure.constant.EntityTrangThaiPhieuGiamGia.DANG_AP_DUNG
    """)
  List<PhieuGiamGia> findPhieuCanHetLuot();

  @Query(
      "SELECT DISTINCT hd.khachHang.id FROM HoaDon hd WHERE hd.phieuGiamGia.id = :phieuId AND hd.khachHang.id IS NOT NULL")
  List<String> findKhachHangIdsUsedPhieu(@Param("phieuId") String phieuId);
}
