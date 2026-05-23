package udpm.hn.server.core.admin.lichlam.repository;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.LichLamViecNhanVien;
import udpm.hn.server.repository.LichLamViecNhanVienRepository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ADLichLamViecNhanVienRepository extends LichLamViecNhanVienRepository {

    List<LichLamViecNhanVien> findByLichLamViecId(String lichLamViecId);

    List<LichLamViecNhanVien> findByLichLamViecIdIn(List<String> lichLamViecIds);

    @Query("SELECT lvn FROM LichLamViecNhanVien lvn WHERE lvn.lichLamViec.ngayLamViec BETWEEN :start AND :end")
    List<LichLamViecNhanVien> findByDateRange(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Modifying
    @Query("DELETE FROM LichLamViecNhanVien lvn WHERE lvn.lichLamViec.id = :lichLamViecId")
    void deleteByLichLamViecId(@Param("lichLamViecId") String lichLamViecId);
}
