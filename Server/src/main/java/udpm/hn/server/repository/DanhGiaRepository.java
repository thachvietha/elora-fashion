package udpm.hn.server.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.DanhGia;
import udpm.hn.server.infrastructure.constant.TrangThaiDanhGia;

@Repository
public interface DanhGiaRepository extends JpaRepository<DanhGia, String> {

  List<DanhGia> findByTrangThaiDanhGia(TrangThaiDanhGia trangThaiDanhGia);

  @Query(
      "SELECT AVG(dg.soSao), COUNT(dg.id) FROM DanhGia dg "
          + "WHERE dg.sanPham.id = :sanPhamId "
          + "AND dg.trangThaiDanhGia = 'HIEN_THI'")
  Object[] getThongKeBySanPhamId(@Param("sanPhamId") String sanPhamId);
}
