package udpm.hn.server.core.customer.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.DanhGia;
import udpm.hn.server.repository.DanhGiaRepository;

@Repository
public interface CustomerDanhGiaRepository extends DanhGiaRepository {

  /**
   * Lấy danh sách đánh giá HIEN_THI của sản phẩm (public) Nếu có khachHangId, cũng hiển thị đánh
   * giá CHO_DUYET của chính người dùng đó Filter theo số sao nếu có
   */
  @Query(
      """
            SELECT dg FROM DanhGia dg
            WHERE dg.sanPham.id = :sanPhamId
              AND (
                dg.trangThaiDanhGia = udpm.hn.server.infrastructure.constant.TrangThaiDanhGia.HIEN_THI
                OR (
                  :khachHangId IS NOT NULL
                  AND dg.khachHang.id = :khachHangId
                  AND dg.trangThaiDanhGia IN (
                    udpm.hn.server.infrastructure.constant.TrangThaiDanhGia.CHO_DUYET,
                    udpm.hn.server.infrastructure.constant.TrangThaiDanhGia.AN
                  )
                )
              )
              AND (:soSao IS NULL OR dg.soSao = :soSao)
            ORDER BY dg.ngayTao DESC
            """)
  Page<DanhGia> findBySanPhamIdAndTrangThaiHienThi(
      @Param("sanPhamId") String sanPhamId,
      @Param("soSao") Integer soSao,
      @Param("khachHangId") String khachHangId,
      Pageable pageable);

  /** Thống kê: điểm trung bình và số lượng đánh giá HIEN_THI Return: [avgStar, count] */
  @Query(
      """
            SELECT AVG(dg.soSao), COUNT(dg.id)
            FROM DanhGia dg
            WHERE dg.sanPham.id = :sanPhamId
              AND dg.trangThaiDanhGia = udpm.hn.server.infrastructure.constant.TrangThaiDanhGia.HIEN_THI
            """)
  Object[] getThongKeBySanPhamId(@Param("sanPhamId") String sanPhamId);

  /** Phân bố sao: { 5: x, 4: y, 3: z, 2: w, 1: v } Return: List<Object[]> { soSao, count } */
  @Query(
      """
            SELECT dg.soSao, COUNT(dg.id)
            FROM DanhGia dg
            WHERE dg.sanPham.id = :sanPhamId
              AND dg.trangThaiDanhGia = udpm.hn.server.infrastructure.constant.TrangThaiDanhGia.HIEN_THI
            GROUP BY dg.soSao
            """)
  List<Object[]> getPhanBoSaoBySanPhamId(@Param("sanPhamId") String sanPhamId);

  /** Kiểm tra khách hàng đã đánh giá sản phẩm này trong đúng đơn hàng này chưa */
  @Query(
      """
            SELECT CASE WHEN COUNT(dg) > 0 THEN TRUE ELSE FALSE END
            FROM DanhGia dg
            WHERE dg.khachHang.id = :khachHangId
              AND dg.sanPham.id = :sanPhamId
              AND dg.hoaDon.id = :hoaDonId
            """)
  Boolean existsByKhachHangIdAndSanPhamIdAndHoaDonId(
      @Param("khachHangId") String khachHangId,
      @Param("sanPhamId") String sanPhamId,
      @Param("hoaDonId") String hoaDonId);

  /** Lấy đánh giá của khách hàng cho sản phẩm trong một đơn cụ thể */
  Optional<DanhGia> findByKhachHangIdAndSanPhamIdAndHoaDonId(
      String khachHangId, String sanPhamId, String hoaDonId);

  /**
   * Kiểm tra khách hàng đã mua sản phẩm chưa Điều kiện: HoaDon.trangThaiHoaDon = DA_HOAN_THANH AND
   * HoaDonChiTiet chứa SanPham
   */
  @Query(
      value =
          """
            SELECT hd.id
            FROM hoa_don hd
            JOIN hoa_don_chi_tiet hdct ON hdct.hoa_don_id = hd.id
            JOIN san_pham_chi_tiet spct ON spct.id = hdct.san_pham_chi_tiet_id
            WHERE hd.khach_hang_id = :khachHangId
              AND spct.san_pham_id = :sanPhamId
              AND hd.id = :hoaDonId
              AND hd.trang_thai_hoa_don = 'DA_HOAN_THANH'
              AND hd.trang_thai = 0
            LIMIT 1
            """,
      nativeQuery = true)
  String kiemTraDaMuaTrongDon(
      @Param("khachHangId") String khachHangId,
      @Param("sanPhamId") String sanPhamId,
      @Param("hoaDonId") String hoaDonId);
}
