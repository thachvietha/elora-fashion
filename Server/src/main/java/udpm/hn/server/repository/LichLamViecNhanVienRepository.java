package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.LichLamViecNhanVien;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface LichLamViecNhanVienRepository extends JpaRepository<LichLamViecNhanVien, String> {
    
    @Query("SELECT llvnv FROM LichLamViecNhanVien llvnv " +
           "WHERE NOT EXISTS (SELECT 1 FROM GiaoCa gc WHERE gc.nhanVien = llvnv.nhanVien AND gc.lichLamViec = llvnv.lichLamViec) " +
           "AND llvnv.lichLamViec.ngayLamViec >= :startDate " +
           "AND llvnv.lichLamViec.ngayLamViec <= :endDate")
    List<LichLamViecNhanVien> findUnreceivedSchedules(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}
