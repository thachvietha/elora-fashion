package udpm.hn.server.repository;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.DanhGiaPhienChat;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface DanhGiaPhienChatRepository extends JpaRepository<DanhGiaPhienChat, String> {
  Optional<DanhGiaPhienChat> findByPhienChatId(String phienChatId);

  Optional<DanhGiaPhienChat> findByPhienChatIdAndKhachHangId(
      String phienChatId, String khachHangId);

  // Kiểm tra khách hàng đã từng đánh giá bất kỳ phiên chat nào chưa
  Optional<DanhGiaPhienChat> findFirstByKhachHangId(String khachHangId);

  @Modifying
  @Transactional
  @Query("DELETE FROM DanhGiaPhienChat dg WHERE dg.diemDanhGia IS NULL OR dg.diemDanhGia < 1 OR dg.nhanXet = 'BỎ QUA'")
  void deleteSkippedRatings();

  @Query(
      value =
          """
          SELECT dg FROM DanhGiaPhienChat dg
          LEFT JOIN FETCH dg.phienChat pc
          LEFT JOIN FETCH dg.khachHang kh
          WHERE dg.diemDanhGia IS NOT NULL AND dg.diemDanhGia >= 1
            AND (:keyword IS NULL OR :keyword = ''
                 OR LOWER(COALESCE(kh.hoVaTen, pc.tenKhachHang, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
                 OR LOWER(COALESCE(kh.email, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
                 OR LOWER(COALESCE(dg.nhanXet, '')) LIKE LOWER(CONCAT('%', :keyword, '%')))
            AND (:soSao IS NULL OR dg.diemDanhGia = :soSao)
          ORDER BY dg.ngayDanhGia DESC
          """,
      countQuery =
          """
          SELECT COUNT(dg) FROM DanhGiaPhienChat dg
          LEFT JOIN dg.phienChat pc
          LEFT JOIN dg.khachHang kh
          WHERE dg.diemDanhGia IS NOT NULL AND dg.diemDanhGia >= 1
            AND (:keyword IS NULL OR :keyword = ''
                 OR LOWER(COALESCE(kh.hoVaTen, pc.tenKhachHang, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
                 OR LOWER(COALESCE(kh.email, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
                 OR LOWER(COALESCE(dg.nhanXet, '')) LIKE LOWER(CONCAT('%', :keyword, '%')))
            AND (:soSao IS NULL OR dg.diemDanhGia = :soSao)
          """)
  Page<DanhGiaPhienChat> searchDanhGiaAi(
      @Param("keyword") String keyword, @Param("soSao") Integer soSao, Pageable pageable);
}
