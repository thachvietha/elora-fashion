package udpm.hn.server.core.admin.thongke.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import udpm.hn.server.entity.HoaDon;
import java.util.List;

public interface ThongKeRepository extends JpaRepository<HoaDon, String> {

    // ========== 1. Tổng quan (4 chỉ số) ==========
    // tong_doanh_thu: CHỈ tính đơn DA_HOAN_THANH (tiền chỉ ghi nhận vào doanh thu khi đơn đã hoàn thành,
    //                 không tính ngay lúc nổ đơn / mới tạo)
    // du_kien: đơn đang xử lý (chưa hoàn thành, chưa hủy) - mang tính dự báo, KHÔNG cộng vào tong_doanh_thu
    // tong_doanh_so: tổng giá trị TRƯỚC giảm giá (mọi đơn chưa hủy) - gộp từ getTongDoanhSo cũ
    // Lưu ý: tong_tien_sau_giam KHÔNG bao gồm phi_van_chuyen (2 cột riêng trong bảng hoa_don)
    // => doanh thu ở đây đã không tính phí ship, không cần xử lý gì thêm
    @Query(value = """
        SELECT 
            COUNT(hd.id) AS tong_don,
            COALESCE(SUM(CASE WHEN hd.trang_thai_hoa_don = 'DA_HOAN_THANH' 
                              THEN hd.tong_tien_sau_giam ELSE 0 END), 0) AS tong_doanh_thu,
            COALESCE(SUM(CASE WHEN hd.trang_thai_hoa_don NOT IN ('DA_HOAN_THANH','DA_HUY') 
                              THEN hd.tong_tien_sau_giam ELSE 0 END), 0) AS du_kien,
            COALESCE(SUM(hd.tong_tien_truoc_giam), 0) AS tong_doanh_so
        FROM hoa_don hd
        WHERE hd.ngay_tao BETWEEN :tuMs AND :denMs
          AND hd.trang_thai_hoa_don != 'DA_HUY'
    """, nativeQuery = true)
    List<Object[]> getTongQuan(@Param("tuMs") Long tuMs, @Param("denMs") Long denMs);

    // ========== 2. Doanh thu theo ngày (chỉ đơn hoàn thành) ==========
    @Query(value = """
        SELECT 
            DATE_FORMAT(FROM_UNIXTIME(hd.ngay_tao / 1000), '%d/%m/%Y') AS label,
            COALESCE(SUM(hd.tong_tien_sau_giam), 0) AS value
        FROM hoa_don hd
        WHERE hd.ngay_tao BETWEEN :tuMs AND :denMs
          AND hd.trang_thai_hoa_don = 'DA_HOAN_THANH'
        GROUP BY DATE_FORMAT(FROM_UNIXTIME(hd.ngay_tao / 1000), '%d/%m/%Y')
        ORDER BY MIN(hd.ngay_tao)
    """, nativeQuery = true)
    List<Object[]> getDoanhThuTheoNgay(@Param("tuMs") Long tuMs, @Param("denMs") Long denMs);

    // ========== 3. Phân bố trạng thái đơn hàng ==========
    // Loại TAO_MOI: đơn vừa tạo, chưa qua xác nhận, không có giá trị thống kê để hiển thị
    @Query(value = """
        SELECT hd.trang_thai_hoa_don, COUNT(*) AS so_don
        FROM hoa_don hd
        WHERE hd.ngay_tao BETWEEN :tuMs AND :denMs
          AND hd.trang_thai_hoa_don != 'TAO_MOI'
        GROUP BY hd.trang_thai_hoa_don
    """, nativeQuery = true)
    List<Object[]> getTrangThaiDon(@Param("tuMs") Long tuMs, @Param("denMs") Long denMs);

