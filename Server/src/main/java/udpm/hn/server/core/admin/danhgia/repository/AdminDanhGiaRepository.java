package udpm.hn.server.core.admin.danhgia.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.DanhGia;
import udpm.hn.server.repository.DanhGiaRepository;

import static udpm.hn.server.infrastructure.constant.TrangThaiDanhGia.HIEN_THI;

@Repository
public interface AdminDanhGiaRepository extends DanhGiaRepository {

  /** Admin: Lấy toàn bộ đánh giá với filter */
  @Query(
      """
            SELECT dg FROM DanhGia dg
            WHERE (:keyword IS NULL OR :keyword = ''
                   OR LOWER(dg.sanPham.tenSanPham) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(dg.khachHang.hoVaTen) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:trangThai IS NULL OR :trangThai = '' OR CAST(dg.trangThaiDanhGia AS string) = :trangThai)
              AND (:aiKetQua IS NULL OR :aiKetQua = '' OR dg.aiKetQua = :aiKetQua)
              AND (:sanPhamId IS NULL OR :sanPhamId = '' OR dg.sanPham.id = :sanPhamId)
              AND (:soSao IS NULL OR dg.soSao = :soSao)
            ORDER BY dg.ngayTao DESC
            """)
  Page<DanhGia> searchDanhGia(
      @Param("keyword") String keyword,
      @Param("trangThai") String trangThai,
      @Param("aiKetQua") String aiKetQua,
      @Param("sanPhamId") String sanPhamId,
      @Param("soSao") Integer soSao,
      Pageable pageable);

  /** Đếm theo trạng thái (cho badge) */
  @Query(
      """
            SELECT CAST(dg.trangThaiDanhGia AS string), COUNT(dg.id)
            FROM DanhGia dg
            GROUP BY dg.trangThaiDanhGia
            """)
  Object[][] countByTrangThai();

  /** Thống kê sản phẩm: điểm trung bình và số lượng đánh giá HIEN_THI Return: [avgStar, count] */
  @Query(
      """
            SELECT AVG(dg.soSao), COUNT(dg.id)
            FROM DanhGia dg
            WHERE dg.sanPham.id = :sanPhamId
              AND dg.trangThaiDanhGia = HIEN_THI
            """)
  Object[] getThongKeBySanPhamId(@Param("sanPhamId") String sanPhamId);
}

