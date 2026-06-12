package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.DotGiamGia;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DotGiamGiaRepository extends JpaRepository<DotGiamGia, String> {

    @Query(
        value =
            """
          SELECT ma_dot_giam_gia
          FROM dot_giam_gia
          WHERE ma_dot_giam_gia REGEXP '^DGG[0-9]{1,6}$'
          ORDER BY CAST(SUBSTRING(ma_dot_giam_gia, 4) AS UNSIGNED) DESC
          LIMIT 1
      """,
        nativeQuery = true)
    String findLastMaDotGiamGia();

    List<DotGiamGia> findByNgayKetThucBefore(LocalDateTime currentTime);
}
