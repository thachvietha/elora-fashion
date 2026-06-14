package udpm.hn.server.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.SanPham;
import udpm.hn.server.entity.XuatXu;

@Repository
public interface SanPhamRepository extends JpaRepository<SanPham,String> {
    boolean existsByTenSanPhamIgnoreCase(String tenSanPham);

    Optional<SanPham> findByTenSanPhamIgnoreCase(String tenSanPham);
}
