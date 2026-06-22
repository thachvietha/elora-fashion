package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.entity.XuatXu;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

@Repository
public interface HoaDonRepository extends JpaRepository<HoaDon,String> {
    
    @Query("SELECT COALESCE(SUM(ht.soTien), 0) FROM HinhThucThanhToan ht JOIN ht.hoaDon hd JOIN ht.phuongThucThanhToan pt " +
           "WHERE hd.giaoCa.id = :giaoCaId AND pt.tenPhuongThuc LIKE %:tenPhuongThuc% AND ht.trangThaiThanhToan = 'SUCCESS'")
    BigDecimal sumTienThanhToanByGiaoCaIdAndTenPhuongThuc(@Param("giaoCaId") String giaoCaId, @Param("tenPhuongThuc") String tenPhuongThuc);

    @Query("SELECT COALESCE(SUM(hd.tongTienSauGiam), 0) FROM HoaDon hd WHERE hd.giaoCa.id = :giaoCaId AND hd.trangThaiHoaDon = :trangThai")
    BigDecimal sumTongTienHoanByGiaoCaId(@Param("giaoCaId") String giaoCaId, @Param("trangThai") udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon trangThai);

    @Query("SELECT COUNT(hd) FROM HoaDon hd WHERE hd.giaoCa.id = :giaoCaId AND hd.trangThaiHoaDon = :trangThai")
    long countPendingBillsByGiaoCaId(@Param("giaoCaId") String giaoCaId, @Param("trangThai") udpm.hn.server.infrastructure.constant.EntityTrangThaiHoaDon trangThai);
}
