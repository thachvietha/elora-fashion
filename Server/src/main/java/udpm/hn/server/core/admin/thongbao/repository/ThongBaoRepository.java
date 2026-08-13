package udpm.hn.server.core.admin.thongbao.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import udpm.hn.server.core.admin.thongbao.dto.ThongBaoResponse;
import udpm.hn.server.entity.ThongBao;

@Repository
public interface ThongBaoRepository extends JpaRepository<ThongBao, String> {

  @Query(
      value =
          """
          SELECT
            tb.id AS id,
            tb.maHoaDon AS maHoaDon,
            hd.id AS hoaDonId,
            tb.hoVaTenKhachHang AS hoVaTenKhachHang,
            tb.tongTien AS tongTien,
            tb.ngayTao AS ngayTao,
            tb.daXem AS daXem
          FROM ThongBao tb
          LEFT JOIN HoaDon hd ON hd.maHoaDon = tb.maHoaDon
          ORDER BY tb.ngayTao DESC
          """)
  List<ThongBaoResponse> findAllThongBao();

  @Query(
      value = """
          SELECT COUNT(tb) FROM ThongBao tb WHERE tb.daXem = FALSE
          """)
  long countChuaXem();

  @Modifying
  @Transactional
  @Query("UPDATE ThongBao tb SET tb.daXem = TRUE WHERE tb.id = :id")
  void markAsRead(@Param("id") String id);

  @Modifying
  @Transactional
  @Query("UPDATE ThongBao tb SET tb.daXem = TRUE")
  void markAllAsRead();
}