package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.entity.XuatXu;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface HoaDonRepository extends JpaRepository<HoaDon,String> {
    
    @Query("SELECT COALESCE(SUM(ht.soTien), 0) FROM HinhThucThanhToan ht JOIN ht.hoaDon hd JOIN ht.phuongThucThanhToan pt " +
           "WHERE hd.thoiGianHoanThanh BETWEEN :tuThoiGian AND :denThoiGian AND pt.tenPhuongThuc LIKE %:tenPhuongThuc% AND ht.trangThaiThanhToan = 'SUCCESS'")
    BigDecimal sumTienThanhToanByTimeRangeAndTenPhuongThuc(@Param("tuThoiGian") LocalDateTime tuThoiGian, @Param("denThoiGian") LocalDateTime denThoiGian, @Param("tenPhuongThuc") String tenPhuongThuc);

    @Query("SELECT COALESCE(SUM(hd.tongTienSauGiam), 0) FROM HoaDon hd WHERE hd.thoiGianHoanThanh BETWEEN :tuThoiGian AND :denThoiGian AND hd.trangThaiHoaDon = :trangThai")
    BigDecimal sumTongTienHoanByTimeRange(@Param("tuThoiGian") LocalDateTime tuThoiGian, @Param("denThoiGian") LocalDateTime denThoiGian, @Param("trangThai") udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon trangThai);

    @Query("SELECT COUNT(hd) FROM HoaDon hd WHERE hd.thoiGianHoanThanh BETWEEN :tuThoiGian AND :denThoiGian AND hd.trangThaiHoaDon = :trangThai")
    long countPendingBillsByTimeRange(@Param("tuThoiGian") LocalDateTime tuThoiGian, @Param("denThoiGian") LocalDateTime denThoiGian, @Param("trangThai") udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon trangThai);
    @Query("SELECT COUNT(hd) FROM HoaDon hd WHERE hd.trangThaiHoaDon = :trangThai")
    long countByTrangThaiHoaDon(@Param("trangThai") udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon trangThai);

    @Query("SELECT hd FROM HoaDon hd WHERE hd.trangThaiHoaDon = :trangThai AND hd.ngayTao < :deadline")
    List<HoaDon> findPendingAutoCancel(
        @Param("trangThai") udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon trangThai,
        @Param("deadline") LocalDateTime deadline);

    java.util.Optional<HoaDon> findByMaHoaDonIgnoreCase(String maHoaDon);
}
