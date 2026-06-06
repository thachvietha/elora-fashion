package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.ChiTietDoiHang;
@Repository
public interface ChiTietDoiHangRepository extends JpaRepository<ChiTietDoiHang, String> {
}
