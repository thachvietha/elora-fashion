package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import udpm.hn.server.entity.PhieuGiamGia;

public interface PhieuGiamGiaRepository extends JpaRepository<PhieuGiamGia, String> {

  @Query(
      value =
          """
        SELECT ma_phieu_giam_gia
        FROM phieu_giam_gia
        WHERE ma_phieu_giam_gia REGEXP '^PGG[0-9]{1,6}$'
        ORDER BY CAST(SUBSTRING(ma_phieu_giam_gia, 4) AS UNSIGNED) DESC
        LIMIT 1
    """,
      nativeQuery = true)
  String findLastMaPhieuGiamGia();
}
