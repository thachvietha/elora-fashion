package udpm.hn.server.core.admin.dotgiamgia.repository;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.DotGiamGia;
import udpm.hn.server.infrastructure.constant.EntityStatus;

import static udpm.hn.server.infrastructure.constant.EntityStatus.ACTIVE;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiDotGiamGia;
import static udpm.hn.server.infrastructure.constant.EntityTrangThaiDotGiamGia.COMING_SOON;
import static udpm.hn.server.infrastructure.constant.EntityTrangThaiDotGiamGia.ONGOING;

@Repository
public interface ADDotGiamGiaRepository extends JpaRepository<DotGiamGia, String> {

  @Query(
      """
        SELECT dgg FROM DotGiamGia dgg
        WHERE (:keyword IS NULL OR :keyword = ''
               OR LOWER(dgg.maDotGiamGia) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(dgg.tenDotGiamGia) LIKE LOWER(CONCAT('%', :keyword, '%')))
          AND (CAST(:ngayBatDau AS timestamp) IS NULL OR dgg.ngayBatDau >= :ngayBatDau)
          AND (CAST(:ngayKetThuc AS timestamp) IS NULL OR dgg.ngayKetThuc <= :ngayKetThuc)
          AND (:trangThai IS NULL OR dgg.trangThaiDotGiamGia = :trangThai)
        ORDER BY dgg.ngayTao DESC
    """)
  Page<DotGiamGia> search(
      Pageable pageable,
      @Param("keyword") String keyword,
      @Param("ngayBatDau") LocalDateTime ngayBatDau,
      @Param("ngayKetThuc") LocalDateTime ngayKetThuc,
      @Param("trangThai")
          EntityTrangThaiDotGiamGia trangThai);

  @Query("SELECT dgg FROM DotGiamGia dgg WHERE dgg.id = :id")
  DotGiamGia findDetailById(@Param("id") String id);

  @Query("SELECT dgg FROM DotGiamGia dgg WHERE dgg.trangThai = ?1 AND dgg.ngayKetThuc <= ?2")
  List<DotGiamGia> findExpiredDiscounts(EntityStatus status, LocalDateTime now);

  @Query(
      "SELECT dgg FROM DotGiamGia dgg WHERE dgg.trangThai = ?1 AND dgg.ngayBatDau <= ?2 AND dgg.ngayKetThuc > ?2")
  List<DotGiamGia> findActiveDiscounts(EntityStatus status, LocalDateTime now);

  @Query("SELECT dgg FROM DotGiamGia dgg WHERE dgg.trangThai = ?1 AND dgg.ngayBatDau > ?2")
  List<DotGiamGia> findPendingDiscounts(EntityStatus status, LocalDateTime now);

  @Query(
      """
        SELECT dgg FROM DotGiamGia dgg
        WHERE dgg.ngayBatDau <= :now
          AND dgg.ngayKetThuc > :now
          AND dgg.trangThai = ACTIVE
          AND dgg.trangThaiDotGiamGia = EntityTrangThaiDotGiamGia.COMING_SOON
    """)
  List<DotGiamGia> findDiscountsToStart(@Param("now") LocalDateTime now);

  @Query(
      """
        SELECT dgg FROM DotGiamGia dgg
        WHERE dgg.ngayKetThuc <= :now
          AND dgg.trangThai = ACTIVE
          AND dgg.trangThaiDotGiamGia = EntityTrangThaiDotGiamGia.ONGOING
    """)
  List<DotGiamGia> findDiscountsToExpire(@Param("now") LocalDateTime now);

  List<DotGiamGia> findByTrangThai(EntityStatus trangThai);
}

