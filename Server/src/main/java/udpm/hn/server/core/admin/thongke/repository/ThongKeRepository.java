package udpm.hn.server.core.admin.thongke.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import udpm.hn.server.entity.HoaDon;

public interface ThongKeRepository extends JpaRepository<HoaDon, String> {

  // ========== 1. Tổng quan (4 chỉ số) ==========
  // tong_doanh_thu, tong_doanh_so: CHỈ tính đơn DA_HOAN_THANH, lọc theo thoi_gian_hoan_thanh
  //                 (doanh thu ghi nhận đúng thời điểm hoàn thành, không lệch theo ngày đặt đơn)
  // du_kien: đơn đang xử lý (chưa hoàn thành, chưa hủy) - CHƯA có thoi_gian_hoan_thanh
  //          nên bắt buộc phải lọc theo ngay_tao (mốc duy nhất mà đơn này có)
  // tong_don: tổng số đơn PHÁT SINH trong kỳ - lọc theo ngay_tao vì đây là hoạt động tạo đơn
  // Lưu ý: tong_tien_sau_giam KHÔNG bao gồm phi_van_chuyen => doanh thu ở đây không tính phí ship
  @Query(
          value =
                  """
                SELECT
                    (SELECT COUNT(hd2.id) FROM hoa_don hd2
                        WHERE hd2.ngay_tao BETWEEN :tuMs AND :denMs
                          AND hd2.trang_thai_hoa_don != 'TAO_MOI') AS tong_don,
                    COALESCE(SUM(CASE WHEN hd.trang_thai_hoa_don = 'DA_HOAN_THANH'
                                      THEN hd.tong_tien_sau_giam ELSE 0 END), 0) AS tong_doanh_thu,
                    COALESCE((SELECT SUM(hd3.tong_tien_sau_giam) FROM hoa_don hd3
                        WHERE hd3.ngay_tao BETWEEN :tuMs AND :denMs
                          AND hd3.trang_thai_hoa_don NOT IN ('DA_HOAN_THANH','DA_HUY')), 0) AS du_kien,
                    COALESCE(SUM(CASE WHEN hd.trang_thai_hoa_don = 'DA_HOAN_THANH'
                                      THEN hd.tong_tien_truoc_giam ELSE 0 END), 0) AS tong_doanh_so
                FROM hoa_don hd
                WHERE hd.thoi_gian_hoan_thanh BETWEEN FROM_UNIXTIME(:tuMs / 1000) AND FROM_UNIXTIME(:denMs / 1000)
                  AND hd.trang_thai_hoa_don = 'DA_HOAN_THANH'
            """,
          nativeQuery = true)
  List<Object[]> getTongQuan(@Param("tuMs") Long tuMs, @Param("denMs") Long denMs);

  // ========== 2. Doanh thu theo ngày (chỉ đơn hoàn thành, theo ngày HOÀN THÀNH) ==========
  @Query(
          value =
                  """
                SELECT
                    DATE_FORMAT(hd.thoi_gian_hoan_thanh, '%d/%m/%Y') AS label,
                    COALESCE(SUM(hd.tong_tien_sau_giam), 0) AS value
                FROM hoa_don hd
                WHERE hd.thoi_gian_hoan_thanh BETWEEN FROM_UNIXTIME(:tuMs / 1000) AND FROM_UNIXTIME(:denMs / 1000)
                  AND hd.trang_thai_hoa_don = 'DA_HOAN_THANH'
                GROUP BY DATE_FORMAT(hd.thoi_gian_hoan_thanh, '%d/%m/%Y')
                ORDER BY MIN(hd.thoi_gian_hoan_thanh)
            """,
          nativeQuery = true)
  List<Object[]> getDoanhThuTheoNgay(@Param("tuMs") Long tuMs, @Param("denMs") Long denMs);

  // ========== 3. Phân bố trạng thái đơn hàng ==========
  // Giữ nguyên ngay_tao: mục đích là xem toàn bộ đơn PHÁT SINH trong kỳ được phân bố
  // như thế nào theo trạng thái (kể cả đơn đang xử lý, kể cả đơn đã hủy), khác mục
  // đích của các API doanh thu ở trên nên KHÔNG cần đồng bộ mốc thời gian với chúng.
  @Query(
          value =
                  """
                SELECT hd.trang_thai_hoa_don, COUNT(*) AS so_don
                FROM hoa_don hd
                WHERE hd.ngay_tao BETWEEN :tuMs AND :denMs
                  AND hd.trang_thai_hoa_don != 'TAO_MOI'
                GROUP BY hd.trang_thai_hoa_don
            """,
          nativeQuery = true)
  List<Object[]> getTrangThaiDon(@Param("tuMs") Long tuMs, @Param("denMs") Long denMs);

