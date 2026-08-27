package udpm.hn.server.core.admin.dotgiamgia.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.SanPham;

@Repository
public interface ADSanPhamDotGiamGiaRepository extends JpaRepository<SanPham, String> {

  @Query(
      """
        SELECT sp FROM SanPham sp
        WHERE (:keyword IS NULL OR :keyword = ''
               OR LOWER(sp.maSanPham) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(sp.tenSanPham) LIKE LOWER(CONCAT('%', :keyword, '%')))
        ORDER BY sp.ngayTao DESC
    """)
  Page<SanPham> searchSanPham(@Param("keyword") String keyword, Pageable pageable);
}
