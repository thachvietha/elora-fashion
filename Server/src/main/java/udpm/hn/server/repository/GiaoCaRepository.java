package udpm.hn.server.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.GiaoCa;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiGiaoCa;

@Repository
public interface GiaoCaRepository extends JpaRepository<GiaoCa, String> {
  Optional<GiaoCa> findByNhanVien_IdAndTrangThaiGiaoCa(
      String nhanVienId, EntityTrangThaiGiaoCa trangThaiGiaoCa);

  Optional<GiaoCa> findFirstByTrangThaiGiaoCaOrderByThoiGianKetThucCaDesc(
      EntityTrangThaiGiaoCa trangThaiGiaoCa);

  Optional<GiaoCa> findFirstByNhanVien_IdAndLichLamViec_IdOrderByNgayTaoDesc(
      String nhanVienId, String lichLamViecId);

  Optional<GiaoCa> findByIdAndNhanVien_Id(String id, String nhanVienId);

  boolean existsByNhanVien_IdAndTrangThaiGiaoCa(
      String nhanVienId, EntityTrangThaiGiaoCa trangThaiGiaoCa);

  long countByTrangThaiGiaoCa(EntityTrangThaiGiaoCa trangThaiGiaoCa);

  java.util.List<GiaoCa> findByTrangThaiGiaoCa(EntityTrangThaiGiaoCa trangThaiGiaoCa);

  @Query(
      "SELECT gc FROM GiaoCa gc WHERE gc.nhanVien.id = :nhanVienId AND gc.trangThaiGiaoCa = :trangThai AND (gc.daXemKetCa IS NULL OR gc.daXemKetCa = false) ORDER BY gc.thoiGianKetThucCa DESC")
  java.util.List<GiaoCa> findChuaXemKetCa(
      @org.springframework.data.repository.query.Param("nhanVienId") String nhanVienId,
      @org.springframework.data.repository.query.Param("trangThai")
          EntityTrangThaiGiaoCa trangThai);

  @Query(
      "SELECT gc FROM GiaoCa gc "
          + "LEFT JOIN gc.nhanVien nv "
          + "LEFT JOIN gc.lichLamViec llv "
          + "LEFT JOIN llv.caLam cl "
          + "WHERE (:keyword IS NULL OR :keyword = '' OR LOWER(nv.hoVaTen) LIKE LOWER(CONCAT('%', :keyword, '%')) "
          + "   OR LOWER(nv.maNhanVien) LIKE LOWER(CONCAT('%', :keyword, '%')) "
          + "   OR LOWER(cl.tenCaLam) LIKE LOWER(CONCAT('%', :keyword, '%'))) "
          + "AND (:tuNgay IS NULL OR gc.thoiGianNhanCa >= :tuNgay "
          + "   OR (gc.thoiGianNhanCa IS NULL AND gc.thoiGianKetThucCa >= :tuNgay)) "
          + "AND (:denNgay IS NULL OR gc.thoiGianNhanCa <= :denNgay "
          + "   OR (gc.thoiGianNhanCa IS NULL AND gc.thoiGianKetThucCa <= :denNgay)) "
          + "AND (:trangThai IS NULL OR gc.trangThaiGiaoCa = :trangThai)")
  org.springframework.data.domain.Page<GiaoCa> findLichSuHoatDong(
      @org.springframework.data.repository.query.Param("keyword") String keyword,
      @org.springframework.data.repository.query.Param("tuNgay") java.time.LocalDateTime tuNgay,
      @org.springframework.data.repository.query.Param("denNgay") java.time.LocalDateTime denNgay,
      @org.springframework.data.repository.query.Param("trangThai")
          EntityTrangThaiGiaoCa trangThai,
      org.springframework.data.domain.Pageable pageable);
}
