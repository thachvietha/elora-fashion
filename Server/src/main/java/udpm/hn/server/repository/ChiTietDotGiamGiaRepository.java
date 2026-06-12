package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.ChiTietDotGiamGia;
import udpm.hn.server.entity.DotGiamGia;
import udpm.hn.server.entity.SanPhamChiTiet;
import udpm.hn.server.entity.XuatXu;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiDotGiamGia;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ChiTietDotGiamGiaRepository extends JpaRepository<ChiTietDotGiamGia,String> {
    Optional<ChiTietDotGiamGia> findByDotGiamGia_TrangThaiDotGiamGiaAndSanPhamChiTiet(EntityTrangThaiDotGiamGia trangThaiDotGiamGia, SanPhamChiTiet sanPhamChiTiet);
    List<ChiTietDotGiamGia> findAllByDotGiamGia_TrangThaiDotGiamGiaAndSanPhamChiTiet(EntityTrangThaiDotGiamGia trangThaiDotGiamGia, SanPhamChiTiet sanPhamChiTiet);
List<ChiTietDotGiamGia>findByDotGiamGiaAndSanPhamChiTiet(DotGiamGia dotGiamGia,SanPhamChiTiet sanPhamChiTiet);
    @Query("""
    SELECT c FROM ChiTietDotGiamGia c
    JOIN c.dotGiamGia d
    WHERE c.sanPhamChiTiet.id = :spctId
      AND c.trangThai = 0
      AND d.trangThaiDotGiamGia = 'ONGOING'
      AND d.ngayBatDau <= :now
      AND d.ngayKetThuc >= :now
""")
    List<ChiTietDotGiamGia> findActiveBySpct(
            @Param("spctId") String spctId,
            @Param("now") LocalDateTime now
    );

    @Query("""
    SELECT c FROM ChiTietDotGiamGia c
    JOIN c.dotGiamGia d
    WHERE c.sanPhamChiTiet.id = :spctId
      AND d.trangThaiDotGiamGia = 'EXPIRED'
    ORDER BY d.ngayKetThuc DESC
""")
    List<ChiTietDotGiamGia> findExpiredBySpct(@Param("spctId") String spctId);
}
