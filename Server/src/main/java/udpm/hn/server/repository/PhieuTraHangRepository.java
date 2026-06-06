package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.PhieuTraHang;
@Repository
public interface PhieuTraHangRepository extends JpaRepository<PhieuTraHang, String> {
}
