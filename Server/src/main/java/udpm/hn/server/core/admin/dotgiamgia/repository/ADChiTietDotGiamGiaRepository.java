package udpm.hn.server.core.admin.dotgiamgia.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.ChiTietDotGiamGia;

@Repository
public interface ADChiTietDotGiamGiaRepository extends JpaRepository<ChiTietDotGiamGia, String> {
  List<ChiTietDotGiamGia> findByDotGiamGiaId(String dotGiamGiaId);

  @Query(
      "SELECT ctdgg FROM ChiTietDotGiamGia ctdgg WHERE ctdgg.dotGiamGia.id = ?1 AND ctdgg.sanPhamChiTiet.id = ?2")
  ChiTietDotGiamGia findByDotGiamGiaIdAndSanPhamChiTietId(
      String dotGiamGiaId, String sanPhamChiTietId);
}
