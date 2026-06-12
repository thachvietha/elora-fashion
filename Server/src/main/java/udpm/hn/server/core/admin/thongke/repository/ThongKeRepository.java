package udpm.hn.server.core.admin.thongke.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import udpm.hn.server.entity.HoaDon;
import java.time.LocalDateTime;
import java.util.List;

public interface ThongKeRepository extends JpaRepository<HoaDon, String> {

    @Query(value = "SELECT COALESCE(SUM(hd.tong_tien_sau_giam), 0) FROM hoa_don hd " +
            "WHERE hd.trang_thai_hoa_don = 'DA_HOAN_THANH' " +
            "AND FROM_UNIXTIME(hd.ngay_tao/1000) BETWEEN :from AND :to",
            nativeQuery = true)
    Long getTotalRevenue(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    @Query(value = "SELECT COALESCE(SUM(hdct.so_luong), 0) FROM hoa_don_chi_tiet hdct " +
            "JOIN hoa_don hd ON hd.id = hdct.hoa_don_id " +
            "WHERE hd.trang_thai_hoa_don = 'DA_HOAN_THANH' " +
            "AND FROM_UNIXTIME(hd.ngay_tao/1000) BETWEEN :from AND :to",
            nativeQuery = true)
    Integer getTotalProductsSold(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    @Query(value = "SELECT COUNT(*) FROM hoa_don hd " +
            "WHERE FROM_UNIXTIME(hd.ngay_tao/1000) BETWEEN :from AND :to " +
            "AND hd.trang_thai_hoa_don != 'TAO_MOI'",
            nativeQuery = true)
    Integer getTotalOrders(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    @Query(value = "SELECT COUNT(*) FROM hoa_don hd " +
            "WHERE hd.trang_thai_hoa_don = 'DA_HOAN_THANH' " +
            "AND FROM_UNIXTIME(hd.ngay_tao/1000) BETWEEN :from AND :to",
            nativeQuery = true)
    Integer getSuccessOrders(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    @Query(value = "SELECT COUNT(*) FROM hoa_don hd " +
            "WHERE hd.trang_thai_hoa_don = 'DA_HUY' " +
            "AND FROM_UNIXTIME(hd.ngay_tao/1000) BETWEEN :from AND :to",
            nativeQuery = true)
    Integer getCancelOrders(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    @Query(value = "SELECT COUNT(*) FROM hoa_don hd " +
            "WHERE hd.trang_thai_hoa_don IN ('CHO_XAC_NHAN','DA_XAC_NHAN','CHO_GIAO_HANG','DANG_GIAO_HANG','DA_GIAO_HANG') " +
            "AND FROM_UNIXTIME(hd.ngay_tao/1000) BETWEEN :from AND :to",
            nativeQuery = true)
    Integer getPendingOrders(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    @Query(value = "SELECT DATE_FORMAT(FROM_UNIXTIME(hd.ngay_tao/1000), '%Y-%m') as label, " +
            "COALESCE(SUM(hd.tong_tien_sau_giam), 0) as revenue " +
            "FROM hoa_don hd WHERE hd.trang_thai_hoa_don = 'DA_HOAN_THANH' " +
            "AND FROM_UNIXTIME(hd.ngay_tao/1000) BETWEEN :from AND :to " +
            "GROUP BY label ORDER BY label ASC",
            nativeQuery = true)
    List<Object[]> getMonthlyRevenue(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    @Query(value = "SELECT DATE_FORMAT(FROM_UNIXTIME(hd.ngay_tao/1000), '%Y-%m-%d') as label, " +
            "COALESCE(SUM(hd.tong_tien_sau_giam), 0) as revenue " +
            "FROM hoa_don hd WHERE hd.trang_thai_hoa_don = 'DA_HOAN_THANH' " +
            "AND FROM_UNIXTIME(hd.ngay_tao/1000) BETWEEN :from AND :to " +
            "GROUP BY label ORDER BY label ASC",
            nativeQuery = true)
    List<Object[]> getDailyRevenue(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    @Query(value = "SELECT hd.trang_thai_hoa_don, COUNT(*) as so_don " +
            "FROM hoa_don hd WHERE FROM_UNIXTIME(hd.ngay_tao/1000) BETWEEN :from AND :to " +
            "AND hd.trang_thai_hoa_don != 'TAO_MOI' " +
            "GROUP BY hd.trang_thai_hoa_don",
            nativeQuery = true)
    List<Object[]> getOrderStatusDistribution(@Param("from") LocalDateTime from,
                                              @Param("to") LocalDateTime to);

    @Query(value = "SELECT sp.ten_san_pham, SUM(hdct.so_luong) as sold, " +
            "SUM(hdct.thanh_tien) as total_amount " +
            "FROM hoa_don_chi_tiet hdct " +
            "JOIN hoa_don hd ON hd.id = hdct.hoa_don_id " +
            "JOIN san_pham_chi_tiet spct ON spct.id = hdct.san_pham_chi_tiet_id " +
            "JOIN san_pham sp ON sp.id = spct.san_pham_id " +
            "WHERE hd.trang_thai_hoa_don = 'DA_HOAN_THANH' " +
            "AND FROM_UNIXTIME(hd.ngay_tao/1000) BETWEEN :from AND :to " +
            "GROUP BY sp.id, sp.ten_san_pham ORDER BY sold DESC LIMIT :limit",
            nativeQuery = true)
    List<Object[]> getTopProducts(@Param("from") LocalDateTime from,
                                  @Param("to") LocalDateTime to,
                                  @Param("limit") int limit);

    @Query(value = "SELECT kc.ten_kich_co, SUM(hdct.so_luong) as total_sold " +
            "FROM hoa_don_chi_tiet hdct " +
            "JOIN hoa_don hd ON hd.id = hdct.hoa_don_id " +
            "JOIN san_pham_chi_tiet spct ON spct.id = hdct.san_pham_chi_tiet_id " +
            "JOIN kich_co kc ON kc.id = spct.kich_co_id " +
            "WHERE hd.trang_thai_hoa_don = 'DA_HOAN_THANH' " +
            "AND FROM_UNIXTIME(hd.ngay_tao/1000) BETWEEN :from AND :to " +
            "GROUP BY kc.ten_kich_co ORDER BY kc.ten_kich_co ASC",
            nativeQuery = true)
    List<Object[]> getSizeDistribution(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
}