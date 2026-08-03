package udpm.hn.server.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.entity.ThanhToan;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiThanhToan;

@Repository
public interface HinhThucThanhToanRepository extends JpaRepository<ThanhToan, String> {
  Optional<List<ThanhToan>> findAllByHoaDon(HoaDon hoaDon);

  Optional<ThanhToan> findByHoaDon(HoaDon hoaDon);

  Optional<ThanhToan> findByTrangThaiThanhToanAndHoaDon(
      EntityTrangThaiThanhToan trangThaiThanhToan, HoaDon hoaDon);

  Optional<ThanhToan> findByTxnRef(String txnRef);
}
