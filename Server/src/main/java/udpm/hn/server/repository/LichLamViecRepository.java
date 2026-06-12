package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.LichLamViec;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface LichLamViecRepository extends JpaRepository<LichLamViec, String> {

    /**
     * Tìm lịch làm việc hôm nay của nhân viên cụ thể qua bảng trung gian lich_lam_viec_nhan_vien.
     */
    @Query("SELECT llv FROM LichLamViec llv " +
           "JOIN LichLamViecNhanVien llvnv ON llvnv.lichLamViec.id = llv.id " +
           "LEFT JOIN llv.caLam cl " +
           "WHERE llvnv.nhanVien.id = :nhanVienId AND llv.ngayLamViec = :ngay " +
           "ORDER BY cl.thoiGianBatDau ASC, llv.ngayTao ASC")
    List<LichLamViec> findTodaySchedulesByNhanVienId(
            @Param("nhanVienId") String nhanVienId,
            @Param("ngay") LocalDate ngay);
}
