package udpm.hn.server.core.admin.dotgiamgia.repository;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.SanPhamChiTiet;

@Repository
public interface ADSanPhamChiTietDotGiamGiaRepository
    extends JpaRepository<SanPhamChiTiet, String> {

  @Query(
      """
        SELECT spct FROM SanPhamChiTiet spct
        WHERE (coalesce(:idSanPhamList, null) IS NULL OR spct.sanPham.id IN :idSanPhamList)
          AND (:keyword IS NULL OR :keyword = ''
               OR LOWER(spct.maSanPhamChiTiet) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(spct.sanPham.tenSanPham) LIKE LOWER(CONCAT('%', :keyword, '%')))
          AND (:idMauSac IS NULL OR :idMauSac = '' OR spct.mauSac.id = :idMauSac)
          AND (:idKichCo IS NULL OR :idKichCo = '' OR spct.kichCo.id = :idKichCo)
        ORDER BY spct.ngayTao DESC
    """)
  Page<SanPhamChiTiet> searchSanPhamChiTiet(
      @Param("idSanPhamList") List<String> idSanPhamList,
      @Param("keyword") String keyword,
      @Param("idMauSac") String idMauSac,
      @Param("idKichCo") String idKichCo,
      Pageable pageable);
}