  // ========== 4. Top 5 sản phẩm bán chạy ==========
  // FIX: Trước đây lọc theo "hd.ngay_tao ... AND hd.trang_thai_hoa_don != 'DA_HUY'" (tính cả đơn
  // đang xử lý/đang giao, theo ngày TẠO đơn) trong khi tong_doanh_thu / getKichCo lại chỉ tính đơn
  // DA_HOAN_THANH theo thoi_gian_hoan_thanh => 2 tập dữ liệu KHÔNG khớp nhau, khiến tỷ trọng (%) ở
  // FE tính ra > 100% khi so với "Tổng doanh thu" ở card tổng quan.
  // Nay đồng bộ lại: chỉ tính đơn ĐÃ HOÀN THÀNH, lọc theo thoi_gian_hoan_thanh, để top sản phẩm và
  // tỷ trọng doanh thu khớp với các chỉ số tổng quan phía trên và với getKichCo.
  @Query(
          value =
                  """
                SELECT
                    sp.ten_san_pham,
                    sp.ma_san_pham,
                    SUM(hdct.so_luong) AS tong_sl,
                    SUM(hdct.so_luong * hdct.don_gia) AS tong_dt
                FROM hoa_don_chi_tiet hdct
                JOIN san_pham_chi_tiet spct ON hdct.san_pham_chi_tiet_id = spct.id
                JOIN san_pham sp ON spct.san_pham_id = sp.id
                JOIN hoa_don hd ON hdct.hoa_don_id = hd.id
                WHERE hd.thoi_gian_hoan_thanh BETWEEN FROM_UNIXTIME(:tuMs / 1000) AND FROM_UNIXTIME(:denMs / 1000)
                  AND hd.trang_thai_hoa_don = 'DA_HOAN_THANH'
                GROUP BY sp.id, sp.ten_san_pham, sp.ma_san_pham
                ORDER BY tong_sl DESC
                LIMIT 5
            """,
          nativeQuery = true)
  List<Object[]> getTopSanPham(@Param("tuMs") Long tuMs, @Param("denMs") Long denMs);

  // ========== 5. Thống kê theo kích cỡ ==========
  // Cùng lý do với mục 4: chỉ tính đơn đã hoàn thành, theo thoi_gian_hoan_thanh.
  @Query(
          value =
                  """
                SELECT
                    kc.ten_kich_co,
                    SUM(hdct.so_luong) AS so_luong
                FROM hoa_don_chi_tiet hdct
                JOIN san_pham_chi_tiet spct ON hdct.san_pham_chi_tiet_id = spct.id
                JOIN kich_co kc ON spct.kich_co_id = kc.id
                JOIN hoa_don hd ON hdct.hoa_don_id = hd.id
                WHERE hd.thoi_gian_hoan_thanh BETWEEN FROM_UNIXTIME(:tuMs / 1000) AND FROM_UNIXTIME(:denMs / 1000)
                  AND hd.trang_thai_hoa_don = 'DA_HOAN_THANH'
                GROUP BY kc.id, kc.ten_kich_co
                ORDER BY so_luong DESC
            """,
          nativeQuery = true)
  List<Object[]> getKichCo(@Param("tuMs") Long tuMs, @Param("denMs") Long denMs);

  // ========== 6. Lấy doanh thu và số đơn trong khoảng (dùng cho các kỳ cố định) ==========
  // Đổi ngay_tao -> thoi_gian_hoan_thanh để đồng bộ mốc ghi nhận doanh thu với mục 1, 2.
  @Query(
          value =
                  """
                SELECT COALESCE(SUM(tong_tien_sau_giam), 0) AS doanh_thu, COUNT(*) AS so_don
                FROM hoa_don
                WHERE thoi_gian_hoan_thanh BETWEEN FROM_UNIXTIME(:tuMs / 1000) AND FROM_UNIXTIME(:denMs / 1000)
                  AND trang_thai_hoa_don = 'DA_HOAN_THANH'
            """,
          nativeQuery = true)
  List<Object[]> getDoanhThuVaSoDonTheoKhoang(@Param("tuMs") Long tuMs, @Param("denMs") Long denMs);

