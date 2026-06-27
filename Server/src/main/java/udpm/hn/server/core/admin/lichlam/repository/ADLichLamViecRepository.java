package udpm.hn.server.core.admin.lichlam.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.CaLam;
import udpm.hn.server.entity.LichLamViec;
import udpm.hn.server.repository.LichLamViecRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ADLichLamViecRepository extends LichLamViecRepository {

    List<LichLamViec> findByNgayLamViecBetween(LocalDate start, LocalDate end);

    @Query("SELECT l FROM LichLamViec l WHERE l.ngayLamViec = :date AND l.caLam.id = :caLamId")
    Optional<LichLamViec> findByDateAndCaLamId(@Param("date") LocalDate date, @Param("caLamId") String caLamId);
    List<CaLam> findAllByTrangThai(int trangThai);
}
