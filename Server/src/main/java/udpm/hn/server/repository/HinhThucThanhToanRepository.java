package udpm.hn.server.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.HinhThucThanhToan;
import udpm.hn.server.entity.HoaDon;
import udpm.hn.server.infrastructure.constant.EntityTrangThaiThanhToan;

@Repository
public interface HinhThucThanhToanRepository extends JpaRepository<HinhThucThanhToan, String> {
  Optional<List<HinhThucThanhToan>> findAllByHoaDon(HoaDon hoaDon);
  Optional<HinhThucThanhToan> findByHoaDon(HoaDon hoaDon);

  Optional<HinhThucThanhToan> findByTrangThaiThanhToanAndHoaDon(
      EntityTrangThaiThanhToan trangThaiThanhToan, HoaDon hoaDon);
}