  // ========== 7. Tổng tiền mặt / chuyển khoản ==========
  // 1 hóa đơn có thể có NHIỀU bản ghi thanh_toan (đặt cọc + thanh toán còn
  // lại, nhiều phương thức khác nhau) -> phải SUM theo so_tien của từng lần thanh toán,
  // KHÔNG lấy tong_tien_sau_giam của hoa_don (sẽ bị nhân đôi nếu join 1-nhiều).
  // Lọc theo thoi_gian_hoan_thanh của hóa đơn (đồng bộ phạm vi với tong_doanh_thu ở mục 1)
  // và chỉ tính giao dịch thanh toán SUCCESS.
  // QUAN TRỌNG: thêm cột "khac" để bắt các phương thức thanh toán KHÁC ngoài
  // PAY_CASH/PAY_VNPAY (nếu có) - tránh trường hợp tien_mat + chuyen_khoan + khac
  // không khớp với tong_doanh_thu khi đối chiếu chéo giữa 2 API.
  @Query(
          value =
                  """
                SELECT
                  
                    COALESCE((
                        SELECT SUM(hd.tong_tien_sau_giam + hd.phi_van_chuyen)
                        FROM hoa_don hd
                        WHERE (hd.da_hoan_phi IS NULL OR hd.da_hoan_phi != 'DA_HOAN_PHI')
                          AND hd.thoi_gian_hoan_thanh BETWEEN FROM_UNIXTIME(:tuMs / 1000) AND FROM_UNIXTIME(:denMs / 1000)
                          AND EXISTS (
                              SELECT 1 FROM thanh_toan httt
                              JOIN phuong_thuc_thanh_toan ptt ON httt.phuong_thuc_thanh_toan_id = ptt.id
                              WHERE httt.hoa_don_id = hd.id
                                AND ptt.ma_phuong_thuc IN ('PAY_CASH', 'PAY_COD')
                                AND httt.trang_thai_thanh_toan = 'SUCCESS'
                          )
                    ), 0) AS tien_mat,
         
                  
                    COALESCE((
                        SELECT SUM(httt.so_tien)
                        FROM thanh_toan httt
                        JOIN phuong_thuc_thanh_toan ptt ON httt.phuong_thuc_thanh_toan_id = ptt.id
                        JOIN hoa_don hd ON httt.hoa_don_id = hd.id
                        WHERE ptt.ma_phuong_thuc = 'PAY_VNPAY'
                          AND httt.trang_thai_thanh_toan = 'SUCCESS'
                          AND (hd.da_hoan_phi IS NULL OR hd.da_hoan_phi != 'DA_HOAN_PHI')
                          AND httt.thoi_gian_thanh_toan BETWEEN FROM_UNIXTIME(:tuMs / 1000) AND FROM_UNIXTIME(:denMs / 1000)
                    ), 0)
                    +
                    COALESCE((
                        SELECT SUM(hd.phi_van_chuyen)
                        FROM hoa_don hd
                        WHERE (hd.da_hoan_phi IS NULL OR hd.da_hoan_phi != 'DA_HOAN_PHI')
                          AND hd.id IN (
                            SELECT httt.hoa_don_id
                            FROM thanh_toan httt
                            JOIN phuong_thuc_thanh_toan ptt ON httt.phuong_thuc_thanh_toan_id = ptt.id
                            WHERE ptt.ma_phuong_thuc = 'PAY_VNPAY'
                              AND httt.trang_thai_thanh_toan = 'SUCCESS'
                              AND httt.thoi_gian_thanh_toan BETWEEN FROM_UNIXTIME(:tuMs / 1000) AND FROM_UNIXTIME(:denMs / 1000)
                          )
                    ), 0) AS chuyen_khoan,
         
                  
                    COALESCE((
                        SELECT SUM(httt.so_tien)
                        FROM thanh_toan httt
                        JOIN phuong_thuc_thanh_toan ptt ON httt.phuong_thuc_thanh_toan_id = ptt.id
                        JOIN hoa_don hd ON httt.hoa_don_id = hd.id
                        WHERE ptt.ma_phuong_thuc NOT IN ('PAY_CASH', 'PAY_COD', 'PAY_VNPAY')
                          AND httt.trang_thai_thanh_toan = 'SUCCESS'
                          AND (hd.da_hoan_phi IS NULL OR hd.da_hoan_phi != 'DA_HOAN_PHI')
                          AND httt.thoi_gian_thanh_toan BETWEEN FROM_UNIXTIME(:tuMs / 1000) AND FROM_UNIXTIME(:denMs / 1000)
                    ), 0) AS khac
            """,
          nativeQuery = true)
  List<Object[]> getTongTienMatChuyenKhoan(@Param("tuMs") Long tuMs, @Param("denMs") Long denMs);
}
