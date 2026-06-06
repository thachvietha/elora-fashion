package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.ChiTietPhieuTraHang;
@Repository
public interface ChiTietPhieuTraHangRepository extends JpaRepository<ChiTietPhieuTraHang, String> {
}