    // ========== 4. Top 5 sản phẩm bán chạy ==========
    @Query(value = """
        SELECT 
            sp.ten_san_pham,
            sp.ma_san_pham,
            SUM(hdct.so_luong) AS tong_sl,
            SUM(hdct.so_luong * hdct.don_gia) AS tong_dt
        FROM hoa_don_chi_tiet hdct
        JOIN san_pham_chi_tiet spct ON hdct.san_pham_chi_tiet_id = spct.id
        JOIN san_pham sp ON spct.san_pham_id = sp.id
        JOIN hoa_don hd ON hdct.hoa_don_id = hd.id
        WHERE hd.ngay_tao BETWEEN :tuMs AND :denMs
          AND hd.trang_thai_hoa_don != 'DA_HUY'
        GROUP BY sp.id, sp.ten_san_pham, sp.ma_san_pham
        ORDER BY tong_sl DESC
        LIMIT 5
    """, nativeQuery = true)
    List<Object[]> getTopSanPham(@Param("tuMs") Long tuMs, @Param("denMs") Long denMs);

    // ========== 5. Thống kê theo kích cỡ ==========
    @Query(value = """
        SELECT 
            kc.ten_kich_co,
            SUM(hdct.so_luong) AS so_luong
        FROM hoa_don_chi_tiet hdct
        JOIN san_pham_chi_tiet spct ON hdct.san_pham_chi_tiet_id = spct.id
        JOIN kich_co kc ON spct.kich_co_id = kc.id
        JOIN hoa_don hd ON hdct.hoa_don_id = hd.id
        WHERE hd.ngay_tao BETWEEN :tuMs AND :denMs
          AND hd.trang_thai_hoa_don != 'DA_HUY'
        GROUP BY kc.id, kc.ten_kich_co
        ORDER BY so_luong DESC
    """, nativeQuery = true)
    List<Object[]> getKichCo(@Param("tuMs") Long tuMs, @Param("denMs") Long denMs);

    // ========== 6. Lấy doanh thu và số đơn trong khoảng (dùng cho các kỳ cố định) ==========
    // CHỈ tính đơn DA_HOAN_THANH, đồng bộ logic với getTongQuan
    @Query(value = """
        SELECT COALESCE(SUM(tong_tien_sau_giam), 0) AS doanh_thu, COUNT(*) AS so_don
        FROM hoa_don
        WHERE ngay_tao BETWEEN :tuMs AND :denMs
          AND trang_thai_hoa_don = 'DA_HOAN_THANH'
    """, nativeQuery = true)
    List<Object[]> getDoanhThuVaSoDonTheoKhoang(@Param("tuMs") Long tuMs, @Param("denMs") Long denMs);
    // ========== 7. Tổng tiền mặt / chuyển khoản ==========
    // 1 hóa đơn có thể có NHIỀU bản ghi hinh_thuc_thanh_toan (đặt cọc + thanh toán
    // còn lại, nhiều phương thức khác nhau) -> phải SUM theo so_tien của từng lần
    // thanh toán, KHÔNG lấy tong_tien_sau_giam của hoa_don (sẽ bị nhân đôi nếu join
    // 1-nhiều). Chỉ tính giao dịch thanh toán SUCCESS, gắn với đơn đã DA_HOAN_THANH
    // để đồng bộ phạm vi với tong_doanh_thu ở mục 1.
    @Query(value = """
        SELECT
            COALESCE(SUM(CASE WHEN ptt.ma_phuong_thuc = 'PTTT_TIEN_MAT'
                              THEN httt.so_tien ELSE 0 END), 0) AS tien_mat,
            COALESCE(SUM(CASE WHEN ptt.ma_phuong_thuc != 'PTTT_TIEN_MAT'
                              THEN httt.so_tien ELSE 0 END), 0) AS chuyen_khoan
        FROM hinh_thuc_thanh_toan httt
        JOIN hoa_don hd ON httt.hoa_don_id = hd.id
        JOIN phuong_thuc_thanh_toan ptt ON httt.phuong_thuc_thanh_toan_id = ptt.id
        WHERE hd.ngay_tao BETWEEN :tuMs AND :denMs
          AND hd.trang_thai_hoa_don = 'DA_HOAN_THANH'
          AND httt.trang_thai_thanh_toan = 'SUCCESS'
    """, nativeQuery = true)
    List<Object[]> getTongTienMatChuyenKhoan(@Param("tuMs") Long tuMs, @Param("denMs") Long denMs);
}