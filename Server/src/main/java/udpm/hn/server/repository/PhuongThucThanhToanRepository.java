package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.PhuongThucThanhToan;
import udpm.hn.server.entity.XuatXu;

import java.util.List;

@Repository
public interface PhuongThucThanhToanRepository extends JpaRepository<PhuongThucThanhToan,String> {
    List<PhuongThucThanhToan> findByTenPhuongThucContainingIgnoreCase(String tenPhuongThuc);
}
