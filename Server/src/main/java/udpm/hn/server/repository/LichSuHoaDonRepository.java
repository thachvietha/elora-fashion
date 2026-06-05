package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.entity.LichSuHoaDon;
import udpm.hn.server.entity.XuatXu;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface LichSuHoaDonRepository extends JpaRepository<LichSuHoaDon,String> {
    List<LichSuHoaDon>findByHoaDon(HoaDon hoaDon);
    @Query("SELECT l.thoiGianHanhDong FROM LichSuHoaDon l " +
            "WHERE l.hoaDon = :hoaDon " +
            "AND l.hanhDong LIKE CONCAT('%', 'Chuyển trạng thái', '%') " +
            "ORDER BY l.ngayTao ASC")
    List<LocalDateTime> findThoiGianByHoaDon(@Param("hoaDon") HoaDon hoaDon);
}
