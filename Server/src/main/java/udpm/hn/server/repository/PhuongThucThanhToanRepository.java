package udpm.hn.server.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.PhuongThucThanhToan;

@Repository
public interface PhuongThucThanhToanRepository extends JpaRepository<PhuongThucThanhToan, String> {
  List<PhuongThucThanhToan> findByTenPhuongThucContainingIgnoreCase(String tenPhuongThuc);
}
